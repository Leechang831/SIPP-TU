package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;


import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.A_Conflict;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.ConflictManager;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;
import BasicMAPF.Solvers.Solution;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.StayAtSourceConstraint;
import org.w3c.dom.ranges.Range;

import java.util.*;

/**
 * 约束的集合
 */
public class ConstraintSet{

    /**
     * 对应键值对应约束集合，方便快速查找
     */
    protected final Map<I_Location, Set<Constraint>> constraints = new HashMap<>();

    protected final Map<I_Location, Constraint> newConstraints = new HashMap<>();

    /**
     *目标约束，此约束集合将在部分agent到达目标点后的时间开始永久保存
     */
    protected final Map<I_Location, GoalConstraint> goalConstraints = new HashMap<>();

    protected int lastConstraintTime = -1;

    /**
     * 如果设置为true，agents能在同一时间占据同一个目标节点
     */
    public boolean sharedGoals;

    /**
     * 如果为true，agents能占据同一起点
     */
    public boolean sharedSources;

    public ConstraintSet(){
        this(null, null);
    }

    public ConstraintSet(Boolean sharedGoals, Boolean sharedSources){
        this.sharedGoals = Objects.requireNonNullElse(sharedGoals, false);  //sharedGoals为空时，使用传入的默认对象false
        this.sharedSources = Objects.requireNonNullElse(sharedSources, false);
    }

    public ConstraintSet(ConstraintSet toCopy){
        if(toCopy == null){
            throw new IllegalArgumentException();
        }
        this.sharedGoals = toCopy.sharedGoals;
        this.sharedSources = toCopy.sharedSources;
        this.addAll(toCopy);
        this.lastConstraintTime = toCopy.lastConstraintTime;
    }

    public ConstraintSet(Collection<? extends Constraint> seedConstraints){
        this();
        if(seedConstraints == null) {throw new IllegalArgumentException();}
        this.addAll(seedConstraints);
    }

    public boolean isEmpty(){ return constraints.isEmpty();}

    /**
     * 如果是一个目标约束，返回其时间
     */
    public int getLastConstraintTime(){
        return this.lastConstraintTime;
    }

    public void addNewConstraints(Constraint constraint){
        if(constraint instanceof  RangeConstraint){
            I_Location dummy = constraint.location;
            this.newConstraints.put(dummy, constraint);
        }
    }

    public void clearOldConstraints(){
        this.newConstraints.clear();
    }

    public void add(Constraint constraint){

        if(constraint instanceof  RangeConstraint){
            I_Location dummy = constraint.location;
            this.constraints.computeIfAbsent(dummy, k -> new HashSet<>());//检查是否有dummy这个key，如果没有的话添加
            add(this.constraints.get(dummy), constraint);
            this.lastConstraintTime = Math.max(this.lastConstraintTime, ((RangeConstraint) constraint).pair.getUpperBound());
        }
        else if(constraint instanceof GoalConstraint){
            GoalConstraint existingGoalConstraintAtLocation = this.goalConstraints.get(constraint.location);
            if(existingGoalConstraintAtLocation == null || existingGoalConstraintAtLocation.time > constraint.time){ //如果当前位置不存在目标约束或者目标约束时间大于已有约束时间
                this.goalConstraints.put(constraint.location, (GoalConstraint) constraint);
            }
        }else{//常规约束
            I_Location dummy = constraint.location;
            this.constraints.computeIfAbsent(dummy, k -> new HashSet<>());//检查是否有dummy这个key，如果没有的话添加
            add(this.constraints.get(dummy), constraint);
            this.lastConstraintTime = Math.max(this.lastConstraintTime, constraint.time);
        }
    }



    public void add(Set<Constraint> constraintSet, Constraint constraint){
        constraintSet.add(constraint);
    }

    public void addAll(Collection<? extends Constraint> constraints){
        for(Constraint cons : constraints){
            this.add(cons);
        }
    }

    public void addAll(ConstraintSet other){
        for(I_Location cw : other.constraints.keySet()){ //键值集合
            for(Constraint cons : other.constraints.get(cw)){
                this.add(cons);
            }
        }
        for(I_Location loc : other.goalConstraints.keySet()){
            this.add(other.goalConstraints.get(loc));
        }
    }
    protected I_ConstraintGroupingKey createDummy(Constraint constraint){
        return new TimeLocation(constraint);
    }

    protected I_ConstraintGroupingKey createDummy(Move move){
        return new TimeLocation(move);
    }

    public void remove(Constraint constraint){
        if(constraint instanceof GoalConstraint){
            while(this.goalConstraints.values().remove(constraint));
        }else{
            I_ConstraintGroupingKey dummy = createDummy(constraint);

            if(this.constraints.containsKey(dummy)){
                Set<Constraint> constraints = this.constraints.get(dummy);
                constraints.remove(constraint);
                if(constraints.isEmpty()){
                    //如果清空了约束，就没有必要保留entry了
                    this.constraints.remove(dummy);
                }
            }
        }
    }

    public void clear(){
        this.constraints.clear();
    }

    public boolean accepts(Move move){return !rejects(move);}

    public boolean rejects(Move move){
        //由于move是时间范围，所以不能够创建dummy，而是遍历constraint中的每一个dummy键值

//        for(I_ConstraintGroupingKey cw : constraints.keySet()){
//            if(!cw.getLocation().equals(move.curLocation) || cw.getTime() < move.pair.getLowerBound() || cw.getTime() > move.pair.getUpperBound()){
//                continue;
//            }
//
//
//        }

        I_Location dummy = move.curLocation;
        boolean rejects = false;
        if(constraints.containsKey(dummy)){    //如果约束存在
            rejects = rejects(constraints.get(dummy), move);
        }
        if(!rejects && goalConstraints.containsKey(move.curLocation)){
            rejects = sharedGoals ? goalConstraints.get(move.curLocation).rejectsWithSharedGoals(move) : goalConstraints.get(move.curLocation).rejects(move);
        }
        return  rejects;
    }

    protected boolean rejects(Set<Constraint> constraints, Move move){
        for(Constraint constraint : constraints){
            if (sharedGoals
                    && constraint instanceof RangeConstraint rangeConstraint
                    && rangeConstraint.getConstraintType() == Enum_ConflictsType.TARGET
                    && rangeConstraint.location.getCoordinate().equals(move.agent.target)) {
                continue;
            }
            if(constraint.rejects(move)){
                return true;
            }
        }
        return false;
    }

    public int rejectsEventually(Move finalMove){

        int firstRejectionTime = Integer.MAX_VALUE;
        if(constraints instanceof RangeConstraint){
            for(I_Location cw : constraints.keySet()){
                for(Constraint constraint : constraints.get(cw)){
                    if( constraint.location.equals(finalMove.curLocation) && ((RangeConstraint)constraint).pair.getLowerBound() > finalMove.pair.getUpperBound()){
                        int constraintTime = constraint.time;
                        if(constraint.rejects(new Move(finalMove.agent, finalMove.timeNow, finalMove.pair, finalMove.curLocation, finalMove.curLocation))
                                && constraintTime < firstRejectionTime){
                            firstRejectionTime = constraintTime;
                        }
                    }
                }
            }
        }

        else{
            for(I_Location cw : constraints.keySet()){
                for(Constraint constraint : constraints.get(cw)){
                    if( constraint.location.equals(finalMove.curLocation) && constraint.time > finalMove.pair.getLowerBound()){
                        int constraintTime = constraint.time;
                        if(constraint.rejects(new Move(finalMove.agent, finalMove.timeNow, finalMove.pair, finalMove.curLocation, finalMove.curLocation))
                                && constraintTime < firstRejectionTime){
                            firstRejectionTime = constraintTime;
                        }
                    }
                }
            }
        }
        return firstRejectionTime == Integer.MAX_VALUE ? -1 : firstRejectionTime;

    }

    public static Constraint vertexConstraintsForMove(Move move){
        // Use the move's occupied time interval to block the vertex for its full duration.
        return new RangeConstraint(null, move.pair.getLowerBound(), move.pair, move.curLocation, Enum_ConflictsType.STANDARD);
    }

    public static Constraint stayAtSourceConstraintsForMove(Move move){
        return new StayAtSourceConstraint(move.pair, move.curLocation);
    }

    public static Constraint swappingConstraintsForMove(Move move){
        // Forbid opposing traversal (other agent from cur->pre during the same interval).
        return new RangeConstraint(null, move.pair.getLowerBound(), move.pair, move.curLocation, move.preLocation, Enum_ConflictsType.STANDARD);
    }

    public static Constraint goalConstraintForMove(Move move){
        Pair lockingPair = new Pair(move.pair.getLowerBound(), Integer.MAX_VALUE);
        return new RangeConstraint(null, move.pair.getLowerBound(), lockingPair, move.curLocation, Enum_ConflictsType.TARGET);
    }

    public List<Constraint> allConstraintsForPlan(SingleAgentPlan singleAgentPlan){

        List<Constraint> constraints = new LinkedList<>();
        boolean stayingAtSourceSinceStart = true;

        for(int t = singleAgentPlan.getFirstMoveTime(); t <= singleAgentPlan.getEndTime(); t++){
            Move move = singleAgentPlan.moveAt(t);
            boolean isStayMove = move.preLocation.equals(move.curLocation);
            stayingAtSourceSinceStart &= isStayMove;

            if(!isStayMove){
                constraints.add(swappingConstraintsForMove(move));
            }
            if(move.timeNow != singleAgentPlan.getEndTime()){
                if(sharedSources && stayingAtSourceSinceStart){
                    constraints.add(stayAtSourceConstraintsForMove(move));
                }else{
                    constraints.add(vertexConstraintsForMove(move));
                }
            }else{//最后的move不储存顶点限制，而是目标限制
                constraints.add(goalConstraintForMove(singleAgentPlan.moveAt(singleAgentPlan.getEndTime())));
            }
        }
        return constraints;
    }

    /**
     * 创建约束保护solution，用于大领域搜索
     */
    public List<Constraint> allConstraintsForSolution(Solution solution) {
        List<Constraint> constraints = new LinkedList<>();
        for (SingleAgentPlan p : solution) {
            constraints.addAll(this.allConstraintsForPlan(p));
        }
        return constraints;
    }

//    public Constraint getConstraintInfo(I_Location location){
//        if(!newConstraints.containsKey(location)){
//            return null;
//        }
//        return newConstraints.get(location);
//    }

    // 获取所有约束的方法
    public Set<Map.Entry<I_Location, Set<Constraint>>> getEntrySet() {

        return constraints.entrySet();
    }

    //获取相关约束的方法
    public Set<Constraint> getRelatedConstraints(Agent agent, List<I_Location> locations){

        Set<Constraint> relatedConstraints = new HashSet<>();

        for(I_Location neighbours : locations){
           Set<Constraint> currentConstraints = constraints.get(neighbours);
           if(currentConstraints != null){
               relatedConstraints.addAll(currentConstraints);
           }
        }
        if(!relatedConstraints.isEmpty()){
            relatedConstraints.removeIf(constraint -> !agent.equals(constraint.agent));
            return relatedConstraints;
        }else{
            return null;
        }


    }



    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConstraintSet that)) return false;

        return constraints.equals(that.constraints);

    }

    @Override
    public int hashCode() {
        return constraints.hashCode();
    }

}
