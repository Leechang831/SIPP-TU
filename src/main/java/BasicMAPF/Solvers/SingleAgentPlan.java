package BasicMAPF.Solvers;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.A_Conflict;
import com.google.common.collect.Lists;

import java.util.*;
import java.util.function.Consumer;
public class SingleAgentPlan implements Iterable<Move>{

    public final Agent agent;
    public List<Move> moves;

    private int firstVisitToTargetTime = -1;
    Map<Pair, Integer> indexFind = new HashMap<>();

    public float f;

    public int numOfConflicts;
    /**
     * @param agent 当前计划的agent
     * @param moves 按顺序的某个agent的移动
     */
    public SingleAgentPlan(Agent agent, Iterable<Move> moves) {
        if(moves == null || agent == null) throw new IllegalArgumentException();
        this.agent = agent;
        setMoves(moves);
    }

    public SingleAgentPlan(SingleAgentPlan planToCopy){
        this(planToCopy.agent, planToCopy.moves);
        this.firstVisitToTargetTime = planToCopy.firstVisitToTargetTime;
    }

    public SingleAgentPlan(Agent agent) {
        this(agent, new ArrayList<>());
    }

    /**
     * 验证下一次move是否有效，如果是当前agent移动并且要么这是第一次移动要么新的移动是后一时间步
     * @param currentMoves 当前所有已经移动的坐标集合
     * @param newMove 新的一个timespan内的移动
     * @param agent 当前agent
     * @return
     */

    private static boolean isValidNextMove(List<Move> currentMoves, Move newMove, Agent agent){
        if(newMove == null){
            return false;
        }
        return agent.equals(newMove.agent) && (currentMoves.size() == 0 ||
                newMove.timeNow - currentMoves.get(currentMoves.size() - 1).timeNow == 1);
    }


    /*校验所有move是否按t为1升序变化*/
    private static boolean isValidMoveSequence(List<Move> moves, Agent agent){
        if(moves.isEmpty()){
            return true;
        }else{
            boolean result = true;
            Move preMove = moves.get(0);
            for(Move move : moves){
                result &= (move == preMove || (move.timeNow - preMove.timeNow == 1));
                preMove = move;

                result &= move.agent.equals(agent);
            }
            return result;
        }
    }

    /*增加一个move*/
    public void addMove(Move newMove){
        if(isValidNextMove(this.moves, newMove, this.agent)){
            this.moves.add(newMove);
            this.indexFind.put(newMove.pair, newMove.timeNow);
            if (newMove.curLocation.getCoordinate().equals(agent.target) && firstVisitToTargetTime == -1){
                firstVisitToTargetTime = newMove.timeNow;
            }
        }else{
            throw new IllegalArgumentException();
        }
    }

    public void addMoves(List<Move> newMoves){
        if(newMoves == null){throw new IllegalArgumentException();}
        for (Move move: newMoves) {
            addMove(move);
        }
    }
    /*新计划代替旧计划*/
    public void setMoves(Iterable<Move> newMoves){
        if(newMoves == null) throw new IllegalArgumentException();
        ArrayList<Move> localMovesCopy = Lists.newArrayList(newMoves);
        if(!isValidMoveSequence(localMovesCopy, agent)) throw new IllegalArgumentException("无效移动序列");
        this.moves = localMovesCopy;
        for(Move move : this.moves){
            this.indexFind.put(move.pair, move.timeNow);
            if(move.curLocation.getCoordinate().equals(agent.target)){
                this.firstVisitToTargetTime = move.timeNow;
                break;
            }
        }
    }

    /**
     * 返回时间time时的move
     */
    public Move moveAt(int time){
        if(moves.isEmpty()) return null;
        int requestIndex = time - getFirstMoveTime();
        return requestIndex >= moves.size() || requestIndex < 0 ? null : moves.get(requestIndex);
    }

    public Move moveBetween(Pair pair){
        if(moves.isEmpty()) return null;
        int requestIndex = this.indexFind.get(pair) - 1;
        return requestIndex >= moves.size() || requestIndex < 0 ? null : moves.get(requestIndex);
    }

//    public Move moveAtLocation(I_Location location){
//        if(moves.isEmpty()) return null;
//    }

//    public int getPlanStartTime(){
//        return moves.isEmpty() ? -1 : moves.get(0).timeNow - 1;
//    }
    public int getFirstMoveTime(){
        return moves.isEmpty() ? -1 : moves.get(0).timeNow;
    }

    /**
     * 计划结束的时间，是最后一次move的时间，如果为空的话返回-1
     */
    public int getEndTime(){
        return moves.isEmpty() ? -1 : moves.get(moves.size()-1).timeNow;
    }

    public int size(){return moves.size();}

    public Pair getEndPair(){
        return moves.isEmpty() ? null : moves.get(moves.size()-1).pair;
    }
    /**
     * 单agent计划的cost，如果其在起点并执行stay的话，cost仍为0
     * @return 计划cost
     */
    public float getCost(){
        if(size() == 1 && moves.get(0).preLocation.equals(moves.get(0).curLocation)){
            return 0.0f;
        }else{
            return f;
        }
    }

    public int getNumOfConflicts(){
        return numOfConflicts;
    }
    public boolean containsTarget(){
        return firstVisitToTargetTime != -1;
    }

//    public A_Conflict firstConflict(SingleAgentPlan other, boolean sharedGoalsEnabled, boolean sharedSourcesEnabled){
//        // find lower and upper bound for time, and check only in that range
//        //the min time to check is the max first move time
//        int minTime = Math.max(this.getFirstMoveTime(), other.getFirstMoveTime());
//        //the max time to check is the min last move time
//        int maxTime = Math.min(this.getEndTime(), other.getEndTime());
//        // if they both get to their goals at the same time and share it, it can't have a conflict
//        if (sharedGoalsEnabled && this.moveAt(this.getEndTime()).curLocation.equals(other.moveAt(other.getEndTime()).curLocation)
//                && this.getEndTime() == other.getEndTime()){
//            maxTime -= 1;
//        }
//        boolean localStayingAtSource = true;
//        boolean otherStayingAtSource = true;
//
//        for(int time = minTime; time<= maxTime; time++){
//            Move localMove = this.moveAt(time);
//            localStayingAtSource &= localMove.preLocation.equals(localMove.curLocation);
//            Move otherMoveAtTime = other.moveAt(time);
//            otherStayingAtSource &= otherMoveAtTime.preLocation.equals(otherMoveAtTime.curLocation);
//
//            A_Conflict firstConflict = A_Conflict.findConflicts(localMove, otherMoveAtTime);
//            if(firstConflict != null && !(sharedSourcesEnabled && localStayingAtSource && otherStayingAtSource)){
//                return firstConflict;
//            }
//        }
//
//        // if we've made it all the way here, the plans don't conflict in their shared timespan.
//        // now check if one plan ended and then the other plan had a move that conflicts with the first plan's last position (goal)
//        return firstConflictAtGoal(other, maxTime, sharedGoalsEnabled);
//    }
//
//
//    public boolean conflictsWith(SingleAgentPlan other){
//        return this.conflictsWith(other, false, false);
//    }
//
//
//    public boolean conflictsWith(SingleAgentPlan other, boolean canShareGoals, boolean sharedSources){
//        return firstConflict(other, canShareGoals, sharedSources) != null;
//    }
//
//
//    private A_Conflict firstConflictAtGoal(SingleAgentPlan other, int maxTime, boolean sharedGoalsEnabled) {
//        // if they share goals, the last move of the late ending plan can't be a conflict with the early ending plan.
//        int sharedGoalsTimeOffset = sharedGoalsEnabled &&
//                this.moveAt(this.getEndTime()).curLocation.equals(other.moveAt(other.getEndTime()).curLocation) ? -1 : 0;
//
//        if(this.getEndTime() != other.getEndTime()){
//            SingleAgentPlan lateEndingPlan = this.getEndTime() > maxTime ? this : other;
//            SingleAgentPlan earlyEndingPlan = this.getEndTime() <= maxTime ? this : other;
//
//            // if plans for "start at goal and stay there" are represented as an empty plan, we will have to make this check
//            if (earlyEndingPlan.getEndTime() == -1){
//                // can skip late ending plan's start location, since if they conflict on start locations it is an
//                // impossible instance (so we shouldn't get one)
//                for (int t = 1; t < lateEndingPlan.getEndTime() + sharedGoalsTimeOffset; t++) {
//                    I_Location steppingIntoLocation = lateEndingPlan.moveAt(t).curLocation;
//                    if (steppingIntoLocation.getCoordinate().equals(earlyEndingPlan.agent.target)){
//                        Move stayMove = new Move(earlyEndingPlan.agent, t, steppingIntoLocation, steppingIntoLocation);
//                        A_Conflict goalConflict = A_Conflict.findConflicts(lateEndingPlan.moveAt(t), stayMove);
//                        return goalConflict;
//                    }
//                }
//            }
//            else{
//                // look for the late ending plan stepping into the agent from the early ending plan, sitting at its goal.
//                I_Location goalLocation = earlyEndingPlan.moveAt(maxTime).curLocation;
//                for (int time = maxTime+1; time <= lateEndingPlan.getEndTime()  + sharedGoalsTimeOffset; time++) {
//                    Move stayMove = new Move(earlyEndingPlan.agent, time, goalLocation, goalLocation);
//                    A_Conflict goalConflict = A_Conflict.findConflicts(lateEndingPlan.moveAt(time), stayMove);
//                    if(goalConflict != null){
//                        return goalConflict;
//                    }
//                }
//            }
//        }
//        return null;
//    }
//
    @Override
    public String toString() {
        return this.readableToString().toString();
    }

    /**
     * A string output that is easier for humans to read.
     * @return a string output that is easier for humans to read.
     */
    public StringBuilder readableToString(){
        StringBuilder sb = new StringBuilder();
        sb.append("Plan for agent ").append(agent.ID);
        for(Move move : this){
            sb.append(move.readableToString());
        }
        sb.append("\n");
        return sb;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SingleAgentPlan moves1 = (SingleAgentPlan) o;
        return moves.equals(moves1.moves) &&
                agent.equals(moves1.agent);
    }

    @Override
    public int hashCode() {
        int result = moves.hashCode();
        result = 31 * result + agent.hashCode();
        return result;
    }

    /*  = Iterable Interface =  */

    @Override
    public Iterator<Move> iterator() {
        return this.moves.iterator();
    }

    @Override
    public void forEach(Consumer<? super Move> action) {
        this.moves.forEach(action);
    }

    @Override
    public Spliterator<Move> spliterator() {
        return this.moves.spliterator();
    }

}
