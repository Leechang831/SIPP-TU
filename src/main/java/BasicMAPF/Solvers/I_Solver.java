package BasicMAPF.Solvers;

import BasicMAPF.Instance.MAPF_Instance;

/**
 * 实现接口{@link I_Solver}的叫做求解器
 *
 *
 */
public interface I_Solver {

    /*求解器名字*/
    String name();


    /**
     * 求解一个MAPF问题实例
     * @param instance 实例即地图
     * @param parameters 扩展问题实例或更改此特定问题的解算器行为的参数
     * @return a {@link Solution}，或者null如果超过规定求解时间
     */
    Solution solve(MAPF_Instance instance, RunParameters parameters, int chooseHeuristic);


}
