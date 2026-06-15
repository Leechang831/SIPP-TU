package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.*;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;

import java.util.*;

public class ConflictManager implements I_ConflictManager{

//    private final Set<A_Conflict> allConflicts;
    private final SortedSet<A_Conflict> allConflicts;

//    private final PriorityQueue<A_Conflict> allConflicts;

    Comparator<A_Conflict> comparator = new MyComparator();


    /**
     **TimeLocationTables映射：
     *1.到相关agent的时间和地点
     *2.所有时间单位的位置
     *3.目标到agent的位置和时间
     */

    public final TimeLocationTables timeLocationTables;

    public final Map<Agent, SingleAgentPlan> agentPlans; //将agent与agent计划映射

//    public  Map<Agent, Integer> waitingtime; //用来计算冲突agent的任意等待时间
//
//    public Map<A_Conflict, HashMap<Agent, Pair>> conflictPair;

    /**
     * 选择冲突的策略
     */

    public final ConflictSelectionStrategy conflictSelectionStrategy;

    public boolean sharedGoals;
    public boolean sharedSources;


    public ConflictManager(ConflictSelectionStrategy conflictSelectionStrategy) {
        this(conflictSelectionStrategy, null, null);
    }

    public ConflictManager(ConflictSelectionStrategy conflictSelectionStrategy, Boolean sharedGoals, Boolean sharedSources) {

//        this.allConflicts = new PriorityQueue<>(new ConflictComparator());
        this.allConflicts = new TreeSet<>(comparator);
//        this.allConflicts = new HashSet<>();
        this.timeLocationTables = new TimeLocationTables();
        this.agentPlans = new HashMap<>();
//        this.waitingtime = new HashMap<>();
//        this.conflictPair = new HashMap<>();

        this.conflictSelectionStrategy = Objects.requireNonNullElseGet(conflictSelectionStrategy, MinTimeConflictSelectionStrategy::new);
        this.sharedGoals  = Objects.requireNonNullElse(sharedGoals, false);
        this.sharedSources  = Objects.requireNonNullElse(sharedSources, false);
    }

    public ConflictManager() {
        this(null, null, null);
    }

    public ConflictManager(ConflictManager other){
//        this.allConflicts = new PriorityQueue<>(new ConflictComparator());
        this.allConflicts = new TreeSet<>(comparator);
//        this.allConflicts = new HashSet<>();
        this.addConflicts(other.allConflicts);
        this.timeLocationTables = other.timeLocationTables.copy();
        this.agentPlans = new HashMap<>();
//        this.waitingtime = new HashMap<>();
//        this.conflictPair = new HashMap<>();
        this.agentPlans.putAll(other.agentPlans);
        this.conflictSelectionStrategy = other.conflictSelectionStrategy;
        this.sharedGoals = other.sharedGoals;
        this.sharedSources = other.sharedSources;
    }

    @Override
    public I_ConflictManager copy() {
        return new ConflictManager(this);
    }

    @Override
//    public Map<Agent, Integer> getArbitraryWaitingTime(A_Conflict conflict) {
//        if(conflict instanceof VertexConflict){
////            if(conflict.agent1.target.equals(conflict.location.getCoordinate()) || conflict.agent2.target.equals(conflict.location.getCoordinate())){
////                return null;
////            }
//            Pair pair1 = conflictPair.get(conflict).get(conflict.agent1);
//            Pair pair2 = conflictPair.get(conflict).get(conflict.agent2);
//            waitingtime.put(conflict.agent1, pair2.getUpperBound() - pair1.getLowerBound() + 1);
//            waitingtime.put(conflict.agent2, pair1.getUpperBound() - pair2.getLowerBound() + 1);
////            if(conflict.agent1.target.equals(conflict.location.getCoordinate())){
////                waitingtime.put(conflict.agent1, pair2.getUpperBound() - pair1.getLowerBound() + 1);
////                waitingtime.put(conflict.agent2, 1);
////            }
////            else if(conflict.agent2.target.equals(conflict.location.getCoordinate())){
////                waitingtime.put(conflict.agent1, 1);
////                waitingtime.put(conflict.agent2, pair1.getUpperBound() - pair2.getLowerBound() + 1);
////            }else{
////                waitingtime.put(conflict.agent1, pair2.getUpperBound() - pair1.getLowerBound() + 1);
////                waitingtime.put(conflict.agent2, pair1.getUpperBound() - pair2.getLowerBound() + 1);
////            }
//            return waitingtime;
//        }
//        return null;
//    }




    /* = add methods = */
    public void addPlan(SingleAgentPlan singleAgentPlan) {
        this.agentPlans.put(singleAgentPlan.agent, singleAgentPlan); // Updates if already exists
        this.addAgentNewPlan(singleAgentPlan);
    }

    private void addAgentNewPlan(SingleAgentPlan singleAgentPlan) {
        if ( singleAgentPlan == null ){ return; }

        //tu问题中此处的agentFirstMoveTime和goalTime仅仅代表move中的序列
        int agentFirstMoveTime = singleAgentPlan.getFirstMoveTime();
        int goalTime = singleAgentPlan.getEndTime();

        /*  Check for conflicts and Add timeLocations */
        //根据序号遍历move中元素

        //check first move
        I_Location sourceLocation = singleAgentPlan.moveAt(agentFirstMoveTime).preLocation;
        Agent agent = singleAgentPlan.agent;
        TimeLocationManage timeSourceLocation = new TimeLocationManage(new Pair(0, 0), sourceLocation, agent);
        this.checkAddConflictsByTimeLocation(timeSourceLocation, singleAgentPlan); // Checks for conflicts
        this.timeLocationTables.addTimeLocation(timeSourceLocation, singleAgentPlan);

        for (int time = agentFirstMoveTime; time <= goalTime; time++) {

            //合并等待时间检测冲突策略
            Move move = singleAgentPlan.moveAt(time);
            I_Location preLocation = move.preLocation;
            I_Location location = move.curLocation;
            Pair pair = move.pair;
//            Pair newPair = null;
//            if(preLocation == location){
//                if(time != agentFirstMoveTime){
//                    Move preMove = singleAgentPlan.moveAt(time - 1);
//                    newPair = new Pair(preMove.pair.getUpperBound() + 1, pair.getUpperBound());
//                    pair.setNewWaitingPair(newPair);
//                }else {
//                    newPair = new Pair(1, pair.getUpperBound());
//                    pair.setNewWaitingPair(newPair);
//                }
//            }
            TimeLocationManage timeLocation = new TimeLocationManage(pair, location, agent);

//            if(time != goalTime){
//                this.checkAddConflictsByTimeLocation(timeLocation, singleAgentPlan);// Checks for conflicts
//                this.timeLocationTables.addTimeLocation(timeLocation, singleAgentPlan);
//            }
            this.checkAddConflictsByTimeLocation(timeLocation, singleAgentPlan);// Checks for conflicts
            this.timeLocationTables.addTimeLocation(timeLocation, singleAgentPlan);
            this.timeLocationTables.addGoalLocation(timeLocation, singleAgentPlan);

        }

        // Checks for conflicts and add if exists. Adds the goal's timeLocation
        this.manageGoalLocationFromPlan(goalTime, singleAgentPlan);
    }

    private void manageGoalLocationFromPlan(int goalTime, SingleAgentPlan singleAgentPlan) {
        I_Location goalLocation = singleAgentPlan.moveAt(goalTime).curLocation;

        //如果不是sharedGoals，则把目标点的goalPair设置为[pair.lowerBound, +∞
        Pair goalPair = singleAgentPlan.moveAt(goalTime).pair;

        Agent agent = singleAgentPlan.agent;
        TimeLocationManage goalTimeLocation = new TimeLocationManage(goalPair, goalLocation, agent);

        /*  = Check if this agentAtGoal conflicts with other agents =   */
        //在这边处理agent1非目标点与agent2目标点的冲突，不可能存在两个agent的目标点为同一个点，所以不考虑此情况
//        this.checkAddSwappingConflictsWithGoal(goalPair, singleAgentPlan);
//
//        this.checkAddVertexConflictsWithGoal(goalTimeLocation, singleAgentPlan);

        /*  = Add goal timeLocation =  */
        this.timeLocationTables.addGoalTimeLocation(goalTimeLocation, singleAgentPlan);
    }

    private void checkAddVertexConflictsWithGoal(TimeLocationManage timeLocation, SingleAgentPlan singleAgentPlan){
        I_Location location = timeLocation.location;
        Agent agent = timeLocation.agent;
        // timeLocation为当前agent目标点的时间范围，所以要寻找非目标点哈希表中是否存在相同位置的agent，并检查他们的时间范围是否有交集
        Set<TimeAgentManage> pairAgentAtLocation = this.timeLocationTables.getPairAgentAtLocation(location);
        //Set<Agent> agentsAtTimeLocation = new HashSet<>();

        if(pairAgentAtLocation == null){ return; /* There are no agents at timeLocation */ }

        // Check if other plans are using this location after the agent arrived at goal
        //todo 风险，有交集的在前面时，如果满足条件会带着无交集的一起进去导致错误
        for (TimeAgentManage pairAgent : pairAgentAtLocation) {
            if(pairAgent.agent.equals(agent)){
                continue;
            }

            Pair maxUpperPair = new Pair(timeLocation.pair.getLowerBound(), Integer.MAX_VALUE);
            if(!checkInteraction(maxUpperPair, pairAgent.pair)){
                continue;
            }

            if (sharedGoals) {
                pairAgentAtLocation.remove(pairAgent);
            }
                // Adds if agent != agentAtTimeLocation
            this.addGoalVertexConflicts(timeLocation, agent, pairAgent);
        }

    }

    private void checkAddConflictsByTimeLocation(TimeLocationManage timeLocation, SingleAgentPlan singleAgentPlan) {
//        Set<Agent> agentsAtTimeLocation = this.timeLocationTables.getAgentsAtTimeLocation(timeLocation);
        Set<TimeAgentManage> timeAgentAtLocation = this.timeLocationTables.getAgentsAtTimeLocation(timeLocation);
        this.addVertexConflicts(timeLocation, singleAgentPlan.agent, timeAgentAtLocation);


        //判断agent1非目标点是否已经被其他agent占据并找到冲突
//        TimeAgentManage agentAtGoal = this.timeLocationTables.getAgentAtGoalTime(timeLocation.location);
//        if( agentAtGoal != null ){
//            // Adds a Vertex conflict if time at location is greater or equal to another agent time at goal
//            Pair maxUpperPair = new Pair(agentAtGoal.pair.getLowerBound(), Integer.MAX_VALUE);
//            if ( checkInteraction(maxUpperPair, timeLocation.pair)){
//                if (!(sharedGoals && timeLocation.pair.equals(singleAgentPlan.getEndPair()))){
//                    TimeLocationManage newGoalLocation = new TimeLocationManage(agentAtGoal.pair, timeLocation.location, agentAtGoal.agent);
//                    TimeAgentManage newPairAgent = new TimeAgentManage(timeLocation.pair, timeLocation.agent);
//                    this.addGoalVertexConflicts(newGoalLocation, agentAtGoal.agent, newPairAgent);
//                }
//            }
//        }

        /*      = Check for swapping conflicts =     */
        this.checkAddSwappingConflicts(timeLocation.pair, singleAgentPlan);
    }

    private void checkAddSwappingConflicts(Pair pair, SingleAgentPlan singleAgentPlan) {
        if( pair.getLowerBound() < 1){ return;}
        I_Location previousLocation = singleAgentPlan.moveBetween(pair).preLocation;
        I_Location nextLocation = singleAgentPlan.moveBetween(pair).curLocation;
        Set<TimeAgentManage> timeAgentsMovingToPrevLocations = this.timeLocationTables.targetIncludeLocation_timeAgent.get(previousLocation);
        //如果存在则说明当前agentmove的前一个节点等于另一个agentmove的目标点，或者这个点是agent2的目标点（放到mannagegoal里面处理）
        if ( timeAgentsMovingToPrevLocations == null){ return; }

        /* Add conflict with all the agents that:
            1. Coming from agent's moveAt(time).currLocation
            2. Going to agent's moveAt(time).prevLocation
        */
        for(TimeAgentManage timeAgent : timeAgentsMovingToPrevLocations){
            if(timeAgent.agent.equals(singleAgentPlan.agent)){
                continue;
            }

            //如果两者时间有交集并且它的目标点点是另一个agent的前一个点点
            if(checkInteraction(timeAgent.pair, pair) && this.agentPlans.get(timeAgent.agent).moveBetween(timeAgent.pair).preLocation.equals(nextLocation)){
                if(sharedSources && singleAgentPlan.moveBetween(pair).isStayAtSource &&
                        this.agentPlans.get(timeAgent.agent).moveBetween(pair).isStayAtSource){
                    continue;
                }

                int lowerIntersection = Math.max(pair.getLowerBound(), timeAgent.pair.getLowerBound());
                int upperIntersection = Math.min(pair.getUpperBound(), timeAgent.pair.getUpperBound());
                Pair pairSwappingConflict = new Pair(lowerIntersection, upperIntersection);
                // Create two conflicts
                EdgeConflict swappingConflict_addedAgentFirst = new EdgeConflict(  singleAgentPlan.agent,
                        timeAgent.agent,
                        nextLocation,
                        previousLocation,
                        pairSwappingConflict,
                        Enum_ConflictsType.STANDARD);

                EdgeConflict swappingConflict_addedAgentSecond = new EdgeConflict(  timeAgent.agent,
                        singleAgentPlan.agent,
                        previousLocation,
                        nextLocation,
                        pairSwappingConflict,
                        Enum_ConflictsType.STANDARD);


                // Add conflicts to both of the agents
                this.addConflict(swappingConflict_addedAgentFirst);
                this.addConflict(swappingConflict_addedAgentSecond);
            }
        }
//        for (Agent agentMovingToPrevPosition : agentsMovingToPrevLocations) {
//            if( agentMovingToPrevPosition.equals(singleAgentPlan.agent) ){ continue; /* Self Conflict */ }
//            if ( this.agentPlans.get(agentMovingToPrevPosition).moveAt(time).preLocation.equals(nextLocation)){
//                if(sharedSources && singleAgentPlan.moveAt(time).isStayAtSource &&
//                        this.agentPlans.get(agentMovingToPrevPosition).moveAt(time).isStayAtSource){
//                    continue;
//                }
//
//                // Create two conflicts
//                EdgeConflict swappingConflict_addedAgentFirst = new EdgeConflict(   singleAgentPlan.agent,
//                        agentMovingToPrevPosition,
//                        nextLocation,
//                        previousLocation,
//                        time);
//
//                EdgeConflict swappingConflict_addedAgentSecond = new EdgeConflict(  agentMovingToPrevPosition,
//                        singleAgentPlan.agent,
//                        previousLocation,
//                        nextLocation,
//                        time);
//
//
//                // Add conflicts to both of the agents
//                this.addConflict(swappingConflict_addedAgentFirst);
//                this.addConflict(swappingConflict_addedAgentSecond);
//            }
//        }
    }

    private void checkAddSwappingConflictsWithGoal(Pair pair, SingleAgentPlan singleAgentPlan) {
        if (pair.getLowerBound() < 1) {
            return;
        }
        I_Location previousLocation = singleAgentPlan.moveBetween(pair).preLocation;
        I_Location nextLocation = singleAgentPlan.moveBetween(pair).curLocation;
        Set<TimeAgentManage> timeAgentsMovingToPrevLocations = this.timeLocationTables.targetIncludeLocation_timeAgent.get(previousLocation);

        //如果存在则说明当前agentmove的前一个节点等于另一个agentmove的目标点
        if (timeAgentsMovingToPrevLocations == null) {
            return;
        }


        for (TimeAgentManage timeAgent : timeAgentsMovingToPrevLocations) {
            if (timeAgent.agent.equals(singleAgentPlan.agent)) {
                continue;
            }

            //如果两者时间有交集并且它的目标点点是另一个agent的前一个点点
            if (checkInteraction(timeAgent.pair, pair) && this.agentPlans.get(timeAgent.agent).moveBetween(timeAgent.pair).preLocation.equals(nextLocation)) {
                if (sharedSources && singleAgentPlan.moveBetween(pair).isStayAtSource &&
                        this.agentPlans.get(timeAgent.agent).moveBetween(pair).isStayAtSource) {
                    continue;
                }

                int lowerIntersection = Math.max(pair.getLowerBound(), timeAgent.pair.getLowerBound());
                int upperIntersection = Math.min(pair.getUpperBound(), timeAgent.pair.getUpperBound());
                Pair pairSwappingConflict = new Pair(lowerIntersection, upperIntersection);
                // Create two conflicts
                EdgeConflict swappingConflict_addedAgentFirst = new EdgeConflict(singleAgentPlan.agent,
                        timeAgent.agent,
                        nextLocation,
                        previousLocation,
                        pairSwappingConflict,
                        Enum_ConflictsType.STANDARD);

                EdgeConflict swappingConflict_addedAgentSecond = new EdgeConflict(timeAgent.agent,
                        singleAgentPlan.agent,
                        previousLocation,
                        nextLocation,
                        pairSwappingConflict,
                        Enum_ConflictsType.STANDARD);


                // Add conflicts to both of the agents
                this.addConflict(swappingConflict_addedAgentFirst);
                this.addConflict(swappingConflict_addedAgentSecond);
            }
        }
    }

    private void addVertexConflicts(TimeLocationManage timeLocation, Agent agent, Set<TimeAgentManage> timeAgentAtLocation) {
        if (timeAgentAtLocation == null){ return; }
        // skip the start location. It shouldn't have conflicts - either they are allowed or the instance is formed such
        // that they don't exist
        if (timeLocation.pair.getUpperBound() == 0 || timeLocation.pair.getLowerBound() == 0){ return;}

        for(TimeAgentManage timeAgent : timeAgentAtLocation){
            //如果两个时间范围没有交集, 说明也没冲突
            if(timeAgent.agent.equals(agent) || !checkInteraction(timeAgent.pair, timeLocation.pair)){
                continue;
            }
            SingleAgentPlan agentConflictsWithPlan = this.agentPlans.get(timeAgent.agent);
            SingleAgentPlan agentPlan = this.agentPlans.get(agent);

            // if they both enter a shared goal at the same time
            if(sharedGoals && timeAgent.agent.target.equals(agent.target) &&
            checkInteraction(agentConflictsWithPlan.getEndPair(), timeLocation.pair) &&
            checkInteraction(agentPlan.getEndPair(), timeLocation.pair)){
                continue;
            }
            //todo sharedGoals和sharedSources时候可能有问题
            // if they are both staying at source since the start, and they have the same source
            if(sharedSources && timeAgent.agent.source.equals(agent.source) &&
                    (agentConflictsWithPlan.getEndPair().getLowerBound() > timeLocation.pair.getUpperBound() ||
                            checkInteraction(agentConflictsWithPlan.getEndPair(), timeLocation.pair)) &&
            agentConflictsWithPlan.moveBetween(timeLocation.pair).isStayAtSource &&
            agentPlan.moveBetween(timeLocation.pair).isStayAtSource){
                continue;
            }

            //求解两者pair的交集
            int lowerIntersection = Math.max(timeLocation.pair.getLowerBound(), timeAgent.pair.getLowerBound());
            int upperIntersection = Math.min(timeLocation.pair.getUpperBound(), timeAgent.pair.getUpperBound());
            VertexConflict vertexConflict = new VertexConflict(agent,timeAgent.agent,timeLocation.location, new Pair(lowerIntersection, upperIntersection), Enum_ConflictsType.STANDARD);
            // Add conflict to both of the agents
            addConflict(vertexConflict);

//            HashMap<Agent, Pair> pairList = new HashMap<>();
//            pairList.put(agent, timeLocation.pair);
//            pairList.put(timeAgent.agent, timeAgent.pair);
//            conflictPair.put(vertexConflict, pairList);
        }
    }

    private void addGoalVertexConflicts(TimeLocationManage timeLocation, Agent agent, TimeAgentManage timeAgentAtLocation) {
        if (timeAgentAtLocation == null){ return; }
        // skip the start location. It shouldn't have conflicts - either they are allowed or the instance is formed such
        // that they don't exist
        if (timeLocation.pair.getUpperBound() == 0 || timeLocation.pair.getLowerBound() == 0){ return;}


        SingleAgentPlan agentConflictsWithPlan = this.agentPlans.get(timeAgentAtLocation.agent);
        SingleAgentPlan agentPlan = this.agentPlans.get(agent);
        // if they both enter a shared goal at the same time
        if(sharedGoals && timeAgentAtLocation.agent.target.equals(agent.target) &&
                checkInteraction(agentConflictsWithPlan.getEndPair(), timeLocation.pair) &&
                checkInteraction(agentPlan.getEndPair(), timeLocation.pair)){
            return;
        }
        //todo sharedGoals和sharedSources时候可能有问题
        // if they are both staying at source since the start, and they have the same source
        if(sharedSources && timeAgentAtLocation.agent.source.equals(agent.source) &&
                (agentConflictsWithPlan.getEndPair().getLowerBound() > timeLocation.pair.getUpperBound() ||
                        checkInteraction(agentConflictsWithPlan.getEndPair(), timeLocation.pair)) &&
                agentConflictsWithPlan.moveBetween(timeLocation.pair).isStayAtSource &&
                agentPlan.moveBetween(timeLocation.pair).isStayAtSource){
            return;
        }



        Pair maxUpperPair = new Pair(timeLocation.pair.getLowerBound(), Integer.MAX_VALUE);
        //求解两者pair的交集
        int lowerIntersection = Math.max(timeAgentAtLocation.pair.getLowerBound(), maxUpperPair.getLowerBound());
        int upperIntersection = Math.min(timeAgentAtLocation.pair.getUpperBound(), maxUpperPair.getUpperBound());
        VertexConflict vertexConflict = new VertexConflict(agent,timeAgentAtLocation.agent,timeLocation.location, new Pair(lowerIntersection, Integer.MAX_VALUE), Enum_ConflictsType.TARGET);
        // Add conflict to both of the agents
        addConflict(vertexConflict);

//        HashMap<Agent, Pair> pairList = new HashMap<>();
//        pairList.put(agent, timeLocation.pair);
//        pairList.put(timeAgentAtLocation.agent, timeAgentAtLocation.pair);
//        conflictPair.put(vertexConflict, pairList);

    }

    protected boolean addConflict(A_Conflict conflict) {
        return this.allConflicts.add(conflict);
    }

    protected boolean addConflicts(Collection<A_Conflict> conflicts) {
        boolean changed = false;
        for (A_Conflict conflict : conflicts) {
            changed |= this.addConflict(conflict);
        }
        return changed;
    }

//    public Set<A_Conflict> getAllConflicts(){
//        return this.allConflicts;
//    }

    public Set<A_Conflict> getAllConflicts(){
        return this.allConflicts;
    }
    //true为有交集，false为无交集
    public boolean checkInteraction(Pair pair1, Pair pair2){
        return !(pair1.getUpperBound() < pair2.getLowerBound() || pair1.getLowerBound() > pair2.getUpperBound());
    }


    private static class MyComparator implements Comparator<A_Conflict>{
        @Override
        public int compare(A_Conflict o1, A_Conflict o2) {
             if(o1.getType() == o2.getType()){
                 int result = o1.pair.getLowerBound() - o2.pair.getLowerBound();
                 if(result != 0){
                     return result;
                 }else{
                     int result2 = o1.pair.getUpperBound() - o2.pair.getUpperBound();
                     if(result2 != 0){
                         return result2;
                     }else {
                         if(o1.equals(o2) ){
                             return 0;
                         }else{
                             return 1;
                         }
                     }

                 }
             }else{
                return Integer.compare(o1.getType().ordinal(), o2.getType().ordinal());
             }


        }
    }

//    //不先处理目标冲突
//    private static class MyComparator implements Comparator<A_Conflict> {
//        @Override
//        public int compare(A_Conflict o1, A_Conflict o2) {
//
//            // type 相同，比 lowerBound
//            int lowerCompare = Integer.compare(o1.pair.getLowerBound(), o2.pair.getLowerBound());
//            if (lowerCompare != 0) {
//                return lowerCompare;
//            }
//
//            // lowerBound 相同，比 upperBound
//            int upperCompare = Integer.compare(o1.pair.getUpperBound(), o2.pair.getUpperBound());
//            if (upperCompare != 0) {
//                return upperCompare;
//            }
//
//            // upperBound 也相同，比对象本身（比如用 hashCode）
//            if (o1.equals(o2)) {
//                return 0;
//            }
//            return Integer.compare(o1.hashCode(), o2.hashCode());
//        }
//    }


    @Override
    public A_Conflict selectConflict() {
        return conflictSelectionStrategy.selectConflict(this.allConflicts);
    }


}
