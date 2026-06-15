package BasicMAPF.Instance;


import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Instance.Maps.I_Map;

import java.util.Collection;
import java.util.List;
import java.util.Set;

/**
 * 代表一个MAPF问题
 */
public class MAPF_Instance {

    public final String name;

    public final String extendedName;

    public final I_Map map;

    public final List<Agent> agents;

    private int ObstaclePercentage = -1;

    public MAPF_Instance(String name, I_Map map, Agent[] agents, String extendedName) {
        if(name == null || map == null || agents == null){throw new IllegalArgumentException();}
        this.name = name;
        this.map = map;
        this.agents = List.of(agents); //unmodifiable list
        this.extendedName = extendedName;
    }

    public MAPF_Instance(String name, String extendedName, I_Map map, Agent[] agents) {
        if(name == null || map == null || agents == null){throw new IllegalArgumentException();}
        this.name = name;
        this.extendedName = extendedName;
        this.map = map;
        this.agents = List.of(agents);
    }

    public MAPF_Instance(String name, I_Map map, Agent[] agents) {
        this(name, map, agents, name);
    }

    MAPF_Instance(String name, I_Map map, List<Agent> agents, String extendedName) {
        this(name, map, agents.toArray(Agent[]::new), extendedName);
    }

    MAPF_Instance(String name, I_Map map, List<Agent> agents) {
        this(name, map, agents.toArray(Agent[]::new));
    }

    public MAPF_Instance getSubproblemFor(Agent agent){
        if(agent == null || !this.agents.contains(agent)){throw new IllegalArgumentException("Agent not present in instance.");}
        return new MAPF_Instance(name+"-agent" + agent.ID, map, new Agent[]{agent});
    }

    public void setObstaclePercentage(int obstaclePercentage){
        this.ObstaclePercentage = obstaclePercentage;
    }

    public int getObstaclePercentage(){
        return this.ObstaclePercentage;
    }

    public MAPF_Instance getSubproblemWithout(Collection<? extends I_Location> mapLocations){
        if(mapLocations == null){throw new IllegalArgumentException("mapLocations can't be null");}
        return new MAPF_Instance(name+"-reducedMap", map.getSubmapWithout(mapLocations), agents);
    }

}
