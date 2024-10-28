package configurator;

import org.openqa.selenium.WebDriver;
import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.firefox.FirefoxDriver;
import org.testng.annotations.BeforeClass;

public class UIBaseClass extends BaseClass {
    public static WebDriver webDriver;

    @BeforeClass
    public void setUp(){
        String browser = GlobalVariables.browser;
        System.out.println(browser);
        switch ("chrome"){
            case "chrome":
                webDriver = new ChromeDriver();
                break;
            case "firefox":
                webDriver = new FirefoxDriver();
        }

        webDriver.manage().window().maximize();
        webDriver.manage().deleteAllCookies();
    }
}
