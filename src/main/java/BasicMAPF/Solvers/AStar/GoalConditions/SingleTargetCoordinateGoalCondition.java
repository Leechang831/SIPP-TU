package BasicMAPF.Solvers.AStar.GoalConditions;

import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;


public record SingleTargetCoordinateGoalCondition(I_Coordinate targetCoor) implements I_AStarGoalCondition{

    @Override
    public boolean isAGoal(SpaceTimeAstar.AStarState state) {
        return state.move.curLocation.getCoordinate().equals(this.targetCoor);
    }

}
