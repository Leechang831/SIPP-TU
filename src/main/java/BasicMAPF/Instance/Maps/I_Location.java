package BasicMAPF.Instance.Maps;

import java.util.HashMap;
import java.util.List;

public interface I_Location {

    /**
     * 获取map中每个坐标中的location type
     */
    Enum_MapLocationType getType();

    /**
     * 获取坐标
     */
    I_Coordinate getCoordinate();

    /**
     * 当前位置的输入输出弧
     * @return
     */
    List<I_Location> outgoingEdges();

    List<I_Location> incomingEdges();

    /**
     * 当前位置的输入输出弧权重
     */
    List<Integer> getOutgoingEdgesWeight();
    List<Integer> getIncomingEdgesWeight();

    HashMap<I_Location, List<Integer>> getOutgoingRangeTime();
    HashMap<I_Location, Integer> getIncomingOptTime();
    HashMap<I_Location, Integer> getIncomingPesTime();

    /**
     * 判断是否是当前位置邻居
     */
    boolean isNeighbor(I_Location other);
}
