package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.TimeLocation;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class TimeLocationTables {

//    public final Map<TimeLocationManage, Set<Agent>> timeLocation_Agents;



    public final Map<I_Location, Set<Pair>> location_timeList;

    public final Map<I_Location, Set<TimeAgentManage>> location_timeAgent;

    public final Map<I_Location, Set<TimeAgentManage>> targetIncludeLocation_timeAgent;

    public final Map<I_Location, SingleAgentPlan> goal_plan;


    public TimeLocationTables() {

        this.location_timeList = new HashMap<>();
        this.targetIncludeLocation_timeAgent = new HashMap<>();
        this.location_timeAgent = new HashMap<>();
        this.goal_plan = new HashMap<>();
    }

    public TimeLocationTables(TimeLocationTables other){
//        this.timeLocation_Agents = new HashMap<>();
//        for ( Map.Entry<TimeLocationManage,Set<Agent>> timeLocationAgentFromOther: other.timeLocation_Agents.entrySet()){
//            this.timeLocation_Agents.put(timeLocationAgentFromOther.getKey(), new HashSet<>(timeLocationAgentFromOther.getValue()));
//        }


        this.location_timeList = new HashMap<>();
        for ( Map.Entry<I_Location,Set<Pair>> location_timeListFromOther: other.location_timeList.entrySet()){
            this.location_timeList.put(location_timeListFromOther.getKey(), new HashSet<>(location_timeListFromOther.getValue()));
        }

        this.location_timeAgent = new HashMap<>();
        for ( Map.Entry<I_Location,Set<TimeAgentManage>> location_timeAgentFromOther: other.location_timeAgent.entrySet()){
            this.location_timeAgent.put(location_timeAgentFromOther.getKey(), new HashSet<>(location_timeAgentFromOther.getValue()));
        }

        this.targetIncludeLocation_timeAgent = new HashMap<>();
        for ( Map.Entry<I_Location,Set<TimeAgentManage>> location_timeAgentFromOther: other.targetIncludeLocation_timeAgent.entrySet()){
            this.targetIncludeLocation_timeAgent.put(location_timeAgentFromOther.getKey(), new HashSet<>(location_timeAgentFromOther.getValue()));
        }

        this.goal_plan = new HashMap<>();
        this.goal_plan.putAll(other.goal_plan);
    }

    public TimeLocationTables copy(){
        return new TimeLocationTables(this);
    }

    public void addTimeLocation(TimeLocationManage timeLocation , SingleAgentPlan singleAgentPlan){

//        this.timeLocation_Agents.computeIfAbsent(timeLocation, k -> new HashSet<>());
//        this.timeLocation_Agents.get(timeLocation).add(singleAgentPlan.agent);
        //location_timeList改为存放已经到达的目标点
//        this.location_timeList.computeIfAbsent(timeLocation.location, k -> new HashSet<>());
//        //time换成pair
//        this.location_timeList.get(timeLocation.location).add(timeLocation.pair);

        this.location_timeAgent.computeIfAbsent(timeLocation.location, k -> new HashSet<>());
        TimeAgentManage timeAgentManage = new TimeAgentManage(timeLocation.pair, timeLocation.agent);
        this.location_timeAgent.get(timeLocation.location).add(timeAgentManage);
    }

    public void addGoalLocation(TimeLocationManage timeLocation , SingleAgentPlan singleAgentPlan){

        this.targetIncludeLocation_timeAgent.computeIfAbsent(timeLocation.location,  k -> new HashSet<>());
        TimeAgentManage timeAgentManage = new TimeAgentManage(timeLocation.pair, timeLocation.agent);
        this.targetIncludeLocation_timeAgent.get(timeLocation.location).add(timeAgentManage);
//        //location_timeList改为存放已经到达的目标点
//        this.location_timeList.computeIfAbsent(timeLocation.location, k -> new HashSet<>());
//        //time换成pair
//        this.location_timeList.get(timeLocation.location).add(timeLocation.pair);
    }

    public void addGoalTimeLocation(TimeLocationManage goalTimeLocation, SingleAgentPlan singleAgentPlan){

//        this.addTimeLocation(new TimeLocationManage(goalTimeLocation.pair, goalTimeLocation.location, goalTimeLocation.agent), singleAgentPlan);

        //添加到goal_agentTime，如果“put”方法已存在，它将更新其值
        //如果存在较早的目标（应该只在有共同目标的情况下实现吗？）
        SingleAgentPlan currentGoalPlanForLocation = this.goal_plan.get(goalTimeLocation.location);
        //todo 该怎么判断终点时间大小
        if (currentGoalPlanForLocation == null || currentGoalPlanForLocation.getEndPair().getLowerBound() > goalTimeLocation.pair.getUpperBound()){
            this.goal_plan.put(goalTimeLocation.location, singleAgentPlan);
        }

        this.location_timeList.computeIfAbsent(goalTimeLocation.location, k -> new HashSet<>());
        // 至少有一个agent占用的时间集
        Set<Pair> timeList = this.location_timeList.get(goalTimeLocation.location);
        timeList.add(goalTimeLocation.pair); // 添加计划的时间目标位置
    }



    public Set<TimeAgentManage> getAgentsAtTimeLocation(TimeLocationManage timeLocation){
//        return this.timeLocation_Agents.get(timeLocation);
        return this.location_timeAgent.get(timeLocation.location);

    }

    public TimeAgentManage getAgentAtGoalTime(I_Location goalLocation){
        SingleAgentPlan plan = this.goal_plan.get(goalLocation);
        if( plan == null ){
            return null;
        }
        TimeAgentManage agentAtGoal = new TimeAgentManage(plan.getEndPair(), plan.agent);
        return agentAtGoal;
    }

    public Set<TimeAgentManage> getPairAgentAtLocation(I_Location location){
        return this.location_timeAgent.get(location);
    }

//    public void removeTimeLocationFromAgentAtTimeLocation(TimeLocationManage timeLocation){
//        this.timeLocation_Agents.remove(timeLocation);
//    }

    public void removeGoalLocation(I_Location goalLocation){
        this.goal_plan.remove(goalLocation);
    }

    public void removeLocationFromTimeList(I_Location location){
        this.location_timeList.remove(location);
    }




    public static boolean equalsTimeLocations(Map<TimeLocation,Set<Agent>> expectedTimeLocation_agents, Map<TimeLocation,Set<Agent>> actualTimeLocation_agents){

        if( actualTimeLocation_agents.size() != expectedTimeLocation_agents.size() ){
            return false;
        }
        for (Map.Entry<TimeLocation,Set<Agent>> timeLocation_agents: expectedTimeLocation_agents.entrySet()){

            TimeLocation timeLocation = timeLocation_agents.getKey();
            Set<Agent> expectedAgents = expectedTimeLocation_agents.get(timeLocation);
            Set<Agent> actualAgents = actualTimeLocation_agents.get(timeLocation);
            if (! equalsAllAgents(expectedAgents,actualAgents)){
                return false;
            }
        }
        return true;
    }


    private static boolean equalsAllAgents(Set<Agent> expectedAgents, Set<Agent> actualAgents){

        if( expectedAgents.size() != actualAgents.size() ){
            return false;
        }

        for (Agent agent: expectedAgents){
            if (! actualAgents.contains(agent)){
                return false;
            }
        }
        return true;
    }

}
