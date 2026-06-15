package BasicMAPF.Instance.Maps;

public enum Enum_MapLocationType {
    EMPTY,
    TREE,
    WALL,
    /**
     * 可通行的，但是agent不能在此等待/停留/停止
     */
    NO_STOP;
}
