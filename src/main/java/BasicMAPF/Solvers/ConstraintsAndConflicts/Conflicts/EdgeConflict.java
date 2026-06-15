package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.RangeConstraint;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;

public class EdgeConflict extends A_Conflict{

    /**
     *代表弧冲突，(a1,a2,v2,v1,t)，表示a1在t时刻从v1移动到了v2，a2在t时刻从v2移动到了v1，即t时刻a1在v2，a2在v1
     */
    public final I_Location agent2_destination;

    public EdgeConflict(Agent agent1, Agent agent2, I_Location agent1_destination, I_Location agent2_destination, Pair pair, Enum_ConflictsType conflictsType) {
        super(agent1, agent2, agent1_destination, pair, conflictsType);
        this.agent2_destination = agent2_destination;
    }

//    public static boolean haveConflicts(Move move1, Move move2){
//        return move1.preLocation.equals(move2.curLocation) && move1.curLocation.equals(move2.preLocation);
//    }

//    public static A_Conflict findConflicts(Move move1, Move move2){
//        if(EdgeConflict.haveConflicts(move1, move2)){
//            return new EdgeConflict(move1.agent, move2.agent, move1.curLocation, move2.curLocation, move1.timeNow);
//        }
//        else{
//            return null;
//        }
//    }

    public Constraint[] getPreventingConstraints(){
        return new Constraint[]{

                new Constraint(agent1, time, agent2_destination, location),
                new Constraint(agent2, time, location, agent2_destination)
        };
    }

    public RangeConstraint[] getPreventingRangeConstraints(){
        return new RangeConstraint[]{
                new RangeConstraint(agent1, time, pair, agent2_destination, location, conflictsType),
                new RangeConstraint(agent2, time, pair, location, agent2_destination, conflictsType),
        };
    }
    /**
     *(a1,a2,v2,v1,t)和镜像(a2,a1,v1,v2,t)也是相等的
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EdgeConflict that)) return false;
        return pair.equals(that.pair) &&
                ( // all equals
                        Objects.equals(agent1, that.agent1) &&
                                Objects.equals(agent2, that.agent2) &&
                                Objects.equals(location, that.location)&&
                                Objects.equals(agent2_destination, that.agent2_destination)
                )
                ||
                ( // mirror image
                        Objects.equals(agent1, that.agent2) &&
                                Objects.equals(agent2, that.agent1) &&
                                Objects.equals(location, that.agent2_destination)&&
                                Objects.equals(agent2_destination, that.location)
                );
    }

    @Override
    public int hashCode() {
        int result = agent1.hashCode();
        result = 31 * result + location.hashCode();
        // order between the pairs doesn't matter
        result = result +
                (agent2.hashCode() * 31 + agent2_destination.hashCode());
        result = 31 * result + pair.hashCode();
        return result;
    }

}
