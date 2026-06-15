package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.TimeLocationManage;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

/**
 * 用于单个CT节点的冲突避免表。本应填写一次计划，多次询问与这些计划的冲突，然后丢弃。
 */
public class SingleUseConflictAvoidanceTable extends A_ConflictAvoidanceTable{

    /**
     *包含所有目标位置，并将它们映射到它们被占用的时间（无限期）。
     *不能有多个代理占据一个目标，因为这会使问题无法解决（在经典的MAPF中）。
     */
    private Map<I_Location, Pair> goalOccupancies;

    public SingleUseConflictAvoidanceTable(@Nullable Iterable<? extends SingleAgentPlan> plans, @Nullable Agent excludedAgent) {
        super(plans, excludedAgent);
    }

    @Override
    protected void initDataStructures() {
        if (goalOccupancies == null){
            this.goalOccupancies = new HashMap<>();
        }
    }

    @Override
    protected void addGoalOccupancy(I_Location location, Move finalMove){
        //在进入时间上加1，这样就不会在进入和所有占用中计数两次，也不会错过
        //计划中最后一次移动时可能发生交换冲突（如果我们从所有占用中删除最后一次）
        if(checkGoals){
            Pair upperPair = new Pair(finalMove.pair.getLowerBound(), Integer.MAX_VALUE);
            this.goalOccupancies.put(location, upperPair);
        }
    }

    @Override
    protected int getNumGoalConflicts(Move move, I_Location to, boolean isALastMove){
        int numGoalConflicts = 0;
        if(goalOccupancies.containsKey(to) && haveIntersection(goalOccupancies.get(to), move.pair)){
            if (!(sharedGoals && move.curLocation.getCoordinate().equals(move.agent.target))){
                numGoalConflicts++;
            }
        }
        return numGoalConflicts;
    }

}
