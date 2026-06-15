package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;

import java.util.Objects;

public class Constraint{

    /**
     * 特定时间对一个{@link BasicMAPF.Instance.Maps.I_Location location}的约束
     */

    private static int IDCounter = 0;

    private final int UniqueID = IDCounter++;

    /**
     * 有约束的agent
     */
    public final Agent agent;

    /**
     * 约束的时间
     */
    public final int time;

    public int waitingTime;


    public final I_Location preLocation;

    public final I_Location location;

    public Constraint(Agent agent, int time, I_Location preLocation, I_Location location) {
        if(time < 0 || location == null) throw new IllegalArgumentException();
        this.agent = agent;
        this.preLocation = preLocation;
        this.location = location;
        this.time = time;
    }



    public Constraint(int time, I_Location preLocation, I_Location location){
        this(null, time, preLocation, location);
    }

    public Constraint(Agent agent, int time, I_Location location){
        this(agent, time,null, location);
    }

    public Constraint(int time, I_Location location){
        this(null, time,null, location);
    }



    public boolean accepts(Move move){
        if(move == null) throw new IllegalArgumentException();
        return this.location != move.curLocation || this.time > move.pair.getUpperBound() || this.time < move.pair.getLowerBound()

                || (this.agent != null && !this.agent.equals(move.agent))

                || (this.preLocation != null && !this.preLocation.equals(move.preLocation));
    }

    public boolean rejects(Move move){
        return !this.accepts(move);
    }

    public boolean accepts(SingleAgentPlan plan){
        for (Move move : plan) {
            if (this.rejects(move)){
                return false;
            }
        }
        return true;
    }

    public boolean rejects(SingleAgentPlan plan){
        return !this.accepts(plan);
    }

    public void setWaitingTime(int waitingTime){
        this.waitingTime = waitingTime;
    }

    public int getUniqueID(){
        return this.UniqueID;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        Constraint that = (Constraint) o;

        if (time != that.time) return false;
        if (!Objects.equals(agent, that.agent)) return false;
        if (!Objects.equals(preLocation, that.preLocation)) return false;
        return location.equals(that.location);

    }

    @Override
    public int hashCode() {
        int result = agent != null ? agent.hashCode() : 0;
        result = 31 * result + time;
        result = 31 * result + (preLocation != null ? preLocation.hashCode() : 0);
        result = 31 * result + location.hashCode();
        return result;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Agent: ").append(agent != null ? agent.ID : "None").append("\n");  // 假设Agent类有getName()方法，如果没有请相应调整
        sb.append("Previous Location: ").append(preLocation != null ? preLocation.toString() : "None").append("\n");  // 确保I_Location实现了适当的toString()
        sb.append("Current Location: ").append(location.toString());  // 同上
        return sb.toString();
    }

}
