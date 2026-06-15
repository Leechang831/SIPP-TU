package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Solvers.Pair;

import java.util.Objects;

public class AgentAtGoal {

    public Agent agent;
    public Pair pair;

    /**
     *
     * @param agent - {@inheritDoc}
     * @param pair - An int of the time unit in the solution
     */
    public AgentAtGoal(Agent agent, Pair pair) {
        this.agent = agent;
        this.pair = pair;
    }

    public AgentAtGoal setTo(Agent agent, Pair pair){
        this.agent = agent;
        this.pair = pair;
        return this;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof AgentAtGoal that)) return false;

        if (pair != that.pair) return false;
        return agent.equals(that.agent);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pair, agent);
    }
}
