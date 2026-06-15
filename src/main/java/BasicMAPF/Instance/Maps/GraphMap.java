package BasicMAPF.Instance.Maps;

import BasicMAPF.Instance.Maps.I_Coordinate;

import java.util.*;


/**将{@link I_Map map}表示为抽象图。原则上，可以实现n维空间，任意连通（强连通，弱连通），不相交子图
 *
 */
public class GraphMap implements I_ExplicitMap{

    private final HashMap<I_Coordinate, Vertex> allGraphLocations;

    private final boolean isStronglyConnected;

    /**
     * 在{@link MapFactory}中初始化
     * @param allGraphVertices {@link HashMap}表示图中所有的位置
     */
    GraphMap(HashMap<I_Coordinate, Vertex> allGraphVertices) {
        this(allGraphVertices, null);
    }

    /**
     * 在{@link MapFactory}中初始化
     * @param allGraphVertices {@link HashMap}表示图中所有的位置
     * @param isStronglyConnected 图是否是强联通
     */
    public GraphMap(HashMap<I_Coordinate, Vertex> allGraphVertices, Boolean isStronglyConnected) {
        this.allGraphLocations = allGraphVertices;
        this.isStronglyConnected = Objects.requireNonNullElse(isStronglyConnected, true);
    }

    @Override
    public Vertex getMapLocation(I_Coordinate coordinate) {
        return allGraphLocations.get(coordinate);
    }

    @Override
    public boolean isVaildCoordinate(I_Coordinate coordinate) {
        return this.allGraphLocations.containsKey(coordinate);
    }

    @Override
    public I_Map getSubmapWithout(Collection<? extends I_Location> mapLocations) {
        //重构地图，移除顶点

        HashMap<I_Coordinate, Vertex> vertexMappings = new HashMap<>();
         for(Map.Entry<I_Coordinate, Vertex> pair : this.allGraphLocations.entrySet()){
            if(!mapLocations.contains(pair.getValue())){
                vertexMappings.put(pair.getKey(), new Vertex(pair.getValue().locationType, pair.getKey()));
            }
         }

        for(Map.Entry<I_Coordinate, Vertex> pair : this.allGraphLocations.entrySet()){
            I_Coordinate coor = pair.getKey();;
            Vertex orginalVertex = pair.getValue();
            if(!mapLocations.contains(orginalVertex)){
                Vertex newVertex = vertexMappings.get(coor);
                List<Vertex> neighbors = new ArrayList<>();
                for(I_Location neighbor : orginalVertex.outgoingEdges){
                    if(!mapLocations.contains(neighbor)){
                        neighbors.add(vertexMappings.get(neighbor.getCoordinate()));
                    }
                }
                newVertex.setNeighbors(neighbors.toArray(new Vertex[0]));
            }
        }
        return new GraphMap(vertexMappings);
    }

    public int getNumMapLocations(){
        return allGraphLocations.size();
    }

    @Override
    public Collection<? extends I_Location> getAllLocations() {
        return new ArrayList<>(this.allGraphLocations.values());
    }

    @Override
    public boolean isStronglyConnected() {
        return this.isStronglyConnected;
    }
}
