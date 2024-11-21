package configurator;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.BeforeClass;
import utility.PropertiesReader;

import java.time.Duration;


public class UIBaseClass extends BaseClass {
    public static WebDriver driver;

    @BeforeClass
    public void setUp() {
        String browser = PropertiesReader.browser;
        switch (browser) {
            case "chrome":
                driver = new ChromeDriver();
                break;
             case "firefox":
                driver = new FirefoxDriver();
        }

        driver.manage().window().maximize();
        driver.manage().deleteAllCookies();
        driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
    }
}
