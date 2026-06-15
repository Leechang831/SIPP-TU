package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.IntervalTree;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.TimeLocationManage;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;
import java.util.*;

public abstract class A_ConflictAvoidanceTable implements I_ConflictAvoidanceTable{

    /**
     *{@link TimeLocationManage} 的实例，在查询数据结构时可以反复使用，而不是创建数千个一次性实例。
     */

    private final TimeLocationManage reusableTimeLocationManage1 = new TimeLocationManage(0, null);

    private final TimeLocationManage reusableTimeLocationManage2 = new TimeLocationManage(0, null);

    /**
     * map 时间和位置到占用他们的agent
     */
    protected final Map<I_Location, List<Move>> regularOccupancies = new HashMap<>();

    /**
     * 如果设置为true，在到达他们后仍然会检查目标位置的冲突
     */
    public boolean checkGoals = true;

    public boolean sharedGoals = false;

    public boolean sharedSources = false;

    public boolean removeOccupancyListsWhenEmptied;

    /**
     *
     * @param plans 将计划放入地图中，这样我们就可以发现与它们之间的冲突。不会被修改。
     * @param excludedAgent 一个计划被忽略的代理（可选）
     */
    public A_ConflictAvoidanceTable(@Nullable Iterable<? extends SingleAgentPlan> plans, @Nullable Agent excludedAgent){
        initDataStructures();
        if(plans != null){
            for(SingleAgentPlan plan : plans){
                if(excludedAgent == null || !excludedAgent.equals(plan.agent)){
                    addPlan(plan);
                }
            }
        }
    }

    public A_ConflictAvoidanceTable(){
        this(null, null);
    }

    public void addAll(@NotNull Iterable<SingleAgentPlan> plans){
        for (SingleAgentPlan plan : plans){
            addPlan(plan);
        }
    }

    public void addPlan(SingleAgentPlan plan){
        for(Move move : plan){
//            TimeLocationManage from = new TimeLocationManage(move.timeNow - 1, move.preLocation);
//            TimeLocationManage to = new TimeLocationManage(move.timeNow, move.curLocation);
//            I_Location from = move.preLocation;
            I_Location to = move.curLocation;
//            addOccupancy(from, move);
            addOccupancy(to, move);

            if(move.timeNow == plan.getEndTime()){
                addGoalOccupancy(move.curLocation, move);

            }
        }
    }

    protected void addOccupancy(I_Location location, Move move){
        List<Move> occupanciesAtTimeLocation = regularOccupancies.computeIfAbsent(location, tl -> new ArrayList<>());
        occupanciesAtTimeLocation.add(move);
    }

    protected abstract void initDataStructures();

    protected abstract void addGoalOccupancy(I_Location location, Move finalMove);

    public int numConflicts(Move move, boolean isALastMove){
//        TimeLocationManage from = reusableTimeLocationManage1.setTo(move.timeNow - 1, move.preLocation);
//        TimeLocationManage to = reusableTimeLocationManage2.setTo(move.timeNow, move.curLocation);

        I_Location from = move.preLocation;
        I_Location to = move.curLocation;
        int numVertexConflicts = getNumVertexConflictsExcludingGoalConflicts(move, to);

        if(checkGoals){
            numVertexConflicts += getNumGoalConflicts(move, to, isALastMove);
        }

        //会造成交换冲突的移动的时间位置
//        TimeLocationManage reverseFrom = to;
//        reverseFrom.time -= 1;
//        TimeLocationManage reverseTo = from;
//        reverseTo.time += 1;

        int numSwappingConflicts = getNumSwappingConflicts(move);

        return numVertexConflicts + numSwappingConflicts;
    }

    private int getNumSwappingConflicts(Move move){
        int numSwappingConflicts = 0;
        if(regularOccupancies.containsKey(move.preLocation) && regularOccupancies.containsKey(move.curLocation)){
            for(Move fromMove : regularOccupancies.get(move.preLocation)){
                if(fromMove.preLocation.equals(move.curLocation)){
                    if(haveIntersection(fromMove.pair, move.pair)){
                        numSwappingConflicts++;
                    }
                }
            }
        }
        return numSwappingConflicts;
    }

    private int getNumVertexConflictsExcludingGoalConflicts(Move move, I_Location to){
        int numVertexConflicts = 0;
        if(regularOccupancies.containsKey(to)){
            //todo 不共享起点应该用不到无需修改
            if(sharedSources && move.isStayAtSource){
                for(Move otherMove : regularOccupancies.get(to)){
                    numVertexConflicts += otherMove.isStayAtSource ? 1 : 0;
                }
            }else{

                //!otherMove.curLocation.getCoordinate().equals(to.getCoordinate()) &&
                for(Move otherMove :  regularOccupancies.get(to)){
                    if(haveIntersection(otherMove.pair, move.pair)){
                        numVertexConflicts ++;
                    }
                }

            }
        }
        return numVertexConflicts;
    }

    public boolean haveIntersection(Pair pair1, Pair pair2){
        return !(pair1.getLowerBound() > pair2.getUpperBound() || (pair1.getUpperBound() < pair2.getLowerBound()));
    }

    abstract int getNumGoalConflicts(Move move, I_Location to, boolean isALastMove);
}
