package reporter;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Protocol;
import com.aventstack.extentreports.reporter.configuration.Theme;
import configurator.GlobalVariables;

import java.io.File;
import java.net.UnknownHostException;
import java.text.SimpleDateFormat;
import java.util.Date;

public class ExtentManager {
    public static ExtentReports extentReports;

    /***
     * Sets up Extent Report
     *
     * @return Object of ExtentReports
     */
    public static ExtentReports setupExtentReport() {
        String reportFilePath = "";
        String floderPath ="";
        String docTitle = "";

        if (extentReports == null) {
            SimpleDateFormat todayDateFormat = new SimpleDateFormat("dd-MM-yyyy");
            SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy HH-mm-ss");
            Date date = new Date();
            String today = todayDateFormat.format(date);
            String todayTime =simpleDateFormat.format(date);
            GlobalVariables.currentExtentReportDir = today;

            // Define report file path
            floderPath = "/reports/ExtentReports/" + today;
            reportFilePath = "/reports/ExtentReports/" + today + "/Report_" + todayTime + ".html";
            docTitle = "Test Suite Execution";

            // Create directory for the report if it doesn't exist
            File reportDir = new File(GlobalVariables.baseDir+floderPath).getParentFile();
            if (!reportDir.exists()) {
                reportDir.mkdirs();
            }

            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(GlobalVariables.baseDir+reportFilePath);
            extentReports = new ExtentReports();
            extentReports.attachReporter(sparkReporter);
            sparkReporter.config().setCss("css-string");
            sparkReporter.config().setTimelineEnabled(true);
            sparkReporter.config().setEncoding("utf-8");
            sparkReporter.config().setJs("js-string");
            sparkReporter.config().setProtocol(Protocol.HTTPS);
            sparkReporter.config().setReportName("Test Report");
            sparkReporter.config().setTheme(Theme.DARK);
            sparkReporter.config().setDocumentTitle(docTitle);

            extentReports.setSystemInfo("OS Name", System.getProperty("os.name"));
            extentReports.setSystemInfo("Host", getHostName());
            extentReports.setSystemInfo("Executed By", "Sagar Dhal");
            extentReports.setSystemInfo("Browser", GlobalVariables.configProperties.getProperty("browserName"));
        }
        return extentReports;
    }

    private static String getHostName() {
        java.net.InetAddress localMachine = null;
        try {
            localMachine = java.net.InetAddress.getLocalHost();
        } catch (UnknownHostException e) {
            e.printStackTrace(); // Add error handling here
        }
        return localMachine != null ? localMachine.getHostName() : "Unknown Host";
    }
}
