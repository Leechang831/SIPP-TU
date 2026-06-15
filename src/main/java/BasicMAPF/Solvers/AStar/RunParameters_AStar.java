package BasicMAPF.Solvers.AStar;

import BasicMAPF.Instance.Maps.I_Coordinate;
import BasicMAPF.Solvers.AStar.CostsAndHeuristics.AStarGAndH;
import BasicMAPF.Solvers.AStar.GoalConditions.I_AStarGoalCondition;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.I_ConflictAvoidanceTable;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import BasicMAPF.Solvers.RunParameters;
import BasicMAPF.Solvers.Solution;
import Environment.Metrics.InstanceReport;


public class RunParameters_AStar extends RunParameters {

    public AStarGAndH heuristicFunction;
    public int problemStartTime = 0;
    public I_ConflictAvoidanceTable conflictAvoidanceTable;
    public I_Coordinate sourceCoor;
    public I_Coordinate targetCoor;
    public float fBudget = Float.POSITIVE_INFINITY;
    public I_AStarGoalCondition goalCondition;

    public RunParameters_AStar(RunParameters parameters){
        super(parameters);
    }

    public RunParameters_AStar(long timeout, ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution, AStarGAndH heuristicFunction) {
        super(timeout, constraints, instanceReport, existingSolution);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution, AStarGAndH heuristicFunction) {
        super(constraints, instanceReport, existingSolution);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(ConstraintSet constraints, InstanceReport instanceReport, AStarGAndH heuristicFunction) {
        super(constraints, instanceReport);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(InstanceReport instanceReport, Solution existingSolution, AStarGAndH heuristicFunction) {
        super(instanceReport, existingSolution);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(InstanceReport instanceReport, AStarGAndH heuristicFunction) {
        super(instanceReport);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(ConstraintSet constraints, AStarGAndH heuristicFunction) {
        super(constraints);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(Solution existingSolution, AStarGAndH heuristicFunction) {
        super(existingSolution);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(long timeout, AStarGAndH heuristicFunction) {
        super(timeout);
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(AStarGAndH heuristicFunction) {
        this.heuristicFunction = heuristicFunction;
    }

    public RunParameters_AStar(RunParameters runParameters, AStarGAndH heuristicFunction) {
        this(runParameters.timeout, runParameters.constraints, runParameters.instanceReport, runParameters.existingSolution, heuristicFunction);
    }

    public RunParameters_AStar(long timeout, ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution, AStarGAndH heuristicFunction, float fBudget) {
        super(timeout, constraints, instanceReport, existingSolution);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(ConstraintSet constraints, InstanceReport instanceReport, Solution existingSolution, AStarGAndH heuristicFunction, float fBudget) {
        super(constraints, instanceReport, existingSolution);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(ConstraintSet constraints, InstanceReport instanceReport, AStarGAndH heuristicFunction, float fBudget) {
        super(constraints, instanceReport);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(InstanceReport instanceReport, Solution existingSolution, AStarGAndH heuristicFunction, float fBudget) {
        super(instanceReport, existingSolution);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(InstanceReport instanceReport, AStarGAndH heuristicFunction, float fBudget) {
        super(instanceReport);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(ConstraintSet constraints, AStarGAndH heuristicFunction, float fBudget) {
        super(constraints);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(Solution existingSolution, AStarGAndH heuristicFunction, float fBudget) {
        super(existingSolution);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(long timeout, AStarGAndH heuristicFunction, float fBudget) {
        super(timeout);
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(AStarGAndH heuristicFunction, float fBudget) {
        this.heuristicFunction = heuristicFunction;
        this.fBudget = fBudget;
    }

    public RunParameters_AStar(RunParameters runParameters, AStarGAndH heuristicFunction, float fBudget) {
        this(runParameters.timeout, runParameters.constraints, runParameters.instanceReport, runParameters.existingSolution, heuristicFunction, fBudget);
    }
}
