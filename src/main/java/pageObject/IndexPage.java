package pageObject;

import configurator.BaseClass;
import configurator.UIBaseClass;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.FindBy;
import org.openqa.selenium.support.PageFactory;

public class IndexPage extends UIBaseClass {
    public IndexPage(){
        PageFactory.initElements(webDriver, this);
    }
   // @FindBy(css = "p.HeaderComponent-module__design_button--qW3DU")

    @FindBy(xpath ="//p[@class='HeaderComponent-module__design_button--qW3DU']")  WebElement skipButton;

    public void click(){
        skipButton.click();
    }
}
