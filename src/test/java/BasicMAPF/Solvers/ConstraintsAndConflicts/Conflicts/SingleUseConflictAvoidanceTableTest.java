package BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts;


import static TestConstants.Agents.*;
import static TestConstants.Coordiantes.*;
import static TestConstants.Maps.*;
import static TestConstants.Pairs.*;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.Coordinate;
import BasicMAPF.Solvers.Move;
import BasicMAPF.Solvers.Pair;
import BasicMAPF.Solvers.SingleAgentPlan;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class SingleUseConflictAvoidanceTableTest {

    @Test
    void TestNumOfConflicts(){

         /*  = Add a1 Plan =
            {e, s2, e, e, e, e},
            {s1, e, g1, e, e, e},
            {e, g2, e, e, e, e},
            {e, e, e, e, e, e},
            {e, e, e, e, e, e},
            {e, e, e, e, e, e},

        */

        Agent a1 = new Agent(1, new Coordinate(2, 1), new Coordinate(0, 1));
        SingleAgentPlan a1_plan;
        ArrayList<Move> a1_moves = new ArrayList<>();


        a1_moves.add(new Move(a1,1, new Pair(1, 2), mapEmpty.getMapLocation(new Coordinate(1,0)), mapEmpty.getMapLocation(new Coordinate(1,1))));
        a1_moves.add(new Move(a1,2, new Pair(2, 4),mapEmpty.getMapLocation(new Coordinate(1,1)), mapEmpty.getMapLocation(new Coordinate(1,2))));
        a1_plan = new SingleAgentPlan(a1,a1_moves);

        Agent a2 = new Agent(2,new Coordinate(0,1),new Coordinate(2,1));
        SingleAgentPlan a2_plan;
        ArrayList<Move> a2_moves = new ArrayList<>();

        a2_moves.add(new Move(a2,1, new Pair(1, 2), mapEmpty.getMapLocation(new Coordinate(0,1)), mapEmpty.getMapLocation(new Coordinate(1,1))));
        a2_moves.add(new Move(a2,2, new Pair(2, 4),mapEmpty.getMapLocation(new Coordinate(1,1)), mapEmpty.getMapLocation(new Coordinate(2,1))));
        a2_plan = new SingleAgentPlan(a2,a2_moves);

        Move move1 = new Move(a1,1, new Pair(1, 2), mapEmpty.getMapLocation(new Coordinate(3,1)), mapEmpty.getMapLocation(new Coordinate(2,1)));

        Move move2 = new Move(a1,1, new Pair(2, 4), mapEmpty.getMapLocation(new Coordinate(2,1)), mapEmpty.getMapLocation(new Coordinate(1,1)));
        SingleUseConflictAvoidanceTable cat = new SingleUseConflictAvoidanceTable(Collections.singleton(a2_plan), null);

        int numConflicts = cat.numConflicts(move2, false);
        assertEquals(1, numConflicts);
    }
}