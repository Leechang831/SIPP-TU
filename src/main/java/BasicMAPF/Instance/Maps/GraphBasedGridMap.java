package BasicMAPF.Instance.Maps;

import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GraphBasedGridMap extends GraphMap implements I_GridMap{

    public final int height;
    public final int width;

    public I_Location[][] locationsGrid;

    GraphBasedGridMap(I_Location[][] locationGrid, HashMap<I_Coordinate, Vertex> allGraphVertices){
        this(locationGrid, allGraphVertices, null);
    }

    GraphBasedGridMap(@NotNull I_Location[][] locationGrid, HashMap<I_Coordinate, Vertex> allGraphVertices, Boolean isStronglyConnected){
        super(allGraphVertices,isStronglyConnected);
        if(locationGrid.length == 0 || locationGrid[0].length == 0){
            throw new IllegalArgumentException("栅格必须至少有一行和一列");
        }
        this.width = locationGrid.length;
        this.height = locationGrid[0].length;
        this.locationsGrid = locationsGrid;
    }

    /**
     * 验证栅格和地图是否一致，根据坐标确定上下左右neighbour
     */

    private void verifyGridAndGraph(I_Location[][] locationsGrid, HashMap<I_Coordinate, Vertex> allGraphVertices){
        Set<I_Coordinate> graphCoordinates = allGraphVertices.keySet();
        Set<I_Coordinate> gridCoordinates = new HashSet<>();
        for(int y = 0; y < height; y++){
            for(int x = 0; x < width; x++){
                I_Location location = locationsGrid[x][y];
                if(location == null){
                    continue;
                }else{
                    gridCoordinates.add(location.getCoordinate());
                }
                Vertex vertex = allGraphVertices.get(location.getCoordinate());
                List<I_Location> neighbours = vertex.outgoingEdges();
                if(x > 0){
                    I_Location leftNeighbour = locationsGrid[x - 1][y];
                    if(leftNeighbour != null && !neighbours.contains(leftNeighbour)){
                        throw new IllegalArgumentException(String.format("Graph and grid neighbours do not match. Grid location %s is not a neighbour of graph location %s", leftNeighbour, location));
                    }
                }
                if(x < width - 1){
                    I_Location rightNeighbour = locationsGrid[x + 1][y];
                    if (rightNeighbour != null && ! neighbours.contains(rightNeighbour)) {
                        throw new IllegalArgumentException(String.format("Graph and grid neighbours do not match. Grid location %s is not a neighbour of graph location %s", rightNeighbour, location));
                    }
                }
                if(y > 0){
                    I_Location topNeighbour = locationsGrid[x][y - 1];
                    if (topNeighbour != null && ! neighbours.contains(topNeighbour)) {
                        throw new IllegalArgumentException(String.format("Graph and grid neighbours do not match. Grid location %s is not a neighbour of graph location %s", topNeighbour, location));
                    }
                }
                if(y < height - 1){
                    I_Location bottomNeighbour = locationsGrid[x][y + 1];
                    if (bottomNeighbour != null && ! neighbours.contains(bottomNeighbour)) {
                        throw new IllegalArgumentException(String.format("Graph and grid neighbours do not match. Grid location %s is not a neighbour of graph location %s", bottomNeighbour, location));
                    }
                }
            }
        }
        if(! graphCoordinates.equals(gridCoordinates)){
            throw new IllegalArgumentException("Graph and grid coordinates do not match.");
        }
    }

    @Override
    public int getWidth() {
        return width;
    }

    @Override
    public int getHeight() {
        return height;
    }

    @Override
    public boolean isObstacle(int x, int y) {
        return locationsGrid[x][y] == null;
    }

    @Override
    public boolean isObstacle(int[] xy) {
        return locationsGrid[xy[0]][xy[1]] == null;
    }

    @Override
    public boolean isFree(int x, int y) {
        return ! isObstacle(x, y);
    }

    @Override
    public boolean isFree(int[] xy) {
        return ! isObstacle(xy);
    }

    @Override
    public boolean isOnMap(int x, int y) {
        return x >= 0 && x < width && y >= 0 && y < height;
    }

    @Override
    public boolean isOnMap(int[] xy) {
        return isOnMap(xy[0], xy[1]);
    }

    @Override
    public int[] getXY(I_Location location) {
        if (! (location.getCoordinate() instanceof Coordinate coordinate))
            throw new IllegalArgumentException("Location must be 2D.");
        return new int[]{coordinate.x_value, coordinate.y_value};
    }
}
