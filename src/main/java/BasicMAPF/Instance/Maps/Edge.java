package BasicMAPF.Instance.Maps;


import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.TestOnly;

public class Edge {

    public final I_Location from;
    public final I_Location to;

    public Edge(@NotNull I_Location from, @NotNull I_Location to) {
        this.from = from;
        this.to = to;
    }

    @Override
    public boolean equals(Object o) {
        if(this == o) return true;
        if(!(o instanceof Edge)) return false;
        Edge edge = (Edge) o;

        if(!from.equals(edge.from)) return false;
        return to.equals(edge.to);
    }

    @Override
    public int hashCode() {
        int result = from.hashCode();
        result = 31 * result + to.hashCode();
        return result;
    }

    @Override
    public String toString() {
        return "Edge{" +
                "" + from.getCoordinate() +
                ',' + to.getCoordinate() +
                '}';

    }

}
