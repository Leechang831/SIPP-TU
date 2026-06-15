package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.Move;

/**
 * 利用键值快速找到约束集合
 */
public interface I_ConstraintGroupingKey {

    /**
     * 给定某个代理的最后一步（使其达到目标），如果该键下的约束可能相关，则返回true？
     */
    boolean relevantInTheFuture(Move finalMove);

    /**
     * @return key的时间
     */
    int getTime();

    I_Location getLocation();
}
