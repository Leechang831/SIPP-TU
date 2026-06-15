package BasicMAPF.Instance.Maps;

import java.util.Collection;

public interface I_Map {

    I_Location getMapLocation(I_Coordinate i_coordinate);

    boolean isVaildCoordinate(I_Coordinate i_coordinate);

    I_Map getSubmapWithout(Collection<? extends I_Location> mapLocations);

    boolean isStronglyConnected();
}
