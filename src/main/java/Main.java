import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

import BasicMAPF.Instance.InstanceBuilders.I_InstanceBuilder;
import BasicMAPF.Instance.InstanceBuilders.InstanceBuilder_MovingAI;
import BasicMAPF.Instance.InstanceManager;
import BasicMAPF.Instance.InstanceProperties;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.Coordinate;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import BasicMAPF.Solvers.CBS.CBS_Solver;
import BasicMAPF.Solvers.PBS.PBS_Solver;
import BasicMAPF.Solvers.PrioritisedPlanning_Solver.PrioritisedPlanning_Solver;
import BasicMAPF.Solvers.RunParameters;
import BasicMAPF.Solvers.SIPP.SIPP;
import BasicMAPF.Solvers.Solution;
//import Environment.Experiment;
import Environment.IO_Package.Enum_IO;
import Environment.IO_Package.IO_Manager;
import Environment.IO_Package.Reader;
import Environment.Metrics.InstanceReport;
import Environment.Metrics.MaxTryManager;
import Environment.Metrics.S_Metrics;

import java.util.regex.Pattern;
import java.text.DateFormat;

public class Main {



    public static void main(String[] args) {
        addConsoleAsOutputStream();
        staticMain();
        outputResults();

     }

    private static void staticMain(){
        int[] agentNum = {65};

//        int agentNum = 1;
//        int maxTry = 30;

        // 初始化 maxTry 管理器，从 CSV 加载
//        MaxTryManager maxTryManager = new MaxTryManager("D:\\giteecode\\MAPF-master\\MAPF-TU\\result\\random322_15_awtsipp.csv", 30);

        int uncertainPar = 0;

        String path = IO_Manager.buildPath(new String[]{   IO_Manager.resources_Directory,
                "Instances", "MovingAI_Instances"});

        InstanceProperties properties = new InstanceProperties(null, -1, agentNum,null);
        InstanceManager instanceManager = new InstanceManager(path, new InstanceBuilder_MovingAI(), properties);

        MAPF_Instance instance = instanceManager.getNextInstance();
        // CBS_Solver solver = new CBS_Solver(uncertainPar);
        PBS_Solver solver = new PBS_Solver();
        RunParameters runParameters = new RunParameters();
        if(uncertainPar == 0 ){
            Solution solution = solver.solve(instance, runParameters, 0);
             System.out.println("Solved: " + (solution != null) + ", cost=" + (solution != null ? solution.sumIndividualCosts() : "N/A"));
         }else{
            Solution solutionOpt = solver.solve(instance, runParameters, 1);
            Solution solutionPes = solver.solve(instance, runParameters, 2);
        }

//        /*跑一个实例*/
//        while(agentNum <= maxTry){
//            System.out.println("==== 尝试规划 " + agentNum + " 个 agent 的路径 ====");
//            InstanceProperties properties = new InstanceProperties(null, -1, new int[]{agentNum},null);
//            InstanceManager instanceManager = new InstanceManager(path, new InstanceBuilder_MovingAI(), properties);
//            MAPF_Instance instance = instanceManager.getNextInstance();
//            if (instance == null) {
//                System.err.println("无法获取实例，跳过或终止。");
//                break;
//            }
//
//            CBS_Solver solver = new CBS_Solver(uncertainPar);
//            RunParameters runParameters = new RunParameters();
//
//
//            Solution solution = solver.solve(instance, runParameters, 0);
//
//            if (solution == null) {
//                System.out.println("规划失败或超时，最大可规划 agent 数量为 " + (agentNum - 1));
//                break;
//            }
//            agentNum++;
//        }



        /**自动跑多个实例**/
//        // 初始化总的 InstanceManager
//        InstanceManager instanceManager = new InstanceManager(path, new InstanceBuilder_MovingAI());
//
//        // 遍历每个实例路径
//        while (instanceManager.hasMorePaths()) {
//            InstanceManager.InstancePath pathObj = instanceManager.getCurrentPath();
//            System.out.println("========== 开始处理实例路径：" + pathObj.path + " ==========");
//
//            // 构造 agentNum = 1 的临时实例，用于获取 instanceName
//            InstanceProperties temProps = new InstanceProperties(null, -1, new int[]{1}, null);
//            InstanceBuilder_MovingAI temBuilder = new InstanceBuilder_MovingAI();
//            temBuilder.prepareInstances(pathObj.path, pathObj, temProps);
//            MAPF_Instance tempInstance = temBuilder.getNextExistingInstance();
//
//            if (tempInstance == null) {
//                System.err.println("❌ 无法构造临时实例以获取名称，跳过路径：" + pathObj.path);
//                instanceManager.advancePathIndex();
//                continue;
//            }
//            String instanceName = tempInstance.extendedName; // 确保此方法返回的是正确的实例名称
//            int maxTry = maxTryManager.getMaxTry(instanceName);
//            System.out.println("➡️ 实例 " + instanceName + " 的 maxTry = " + maxTry);
//
//            int agentNum = 1;
//            boolean failed = false;
//
//            // 对当前实例，从 1 个 agent 开始尝试，逐步增加
//            while (agentNum <= maxTry && !failed) {
//                System.out.println("尝试使用 " + agentNum + " 个 agent");
//
//                // 构造新的 InstanceManager（只针对当前 path + agentNum）
//                InstanceProperties props = new InstanceProperties(null, -1, new int[]{agentNum}, null);
//                InstanceBuilder_MovingAI builder = new InstanceBuilder_MovingAI();
//                builder.prepareInstances(pathObj.path, pathObj, props);
//                MAPF_Instance instance = builder.getNextExistingInstance();
//
//                if (instance == null) {
//                    System.err.println("无法构造 agent 数为 " + agentNum + " 的实例，跳过");
//                    break;
//                }
//
//                CBS_Solver solver = new CBS_Solver(uncertainPar);
//                RunParameters runParameters = new RunParameters();
//                Solution solution = solver.solve(instance, runParameters, 0);
//
//                if (solution == null) {
//                    System.out.println("失败或超时，当前路径最多支持 " + (agentNum - 1) + " 个 agent。");
//                    failed = true;
//                } else {
//                    agentNum++;
//                }
//                outputResults();
//            }
//            // 当前路径完成后，推进到下一个路径
//            instanceManager.advancePathIndex();
//        }
     }

    private static void outputResults(){
        try {
            Thread.sleep(30);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        DateFormat dateFormat = S_Metrics.defaultDateFormat;
        String resultPath = IO_Manager.buildPath(new String[]{"D:\\giteecode\\MAPF-master\\MAPF-TU\\result\\montecarlo","monteCarlo16"}) + ".csv";
        String solutionPath = IO_Manager.buildPath(new String[]{"D:\\giteecode\\MAPF-master\\MAPF-TU\\result\\path","path_room_pbs16" }) + ".txt";
        try {
            //实验结果输出到csv文件
            S_Metrics.exportCSV(resultPath,
                    new String[]{   InstanceReport.StandardFields.elapsedTimeMS,
                            InstanceReport.StandardFields.numAgents,
                            InstanceReport.StandardFields.expandedNodes,
                            InstanceReport.StandardFields.generatedNodes,
                            InstanceReport.StandardFields.expandedNodesLowLevel,
                            InstanceReport.StandardFields.generatedNodesLowLevel,
                            InstanceReport.StandardFields.numOfConflicts,
                            InstanceReport.StandardFields.solutionCost,
                            InstanceReport.StandardFields.solver,
                            InstanceReport.StandardFields.instanceName,
                            });
            //路径输出到txt文档
            S_Metrics.exportTXT(new FileOutputStream(solutionPath), InstanceReport.StandardFields.solution);
        } catch (IOException e) {
            e.printStackTrace();
        }
        S_Metrics.clearReports();
        }


    private static void addConsoleAsOutputStream() {
        try {
            S_Metrics.addOutputStream(System.out, S_Metrics::instanceReportToHumanReadableString);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

}
