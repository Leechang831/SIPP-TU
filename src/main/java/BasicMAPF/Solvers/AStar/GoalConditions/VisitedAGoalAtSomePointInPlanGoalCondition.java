package BasicMAPF.Solvers.AStar.GoalConditions;

import BasicMAPF.Solvers.AStar.SpaceTimeAstar;

public record VisitedAGoalAtSomePointInPlanGoalCondition(I_AStarGoalCondition goalCondition) implements I_AStarGoalCondition{
    @Override
    public boolean isAGoal(SpaceTimeAstar.AStarState state) {
        SpaceTimeAstar.AStarState s = state;
        while (s != null){
            if (goalCondition.isAGoal(s)){
                return true;
            }
            s = s.getPrev();
        }
        return false;
    }


}
