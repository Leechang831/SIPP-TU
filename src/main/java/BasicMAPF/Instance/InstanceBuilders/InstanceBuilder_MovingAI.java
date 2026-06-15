package BasicMAPF.Instance.InstanceBuilders;

import BasicMAPF.Instance.*;
import BasicMAPF.Instance.Maps.*;
import Environment.IO_Package.Enum_IO;
import Environment.IO_Package.IO_Manager;
import Environment.IO_Package.Reader;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InstanceBuilder_MovingAI implements I_InstanceBuilder{

    public static final MapDimensions.Enum_mapOrientation ENUM_MAP_ORIENTATION = MapDimensions.Enum_mapOrientation.X_HORIZONTAL_Y_VERTICAL;
    //文件名
    public static final String FILE_TYPE_MAP = ".map";
    public static final String FILE_TYPE_SCENARIO = ".scen";
    public static final boolean ASSUME_STRONGLY_CONNECTED = true;

    //map文件2-4行:height,width,map
    public final String INDICATOR_HEIGHT = "height";
    public final String INDICATOR_WIDTH = "width";
    public final String INDICATOR_MAP = "map";

    //文件中的分隔符:"height 512", "@@.", "1\tmaps/rooms/8room_000.map\t512\t512\t92\t370\t87\t372\t7"
    private final String SEPARATOR_DIMENSIONS = " ";
    private final String SEPARATOR_MAP = "";
    private final String SEPARATOR_SCENARIO = "\t";

    //scanner读取文件跳过的行数
    private final int SKIP_LINES_MAP = 1;
    private final int SKIP_LINES_SCENARIO = 1;

    /*  =默认值=    */
    private final int defaultNumOfAgents = 10;
    private final int defaultNumOfBatches = 5;
    private final int defaultNumOfAgentsInSingleBatch = 10;
    public boolean reuseAgents = true;

    /*  =默认索引=   */
    //  "1	maps/rooms/8room_000.map	512	512	500	366	497	371	6.24264"
    //    Start: ( 500 , 366 )
    //    Goal: ( 497 , 371 )
    private final int INDEX_AGENT_SOURCE_XVALUE = 4;
    private final int INDEX_AGENT_SOURCE_YVALUE = 5;
    private final int INDEX_AGENT_TARGET_XVALUE = 6;
    private final int INDEX_AGENT_TARGET_YVALUE = 7;

    private final ArrayList<MAPF_Instance> instanceList = new ArrayList<>();

    /*      =Location Types=   */
    private final char EMPTY = '.';
    private final char WALL = '@';
    private final char TREE = 'T';

    private HashMap<Character, Enum_MapLocationType> locationTypeHashMap = new HashMap<Character, Enum_MapLocationType>(){
        {
            put(EMPTY, Enum_MapLocationType.EMPTY);
            put(WALL, Enum_MapLocationType.WALL);
            put(TREE, Enum_MapLocationType.TREE);
        }
    };

    private final Priorities priorities;

    public InstanceBuilder_MovingAI() {
        priorities = new Priorities();
    }

    public InstanceBuilder_MovingAI(Priorities priorities) {
        this.priorities = priorities;
    }

    @Override
    public void prepareInstances(String mapName, InstanceManager.InstancePath instancePath, InstanceProperties instanceProperties) {

        if(!(instancePath instanceof InstanceManager.Moving_AI_Path)){
            return;
        }
        InstanceManager.Moving_AI_Path moving_ai_path = (InstanceManager.Moving_AI_Path) instancePath;
        if(instanceProperties == null){
            instanceProperties = new InstanceProperties();
        }

        MAPF_Instance mapf_instance = null;
        GraphMap graphMap = getMap(moving_ai_path, instanceProperties);
        if(graphMap == null){
            return;
        }

        //创建agent属性
        int[] numOfAgentsFromProperties = (instanceProperties.numOfAgents == null || instanceProperties.numOfAgents.length == 0
                                            ? new int[]{this.defaultNumOfAgents} : instanceProperties.numOfAgents);

        int numOfBatches = this.getNumOfBatches(numOfAgentsFromProperties);
        ArrayList<String> agentLines = getAgentLines(moving_ai_path, numOfBatches * this.defaultNumOfAgentsInSingleBatch);

        for (int i = 0; i < numOfAgentsFromProperties.length; i++) {

            Agent[] agents = getAgents(agentLines, numOfAgentsFromProperties[i]);
            if(mapName == null || agents == null){
                continue;
            }

            mapf_instance = makeInstance(mapName, graphMap, agents, moving_ai_path);
            if(instanceProperties.regexPattern.matcher(mapf_instance.extendedName).matches()){
                mapf_instance.setObstaclePercentage(instanceProperties.obstacles.getReportPercentage());
                this.instanceList.add(mapf_instance);
            }
        }

    }

    protected MAPF_Instance makeInstance(String instanceName, I_Map graphMap, Agent[] agents, InstanceManager.Moving_AI_Path instancePath){
        String[] splitScenarioPath = instancePath.scenarioPath.split(Pattern.quote(IO_Manager.pathSeparator));
        return new MAPF_Instance(instanceName, graphMap, agents, splitScenarioPath[splitScenarioPath.length-1]);
    }

    private GraphMap getMap(InstanceManager.InstancePath instancePath, InstanceProperties instanceProperties){

        /*=文件读取=*/
        Reader reader = new Reader();
        Enum_IO enum_io = reader.openFile(instancePath.path);
        if(!enum_io.equals(Enum_IO.OPENED)){
            return null;
        }

        /*=初始化值=*/
        GraphMap graphMap = null;
        MapDimensions dimensionsFromProperties = (instanceProperties == null || instanceProperties.mapSize == null ? new MapDimensions() : instanceProperties.mapSize);
        dimensionsFromProperties.setMapOrientation(this.getMapOrientation());
        MapDimensions dimensionsFromFile = new MapDimensions();
        dimensionsFromFile.setMapOrientation(this.getMapOrientation());

        /*从reader中读取数据*/
        reader.skipFirstLines(this.SKIP_LINES_MAP);  //跳过第一行"type octile"
        String nextLine = reader.getNextLine();

        while(nextLine != null){

            if(nextLine.startsWith(this.INDICATOR_HEIGHT)){
                String[] splitedLineHeight = nextLine.split(this.SEPARATOR_DIMENSIONS);
                if(IO_Manager.isPositiveInt(splitedLineHeight[1])){
                    dimensionsFromFile.yAxis_length = Integer.parseInt(splitedLineHeight[1]);
                    dimensionsFromFile.numOfDimensions++;
                    if(dimensionsFromProperties.yAxis_length > 0 &&
                            dimensionsFromFile.yAxis_length != dimensionsFromProperties.yAxis_length){
                        reader.closeFile();
                        return null; //Bad yAxis length
                    }
                }

            }else if (nextLine.startsWith(this.INDICATOR_WIDTH)){
                String[] splitedLineWidth = nextLine.split(this.SEPARATOR_DIMENSIONS);
                if( IO_Manager.isPositiveInt(splitedLineWidth[1])){
                    dimensionsFromFile.xAxis_length = Integer.parseInt(splitedLineWidth[1]);
                    dimensionsFromFile.numOfDimensions++;
                    if( dimensionsFromProperties.xAxis_length > 0
                            && dimensionsFromFile.xAxis_length != dimensionsFromProperties.xAxis_length ){
                        reader.closeFile();
                        return null; // Bad xAxis length
                    }
                }

            }else if (nextLine.startsWith(this.INDICATOR_MAP)){
                String[] mapAsStrings = I_InstanceBuilder.buildMapAsStringArray(reader, dimensionsFromFile);
//                for (int i = 0; i < mapAsStrings.length; i++) {
//                    System.out.println(mapAsStrings[i]);
//                }
                graphMap = I_InstanceBuilder.buildGraphMap(mapAsStrings, this.SEPARATOR_MAP,
                        dimensionsFromFile, this.locationTypeHashMap, instanceProperties.obstacles,
                        ASSUME_STRONGLY_CONNECTED);
                break;
            }
            nextLine = reader.getNextLine();
        }
        reader.closeFile();
        return graphMap;
    }

    private ArrayList<String> getAgentLines(InstanceManager.Moving_AI_Path moving_ai_path, int numOfNeedAgents){

        //打开scenario文件
        Reader reader = new Reader();
        Enum_IO enum_io = reader.openFile(moving_ai_path.scenarioPath);
        if(!enum_io.equals(Enum_IO.OPENED)){
            reader.closeFile();
            return null;
        }

        reader.skipFirstLines(SKIP_LINES_SCENARIO);    //跳过第一行"version x"

        ArrayList<String> agentLines = new ArrayList<>();  //初始化agents line队列

        String nextLine = reader.getNextLine();
        //添加行作为所需agents的数量
        for (int i = 0; nextLine != null && i < numOfNeedAgents; i++) {
            agentLines.add(nextLine);
            nextLine = reader.getNextLine();
        }

        reader.closeFile();
        return agentLines;
    }

    //使用行队列返回agents的数组
    private Agent[] getAgents(ArrayList<String> agentLinesList, int numOfAgents){
        if(agentLinesList == null){
            return null;
        }
        agentLinesList.removeIf(Objects::isNull);
        Agent[] arrayOfAgents = new Agent[Math.min(numOfAgents,agentLinesList.size())];

        if(reuseAgents){
            if(agentLinesList.isEmpty()){
                return null;
            }
            for (int id = 0; id < numOfAgents; id++) {

                if(id < arrayOfAgents.length){
                    Agent agentToAdd = buildSingleAgent(id, agentLinesList.get(id), numOfAgents);
                    arrayOfAgents[id] = agentToAdd;
                }
            }
            for (int i = 0; i < arrayOfAgents.length; i++) {
                System.out.println(arrayOfAgents[i].toString());
            }
            return arrayOfAgents;
        }
        else {
            int numOfAgentsByBatches = this.getNumOfBatches(new int[] {numOfAgents});

            //按批次遍历numOfAgentsByBatches中的所有agents
            for (int id = 0; !agentLinesList.isEmpty() && id < numOfAgentsByBatches * this.defaultNumOfAgentsInSingleBatch; id++) {

                if(id < numOfAgents){
                    Agent agentToAdd = buildSingleAgent(id, agentLinesList.remove(0),
                            numOfAgentsByBatches * this.defaultNumOfAgentsInSingleBatch);
                }else{
                    agentLinesList.remove(0);
                }
            }
            return arrayOfAgents;
        }
    }

    private Agent buildSingleAgent(int id, String agentLine, int numAgents){
        String[] splitLine = agentLine.split(this.SEPARATOR_SCENARIO);

        return agentFromStringArray(id, splitLine,  numAgents);
    }

    protected Agent agentFromStringArray(int id, String[] splitLine, int numAgents){
        //初始化坐标
        int source_xValue = Integer.parseInt(splitLine[this.INDEX_AGENT_SOURCE_XVALUE]);
        int source_yValue = Integer.parseInt(splitLine[this.INDEX_AGENT_SOURCE_YVALUE]);
        Coordinate source = new Coordinate(source_xValue, source_yValue);
        int target_xValue = Integer.parseInt(splitLine[this.INDEX_AGENT_TARGET_XVALUE]);
        int target_yValue = Integer.parseInt(splitLine[this.INDEX_AGENT_TARGET_YVALUE]);
        Coordinate target = new Coordinate(target_xValue, target_yValue);

        return new Agent(id, source, target, priorities.getPriorityForAgent(id, numAgents));
    }

    private int getNumOfBatches(int[] values){  //分组
        if(values == null || values.length == 0){
            return this.defaultNumOfBatches;
        }
        int curBatch = 0;

        for (int i = 1; i < values.length + 1; i++) {

            double division = values[i - 1] / 10.0;
            int addition = (division > (int)division ? 1 : 0);
            curBatch = curBatch + (int)division + addition;
        }
        return curBatch;
    }
    @Override
    public MapDimensions.Enum_mapOrientation getMapOrientation() {
        return ENUM_MAP_ORIENTATION;
    }

    @Override
    public InstanceManager.InstancePath[] getInstancesPaths(String directoryPath) {
        InstanceManager.InstancePath[] pathArray = IO_Manager.getFileFromDirectory(directoryPath);
        if(pathArray == null){
            return null;
        }

//        // 先排序：按文件名中提取的数字排序
//        Arrays.sort(pathArray, Comparator.comparingInt(p -> extractNumberFromFilename(p.path)));

        List<InstanceManager.Moving_AI_Path> randomList = new ArrayList<>();
        List<InstanceManager.Moving_AI_Path> evenList = new ArrayList<>();

        for (InstanceManager.InstancePath mapPath : pathArray) {
            if (!mapPath.path.endsWith(FILE_TYPE_MAP)) continue;

            String mapPrefix = extractMapPrefix(mapPath.path);

            for (InstanceManager.InstancePath scenPath : pathArray) {
                if (!scenPath.path.endsWith(FILE_TYPE_SCENARIO)) continue;

                // 必须与 map 文件匹配前缀
                if (!scenPath.path.contains(mapPrefix)) continue;


                String fullPath = scenPath.path;  // 获取路径字符串
                String fileName = fullPath.substring(fullPath.lastIndexOf(IO_Manager.pathSeparator) + 1);

                if (fileName.matches(".*-random-\\d+\\.scen")) {
                    randomList.add(new InstanceManager.Moving_AI_Path(mapPath.path, scenPath.path));
                } else if (fileName.matches(".*-even-\\d+\\.scen")) {
                    evenList.add(new InstanceManager.Moving_AI_Path(mapPath.path, scenPath.path));
                }

            }
        }

        // 排序两个列表
        Comparator<InstanceManager.Moving_AI_Path> comparator =
                Comparator.comparingInt(p -> extractNumberFromFilename(p.scenarioPath));
        randomList.sort(comparator);
        evenList.sort(comparator);

        // 合并顺序：random → even
        List<InstanceManager.InstancePath> result = new ArrayList<>();
        result.addAll(randomList);
        result.addAll(evenList);

        return result.toArray(new InstanceManager.InstancePath[0]);
//        ArrayList<InstanceManager.InstancePath> list = new ArrayList<>();
//
//        for(InstanceManager.InstancePath instancePath : pathArray){
//            if(instancePath.path.endsWith(this.FILE_TYPE_MAP)){
//
//                String[] splitPath = instancePath.path.split(Pattern.quote(IO_Manager.pathSeparator));
//                String mapPrefix = splitPath[splitPath.length - 1].replace(this.FILE_TYPE_MAP, "");
//                for (InstanceManager.InstancePath scenarioCandidate : pathArray) {
//                    if(scenarioCandidate.path.split("-even")[0].split("-random")[0].endsWith(mapPrefix)
//                    && scenarioCandidate.path.endsWith(this.FILE_TYPE_SCENARIO)){
//                        list.add(new InstanceManager.Moving_AI_Path(instancePath.path, scenarioCandidate.path));
//                    }
//                }
//            }
//        }
//
//        pathArray = new InstanceManager.InstancePath[list.size()];
//        for (int i = 0; i < pathArray.length; i++) {
//            pathArray[i] = list.get(i);
//        }
//        return pathArray;
    }

    @Override
    public MAPF_Instance getNextExistingInstance() {
        if(!this.instanceList.isEmpty()){
            return this.instanceList.remove(0);
        }
        return null;
    }

    private int extractNumberFromFilename(String path) {
        String filename = path.substring(path.lastIndexOf(IO_Manager.pathSeparator) + 1); // 仅文件名
        Matcher matcher = Pattern.compile("(\\d+)(?!.*\\d)").matcher(filename); // 匹配最后一个数字
        return matcher.find() ? Integer.parseInt(matcher.group(1)) : Integer.MAX_VALUE;
    }

    private String extractMapPrefix(String mapPath) {
        String filename = mapPath.substring(mapPath.lastIndexOf(IO_Manager.pathSeparator) + 1);
        return filename.replace(this.FILE_TYPE_MAP, "");
    }

}
