package Environment.Metrics;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class MaxTryManager {

    private final Map<String, Integer> maxTryMap = new HashMap<>();
    private final int defaultMaxTry;

    public MaxTryManager(String csvPath, int defaultMaxTry) {
        this.defaultMaxTry = defaultMaxTry;
        loadFromCSV(csvPath);
    }

    private void loadFromCSV(String csvPath) {
        try (BufferedReader br = new BufferedReader(new FileReader(csvPath))) {
            String header = br.readLine(); // 跳过表头
            if (header == null) return;

            String line;
            while ((line = br.readLine()) != null) {
                String[] tokens = line.split(",");
                if (tokens.length < 10) continue; // 至少需要 10 列

                // 清理字段中的引号
                double runtime = Double.parseDouble(tokens[0].trim().replace("\"", "")); // runtime(s)
                int agentNum = Integer.parseInt(tokens[1].trim().replace("\"", ""));     // agents num
                String instanceName = tokens[9].trim().replace("\"", "");                // instance name


                if (runtime < 300) {
                    maxTryMap.put(instanceName, Math.max(
                            agentNum, maxTryMap.getOrDefault(instanceName, 0))
                    );
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }

    /**
     * 获取某个 instance 的 maxTry，若不存在则返回默认值
     */
    public int getMaxTry(String instanceName) {
        return maxTryMap.getOrDefault(instanceName, defaultMaxTry);
    }
}