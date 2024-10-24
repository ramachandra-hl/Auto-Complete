package configurator;

import com.aventstack.extentreports.ExtentReports;
import org.openqa.selenium.WebDriver;

import java.util.Properties;

public class GlobalVariables {
	public static Properties configProperties = new Properties();
	public static String baseURL;
	public static String currentExtentReportDir;
	public static String baseDir;

	public static ExtentReports extentReports;
	public static String deviceType = "Desktop";
	public static int implicitWaitTimeout;
	public static String executedBy;
	public static String url;
	public static String browser;
	public static WebDriver driver;
	public static String priceVersion;
	public static String orderProfileType;
	public static String synapseUrl;
}
