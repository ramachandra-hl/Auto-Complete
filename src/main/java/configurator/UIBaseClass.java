package configurator;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.BeforeClass;

import java.time.Duration;


public class UIBaseClass extends BaseClass {
    public static WebDriver driver;

    @BeforeClass
    public void setUp() {
        String browser = GlobalVariables.browser;
        System.out.println(browser);
        switch ("chrome") {
            case "chrome":

                ChromeOptions options = new ChromeOptions();
                String userHome = System.getProperty("user.home");
                options.addArguments("--user-data-dir=" + userHome + "\\AppData\\Local\\Google\\Chrome\\User Data\\Default");// For Windows
                driver = new ChromeDriver(options);
                break;
             case "firefox":
                driver = new FirefoxDriver();
        }

        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }
}
