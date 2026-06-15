package BasicMAPF.Solvers.AStar.CostsAndHeuristics;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.*;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import org.apache.commons.collections4.map.LRUMap;

import javax.annotation.Nullable;
import java.util.*;

public class DistanceTableAStarHeuristic implements AStarGAndH {

    //private final Map<I_Location, Map<I_Location, Integer>> distanceDictionaries;
    private final Map<I_Location, Map<I_Location, Integer>> optTimeDictionaries;
    private final Map<I_Location, Map<I_Location, Integer>> pesTimeDictionaries;

    private int chooseHeuristic;

    private final I_Map map;

//    public Map<I_Location, Map<I_Location, Integer>> getDistanceDictionaries() {
//        return distanceDictionaries;
//    }

    public DistanceTableAStarHeuristic(List<? extends Agent> agents, I_Map map, int chooseHeuristic) {
        this(agents, map, chooseHeuristic, null);
    }

    /**
     * 构造器。创建一个dicti，记录从地图上任何地方到任何agent目标的任何位置的真实距离
     *
     * @param agents
     * @param map
     * @param lruCacheSize 用于存储距离字典的LRU缓存的大小。如果为null，则不使用缓存。
     */
    public DistanceTableAStarHeuristic(@Nullable List<? extends Agent> agents, I_Map map, int chooseHeuristic, @Nullable Integer lruCacheSize) {
        this.map = map;
        if (lruCacheSize != null && lruCacheSize < 1)
            throw new IllegalArgumentException("If used, the LRU cache size must be at least 1.");
        //this.distanceDictionaries = getInitDistanceDictionaries(lruCacheSize);
        this.optTimeDictionaries = getInitOptTimeDictionaries(lruCacheSize);
        this.pesTimeDictionaries = getInitPesTimeDictionaries(lruCacheSize);
        this.chooseHeuristic = chooseHeuristic;
        if (agents != null) {
            if (lruCacheSize != null && lruCacheSize < agents.size())
                throw new IllegalArgumentException("LRU cache size must be at least as large as the number of agents.");
            for (Agent agent : agents) {
                addAgentToHeuristic(agent, chooseHeuristic);
            }
        }
    }


//    public DistanceTableAStarHeuristic(@NotNull I_ExplicitMap map, @org.jetbrains.annotations.Nullable Integer lruCacheSize) {
//        this.map = map;
//        if (lruCacheSize != null && lruCacheSize < 1)
//            throw new IllegalArgumentException("If used, the LRU cache size must be at least 1.");
//        if (lruCacheSize != null && lruCacheSize < map.getAllLocations().size())
//            throw new IllegalArgumentException("lruCacheSize must be at least as large as the number of locations in the map (" + map.getAllLocations().size() + ")");
//        //this.distanceDictionaries = getInitDistanceDictionaries(lruCacheSize);
//        this.optTimeDictionaries = getInitOptTimeDictionaries(lruCacheSize);
//        this.pesTimeDictionaries = getInitPesTimeDictionaries(lruCacheSize);
//        for (I_Location location : map.getAllLocations()) {
//            addTargetToHeuristic(location);
//        }
//    }

    private Map<I_Location, Map<I_Location, Integer>> getInitDistanceDictionaries(Integer lruCacheSize) {
        return lruCacheSize != null ? new LRUMap<>(lruCacheSize) : new HashMap<>();
    }

    private Map<I_Location, Map<I_Location, Integer>> getInitOptTimeDictionaries(Integer lruCacheSize) {
        return lruCacheSize != null ? new LRUMap<>(lruCacheSize) : new HashMap<>();
    }

    private Map<I_Location, Map<I_Location, Integer>> getInitPesTimeDictionaries(Integer lruCacheSize) {
        return lruCacheSize != null ? new LRUMap<>(lruCacheSize) : new HashMap<>();
    }

    public void addAgentToHeuristic(Agent agent, int chooseHeuristic) {
        I_Location location = map.getMapLocation(agent.target);
        if (location == null) {
            throw new IllegalArgumentException(agent.target.getClass().getSimpleName() + " " + agent.target +
                    " doesn't correspond to any " + Vertex.class.getSimpleName());
        }
        //addTargetToHeuristic(location);
        if (chooseHeuristic == 1) {
            addTargetToOptHeuristic(location);
        } else if (chooseHeuristic == 2) {
            addTargetToPesHeuristic(location);
        }
    }

//    public void addTargetToHeuristic(I_Location target) {
//        if (!distanceDictionaries.containsKey(target)){
//            //this map will be added to distanceDictionaries for every agent
//            Map<I_Location, Integer> mapForAgent = new HashMap<>();
//            this.distanceDictionaries.put(target, mapForAgent);
//
//            //distance of a vertex from itself
//            this.distanceDictionaries.get(target).put(target, 0);
//
//            // reverse edges, moving back from the target, traversing against the direction of the edges
//            List<I_Location> neighbors = target.incomingEdges();
//            LinkedList<I_Location> queue = new LinkedList<>(neighbors);
//
//            int distance = 1;
//            int count = queue.size();
//
//            while (!(queue.isEmpty())) {
//                I_Location i_location = queue.remove(0);
//
//                //if a graphMapLocation didn't get a distance yet
//                if (!(this.distanceDictionaries.get(target).containsKey(i_location))) {
//                    this.distanceDictionaries.get(target).put(i_location, distance);
//
//                    // traversing edges in reverse back from current vertex
//                    List<I_Location> neighborsLocation = i_location.incomingEdges();
//                    queue.addAll(neighborsLocation);
//                }
//
//                 count--;
//                if (count == 0) { //full level/round of neighbors has finished
//                    distance++;
//                    count = queue.size(); //start new level with distance plus one
//                }
//            }
//        }
//    }

    public void addTargetToOptHeuristic(I_Location target) {
        if (!optTimeDictionaries.containsKey(target)) {
            //this map will be added to distanceDictionaries for every agent
            Map<I_Location, Integer> mapForAgent = new HashMap<>();
            this.optTimeDictionaries.put(target, mapForAgent);

            //distance of a vertex from itself
            this.optTimeDictionaries.get(target).put(target, 0);

            // reverse edges, moving back from the target, traversing against the direction of the edges
            List<I_Location> neighbors = target.incomingEdges();
            HashMap<I_Location, Integer> neighborsOptTime = target.getIncomingOptTime();
            LinkedList<I_Location> queue = new LinkedList<>(neighbors);
            LinkedList<int[]> queueOptTime = new LinkedList<>();
            //设计一个queue的对应list，queueTime
            for (I_Location i : neighbors) {
                queueOptTime.add(new int[]{0, neighborsOptTime.get(i)});
            }
            //int count = queue.size();
            int optH = 1;
            while (!(queue.isEmpty())) {
                I_Location i_location = queue.remove(0);
                int[] relatedTime = queueOptTime.remove(0);
                optH = relatedTime[0] + relatedTime[1];
                //if a graphMapLocation didn't get a distance yet
                if (!(this.optTimeDictionaries.get(target).containsKey(i_location)) ||
                        (this.optTimeDictionaries.get(target).containsKey(i_location) &&
                                optH < this.optTimeDictionaries.get(target).get(i_location))) {
                    this.optTimeDictionaries.get(target).put(i_location, optH);
                    // traversing edges in reverse back from current vertex
                    List<I_Location> neighborsLocation = i_location.incomingEdges();
                    HashMap<I_Location, Integer> neighborsLocationOptH = i_location.getIncomingOptTime();
                    queue.addAll(neighborsLocation);
                    for (I_Location i : neighborsLocation) {
                        queueOptTime.add(new int[]{optH, neighborsLocationOptH.get(i)});
                    }
                }
            }
        }
    }

    public void addTargetToPesHeuristic(I_Location target) {
        if (!pesTimeDictionaries.containsKey(target)) {
            //this map will be added to distanceDictionaries for every agent
            Map<I_Location, Integer> mapForAgent = new HashMap<>();
            this.pesTimeDictionaries.put(target, mapForAgent);

            //distance of a vertex from itself
            this.pesTimeDictionaries.get(target).put(target, 0);

            // reverse edges, moving back from the target, traversing against the direction of the edges
            List<I_Location> neighbors = target.incomingEdges();
            HashMap<I_Location, Integer> neighborsPesTime = target.getIncomingPesTime();
            LinkedList<I_Location> queue = new LinkedList<>(neighbors);
            LinkedList<int[]> queuePesTime = new LinkedList<>();
            //设计一个queue的对应list，queueTime
            for (I_Location i : neighbors) {
                queuePesTime.add(new int[]{0, neighborsPesTime.get(i)});
            }
            //int count = queue.size();
            int pesH = 1;
            while (!(queue.isEmpty())) {
                I_Location i_location = queue.remove(0);
                int[] relatedTime = queuePesTime.remove(0);
                pesH = relatedTime[0] + relatedTime[1];
                //if a graphMapLocation didn't get a distance yet
                if (!(this.pesTimeDictionaries.get(target).containsKey(i_location)) ||
                        (this.pesTimeDictionaries.get(target).containsKey(i_location) &&
                                pesH < this.pesTimeDictionaries.get(target).get(i_location))) {
                    this.pesTimeDictionaries.get(target).put(i_location, pesH);
                    // traversing edges in reverse back from current vertex
                    List<I_Location> neighborsLocation = i_location.incomingEdges();
                    HashMap<I_Location, Integer> neighborsLocationPesH = i_location.getIncomingPesTime();
                    queue.addAll(neighborsLocation);
                    for (I_Location i : neighborsLocation) {
                        queuePesTime.add(new int[]{pesH, neighborsLocationPesH.get(i)});
                    }
                }
            }
        }
    }

    @Override
    public float getH(SpaceTimeAstar.AStarState state) {
        return getHToTargetFromLocation(state.getMove().agent.target, state.getMove().curLocation);
    }


    public float getHToTargetFromLocation(I_Coordinate target, I_Location currLocation) {
        //Map<I_Location, Integer> relevantDictionary = this.distanceDictionaries.get(map.getMapLocation(target));
        if (this.chooseHeuristic == 1) {
            Map<I_Location, Integer> relevantOptTimeDictionary = this.optTimeDictionaries.get(map.getMapLocation(target));
            Integer h = relevantOptTimeDictionary.get(currLocation);
            if (h != null){
                return (float)h;
            }
            else if (map.isStronglyConnected()) {
                throw new IllegalArgumentException("It seems the target is unreachable from the location, even though this is " +
                        "a strongly connected graph. Are target and location valid for this map?");
            } else {
                return Float.POSITIVE_INFINITY;
            }
        } else if (this.chooseHeuristic == 2) {
            Map<I_Location, Integer> relevantPesTimeDictionary = this.pesTimeDictionaries.get(map.getMapLocation(target));
            Integer h = relevantPesTimeDictionary.get(currLocation);
            if (h != null){
                return (float)h;
            }
            else if (map.isStronglyConnected()) {
                throw new IllegalArgumentException("It seems the target is unreachable from the location, even though this is " +
                        "a strongly connected graph. Are target and location valid for this map?");
            } else {
                return Float.POSITIVE_INFINITY;
            }
        }else{
            throw new IllegalArgumentException("wrong heuristic");
        }

        //Integer h = relevantDictionary.get(currLocation);
//        if (h != null){
//            return (float)h;
//        }
//        else if (map.isStronglyConnected()) {
//            throw new IllegalArgumentException("It seems the target is unreachable from the location, even though this is " +
//                    "a strongly connected graph. Are target and location valid for this map?");
//        } else {
//            return Float.POSITIVE_INFINITY;
//        }
    }


    @Override
    public boolean isConsistent() {
        return true;
    }

}
