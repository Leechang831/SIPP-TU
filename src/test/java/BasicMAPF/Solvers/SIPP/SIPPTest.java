package BasicMAPF.Solvers.SIPP;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.I_Location;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Conflicts.DataStructures.Enum_ConflictsType;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.ConstraintSet;
import BasicMAPF.Solvers.ConstraintsAndConflicts.Constraints.RangeConstraint;
import BasicMAPF.Solvers.I_Solver;
import BasicMAPF.Solvers.Move;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static TestConstants.Agents.*;
import static TestConstants.Coordiantes.*;
import static TestConstants.Maps.*;
import static TestConstants.Pairs.*;

import BasicMAPF.Solvers.SIPP.*;

import static org.junit.jupiter.api.Assertions.*;

class SIPPTest {

    private MAPF_Instance instanceH1 = new MAPF_Instance("intanceMapH", mapH, new Agent[]{agent00to11, agent20to10});

    I_Solver sipp = new SIPP();
    @Test
    public void testConstraintsToSafeIntervals(){
        Agent agent1 = agent33to12;
        Move move = new Move(agent1, 3, pair13, mapEmpty.getMapLocation(coor33), mapEmpty.getMapLocation(coor12));
        /*区间(1,3)，(2,6)，(8,10)，(15,18)
          混两个弧约束
          同一个位置设置3个约束*/

        RangeConstraint rangeConstraint1 = new RangeConstraint(agent1, 1, pair26, null, mapEmpty.getMapLocation(coor34), Enum_ConflictsType.STANDARD);
        RangeConstraint rangeConstraint2 = new RangeConstraint(agent1, 2, pair34, mapEmpty.getMapLocation(coor33), mapEmpty.getMapLocation(coor12), Enum_ConflictsType.STANDARD);
        RangeConstraint rangeConstraint3 = new RangeConstraint(agent1, 3, pair1518, null, mapEmpty.getMapLocation(coor34), Enum_ConflictsType.TARGET);
        RangeConstraint rangeConstraint4 = new RangeConstraint(agent1, 4, pair810, null, mapEmpty.getMapLocation(coor32), Enum_ConflictsType.STANDARD);
        RangeConstraint rangeConstraint5 = new RangeConstraint(agent1, 5, pair1112, mapEmpty.getMapLocation(coor33), mapEmpty.getMapLocation(coor31), Enum_ConflictsType.STANDARD);
        RangeConstraint rangeConstraint6 = new RangeConstraint(agent1, 6, pair13, null, mapEmpty.getMapLocation(coor12), Enum_ConflictsType.STANDARD);
        RangeConstraint rangeConstraint7 = new RangeConstraint(agent1, 7, pair810, null, mapEmpty.getMapLocation(coor12), Enum_ConflictsType.TARGET);
        RangeConstraint rangeConstraint8 = new RangeConstraint(agent1, 8, pair22, null, mapEmpty.getMapLocation(coor12), Enum_ConflictsType.TARGET);

        ConstraintSet constraints = new ConstraintSet();
        constraints.add(rangeConstraint1);
        constraints.add(rangeConstraint2);
        constraints.add(rangeConstraint3);
        constraints.add(rangeConstraint4);
        constraints.add(rangeConstraint5);
        constraints.add(rangeConstraint6);
        constraints.add(rangeConstraint7);
        constraints.add(rangeConstraint8);

        Map<I_Location, List<SIPP.Interval>> safeIntervalsByLocation;
        safeIntervalsByLocation = SIPP.vertexConstraintsToSafeTimeIntervals(constraints, agent1);
        for (Map.Entry<I_Location, List<SIPP.Interval>> entry : safeIntervalsByLocation.entrySet()) {
            System.out.println("Location: " + entry.getKey());
            List<SIPP.Interval> intervals = entry.getValue();
            for (SIPP.Interval interval : intervals) {
                System.out.println("[" + interval.start() + ", " + interval.end() + "]");
            }
        }

        //Location: GraphMapLocation{coordinate=(3,2)}
        //[0, 7]
        //[11, 2147483647]
        //Location: GraphMapLocation{coordinate=(3,4)}
        //[0, 0]
        //[7, 14]
        //[19, 2147483647]


    }

    @Test
    void testMapH(){
        MAPF_Instance testInstance = instanceH1;


    }
}