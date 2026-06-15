package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;
import java.util.Random;

public class RangeConstraint extends Constraint{

   public Pair pair;

    private final Enum_ConflictsType constraintType;


    public RangeConstraint(Agent agent, int time, Pair pair, I_Location preLocation, I_Location location, Enum_ConflictsType constraintType) {
        super(agent, time, preLocation, location);
        this.pair = pair;
        this.constraintType = constraintType;
    }

    public RangeConstraint(Agent agent, int time, Pair pair, I_Location location, Enum_ConflictsType constraintType){
        this(agent, time, pair, null, location, constraintType);
    }

    public Enum_ConflictsType getConstraintType() {
        return constraintType;
    }

//    private void setBounds(int range){
//        this.lowerBound = this.time;
//        this.upperBound = this.time + range;
//    }


    public void setPair(Pair pair) {
        this.pair = pair;
    }

    public boolean accepts(Move move){
        if(move == null) throw new IllegalArgumentException();

//        return this.location != move.curLocation || NotInRange(move.pair)
//                || (this.agent != null && !this.agent.equals(move.agent) )
//                || (this.preLocation != null && !move.preLocation.equals(this.preLocation));



        boolean intersectsWithCur = move.curLocation.equals(this.location);
        //当前move的agent等于约束的agent，并且这个约束是目标约束
        boolean moveToTarget = this.getConstraintType() == Enum_ConflictsType.TARGET;
        boolean isInRange = (!moveToTarget ? this.inRange(move.pair) : this.inRangeTarget(move.pair));

        return (this.agent != null && !this.agent.equals(move.agent)) || !intersectsWithCur || !isInRange || (this.preLocation != null && !move.preLocation.equals(this.preLocation));
    }


    public boolean NotInRange(Pair pair){
        return this.pair.getLowerBound() > pair.getUpperBound() || this.pair.getUpperBound() < pair.getLowerBound();
    }

    public boolean inRange(Pair pair){
        return !(this.pair.getLowerBound() > pair.getUpperBound() || this.pair.getUpperBound() < pair.getLowerBound());
    }


    public boolean inRangeTarget(Pair pair){
        return !(pair.getUpperBound() < this.pair.getLowerBound());
    }


    public Constraint getConstraint(int time){
//        return new Constraint_Robust(this.agent, time, this.prevLocation, this.location);
        return new Constraint(this.agent, time, this.preLocation, this.location);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        RangeConstraint that = (RangeConstraint) o;

        if (!Objects.equals(agent, that.agent)) return false;
        if (!Objects.equals(preLocation, that.preLocation)) return false;
        if (!Objects.equals(location, that.location)) return false;
        return pair.equals(that.pair);
    }

    @Override
    public int hashCode() {
        int result = agent != null ? agent.hashCode() : 0;
        result = 31 * result + pair.hashCode();
        result = 31 * result + (preLocation != null ? preLocation.hashCode() : 0);
        result = 31 * result + location.hashCode();
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder(super.toString());  // 使用父类的toString()方法获取基本信息
        sb.append("\nTime Range: [").append(pair.getLowerBound()).append(", ").append(pair.getUpperBound()).append("]");
        sb.append("\nConstraint Type: ").append(constraintType);
        return sb.toString();
    }

}
