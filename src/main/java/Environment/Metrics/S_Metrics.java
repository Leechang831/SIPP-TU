package Environment.Metrics;

import java.io.*;
import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * 这是一个静态类，负责收集和导出实验期间生成的指标
 */
public class S_Metrics {

    private static boolean headerPrinted = false;
    public static DateFormat defaultDateFormat = new SimpleDateFormat("yyyy-MM-dd_HH-mm_ss-SSS");

    private static final char CSV_DELIMITER = ',';

    /**
     * 可选择的，定义一个head，适用于csv文件
     */
    private static String[] header = new String[0];

    private static List<InstanceReport> reports = new ArrayList<InstanceReport>();

    //以下三个列表是一起管理的，因此任何索引都引用OutputStreams中相同的OutputStream
    private static List<OutputStream> outputStreams = new ArrayList<OutputStream>();

    /**
     * 将{@link InstanceReport}转变为strings输出
     */
    private static List<InstanceReportToString> instanceReportToStringsForOSs = new ArrayList<InstanceReportToString>();

    /**
     *用于将标头转换为字符串，以便在输出流开始时输出
     */
    private static List<HeaderToString> headerToStringsForOSs = new ArrayList<HeaderToString>();

    /**
     * 定义一个函数，用于将{@link InstanceReport}转换为String。
     *此类包含符合此接口的静态方法，并且当此接口
     */
    public interface InstanceReportToString{
        String instanceReportToString(InstanceReport instanceReport);
    }

    /**
     * 定义一个函数，用于将表示标头的String数组转换为String。
     *此类包含符合此接口的静态方法，并且当此接口
     */
    public interface HeaderToString{
        String headerToString(String[] headerArray);
    }

    //setter and getter
    public static void setHeader(String[] newHeader) throws IOException {
        if(newHeader != null){
            S_Metrics.header = newHeader;}
    }

    public static void clearHeader() {header = new String[0];}

    public static InstanceReport newInstanceReport(){
        InstanceReport newReport = new InstanceReport();
        S_Metrics.reports.add(newReport);
        return newReport;
    }

    public static boolean removeReport(InstanceReport report){
        return S_Metrics.reports.remove(report);
    }

    public static void clearReports(){
        S_Metrics.reports.clear();
    }

    public static void addOutputStream(OutputStream outputStream, InstanceReportToString instanceReportToString,
                                       HeaderToString headerToString) throws IOException {
        if (outputStream != null && instanceReportToString != null) {
            outputStreams.add(outputStream);
            instanceReportToStringsForOSs.add(instanceReportToString);
            headerToStringsForOSs.add(headerToString); // null is interpreted as "no need for header"
            //output the header to the new stream if a header is needed and is set.
            if(header.length > 0 && headerToString != null){
                outputStream.write(headerToString.headerToString(header).getBytes());
            }
        }
    }

    public static void addOutputStream(OutputStream outputStream,
                                       InstanceReportToString instanceReportToString) throws IOException {
        addOutputStream(outputStream, instanceReportToString, null);
    }

    public static void addOutputStream(OutputStream outputStream) throws IOException {
        addOutputStream(outputStream, S_Metrics::instanceReportToStringCSV, S_Metrics::headerArrayToStringCSV);
    }

    public static void clearOutputStreams(){
        outputStreams.clear();
        headerToStringsForOSs.clear();
        instanceReportToStringsForOSs.clear();
    }

    public static void clearAll(){
        clearHeader();
        clearReports();
        clearOutputStreams();
    }

    private static String headerToStringCSV(String[] headerArray, char delimiter){
        StringBuilder headerLine = new StringBuilder();
        for(int i = 0 ; i < headerArray.length ; i++){
            String field = headerArray[i];
            headerLine.append(field);
            if(i != headerArray.length - 1) {headerLine.append(delimiter);} //no delimiter after the last field
        }
        headerLine.append('\n');
        return headerLine.toString();
    }

    public static String headerArrayToStringCSV(String[] headerArray){
        return headerToStringCSV(headerArray, S_Metrics.CSV_DELIMITER);
    }

    private static String instanceReportToStringCSV(InstanceReport instanceReport, char delimiter, String[] headerArray){
        StringBuilder reportLine = new StringBuilder();

        for(int i = 0; i< headerArray.length ; i++){
            String field = headerArray[i];
            if(instanceReport.hasField(field)){
                reportLine.append(wrapStringCSVSafety(instanceReport.getValue(field)));
            }
            if(i != headerArray.length - 1 ) {reportLine.append(delimiter);} //no delimiter after the last one
        }
        reportLine.append('\n');
        return reportLine.toString();
    }

    public static String instanceReportToStringCSV(InstanceReport instanceReport){
        return  instanceReportToStringCSV(instanceReport, S_Metrics.CSV_DELIMITER, S_Metrics.header);
    }

    private static String wrapStringCSVSafety(String fieldValue) {
        return "\"" + fieldValue + "\"";
    }

    /**
     * 返回instanceReport中信息的字符串表示形式，其格式适合阅读。用于输出到控制台以监视实验。
     */
    public static String instanceReportToHumanReadableString(InstanceReport instanceReport){
        return instanceReport.toString() + '\n';
    }

    /*output to the streams*/
    private static void outputHeaderToStream(OutputStream outputStream, String[] headerArray,
                                             HeaderToString headerToString) throws IOException {
        outputStream.write(headerToString.headerToString(headerArray).getBytes());
    }

    private static void outputHeaderToAllRelevantStreams() {
        for (int i = 0; i < outputStreams.size(); i++) {
            HeaderToString headerToString = headerToStringsForOSs.get(i);
            if(headerToString != null){
                try {
                    outputHeaderToStream(outputStreams.get(i), S_Metrics.header, headerToString);
                } catch (IOException e) {
                    handleIO_Exception(e, outputStreams.get(i), headerToStringsForOSs.get(i).headerToString(S_Metrics.header));
                }
            }
        }
    }

    private static void outputInstanceReportToStream(OutputStream outputStream, InstanceReport instanceReport,
                                                     InstanceReportToString instanceReportToString) throws IOException {
        outputStream.write(instanceReportToString.instanceReportToString(instanceReport).getBytes());
    }

    private static void outputInstanceReportToAllStreams(InstanceReport instanceReport) {
        for (int i = 0; i < outputStreams.size(); i++) {
            try {
                outputInstanceReportToStream(outputStreams.get(i), instanceReport, instanceReportToStringsForOSs.get(i));
            } catch (IOException e) {
                handleIO_Exception(e, outputStreams.get(i), instanceReportToStringsForOSs.get(i).instanceReportToString(instanceReport));
            }
        }
    }

    private static void outputAllInstanceReportToAllStreams() {
        for (int i = 0; i < outputStreams.size(); i++) {
            OutputStream outputStream = outputStreams.get(i);
            InstanceReportToString iToString = instanceReportToStringsForOSs.get(i);
            InstanceReport currentInstanceReport = null;
            try {
                for (int j = 0; j < S_Metrics.reports.size(); j++) {
                    currentInstanceReport = S_Metrics.reports.get(j);
                    outputInstanceReportToStream(outputStream, currentInstanceReport, iToString);
                }
            } catch (IOException e) {
                handleIO_Exception(e, outputStream, iToString.instanceReportToString(currentInstanceReport));
            }
        }
    }

    private static void outputAllInstanceReportsToStream(OutputStream outputStream,
                                                         InstanceReportToString instanceReportToString) throws IOException {
        for (InstanceReport report :
                S_Metrics.reports) {
            outputInstanceReportToStream(outputStream, report, instanceReportToString);
        }
    }

    private static void handleIO_Exception(IOException e, OutputStream outputStream, String data){
        DateFormat dateFormat = new SimpleDateFormat("yyyy/MM/dd HH:mm:ss");
        Date date = new Date();

        System.out.println("I/O error at time: " + dateFormat.format(date));
        System.out.println("          when writing: " + data);
        System.out.println("          to OutputStream: " + outputStream.toString());
        System.out.println("          printing stack trace:");
        e.printStackTrace();
    }

    private static void flushAllOutputStreams() {
        for (OutputStream os :
                outputStreams) {
            try {
                os.flush();
            } catch (IOException e) {
                handleIO_Exception(e, os, "All data that had not yet been flushed.");
            }
        }
    }

    private static String[] createHeaderFromCurrentReports(){
        Set<String> headerSet = new HashSet<>();
        for (InstanceReport report :
                S_Metrics.reports) {
            headerSet.addAll(report.getAllFields());
        }
        return headerSet.toArray(String[]::new);
    }

    /*output api*/
    static void commit(InstanceReport instanceReport) throws IOException {
        outputInstanceReportToAllStreams(instanceReport);
        flushAllOutputStreams();
    }

    public static void exportToOutputStream(OutputStream out, InstanceReportToString instanceReportToString, HeaderToString headerToString) throws IOException {
        if(headerToString != null) {
            outputHeaderToStream(out, S_Metrics.header, headerToString);
            for (InstanceReport report :
                    reports) {
                outputInstanceReportToStream(out, report, instanceReportToString);
            }
        }
        out.flush();
    }

    public static void exportAll() {
        outputAllInstanceReportToAllStreams();
        flushAllOutputStreams();
    }

    public static void exportCSV(OutputStream outputStream, String[] headerArray) throws IOException {

        outputHeaderToStream(outputStream, headerArray, S_Metrics::headerArrayToStringCSV);
        outputAllInstanceReportsToStream(outputStream,
                instanceReport -> S_Metrics.instanceReportToStringCSV(instanceReport, S_Metrics.CSV_DELIMITER, headerArray));
        outputStream.flush();
    }

    public static void exportCSV(String filePath, String[] headerArray) throws IOException {
        File file = new File(filePath);
        boolean fileExists = file.exists() && file.length() > 0;

        try (FileOutputStream fos = new FileOutputStream(file, true); // 追加模式打开文件
             BufferedOutputStream bos = new BufferedOutputStream(fos)) {
            if (!fileExists) { // 如果文件不存在或文件为空
                // 输出CSV文件的头部（标题行）
                outputHeaderToStream(bos, headerArray, S_Metrics::headerArrayToStringCSV);
            }

            // 输出所有实例的详细数据
            outputAllInstanceReportsToStream(bos,
                    instanceReport -> S_Metrics.instanceReportToStringCSV(instanceReport, S_Metrics.CSV_DELIMITER, headerArray));

            // 刷新输出流，确保所有缓存的输出数据被写入到文件中
            bos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void exportTXT(OutputStream outputStream, String data){
        try {
            if (data == null) {
                System.out.println("提供的数据为null，不执行写入操作。");
                return; // 如果data为null，直接返回，不执行后续代码
            }
            // 创建一个输出流写入器对象，使用UTF-8编码
            OutputStreamWriter writer = new OutputStreamWriter(outputStream, "UTF-8");
            // 创建一个缓冲输出流对象，提高写入效率
            BufferedWriter bufferedWriter = new BufferedWriter(writer);

            // 将数据写入文件

            for (InstanceReport report :
                    S_Metrics.reports){
                String result = report.getStringValue(data);
                if(result == null){
                    System.out.println("求解失败，无法写入路径");
                    return;
                }
                bufferedWriter.write(result);
            }

            // 刷新缓冲区
            bufferedWriter.flush();

            System.out.println("数据成功写入到输出流。");
        } catch (IOException e) {
            System.out.println("写入数据时出现错误：" + e.getMessage());
            e.printStackTrace();
        }
    }


//    public static void exportCSV(OutputStream outputStream) throws IOException {
//        exportCSV(outputStream, createHeaderFromCurrentReports());
//    }
}
