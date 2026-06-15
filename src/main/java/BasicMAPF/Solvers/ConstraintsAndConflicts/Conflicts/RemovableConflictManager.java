package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.*;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.SingleAgentPlan;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class RemovableConflictManager implements I_ConflictManager{



    /*  = Data structures =   */
    public final RemovableConflictAvoidance removableConflictAvoidance;
    public final TimeLocationTables timeLocationTables;
    private final Map<Agent, SingleAgentPlan> agent_plan; // maps from Agent to Agent's plan

    private final ConflictSelectionStrategy conflictSelectionStrategy; // Strategy for selecting conflicts

    public RemovableConflictManager(ConflictSelectionStrategy conflictSelectionStrategy) {
        /* Might want to changed allConflicts from a HashSet to a TreeSet to make MinTimeConflictSelectionStrategy more efficient.
         If we want to make this more generic, we should scrap ConflictSelectionStrategy and instead make this field
         an instance of some new class, thus combining storage and selection of conflicts. @Jonathan Morag 28/10/2019
         */
        this.removableConflictAvoidance = new RemovableConflictAvoidance();
        this.timeLocationTables = new TimeLocationTables();
        this.agent_plan = new HashMap<>();

        this.conflictSelectionStrategy = conflictSelectionStrategy;
    }

    /* Default constructor */
    public RemovableConflictManager() {
        this(new MinTimeConflictSelectionStrategy());
    }

    /**
     * Copy constructor.
     * @param other another {@link ConflictManager} to copy.
     */
    public RemovableConflictManager(RemovableConflictManager other){

        this.removableConflictAvoidance = other.removableConflictAvoidance.copy();
        this.timeLocationTables = other.timeLocationTables.copy();
        this.agent_plan = new HashMap<>();
        for ( Map.Entry<Agent,SingleAgentPlan> agentPlanFromOther: other.agent_plan.entrySet()){
            this.agent_plan.put(agentPlanFromOther.getKey(),agentPlanFromOther.getValue());
        }
        this.conflictSelectionStrategy = other.conflictSelectionStrategy;
    }


    public RemovableConflictManager(ConflictManager conflictManager){

        this.removableConflictAvoidance = new RemovableConflictAvoidance(conflictManager.getAllConflicts());


        this.timeLocationTables = conflictManager.timeLocationTables.copy();
        this.agent_plan = new HashMap<>();
        for ( Map.Entry<Agent,SingleAgentPlan> agentPlanFromOther: conflictManager.agentPlans.entrySet()){
            this.agent_plan.put(agentPlanFromOther.getKey(),agentPlanFromOther.getValue());
        }
        this.conflictSelectionStrategy = conflictManager.conflictSelectionStrategy;
    }

    @Override
    public I_ConflictManager copy() {
        return new RemovableConflictManager(this);
    }

    @Override
    public void addPlan(SingleAgentPlan singleAgentPlan) {

    }

    @Override
    public A_Conflict selectConflict() {
        return conflictSelectionStrategy.selectConflict(this.removableConflictAvoidance.getAllConflicts());
    }

//    @Override
//    public Map<Agent, Integer> getArbitraryWaitingTime(A_Conflict conflict) {
//        return null;
//    }
}
