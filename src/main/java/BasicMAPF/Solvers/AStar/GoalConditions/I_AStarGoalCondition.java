package BasicMAPF.Solvers.AStar.GoalConditions;

import BasicMAPF.Solvers.AStar.SpaceTimeAstar;

public interface I_AStarGoalCondition {

    boolean isAGoal(SpaceTimeAstar.AStarState state);

}
