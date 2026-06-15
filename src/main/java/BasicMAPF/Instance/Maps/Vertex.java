package BasicMAPF.Instance.Maps;

import BasicMAPF.Instance.Maps.I_Coordinate;
import org.apache.commons.collections4.list.UnmodifiableList;

import java.util.*;

public class Vertex implements I_Location{

    private static int IDCounter = 0;

    private final int UniqueID = IDCounter++;


    public final Enum_MapLocationType locationType;
    public List<I_Location> outgoingEdges;
    public List<I_Location> incomingEdges = new ArrayList<>();

    public List<Integer> outgoingEdgesWeights;
    public List<Integer> incomingEdgesWeights = new ArrayList<>();

    //范围时间

    public HashMap<I_Location, List<Integer>> outgoingRangeTime = new HashMap<>();

    public HashMap<I_Location, Integer> incomingOptTime = new HashMap<>();

    public HashMap<I_Location, Integer> incomingPesTime = new HashMap<>();



    //不确定系数
    public static int uncertaintyPar  = 1;



    public final I_Coordinate coordinate;


    Vertex(Enum_MapLocationType locationType, I_Coordinate coordinate) {
        this.locationType = locationType;
        this.coordinate = coordinate;
        this.outgoingEdges = null;
    }

    /**
     * 未给定权重就默认为1
     */
    void setNeighbors(Vertex[] outgoingEdges) {
        Integer[] edgeWeights = new Integer[outgoingEdges.length];
        Arrays.fill(edgeWeights, 1);
        setNeighbors(outgoingEdges, edgeWeights, uncertaintyPar);
    }

    void setNeighbors(Vertex[] outgoingEdges, Integer[] edgeWeights, int uncertaintyPar){
        if (outgoingEdges.length != edgeWeights.length){
            throw new IllegalArgumentException("neighbors and edgeWeights must be indexed uniformly");
        }
        this.outgoingEdges = (this.outgoingEdges == null ? List.of(outgoingEdges) : this.outgoingEdges);
        this.outgoingEdgesWeights = (this.outgoingEdgesWeights == null ? List.of(edgeWeights) : this.outgoingEdgesWeights);

        Random random = new Random();

        for(int i = 0; i < outgoingEdges.length; i++){
            Vertex neighbor = outgoingEdges[i];
            //根据不确定系数给相邻节点赋值上下限时间
//            int randomOpt = random.nextInt(uncertaintyPar + 1) + 1;
//            int randomPes = random.nextInt((uncertaintyPar + 1) - randomOpt + 1) + randomOpt;
            int randomOpt = 1;
            int randomPes = 2;
            this.outgoingRangeTime.put(neighbor, List.of(randomOpt, randomPes));

            //记录neighbor的输入节点即当前点
            neighbor.incomingEdges.add(this);
            neighbor.incomingEdgesWeights.add(edgeWeights[i]);

            //反向赋值同样的上下限时间，方便soc启发式反向求解各点的h
            neighbor.incomingOptTime.put(this, randomOpt);
            neighbor.incomingPesTime.put(this, randomPes);
        }
    }



    @Override
    public Enum_MapLocationType getType() {
        return locationType;
    }

    @Override
    public I_Coordinate getCoordinate() {
        return coordinate;
    }

    @Override
    public List<I_Location> outgoingEdges() {
        return this.outgoingEdges;
    }

    @Override
    public List<I_Location> incomingEdges() {
        return this.incomingEdges;
    }

    @Override
    public List<Integer> getOutgoingEdgesWeight() {
        return this.outgoingEdgesWeights;
    }

    @Override
    public List<Integer> getIncomingEdgesWeight() {
        return null;
    }


    @Override
    public HashMap<I_Location, Integer> getIncomingOptTime() {
        return this.incomingOptTime;
    }

    public HashMap<I_Location, Integer> getIncomingPesTime() {
        return this.incomingPesTime;
    }

    @Override
    public HashMap<I_Location, List<Integer>> getOutgoingRangeTime() {
        return this.outgoingRangeTime;
    }


    @Override
    public boolean isNeighbor(I_Location other) {
        boolean result = false;
        for(I_Location neighbor : outgoingEdges){
            result = result || (neighbor.equals(other));
        }
        return result;
    }

    @Override
    public String toString() {
        return "GraphMapLocation{" +
                "coordinate=" + coordinate +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Vertex)) return false;

       Vertex that = (Vertex) o;

        return UniqueID == that.UniqueID;

    }

    @Override
    public int hashCode() {
        return UniqueID;
    }
}

