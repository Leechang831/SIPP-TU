package BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.Move;
import org.junit.jupiter.api.Test;

import static TestConstants.Agents.*;
import static TestConstants.Coordiantes.*;
import static TestConstants.Maps.*;
import static TestConstants.Pairs.*;
import static org.junit.jupiter.api.Assertions.*;

class RangeConstraintTest {

    @Test
    public void testAccepts(){

        Agent agent1 = agent33to12;
        Move move = new Move(agent1, 3, pair13, mapEmpty.getMapLocation(coor33), mapEmpty.getMapLocation(coor12));
        RangeConstraint rangeConstraint = new RangeConstraint(agent1, 2, pair34, mapEmpty.getMapLocation(coor33), mapEmpty.getMapLocation(coor34), Enum_ConflictsType.STANDARD);
        RangeConstraint rangeConstraint2 = new RangeConstraint(agent1, 3, pair34, mapEmpty.getMapLocation(coor33), mapEmpty.getMapLocation(coor34), Enum_ConflictsType.STANDARD);
        //assertTrue(rangeConstraint.accepts(move));
        assertEquals(rangeConstraint, rangeConstraint2);
    }
}