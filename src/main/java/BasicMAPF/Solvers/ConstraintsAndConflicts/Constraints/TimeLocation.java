package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;

public class TimeLocation implements I_ConstraintGroupingKey{
    public final I_Location location;
    public final int time;

    public TimeLocation(Constraint constraint){
        this.location = constraint.location;
        this.time = constraint.time;
    }

    public TimeLocation(Move move){
        this.location = move.curLocation;
        this.time = move.timeNow;
    }

    public TimeLocation(TimeLocation toCopy){
        this.location = toCopy.location;
        this.time = toCopy.time;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeLocation that)) return false;

        if (time != that.time) return false;
        return location.equals(that.location);

    }

    @Override
    public int hashCode() {
        int result = location.hashCode();
        result = 31 * result + time;
        return result;
    }

    @Override
    public boolean relevantInTheFuture(Move finalMove) {
        return this.time > finalMove.timeNow && this.location.equals(finalMove.curLocation);
    }

    @Override
    public int getTime() {
        return this.time;
    }

    @Override
    public I_Location getLocation() {
        return this.location;
    }
}
