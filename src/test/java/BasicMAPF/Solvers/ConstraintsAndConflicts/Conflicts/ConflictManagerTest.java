package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.Coordinate;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Instance.Maps.Vertex;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.ConflictAvoidance;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.TimeAgentManage;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.TimeLocationTables;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;
import org.checkerframework.checker.units.qual.A;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static TestConstants.Maps.*;
import static org.junit.jupiter.api.Assertions.*;

class ConflictManagerTest {

    @Test
    public void TwoAgentsWith4VertexConflicts_graphH(){

        ConflictManager conflictAvoidanceTable = new ConflictManager(new MinTimeConflictSelectionStrategy());

        /*  = Add a1 Plan =
            { S1, WW, WW, G1},
            { T1, T2, T3, T4},
            { EE, WW, WW, EE},
            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */

        Agent a1 = new Agent(1, new Coordinate(0, 0), new Coordinate(0, 3));
        SingleAgentPlan a1_plan;
        ArrayList<Move> a1_moves = new ArrayList<>();
        //Map<Pair, Integer> indexFind1 = new HashMap<>();

        a1_moves.add(new Move(a1,1, new Pair(1, 2), mapH.getMapLocation(new Coordinate(0,0)),mapH.getMapLocation(new Coordinate(1,0))));
        a1_moves.add(new Move(a1,2, new Pair(2, 4),mapH.getMapLocation(new Coordinate(1,0)),mapH.getMapLocation(new Coordinate(1,1))));
        a1_moves.add(new Move(a1,3, new Pair(3, 5),mapH.getMapLocation(new Coordinate(1,1)),mapH.getMapLocation(new Coordinate(1,2))));
        a1_moves.add(new Move(a1,4, new Pair(5, 7),mapH.getMapLocation(new Coordinate(1,2)),mapH.getMapLocation(new Coordinate(1,3))));
        a1_moves.add(new Move(a1,5, new Pair(6, 8),mapH.getMapLocation(new Coordinate(1,3)),mapH.getMapLocation(new Coordinate(0,3))));

        a1_plan = new SingleAgentPlan(a1,a1_moves);
        conflictAvoidanceTable.addPlan(a1_plan);

        /*  = Add a2 Plan =
            { EE, WW, WW, EE},
            { T1, T2, T3, T4},
            { S2, WW, WW, G2},
            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */

        Agent a2 = new Agent(2,new Coordinate(2,0),new Coordinate(2,3));
        SingleAgentPlan a2_plan;
        ArrayList<Move> a2_moves = new ArrayList<>();

        a2_moves.add(new Move(a2,1, new Pair(2, 2), mapH.getMapLocation(new Coordinate(2,0)), mapH.getMapLocation(new Coordinate(1,0))));
        a2_moves.add(new Move(a2,2, new Pair(4, 4), mapH.getMapLocation(new Coordinate(1,0)), mapH.getMapLocation(new Coordinate(1,1))));
        a2_moves.add(new Move(a2,3, new Pair(5, 6), mapH.getMapLocation(new Coordinate(1,1)), mapH.getMapLocation(new Coordinate(1,2))));
        a2_moves.add(new Move(a2,4, new Pair(6, 8), mapH.getMapLocation(new Coordinate(1,2)), mapH.getMapLocation(new Coordinate(1,3))));
        a2_moves.add(new Move(a2,5, new Pair(7, 9), mapH.getMapLocation(new Coordinate(1,3)), mapH.getMapLocation(new Coordinate(2,3))));

        a2_plan = new SingleAgentPlan(a2,a2_moves);
        conflictAvoidanceTable.addPlan(a2_plan);

        System.out.println("TwoAgentsWith4VertexConflicts_graphH: Done - Initialized two plans");

        RemovableConflictManager copiedTable = new RemovableConflictManager(conflictAvoidanceTable);

        Map<I_Location, Set<TimeAgentManage>> expected_locationTimeAgent = new HashMap<>();

        //Agent 1
        TimeAgentManage time0_a1 = new TimeAgentManage(new Pair(0, 0), a1);
        I_Location time0a1_location = mapH.getMapLocation(new Coordinate(0,0));
        expected_locationTimeAgent.computeIfAbsent(time0a1_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time0a1_location).add(time0_a1);

        TimeAgentManage time1_a1 = new TimeAgentManage(new Pair(1, 2), a1);
        I_Location time1a1_location = mapH.getMapLocation(new Coordinate(1,0));
        expected_locationTimeAgent.computeIfAbsent(time1a1_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time1a1_location).add(time1_a1);

        TimeAgentManage time2_a1 = new TimeAgentManage(new Pair(2, 4), a1);
        I_Location time2a1_location = mapH.getMapLocation(new Coordinate(1,1));
        expected_locationTimeAgent.computeIfAbsent(time2a1_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time2a1_location).add(time2_a1);

        TimeAgentManage time3_a1 = new TimeAgentManage(new Pair(3, 5), a1);
        I_Location time3a1_location = mapH.getMapLocation(new Coordinate(1,2));
        expected_locationTimeAgent.computeIfAbsent(time3a1_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time3a1_location).add(time3_a1);

        TimeAgentManage time4_a1 = new TimeAgentManage(new Pair(5, 7), a1);
        I_Location time4a1_location = mapH.getMapLocation(new Coordinate(1,3));
        expected_locationTimeAgent.computeIfAbsent(time4a1_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time4a1_location).add(time4_a1);

        TimeAgentManage time5_a1 = new TimeAgentManage(new Pair(6, 8), a1);
        I_Location time5a1_location = mapH.getMapLocation(new Coordinate(0,3));
        expected_locationTimeAgent.computeIfAbsent(time5a1_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time5a1_location).add(time5_a1);

        /**-----------------------------------------------------------------*******/

        //Agent 2
        TimeAgentManage time0_a2 = new TimeAgentManage(new Pair(0, 0), a2);
        I_Location time0a2_location = mapH.getMapLocation(new Coordinate(2,0));
        expected_locationTimeAgent.computeIfAbsent(time0a2_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time0a2_location).add(time0_a2);

        TimeAgentManage time1_a2 = new TimeAgentManage(new Pair(2, 2), a2);
        I_Location time1a2_location = mapH.getMapLocation(new Coordinate(1,0));
        expected_locationTimeAgent.computeIfAbsent(time1a2_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time1a2_location).add(time1_a2);

        TimeAgentManage time2_a2 = new TimeAgentManage(new Pair(4, 4), a2);
        I_Location time2a2_location = mapH.getMapLocation(new Coordinate(1,1));
        expected_locationTimeAgent.computeIfAbsent(time2a2_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time2a2_location).add(time2_a2);

        TimeAgentManage time3_a2 = new TimeAgentManage(new Pair(5, 6), a2);
        I_Location time3a2_location = mapH.getMapLocation(new Coordinate(1,2));
        expected_locationTimeAgent.computeIfAbsent(time3a2_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time3a2_location).add(time3_a2);

        TimeAgentManage time4_a2 = new TimeAgentManage(new Pair(6, 8), a2);
        I_Location time4a2_location = mapH.getMapLocation(new Coordinate(1,3));
        expected_locationTimeAgent.computeIfAbsent(time4a2_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time4a2_location).add(time4_a2);

        TimeAgentManage time5_a2 = new TimeAgentManage(new Pair(7, 9), a2);
        I_Location time5a2_location = mapH.getMapLocation(new Coordinate(2,3));
        expected_locationTimeAgent.computeIfAbsent(time5a2_location,k -> new HashSet<TimeAgentManage>());
        expected_locationTimeAgent.get(time5a2_location).add(time5_a2);

        /*      == Expected conflicts ==     */

        VertexConflict expectedConflict1 = new VertexConflict(a1, a2, time1a1_location, new Pair(2, 2), Enum_ConflictsType.STANDARD);
        VertexConflict expectedConflict2 = new VertexConflict(a1, a2, time2a1_location, new Pair(4, 4), Enum_ConflictsType.STANDARD);
        VertexConflict expectedConflict3 = new VertexConflict(a1, a2, time3a1_location, new Pair(5, 5), Enum_ConflictsType.STANDARD);
        VertexConflict expectedConflict4 = new VertexConflict(a1, a2, time4a1_location, new Pair(6, 7), Enum_ConflictsType.STANDARD);

        HashSet<A_Conflict> expectedSet = new HashSet<>();
        expectedSet.add(expectedConflict1);
        expectedSet.add(expectedConflict2);
        expectedSet.add(expectedConflict3);
        expectedSet.add(expectedConflict4);

        assertTrue(ConflictAvoidance.equalsAllConflicts(expectedSet, copiedTable.removableConflictAvoidance.getAllConflicts()));

    }

    @Test
    public void TwoAgentsWith1SwappingConflict_graphH(){

        ConflictManager conflictAvoidanceTable = new ConflictManager(new MinTimeConflictSelectionStrategy());

        /*  = Add a1 Plan =
            { S1, WW, WW, G1},
            { T1, T2, T3, T4},
            { EE, WW, WW, EE},
            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */

        Agent a1 = new Agent(1, new Coordinate(0, 0), new Coordinate(0, 3));
        SingleAgentPlan a1_plan;
        ArrayList<Move> a1_moves = new ArrayList<>();

        a1_moves.add(new Move(a1,1, new Pair(1, 2), mapH.getMapLocation(new Coordinate(0,0)),mapH.getMapLocation(new Coordinate(1,0))));
        a1_moves.add(new Move(a1,2, new Pair(2, 4),mapH.getMapLocation(new Coordinate(1,0)),mapH.getMapLocation(new Coordinate(1,1))));
        a1_moves.add(new Move(a1,3, new Pair(3, 5),mapH.getMapLocation(new Coordinate(1,1)),mapH.getMapLocation(new Coordinate(1,2))));
        a1_moves.add(new Move(a1,4, new Pair(5, 7),mapH.getMapLocation(new Coordinate(1,2)),mapH.getMapLocation(new Coordinate(1,3))));
        a1_moves.add(new Move(a1,5, new Pair(6, 8),mapH.getMapLocation(new Coordinate(1,3)),mapH.getMapLocation(new Coordinate(0,3))));

        a1_plan = new SingleAgentPlan(a1,a1_moves);
        conflictAvoidanceTable.addPlan(a1_plan);



        /*  = Add a2 Plan =
            { EE, WW, WW, EE},
            { T4, T3, T2, T1},
            { G2, WW, WW, S2},
            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */
        Agent a2 = new Agent(2,new Coordinate(2,0),new Coordinate(2,3));
        SingleAgentPlan a2_plan;
        ArrayList<Move> a2_moves = new ArrayList<>();

        a2_moves.add(new Move(a2,1, new Pair(2, 2), mapH.getMapLocation(new Coordinate(2,3)), mapH.getMapLocation(new Coordinate(1,3))));
        a2_moves.add(new Move(a2,2, new Pair(4, 4), mapH.getMapLocation(new Coordinate(1,3)), mapH.getMapLocation(new Coordinate(1,2))));
        a2_moves.add(new Move(a2,3, new Pair(5, 6), mapH.getMapLocation(new Coordinate(1,2)), mapH.getMapLocation(new Coordinate(1,1))));
        a2_moves.add(new Move(a2,4, new Pair(6, 8), mapH.getMapLocation(new Coordinate(1,1)), mapH.getMapLocation(new Coordinate(1,0))));
        a2_moves.add(new Move(a2,5, new Pair(7, 9), mapH.getMapLocation(new Coordinate(1,0)), mapH.getMapLocation(new Coordinate(2,0))));

        a2_plan = new SingleAgentPlan(a2,a2_moves);
        conflictAvoidanceTable.addPlan(a2_plan);

        I_Location location1 = mapH.getMapLocation(new Coordinate(1,2));
        I_Location location2 = mapH.getMapLocation(new Coordinate(1,1));
        EdgeConflict expectedConflict1 = new EdgeConflict(a1, a2, location1, location2, new Pair(5, 5), Enum_ConflictsType.STANDARD);
        VertexConflict expectedConflict2 = new VertexConflict(a1, a2, location1, new Pair(4, 4), Enum_ConflictsType.STANDARD);

        HashSet<A_Conflict> expectedSet = new HashSet<>();
        expectedSet.add(expectedConflict1);
        expectedSet.add(expectedConflict2);

        RemovableConflictManager copiedTable = new RemovableConflictManager(conflictAvoidanceTable);

        assertTrue(ConflictAvoidance.equalsAllConflicts(expectedSet, copiedTable.removableConflictAvoidance.getAllConflicts()));

    }

    @Test
    public void TwoAgentsWith1ChasingConflict_graphH(){

        ConflictManager conflictAvoidanceTable = new ConflictManager(new MinTimeConflictSelectionStrategy());

        /*  = Add a1 Plan =
            { S1, WW, WW, G1},
            { T1, T2, T3, T4},
            { EE, WW, WW, EE},
            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */

        Agent a1 = new Agent(1, new Coordinate(0, 0), new Coordinate(0, 3));
        SingleAgentPlan a1_plan;
        ArrayList<Move> a1_moves = new ArrayList<>();

        a1_moves.add(new Move(a1,1, new Pair(1, 1), mapH.getMapLocation(new Coordinate(0,0)),mapH.getMapLocation(new Coordinate(1,0))));
        a1_moves.add(new Move(a1,2, new Pair(2, 4),mapH.getMapLocation(new Coordinate(1,0)),mapH.getMapLocation(new Coordinate(1,1))));
        a1_moves.add(new Move(a1,3, new Pair(3, 5),mapH.getMapLocation(new Coordinate(1,1)),mapH.getMapLocation(new Coordinate(1,2))));
        a1_moves.add(new Move(a1,4, new Pair(5, 7),mapH.getMapLocation(new Coordinate(1,2)),mapH.getMapLocation(new Coordinate(1,3))));
        a1_moves.add(new Move(a1,5, new Pair(6, 8),mapH.getMapLocation(new Coordinate(1,3)),mapH.getMapLocation(new Coordinate(0,3))));

        a1_plan = new SingleAgentPlan(a1,a1_moves);
        conflictAvoidanceTable.addPlan(a1_plan);



        /*  = Add a2 Plan =
            { EE, WW, WW, EE},
            { T1, T2, T3, T4},
            { S2, WW, WW, G2},
            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */
        Agent a2 = new Agent(2,new Coordinate(2,0),new Coordinate(2,3));
        SingleAgentPlan a2_plan;
        ArrayList<Move> a2_moves = new ArrayList<>();

        a2_moves.add(new Move(a2,1, new Pair(2, 2), mapH.getMapLocation(new Coordinate(2,0)), mapH.getMapLocation(new Coordinate(1,0))));
        a2_moves.add(new Move(a2,2, new Pair(5, 5), mapH.getMapLocation(new Coordinate(1,0)), mapH.getMapLocation(new Coordinate(1,1))));
        a2_moves.add(new Move(a2,3, new Pair(6, 6), mapH.getMapLocation(new Coordinate(1,1)), mapH.getMapLocation(new Coordinate(1,2))));
        a2_moves.add(new Move(a2,4, new Pair(7, 7), mapH.getMapLocation(new Coordinate(1,2)), mapH.getMapLocation(new Coordinate(1,3))));
        a2_moves.add(new Move(a2,5, new Pair(8, 9), mapH.getMapLocation(new Coordinate(1,3)), mapH.getMapLocation(new Coordinate(2,3))));

        a2_plan = new SingleAgentPlan(a2,a2_moves);
        conflictAvoidanceTable.addPlan(a2_plan);

        //I_Location location1 = mapH.getMapLocation(new Coordinate(1,1));
        I_Location location2 = mapH.getMapLocation(new Coordinate(1,3));
        //I_Location location3 = mapH.getMapLocation(new Coordinate(1,3));
        //VertexConflict expectedConflict1 = new VertexConflict(a1, a2, location1, new Pair(4, 4));
        VertexConflict expectedConflict2 = new VertexConflict(a1, a2, location2, new Pair(7, 7), Enum_ConflictsType.STANDARD);

        HashSet<A_Conflict> expectedSet = new HashSet<>();
        //expectedSet.add(expectedConflict1);
        expectedSet.add(expectedConflict2);

        RemovableConflictManager copiedTable = new RemovableConflictManager(conflictAvoidanceTable);

        assertTrue(ConflictAvoidance.equalsAllConflicts(expectedSet, copiedTable.removableConflictAvoidance.getAllConflicts()));

    }

    //agent1不是目标点和agent2目标点冲突
    @Test
    public void goalConflict(){
        ConflictManager conflictAvoidanceTable = new ConflictManager(new MinTimeConflictSelectionStrategy());

         /*  = Add a1 Plan =
            { S1 , EE, G1 }
            S = Start
            G = Goal
        */

        Agent a1 = new Agent(1, new Coordinate(0, 0), new Coordinate(0, 2));
        SingleAgentPlan a1_plan;
        ArrayList<Move> a1_moves = new ArrayList<>();


        a1_moves.add(new Move(a1,1, new Pair(3, 4), mapThreeLocations.getMapLocation(new Coordinate(0,0)), mapThreeLocations.getMapLocation(new Coordinate(0,1))));
        a1_moves.add(new Move(a1,2, new Pair(5, 6), mapThreeLocations.getMapLocation(new Coordinate(0,1)), mapThreeLocations.getMapLocation(new Coordinate(0,2))));
        a1_plan = new SingleAgentPlan(a1,a1_moves);
        conflictAvoidanceTable.addPlan(a1_plan);

        Agent a2 = new Agent(2, new Coordinate(0, 2), new Coordinate(0, 1));
        SingleAgentPlan a2_plan;
        ArrayList<Move> a2_moves = new ArrayList<>();
        a2_moves.add(new Move(a2,1, new Pair(1, 2), mapThreeLocations.getMapLocation(new Coordinate(0,2)),mapThreeLocations.getMapLocation(new Coordinate(0,1))));


        a2_plan = new SingleAgentPlan(a2,a2_moves);
        conflictAvoidanceTable.addPlan(a2_plan);


        /*  = Add a2 Plan =
            { EE , G2, S2 } // (0,1) is Start and Goal
            EE = Empty
            S = Start
            G = Goal
        */





        VertexConflict expectedGoalConflict = new VertexConflict(a1, a2, mapThreeLocations.getMapLocation(new Coordinate(0,1)), new Pair(3, 4), Enum_ConflictsType.TARGET);
        HashSet<A_Conflict> expectedSet = new HashSet<>();
        expectedSet.add(expectedGoalConflict);

//        assertTrue(ConflictAvoidance.equalsAllConflicts(expectedSet, conflictAvoidanceTable.getAllConflicts()));
    }


    @Test
    public void TwoAgentsWith1GoalSwappingConflict_graphH(){

        ConflictManager conflictAvoidanceTable = new ConflictManager(new MinTimeConflictSelectionStrategy());

        /*  = Add a1 Plan =

            { S1, G1}


        */

        Agent a1 = new Agent(1, new Coordinate(0, 0), new Coordinate(0, 1));
        SingleAgentPlan a1_plan;
        ArrayList<Move> a1_moves = new ArrayList<>();

        a1_moves.add(new Move(a1,1, new Pair(1, 3), mapTwoLocations.getMapLocation(new Coordinate(0,0)),mapTwoLocations.getMapLocation(new Coordinate(0,1))));


        a1_plan = new SingleAgentPlan(a1,a1_moves);
        conflictAvoidanceTable.addPlan(a1_plan);



        /*  = Add a2 Plan =
            { G2 , S2 },

            T = Time
            S = Start
            G = Goal
            EE = Empty location
            WW = Wall
        */
        Agent a2 = new Agent(2,new Coordinate(0,1),new Coordinate(0,0));
        SingleAgentPlan a2_plan;
        ArrayList<Move> a2_moves = new ArrayList<>();

        a2_moves.add(new Move(a2,1, new Pair(2, 4), mapTwoLocations.getMapLocation(new Coordinate(0,1)), mapTwoLocations.getMapLocation(new Coordinate(0,0))));
        a2_plan = new SingleAgentPlan(a2,a2_moves);
        conflictAvoidanceTable.addPlan(a2_plan);

        I_Location location1 =mapTwoLocations.getMapLocation(new Coordinate(0,1));
        I_Location location2 = mapTwoLocations.getMapLocation(new Coordinate(0,0));
        EdgeConflict expectedConflict1 = new EdgeConflict(a1, a2, location1, location2, new Pair(2, 3), Enum_ConflictsType.STANDARD);


        HashSet<A_Conflict> expectedSet = new HashSet<>();
        expectedSet.add(expectedConflict1);

        RemovableConflictManager copiedTable = new RemovableConflictManager(conflictAvoidanceTable);

        assertTrue(ConflictAvoidance.equalsAllConflicts(expectedSet, copiedTable.removableConflictAvoidance.getAllConflicts()));

    }

}