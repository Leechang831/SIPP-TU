import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class MonteCarloSimulator {
    private static final Pattern AGENT_PATTERN = Pattern.compile("^Plan for agent\\s+(\\d+)\\s*$");
    private static final Pattern ACTION_PATTERN = Pattern.compile(
            "^(\\d+)\\.\\[(\\d+(?:\\.\\d+)?),(\\d+(?:\\.\\d+)?)\\]:\\(([-\\d]+),([-\\d]+)\\)->\\(([-\\d]+),([-\\d]+)\\)$");

    enum ActionType {MOVE, WAIT}

    static class Action {
        int stepIndex;
        double low;
        double high;
        int xFrom, yFrom;
        int xTo, yTo;
        ActionType type;
        Double waitDuration; // filled for WAIT actions after preprocessing

        Action(int stepIndex, double low, double high, int xFrom, int yFrom, int xTo, int yTo, ActionType type) {
            this.stepIndex = stepIndex;
            this.low = low;
            this.high = high;
            this.xFrom = xFrom;
            this.yFrom = yFrom;
            this.xTo = xTo;
            this.yTo = yTo;
            this.type = type;
            this.waitDuration = null;
        }
    }

    static class AgentPlan {
        int agentId;
        List<Action> actions = new ArrayList<>();
    }

    static class MultiAgentPlan {
        String sourceName; // filename for diagnostics
        Map<Integer, AgentPlan> plans = new HashMap<>();
    }

    static class SimulationResult {
        double makespan;
        double soc;
    }

    static class Stats {
        double mean;
        double std;
        double q90;
    }

    public static void main(String[] args) {
        String baseDir = args.length > 0 ? args[0] : "result/path";
        int runs = 100;
        long baseSeed = 12345L;
        // long baseSeed = 98765L;

        try {
            MultiAgentPlan emptyCbs = parsePlanFile(new File(baseDir, "path_empty_cbs.txt").getPath());
            MultiAgentPlan emptyPbs = parsePlanFile(new File(baseDir, "path_empty_pbs.txt").getPath());
            MultiAgentPlan randomCbs = parsePlanFile(new File(baseDir, "path_random_cbs.txt").getPath());
            MultiAgentPlan randomPbs = parsePlanFile(new File(baseDir, "path_random_pbs.txt").getPath());
            MultiAgentPlan roomCbs = parsePlanFile(new File(baseDir, "path_room_cbs.txt").getPath());
            MultiAgentPlan roomPbs = parsePlanFile(new File(baseDir, "path_room_pbs.txt").getPath());

            computeWaitDurations(emptyCbs);
            computeWaitDurations(emptyPbs);
            computeWaitDurations(randomCbs);
            computeWaitDurations(randomPbs);
            computeWaitDurations(roomCbs);
            computeWaitDurations(roomPbs);

            AbstractMap.SimpleEntry<double[], double[]> emptyPair = compareAndReport("empty", emptyCbs, emptyPbs, runs, baseSeed);
            AbstractMap.SimpleEntry<double[], double[]> randomPair = compareAndReport("random", randomCbs, randomPbs, runs, baseSeed);
            AbstractMap.SimpleEntry<double[], double[]> roomPair = compareAndReport("room", roomCbs, roomPbs, runs, baseSeed);

            Map<String, Map<String, List<Double>>> simulated = new HashMap<>();
            addCosts(simulated, "empty", "CBS", emptyPair.getKey());
            addCosts(simulated, "empty", "PBS", emptyPair.getValue());
            addCosts(simulated, "random", "CBS", randomPair.getKey());
            addCosts(simulated, "random", "PBS", randomPair.getValue());
            addCosts(simulated, "room", "CBS", roomPair.getKey());
            addCosts(simulated, "room", "PBS", roomPair.getValue());

            String monteCarloCsv = new File("result/montecarlo", "monteCarlo.csv").getPath();
            Map<String, Map<String, List<Double>>> existing = loadExistingCosts(monteCarloCsv);
            String boxplotOut = new File("result/montecarlo", "boxplot_data.csv").getPath();
            writeBoxplotData(existing, simulated, boxplotOut);
            System.out.println("Box-plot data written to: " + boxplotOut);
        } catch (IOException e) {
            System.err.println("Failed to load plan files: " + e.getMessage());
        }
    }

    private static AbstractMap.SimpleEntry<double[], double[]> compareAndReport(String mapName, MultiAgentPlan planCbs, MultiAgentPlan planPbs, int k, long baseSeed) {
        AbstractMap.SimpleEntry<double[], double[]> costsPair = sampleCommonCosts(planCbs, planPbs, k, baseSeed);
        Stats statsCbs = computeStatsFromArray(costsPair.getKey());
        Stats statsPbs = computeStatsFromArray(costsPair.getValue());

        System.out.println("Map: " + mapName);
        System.out.println("  Metric: SOC (sum of completion times)");
        System.out.println("  Method  Mean        Std        Q90");
        System.out.printf("  CBS     %-10.4f %-10.4f %-10.4f%n", statsCbs.mean, statsCbs.std, statsCbs.q90);
        System.out.printf("  PBS     %-10.4f %-10.4f %-10.4f%n", statsPbs.mean, statsPbs.std, statsPbs.q90);
        System.out.println();
        return costsPair;
    }

    static MultiAgentPlan parsePlanFile(String filename) throws IOException {
        MultiAgentPlan multiAgentPlan = new MultiAgentPlan();
        multiAgentPlan.sourceName = new File(filename).getName();
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line;
            AgentPlan currentAgent = null;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                Matcher agentMatcher = AGENT_PATTERN.matcher(line);
                if (agentMatcher.matches()) {
                    int agentId = Integer.parseInt(agentMatcher.group(1));
                    currentAgent = new AgentPlan();
                    currentAgent.agentId = agentId;
                    multiAgentPlan.plans.put(agentId, currentAgent);
                    continue;
                }
                Matcher actionMatcher = ACTION_PATTERN.matcher(line);
                if (actionMatcher.matches() && currentAgent != null) {
                    int stepIndex = Integer.parseInt(actionMatcher.group(1));
                    double low = Double.parseDouble(actionMatcher.group(2));
                    double high = Double.parseDouble(actionMatcher.group(3));
                    int xFrom = Integer.parseInt(actionMatcher.group(4));
                    int yFrom = Integer.parseInt(actionMatcher.group(5));
                    int xTo = Integer.parseInt(actionMatcher.group(6));
                    int yTo = Integer.parseInt(actionMatcher.group(7));
                    ActionType type = (xFrom != xTo || yFrom != yTo) ? ActionType.MOVE : ActionType.WAIT;
                    Action action = new Action(stepIndex, low, high, xFrom, yFrom, xTo, yTo, type);
                    currentAgent.actions.add(action);
                }
            }
        }
        return multiAgentPlan;
    }

    static void computeWaitDurations(MultiAgentPlan plan) {
        for (AgentPlan agentPlan : plan.plans.values()) {
            List<Action> actions = agentPlan.actions;
            for (int i = 0; i < actions.size(); i++) {
                Action action = actions.get(i);
                if (action.type != ActionType.WAIT) {
                    continue;
                }
                double duration;
                if (i > 0) {
                    Action prev = actions.get(i - 1);
                    duration = action.high - prev.high;
                } else {
                    duration = action.high; // previous upper bound treated as 0
                }
                action.waitDuration = duration;
            }
        }
    }

    static SimulationResult simulateOnce(MultiAgentPlan plan, Random rng) {
        SimulationResult result = new SimulationResult();
        double makespan = 0.0;
        double soc = 0.0;

        for (AgentPlan agentPlan : plan.plans.values()) {
            double time = 0.0;
            for (Action action : agentPlan.actions) {
                if (action.type == ActionType.MOVE) {
                    double d = sampleUniformInclusive(rng, 1.0, 3.0);
                    time += d;
                } else {
                    if (action.waitDuration == null) {
                        System.err.println("Wait duration missing for agent " + agentPlan.agentId + " step " + action.stepIndex
                                + " (" + action.xFrom + "," + action.yFrom + ")" + " in file " + plan.sourceName
                                + ", defaulting to 1.0");
                        action.waitDuration = 1.0;
                    }
                    time += action.waitDuration;
                }
            }
            makespan = Math.max(makespan, time);
            soc += time;
        }

        result.makespan = makespan;
        result.soc = soc;
        return result;
    }

    private static double sampleUniformInclusive(Random rng, double low, double high) {
        double span = Math.nextUp(high) - low;
        double value = low + rng.nextDouble() * span;
        if (value > high) {
            value = high;
        }
        return value;
    }

    static Stats monteCarloStats(MultiAgentPlan plan, int k, long baseSeed) {
        double[] costs = new double[k];
        for (int r = 0; r < k; r++) {
            Random rng = new Random(baseSeed + r);
            SimulationResult res = simulateOnce(plan, rng);
            costs[r] = res.soc;
        }
        return computeStatsFromArray(costs);
    }

    private static Stats computeStatsFromArray(double[] values) {
        int n = values.length;
        double sum = 0.0;
        for (double v : values) {
            sum += v;
        }
        double mean = sum / n;

        double variance = 0.0;
        if (n > 1) {
            for (double v : values) {
                double diff = v - mean;
                variance += diff * diff;
            }
            variance /= (n - 1);
        }
        double std = n > 1 ? Math.sqrt(variance) : 0.0;

        double[] sorted = Arrays.copyOf(values, n);
        Arrays.sort(sorted);
        int index = (int) Math.ceil(0.9 * n) - 1;
        if (index < 0) {
            index = 0;
        } else if (index >= n) {
            index = n - 1;
        }
        double q90 = sorted[index];

        Stats stats = new Stats();
        stats.mean = mean;
        stats.std = std;
        stats.q90 = q90;
        return stats;
    }

    private static AbstractMap.SimpleEntry<double[], double[]> sampleCommonCosts(
            MultiAgentPlan planCbs,
            MultiAgentPlan planPbs,
            int k,
            long baseSeed
    ) {
        double[] costsCbs = new double[k];
        double[] costsPbs = new double[k];

        for (int r = 0; r < k; r++) {
            long scenarioSeed = baseSeed + r;
            Random rngCbs = new Random(scenarioSeed);
            Random rngPbs = new Random(scenarioSeed);
            SimulationResult resCbs = simulateOnce(planCbs, rngCbs);
            SimulationResult resPbs = simulateOnce(planPbs, rngPbs);
            costsCbs[r] = resCbs.soc;
            costsPbs[r] = resPbs.soc;
        }
        return new AbstractMap.SimpleEntry<>(costsCbs, costsPbs);
    }

    private static Map<String, Map<String, List<Double>>> loadExistingCosts(String csvPath) throws IOException {
        Map<String, Map<String, List<Double>>> data = new HashMap<>();
        File file = new File(csvPath);
        if (!file.exists()) {
            System.err.println("Existing Monte Carlo CSV not found: " + csvPath);
            return data;
        }
        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 10) {
                    continue;
                }
                double cost;
                try {
                    cost = Double.parseDouble(parts[7]);
                } catch (NumberFormatException e) {
                    continue;
                }
                String solver = parts[8].trim();
                String instance = parts[9].trim();
                String scenario = scenarioFromInstance(instance);
                String method = methodFromSolver(solver);
                addCost(data, scenario, method, cost);
            }
        }
        return data;
    }

    private static String scenarioFromInstance(String instance) {
        String lower = instance.toLowerCase();
        if (lower.contains("empty")) {
            return "empty";
        }
        if (lower.contains("random")) {
            return "random";
        }
        if (lower.contains("room")) {
            return "room";
        }
        return "unknown";
    }

    private static String methodFromSolver(String solver) {
        String lower = solver.toLowerCase();
        if (lower.contains("cbs")) {
            return "CBS";
        }
        if (lower.contains("pbs")) {
            return "PBS";
        }
        return solver;
    }

    private static void addCost(Map<String, Map<String, List<Double>>> target, String scenario, String method, double cost) {
        target.computeIfAbsent(scenario, k -> new HashMap<>())
                .computeIfAbsent(method, k -> new ArrayList<>())
                .add(cost);
    }

    private static void addCosts(Map<String, Map<String, List<Double>>> target, String scenario, String method, double[] costs) {
        for (double c : costs) {
            addCost(target, scenario, method, c);
        }
    }

    private static void writeBoxplotData(Map<String, Map<String, List<Double>>> existing,
                                         Map<String, Map<String, List<Double>>> simulated,
                                         String outputPath) throws IOException {
        File out = new File(outputPath);
        File parent = out.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (PrintWriter writer = new PrintWriter(new FileWriter(out))) {
            writer.println("source,scenario,method,cost");
            writeRows(writer, existing, "file");
            writeRows(writer, simulated, "simulation");
        }
    }

    private static void writeRows(PrintWriter writer,
                                  Map<String, Map<String, List<Double>>> data,
                                  String source) {
        for (Map.Entry<String, Map<String, List<Double>>> scenEntry : data.entrySet()) {
            String scenario = scenEntry.getKey();
            for (Map.Entry<String, List<Double>> methodEntry : scenEntry.getValue().entrySet()) {
                String method = methodEntry.getKey();
                for (double cost : methodEntry.getValue()) {
                    writer.printf("%s,%s,%s,%.6f%n", source, scenario, method, cost);
                }
            }
        }
    }
}
