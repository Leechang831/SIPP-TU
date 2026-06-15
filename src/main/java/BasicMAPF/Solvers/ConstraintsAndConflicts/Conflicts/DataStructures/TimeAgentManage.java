package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;

public class TimeAgentManage {

    public Pair pair;
    public Agent agent;


    public TimeAgentManage(Pair pair, Agent agent){
        this.pair = pair;
        this.agent = agent;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimeAgentManage that)) return false;

        if (!pair.equals(that.pair)) return false;
        return agent.equals(that.agent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pair, agent);
    }
}
