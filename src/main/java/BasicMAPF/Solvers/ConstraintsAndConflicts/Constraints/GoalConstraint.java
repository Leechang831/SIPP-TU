package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.Move;

/**
 * agent到达目标点后生成的约束，无限期的约束
 */
public class GoalConstraint extends Constraint{


    public GoalConstraint(Agent agent, int time, I_Location location) {
        super(agent, time, location);
    }

    public GoalConstraint(int time, I_Location location) {
        super(time, location);
    }

    @Override
    public boolean accepts(Move move) {
        //添加无限期锁定此位置
        return super.accepts(move) &&
                !(this.location.equals(move.curLocation) && this.time <= move.timeNow);
    }

    public boolean acceptsWithSharedGoals(Move move){
        boolean cannotConflictAtGoal = super.location.getCoordinate().equals(move.agent.target);  //location是移动后位置，如果等于move后agent的目标位置
        return this.accepts(move) || cannotConflictAtGoal;
    }

    public boolean rejectsWithSharedGoals(Move move){
        return !acceptsWithSharedGoals(move);
    }
}
