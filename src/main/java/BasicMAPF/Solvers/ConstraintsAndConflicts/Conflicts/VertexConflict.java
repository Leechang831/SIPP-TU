package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.TimeLocationManage;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.RangeConstraint;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;

public class VertexConflict extends A_Conflict{

    public VertexConflict(Agent agent1, Agent agent2, I_Location location, Pair pair, Enum_ConflictsType conflictsType) {
        super(agent1, agent2, location, pair, conflictsType);
    }

//    public VertexConflict(Agent agent1, Agent agent2, TimeLocationManage timeLocation){
//        super(agent1, agent2, timeLocation.location, timeLocation.time);
//    }


    /**
     *
     * 假设timeNow相同，判断是否有节点冲突，如果有返回冲突节点(a1,a2,v,t)，没有返回null
     */
//    public static boolean haveConflicts(Move move1, Move move2){
//        return move1.curLocation.equals(move2.curLocation);
//    }
//
//    public static A_Conflict findConflicts(Move move1, Move move2){
//        if(VertexConflict.haveConflicts(move1, move2)){
//            return new VertexConflict(move1.agent, move2.agent, move1.curLocation, move1.timeNow);
//        }else {
//            return null;
//        }
//    }



    public Constraint[] getPreventingConstraints(){

        return new Constraint[]{
                new Constraint(agent1, time, location),
                new Constraint(agent2, time, location)
        };
    }

    public RangeConstraint[] getPreventingRangeConstraints(){
        return new RangeConstraint[]{
                new RangeConstraint(agent1, time, pair, location, conflictsType),
                new RangeConstraint(agent2, time, pair, location, conflictsType),
        };
    }
    /**
     * 重写equals和hashcode，因为不区分：<a1, a2>和<a2, a1>
     */
    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(!(o instanceof A_Conflict conflict)) return false;
        return pair.equals(conflict.pair) &&
                ((  Objects.equals(agent1, conflict.agent1) && Objects.equals(agent2, conflict.agent2)) ||
                        (   Objects.equals(agent1, conflict.agent2) && Objects.equals(agent2, conflict.agent1))  ) &&
                Objects.equals(location, conflict.location);
    }

    @Override
    public int hashCode() {
        int result = agent1.hashCode() + agent2.hashCode();
        result = 31 * result + pair.hashCode();
        result = 31 * result + location.hashCode();
        return result;
    }
}
