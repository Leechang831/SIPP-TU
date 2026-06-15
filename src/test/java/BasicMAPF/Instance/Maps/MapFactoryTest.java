package BasicMAPF.Instance.Maps;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MapFactoryTest {


    private final Enum_MapLocationType e = Enum_MapLocationType.EMPTY;

    private final Enum_MapLocationType w = Enum_MapLocationType.WALL;

    private Enum_MapLocationType[][] middle= {
            {w, w, w, w, w, w},
            {w, e, w, w, w, w},
            {w, w, w, w, w, w},
            {w, w, w, w, w, w},
            {w, w, w, w, w, w},
            {w, w, w, w, w, w},
    };

    @Test
    void test_connectedGraphMap_middle() {
        GraphMap map = MapFactory.connectedGraphMap(middle);
        checkGraphMapProperties(map, 1, new Coordinate[]{asCoordinate(1,1)});
    }

    @Test
    void testConnectedGraphMap() {
    }

    /*  = Utility functions =  */

    static void checkGraphMapProperties(GraphMap map, int numLocations, Coordinate[] containsCoordinates){
        assertEquals(numLocations, map.getNumMapLocations());
//        for (Coordinate coor: containsCoordinates){
//            assertTrue(map.isVaildCoordinate(coor));
//        }
    }

    static Coordinate asCoordinate(int iIndex, int jIndex){
        return new Coordinate(iIndex, jIndex);
    }
}