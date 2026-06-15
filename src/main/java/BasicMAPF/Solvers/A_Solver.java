package BasicMAPF.Solvers;

import BasicMAPF.Instance.MAPF_Instance;
import Environment.Metrics.InstanceReport;
import Environment.Metrics.S_Metrics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.Date;
import java.util.concurrent.TimeUnit;

/**
 * 执行所有求解器的通用功能
 */
public abstract class A_Solver implements I_Solver{

    protected final static long DEFAULT_TIMEOUT = 5*60*1000;
//    protected final static long DEFAULT_TIMEOUT = 5000*60*1000; //test
    protected final static String processorInfo = getProcessorInfo();

    protected long maximumRuntime;

    protected long softTimeout;

    protected InstanceReport instanceReport;

    protected boolean commitReport;

    protected long startTime;

    protected long startDate;

    protected long endTime;

    public boolean abortedForTimeout;

    protected int totalLowLevelNodesGenerated;

    protected int totalLowLevelNodesExpanded;

    protected int totalLowLevelTimeMS;

    protected int totalLowLevelCalls;

    public String name;

    public int chooseHeuristic;

    protected int runtimeToFirstSolution;
    /**
     * 此实现为运行解算器提供了一个框架。可以覆盖任何被调用的方法，但如果
     * 如果这样做了，建议在实现过程中的某个时刻也调用此类中定义的实现。
     * 也可以完全覆盖此方法并实现不同的工作流，同时使用定义的方法
     */
    @Override
    public Solution solve(MAPF_Instance instance, RunParameters parameters, int chooseHeuristic) {
        init(instance, parameters, chooseHeuristic);
        Solution solution = runAlgorithm(instance, parameters);
        writeMetricsToReport(solution);
        tryCommitReport();
         releaseMemory();
         return solution;
    }

    /* = initialization = */

    protected void init(MAPF_Instance instance, RunParameters parameters, int chooseHeuristic){
        if(instance == null || parameters == null){throw new IllegalArgumentException();}

        this.startTime = getCurrentTimeMS_NSAccuracy();
        this.startDate = System.currentTimeMillis();
        this.endTime = 0;
        this.abortedForTimeout = false;
        this.totalLowLevelNodesGenerated = 0;
        this.totalLowLevelNodesExpanded = 0;
        this.totalLowLevelTimeMS = 0;
        this.totalLowLevelCalls = 0;
        this.maximumRuntime = (parameters.timeout >= 0) ? parameters.timeout : DEFAULT_TIMEOUT;
        this.softTimeout = Math.min(parameters.softTimeout, this.maximumRuntime);
        this.instanceReport = parameters.instanceReport == null ? S_Metrics.newInstanceReport()
                : parameters.instanceReport;
        this.commitReport = parameters.instanceReport == null;
        this.chooseHeuristic = chooseHeuristic;
    }

    public static long getCurrentTimeMS_NSAccuracy(){
        return TimeUnit.MILLISECONDS.convert(System.nanoTime(), TimeUnit.NANOSECONDS);//将纳秒转化为毫秒
    }

    protected abstract Solution runAlgorithm(MAPF_Instance instance, RunParameters parameters);

    protected void digestSubproblemReport(InstanceReport subproblemReport){
        Integer statesGenerated = subproblemReport.getIntegerValue(InstanceReport.StandardFields.generatedNodesLowLevel);
        this.totalLowLevelNodesGenerated += statesGenerated==null ? 0 : statesGenerated;
        Integer statesExpanded = subproblemReport.getIntegerValue(InstanceReport.StandardFields.expandedNodesLowLevel);
        this.totalLowLevelNodesExpanded += statesExpanded==null ? 0 : statesExpanded;
        Integer totalLowLevelTimeMS = subproblemReport.getIntegerValue(InstanceReport.StandardFields.elapsedTimeMS);
        this.totalLowLevelTimeMS += totalLowLevelTimeMS==null ? 0 : totalLowLevelTimeMS;
        this.totalLowLevelCalls++;
    }

    protected void writeMetricsToReport(Solution solution){
        this.endTime = getCurrentTimeMS_NSAccuracy();


        instanceReport.putIntegerValue(InstanceReport.StandardFields.timeoutThresholdMS, (int) this.maximumRuntime);
        instanceReport.putStringValue(InstanceReport.StandardFields.startDateTime, new Date(startDate).toString());
        instanceReport.putStringValue(InstanceReport.StandardFields.processorInfo, processorInfo);
        float elapsedTimeSec = Math.max(0.001f, (float)(endTime - startTime) / 1000.0f);
        instanceReport.putFloatValue(InstanceReport.StandardFields.elapsedTimeMS, elapsedTimeSec);
//        instanceReport.putFloatValue(InstanceReport.StandardFields.elapsedTimeMS, (float) (endTime-startTime)/1000.0f);
        if(solution != null){
            if (instanceReport.keepSolutionString) {
                instanceReport.putStringValue(InstanceReport.StandardFields.solution, solution.toString());
            }
            instanceReport.putIntegerValue(InstanceReport.StandardFields.solved, 1);
        }
        else{
            instanceReport.putIntegerValue(InstanceReport.StandardFields.solved, 0);
        }
        instanceReport.putIntegerValue(InstanceReport.StandardFields.generatedNodesLowLevel, this.totalLowLevelNodesGenerated);
        instanceReport.putIntegerValue(InstanceReport.StandardFields.expandedNodesLowLevel, this.totalLowLevelNodesExpanded);
        instanceReport.putIntegerValue(InstanceReport.StandardFields.totalLowLevelTimeMS, this.totalLowLevelTimeMS);
        instanceReport.putIntegerValue(InstanceReport.StandardFields.totalLowLevelCalls, this.totalLowLevelCalls);
    }

    private static String getProcessorInfo() {
        try (java.util.stream.Stream<String> lines = Files.lines(Paths.get("/proc/cpuinfo"))) {
            return lines.filter(line -> line.startsWith("model name"))
                    .map(line -> line.replaceAll(".*: ", ""))
                    .findFirst().orElse("");
        } catch (IOException e) {
            return "N/A";
        }
    }

    protected void tryCommitReport(){
        if(commitReport){
            try {
                instanceReport.commit();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 释放解算器所保留的内存。这样可以释放尽可能多的内存，这样连续运行多个解算器就不会导致以后求解器减慢或失败。
     */
    protected void releaseMemory(){
        this.instanceReport = null;
        this.startTime = 0;
        this.endTime = 0;
    }

    /*  = utilities =  */

    protected boolean checkTimeout() {
        if(getCurrentTimeMS_NSAccuracy() - startTime > maximumRuntime){
            this.abortedForTimeout = true;
            return true;
        }
        return false;
    }

    protected boolean checkSoftTimeout() {
        return getCurrentTimeMS_NSAccuracy() - startTime > softTimeout;
    }

    @Override
    public String name() {
        return this.name;
    }
}
