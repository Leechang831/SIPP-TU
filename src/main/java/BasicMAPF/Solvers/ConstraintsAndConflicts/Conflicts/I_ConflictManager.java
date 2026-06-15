package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;

import java.util.HashMap;
import java.util.Map;

public interface I_ConflictManager {

    /**
     * 删除给定｛@link SingleAgentPlan｝中与代理相关的当前冲突和其他信息。
     * 添加与给定｛@link SingleAgentPlan｝有关的当前冲突和其他信息。
     */
    void addPlan(SingleAgentPlan singleAgentPlan);

    A_Conflict selectConflict();

    I_ConflictManager copy();

//    Map<Agent, Integer> getArbitraryWaitingTime(A_Conflict conflict);
}
