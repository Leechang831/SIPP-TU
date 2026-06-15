package BasicMAPF.Instance;

import BasicMAPF.Instance.Maps.I_Coordinate;

public class Agent {

    public final int ID;
    public  final I_Coordinate source;
    public  final I_Coordinate target;

    public final int priority;

    public Agent(int ID, I_Coordinate source, I_Coordinate target) {
        this.ID = ID;
        this.source = source;
        this.target = target;
        this.priority = 1;
    }

    public Agent(int ID, I_Coordinate source, I_Coordinate target, int priority) {
        this.ID = ID;
        this.source = source;
        this.target = target;
        this.priority = priority;
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Agent)) return false;

        Agent agent = (Agent) o;

        if (ID != agent.ID) return false;
        if (!source.equals(agent.source)) return false;
        return target.equals(agent.target);
    }



    @Override
    public int hashCode() {
        int result = ID;
        result = 31 * result + source.hashCode();
        result = 31 * result + target.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Agent{" +
                "ID=" + ID + ", source=" + source + ", target=" + target +
                '}';
    }
}
