package configurator;

import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.slf4j.event.Level;
import org.testng.ITestContext;
import org.testng.ITestResult;
import org.testng.annotations.*;
import reporter.ExtentFactory;
import reporter.ExtentManager;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import org.yaml.snakeyaml.Yaml;
import java.io.FileInputStream;

import static utility.Utilities.csvToProperties;

public class BaseClass extends ApiService{

    private static final Logger log = LogManager.getLogger(BaseClass.class);
    public static ExtentTest extentTest;
    protected static HashMap<String, Object> testData = new HashMap<>();

    String env = "";
    String citycode = "";

    public BaseClass(){
        addToTestDataFromYml("Configurations/CommonConfig.yml", testData);
        try {
            String filePath = System.getProperty("configFile");
            if (filePath != null) {
                csvToProperties(filePath, "Configurations/config2.properties");
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        addToTestDataFromProperties("Configurations/config2.properties",testData);
        env = (String) testData.get("env");
      citycode = String.valueOf(testData.get("cityId"));
        switch (env) {
            case "doowup":
                addToTestDataFromProperties("Configurations/doowUp.properties", testData);
                break;
            case "HL":
                addToTestDataFromProperties("Configurations/HL.properties", testData);
                break;
            case "LUXE" :
                addToTestDataFromProperties("Configurations/LUXE.properties", testData);
                break;
        }

        switch (citycode) {
            case "1":
                addToTestDataFromProperties("CityConfigureData/Bengaluru.properties", testData);
                break;
            case "2":
                addToTestDataFromProperties("CityConfigureData/Delhi.properties", testData);
                break;
            case "3":
                addToTestDataFromProperties("CityConfigureData/Mumbai.properties", testData);
            case "4":
                addToTestDataFromProperties("CityConfigureData/Kolkata.properties", testData);
                break;

        }
    }

    public void addToTestDataFromProperties(String fileName, Map<String, Object> testData) {
        Properties prop = new Properties();
        try  {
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

        public void addToTestDataFromYml(String fileName, Map<String, Object> testData) {
            Yaml yaml = new Yaml();
            try (FileInputStream inputStream = new FileInputStream(fileName)) {
                // Load YAML data from file
                Map<String, Object> yamlData = yaml.load(inputStream);

                // Add the parsed YAML data to the testData map
                if (yamlData != null) {
                    testData.putAll(yamlData);
                }
            } catch (IOException e) {
                log.error("Failed to read " + fileName + ": " + e.getMessage(), e);
            }
        }


    public void ReporterCommon(String str, Level logLevel, Status status) {
        if (str == null) {
            str = "No message provided";
        }
        log.info("Reporting: " + str);
        ExtentFactory.getInstance().getExtentTest().log(status, str);
    }

    public void ReporterPass(String str) {
        ReporterCommon(str, Level.INFO, Status.PASS);
    }

    public void ReporterWarning(String str) {
        ReporterCommon(str, Level.WARN, Status.WARNING);
    }

    public  void ReporterInfo(String str) {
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
    public void beforeMethod(ITestContext context, Method method) throws IOException {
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
    public void afterSuite()  {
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
