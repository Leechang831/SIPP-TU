package BasicMAPF.Solvers.PBS;

import BasicMAPF.CostFunctions.I_SolutionCostFunction;
import BasicMAPF.CostFunctions.SOCCostFunction;
import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Solvers.A_Solver;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.AStarGAndH;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.UnitCostsAndManhattanDistance;
import BasicMAPF.Solvers.I_Solver;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.RunParameters;
import BasicMAPF.Solvers.SingleAgentPlan;
import BasicMAPF.Solvers.Solution;
import BasicMAPF.Solvers.AStar.SpaceTimeAstar;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.A_Conflict;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.ConflictManager;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.ConflictSelectionStrategy;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.MinTimeConflictSelectionStrategy;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import BasicMAPF.Solvers.SIPP.SIPP;
import Environment.Metrics.InstanceReport;

import java.util.*;

/**
 * A lightweight Java port of the Priority-Based Search (PBS) algorithm.
 * This implementation follows the reference C++ version (Jiaoyang Li, PBS)
 * and reuses the existing low-level solver and conflict detection utilities
 * from the current codebase.
 *
 * Notes:
 * - Search is depth-first on the priority order space.
 * - Each node stores a total ordering over agents. Child nodes enforce a
 *   different relative priority for a conflicting pair, then replan in that order.
 * - Low-level planning uses the provided {@link I_Solver} (defaults to SpaceTimeAstar)
 *   with constraints induced by higher-priority agents' plans.
 */
public class PBS_Solver extends A_Solver {

    private final I_Solver lowLevelSolver;
    private final I_SolutionCostFunction costFunction;
    private final Comparator<Agent> initialComparator;
    private final boolean sharedGoals;
    private final boolean sharedSources;
    private final ConflictSelectionStrategy conflictSelectionStrategy;
    private static final boolean DEBUG = false;
    private static final boolean TRACE_COSTS = false;
    private static final Integer TRACE_AGENT_ID = 13;
    private static final boolean TRACE_LOW_LEVEL_FAILURES = false;
    private static final long RESTART_RANDOM_SEED = 0L;

    private List<Agent> agents;
    private MAPF_Instance instance;
    private ConstraintSet baseConstraints;
    private AStarGAndH singleAgentGAndH;

    private int generatedNodes;
    private int expandedNodes;

    public PBS_Solver() {
        this(null, null, null, null, null, null);
    }

    public PBS_Solver(I_Solver lowLevelSolver, Comparator<Agent> initialComparator,
                      I_SolutionCostFunction costFunction, Boolean sharedGoals, Boolean sharedSources) {
        this(lowLevelSolver, initialComparator, costFunction, sharedGoals, sharedSources, null);
    }

    public PBS_Solver(I_Solver lowLevelSolver, Comparator<Agent> initialComparator,
                      I_SolutionCostFunction costFunction, Boolean sharedGoals, Boolean sharedSources,
                      ConflictSelectionStrategy conflictSelectionStrategy) {
        super.name = "PBS";
        this.lowLevelSolver = Objects.requireNonNullElseGet(lowLevelSolver, SpaceTimeAstar::new);
        this.initialComparator = initialComparator;
        this.costFunction = Objects.requireNonNullElse(costFunction, new SOCCostFunction());
        this.sharedGoals = Objects.requireNonNullElse(sharedGoals, false);
        this.sharedSources = Objects.requireNonNullElse(sharedSources, false);
        this.conflictSelectionStrategy = Objects.requireNonNullElseGet(conflictSelectionStrategy, MinTimeConflictSelectionStrategy::new);
    }

    @Override
    protected void init(MAPF_Instance instance, RunParameters parameters, int chooseHeuristic) {
        super.init(instance, parameters, chooseHeuristic);
        this.instance = instance;
        this.agents = new ArrayList<>(instance.agents);
        if (initialComparator != null) {
            this.agents.sort(initialComparator);
        }
        this.baseConstraints = parameters.constraints == null
                ? new ConstraintSet(this.sharedGoals, this.sharedSources)
                : new ConstraintSet(parameters.constraints);
        this.generatedNodes = 0;
        this.expandedNodes = 0;

        // Default heuristic for low-level if one is needed
        if (this.singleAgentGAndH == null && !agents.isEmpty()) {
            I_Coordinate defaultTarget = this.agents.get(0).target;
            this.singleAgentGAndH = new UnitCostsAndManhattanDistance(defaultTarget);
        }
    }

    @Override
    protected Solution runAlgorithm(MAPF_Instance instance, RunParameters parameters) {
        Random random = new Random(RESTART_RANDOM_SEED);
        boolean firstAttempt = true;

        while (!checkTimeout()) {
            Deque<PbsNode> open = new ArrayDeque<>();
            Set<List<Agent>> seenOrderings = new HashSet<>();

            // Root: plan all agents without priority-induced constraints
            if (!firstAttempt) {
                Collections.shuffle(this.agents, random);
                if (TRACE_LOW_LEVEL_FAILURES) {
                    System.out.println("[PBS] Random restart with ordering " + formatOrdering(this.agents));
                }
            }
            firstAttempt = false;
            PbsNode root = buildNodeWithOrdering(this.agents, false);
            if (root != null) {
                open.push(root);
                seenOrderings.add(root.ordering);
            } else {
                continue; // shuffle and retry until timeout
            }

            while (!open.isEmpty() && !checkTimeout()) {
                PbsNode node = open.pop();
                expandedNodes++;
                // if (DEBUG) {
                //     System.out.println("[PBS] Pop ordering=" + formatOrdering(node.ordering)
                //             + ", conflicts=" + node.conflicts.size()
                //             + ", selected=" + (node.selectedConflict == null ? "null" : node.selectedConflict));
                // }

                if (node.selectedConflict == null || node.conflicts.isEmpty()) {
                    System.out.println("[PBS] Final ordering=" + formatOrdering(node.ordering));
                    if (TRACE_COSTS) {
                        logPlanCosts(node.solution);
                        logAgentPlan(node.solution, TRACE_AGENT_ID);
                    }
                    return node.solution;
                }

                // Choose a conflict using the same strategy as CBS via ConflictManager (already selected in node)
                A_Conflict conflict = node.selectedConflict;
                Agent a1 = conflict.agent1;
                Agent a2 = conflict.agent2;

                List<Agent> order1 = enforceOrder(node.ordering, a1, a2);
                if (!order1.equals(node.ordering) && seenOrderings.add(order1)) {
                    PbsNode child1 = buildNodeWithOrdering(order1);
                    if (child1 != null) {
                        open.push(child1);
                    } 
                    else if (TRACE_LOW_LEVEL_FAILURES) {
                        System.out.println("[PBS] Child build failed (order " + a1.ID + " > " + a2.ID + ") for conflict "
                                + formatConflict(conflict));
                    }
                }

                List<Agent> order2 = enforceOrder(node.ordering, a2, a1);
                if (!order2.equals(node.ordering) && seenOrderings.add(order2)) {
                    PbsNode child2 = buildNodeWithOrdering(order2);
                    if (child2 != null) {
                        open.push(child2);
                    } 
                    else if (TRACE_LOW_LEVEL_FAILURES) {
                        System.out.println("[PBS] Child build failed (order " + a2.ID + " > " + a1.ID + ") for conflict "
                                + formatConflict(conflict));
                    }
                }
            }
            // exhausted this ordering; loop will reshuffle and retry until timeout
        }

        return null;
    }

    /**
     * Builds a PBS node by planning agents sequentially according to the provided ordering.
     * Higher-priority agents are planned first; their plans are turned into constraints
     * for lower-priority agents when enforcePriorityConstraints is true.
     */
    private PbsNode buildNodeWithOrdering(List<Agent> ordering) {
        return buildNodeWithOrdering(ordering, true);
    }

    /**
     * @param enforcePriorityConstraints when true, lower-priority agents are planned with
     *                                   constraints derived from higher-priority plans.
     *                                   Set to false for the root node to get unconstrained
     *                                   initial paths for all agents.
     */
    private PbsNode buildNodeWithOrdering(List<Agent> ordering, boolean enforcePriorityConstraints) {
        ConstraintSet cumulativeConstraints = enforcePriorityConstraints
                ? new ConstraintSet(this.baseConstraints)
                : null;
        Solution solution = new Solution();

        for (Agent agent : ordering) {
            if (checkTimeout()) {
                return null;
            }
            ConstraintSet constraintsForAgent = enforcePriorityConstraints
                    ? cumulativeConstraints
                    : this.baseConstraints;
            SingleAgentPlan plan = solveSubproblem(agent, constraintsForAgent, solution);
            if (plan == null) {
                if (DEBUG) {
                    System.out.println("[PBS] Failed to plan for agent " + agent.ID + " under ordering "
                            + formatOrdering(ordering));
                } else if (TRACE_LOW_LEVEL_FAILURES) {
                    System.out.println("[PBS] Low-level failed | agent=" + agent.ID
                            + " | enforcePriority=" + enforcePriorityConstraints
                            + " | ordering=" + formatOrdering(ordering));
                }
                return null; // infeasible under this ordering
            }
            solution.putPlan(plan);
            if (enforcePriorityConstraints) {
                cumulativeConstraints.addAll(cumulativeConstraints.allConstraintsForPlan(plan));
            }
        }

        ConflictManager conflictManager = buildConflictManager(solution);
        Set<A_Conflict> conflicts = filterRealConflicts(conflictManager.getAllConflicts(), solution);
        A_Conflict selectedConflict = conflicts.isEmpty() ? null : conflictManager.selectConflict();
        while (selectedConflict != null && !isRealConflict(selectedConflict, solution)) {
            conflicts.remove(selectedConflict);
            selectedConflict = conflicts.isEmpty() ? null : conflictManager.selectConflict();
        }
        float cost = costFunction.solutionCost(solution);
        generatedNodes++;
        if (DEBUG) {
            System.out.println("[PBS] Built node ordering=" + formatOrdering(ordering)
                    + ", cost=" + cost + ", conflicts=" + conflicts.size()
                    + ", selected=" + (selectedConflict == null ? "null" : selectedConflict));
            if (selectedConflict != null) {
                Agent a1 = selectedConflict.agent1;
                Agent a2 = selectedConflict.agent2;
                System.out.println("[PBS] Plan for agent " + a1.ID + ": " + formatPlan(solution.getPlanFor(a1)));
                System.out.println("[PBS] Plan for agent " + a2.ID + ": " + formatPlan(solution.getPlanFor(a2)));
            }
        }
        return new PbsNode(new ArrayList<>(ordering), solution, conflicts, selectedConflict, cost);
    }

    private SingleAgentPlan solveSubproblem(Agent agent, ConstraintSet constraints, Solution solutionSoFar) {
        MAPF_Instance subproblem = instance.getSubproblemFor(agent);
        InstanceReport subReport = new InstanceReport();
        subReport.keepSolutionString = false;
        long timeLeft = Math.max(super.maximumRuntime - (System.nanoTime() / 1_000_000L - super.startTime), 0);
        // Do not pass existingSolution: it can cause the low-level to reuse partial plans and ignore fresh constraints.
        RunParameters params = new RunParameters(timeLeft, new ConstraintSet(constraints), subReport, null);

        Solution singleAgentSolution = this.lowLevelSolver.solve(subproblem, params, this.chooseHeuristic);
        digestSubproblemReport(subReport);
        if (singleAgentSolution == null) {
            if (TRACE_LOW_LEVEL_FAILURES) {
                int constraintBuckets = constraints == null ? 0 : constraints.getEntrySet().size();
                System.out.println("[PBS] Low-level returned null | agent=" + agent.ID
                        + " | timeLeftMs=" + timeLeft
                        + " | constraintBuckets=" + constraintBuckets);
            }
            return null;
        }
        return singleAgentSolution.getPlanFor(agent);
    }

    private ConflictManager buildConflictManager(Solution solution) {
        ConflictManager conflictManager = new ConflictManager(
                this.conflictSelectionStrategy, this.sharedGoals, this.sharedSources);
        for (SingleAgentPlan plan : solution) {
            conflictManager.addPlan(plan);
        }
        return conflictManager;
    }

    private List<Agent> enforceOrder(List<Agent> ordering, Agent higher, Agent lower) {
        List<Agent> newOrder = new ArrayList<>(ordering);
        int idxHigh = newOrder.indexOf(higher);
        int idxLow = newOrder.indexOf(lower);
        if (idxHigh == -1 || idxLow == -1) {
            return newOrder;
        }
        if (idxHigh < idxLow) {
            return newOrder; // already satisfied
        }
        newOrder.remove(idxHigh);
        idxLow = newOrder.indexOf(lower);
        newOrder.add(idxLow, higher);
        return newOrder;
    }

    private String formatOrdering(List<Agent> ordering) {
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int i = 0; i < ordering.size(); i++) {
            sb.append(ordering.get(i).ID);
            if (i < ordering.size() - 1) {
                sb.append(",");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private String formatPlan(SingleAgentPlan plan) {
        if (plan == null) {
            return "null";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("[");
        for (int t = plan.getFirstMoveTime(); t <= plan.getEndTime(); t++) {
            Move m = plan.moveAt(t);
            sb.append(t).append(":").append(m.curLocation.getCoordinate());
            if (t < plan.getEndTime()) {
                sb.append(" -> ");
            }
        }
        sb.append("]");
        return sb.toString();
    }

    private String formatConflict(A_Conflict conflict) {
        if (conflict == null) {
            return "null";
        }
        return "(" + conflict.agent1.ID + " vs " + conflict.agent2.ID
                + " @[" + conflict.pair.getLowerBound() + "," + conflict.pair.getUpperBound() + "])";
    }

    private void logPlanCosts(Solution solution) {
        System.out.println("[PBS] Plan costs (plan.f vs interval length):");
        for (SingleAgentPlan plan : solution) {
            float intervalCost = intervalCost(plan);
            System.out.println("  agent " + plan.agent.ID + " | f=" + plan.getCost()
                    + " | intervalCost=" + intervalCost + " | steps=" + plan.size());
        }
    }

    private void logAgentPlan(Solution solution, Integer agentId) {
        if (agentId == null) {
            return;
        }
        Agent target = null;
        for (SingleAgentPlan plan : solution) {
            if (plan.agent.ID == agentId) {
                target = plan.agent;
                break;
            }
        }
        if (target == null) {
            System.out.println("[PBS] Agent " + agentId + " not in solution");
            return;
        }
        SingleAgentPlan plan = solution.getPlanFor(target);
        System.out.println("[PBS] Plan for agent " + agentId + ": " + formatPlan(plan));
    }

    private float intervalCost(SingleAgentPlan plan) {
        float cost = 0.0f;
        for (Move move : plan) {
            cost += (move.pair.getUpperBound() - move.pair.getLowerBound() + 1);
        }
        return cost;
    }

    private Set<A_Conflict> filterRealConflicts(Set<A_Conflict> conflicts, Solution solution) {
        Set<A_Conflict> real = new HashSet<>();
        for (A_Conflict c : conflicts) {
            if (isRealConflict(c, solution)) {
                real.add(c);
            }
        }
        return real;
    }

    private boolean isRealConflict(A_Conflict conflict, Solution solution) {
        SingleAgentPlan p1 = solution.getPlanFor(conflict.agent1);
        SingleAgentPlan p2 = solution.getPlanFor(conflict.agent2);
        if (p1 == null || p2 == null) {
            return false;
        }
        Pair conflictWindow = conflict.pair;

        for (Move m1 : p1) {
            for (Move m2 : p2) {
                int overlapStart = Math.max(conflictWindow.getLowerBound(),
                        Math.max(m1.pair.getLowerBound(), m2.pair.getLowerBound()));
                int overlapEnd = Math.min(conflictWindow.getUpperBound(),
                        Math.min(m1.pair.getUpperBound(), m2.pair.getUpperBound()));
                if (overlapStart > overlapEnd) {
                    continue; // no common time window
                }

                // vertex conflict within the overlapping window
                if (m1.curLocation.equals(m2.curLocation)) {
                    return true;
                }

                // edge conflict: both traverse opposite directions during the overlapping window
                if (m1.preLocation.equals(m2.curLocation)
                        && m2.preLocation.equals(m1.curLocation)) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    protected void writeMetricsToReport(Solution solution) {
        super.writeMetricsToReport(solution);
        super.instanceReport.putStringValue(InstanceReport.StandardFields.instanceName, this.instance.extendedName);
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.numAgents, this.instance.agents.size());
        super.instanceReport.putStringValue(InstanceReport.StandardFields.solver, this.name + " with " + this.lowLevelSolver.name());
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.generatedNodes, this.generatedNodes);
        super.instanceReport.putIntegerValue(InstanceReport.StandardFields.expandedNodes, this.expandedNodes);
        if (solution != null) {
            instanceReport.putFloatValue(InstanceReport.StandardFields.solutionCost, costFunction.solutionCost(solution));
            instanceReport.putIntegerValue(InstanceReport.StandardFields.numOfConflicts, solution.sumOfConflicts());
            instanceReport.putStringValue(InstanceReport.StandardFields.solutionCostFunction, costFunction.name());
        }
    }

    @Override
    protected void releaseMemory() {
        super.releaseMemory();
        this.agents = null;
        this.instance = null;
        this.baseConstraints = null;
        this.singleAgentGAndH = null;
    }


    private static final class PbsNode {
        final List<Agent> ordering;
        final Solution solution;
        final Set<A_Conflict> conflicts;
        final A_Conflict selectedConflict;
        final float cost;

        private PbsNode(List<Agent> ordering, Solution solution, Set<A_Conflict> conflicts,
                        A_Conflict selectedConflict, float cost) {
            this.ordering = ordering;
            this.solution = solution;
            this.conflicts = conflicts;
            this.selectedConflict = selectedConflict;
            this.cost = cost;
        }
    }
}
