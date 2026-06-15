package BasicMAPF.Solvers;


import BasicMAPF.Instance.Agent;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import Environment.Metrics.InstanceReport;

import java.util.Objects;
import java.util.Random;

/**
 * 求解器{@link I_Solver}需要的一组参数用来求解MAPF实例
 */
public class RunParameters{

//    private static final long DEFAULT_TIMEOUT = 100000*60*5; //DebugTest
    private static final long DEFAULT_TIMEOUT = 1000*60*5; //默认运行时间5min

    /**
     * 分配给搜索的最大运行时间
     */
    public final long timeout;

    /**
     * 用于anytime算法
     * 超过softTimeout后，求解器应该尝试返回一个解决方案
     */
    public final long softTimeout;

    /**
     * 求解器使用这些约束开始求解过程，但是约束会添加或者减少
     */
    public final ConstraintSet constraints;

    /**
     *运行生成的实例报告，利于生成节点，求解时间之类
     */
    public final InstanceReport instanceReport;

    public Random randomNumberGenerator;

    public float fBudget = Float.POSITIVE_INFINITY;
    /**
     * 已经存在的方法，求解器以此为基础
     * 求解器应该添加或者修正此方法而不是创建一个新的方法
     */
    public Solution existingSolution;

//    public final Agent[] priorityOrder;

    /* =Constructors= */

    public RunParameters(Long timeout, ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution, Long softTimeout) {
        this.timeout = Objects.requireNonNullElse(timeout, DEFAULT_TIMEOUT);
        this.softTimeout = Objects.requireNonNullElse(softTimeout, this.timeout);
        if(this.softTimeout > this.timeout){
            throw new IllegalArgumentException("softTimeout parameter must be <= timeout parameter");
        }
        this.constraints = constraints;
        this.instanceReport = instanceReport;
        this.existingSolution = existingSolution;
//        this.priorityOrder = priorityOrder;
    }

    public RunParameters(Long timeout, ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution) {
        this(timeout, constraints, instanceReport, existingSolution, null);
    }

    public RunParameters(ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution) {
        this(null, constraints, instanceReport, existingSolution, null);
    }

    public RunParameters(ConstraintSet constraints, InstanceReport instanceReport) {
        this(constraints, instanceReport, null);
    }


    public RunParameters(InstanceReport instanceReport, Solution existingSolution) {
        this(null, instanceReport, existingSolution);
    }


    public RunParameters(InstanceReport instanceReport) {
        this(null, instanceReport, null);
    }

    public RunParameters(ConstraintSet constraints) {
        this(constraints, null, null);
    }

    public RunParameters(Solution existingSolution) {
        this(null, null, existingSolution);
    }

    public RunParameters(long timeout) {
        this(timeout, null, null, null, null);
    }

    public RunParameters() {
        this(null, null, null);
    }

    public RunParameters(RunParameters runParameters) {
        this(runParameters.timeout, runParameters.constraints, runParameters.instanceReport, runParameters.existingSolution, runParameters.softTimeout);
    }
}
