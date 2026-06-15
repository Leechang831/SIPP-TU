package BasicMAPF.Solvers;

import BasicMAPF.Instance.Agent;
import BasicMAPF.Instance.Maps.I_Location;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static TestConstants.Coordiantes.*;
import static TestConstants.Maps.mapCircle;
import static org.junit.jupiter.api.Assertions.*;

class SingleAgentPlanTest {

    private final I_Location location12 = mapCircle.getMapLocation(coor12);
    private final I_Location location13 = mapCircle.getMapLocation(coor13);
    private final I_Location location14 = mapCircle.getMapLocation(coor14);
    private final I_Location location22 = mapCircle.getMapLocation(coor22);
    private final I_Location location24 = mapCircle.getMapLocation(coor24);
    private final I_Location location32 = mapCircle.getMapLocation(coor32);
    private final I_Location location33 = mapCircle.getMapLocation(coor33);
    private final I_Location location34 = mapCircle.getMapLocation(coor34);
    private final Agent agent1 = new Agent(0, coor13, coor14);
    private final Agent agent2 = new Agent(1, coor24, coor24);

    public final static Pair pair12 = new Pair(1, 2);
    public final static Pair pair13 = new Pair(1, 3);
    public final static Pair pair14 = new Pair(1, 4);
    public final static Pair pair22 = new Pair(2, 2);
    public final static Pair pair24 = new Pair(2, 4);
    public final static Pair pair33 = new Pair(3, 3);
    public final static Pair pair34 = new Pair(3, 4);
    public final static Pair pair35 = new Pair(3, 5);
    public final static Pair pair46 = new Pair(4, 6);

    private final Move move1agent1 = new Move(agent1, 1, pair13, location13, location14);

    private final Move move2agent1 = new Move(agent1, 2, pair34, location14, location24);

    private final Move move3agent1 = new Move(agent1, 3, pair46, location24, location14);

    private final Move move1agent2 = new Move(agent2, 1, pair12, location24, location24);

    private final Move move4agent2 = new Move(agent2, 4, pair46, location14, location13);

    private SingleAgentPlan emptyPlanAgent1;
    private SingleAgentPlan existingPlanAgent1;
    private SingleAgentPlan existingPlanAgent2;

    @BeforeEach
    void setUp() {

        emptyPlanAgent1 = new SingleAgentPlan(agent1);

        List<Move> agent1Moves123 = new ArrayList<>();

        agent1Moves123.add(move1agent1);
        agent1Moves123.add(move2agent1);
        agent1Moves123.add(move3agent1);

        existingPlanAgent1 = new SingleAgentPlan(agent1, agent1Moves123);

        List<Move> agent2Moves1 = new ArrayList<>();
        existingPlanAgent2 = new SingleAgentPlan(agent2, agent2Moves1);
    }

    @Test
    void addMove() {

    }

    @Test
    void addMoves() {
    }

    @Test
    void setMoves() {
    }

    @Test
    void moveAt() {
    }

    @Test
    void moveBetween() {
    }

    @Test
    void getFirstMoveTime() {
    }

    @Test
    void getEndTime() {
    }

    @Test
    void size() {
    }

    @Test
    void getCost() {
    }
}