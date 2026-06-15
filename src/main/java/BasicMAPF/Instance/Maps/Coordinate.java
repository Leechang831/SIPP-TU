package BasicMAPF.Instance.Maps;

/**
 * 定义xy坐标，坐标间距离用曼哈顿距离表示
 */
public class Coordinate implements I_Coordinate{

    public final int x_value;
    public final int y_value;

    public Coordinate(int x_value, int y_value) {
        this.x_value = x_value;
        this.y_value = y_value;
    }

    /**
     * 只需要(x,y)坐标相等就说明相等
     *
     */
    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(!(o instanceof Coordinate)) return false;

        Coordinate that = (Coordinate) o;

        if(x_value != that.x_value) return false;
        return y_value == that.y_value;
    }

    @Override
    public int hashCode() {
        int result = x_value;
        result = 31 * result + y_value;
        return result;
    }

    @Override
    public String toString() {
        return "(" + this.x_value + "," + this.y_value + ")";
    }

    /**
     * 启发式函数用曼哈顿距离,mapf-tu这里用[opt,pes]，(opt+pes)/2
     * @param other
     * @return
     */
    private float manhattanDistance(I_Coordinate other){
        if(!(other instanceof Coordinate)) return -1.0f;

        Coordinate that = (Coordinate) other;

        float distance = Math.abs(this.y_value - that.y_value) + Math.abs(this.x_value - that.x_value);
        return distance * 1.5f;
    }

    public float distance(I_Coordinate other) {
        return manhattanDistance(other);
    }
}
