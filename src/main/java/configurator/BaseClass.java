package configurator;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.*;
import reporter.ExtentFactory;
import reporter.ExtentManager;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

import static utils.Utilities.csvToProperties;

public class BaseClass extends ApiService {

    public static final Logger log = LogManager.getLogger(BaseClass.class);
    public static ExtentTest extentTest;
    public static HashMap<String, Object> testData = new HashMap<>();

    static String customerType = "";
    static String citycode = "";


    static {
        addToTestDataFromYml("Configurations/standardConfigurations.yml", testData);
        loadUserConfigurationsTakenFromCLI();
        customerType = (String) testData.get("customerType");
        citycode = String.valueOf(testData.get("cityId"));
        loadCustomerConfig(customerType);
        loadCityConfig(citycode);
    }

    private static void loadUserConfigurationsTakenFromCLI() {
        try {
            String filePath = System.getProperty("configFile");
            if (filePath != null) {
                csvToProperties(filePath, "Configurations/userConfigurations.properties");
            }
        } catch (IOException e) {
            log.error("Error loading user configurations: ", e);
        }
        addToTestDataFromProperties("Configurations/userConfigurations.properties", testData);
    }

    private static void loadCustomerConfig(String customerType) {
        String configFile = switch (customerType) {
            case "HL", "LUXE" -> "Configurations/hl_config.yml";
            case "HFN" -> "Configurations/hfn_config.yml";
            default -> null;
        };
        if (configFile != null) {
            addToTestDataFromYml(configFile, testData);
        } else {
            log.warn("Unknown customer type: {}", customerType);
        }
    }

    private static void loadCityConfig(String citycode) {
        String cityFile = switch (citycode) {
            case "1" -> "Configurations/CityData/Bengaluru.properties";
            case "2" -> "Configurations/CityData/chennai.properties";
            case "3" -> "Configurations/CityData/Mumbai.properties";
            case "4" -> "Configurations/CityData/Kolkata.properties";
            default -> null;
        };
        if (cityFile != null) {
            System.out.println("cityFilePath -> " + cityFile);
            addToTestDataFromProperties(cityFile, testData);
        } else {
            log.warn("Unknown city code: {}", citycode);
        }
    }

    public static void addToTestDataFromProperties(String fileName, Map<String, Object> testData) {
        Properties prop = new Properties();
        try {
            FileReader reader = new FileReader(new File(fileName));
            if (reader.ready()) {
                prop.load(reader);
                for (String name : prop.stringPropertyNames()) {
                    testData.put(name, prop.getProperty(name));
                }
            } else {
                log.warn("Test Data File not present: " + fileName);
            }
        } catch (IOException e) {
            log.error("Failed to read " + fileName + ": " + e.getMessage(), e);
        }
    }

    public static void addToTestDataFromYml(String fileName, Map<String, Object> testData) {
        Yaml yaml = new Yaml();
        try (FileInputStream inputStream = new FileInputStream(fileName)) {
            Map<String, Object> yamlData = yaml.load(inputStream);
            if (yamlData != null) {
                testData.putAll(yamlData);
            }
        } catch (IOException e) {
            log.error("Failed to read " + fileName + ": " + e.getMessage(), e);
        }
    }


    public void ReporterCommon(String message, Level logLevel, Status status) {
        if (message == null) {
            message = "No message provided";
        }
        log.info("Reporting: " + message);
        ExtentFactory.getInstance().getExtentTest().log(status, message);
    }

    public void ReporterPass(String str) {
        ReporterCommon(str, Level.INFO, Status.PASS);
    }

    public void ReporterWarning(String str) {
        ReporterCommon(str, Level.WARN, Status.WARNING);
    }

    public void ReporterInfo(String str) {
        if (str == null) {
            str = "No message provided";
        }
        ReporterCommon(str, Level.INFO, Status.PASS);
    }

    public void ReporterFail(String str) {
        ReporterCommon(str, Level.ERROR, Status.FAIL);
    }

    @BeforeSuite
    public void beforeSuite() throws IOException {
        initializeGlobalVariables();
        GlobalVariables.extentReports = ExtentManager.setupExtentReport();
    }

    @BeforeMethod
    public void beforeMethod(ITestContext context, Method method) {
        String methodName = method.getName();
        log.info(methodName + " Test Method started");
        extentTest = GlobalVariables.extentReports.createTest(methodName);
        ExtentFactory.getInstance().setExtentTest(extentTest);
    }

    @AfterMethod
    public void afterMethod(ITestResult result, Method method) {
        int status = result.getStatus();
        String testName = method.getName();
        if (status == ITestResult.SUCCESS) {
            ExtentFactory.getInstance().getExtentTest().pass("Test Method " + testName + " Passed");
        } else if (status == ITestResult.FAILURE) {
            ExtentFactory.getInstance().getExtentTest().fail("Test Method " + testName + " Failed");
            ExtentFactory.getInstance().getExtentTest().log(Status.FAIL, result.getThrowable());
            //  System.exit(1);
        } else if (status == ITestResult.SKIP) {
            ExtentFactory.getInstance().getExtentTest().skip("Test Method " + testName + " Skipped");
        }
    }

    @AfterSuite
    public void afterSuite() {
        GlobalVariables.extentReports.setSystemInfo("Device Type", GlobalVariables.deviceType);
        GlobalVariables.extentReports.setSystemInfo("Executed By", GlobalVariables.executedBy);
        GlobalVariables.extentReports.setSystemInfo("Environment", "PRODUCTION");

        if (!GlobalVariables.deviceType.toLowerCase().equals("desktop")) {
            GlobalVariables.extentReports.setSystemInfo("Device Name",
                    GlobalVariables.configProperties.getProperty("deviceName"));
        }
        GlobalVariables.extentReports.flush();
    }

    private void initializeGlobalVariables() {
        GlobalVariables.configProperties = new Properties();
        GlobalVariables.baseDir = System.getProperty("user.dir");
        System.out.println(System.getProperty("user.dir"));
        GlobalVariables.currentExtentReportDir = GlobalVariables.configProperties
                .getProperty("currentExtentReportDir");

    }
}
