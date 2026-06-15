package BasicMAPF.Instance.Maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MapFactory {

    /**
     * 创建二维4连通图，可走的地方才需要连通
     */
    public static GraphBasedGridMap connectedGraphMap(Enum_MapLocationType[][] rectangleMap, boolean isOneConnectedComponent){
        int xAxis_length = rectangleMap.length;
        int yAxis_length = rectangleMap[0].length;
        Vertex[][] locations = new Vertex[xAxis_length][yAxis_length];
        //生成所有可通行位置
        for(int xIndex = 0; xIndex < xAxis_length; xIndex++){
            for(int yIndex = 0; yIndex < yAxis_length; yIndex++){
                if(rectangleMap[xIndex][yIndex] == Enum_MapLocationType.EMPTY){
                    locations[xIndex][yIndex] = new Vertex(rectangleMap[xIndex][yIndex], new Coordinate(xIndex, yIndex));
                }
            }
        }
        HashMap<I_Coordinate, Vertex> allLocations = new HashMap<>();

        //将当前locations连通他们的邻居
        ArrayList<Vertex> neighbors = new ArrayList<>(4);
        for(int xIndex = 0; xIndex < xAxis_length; xIndex++){
            for(int yIndex = 0; yIndex < yAxis_length; yIndex++){
                Vertex currentLocation = locations[xIndex][yIndex];
                if(locations[xIndex][yIndex] != null){
                    neighbors.clear();
                    //look for WEST neighbor
                    if(xIndex-1 >= 0 && locations[xIndex-1][yIndex] != null){
                        neighbors.add(locations[xIndex-1][yIndex]);
                        //neighbors.add(locations[])
                    }
                    //look for EAST neighbor
                    if(xIndex+1 < xAxis_length && locations[xIndex+1][yIndex] != null){neighbors.add(locations[xIndex+1][yIndex]);}
                    //look for NORTH neighbor
                    if(yIndex-1 >= 0 && locations[xIndex][yIndex-1] != null){neighbors.add(locations[xIndex][yIndex-1]);}
                    //look for SOUTH neighbor
                    if(yIndex+1 < yAxis_length && locations[xIndex][yIndex+1] != null){neighbors.add(locations[xIndex][yIndex+1]);}
                    // set location neighbors
                    currentLocation.setNeighbors(neighbors.toArray(new Vertex[0]));
                    //System.out.println("当前坐标是" + currentLocation.coordinate.toString() + "其邻居是" + neighbors.toString());
                    //System.out.println("当前坐标是" + currentLocation.outgoingOptTime);
                    // add to allLocations
                    allLocations.put(currentLocation.coordinate, currentLocation);
                }
            }
        }
        return new GraphBasedGridMap(locations, allLocations, isOneConnectedComponent);
    }

    public static GraphBasedGridMap connectedGraphMap(Enum_MapLocationType[][] rectangleMap){
        return connectedGraphMap(rectangleMap, true);
    }



    /**
     * Create a {@link GraphMap} with any arbitrary shape or dimensionality.
     * @param coordinatesAdjacencyLists maps from every vertex to a list of (directed) edges coming out of it.
     * @param coordinatesEdgeWeights maps from every vertex to a list of edges weights of its edges.
     * @param coordinatesLocationTypes maps from every vertex to its location type.
     * @return a {@link GraphMap}.
     */
    public static GraphMap newArbitraryGraphMap(Map<? extends I_Coordinate, ? extends List<? extends I_Coordinate>> coordinatesAdjacencyLists,
                                                Map<? extends I_Coordinate, List<Integer>> coordinatesEdgeWeights,
                                                Map<? extends I_Coordinate, Enum_MapLocationType> coordinatesLocationTypes,
                                                boolean isStronglyConnected){
        HashMap<I_Coordinate, Vertex> allLocations = new HashMap<>(coordinatesAdjacencyLists.size());

        for (I_Coordinate coordinateCurrentVertex: coordinatesAdjacencyLists.keySet()){
            allLocations.putIfAbsent(coordinateCurrentVertex,
                    new Vertex(coordinatesLocationTypes != null ? coordinatesLocationTypes.get(coordinateCurrentVertex) : Enum_MapLocationType.EMPTY, coordinateCurrentVertex));
            Vertex currentVertex = allLocations.get(coordinateCurrentVertex);

            List<? extends I_Coordinate> coordinateNeighbors = coordinatesAdjacencyLists.get(coordinateCurrentVertex);
            List<Integer> edgeWeights = coordinatesEdgeWeights.get(coordinateCurrentVertex);

           Vertex[] neighbors = new Vertex[coordinateNeighbors.size()];
            for (int i = 0; i < neighbors.length; i++) {
                I_Coordinate neighborCoordinate = coordinateNeighbors.get(i);
                allLocations.putIfAbsent(neighborCoordinate,
                        new Vertex(coordinatesLocationTypes != null ? coordinatesLocationTypes.get(neighborCoordinate) : Enum_MapLocationType.EMPTY, neighborCoordinate));
                neighbors[i] = allLocations.get(neighborCoordinate);
            }

            currentVertex.setNeighbors(neighbors, edgeWeights.toArray(Integer[]::new), 0);
        }

        return new GraphMap(allLocations, isStronglyConnected);
    }
}
