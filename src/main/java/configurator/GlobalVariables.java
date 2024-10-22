package configurator;

import com.aventstack.extentreports.ExtentReports;

import java.util.Properties;

public class GlobalVariables {
	public static Properties configProperties = new Properties();
	public static String baseURL;
	public static String currentExtentReportDir;
	public static String baseDir;
//	public static String executedBy="Sagar Dhal";

	public static ExtentReports extentReports;
	public static String deviceType = "Desktop";
	public static int implicitWaitTimeout;
	public static String executedBy;
}
