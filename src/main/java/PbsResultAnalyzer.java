import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Post-processes PBS CSV results to compute:
 * 1) Success rates per agent count (runtime < timeout) for each method on each map.
 * 2) Average runtimes for agent counts that all methods solve successfully (runtime < timeout).
 *
 * Input: CSV files under result/pbs (default) with headers:
 * runtime(s),agents num,...,solver name,instance name
 *
 * Output (per map, in the same directory by default):
 *  - success_rate_<map>.csv : method,agent_num,successes,total_instances,success_rate
 *  - avg_runtime_<map>.csv  : agent_num,method,avg_runtime,success_count
 */
public class PbsResultAnalyzer {

    private static final double DEFAULT_TIMEOUT = 300.0;

    private static class AgentData {
        Map<String, Double> runtimesByInstance = new HashMap<>();
        Map<String, Double> costsByInstance = new HashMap<>();
    }

    private static class MethodData {
        Map<Integer, AgentData> agents = new HashMap<>();
        int totalInstances = 0;
    }

    public static void main(String[] args) {
        String inputDir = args.length > 0 ? args[0] : "result/pbs";
        // default output under a dedicated subfolder to keep analysis files separate
        String outputDir = args.length > 1 ? args[1] : new File(inputDir, "analysis_output").getPath();
        double timeout = args.length > 2 ? Double.parseDouble(args[2]) : DEFAULT_TIMEOUT;

        Map<String, Map<String, MethodData>> data = new HashMap<>();
        try {
            processAllFiles(inputDir, data, timeout);
            writeOutputs(data, outputDir);
            System.out.println("Analysis completed. Outputs written to: " + outputDir);
        } catch (IOException e) {
            System.err.println("Failed to analyze PBS results: " + e.getMessage());
        }
    }

    private static void processAllFiles(String dirPath, Map<String, Map<String, MethodData>> data, double timeout) throws IOException {
        File dir = new File(dirPath);
        if (!dir.exists() || !dir.isDirectory()) {
            throw new IOException("Input directory not found: " + dirPath);
        }
        File[] files = dir.listFiles((d, name) -> name.endsWith(".csv"));
        if (files == null) {
            throw new IOException("Failed to list CSV files in: " + dirPath);
        }
        for (File file : files) {
            processFile(file, data, timeout);
        }
    }

    private static void processFile(File file, Map<String, Map<String, MethodData>> data, double timeout) throws IOException {
        String baseName = file.getName().replaceFirst("\\.csv$", "");
        String[] tokens = baseName.split("_", 3);
        String method = tokens.length >= 2 ? tokens[1] : "unknown";
        String map = tokens.length >= 3 ? tokens[2] : "unknown";

        MethodData methodData = new MethodData();
        Set<String> instanceNames = new HashSet<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line = reader.readLine(); // header
            if (line == null) {
                return;
            }
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length < 10) {
                    continue;
                }
                double runtime;
                int agents;
                String instance;
                double cost;
                try {
                    runtime = Double.parseDouble(strip(parts[0]));
                    agents = Integer.parseInt(strip(parts[1]));
                    cost = Double.parseDouble(strip(parts[7]));
                } catch (NumberFormatException e) {
                    continue;
                }
                instance = strip(parts[9]);

                instanceNames.add(instance);

                AgentData ad = methodData.agents.computeIfAbsent(agents, k -> new AgentData());
                if (runtime < timeout) {
                    ad.runtimesByInstance.put(instance, runtime);
                    ad.costsByInstance.put(instance, cost);
                }
            }
        }

        methodData.totalInstances = instanceNames.size();
        data.computeIfAbsent(map, k -> new HashMap<>()).put(method, methodData);
    }

    private static void writeOutputs(Map<String, Map<String, MethodData>> data, String outputDir) throws IOException {
        for (Map.Entry<String, Map<String, MethodData>> mapEntry : data.entrySet()) {
            String map = mapEntry.getKey();
            Map<String, MethodData> methods = mapEntry.getValue();
            if (methods.isEmpty()) {
                continue;
            }
            writeSuccessRate(map, methods, outputDir);
            writeAvgRuntimeAndCost(map, methods, outputDir);
        }
    }

    private static void writeSuccessRate(String map, Map<String, MethodData> methods, String outputDir) throws IOException {
        File out = new File(outputDir, "success_rate_" + map + ".csv");
        ensureParent(out);
        try (PrintWriter writer = new PrintWriter(new FileWriter(out))) {
            writer.println("method,agent_num,successes,total_instances,success_rate");
            List<String> methodNames = new ArrayList<>(methods.keySet());
            Collections.sort(methodNames);
            for (String method : methodNames) {
                MethodData md = methods.get(method);
                List<Integer> agents = new ArrayList<>(md.agents.keySet());
                Collections.sort(agents);
                for (int agent : agents) {
                    AgentData ad = md.agents.get(agent);
                    int total = md.totalInstances;
                    if (total == 0 || ad == null) {
                        continue;
                    }
                    int successes = ad.runtimesByInstance.size();
                    double rate = successes / (double) total;
                    writer.printf("%s,%d,%d,%d,%.6f%n", method, agent, successes, total, rate);
                }
            }
        }
    }

    private static void writeAvgRuntimeAndCost(String map, Map<String, MethodData> methods, String outputDir) throws IOException {
        List<String> methodNames = new ArrayList<>(methods.keySet());
        Collections.sort(methodNames);

        writeAvgMetric(map, methods, methodNames, outputDir, "runtime");
        writeAvgMetric(map, methods, methodNames, outputDir, "cost");
    }

    private static void writeAvgMetric(String map,
                                       Map<String, MethodData> methods,
                                       List<String> methodNames,
                                       String outputDir,
                                       String metricName) throws IOException {
        File out = new File(outputDir, "avg_" + metricName + "_" + map + ".csv");
        ensureParent(out);
        try (PrintWriter writer = new PrintWriter(new FileWriter(out))) {
            writer.println("agent_num,method,avg_" + metricName + ",success_count");
            // gather all agent counts seen
            Set<Integer> allAgents = new HashSet<>();
            for (MethodData md : methods.values()) {
                allAgents.addAll(md.agents.keySet());
            }
            List<Integer> agents = new ArrayList<>(allAgents);
            Collections.sort(agents);

            for (int agent : agents) {
                // collect success sets per method (based on runtime successes)
                Map<String, Set<String>> successSets = new HashMap<>();
                boolean allHaveSuccess = true;
                for (String method : methodNames) {
                    AgentData ad = methods.get(method).agents.get(agent);
                    Set<String> instSet = ad == null ? Collections.emptySet() : ad.runtimesByInstance.keySet();
                    if (instSet.isEmpty()) {
                        allHaveSuccess = false;
                    }
                    successSets.put(method, new HashSet<>(instSet));
                }

                Set<String> common = null;
                if (allHaveSuccess) {
                    for (Set<String> set : successSets.values()) {
                        if (common == null) {
                            common = new HashSet<>(set);
                        } else {
                            common.retainAll(set);
                        }
                    }
                }
                boolean useCommon = allHaveSuccess && common != null && !common.isEmpty();
                Set<String> commonSet = useCommon ? common : null;

                for (String method : methodNames) {
                    MethodData md = methods.get(method);
                    AgentData ad = md.agents.get(agent);
                    if (ad == null || ad.runtimesByInstance.isEmpty()) {
                        continue;
                    }
                    Map<String, Double> metricMap = "cost".equals(metricName) ? ad.costsByInstance : ad.runtimesByInstance;
                    Set<String> instancesToUse = useCommon ? commonSet : ad.runtimesByInstance.keySet();
                    double sum = 0.0;
                    int count = 0;
                    for (String inst : instancesToUse) {
                        Double val = metricMap.get(inst);
                        if (val != null) {
                            sum += val;
                            count++;
                        }
                    }
                    if (count == 0) {
                        continue;
                    }
                    double avg = sum / count;
                    String fmt = "cost".equals(metricName) ? "%d,%s,%.0f,%d%n" : "%d,%s,%.6f,%d%n";
                    writer.printf(fmt, agent, method, avg, count);
                }
            }
        }
    }

    private static String strip(String s) {
        return s.replace("\"", "").trim();
    }

    private static void ensureParent(File file) throws IOException {
        File parent = file.getParentFile();
        if (parent != null && !parent.exists() && !parent.mkdirs()) {
            throw new IOException("Failed to create output directory: " + parent);
        }
    }
}
