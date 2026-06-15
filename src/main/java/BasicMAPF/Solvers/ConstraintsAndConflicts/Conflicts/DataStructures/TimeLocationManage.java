package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;

public class TimeLocationManage {

    public int time;
    public I_Location location;
    public Pair pair;
    public Agent agent;

    public TimeLocationManage(int time, I_Location location) {
        this.time = time;
        this.location = location;
    }

    public TimeLocationManage(Pair pair, I_Location location, Agent agent){
        this.pair = pair;
        this.location = location;
        this.agent = agent;

    }



    public TimeLocationManage setTo(int time, I_Location location){
        this.time = time;
        this.location = location;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeLocationManage that)) return false;

        if(!agent.equals(that.agent)) return false;
        if (!pair.equals(that.pair)) return false;
        return location.equals(that.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pair, location, agent);
    }
}
