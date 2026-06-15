package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Solvers.Move;

/**
 * 允许求解器避免创建许多冲突的计划
 */
public interface I_ConflictAvoidanceTable {

    /**
     * 返回计划与此移动冲突的代理数量
     * @param move 代理想要进行的移动
     * @param isALastMove 此移动是否是代理的最后一次移动，意味着代理将永远留在那里
     * @return 本次行动计划冲突的agent数量
     */
    int numConflicts(Move move, boolean isALastMove);

}
