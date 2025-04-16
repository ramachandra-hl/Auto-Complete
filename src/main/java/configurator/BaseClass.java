package configurator;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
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

    static String customerType;
    static String citycode;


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
            case "1" -> "Configurations/CitiesData/homelaneCitiesData/Bengaluru.properties";
            case "2" -> "Configurations/CitiesData/homelaneCitiesData/chennai.properties";
            case "3" -> "Configurations/CitiesData/homelaneCitiesData/Mumbai.properties";
            case "4" -> "Configurations/CitiesData/homelaneCitiesData/Kolkata.properties";
            case "5" -> "Configurations/CitiesData/homelaneCitiesData/Kochi.properties";
            case "6" -> "Configurations/CitiesData/homelaneCitiesData/visakhapatnam.properties";
            case "7" -> "Configurations/CitiesData/homelaneCitiesData/Delhi.properties";
            case "8" -> "Configurations/CitiesData/homelaneCitiesData/Hydrabad.properties";
            case "9" -> "Configurations/CitiesData/homelaneCitiesData/Gurgaon.properties";
            case "10" -> "Configurations/CitiesData/homelaneCitiesData/Pune.properties";
            case "11" -> "Configurations/CitiesData/homelaneCitiesData/thane.properties";
            case "12" -> "Configurations/CitiesData/homelaneCitiesData/Lucknow.properties";
            case "13" -> "Configurations/CitiesData/homelaneCitiesData/Mangalore.properties";
            case "14" -> "Configurations/CitiesData/homelaneCitiesData/Mysore.properties";
            case "15" -> "Configurations/CitiesData/homelaneCitiesData/Patna.properties";
            case "16" -> "Configurations/CitiesData/FranchiseCitiesData/Thirupathi.properties";
            case "17" -> "Configurations/CitiesData/FranchiseCitiesData/Guwahati.properties";
            case "18" -> "Configurations/CitiesData/FranchiseCitiesData/Vijayawada.properties";
            case "19" -> "Configurations/CitiesData/FranchiseCitiesData/Nizamabad.properties";
            case "20" -> "Configurations/CitiesData/FranchiseCitiesData/Shivamogga.properties";
            case "21" -> "Configurations/CitiesData/FranchiseCitiesData/Siliguri.properties";
            case "22" -> "Configurations/CitiesData/FranchiseCitiesData/Trivendrum.properties";
            case "23" -> "Configurations/CitiesData/FranchiseCitiesData/warangal.properties";
            case "24" -> "Configurations/CitiesData/FranchiseCitiesData/Karimnagar.properties";
            default -> null;
        };
        if (cityFile != null) {
            addToTestDataFromProperties(cityFile, testData);
        } else {
            log.warn("Unknown city code: {}", citycode);
        }
    }

    public static void addToTestDataFromProperties(String fileName, Map<String, Object> testData) {
        Properties prop = new Properties();
        try {
            FileReader reader = new FileReader(fileName);
            if (reader.ready()) {
                prop.load(reader);
                for (String name : prop.stringPropertyNames()) {
                    testData.put(name, prop.getProperty(name));
                }
            } else {
                log.warn("Test Data File not present: {}", fileName);
            }
        } catch (IOException e) {
            log.error("Failed to read {}: {}", fileName, e.getMessage(), e);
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
            log.error("Failed to read {}: {}", fileName, e.getMessage(), e);
        }
    }


    public void ReporterCommon(String message, Status status) {
        if (message == null) {
            message = "No message provided";
        }
        log.info("Reporting: {}", message);
        ExtentFactory.getInstance().getExtentTest().log(status, message);
    }

    public void ReporterPass(String str) {
        ReporterCommon(str, Status.PASS);
    }

    public void ReporterInfo(String str) {
        if (str == null) {
            str = "No message provided";
        }
        ReporterCommon(str, Status.PASS);
    }

    public void ReporterFail(String str) {
        ReporterCommon(str, Status.FAIL);
    }

    @BeforeSuite
    public void beforeSuite()  {
        initializeGlobalVariables();
        GlobalVariables.extentReports = ExtentManager.setupExtentReport();
    }

    @BeforeMethod
    public void beforeMethod(ITestContext context, Method method) {
        String methodName = method.getName();
        log.info("{} Test Method started", methodName);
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

        if (!GlobalVariables.deviceType.equalsIgnoreCase("desktop")) {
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
