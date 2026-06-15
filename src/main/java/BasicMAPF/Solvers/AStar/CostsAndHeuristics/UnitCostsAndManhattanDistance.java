package BasicMAPF.Solvers.AStar.CostsAndHeuristics;

import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import org.jetbrains.annotations.NotNull;


public class UnitCostsAndManhattanDistance implements AStarGAndH {

    private final I_Coordinate target;

    public UnitCostsAndManhattanDistance(I_Coordinate target){
        this.target = target;
    }

    public float getH(SpaceTimeAstar.AStarState state) {
        return state.move.curLocation.getCoordinate().distance(target);
    }


    @Override
    public float getHToTargetFromLocation(@NotNull I_Coordinate target, @NotNull I_Location currLocation) {
        return  currLocation.getCoordinate().distance(target);
    }

    @Override
    public boolean isConsistent() {
        return true;
    }
}
