package BasicMAPF.Instance;

import BasicMAPF.Instance.InstanceBuilders.I_InstanceBuilder;
import Environment.IO_Package.IO_Manager;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.regex.Pattern;

public class InstanceManager {

    private String sourceDirectory;

    private I_InstanceBuilder instanceBuilder;

    private InstanceProperties instanceProperties;

    private List<InstancePath> instancesPathList = new ArrayList<InstancePath>();

    int currentPathIndex = 0;

    public InstanceManager(String sourceDirectory, I_InstanceBuilder instanceBuilder, InstanceProperties properties) {
        this(sourceDirectory, instanceBuilder);

        //set properties
        this.instanceProperties = (properties == null ? new InstanceProperties() : properties);
        this.instanceProperties.mapSize.setMapOrientation(instanceBuilder.getMapOrientation());
    }

    public InstanceManager(I_InstanceBuilder instanceBuilder){
        this.instanceBuilder = instanceBuilder;
        this.instanceProperties = new InstanceProperties(this.instanceBuilder.getMapOrientation());
    }


    public InstanceManager(String sourceDirectory, I_InstanceBuilder instanceBuilder) {
        this.sourceDirectory = sourceDirectory;
        this.instanceBuilder = instanceBuilder;

        if(this.sourceDirectory != null){
            this.addInstancesPaths_toStack(this.sourceDirectory);
        }
    }

    public MAPF_Instance getSpecificInstance(InstancePath currentPath){

        String regexSeparator = IO_Manager.pathSeparator;
        String[] spiltPath = currentPath.path.split(Pattern.quote(regexSeparator));
        String instanceName = spiltPath[spiltPath.length - 1];

        //一个实例可以变成多个（根据agent数量的不同）
        this.instanceBuilder.prepareInstances(instanceName, currentPath, this.instanceProperties);

        return this.instanceBuilder.getNextExistingInstance();
    }

    public MAPF_Instance getNextInstance(){

        //get下一个存在的实例
        MAPF_Instance nextInstance = this.instanceBuilder.getNextExistingInstance();

        while(nextInstance == null){

            if(this.instancesPathList.isEmpty() || this.currentPathIndex >= this.instancesPathList.size()){
                //TODO: 2023/7/4 create new instances
                return null;
            }

            InstancePath currentPath = this.instancesPathList.get(this.currentPathIndex);
            nextInstance = getSpecificInstance(currentPath);
            if(nextInstance == null){
                this.instancesPathList.remove(this.currentPathIndex); //实例路径不相关
            }else{
                this.currentPathIndex++; // 指向下一个实例
            }

        }

        return nextInstance;
    }

    public boolean hasMorePaths() {
        return currentPathIndex < instancesPathList.size();
    }

    public InstancePath getCurrentPath() {
        if (currentPathIndex >= instancesPathList.size()) return null;
        return instancesPathList.get(currentPathIndex);
    }

    public int getCurrentPathIndex() {
        return currentPathIndex;
    }

    public int getNumPaths() {
        return instancesPathList.size();
    }

    public void advancePathIndex() {
        currentPathIndex++;
    }

    private void addInstancesPaths_toStack(String directoryPath){
        InstancePath[]  instancePaths = this.instanceBuilder.getInstancesPaths(directoryPath);
        if (instancePaths != null) {
            this.instancesPathList.addAll(Arrays.asList(instancePaths));
        } else {
            System.err.println("[警告] getInstancesPaths 返回 null，路径可能不是目录：" + directoryPath);
        }
//        this.instancesPathList.addAll(Arrays.asList(instancePaths));
    }

    public void resetPathIndex(){
        this.currentPathIndex = 0;
    }
    /**
     * 封装movingai实例理解
     */
    public static class InstancePath{
        public final String path;

        public InstancePath(String path) {
            this.path = path;
        }
    }

    public static class Moving_AI_Path extends InstancePath{

        public final String scenarioPath;

        public Moving_AI_Path(String mapPath, String scenarioPath){
            super(mapPath);
            this.scenarioPath = scenarioPath;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Moving_AI_Path)) return false;
            Moving_AI_Path that = (Moving_AI_Path) o;
            return Objects.equals(scenarioPath, that.scenarioPath) &&
                    Objects.equals(this.path, that.path);
        }
    }
}
