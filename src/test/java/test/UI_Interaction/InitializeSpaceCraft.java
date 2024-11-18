package test.UI_Interaction;

import configurator.UIBaseClass;
import org.openqa.selenium.By;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebElement;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObject.DesignerPage;
import pageObject.FloorPlannerPage;
import pageObject.IndexPage;
import services.UrlService;

public class InitializeSpaceCraft extends UIBaseClass {
    public String floorPlannerUrl;
    FloorPlannerPage floorPlannerPage;
    DesignerPage designerPage;
    static final String ROOM_BEDROOM = "Bedroom";
    private static final Logger logger = LoggerFactory.getLogger(InitializeSpaceCraft.class);

    @BeforeClass
    public void intializeScPro() throws InterruptedException {
        String url = new UrlService().getUrlSpaceCraft();
        driver.get(url);
        IndexPage indexPage = new IndexPage();
        floorPlannerPage= new FloorPlannerPage(driver);
        designerPage = new DesignerPage(driver);
        indexPage.clickSkipToScene();
        floorPlannerUrl=  driver.getCurrentUrl();
    }

    @Test
    public void generating2DDImanges() throws InterruptedException {

         driver.get(floorPlannerUrl);
         floorPlannerPage.clickOnRooms();
        Thread.sleep(5000); //wait to load  room fully
        floorPlannerPage.selectAnyRoomsIfPresent(ROOM_BEDROOM);
        String selectedRoomText = floorPlannerPage.getSelectedRoomFromCartLocation();
        if (selectedRoomText.contains(ROOM_BEDROOM)) {
            floorPlannerPage.clickTo3d();
        }
        Thread.sleep(5000);
        if (designerPage.checkPlacementStatusAvailability()) {
            designerPage.clickGenerate2DImage();
        }
        Thread.sleep(5000);
        designerPage.check2DGenerationMessage();
        driver.get("https://2d-drawing-dev-4.homelane.com/6cda4814-ff8a-44e7-8ff0-f80ce3f595a1/8a23420ad13cd8082b3b57720eb5149f");
        Thread.sleep(5000);
        JavascriptExecutor js = (JavascriptExecutor) driver;
        js.executeScript("window.disableReview = true;");
        designerPage.clickExportButton();
        designerPage.clickSkipAndContinueButton();
        Thread.sleep(5000);
    }

}


