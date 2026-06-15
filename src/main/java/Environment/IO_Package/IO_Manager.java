package Environment.IO_Package;

import BasicMAPF.Instance.InstanceManager;

import java.util.HashSet;
import java.io.File;

public class IO_Manager { //单例模式

    private HashSet<String> openedPaths;

    public static final String pathSeparator = System.getProperty("file.separator");
    public static final String workingDirectory = buildPath(new String[]{System.getProperty("user.dir"), "src"});; // absolute path to src
    public static final String  testResources_Directory = buildPath(new String[]{workingDirectory, "test", "resources"});
    public static final String resources_Directory = buildPath(new String[]{System.getProperty("user.dir"), "resources"});

    //饿汉式
    private IO_Manager() { this.openedPaths = new HashSet<String>(); }

    private static IO_Manager ourInstance = new IO_Manager();

    public static IO_Manager getInstance(){ return ourInstance; }


    public boolean addOpenPath(String path){ return this.openedPaths.add(path); }

    public boolean removeOpenPath(String path){ return this.openedPaths.remove(path); }

    public boolean isOpen(String filePath){ return this.openedPaths.contains(filePath); }

    public static boolean pathExists(File file){
        return file.exists();
    }

    public static boolean isDirectory(File directory){
        return directory.isDirectory();
    }

    public static String buildPath(String[] input){

        // basic check
        if( input == null || input.length == 0){
            return null;
        }

        // concat input in format: input[0] + "\" + input[1]
        String result = input[0];
        for (int i = 1; i < input.length ; i++) {
            result += pathSeparator + input[i];
        }

        // returns the concat path
        return result;
    }

    public static InstanceManager.InstancePath[] getFileFromDirectory(String directoryPath){

        if(isDirectory(new File(directoryPath))){
            File directory = new File(directoryPath);
            File[] listOfFiles = directory.listFiles();

            if(listOfFiles == null){
                return null;
            }

            InstanceManager.InstancePath[] pathList = new InstanceManager.InstancePath[listOfFiles.length];
            for (int i = 0; i < listOfFiles.length; i++) {

                pathList[i] = new InstanceManager.InstancePath(listOfFiles[i].getPath());
            }

            return pathList;
        }
        return null;
    }
    public static boolean isPositiveInt(String intAsString){

        try {
            int number = Integer.parseInt(intAsString);
            if(number >= 0) {
                return true;
            }
            else {
                return false;
            }
        }
        catch (Exception e){
            return false;

        }
    }
}
