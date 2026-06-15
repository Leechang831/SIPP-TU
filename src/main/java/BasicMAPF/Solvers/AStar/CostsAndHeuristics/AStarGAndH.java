package BasicMAPF.Solvers.AStar.CostsAndHeuristics;

import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;

import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.SingleAgentPlan;
import org.jetbrains.annotations.NotNull;

public interface AStarGAndH {

    float getH(SpaceTimeAstar.AStarState state);

    float getHToTargetFromLocation(@NotNull I_Coordinate target, @NotNull I_Location currLocation);

//    default float cost(Move move, int chooseHeuristic, boolean isAfterTargetExcludingFirstMoveToTarget){
//        return cost(move, chooseHeuristic);
//    }



    default float cost(Move move, int chooseHeuristic){//接口中用default修饰就可以不用再implements的类中再实现该方法，移动一次的cost为1
        float g = 1.0f;
        if(!move.preLocation.equals(move.curLocation)){
            if(chooseHeuristic == 1){
                g = move.preLocation.getOutgoingRangeTime().get(move.curLocation).get(0);
            }else if(chooseHeuristic == 2){
                g = move.preLocation.getOutgoingRangeTime().get(move.curLocation).get(1);
            }else{
               g = (float) (move.preLocation.getOutgoingRangeTime().get(move.curLocation).get(0) + move.preLocation.getOutgoingRangeTime().get(move.curLocation).get(1)) / 2;
            }
        }
        return g;
    }

    default int cost(SingleAgentPlan planForAgent){
        int res = 0;
        for (Move move : planForAgent) {
            res += cost(move, 0);
        }
        return res;
    }

    boolean isConsistent();  //启发的一致性，即 consistent Heuristic, 是用来约束和讨论关于可接受启发（admissible heuristic）的
}
