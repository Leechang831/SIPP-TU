package BasicMAPF.Solvers;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;

import java.util.*;
import java.util.function.Consumer;

public class Solution implements Iterable<SingleAgentPlan> {

    private static final int looseMaxSolutionStringChars = 10000 /*lines*/ * 20 /*chars (roughly)*/;
    private final Map<Agent, SingleAgentPlan> agentPlans;
    public Solution(Map<Agent, SingleAgentPlan> agentPlans) {
        this.agentPlans = new HashMap<>(agentPlans);
    }

    public Solution(Iterable<? extends SingleAgentPlan> plans){ //无边界通配符，可以接受任何继承SingleAgentPlan的类型
        if(plans instanceof Solution sol){
            this.agentPlans = new HashMap<>(sol.agentPlans);
        }else{
            Map<Agent, SingleAgentPlan> agentPlanMap = new HashMap<>();
            for(SingleAgentPlan plan : plans){
                agentPlanMap.put(plan.agent, plan);
            }
            this.agentPlans = agentPlanMap;
        }
    }


    public Solution(){
        this(new HashMap<>());
    }

    /*根据agent查找其已规划路径*/
    public SingleAgentPlan getPlanFor(Agent agent){
        return agentPlans.get(agent);
    }

    /*将各个agent路径加入Solutions中*/
    public SingleAgentPlan putPlan(SingleAgentPlan singleAgentPlan){
        if(singleAgentPlan == null){
            throw new IllegalArgumentException();
        }
        return this.agentPlans.put(singleAgentPlan.agent, singleAgentPlan);
    }

//    public boolean isValidSolution(){
//        return this.isValidSolution(false, false);
//    }
//
//    public boolean isValidSolution(boolean sharedGoals, boolean sharedSources){
//        List<SingleAgentPlan> allPlans = new ArrayList<>(agentPlans.values());
//        for (int i = 0; i < allPlans.size(); i++) {
//            SingleAgentPlan plan1 = allPlans.get(i);
//            for (int j = i+1; j < allPlans.size(); j++) {
//                SingleAgentPlan plan2 = allPlans.get(j);
//                if(plan1.conflictsWith(plan2, sharedGoals, sharedSources)) {
//                    return false;
//                }
//            }
//        }
//        return true;
//    }

//    public boolean solves(MAPF_Instance instance){
//        return this.solves(instance, false, false);
//    }

//    public boolean solves(MAPF_Instance instance, boolean sharedGoals, boolean sharedSources){
//        // check that the solution is conflict free
//        if (!isValidSolution(sharedGoals, sharedSources))
//            return false;
//        // check that the solution covers all agents and no other agents
//        if (!this.agentPlans.keySet().containsAll(instance.agents) || !instance.agents.containsAll(this.agentPlans.keySet()))
//            return false;
//        for (SingleAgentPlan plan :
//                agentPlans.values()) {
//            // if start at goal is represented as empty plan, that plan is always internally consistent
//            if (plan.size() == 0){
//                continue;
//            }
//            // check start and end at source and target
//            if (!plan.moveAt(plan.getFirstMoveTime()).preLocation.equals(instance.map.getMapLocation(plan.agent.source)) /*start at source*/
//                    || !plan.moveAt(plan.getEndTime()).curLocation.equals(instance.map.getMapLocation(plan.agent.target))) /*end at target*/
//            {
//                return false;
//            }
//            // agents always move from a vertex to its neighbor
//            Move prevMove = plan.moveAt(plan.getFirstMoveTime());
//            // check that the move is internally consistent
//            if (!(prevMove.preLocation.isNeighbor(prevMove.curLocation) || prevMove.preLocation.equals(prevMove.curLocation)))
//                return false;
//            for (int time = plan.getFirstMoveTime() + 1; time <= plan.getEndTime(); time++) {
//                Move currMove = plan.moveAt(time);
//                // check that the move is internally consistent
//                if (!(currMove.preLocation.isNeighbor(currMove.curLocation) || currMove.preLocation.equals(currMove.curLocation)))
//                    return false;
//                // check that the move is consistent with the next move
//                if (!prevMove.curLocation.equals(currMove.preLocation))
//                    return false;
//                // check that the time of the move is consistent with the next move
//                if (currMove.timeNow-prevMove.timeNow != 1)
//                    return false;
//                prevMove = currMove;
//            }
//        }
//        return true;
//    }

    /*solution中的agents数*/
    public int size(){
        return agentPlans.size();
    }

    /*计算总代价SOC*/
    public float sumIndividualCosts(){
        float SOC = 0.0f;
        for(SingleAgentPlan plan : agentPlans.values()){
            SOC += plan.getCost();
        }
        return SOC;
    }

    public int sumOfConflicts(){
        int num = 0;
        for(SingleAgentPlan plan : agentPlans.values()){
            num += plan.getNumOfConflicts();
        }
        return num;
    }

    /*计算优先级总代价*/
    public int sumIndividualCostsWithPriorities(){
        int SOC = 0;
        for(SingleAgentPlan plan : agentPlans.values()){
            SOC += plan.getCost() * plan.agent.priority;
        }
        return SOC;
    }

    /*计算makespan*/
    public float makespan(){
        float maxCost = 0.0f;
        for(SingleAgentPlan plan : agentPlans.values()){
            maxCost = Math.max(maxCost, plan.getCost());
        }
        return maxCost;
    }




    @Override
    public String toString() {
        return this.readableToString().toString();
    }


    public StringBuilder readableToString(){
        StringBuilder sb = new StringBuilder();
        List<Agent> agents = new ArrayList<>(this.agentPlans.keySet());
        Collections.sort(agents, Comparator.comparing(agent -> agent.ID));
        for(Agent agent : agents){
            sb.append(this.agentPlans.get(agent));
            if (sb.length() > looseMaxSolutionStringChars){
                sb.append("... (truncated)");
                break;
            }
        }
        sb.append('\n');
        return sb;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Solution solution)) return false;

        return agentPlans.equals(solution.agentPlans);
    }

    @Override
    public int hashCode() {
        return agentPlans.hashCode();
    }

    /*  = Iterator Interface =  */

    @Override
    public Iterator<SingleAgentPlan> iterator() {
        return agentPlans.values().iterator();
    }

    @Override
    public void forEach(Consumer<? super SingleAgentPlan> action) {
        agentPlans.values().forEach(action);
    }

    @Override
    public Spliterator<SingleAgentPlan> spliterator() {
        return agentPlans.values().spliterator();
    }

}
