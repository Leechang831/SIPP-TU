import BasicMAPF.Instance.InstanceBuilders.InstanceBuilder_MovingAI;
import BasicMAPF.Instance.InstanceManager;
import BasicMAPF.Instance.InstanceProperties;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Solvers.CBS.CBS_Solver;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import BasicMAPF.Solvers.I_Solver;
import BasicMAPF.Solvers.RunParameters;
import BasicMAPF.Solvers.Solution;
import Environment.IO_Package.IO_Manager;
import Environment.Metrics.InstanceReport;
import Environment.Metrics.S_Metrics;
import BasicMAPF.Solvers.SIPP.SIPP;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Batch runner that iterates over all MovingAI maps/scens and runs CBS
 * with a configurable low-level solver. For each scenario it increases the
 * number of agents by a step until the instance becomes unsolved, then moves
 * to the next scenario. After finishing all scenarios of a map for one
 * low-level solver, results are exported to a CSV file.
 */
public class BatchCBSRunner {

    private static final String BASE_DIR = IO_Manager.buildPath(
            new String[]{IO_Manager.resources_Directory, "Instances", "MovingAI_Instances"});
    private static final int DEFAULT_AGENT_STEP = 1;
    private static final String[] CSV_HEADER = {
            InstanceReport.StandardFields.elapsedTimeMS,
            InstanceReport.StandardFields.numAgents,
            InstanceReport.StandardFields.expandedNodes,
            InstanceReport.StandardFields.generatedNodes,
            InstanceReport.StandardFields.expandedNodesLowLevel,
            InstanceReport.StandardFields.generatedNodesLowLevel,
            InstanceReport.StandardFields.numOfConflicts,
            InstanceReport.StandardFields.solutionCost,
            InstanceReport.StandardFields.solver,
            InstanceReport.StandardFields.instanceName
    };

    public static void main(String[] args) throws IOException {
        int agentStep = parseAgentStep(args);
        runForLowLevel(SIPP::new, "sipp", agentStep);
        // runForLowLevel(SpaceTimeAstar::new, "cbs", agentStep);
    }

    private static int parseAgentStep(String[] args) {
        if (args != null && args.length > 0) {
            try {
                int val = Integer.parseInt(args[0]);
                if (val > 0) {
                    return val;
                }
            } catch (NumberFormatException ignore) {
                // fallback to default
            }
        }
        return DEFAULT_AGENT_STEP;
    }

    private static void runForLowLevel(Supplier<I_Solver> lowLevelFactory, String label, int agentStep) throws IOException {
        InstanceBuilder_MovingAI builder = new InstanceBuilder_MovingAI();
        InstanceManager.InstancePath[] paths = builder.getInstancesPaths(BASE_DIR);
        Map<String, List<InstanceManager.Moving_AI_Path>> grouped = groupByMap(paths);

        for (Map.Entry<String, List<InstanceManager.Moving_AI_Path>> entry : grouped.entrySet()) {
            String mapName = entry.getKey();
            System.out.println("=== Running " + label + " on map " + mapName + " | step=" + agentStep + " ===");

            S_Metrics.clearReports();
            S_Metrics.setHeader(CSV_HEADER);
            String csvPath = IO_Manager.buildPath(new String[]{
                    "result", "cbs_" + label + "_" + mapName}) + ".csv";

            for (InstanceManager.Moving_AI_Path path : entry.getValue()) {
                boolean skipScenario = false;
                try {
                    for (int agents = agentStep; ; agents += agentStep) {
                        InstanceBuilder_MovingAI localBuilder = new InstanceBuilder_MovingAI();
                        InstanceProperties props = new InstanceProperties(null, -1, new int[]{agents}, null);
                        localBuilder.prepareInstances(mapName, path, props);
                         MAPF_Instance instance = localBuilder.getNextExistingInstance();
                         if (instance == null) {
                             break;
                         }

                         CBS_Solver solver = new CBS_Solver(lowLevelFactory.get(), null, null, null, null, null, null, null, 0);
                         RunParameters params = new RunParameters();
                         Solution sol = solver.solve(instance, params, 0);
                         if (sol == null) {
                             break; // move to next scenario when unsolved
                         }
                     }
                } catch (OutOfMemoryError oom) {
                    System.err.println("[BatchCBSRunner] OOM on map=" + mapName + ", scen=" + path.scenarioPath
                            + ", solver=" + label + "; skipping to next scen.");
                    System.gc(); // best-effort to release
                    skipScenario = true;
                }
                // export whatever we collected for this scenario before moving on
                S_Metrics.exportCSV(csvPath, CSV_HEADER);
                S_Metrics.clearReports();
                if (skipScenario) {
                    continue;
                }
            }
        }
    }

    private static Map<String, List<InstanceManager.Moving_AI_Path>> groupByMap(InstanceManager.InstancePath[] paths) {
        Map<String, List<InstanceManager.Moving_AI_Path>> grouped = new LinkedHashMap<>();
        if (paths == null) {
            return grouped;
        }
        for (InstanceManager.InstancePath path : paths) {
            if (!(path instanceof InstanceManager.Moving_AI_Path movingPath)) {
                continue;
            }
            String mapFileName = movingPath.path.substring(movingPath.path.lastIndexOf(IO_Manager.pathSeparator) + 1);
            String mapPrefix = mapFileName.replace(InstanceBuilder_MovingAI.FILE_TYPE_MAP, "");
            grouped.computeIfAbsent(mapPrefix, k -> new ArrayList<>()).add(movingPath);
        }
        return grouped;
    }

}
