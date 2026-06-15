package BasicMAPF.Solvers.SIPP;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.Enum_MapLocationType;
import BasicMAPF.Instance.Maps.I_ExplicitMap;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Instance.Maps.I_Map;
//import BasicMAPF.Solvers.AStar.GoalConditions.VisitedTargetAStarGoalCondition;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.*;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.RunParameters;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.Range;

import java.util.*;


public class SIPP extends SpaceTimeAstar{
    private Map<I_Location, List<Interval>> safeIntervalsByLocation;

    public SIPP() {
        super();
        super.name = "firstSIPP";
        super.name = "secondSIPP";
    }

    public record Interval(int start, int end) {
        public static final Interval DEFAULT_INTERVAL = new Interval(0, Integer.MAX_VALUE);
    }

    @Override
    protected void init(MAPF_Instance instance, RunParameters runParameters, int chooseHeuristic) {
        super.init(instance, runParameters, chooseHeuristic);
        if (runParameters instanceof RunParameters_SIPP parameters && parameters.safeIntervalsByLocation != null) {
            this.safeIntervalsByLocation = parameters.safeIntervalsByLocation;
        } else {
            this.safeIntervalsByLocation = vertexConstraintsToSafeTimeIntervals(this.constraints, this.agent);
        }

//        if (goalCondition instanceof VisitedTargetAStarGoalCondition) {
//            throw new IllegalArgumentException(goalCondition.getClass().getSimpleName() + " not currently supported in " + this.getClass().getSimpleName());
//        }
    }


    @Override
    protected boolean initOpen() {
        if (existingPlan.size() > 0) {
            Move lastExistingMove = existingPlan.moveAt(existingPlan.getEndTime());

            if (constraints.rejects(lastExistingMove)) {
                return false;
            }

            float existingPlanCost = existingPlan.getCost();

            //find the time interval for the last move
            List<Interval> intervals = getIntervalsForLocation(lastExistingMove.curLocation);
            Interval lastMoveInterval = null;
            for (Interval interval : intervals) {
                if (interval.start <= lastExistingMove.pair.getLowerBound() && interval.end >= lastExistingMove.pair.getUpperBound()) {
                    lastMoveInterval = interval;
                    break;
                }
            }
            openList.add(new AStarSIPPState(lastExistingMove, null, existingPlanCost, 0, lastMoveInterval));
        }else {


            I_Location sourceLocation = map.getMapLocation(this.sourceCoor);


            List<I_Location> neighborLocations = new ArrayList<>(sourceLocation.outgoingEdges());
            if (Objects.equals(sourceLocation.getCoordinate(), this.targetCoor)) {
                neighborLocations.add(sourceLocation);
            }

            for(I_Location destination : neighborLocations){


                int lowerBoundTime = sourceLocation.getOutgoingRangeTime().get(destination).get(0);
                int upperBoundTime = sourceLocation.getOutgoingRangeTime().get(destination).get(1);

                Pair pair = new Pair(problemStartTime + lowerBoundTime, problemStartTime + upperBoundTime);
                Move possibleMove = new Move(agent, problemStartTime + 1, pair, sourceLocation, destination);
                if(sourceLocation.equals(destination)){
                    possibleMove.isStayAtSource = true;
                }

                AStarSIPPState rootState = new AStarSIPPState(possibleMove, null, this.gAndH.cost(possibleMove, this.chooseHeuristic), 0, null);
                moveToNeighbor(rootState, possibleMove, true);
            }
        }
        return !openList.isEmpty();
    }

    private List<Interval> getIntervalsForLocation(I_Location location) {
        return safeIntervalsByLocation.computeIfAbsent(location, k -> Collections.singletonList(Interval.DEFAULT_INTERVAL));
    }

    @Override
    public void expand(@NotNull AStarState state) {
        assert state.move != null;
        if(state.move.curLocation.getType() == Enum_MapLocationType.NO_STOP){
            throw new RuntimeException("Unsupported Operation Exception");
        }
        expandedNodes++;

        List<I_Location> neighborLocations = new ArrayList<>(state.move.curLocation.outgoingEdges());
        boolean afterLastConstraint = state.move.pair.getLowerBound() > constraints.getLastConstraintTime();

        for(I_Location destination : neighborLocations){
            int lowerBoundTime = state.move.curLocation.getOutgoingRangeTime().get(destination).get(0);
            int upperBoundTime = state.move.curLocation.getOutgoingRangeTime().get(destination).get(1);

            Pair pair = new Pair(lowerBoundTime + state.move.pair.getLowerBound(), upperBoundTime + state.move.pair.getUpperBound());
            Move possibleMove = new Move(state.move.agent, !afterLastConstraint ? state.move.timeNow + 1 : state.move.timeNow, pair,
                    state.move.curLocation, destination);
            moveToNeighbor((AStarSIPPState) state, possibleMove, false);
        }
    }

    private AStarSIPPState generateChildState(Move move, AStarSIPPState state, Interval interval, boolean init, int waitingTime) {
        boolean wait = move.preLocation.equals(move.curLocation);
        if (init) {
            return new AStarSIPPState(move, null, !wait ? this.gAndH.cost(move, this.chooseHeuristic) : waitingTime, 0, interval);
        }
        return new AStarSIPPState(move, state, state.g + (!wait ? this.gAndH.cost(move, this.chooseHeuristic) : waitingTime), state.getConflicts() + numConflicts(move), interval);
    }

    private void moveToNeighbor(AStarSIPPState state, Move possibleMove, boolean init){
        I_Location preLocation = possibleMove.preLocation;
        I_Location curLocation = possibleMove.curLocation;

        //检索当前位置的安全区间
        List<Interval> safeIntervalCurLocation = getIntervalsForLocation(curLocation);

        Pair nextMovePair = possibleMove.pair;
        Pair preMovePair = state.move.pair;
        Interval preLocationRelevantInterval = init ? getIntervalsForLocation(preLocation).get(0) : state.timeInterval;

        for(Interval curInterval : safeIntervalCurLocation){
            //move的pair必须在安全时间区间内
            if(InSafeInterval(nextMovePair, curInterval)){
                moveIntoSafeInterval(state, possibleMove, init, preLocation, curLocation, preLocationRelevantInterval, curInterval);
                // moveIntoSafeIntervalStepwise(state, possibleMove, init, preLocation, curLocation, preLocationRelevantInterval, curInterval);
                continue;
            }
            /**
             *  if (prevLocationRelevantInterval.end >= currInterval.start - 1)
             * 不考虑范围时，因为默认的等待时间为1，要想移动到下一个节点，在当前t<currInterval的情况下，所以说在pre节点的安全范围需要能够容忍1个等待时间
             *
             */

            int value1 = preLocationRelevantInterval.end - preMovePair.getUpperBound();
            int value2 = curInterval.end - nextMovePair.getUpperBound();
            int value3 = curInterval.start - nextMovePair.getLowerBound();
            //nextMovePair.getUpperBound < curInterval.start 或者两者有交集
            //要使得平移后可以处于较大的时间范围内就要满足：[a,b]和[c,d]，满足b-a <= d-c，在这边修改msi做消融
            if(Math.min(value1, value2) >= Math.max(0, value3)){
                moveIntoSafeInterval(state, possibleMove, init, preLocation, curLocation, preLocationRelevantInterval, curInterval);
                // moveIntoSafeIntervalStepwise(state, possibleMove, init, preLocation, curLocation, preLocationRelevantInterval, curInterval);
            }
        }

    }

    private void moveIntoSafeInterval(AStarSIPPState state, Move possibleMove, boolean init, I_Location preLocation,
                                      I_Location curLocation, Interval preLocationRelevantInterval, Interval curInterval){

        AStarSIPPState child = state;
        Pair newWaitingPair = state.move.pair;

        //如果possiblemove在安全时间区间内并且满足约束，创建一个子结点并放入open表
        if( (InSafeInterval(possibleMove.pair, curInterval))){
            if(constraints.accepts(possibleMove)){
                child = generateChildState(possibleMove, state, curInterval, init, 0);
                addToOpenList(child);
            }
            return;
        }

        /**
         * 把possibleMove重置为preLocation，即执行wait动作，这里要确定等待时间，最少为1，满足约束时间的话，A*里面是约束时间-当前时间
         * 1.等待时间怎么确定；2.能否去掉while循环；3.edgeconstraints能否也转成intervals
         */


        //等待这个时间移动后肯定能进下一个顶点的安全区间
        int waitingTime = 1;
        int lowerBoundTime = possibleMove.preLocation.getOutgoingRangeTime().get(curLocation).get(0);
        int upperBoundTime = possibleMove.preLocation.getOutgoingRangeTime().get(curLocation).get(1);
        if(init){
            newWaitingPair = new Pair(0, 0);
        }
        //another method: x= max(1, curInterval.start - possibleMove.pair.getLowerBound());
        waitingTime = Math.max(1, curInterval.start - possibleMove.pair.getLowerBound());
        newWaitingPair = new Pair(newWaitingPair.getLowerBound() + waitingTime, newWaitingPair.getUpperBound() + waitingTime);
        possibleMove = new Move(child.move.agent, possibleMove.timeNow, newWaitingPair, preLocation, preLocation);
        if(init){
            child = generateChildState(possibleMove, state, preLocationRelevantInterval, true, waitingTime);
        }else child = generateChildState(possibleMove, state, preLocationRelevantInterval, false, waitingTime);
        Pair newMovePair = new Pair(newWaitingPair.getLowerBound() + lowerBoundTime, newWaitingPair.getUpperBound() + upperBoundTime);
        possibleMove = new Move(child.move.agent, possibleMove.timeNow + 1, newMovePair, preLocation, curLocation);

        if(constraints.accepts(possibleMove)){
            setChild(child, init ? 1 : state.getMove().pair.getLowerBound() + 1);
            init = false;
            child = generateChildState(possibleMove, child, curInterval, false, 0);
            addToOpenList(child);
        }

//        int limit = Math.min((preLocationRelevantInterval.end - newWaitingPair.getUpperBound()), (curInterval.end - possibleMove.pair.getUpperBound()));
//        while(waitingTime <= limit){
//            newWaitingPair = new Pair(newWaitingPair.getLowerBound() + 1, newWaitingPair.getUpperBound() + 1);
//            if(InSafeInterval(newWaitingPair, preLocationRelevantInterval)){
//                possibleMove = new Move(child.move.agent, possibleMove.timeNow, newWaitingPair, preLocation, preLocation);
//                if(init){
////                    child = generateChildState(possibleMove, state, preLocationRelevantInterval, true, 1);
//                    child = generateChildState(possibleMove, state, preLocationRelevantInterval, true, waitingTime);
////                    init = false;
//                }else child = generateChildState(possibleMove, state, preLocationRelevantInterval, false, waitingTime);
//
//                Pair newMovePair = new Pair(newWaitingPair.getLowerBound() + lowerBoundTime, newWaitingPair.getUpperBound() + upperBoundTime);
//                if(InSafeInterval(newMovePair, curInterval)){
//                    possibleMove = new Move(child.move.agent, possibleMove.timeNow + 1, newMovePair, preLocation, curLocation);
//                    if(constraints.accepts(possibleMove)){
//                        setChild(child, init ? 1 : state.getMove().pair.getLowerBound() + 1);
//                        init = false;
//                        child = generateChildState(possibleMove, child, curInterval, false, 0);
//                        addToOpenList(child);
//                    }
//                    return;
//                }
//                waitingTime++;
//            }else{
//                return;
//            }
//        }



    }

    /**
     * Ablation helper: stepwise accumulation of waiting time until entering a safe interval.
     * This mimics the previously commented loop to allow experimenting without touching the main logic.
     */
    private void moveIntoSafeIntervalStepwise(AStarSIPPState state, Move possibleMove, boolean init,
                                              I_Location preLocation, I_Location curLocation,
                                              Interval preLocationRelevantInterval, Interval curInterval){

        AStarSIPPState child = state;
        Pair newWaitingPair = state.move.pair;

        int lowerBoundTime = possibleMove.preLocation.getOutgoingRangeTime().get(curLocation).get(0);
        int upperBoundTime = possibleMove.preLocation.getOutgoingRangeTime().get(curLocation).get(1);

        int waitingTime = 1;
        if(init){
            newWaitingPair = new Pair(0, 0);
        }

        while(true){
            newWaitingPair = new Pair(newWaitingPair.getLowerBound() + 1, newWaitingPair.getUpperBound() + 1);
            if(!InSafeInterval(newWaitingPair, preLocationRelevantInterval)){
                return;
            }

            possibleMove = new Move(child.move.agent, possibleMove.timeNow, newWaitingPair, preLocation, preLocation);
            if(init){
                child = generateChildState(possibleMove, state, preLocationRelevantInterval, true, waitingTime);
            }else{
                child = generateChildState(possibleMove, state, preLocationRelevantInterval, false, waitingTime);
            }

            Pair newMovePair = new Pair(newWaitingPair.getLowerBound() + lowerBoundTime, newWaitingPair.getUpperBound() + upperBoundTime);
            if(InSafeInterval(newMovePair, curInterval)){
                possibleMove = new Move(child.move.agent, possibleMove.timeNow + 1, newMovePair, preLocation, curLocation);
                if(constraints.accepts(possibleMove)){
                    setChild(child, init ? 1 : state.getMove().pair.getLowerBound() + 1);
                    child = generateChildState(possibleMove, child, curInterval, false, 0);
                    addToOpenList(child);
                }
                return;
            }
            waitingTime++;
        }
    }

    public static Map<I_Location, List<Interval>> vertexConstraintsToSafeTimeIntervals(ConstraintSet constraints, @Nullable Agent agent){

        Map<I_Location, ArrayList<Pair>> timeIntervals = new HashMap<>();
        for(Map.Entry<I_Location, Set<Constraint>> entry : constraints.getEntrySet()){
            for(Constraint constraint : entry.getValue()){
                if(constraint instanceof RangeConstraint rangeConstraint){
                    boolean agentMatches = rangeConstraint.agent == null || rangeConstraint.agent.equals(agent);
                    if(rangeConstraint.preLocation == null && agentMatches){
                        //如果施加给agent的约束是目标约束，它自身除外，那么那约束pair的upperbound设为max_value
//                        if(rangeConstraint.getConstraintType() == Enum_ConflictsType.TARGET &&
//                                !rangeConstraint.agent.target.equals(rangeConstraint.location.getCoordinate())){
//                            Pair modifiedPair = new Pair(rangeConstraint.pair.getLowerBound(), Integer.MAX_VALUE);
//                            rangeConstraint.setPair(modifiedPair);
//                        }
                        List<Pair> timesList = timeIntervals.computeIfAbsent(entry.getKey(), k -> new ArrayList<>());
                        timesList.add(rangeConstraint.pair);
//                        break;
                    }
                }
            }
        }

        Map<I_Location, List<Interval>> intervalMap = new HashMap<>();
        for(I_Location location : timeIntervals.keySet()){
            List<Pair> timestamps = timeIntervals.get(location);
            List<Interval> toIntervals = new ArrayList<>();

            for(Pair pair : timestamps){
                toIntervals.add(pair.toInterval());
            }

            ArrayList<Interval> intervals = pairsToSafeIntervals(toIntervals);
            intervalMap.put(location, intervals);
        }

        return intervalMap;
    }

    private static List<Interval> mergeIntervals(List<Interval> intervals){

        if(intervals.size() <= 1){
            return intervals;
        }
        intervals.sort(Comparator.comparingInt(Interval::start));
        ArrayList<Interval> mergedIntervals = new ArrayList<>();
        Interval prevInterval = intervals.get(0);

        for (int i = 1; i < intervals.size(); i++) {

            Interval currentInterval = intervals.get(i);
            if(currentInterval.start <= prevInterval.end){
                prevInterval = new Interval(prevInterval.start, Math.max(prevInterval.end, currentInterval.end));
            }else{
                mergedIntervals.add(prevInterval);
                prevInterval = currentInterval;
            }
        }
        mergedIntervals.add(prevInterval);
        return mergedIntervals;
    }

    private static ArrayList<Interval> pairsToSafeIntervals(List<Interval> intervals){

        List<Interval> mergedIntervals = mergeIntervals(intervals);

        ArrayList<Interval> safeIntervals = new ArrayList<>();

        int start = 0;

        for(Interval interval : mergedIntervals){
            if(interval.start > start){
                safeIntervals.add(new Interval(start, interval.start - 1));
            }

            if(interval.end == Integer.MAX_VALUE){
                return safeIntervals;
            }
            start = interval.end + 1;
        }

        if(start < Integer.MAX_VALUE){
            safeIntervals.add(new Interval(start, Integer.MAX_VALUE));
        }
        return safeIntervals;
    }

    private boolean InSafeInterval(Pair pair, Interval interval){
        return (pair.getLowerBound() >= interval.start) && (pair.getUpperBound() <= interval.end);
    }

    public void setChild(AStarSIPPState state, int lowerBound){
        state.getMove().pair.setLowerBound(lowerBound);
    }

    private boolean AvailableInterval(Pair pair, Interval interval){
        return pair.getUpperBound() < interval.end;
//        return !(interval.end < pair.getLowerBound());
    }

    public class AStarSIPPState extends AStarState{

        private final Interval timeInterval;

        public AStarSIPPState(Move move, AStarSIPPState prev, float g, int conflicts, Interval timeInterval){
            super(move, prev, g, conflicts);
            this.timeInterval = timeInterval;
        }


        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof AStarSIPPState that)) return false;
            if(timeInterval.start != that.timeInterval.start) return false;
            assert move != null;
            assert that.move != null;
            return move.curLocation.equals(that.move.curLocation);
        }

        @Override
        public int hashCode() {
            assert move != null;
            int result = move.curLocation.hashCode();
            result = 31 * result + this.timeInterval.start;
            return result;
        }
    }
}



