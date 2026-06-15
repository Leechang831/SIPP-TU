package BasicMAPF.Instance;

import BasicMAPF.Instance.Maps.MapDimensions;

import java.util.Objects;
import java.util.regex.Pattern;

public class InstanceProperties {

    public final MapDimensions mapSize;
    public final ObstacleWrapper obstacles;
    public final int[] numOfAgents;

    public final Pattern regexPattern;

    public InstanceProperties() {
        this(null, -1, null, null);
    }

    public InstanceProperties(MapDimensions.Enum_mapOrientation enumMapOrientation){
        this();
        this.mapSize.setMapOrientation(enumMapOrientation);
    }



    public InstanceProperties(MapDimensions mapSize, double obstacleRate, int[] numOfAgents) {
        this(mapSize, obstacleRate, numOfAgents, null);
    }

    /**
     * 属性构造器
     * @param mapSize 表示地图维度，0为未知
     * @param obtacleRate 表示地图障碍率，未知为-1
     * @param numOfAgents 表示不同数量agent的数组
     * @param instancesRegex 仅使用与正则表达式匹配的实例
     */
    public InstanceProperties(MapDimensions mapSize, double obtacleRate, int[] numOfAgents, String instancesRegex){
        this.mapSize = (mapSize == null ? new MapDimensions() : mapSize);
        this.obstacles = (obtacleRate == -1 ? new ObstacleWrapper() : new ObstacleWrapper(obtacleRate));
        this.numOfAgents = (numOfAgents == null ? new int[0] : numOfAgents);
        this.regexPattern = Pattern.compile(Objects.requireNonNullElse(instancesRegex, ".*"));
    }

    public class ObstacleWrapper{

        public static final double DEFAULT_OBSTACLE_RATE = -1;
        private double wantedObstacleRate = DEFAULT_OBSTACLE_RATE;
        private double minRate = 0;
        private double maxRate = 1;


        private double reportRate = DEFAULT_OBSTACLE_RATE;

        public ObstacleWrapper(){}

        public ObstacleWrapper(double rate){ this.setWithRate(rate);}

        public ObstacleWrapper(int percentage){ this.setWithPercentage(percentage);}

        public void setWithRate(double rate){
            this.wantedObstacleRate = rate;
        }

        public void setWithPercentage(int percentage){
            this.reportRate = (double) percentage / (double)100;
        }

        /***
         * Get Obstacle as a ratio, Like: 0.15
         * @return A double The obstacle rate in the map
         */
        public double getAsRate() {
            return this.reportRate;
        }

        /*  Min Max getters, setters */

        public boolean isValidNumOfObstacle(int boardSize, int actualNumOfObstacle){

            // Formula: floor( obstaclesRate * BoardSize) = actual numOfObstacles

            int minNumOfObstacles = (int) Math.floor((this.minRate * boardSize));
            int maxNumOfObstacles = (int) Math.floor((this.maxRate * boardSize));
            int expectedNumOfObstacles = (int) Math.floor((this.wantedObstacleRate * boardSize));
            expectedNumOfObstacles = expectedNumOfObstacles < 0 ? -1 : expectedNumOfObstacles;

            if ( actualNumOfObstacle <= maxNumOfObstacles && actualNumOfObstacle >= minNumOfObstacles){
                if( expectedNumOfObstacles == DEFAULT_OBSTACLE_RATE || expectedNumOfObstacles == actualNumOfObstacle){
                    return true;
                }
            }
            return false;
        }

        public void setMinRate(double minRate) {
            this.minRate = minRate;
        }

        public void setMaxRate(double maxRate) {
            this.maxRate = maxRate;
        }

        /***
         * Get Obstacle as a percentage, Like: 15%
         * @return An int. The obstacle percentage in the map
         */
        public int getReportPercentage() {
            if (this.reportRate == -1) { return -1; }
            return (int)Math.round(this.reportRate * 100); // Returns 15
        }
    }

}
