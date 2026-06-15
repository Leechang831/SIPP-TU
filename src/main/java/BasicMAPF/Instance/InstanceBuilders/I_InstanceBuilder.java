package BasicMAPF.Instance.InstanceBuilders;

import BasicMAPF.Instance.InstanceManager;
import BasicMAPF.Instance.InstanceProperties;
import BasicMAPF.Instance.MAPF_Instance;
import BasicMAPF.Instance.Maps.Enum_MapLocationType;
import BasicMAPF.Instance.Maps.GraphMap;
import BasicMAPF.Instance.Maps.MapDimensions;
import BasicMAPF.Instance.Maps.MapFactory;
import Environment.IO_Package.Reader;

import java.util.HashMap;

public interface I_InstanceBuilder {

    /**
     * 用于解析实例文件的接口
     */

    /*建立实例并保存为数据结构，为未来使用做准备*/
    void prepareInstances(String instanceName, InstanceManager.InstancePath instancePath, InstanceProperties instanceProperties);

    /*保存所有路径*/
    InstanceManager.InstancePath[] getInstancesPaths(String directoryPath);

    /*返回 prepareInstances中的下一个存在的实例 */
    MAPF_Instance getNextExistingInstance();

    /* 决定横轴是x还是纵轴 */
    MapDimensions.Enum_mapOrientation getMapOrientation();

    /*  =静态方法=    */

    /*  ==构建地图==  */

    /**
     * 读取map文件中的每一行作为一个String[]
     * @param reader 调用Reader读取当前文件
     * @param mapDimensions 判断当前文件的维度和哪个数据集
     * @return map lines作为字符串数组
     */
    static String[] buildMapAsStringArray(Reader reader, MapDimensions mapDimensions){

        int axis_length = 0;
        if(mapDimensions.mapOrientation.equals(MapDimensions.Enum_mapOrientation.Y_HORIZONTAL_X_VERTICAL)){
            axis_length = mapDimensions.xAxis_length;
        }else if(mapDimensions.mapOrientation.equals(MapDimensions.Enum_mapOrientation.X_HORIZONTAL_Y_VERTICAL)){
            axis_length = mapDimensions.yAxis_length;
        }

        String[] mapAsStringArray = new String[axis_length];
        for(int index = 0; index < axis_length; index++){

            String nextLine = reader.getNextLine();
            if(nextLine != null){
                mapAsStringArray[index] = nextLine;
            }else{
                return null;
            }
        }
        return mapAsStringArray;
    }

    /**
     * 将字符串数组构建为字符的二维数组，按分隔符拆分
     * @param mapAsString 作为字符串数组的地图的每一行
     * @param mapDimensions 地图维度和数据集种类
     * @param mapSeparator 地图元素分隔符
     * @return 地图位置的二维数组
     */
    static Character[][] build2D_CharacterMap(String[] mapAsString, MapDimensions mapDimensions, String mapSeparator){

        int xAxis_length = mapDimensions.xAxis_length;
        int yAxis_length = mapDimensions.yAxis_length;

        Character[][] mapAsCharacter_2d = new Character[xAxis_length][yAxis_length];
        MapDimensions.Enum_mapOrientation orientation = mapDimensions.mapOrientation;

        for(int lineIndex = 0; lineIndex < mapAsString.length; lineIndex++){
            String[] splitLine = mapAsString[lineIndex].split(mapSeparator); //按分隔符分隔map中的每一行

            //将数组的值设置为行中的一个字符
            for (int charIndex = 0; charIndex < splitLine.length; charIndex++) {
                if(orientation.equals(MapDimensions.Enum_mapOrientation.X_HORIZONTAL_Y_VERTICAL)){
                    mapAsCharacter_2d[charIndex][lineIndex] = splitLine[charIndex].charAt(0);    //因为坐标是(x,y)所以要将map文件中数组的[x][y]替换一下
                }else if(orientation.equals(MapDimensions.Enum_mapOrientation.Y_HORIZONTAL_X_VERTICAL)){
                    mapAsCharacter_2d[lineIndex][charIndex] = splitLine[charIndex].charAt(0);
                }
            }
        }
//        for (int i = 0; i < mapAsCharacter_2d.length; i++) {
//            for (int j = 0; j < mapAsCharacter_2d[i].length; j++) {
//                System.out.print(mapAsCharacter_2d[i][j]);
//            }
//            System.out.println();
//        }
        return mapAsCharacter_2d;
    }

    /**
     *通过转换字符生成枚举数组 {@link Enum_MapLocationType}
     * 同时校验检查地图中的障碍物是否有效
     * @param mapAsCharacters 二维字符数组
     * @param locationTypeHashMap 字符与{@link Enum_MapLocationType}映射
     * @param mapOrientation 维度和XY轴方向
     * @param obstacle 障碍物 {@link BasicMAPF.Instance.InstanceProperties.ObstacleWrapper} from {@link InstanceProperties}
     * @return 障碍物有效的 {@link Enum_MapLocationType}二维数组
     */
    static Enum_MapLocationType[][] build2D_locationTypeMap(Character[][] mapAsCharacters, HashMap<Character, Enum_MapLocationType> locationTypeHashMap, MapDimensions.Enum_mapOrientation mapOrientation, InstanceProperties.ObstacleWrapper obstacle){
        if(mapAsCharacters == null){
            return null;
        }

        int xAxis_length = mapAsCharacters.length;
        int yAxis_length = mapAsCharacters[0].length;

        //用于检测障碍物
        int actualNumOfObstacles = 0;
        int numOfNonObstacles = 0;

        //初始化数组
        Enum_MapLocationType[][] locationTypeMap = new Enum_MapLocationType[xAxis_length][yAxis_length];

        for (int xIndex = 0; xIndex < xAxis_length; xIndex++) {
            for (int yIndex = 0; yIndex < yAxis_length; yIndex++) {

                Character character = null;
                character = mapAsCharacters[xIndex][yIndex];

                Enum_MapLocationType locationType = locationTypeHashMap.get(character);

                if(locationType.equals(Enum_MapLocationType.WALL) || locationType.equals(Enum_MapLocationType.TREE)){
                    actualNumOfObstacles++;
                }else{
                    numOfNonObstacles++;
                }
                locationTypeMap[xIndex][yIndex] = locationType;
            }
        }

        int boardSize = numOfNonObstacles + actualNumOfObstacles;

        if(! obstacle.isValidNumOfObstacle(boardSize, actualNumOfObstacles)){
            return null;
        }

        int obstaclePercentage = (int) Math.ceil(((double) actualNumOfObstacles / (double) boardSize) * 100);
        obstacle.setWithPercentage(obstaclePercentage);

        return locationTypeMap;
    }




    static GraphMap buildGraphMap(String[] mapAsStrings, String mapSeparator, MapDimensions mapDimensions, HashMap<Character, Enum_MapLocationType> locationTypeHashMap, InstanceProperties.ObstacleWrapper obstacle, boolean isStronglyConnected){

        switch (mapDimensions.numOfDimensions){
            case 2 -> {
                Character[][] mapAsCharacters_2d = build2D_CharacterMap(mapAsStrings, mapDimensions, mapSeparator);
                Enum_MapLocationType[][] mapAsLocationType_2D = build2D_locationTypeMap(mapAsCharacters_2d, locationTypeHashMap, mapDimensions.mapOrientation, obstacle);
                if(mapAsLocationType_2D == null){
                    return null;
                }
//                for (int i = 0; i < mapAsLocationType_2D.length; i++) {
//                    for (int j = 0; j < mapAsLocationType_2D[i].length; j++) {
//                        System.out.print(mapAsLocationType_2D[i][j]);
//                    }
//                    System.out.println();
//                }
                return MapFactory.connectedGraphMap(mapAsLocationType_2D, isStronglyConnected);
            }

            case 3 -> {
                // TODO: 2023/7/4 3d 现在不需要
                return null;
            }
        }
        return null;
    }

    /*  =Utils= */

    static boolean equalsAll(int[] arr1, int[] arr2){
        if( arr1 == null || arr2 == null){ return false; }

        if( arr1.length != arr2.length ){ return false; }

        for (int i = 0; i < arr1.length; i++) {
            if( arr1[i] != arr2[i] ){ return false; }
        }
        return true;
    }


    static int equalsAny(int lookFor, int[] values){
        if( values == null){ return -1; }

        for (int i = 0; i < values.length ; i++) {
            if( lookFor == values[i] ){ return i; }
        }
        return -1;
    }

}
