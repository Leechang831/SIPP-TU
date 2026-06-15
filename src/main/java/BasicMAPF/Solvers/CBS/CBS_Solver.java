package BasicMAPF.Solvers.CBS;

import BasicMAPF.CostFunctions.I_SolutionCostFunction;
import BasicMAPF.CostFunctions.SOCCostFunction;
import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Solvers.*;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.AStarGAndH;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.DistanceTableAStarHeuristic;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.UnitCostsAndManhattanDistance;
import BasicMAPF.Solvers.AStar.RunParameters_AStar;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.*;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import BasicMAPF.Solvers.SIPP.SIPP;
import Environment.Metrics.InstanceReport;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class CBS_Solver extends A_Solver {

    /*  =  和MAPF实例相关的字段  =  */
    private MAPF_Instance instance;

    /*  =  和运行相关的字段 =  */

    /**
     * A {@link AStarGAndH heuristic} for the low level solver
     */
    private AStarGAndH aStarGAndH;

    /**
     * 给求解器的初始约束
     */
    private ConstraintSet initialConstraints;

    /**
     * Reused for each {@link CBS_Node}.
     */
    private ConstraintSet currentConstraints;

    /**
     * 求解器生成的节点{@link CBS_Node nodes}
     */
    private int generatedNodes;
    /**
     * 求解器扩展的节点{@link CBS_Node nodes}
     */
    private int expandedNodes;

    /*  =  和类实例相关的字段 =  */

    /**
     * OPEN表
     */
    public final I_OpenList<CBS_Node> openList;

    private final OpenListManagementMode openListManagementMode;
    /**
     * 解决单agv规划问题，如A*算法
     */
    private final I_Solver lowLevelSolver;
    /**
     *选择优化目标SOC或者makespan。。。
     */
    private final I_SolutionCostFunction costFunction;
    /**
     * 决定如何排序{@link #openList OPEN}
     */
    private final Comparator<? super CBS_Node> CBSNodeComparator;
    /**
     * 是否使用corridor reasoning，“Lijiaoyang论文，New Techniques for Pairwise Symmetry Breaking in Multi-Agent Path Finding”
     */
    private final boolean corridorReasoning;
    /**
     * 如果为true，他们能一起待在终点（仅限最后一步）
     */
    private final boolean sharedGoals;
    /**
     * 如果为true，他们能一起待在起点（开始阶段）
     */
    private final boolean sharedSources;

    private final int uncertainty;


    /* =构造器= */
    public CBS_Solver(I_Solver lowLeverSolver, I_OpenList<CBS_Node> openList, OpenListManagementMode openListManagementMode,
                      I_SolutionCostFunction costFunction, Comparator<? super CBS_Node> cbsNodeComparator, Boolean useCorridorReasoning,
                      Boolean sharedGoals, Boolean sharedSources, int uncertainPar){
        super.name = "CBS";
        this.lowLevelSolver = Objects.requireNonNullElseGet(lowLeverSolver, SIPP::new);
        this.openList = Objects.requireNonNullElseGet(openList, OpenListHeap::new);
        this.openListManagementMode = openListManagementMode != null ? openListManagementMode : OpenListManagementMode.AUTOMATIC;
        this.corridorReasoning = Objects.requireNonNullElse(useCorridorReasoning, false);
        clearOPEN();
        // 如果未提供costfunction，默认使用SOC
        this.costFunction = Objects.requireNonNullElse(costFunction, new SOCCostFunction());
        this.CBSNodeComparator = cbsNodeComparator != null ? cbsNodeComparator : new CBSNodeComparatorForcedTotalOrdering();
        this.sharedGoals = Objects.requireNonNullElse(sharedGoals, false);
        this.sharedSources = Objects.requireNonNullElse(sharedSources, false);
        this.uncertainty = uncertainPar;
    }


    /**
     * Default constructor.
     */
    public CBS_Solver() {
        this(null, null, null, null, null, null, null, null, 0);
    }

    public CBS_Solver(int uncertainPar){
        this(null, null, null, null, null, null, null, null, uncertainPar);
    }
    /* = 初始化 = */

    @Override
    protected void init(MAPF_Instance instance, RunParameters runParameters, int chooseHeuristic) {
        super.init(instance, runParameters, chooseHeuristic);
        this.initialConstraints = Objects.requireNonNullElseGet(runParameters.constraints, ConstraintSet::new);
        this.currentConstraints = new ConstraintSet();
        this.generatedNodes = 0;
        this.expandedNodes = 0;
        this.instance = instance;
        if(this.uncertainty > 0){
            this.aStarGAndH = this.lowLevelSolver instanceof SpaceTimeAstar ?
                    new DistanceTableAStarHeuristic(new ArrayList<>(this.instance.agents), this.instance.map, chooseHeuristic) : null;
        }

    }

    /*= algorithm =*/

    /**
     * 实现CBS算法
     */

    protected Solution runAlgorithm(MAPF_Instance instance, RunParameters parameters){
        initOpen(Objects.requireNonNullElseGet(parameters.constraints, ConstraintSet::new));
        CBS_Node goal = mainLoop();
//        if (goal != null) {
//            printAllParentConstraints(goal);  // 打印从目标节点到根节点的所有约束
//        }
        return solutionFromGoal(goal);
    }

    private void printAllParentConstraints(CBS_Node targetNode) {
        CBS_Node currentNode = targetNode;  // 开始于目标节点
        System.out.println("Starting from target node, tracing back to the root:");
        int nodeCount = 0;

        // 第一次遍历：计算路径上的节点数
        while (currentNode != null) {
            if (currentNode.getAddedConstraint() != null) {
                nodeCount++;
            }
            currentNode = currentNode.getParent();  // 移动到父节点
        }

        currentNode = targetNode;  // 重新设置为目标节点开始第二次遍历

        while (currentNode != null) {  // 继续直到根节点，其父节点为null

            System.out.println(nodeCount + "\n" + currentNode.getSolution() + "\n");
            nodeCount--;

            currentNode = currentNode.getParent();  // 移动到父节点
        }
    }
    /**
     * 初始化OPEN表，插入根节点
     */
    private void initOpen(ConstraintSet initialConstraints){
        if(this.openListManagementMode == OpenListManagementMode.AUTOMATIC ||
                this.openListManagementMode == OpenListManagementMode.AUTO_INIT_MANUAL_CLEAR){
            addToOpen(generateRoot(initialConstraints));
        }
    }

    /**
     * 创建一个根节点
     */
    private CBS_Node generateRoot(ConstraintSet initialConstraints){
        Solution solution = new Solution();
        //对于每个agent，添加其计划到solution
        for(Agent agent : this.instance.agents){
            solution = solveSubproblem(agent, solution, initialConstraints);
            if(solution == null){
                return null;
            }
        }
        return new CBS_Node(solution, costFunction.solutionCost(solution));
    }

    private CBS_Node mainLoop(){

        while(!openList.isEmpty() && !checkTimeout()){
            CBS_Node node = openList.poll();

            // verify solution (find conflicts)
            I_ConflictManager cat = getConflictManagerFor(node);
            A_Conflict selectedConflict = cat.selectConflict();
            node.setSelectedConflict(selectedConflict);
//            Map<Agent, Integer> waitingTime = cat.getArbitraryWaitingTime(selectedConflict);
            if(isGoal(node)){
                return node;
            }
            else {
//                expandNode(node, waitingTime);
                expandNode(node);
            }
        }

        return null;
    }


    /**
     * 当一个节点第一次生成时，它被赋予与其父节点相同的。
     * 只有当该节点稍后从{@link#openList}中退出队列时，我们才会更新表。
     * @param node
     * @return
     */
    // TODO: 2024/1/14 调好后修改corridorConflictManager
    private I_ConflictManager getConflictManagerFor(CBS_Node node){
//        I_ConflictManager cat = this.corridorReasoning ?
//                new CorridorConflictManager(buildConstraintSet(node,null), this.instance) :
//                new ConflictManager(null, this.sharedGoals, this.sharedSources);
        I_ConflictManager cat = new ConflictManager(null, this.sharedGoals, this.sharedSources);
        for (SingleAgentPlan plan :
                node.getSolution()) {
            cat.addPlan(plan);
        }
        return cat;
    }

    private boolean isGoal(CBS_Node node){
        return node.selectedConflict == null;
    }

    private void expandNode(CBS_Node node){
        this.expandedNodes++;

//        Constraint[] constraints = node.selectedConflict.getPreventingConstraints();
        Constraint[] constraints = node.selectedConflict.getPreventingRangeConstraints();
//        if(waitingTime != null){
//            int leftWaitingTime = node.selectedConflict instanceof VertexConflict ? waitingTime.get(constraints[0].agent) : 1;
//            int rightWaitingTime = node.selectedConflict instanceof VertexConflict ? waitingTime.get(constraints[1].agent) : 1;
//            constraints[0].setWaitingTime(leftWaitingTime);
//            constraints[1].setWaitingTime(rightWaitingTime);
//        }

        //为左子级创建数据结构的副本，同时在右子级重用父级的数据结构。
        node.leftChild = generateNode(node, constraints[0], true);
        node.rightChild = generateNode(node, constraints[1], false);

        addToOpen(node.leftChild);
        addToOpen(node.rightChild);
    }

    /**
     * 将节点添加到｛@link openList OPEN｝。如果存在重复节点，则保留成本较低的节点。
     * @param node
     * @return
     */
    private boolean addToOpen(CBS_Node node){
        if(node == null){
            //低级别遇到超时（在这种情况下，我们也会很快超时），或者低级别无法解决（在这种情形下，我们修剪此节点并继续）。
            return false;
        }
        return openList.add(node);
    }

    private CBS_Node generateNode(CBS_Node parent, Constraint constraint, boolean copyDatastructures){
        Agent agent = constraint.agent;

        Solution solution = parent.solution;

        if(copyDatastructures){
            solution = new Solution(solution);

    }
        //修改此节点
        //将代理的当前计划替换为空计划，以便低级别不会尝试继续现有计划。
        //此外，我们不希望重用（修改）SingleAgentPlan对象，因为它们是由我们不想修改的其他Solution对象指向的。
        solution.putPlan(new SingleAgentPlan(agent));

        //底层应该更新解决方案，所以这是对与解决方案相同的对象的引用。我们这样做是为了重用Solution对象，而不是创建额外的对象。
        Solution agentSolution = solveSubproblem(agent, solution, buildConstraintSet(parent, constraint));
        if(agentSolution == null){
            return null;
        }

        //如果底层没有更新它所提供的解决方案对象，这将确保我们保留其他代理的计划，并添加重新计划的代理的新计划
        solution.putPlan(agentSolution.getPlanFor(agent));

        return new CBS_Node(solution, costFunction.solutionCost(solution), constraint, parent);
    }

    /**
     *当求解一个新节点时，你需要一组应用于它的约束。为了节省内存，这个集是通过爬上CT并收集所有添加的约束来当场创建的
     * @param parentNode
     * @param newConstraint
     * @return
     */
    private ConstraintSet buildConstraintSet(CBS_Node parentNode, Constraint newConstraint){
        this.currentConstraints.clear();
        ConstraintSet constraintSet = this.currentConstraints;
        //首先添加我们被要求启动求解器的所有约束（因此不在CT中）
        constraintSet.addAll(initialConstraints);

        CBS_Node currentNode = parentNode;
        while(currentNode.addedConstraint != null){ //将会跳过根节点（没有约束）
            constraintSet.add(currentNode.addedConstraint);
            currentNode = currentNode.parent;
        }
        if(newConstraint != null){
//            constraintSet.clearOldConstraints();
            constraintSet.add(newConstraint);
//            constraintSet.addNewConstraints(newConstraint);
        }
        return constraintSet;
    }
    /**
     * solve a single agent sub-problem
     * @param agent
     * @param currentSolution
     * @param constraints
     * @return a solution to a single agent sub-problem. Typically the same object as current Solution, after being modified.
     */
    private Solution solveSubproblem(Agent agent, Solution currentSolution, ConstraintSet constraints) {
        InstanceReport instanceReport = new InstanceReport();
        RunParameters subproblemParameters = getSubproblemParameters(currentSolution, constraints, instanceReport, agent);
        Solution subproblemSolution = this.lowLevelSolver.solve(this.instance.getSubproblemFor(agent), subproblemParameters, chooseHeuristic);
        digestSubproblemReport(instanceReport);
        return subproblemSolution;
    }

    private RunParameters getSubproblemParameters(Solution currentSolution, ConstraintSet constraints, InstanceReport instanceReport, Agent agent){
        //如果在求解一个节点时已经有一个超时，我们将得到一个负的剩余时间，这将被解释为“使用默认超时”。在这种情况下，我们应该给求解器0时间进行求解。
        long timeLeftToTimeout = Math.max(super.maximumRuntime - (System.nanoTime()/1000000 - super.startTime), 0);
        RunParameters subproblemParameters = new RunParameters(timeLeftToTimeout, constraints, instanceReport, currentSolution);
        if(this.lowLevelSolver instanceof SpaceTimeAstar){ // upgrades to a better heuristic
            RunParameters_AStar astarSbuproblemParameters = new RunParameters_AStar(subproblemParameters, this.aStarGAndH);
            SingleUseConflictAvoidanceTable cat = new SingleUseConflictAvoidanceTable(currentSolution, agent);
            cat.sharedGoals = this.sharedGoals;
            cat.sharedSources = this.sharedSources;
            astarSbuproblemParameters.conflictAvoidanceTable = cat;
            subproblemParameters = astarSbuproblemParameters;
        }
        return subproblemParameters;
    }

    private Solution solutionFromGoal(CBS_Node goal){
        if(goal == null){
            return null;
        }
        else{
            return goal.solution;
        }
    }

    private void clearOPEN(){
        if(this.openListManagementMode == OpenListManagementMode.AUTOMATIC ||
                this.openListManagementMode == OpenListManagementMode.MANUAL_INIT_AUTO_CLEAR){
            openList.clear();
        }
    }

    @Override
    protected void writeMetricsToReport(Solution solution) {
        super.writeMetricsToReport(solution);
        super.instanceReport.putStringValue(InstanceReport.StandardFields.instanceName, this.instance.extendedName);
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.numAgents, this.instance.agents.size());
        super.instanceReport.putStringValue(InstanceReport.StandardFields.solver, this.name + " with " + this.lowLevelSolver.name());
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.generatedNodes, this.generatedNodes);
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.expandedNodes, this.expandedNodes);
        if(solution != null){
            super.instanceReport.putStringValue(InstanceReport.StandardFields.solutionCostFunction, costFunction.name());
            super.instanceReport.putFloatValue(InstanceReport.StandardFields.solutionCost, solution.sumIndividualCosts());
            super.instanceReport.putIntegerValue(InstanceReport.StandardFields.numOfConflicts, solution.sumOfConflicts());
        }
    }

    @Override
    protected void releaseMemory() {
        clearOPEN();
        this.initialConstraints = null;
        this.currentConstraints = null;
        this.instance = null;
        this.aStarGAndH = null;
    }

    /*内部类和接口*/
    private class CBS_Node implements Comparable<CBS_Node>{

        /**
         * 此节点中的solution。对于每个非根节点，此solution是在重新路由（low level） an agent去解决conflict
         */
        private Solution solution;
        /**
         * cost of solution
         */
        private float solutionCost;
        /**
         * 添加到节点中的约束
         */
        private Constraint addedConstraint;
        /**
         *a conflict,通过子节点中的新约束去解决
         */
        private A_Conflict selectedConflict;

        /**
         * 需要在节点上强制执行总排序，这是使节点扩展完全具有确定性所必需的。那个
         也就是说，如果所有平局打破方法仍然导致相等，则平局打破用于使用serialID。
         */

        private final int serialID = CBS_Solver.this.generatedNodes++;

        /* = CBS Tree Branch = */

        /**
         * 父节点
         */
        private CBS_Node parent;

        private CBS_Node leftChild;

        private CBS_Node rightChild;

        /* = 构造器 = */

        /**
         * 根节点构造器
         * @param solution 所有agent的初始化solution
         * @param solutionCost solution总代价
         */
        public CBS_Node(Solution solution, float solutionCost) {
            this.solution = solution;
            this.solutionCost = solutionCost;
            this.parent = null;
        }

        /**
         * 非根节点构造器
         */
        public CBS_Node(Solution solution, float solutionCost, Constraint addedConstraint, CBS_Node parent) {
            this.solution = solution;
            this.solutionCost = solutionCost;
            this.addedConstraint = addedConstraint;
            this.parent = parent;
        }

        /* = 当扩展一个节点 = */

        /**
         * 设置选择的冲突
         * @param selectedConflict
         */
        public void setSelectedConflict(A_Conflict selectedConflict){
            this.selectedConflict = selectedConflict;
        }


        /* =getters= */
        public Solution getSolution() {
            return solution;
        }

        public float getSolutionCost() {
            return solutionCost;
        }

        public Constraint getAddedConstraint() {
            return addedConstraint;
        }

        public A_Conflict getSelectedConflict() {
            return selectedConflict;
        }

        public CBS_Node getParent() {
            return parent;
        }

        public CBS_Node getLeftChild() {
            return leftChild;
        }

        public CBS_Node getRightChild() {
            return rightChild;
        }

        @Override
        public int compareTo(CBS_Node o) {
            return Objects.compare(this, o, CBS_Solver.this.CBSNodeComparator); //return (a == b) ? 0 :  c.compare(a, b);
        }
    }

    public static class CBSNodeComparatorForcedTotalOrdering implements Comparator<CBS_Node>{

        private static final Comparator<CBS_Node> costComparator = Comparator.comparing(CBS_Node::getSolutionCost);

        @Override
        public int compare(CBS_Node o1, CBS_Node o2) {
            if(Math.abs(o1.getSolutionCost() - o2.getSolutionCost()) < 0.1){
                //如果仍然相等，我们将较小ID（旧节点）（任意）的平局打破，以强制进行总排序并保持确定性
                return o2.serialID - o1.serialID;
            }else{
                return costComparator.compare(o1, o2);
            }
        }
    }


    public enum OpenListManagementMode{
        /**
         * 将自动处理OPEN表。这是标准操作模式。
         * 求解器将在每次运行前后清除OPEN表｛@link CBS_Node节点｝初始化OPEN。
         * 并在每次运行开始时使用单个根节点初始化OPEN表
         */
        AUTOMATIC,
        /**
         * 将自动初始化OPEN，但在运行之前或之后清除它将由手动控制。
         */
        AUTO_INIT_MANUAL_CLEAR,
        /**
         * 不会初始化OPEN（假设它已经初始化），但会在运行后清除它。
         */
        MANUAL_INIT_AUTO_CLEAR,
        /**
         * 不会初始化OPEN（假设它已经初始化）。不会自动清除OPEN。
         */
        MANUAL
    }
}
