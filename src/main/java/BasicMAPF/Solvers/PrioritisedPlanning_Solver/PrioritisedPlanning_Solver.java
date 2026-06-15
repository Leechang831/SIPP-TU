package BasicMAPF.Solvers.PrioritisedPlanning_Solver;

import BasicMAPF.CostFunctions.I_SolutionCostFunction;
import BasicMAPF.CostFunctions.SOCCostFunction;
import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Solvers.*;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.AStarGAndH;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.DistanceTableAStarHeuristic;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.UnitCostsAndManhattanDistance;
import BasicMAPF.Solvers.AStar.RunParameters_SAAStar;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import BasicMAPF.Solvers.CBS.CBS_Solver;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.I_ConstraintSet;
import BasicMAPF.Solvers.SIPP.SIPP;
import BasicMAPF.Timeout;
import Environment.Config;
import Environment.Metrics.InstanceReport;

import java.util.*;

import static com.google.common.math.IntMath.factorial;

public class PrioritisedPlanning_Solver extends A_Solver {

    /*  = Fields =  */
    /*  = Constants =  */
    public static final String COMPLETED_INITIAL_ATTEMPTS_STR = "completed initial attempts";
    public static final String COMPLETED_CONTINGENCY_ATTEMPTS_STR = "completed contingency attempts";

    /*  = Fields related to the MAPF instance =  */
    /**
     * An array of {@link Agent}s to plan for, ordered by priority (descending).
     */
    private List<Agent> agents;

    private int generatedNodes;

    private int expandedNodes;
    private MAPF_Instance instance;

    /*  = Fields related to the run =  */

    private ConstraintSet constraints;
//    private ConstraintSet initialConstraints;
//
//
//    private ConstraintSet currentConstraints;

    private Random orderingsRNG;
    private Random singleAgentSolverRNG;

    /**
     * optional heuristic function to use in the low level solver.
     */
    private AStarGAndH singleAgentGAndH;

    /**
     * A {@link I_Solver solver}, to be used for solving sub-problems where only one agent is to be planned for, and the
     * existing {@link SingleAgentPlan plans} for other {@link Agent}s are to be avoided.
     */
    private final I_Solver lowLevelSolver;
    /**
     * How to sort the agents. This sort determines their priority. The first agent will be treated as having
     * the highest priority, the one after will have the second highest priority, and so forth.
     */

    /**
     * How to sort the agents. This sort determines their priority. The first agent will be treated as having
     * the highest priority, the one after will have the second highest priority, and so forth.
     */
    private final Comparator<Agent> agentComparator;

    private final RestartsStrategy restartsStrategy;

    /**
     * The cost function to evaluate solutions with.
     */
    private final I_SolutionCostFunction solutionCostFunction;

    /**
     * if agents share goals, they will not conflict at their goal.
     */
    public boolean sharedGoals;
    /**
     * If true, agents staying at their source (since the start) will not conflict
     */
    public boolean sharedSources;
    public boolean reportIndvAttempts = false;
    public boolean stableAStarAsSeed = false;

    private Set<I_Coordinate> separatingVerticesSet;

    /*  = Constructors =  */

    /**
     * Constructor.
     *
     * @param lowLevelSolver A {@link I_Solver solver}, to be used for solving sub-problems where only one agent is to
     *                       be planned for, and the existing {@link SingleAgentPlan plans} for other
     *                       {@link Agent}s are to be avoided.
     */
    public PrioritisedPlanning_Solver(I_Solver lowLevelSolver) {
        this(lowLevelSolver, null, null, null, null, null);
    }

    /**
     * Constructor.
     *
     * @param agentComparator How to sort the agents. This sort determines their priority. High priority first.
     */
    public PrioritisedPlanning_Solver(Comparator<Agent> agentComparator) {
        this(null, agentComparator, null, null, null, null);
    }

    /**
     * Constructor.
     *
     * @param lowLevelSolver   A {@link I_Solver solver}, to be used for solving sub-problems for only one agent.
     * @param agentComparator  How to sort the agents. This sort determines their priority. High priority first.
     * @param costFunction     A cost function to evaluate solutions with. Only used when using random restarts.
     * @param restartsStrategy how to do restarts.
     * @param sharedGoals      if agents share goals, they will not conflict at their goal.
     */
    public PrioritisedPlanning_Solver(I_Solver lowLevelSolver, Comparator<Agent> agentComparator,
                                      I_SolutionCostFunction costFunction, RestartsStrategy restartsStrategy,
                                      Boolean sharedGoals, Boolean sharedSources) {
        this.lowLevelSolver = Objects.requireNonNullElseGet(lowLevelSolver, SpaceTimeAstar::new);
        this.agentComparator = agentComparator;
        this.solutionCostFunction = Objects.requireNonNullElse(costFunction, new SOCCostFunction());
        // 默认使用一次确定性重排（把失败的 agent 提到最前面再试一次），避免某个顺序卡死直接失败
        this.restartsStrategy = Objects.requireNonNullElseGet(restartsStrategy,
                () -> new RestartsStrategy(RestartsStrategy.reorderingStrategy.deterministicRescheduling,
                        2, RestartsStrategy.reorderingStrategy.none, false));
        this.sharedGoals = Objects.requireNonNullElse(sharedGoals, false);
        this.sharedSources = Objects.requireNonNullElse(sharedSources, false);
    }


    /**
     * Default constructor.
     */
    public PrioritisedPlanning_Solver() {
        this(null, null, null, null, null, null);
    }

    /*  = initialization =  */

    /**
     * Initialises the object in preparation to solving an {@link MAPF_Instance}.
     * @param instance - the instance that we will have to solve.
     * @param parameters - parameters that affect the solution process.
     */
    @Override
    protected void init(MAPF_Instance instance, RunParameters parameters, int chooseHeuristic){
        super.init(instance, parameters, chooseHeuristic);

        this.agents = new ArrayList<>(instance.agents);
        this.instance = instance;
        this.constraints = parameters.constraints == null ? new ConstraintSet(): parameters.constraints;
//        this.constraints.setSharedGoals(this.sharedGoals);
//        this.constraints.setSharedSources(this.sharedSources);
        this.orderingsRNG = new Random(42);
        this.singleAgentSolverRNG = new Random(42);
        this.singleAgentGAndH = null;
        // if we were given a comparator for agents, sort the agents according to this priority order.
        if (this.agentComparator != null){
            this.agents.sort(this.agentComparator);
        }
//        // if we were given a specific priority order to use for this instance, overwrite the order given by the comparator.
//        if(parameters.priorityOrder != null && parameters.priorityOrder.length > 0) {
//            reorderAgentsByPriority(parameters.priorityOrder, this.agents);
//        }

        // 如果没传，就用一个默认的 Manhattan 启发式
        if (this.singleAgentGAndH == null) {
            // 这里构造函数需要一个 target，用第一个 agent 的目标坐标当个默认值即可
            // 注意：agent.target 已经是 I_Coordinate 的话就可以直接用
            I_Coordinate defaultTarget = this.agents.get(0).target;
            this.singleAgentGAndH = new UnitCostsAndManhattanDistance(defaultTarget);
        }

    }

    /*  = algorithm =  */
    protected Solution runAlgorithm(MAPF_Instance instance, RunParameters parameters) {
        return solvePrioritisedPlanning(instance, this.constraints);
    }

    /**
     * The main loop that solves the MAPF problem.
     * The basic idea of the algorithm is to solve a single agent path finding problem for each agent while avoiding the
     * plans of previous agents.
     * It returns a valid solution, but does not guarantee optimality.
     * @return a valid, yet non-optimal {@link Solution} to an {@link MAPF_Instance}.
     * @param instance problem instance
     * @param initialConstraints constraints to solve under
     */
    protected Solution solvePrioritisedPlanning(MAPF_Instance instance, ConstraintSet initialConstraints) {
        Solution bestSolution = null;
        float bestSolutionCost = Float.MAX_VALUE;
        int numPossibleOrderings = factorial(this.agents.size());
        Set<List<Agent>> attemptedOrderings = new HashSet<>();
        attemptedOrderings.add(new ArrayList<>(agents));
        Set<List<Agent>> deterministicOrderings = new HashSet<>();
        deterministicOrderings.add(new ArrayList<>(agents));
        RestartsStrategy.reorderingStrategy reorderingStrategy = null;

        // if using any sort of restarts, try more than once
        for (int attemptNumber = 1 ; ; attemptNumber++) {
            Solution solution = new Solution();
            ConstraintSet currentConstraints = new ConstraintSet(initialConstraints);
            Agent agentWeFailedOn = null;
            // get a heuristic per agent according to the current order
            double[] h = agents.stream().mapToDouble(agent -> singleAgentGAndH.getHToTargetFromLocation(agent.target, instance.map.getMapLocation(agent.source))).toArray();
            double naiveLowerBound = Arrays.stream(h).sum();
            double currentH = naiveLowerBound;
            double currentCost = 0;

            // solve for each agent while avoiding the plans of previous agents (standard PrP)
            for (int i = 0; i < agents.size(); i++) {
                Agent agent = agents.get(i);
                if (checkTimeout() || (bestSolution != null && checkSoftTimeout())) break;

                // if the cost of the next agent increases current cost beyond the current best, no need to finish search/iteration. // TODO add heuristic here too (or only here?)
                float maxCost = bestSolution != null ?
                        bestSolutionCost - solutionCostFunction.solutionCost(solution)
                        : Float.POSITIVE_INFINITY;
                // solve the subproblem for one agent
                 SingleAgentPlan planForAgent = solveSubproblem(agent, instance, currentConstraints, maxCost, solution, this.restartsStrategy.randomizeAStar);

                // if an agent is unsolvable, then we can't return a valid solution for the instance (at least for this order of planning). return null.
                if (planForAgent == null) {
                    solution = null;
                    agentWeFailedOn = agent;
                    break;
                }
                //save the plan for this agent
                solution.putPlan(planForAgent);

                // if the lower bound on the cost of the solution is already higher than the best solution, we can stop
                int newPlanCost = singleAgentGAndH.cost(planForAgent);
                currentCost += newPlanCost;
                currentH -= h[i];
                if (bestSolution != null && currentCost + currentH >= bestSolutionCost) {
                    if (Config.INFO >= 2){
                        System.out.println("PrP: Stopping attempt early after " + (i+1) + " agents planned, due to lower bound. Solution cost: "
                                + currentCost + " solution h: " + currentH + " (lower bound = " + (currentCost+currentH) + ")"
                                + ", best cost: " + bestSolutionCost);
                    }
                    solution = null;
                    break;
                }


                //add constraints to prevent the next agents from conflicting with the new plan
                currentConstraints.addAll(currentConstraints.allConstraintsForPlan(planForAgent));
            }

            /* = random/deterministic restarts = */

            if (checkTimeout() || (bestSolution != null && checkSoftTimeout())) break;
            bestSolution = chooseBestSolution(bestSolution, solution);
            bestSolutionCost = bestSolution != null ? this.solutionCostFunction.solutionCost(bestSolution) : bestSolutionCost;

            // report the completed attempt
            reportCompletedAttempt(attemptNumber, bestSolution);

            if (attemptedOrderings.size() == numPossibleOrderings && !restartsStrategy.randomizeAStar){
                break; // exhausted all possible orderings
            }
            else if (bestSolutionCost == naiveLowerBound){
                if (Config.INFO >= 2){
                    System.out.println("PrP: Stopping early due to finding optimal solution");
                }
                break; // found optimal solution
            }

            if (restartsStrategy.hasInitial() && attemptNumber < restartsStrategy.minAttempts){
                reorderingStrategy = restartsStrategy.initialRestarts;
            }
            else if (bestSolution == null && attemptNumber >= restartsStrategy.minAttempts && restartsStrategy.hasContingency()){
                reorderingStrategy = restartsStrategy.contingencyRestarts;
            }
            else if (!restartsStrategy.randomizeAStar){
                break;
            }

            if (reorderingStrategy == RestartsStrategy.reorderingStrategy.randomRestarts){
                do { // do not repeat orderings unless A* is randomized
                    Collections.shuffle(this.agents, this.orderingsRNG);
                }
                while (!restartsStrategy.randomizeAStar && (attemptedOrderings.contains(this.agents) || deterministicOrderings.contains(this.agents)) );

                attemptedOrderings.add(new ArrayList<>(this.agents));
            }
            else if (reorderingStrategy == RestartsStrategy.reorderingStrategy.deterministicRescheduling){
                if (agentWeFailedOn != null){
                    this.agents.remove(agentWeFailedOn);
                    this.agents.add(0, agentWeFailedOn);
                    if (!restartsStrategy.randomizeAStar && deterministicOrderings.contains(this.agents)){
                        break; // deterministic ordering can end up in a loop - terminates if repeats itself
                    }

                    ArrayList<Agent> newOrdering = new ArrayList<>(this.agents);
                    deterministicOrderings.add(newOrdering);
                    attemptedOrderings.add(newOrdering);
                }
                else { // deterministic restarts only restarts if no solution was found
                    break;
                }
            }
            // else: don't re-order. if the single agent solver is deterministic, nothing will change
        }

//        return finalizeSolution(bestSolution);
        return bestSolution;
    }

    private void reportCompletedAttempt(int attemptNumber, Solution bestSolution) {
        if (attemptNumber <= restartsStrategy.minAttempts){
            if (reportIndvAttempts){
                this.instanceReport.putIntegerValue("attempt #" + attemptNumber + " cost", bestSolution != null ? Math.round(this.solutionCostFunction.solutionCost(bestSolution)) : -1);
                this.instanceReport.putIntegerValue("attempt #" + attemptNumber + " time", (int)((System.nanoTime()/1000000)-super.startTime));
            }
            this.instanceReport.putIntegerValue(COMPLETED_INITIAL_ATTEMPTS_STR, attemptNumber);
        }
        else if (attemptNumber > restartsStrategy.minAttempts && restartsStrategy.hasContingency()){
            this.instanceReport.putIntegerValue(COMPLETED_CONTINGENCY_ATTEMPTS_STR, attemptNumber - restartsStrategy.minAttempts);
        }
    }

    private Solution chooseBestSolution(Solution bestSolution, Solution solution) {
        if (bestSolution == null && solution != null){
            bestSolution = solution;
            super.runtimeToFirstSolution = (int) Timeout.elapsedMSSince_NSAccuracy(super.startTime);
            if (Config.INFO >= 2){
                Integer completedInitialAttempts = instanceReport.getIntegerValue(COMPLETED_INITIAL_ATTEMPTS_STR);
                System.out.println("PrP: Found first solution, with cost " + solutionCostFunction.solutionCost(solution) + " at attempt " + (completedInitialAttempts == null ? 1 : completedInitialAttempts));
            }
        }
        else if (solution != null && solutionCostFunction.solutionCost(solution) < solutionCostFunction.solutionCost(bestSolution)){
            if (Config.INFO >= 2){
                System.out.println("PrP: Found new best solution, with cost " + solutionCostFunction.solutionCost(solution) + " at attempt " + instanceReport.getIntegerValue(COMPLETED_INITIAL_ATTEMPTS_STR));
            }
            bestSolution = solution;
        }
        return bestSolution;
    }

//    private Solution finalizeSolution(Solution bestSolution) {
//        return (transientMAPFSettings.isTransientMAPF() && bestSolution != null) ? new TransientMAPFSolution(bestSolution) : bestSolution;
//    }

    protected SingleAgentPlan solveSubproblem(Agent currentAgent, MAPF_Instance fullInstance, ConstraintSet constraints,
                                              float maxCost, Solution solutionSoFar, boolean randomizeAStar) {
        //create a sub-problem
        MAPF_Instance subproblem = fullInstance.getSubproblemFor(currentAgent);
        InstanceReport subproblemReport = initSubproblemReport(fullInstance);
        RunParameters subproblemParameters = getSubproblemParameters(subproblem, subproblemReport, constraints, maxCost, solutionSoFar, randomizeAStar);

        //solve sub-problem
        Solution singleAgentSolution = this.lowLevelSolver.solve(subproblem, subproblemParameters, 0);
        digestSubproblemReport(subproblemReport);
        if (singleAgentSolution != null){
            return singleAgentSolution.getPlanFor(currentAgent);
        }
        else{ //agent is unsolvable
            return null;
        }
    }

    private static InstanceReport initSubproblemReport(MAPF_Instance instance) {
        InstanceReport subproblemReport = new InstanceReport();
        subproblemReport.putStringValue("Parent Instance", instance.name);
        subproblemReport.putStringValue("Parent Solver", PrioritisedPlanning_Solver.class.getSimpleName());
        subproblemReport.keepSolutionString = false;
        return subproblemReport;
    }

    protected RunParameters getSubproblemParameters(MAPF_Instance subproblem, InstanceReport subproblemReport,
                                                    ConstraintSet constraints, float maxCost, Solution solutionSoFar,
                                                    boolean randomizeAStar){
        long timeLeftToTimeout = Math.max(super.maximumRuntime - (System.nanoTime()/1000000 - super.startTime), 0);
        RunParameters params = new RunParameters(timeLeftToTimeout, constraints, instanceReport, solutionSoFar);
        if (randomizeAStar){
            params.randomNumberGenerator = this.singleAgentSolverRNG;
        }
        else if (stableAStarAsSeed){
            params.randomNumberGenerator = new Random(42);
        }
        params.fBudget = maxCost;

        return params;
    }


    /*  = wind down =  */

    @Override
    protected void writeMetricsToReport(Solution solution) {
        super.writeMetricsToReport(solution);
        super.instanceReport.putStringValue(InstanceReport.StandardFields.instanceName, this.instance.extendedName);
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.numAgents, this.instance.agents.size());
        super.instanceReport.putStringValue(InstanceReport.StandardFields.solver, this.name + " with " + this.lowLevelSolver.name());
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.generatedNodes, this.generatedNodes);
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.expandedNodes, this.expandedNodes);
        if(solution != null){
            instanceReport.putFloatValue(InstanceReport.StandardFields.solutionCost, solutionCostFunction.solutionCost(solution));
            instanceReport.putStringValue(InstanceReport.StandardFields.solutionCostFunction, solutionCostFunction.name());
        }
    }

    /**
     * Clears local fields, to allow the garbage collector to clear the memory that is no longer in use.
     * All fields should be cleared by this method. Any data that might be relevant later should be passed as part
     * of the {@link Solution} that is output by {@link #(MAPF_Instance, RunParameters)}, or written to an {@link Environment.Metrics.InstanceReport}.
     */
    @Override
    protected void releaseMemory() {
        super.releaseMemory();
        this.constraints = null;
        this.agents = null;
        this.instanceReport = null;
        this.singleAgentGAndH = null;
        this.orderingsRNG = null;
        this.singleAgentSolverRNG = null;
    }
}
