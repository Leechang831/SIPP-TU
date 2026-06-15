package Environment.Metrics;

import java.io.IOException;
import java.util.*;

/**
 * 用于收集单个实例运行的指标
 */
public class InstanceReport{

    private static final int MAX_STRING_SIZE = 32767 - 12;

    public static final String EXTENSION_STRING = " - Extended";

    private Map<String, String> stringFields = new HashMap<>(8);

    private Map<String, Integer> integerFields = new HashMap<>(8);

    private Map<String, Float> floatFields = new HashMap<>(4);

    private boolean isCommited = false;

    public boolean keepSolutionString = true;

    /**
     * 包含表示字段标准名称的常量
     */
    public static class StandardFields{
        public final static String experimentName = "Experiment Name";
        public final static String instanceName = "instance name";

        public final static String mapName = "Map Name";
        public final static String numAgents = "agents num";
        public final static String obstacleRate = "% Obstacles";
        public final static String numTraversableLocations = "# Traversable Locations";
        public final static String avgInDegree = "Avg In Degree";
        public final static String avgOutDegree = "Avg Out Degree";
        public final static String solver = "solver name";
        public final static String expandedNodesLowLevel = "low-level expanded";
        public final static String expandedNodes = "high-level expanded";
        public final static String generatedNodesLowLevel = "low-level generated";
        public final static String generatedNodes = "high-level generated";
        public final static String startDateTime = "Start Date";
        public final static String endDateTime = "End Date";
        public final static String processorInfo = "Processor Info";
        public final static String elapsedTimeMS = "runtime(s)";
        public final static String totalLowLevelTimeMS = "Total Low Level Time (ms)";
        public final static String totalLowLevelCalls = "Total Calls to Low Level";
        public final static String timeoutThresholdMS = "Timeout Threshold";
        public final static String solved = "Solved";
        public final static String valid = "Valid";
        public final static String solutionCost = "solution cost";
        public final static String solutionCostFunction = "Cost Function";
        public final static String solution = "Solution";
        public final static String skipped = "Skipped";

        public final static String numOfConflicts = "conflicts";
    }


    /**
     * 将值存储到给定字段中。如果字段（fieldName）已经存在，但类型不同，
     *什么也不做。
     *@param fieldName 字段的名称。如果用于CSV输出，则不能包含“，”。不能包含｛@link#EXTENSION_STRING｝@NotNull
     *@param fieldValue 要与字段关联的值。如果用于CSV输出，则不能包含“，”@NotNull
     *如果不存在，则为null。如果字段（fieldName）已经存在，但类型不同，则也返回null，或者
     *如果字段名称包含{@link#EXTENSION_STRING}。
     */


    public String putStringValue(String fieldName, String fieldValue){
        if(!canPutToMap(fieldName, stringFields)){
            return null;
        }
        if(fieldName.contains(EXTENSION_STRING)){
            return null;
        }
        removeExtensions(fieldName);
        if(fieldValue.length() > MAX_STRING_SIZE){
            return this.stringFields.put(fieldName, fieldValue.substring(0, MAX_STRING_SIZE - 9) + "...");
        }else{ //符合csv格式
            return this.stringFields.put(fieldName, fieldValue);
        }
    }

    /**
     * 当字符串字段太长时，它会被扩展。这将删除那些存在的扩展。
     * @param fieldName
     */
    private void removeExtensions(String fieldName){
        int extensionIndex = 1;
        boolean done = false;
        while(!done){
            String oldValue = stringFields.remove(extensionFieldName(fieldName, extensionIndex));
            done = oldValue == null;
            extensionIndex++;
        }
    }

    private String extensionFieldName(String originalFieldName, int extensionIndex){
        return originalFieldName + EXTENSION_STRING + extensionIndex;
    }

    public String getStringValue(String fieldName){
        return this.stringFields.get(fieldName);
    }


    /**
     * 将值存储到给定字段中
     */
    public Integer putIntegerValue(String fieldName, int fieldValue){
        if(!canPutToMap(fieldName, integerFields)) {return null;}
        return this.integerFields.put(fieldName, fieldValue);
    }

    public Integer getIntegerValue(String fieldName){
        return this.integerFields.get(fieldName);
    }

    public Float putFloatValue(String fieldName, float fieldValue){
        if(!canPutToMap(fieldName, floatFields)) {return null;}
        return this.floatFields.put(fieldName, fieldValue);
    }

    public Float getFloatValue(String fieldName){
        return this.floatFields.get(fieldName);
    }


    /**
     * 如果一个字段已经包含它，或者没有其他映射包含它，则可以将它放入映射中。
     * @param fieldName
     * @param map 我们可能想将字段添加更新到中的映射。
     */
    private boolean canPutToMap(String fieldName, Map map){
        if(map.containsKey(fieldName)){
            return true;
        }
        else{
            return !hasField(fieldName);
        }
    }
    public boolean hasField(String fieldName){
        return stringFields.containsKey(fieldName) || integerFields.containsKey(fieldName)
                || floatFields.containsKey(fieldName);
    }

    public Set<String> getAllFields() {
        HashSet<String> allFields = new HashSet<String>(stringFields.keySet());
        allFields.addAll(integerFields.keySet());
        allFields.addAll(floatFields.keySet());
        return allFields;
    }

    String getValue(String fieldName){
        Object value = this.getStringValue(fieldName);
        if(value == null){
            value = this.getIntegerValue(fieldName);
            if(value == null){
                value = this.getFloatValue((fieldName));
            }
        }
        return value != null ? value.toString() : null;
    }

    @Override
    public String toString() {
        return this.toString(stringFields, integerFields, floatFields);
    }

    public String toString(Set<String> skipFields) {
        if (skipFields.isEmpty()){
            return this.toString();
        }
        HashMap<String, String> strings = new HashMap<>(stringFields);
        strings.keySet().removeAll(skipFields);
        HashMap<String, Integer> integers = new HashMap<>(integerFields);
        integers.keySet().removeAll(skipFields);
        HashMap<String, Float> floats = new HashMap<>(floatFields);
        floats.keySet().removeAll(skipFields);
        return this.toString(strings, integers, floats);
    }

    public String toString(Map<String, String> strings, Map<String, Integer> integers, Map<String, Float> floats){
        return "InstanceReport{" +
                "\nstringFields=" + strings +
                "\nintegerFields=" + integers +
                "\nfloatFields=" + floats +
                "\n}";
    }

    public boolean commit() throws IOException {
        if(isCommited){
            return false;
        }
        else{
            S_Metrics.commit(this);
            isCommited = true;
            return true;
        }
    }
}
