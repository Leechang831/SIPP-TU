package BasicMAPF.Solvers.AStar;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.Enum_MapLocationType;
import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Instance.Maps.I_Map;
import BasicMAPF.Solvers.*;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.AStarGAndH;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.UnitCostsAndManhattanDistance;
import BasicMAPF.Solvers.AStar.GoalConditions.I_AStarGoalCondition;
import BasicMAPF.Solvers.AStar.GoalConditions.SingleTargetCoordinateGoalCondition;
//import BasicMAPF.Solvers.AStar.GoalConditions.VisitedTargetAStarGoalCondition;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.I_ConflictAvoidanceTable;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import Environment.Metrics.InstanceReport;
import com.google.common.hash.HashCode;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;


import java.util.*;

/**
 * 底层用时空A*算法
 */
public class SpaceTimeAstar extends A_Solver {

    protected static final int DEFAULT_PROBLEM_START_TIME = 0;

    private final Comparator<AStarState> stateFComparator = new TieBreakingForLessConflictsAndHigherG();
    public static final Comparator<AStarState> equalStatesDiscriminator = new TieBreakingForLowerGAndLessConflicts();

    public boolean agentsStayAtGoal;  //agents在目标点

    protected ConstraintSet constraints;

    protected AStarGAndH gAndH;

    protected final I_OpenList<AStarState> openList = new OpenListTree<>(stateFComparator);

    protected final Set<AStarState> closed = new HashSet<>();

    protected Agent agent;

    protected I_Map map;

    protected SingleAgentPlan existingPlan;


    protected Solution existingSolution;

    private I_ConflictAvoidanceTable conflictAvoidanceTable;

    public I_Coordinate sourceCoor;

    public I_Coordinate targetCoor;

    public I_AStarGoalCondition goalCondition;

    /**
     * Not real-world time. The problem's start time.
     */
    protected int problemStartTime;

    /**
     * cbstu问题的范围时间
     */


    protected int expandedNodes;
    protected int generatedNodes;

    protected float fBudget;

    public SpaceTimeAstar(){
        this(null);
    }

    public SpaceTimeAstar(Boolean agentsStayAtGoal){
        super.name = "Astar";
        this.agentsStayAtGoal = Objects.requireNonNullElse(agentsStayAtGoal, true);
    }

    /* = set up = */

    protected void init(MAPF_Instance instance, RunParameters runParameters, int chooseHeuristic) {
        super.init(instance, runParameters, chooseHeuristic);
        this.constraints = runParameters.constraints == null ? new ConstraintSet() : runParameters.constraints;
        this.agent = instance.agents.get(0);
        this.map = instance.map;
        if(runParameters.existingSolution != null){
            this.existingSolution = runParameters.existingSolution;
            if(runParameters.existingSolution.getPlanFor(this.agent) != null){
                this.existingPlan = runParameters.existingSolution.getPlanFor(this.agent);
                this.problemStartTime = this.existingPlan.getEndTime();
            }
            else{
                this.existingPlan = new SingleAgentPlan(this.agent);
                this.existingSolution.putPlan(this.existingPlan);
                this.problemStartTime = DEFAULT_PROBLEM_START_TIME;
            }
        }
        else{
            //构建一个新的空的solution,with新的空的计划
            this.existingSolution = new Solution();
            this.existingPlan = new SingleAgentPlan(this.agent);
            this.existingSolution.putPlan(this.existingPlan);
        }

        if(runParameters instanceof RunParameters_AStar parameters && ((RunParameters_AStar) runParameters).problemStartTime >= 0){
            this.problemStartTime = parameters.problemStartTime;
        }

        if(runParameters instanceof RunParameters_AStar parameters &&((RunParameters_AStar) runParameters).conflictAvoidanceTable != null){
            this.conflictAvoidanceTable = parameters.conflictAvoidanceTable;
        }

        //否则保留已初始化的值
        if(runParameters instanceof RunParameters_AStar parameters){
            this.sourceCoor = parameters.sourceCoor != null ? parameters.sourceCoor : agent.source;
            this.targetCoor = parameters.targetCoor != null ? parameters.targetCoor : agent.target;
        }
        else{
            this.sourceCoor = agent.source;
            this.targetCoor = agent.target;
        }

        if(runParameters instanceof RunParameters_AStar parameters && parameters.goalCondition != null){
            this.goalCondition = parameters.goalCondition;
        }
        else{
            this.goalCondition = new SingleTargetCoordinateGoalCondition(this.targetCoor);
        }

        if(runParameters instanceof RunParameters_AStar parameters && ((RunParameters_AStar) runParameters).heuristicFunction != null){
            this.gAndH = parameters.heuristicFunction;
        }
        else{
            this.gAndH = new UnitCostsAndManhattanDistance(this.targetCoor);
        }

        if (! this.gAndH.isConsistent()){
            throw new IllegalArgumentException("Support for inconsistent heuristic is not implemented.");
        }

        if(runParameters instanceof RunParameters_AStar parameters){
            this.fBudget = parameters.fBudget;
        }
        else{
            this.fBudget = Float.POSITIVE_INFINITY;
        }

        this.expandedNodes = 0;
        this.generatedNodes = 0;
    }

    /**
     * A*算法
     */

    @Override
    protected Solution runAlgorithm(MAPF_Instance instance, RunParameters parameters) {
        return solveAStar();
    }

    protected Solution solveAStar(){

        //特殊处理，当起点等于终点的时候
        if (sourceCoor.equals(targetCoor)) {
            System.out.println("起点等于终点，直接生成零路径");
            Move stay = new Move(agent, 1, new Pair(1, 1), map.getMapLocation(sourceCoor), map.getMapLocation(sourceCoor));
            SingleAgentPlan plan = new SingleAgentPlan(agent);
            plan.addMove(stay);
            existingSolution.putPlan(plan);
            return existingSolution;
        }

        //如果未能初始化OPEN，则无法按照定义解决问题（坏的约束？坏的现有计划？）
        if(!initOpen()){
            return null;
        }

        AStarState currentState;

        while((currentState = openList.poll()) != null){
            if(checkTimeout()){
                return null;
            }
            //如果我们已经超过fBudget，则提前停止
            if(currentState.getF() > fBudget){
                return null;
            }
            closed.add(currentState);

            if(isGoalState(currentState)){
                //检查在未来的某个时刻是否存在对目标位置的拒绝约束
                //这意味着我们不能在那里完成计划并永远呆在那里

                int firstRejectionAtLocationTime = agentsStayAtGoal ? constraints.rejectsEventually(currentState.move) : -1;
                //int firstRejectionAtLocationTime = -1;

                if(firstRejectionAtLocationTime == -1){
                    currentState.backTracePlan(this.existingPlan);
                    this.existingPlan.f =  currentState.getF();
                    this.existingPlan.numOfConflicts = currentState.getConflicts();
                    return this.existingSolution;
                }
                else{
                    expand(currentState);
                }
            }
            else{
                expand(currentState); //不生成closed和重复状态
            }
        }
        return null; // 没有目标状态（问题未解决）
    }
    /**
     * 初始化open表
     * OPEN没有像常见的那样使用单个根状态进行初始化。这是因为该解算器中的状态表示
     *（经典运算符），而不是｛@linkI_Location映射位置｝（传统状态）。
     *相反，OPEN（打开）是通过从起始位置开始的所有可能移动进行初始化的。
     * *@如果OPEN初始化成功，则返回true，否则为false。
     */

    protected boolean initOpen(){

        //如果已存在的计划不为空，从已存在计划的最后一次移动开始
        if(existingPlan.size() > 0){
            Move lastExistingMove = existingPlan.moveAt(existingPlan.getEndTime());

            //无法改变已经存在的计划，如果受到约束，也不能初始化open表
            if(constraints.rejects(lastExistingMove)){
                return false;
            }
            openList.add(new AStarState(existingPlan.moveAt(existingPlan.getEndTime()), null, 0, 0));
        }
        else{ //不存在计划

            I_Location sourceLocation = map.getMapLocation(this.sourceCoor);
            //可以移动到相邻位置或停留，除非这是NO_STOP位置，在这种情况下只能移动
            List<I_Location> neighborLocationsIncludingCurrent = new ArrayList<>(sourceLocation.outgoingEdges());
            if(sourceLocation.getType() != Enum_MapLocationType.NO_STOP){
                neighborLocationsIncludingCurrent.add(sourceLocation);
            }

            for(I_Location destination : neighborLocationsIncludingCurrent){

                int lowerBoundTime = (destination != sourceLocation ? sourceLocation.getOutgoingRangeTime().get(destination).get(0) : 1);
                int upperBoundTime = (destination != sourceLocation ? sourceLocation.getOutgoingRangeTime().get(destination).get(1) : 1);

                Pair pair = new Pair(problemStartTime + lowerBoundTime, problemStartTime + upperBoundTime);

                Move possibleMove = new Move(agent, problemStartTime + 1, pair, sourceLocation, destination);
                if(sourceLocation.equals(destination)){
                    possibleMove.isStayAtSource = true;
                }
                if(constraints.accepts(possibleMove)){ //move不被已存在的约束禁止
                    AStarState rootState = new AStarState(possibleMove, null, possibleMove.preLocation != possibleMove.curLocation ? this.gAndH.cost(possibleMove, this.chooseHeuristic) : 1, 0);
                    openList.add(rootState);
                }
            }
        }
        //如果没有一个根节点是有效的，那么OPEN将为空，因此未初始化。
        return !openList.isEmpty();
    }

    public void expand(@NotNull AStarState state){
        expandedNodes++;
        //可以移动到相邻位置或原地不动
        List<I_Location> neighborLocationsIncludingCurrent = new ArrayList<>(state.move.curLocation.outgoingEdges());
            //如果相邻节点中包括之前走过的节点，将其移除
//        neighborLocationsIncludingCurrent.remove(state.move.preLocation);
        //在约束后的时间范围没有必要做stop的动作。
        //这使得即使存在目标约束（无限约束），A*也是完全的
        boolean afterLastConstraint = state.move.pair.getLowerBound() > constraints.getLastConstraintTime();


//        Set<Constraint> currentConstraints = constraints.getRelatedConstraints(state.move.agent, neighborLocationsIncludingCurrent);
//
//        if (currentConstraints == null) {
//            state.waitingTime = 1;
//        } else {
//            int maxIdForTargetMatch = 0;
//            int maxWaitingTimeForTargetMatch = 1;
//            boolean isTargetMatchFound = false;
//
//            for (Constraint constraint : currentConstraints) {
//                if (state.move.agent.target.equals(constraint.location.getCoordinate())) {
//                    // 如果约束的位置与agent目标位置相同
//                    if (constraint.getUniqueID() > maxIdForTargetMatch) {
//                        maxIdForTargetMatch = constraint.getUniqueID();
//                        maxWaitingTimeForTargetMatch = constraint.waitingTime;
//                    }
//                    isTargetMatchFound = true;
//                }
//            }
//
//            // 如果找到了目标位置匹配的约束
//            if (isTargetMatchFound) {
//                state.waitingTime = maxWaitingTimeForTargetMatch;
//            } else {
//                // 如果没有找到目标位置匹配的约束，选择ID最大的约束的waitingTime
//                int maxId = 0;
//                int maxWaitingTime = 1;
//                for (Constraint constraint : currentConstraints) {
//                    if (constraint.getUniqueID() > maxId) {
//                        maxId = constraint.getUniqueID();
//                        maxWaitingTime = constraint.waitingTime;
//                    }
//                }
//                state.waitingTime = maxWaitingTime;
//            }
//        }

        //如果不是最后一个约束时间并且这个位置不是nostop，将其添加到可以移动到的相邻位置集合
        if(!afterLastConstraint && !state.move.curLocation.getType().equals(Enum_MapLocationType.NO_STOP)){
            neighborLocationsIncludingCurrent.add(state.move.curLocation);
        }

        for(I_Location destination: neighborLocationsIncludingCurrent){
            //给最后一个约束时间之后的所有移动相同的时间，使它们相等。稍后将计划修补到正确的时间
            //在这边timenow都设为了一样的，在后面backtraceplan中修正了


//                if(constraints.getConstraintInfo(destination) != null){
//                    for(Constraint constraint : constraints.getConstraintInfo(destination)){
//                        if(this.move.agent.equals(constraint.agent) && constraint.preLocation == null){
//                            this.waitingTime = constraint.waitingTime;
//                        }
//                    }
//                }
                state.waitingTime = 1;


            int lowerBoundTime = (destination != state.move.curLocation ? state.move.curLocation.getOutgoingRangeTime().get(destination).get(0) : state.waitingTime);
            int upperBoundTime = (destination != state.move.curLocation ? state.move.curLocation.getOutgoingRangeTime().get(destination).get(1) : state.waitingTime);

            Pair pair = new Pair(lowerBoundTime + state.move.pair.getLowerBound(), upperBoundTime + state.move.pair.getUpperBound());
            Move possibleMove = new Move(state.move.agent, !afterLastConstraint ? state.move.timeNow + 1 : state.move.timeNow, pair,
                    state.move.curLocation, destination);

            //如果前一个位置=后一个位置并且isStaySource为true，说明还在起点
            if(possibleMove.preLocation.equals(possibleMove.curLocation) && state.move.isStayAtSource){
                possibleMove.isStayAtSource = true;
            }

            //移动不受现有约束限制
            if(constraints.accepts(possibleMove)){
                AStarState child = new AStarState(possibleMove, state,
                        state.g + (possibleMove.preLocation != possibleMove.curLocation ? SpaceTimeAstar.this.gAndH.cost(possibleMove, chooseHeuristic) : state.waitingTime),
                        state.conflicts + numConflicts(possibleMove));
                addToOpenList(child);
            }
        }
    }

    public boolean isMoveToTarget(Move possibleMove){
        return possibleMove.curLocation.getCoordinate().equals(targetCoor);
    }

    protected int numConflicts(Move move){
        return conflictAvoidanceTable == null ? 0 : conflictAvoidanceTable.numConflicts(move, false);
    }

    protected void addToOpenList(@NotNull AStarState state) {
        AStarState existingState;
        if (closed.contains(state)) { // state visited already
            // TODO for inconsistent heuristics -
            //  if the new one has a lower f, remove the old one from closed and add the new one to open
        } else if (null != (existingState = openList.get(state))) { //an equal state is waiting in open
            //keep the one with min G
            state.keepTheStateWithMinG(state, existingState); //O(LOGn)
        } else { // it's a new state
            openList.add(state);
        }
    }

    private boolean isGoalState(AStarState state){
        return this.goalCondition.isAGoal(state);
    }

    protected void writeMetricsToReport(Solution solution) {
        super.writeMetricsToReport(solution);

        if(instanceReport != null){
            instanceReport.putIntegerValue(InstanceReport.StandardFields.expandedNodesLowLevel, this.expandedNodes);
            instanceReport.putIntegerValue(InstanceReport.StandardFields.generatedNodesLowLevel, this.generatedNodes);
        }
    }

    protected void releaseMemory() {
        super.releaseMemory();
        this.constraints = null;
        this.gAndH = null;
        this.instanceReport = null;
        this.openList.clear();
        this.closed.clear();
        this.agent = null;
        this.map = null;
        this.existingSolution = null;
        this.existingPlan = null;
        this.conflictAvoidanceTable = null;
        this.sourceCoor = null;
        this.targetCoor = null;
        this.goalCondition = null;
    }

    /* = inner class = */
    public class AStarState implements Comparable<AStarState>{

        /**
         * 需要在节点上强制完全排序，这是使节点展开完全确定所必需的。也就是说，
         * 如果所有的打破对称性方法仍然导致相等，则使用串行ID。
         */
        public final int serialID = SpaceTimeAstar.this.generatedNodes++;

        public final Move move;

        protected final AStarState prev;

        public final float g;

        protected final float h;

        protected final int conflicts;

//        public final boolean visitedTarget;


        public AStarState(Move move, AStarState prevState, float g, int conflicts){
            this.move = move;
            this.prev = prevState;
            this.g = g;
            this.conflicts = conflicts;

            this.h = calcH();
        }


        /*  = getters = */
        public Move getMove(){
            return move;
        }

        public AStarState getPrev(){
            return prev;
        }

//        public float getG() {
//            return g;
//        }

        public int getConflicts(){
            return conflicts;
        }

        public int waitingTime;
        public float getF(){
            return g + h;
        }
        private float calcH() {
            return SpaceTimeAstar.this.gAndH.getH(this);
        }





        private void keepTheStateWithMinG(AStarState newState, AStarState existingState){
            //决定保持哪种状态
            openList.keepOne(existingState, newState, SpaceTimeAstar.equalStatesDiscriminator);
        }

        public SingleAgentPlan backTracePlan(SingleAgentPlan existingPlan){
            List<Move> moves = new ArrayList<>();
            AStarState currentState = this;
            while(currentState != null){
                moves.add(currentState.move);
                currentState = currentState.prev;
            }
            Collections.reverse(moves); //对move重新排序

            for (int i = 1; i < moves.size(); i++) {
                Move prevMove = moves.get(i - 1);
                Move currMove = moves.get(i);
                if(currMove.timeNow != prevMove.timeNow + 1){
                    moves.set(i, new Move(currMove.agent, prevMove.timeNow + 1, currMove.pair, currMove.preLocation, currMove.curLocation)); //替换元素
                }
            }

            //如果在解决之前有一个现有的计划，那么我们从它的最后一步开始，不想重复它。
            if(existingPlan.size() > 0){
                moves.remove(0);
            }
            existingPlan.addMoves(moves);
            return existingPlan;
        }


        /**
         * equality is determined by location (current), and time.
         * @param o {@inheritDoc}
         * @return {@inheritDoc}
         */
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof AStarState that)) return false;

            if (!move.pair.equals(that.move.pair)) return false;
//            if(visitedTarget != that.visitedTarget) return false;
            return move.curLocation.equals(that.move.curLocation);
        }

        @Override
        public int hashCode() {
            int result = move.curLocation.hashCode();
            result = 31 * result + move.pair.hashCode();
//            result = 31 * result + (visitedTarget ? 1 : 0);
            return result;
        }

        @Override
        public int compareTo(@NotNull AStarState o) {
            return stateFComparator.compare(this, o);
        }

        @Override
        public String toString() {
            return "AStarState{" +
                    "serialID=" + serialID +
                    ", g=" + g +
                    ", h=" + h +
                    ", conflicts=" + conflicts +
                    ", plan=\n" + this.backTracePlan(new SingleAgentPlan(this.move.agent)).toString() +
                    '}';
        }
    }

//    protected boolean visitedTarget(@Nullable AStarState prevState, boolean isMoveToTargetLocation){
//        return goalCondition instanceof VisitedTargetAStarGoalCondition &&
//                (isMoveToTargetLocation || (prevState != null && prevState.visitedTarget));
//    }

//    protected int getG(@Nullable AStarState prev, Move move){
//        return prev != null ? prev.g + gAndH.cost(move)
//    }

    /**
     * 为了给open表排序
     */

    private static class TieBreakingForLessConflictsAndHigherG implements Comparator<AStarState>{

        private static final Comparator<AStarState> fComparator = Comparator.comparing(AStarState::getF); //通过::访问构造方法

        @Override
        public int compare(AStarState o1, AStarState o2) {
            if(Math.abs(o1.getF() - o2.getF()) < 0.1){ //floats相等
                //如果f值相等，我们认为冲突较少的状态更好。
                if(o1.conflicts == o2.conflicts){
                    //如果在冲突中相等，我们就为更高的g打破对称性。因此，我们想返回一个负数
                    //整数，如果o1.g大于o2.g
                    if(o2.g == o1.g){
                        //如果仍然相等，我们将较小ID（旧节点）（任意）的平局打破，以强制进行总排序并保持确定性
                        return o1.serialID - o2.serialID;
                    }
                    else{
                        return (int)(o2.g - o1.g); //higher g is better
                    }
                }
                else{
                    return o1.conflicts - o2.conflicts; // less conflict is better
                }
            }
            else{
                return fComparator.compare(o1, o2);
            }
        }
    }

    /**
     * 用于决定在两个相等的打开状态之间保持哪个状态。
     */
    private static class TieBreakingForLowerGAndLessConflicts implements Comparator<AStarState>{

        @Override
        public int compare(AStarState o1, AStarState o2) {
            //如果f（）是单调非递减的，我们就永远不会找到一个G低于的新状态
            //在开放状态下存在的平等状态。
            //因此，如果o1.g大于o2.g，我们希望返回一个正整数。
            //如果g=状态时间，则g在实践中应该相等，并且状态相等也由状态时间定义。
            if (o2.g == o1.g){
                if(o1.conflicts == o2.conflicts){
                    return o1.serialID - o2.serialID;
                }
                else{
                    return o1.conflicts - o2.conflicts; // less conflicts is better
                }

            }
            else {
                return (int)(o1.g - o2.g); //lower g is better
            }
        }
    }
}
