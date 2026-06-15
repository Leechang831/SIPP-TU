package BasicMAPF.Instance.Maps;


import java.util.Collection;

public interface I_ExplicitMap extends I_Map{

    Collection<? extends I_Location> getAllLocations();
}
