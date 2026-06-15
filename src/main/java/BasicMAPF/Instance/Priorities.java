package BasicMAPF.Instance;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * agent优先级
 */
public class Priorities {

    private PrioritiesPolicy policy;

    private final int[] priorities;

    private Integer[] prioritiesImbalanced;

    public Priorities() {
        this.priorities = new int[0];
        setPolicy(PrioritiesPolicy.NO_PRIORITIES, this.priorities);
    }

    public Priorities(PrioritiesPolicy policy, int[] priorities) {
        if(policy == null || priorities == null){
            this.priorities = new int[0];
            setPolicy(PrioritiesPolicy.NO_PRIORITIES, this.priorities);
        }else{
            this.priorities = priorities;
            Arrays.sort(this.priorities);
            setPolicy(policy, this.priorities);
        }
    }

    private void setPolicy(PrioritiesPolicy policy, int[] priorities){
        if(policy == PrioritiesPolicy.FOUR_TO_ONE_ROBIN){
            List<Integer> newPrioritiesImbalanced = new ArrayList<>();
            int duplications = 1;
            for (int priorityIndex = priorities.length - 1; priorityIndex >= 0 ; priorityIndex--) {
                int priority = priorities[priorityIndex];
                //从最后一个优先级开始，并随着我们进入第一个优先级而增加重复次数
                for (int i = 0; i < duplications; i++) {
                    //在尾部插入
                    newPrioritiesImbalanced.add(0,priority);
                }
                duplications *= 4;
            }
            this.prioritiesImbalanced = newPrioritiesImbalanced.toArray(new Integer[0]);
        }
        this.policy = policy;
    }

    /**
     *返回根据所有agent的索引应分配给agent的优先级
     * @param agentIndex
     * @param numAgents
     * @return
     */
    public int getPriorityForAgent(int agentIndex, int numAgents){
        int numPriorities = priorities.length;
        if(policy == PrioritiesPolicy.ROUND_ROBIN){
            return priorities[getRoundRobinIndex(agentIndex, numPriorities)];
        }
        else if(policy == PrioritiesPolicy.FOUR_TO_ONE_ROBIN){
            return prioritiesImbalanced[getRoundRobinIndex(agentIndex, prioritiesImbalanced.length)];
        }
        else if(policy == PrioritiesPolicy.HEAVY_FIRST || policy == PrioritiesPolicy.LIGHT_FIRST){
            int agentsPerPriority = Math.floorDiv(numAgents, numPriorities);
            //如果代理的数量在优先级之间没有平均分配，那么最后一个优先级将得到剩余的
            int priorityIndex = Math.min(Math.floorDiv(agentIndex, agentsPerPriority), numPriorities - 1);
            return priorities[policy == PrioritiesPolicy.LIGHT_FIRST ? priorityIndex : numPriorities - 1 - priorityIndex];
        }
        else{  //NO_PRIORITIES
            return 1;
        }
    }

    private int getRoundRobinIndex(int agentIndex, int numPriorities){
        return agentIndex - (Math.floorDiv(agentIndex, numPriorities)) * numPriorities;
    }
    public enum PrioritiesPolicy{
        /**
         * 所有agent优先级为1
         */
        NO_PRIORITIES,
        /**
         * 高的优先级放在首位
         */
        HEAVY_FIRST,
        /**
         * 低的优先级放在首位
         */
        LIGHT_FIRST,
        /**
         * 循坏
         */
        ROUND_ROBIN,
        /**
         * 就像循环赛一样，但对于前一个优先级的每四个，下一个优先级中的一个。
         */
        FOUR_TO_ONE_ROBIN
    }

}
