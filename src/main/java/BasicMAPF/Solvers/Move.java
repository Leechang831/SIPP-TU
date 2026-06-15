package BasicMAPF.Solvers;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;

import java.util.Objects;

/**
 * 单个agent的单步移动
 */
public class Move {

    public final Agent agent;

//    public float g = 1.0f;
    /**
     * 移动后的时间
     * 例：(a1,v0,t0)移动后(a1,v1,t1)，timeNow是t1
     */
    public final int timeNow;

    /**
     * 移动后的range time
     * 例：(a1,v0,(t0,t1))移动后(a1,v1,(t2,t3))，timeNow是t1
     */

    public final Pair pair;
    /**
     * 移动前位置
     */
    public final I_Location preLocation;

    /**
     * 移动后位置
     */
    public final I_Location curLocation;

    /**
     * 在起点
     */
    public boolean isStayAtSource = false;

    public Move(Agent agent, int timeNow, Pair pair, I_Location preLocation, I_Location curLocation) {
        if(agent == null || timeNow < 1 || pair.getLowerBound() < 1 || pair.getUpperBound() < 1 || preLocation == null || curLocation ==null){
            throw new IllegalArgumentException();
        }
        this.agent = agent;
        this.timeNow = timeNow;
        this.pair = pair;
        this.preLocation = preLocation;
        this.curLocation = curLocation;
    }

//
//    public float getG(int chooseHeuristic, int waitingTime){
//
//    }

    @Override
    public String toString() {
        return this.readableToString().toString();
    }

    public StringBuilder readableToString(){
        StringBuilder sb = new StringBuilder();
        sb.append('\n').append(this.timeNow).append(".").append("[").append(this.pair.getLowerBound()).append(",").append(this.pair.getUpperBound()).append("]:").
                append(this.preLocation.getCoordinate()).append("->").append(this.curLocation.getCoordinate());
        return sb;
    }

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(o == null || getClass() != o.getClass()) return  false;

        Move move = (Move) o;

        if(!pair.equals(move.pair)) return false;
        if(!preLocation.equals(move.preLocation)) return false;
        return curLocation.equals(move.curLocation);
    }

    @Override
    public int hashCode() {
        int result = pair.hashCode();
        result = 31 * result + preLocation.hashCode();
        result = 31 * result + curLocation.hashCode();
        return result;
    }
}
