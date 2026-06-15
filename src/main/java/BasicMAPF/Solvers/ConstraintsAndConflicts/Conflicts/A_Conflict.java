package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.Enum_MapLocationType;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.Constraint;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;
import java.util.Random;

public abstract class A_Conflict {

    public final Enum_ConflictsType conflictsType;

    public final Agent agent1;
    public final Agent agent2;

    public final Pair pair;

    //随机选择
    public final int time;
    public final I_Location location;

//    public A_Conflict(Agent agent1, Agent agent2, I_Location location, int time) {
//        this.agent1 = agent1;
//        this.agent2 = agent2;
//        this.location = location;
//        this.time = time;
//    }

    public A_Conflict(Agent agent1, Agent agent2, I_Location location, Pair pair, Enum_ConflictsType conflictsType){
        this.agent1 = agent1;
        this.agent2 = agent2;
        this.location = location;
        this.pair = pair;
        this.time = getRandomConflictTime(pair);
        this.conflictsType = conflictsType;
    }


    public abstract Constraint[] getPreventingConstraints();
    public abstract Constraint[] getPreventingRangeConstraints();

    public int getRandomConflictTime(Pair pair){
        Random random = new Random();
        int min = pair.getLowerBound();
        int max = pair.getUpperBound();
        return random.nextInt(max - min + 1) + min;
    }


//    public static A_Conflict findConflicts(Move move1, Move move2){
//        if(move1 == null || move2 == null){
//            throw new IllegalArgumentException("无法比较空的move");
//        }
//        if(move1.timeNow == move2.timeNow){
//            A_Conflict conflict = VertexConflict.findConflicts(move1, move2);
//            if(conflict != null){
//                return conflict;
//            }else{
//                conflict = EdgeConflict.findConflicts(move1, move2);
//                return conflict;
//            }
//        }
//        return null;
//    }

    public Enum_ConflictsType getType(){
        return this.conflictsType;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof A_Conflict that)) return false;

        if (!pair.equals(that.pair)) return false;
        if (!agent1.equals(that.agent1)) return false;
        if (!agent2.equals(that.agent2)) return false;
        return location.equals(that.location);
    }

    @Override
    public int hashCode() {
        int result = agent1.hashCode();
        result = 31 * result + agent2.hashCode();
        result = 31 * result + pair.hashCode();
        result = 31 * result + location.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return String.format("Conflict Type: %s\n" +
                        "Agents Involved: %s and %s\n" +
                        "Location: %s\n" +
                        "Pair Range: [%d, %d]",
                this.conflictsType,
                this.agent1.ID, // 假设Agent类有getName()方法
                this.agent2.ID, // 同上
                this.location.toString(), // 假设I_Location实现了适当的toString()
                this.pair.getLowerBound(),
                this.pair.getUpperBound());
    }
}
