package test.UI_Interaction;

import configurator.UIBaseClass;
import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.support.ui.WebDriverWait;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import pageObject.DesignerPage;
import pageObject.FloorPlannerPage;
import pageObject.IndexPage;
import static pageObject.UIUtilities.*;
import services.UrlService;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static utility.PropertiesReader.projectID;
import static utility.PropertiesReader.TwoddRequired;

public class InitializeSpaceCraft extends UIBaseClass {
    public String floorPlannerUrl;
    FloorPlannerPage floorPlannerPage;
    DesignerPage designerPage;
    private static final Logger logger = LoggerFactory.getLogger(InitializeSpaceCraft.class);

    @BeforeClass
    public void intializeScPro() throws InterruptedException {
        if (TwoddRequired.equals("false")) {
            logger.info("2D image generation is not required. Skipping the test.");
            return;
        }
        logger.info("Initializing SpaceCraft application...");

        String url = new UrlService().getUrlSpaceCraft();
        logger.info("Navigating to SpaceCraft URL: {}", url);

        driver.get(url);
        IndexPage indexPage = new IndexPage();
        floorPlannerPage = new FloorPlannerPage(driver);
        designerPage = new DesignerPage(driver);
        Thread.sleep(5000);
        indexPage.clickSkipToScene();
         waitForPageToLoad(driver, 30);
        floorPlannerUrl = driver.getCurrentUrl();

        logger.info("Successfully navigated to floor planner URL: {}", floorPlannerUrl);
    }

        @Test
        public void generating2DDImages () throws InterruptedException, IOException {
        if (TwoddRequired.equals("false")) {
           // logger.info("2D image generation is not required. Skipping the test.");
            return;
        }
        logger.info("Starting 2D image generation process...");

        driver.get(floorPlannerUrl);

        // Prepare the output file
        String outputFilePath = "2DImageLinks.txt";
        Files.deleteIfExists(Paths.get(outputFilePath)); // Delete file if it exists
        Files.createFile(Paths.get(outputFilePath));    // Create a new empty file

        List<Map<String, String>> roomsData = floorPlannerPage.getRoomDetails();

        if (roomsData == null || roomsData.isEmpty()) {
            logger.warn("No room data available to process.");
            return;
        }

        logger.info("Found {} rooms to process.", roomsData.size());

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(outputFilePath, true))) {
            for (Map<String, String> data : roomsData) {
                logger.info("Processing room: {}", data.get("name"));

                floorPlannerPage.clickOnRooms();
                logger.info("Clicked on rooms tab.");
                Thread.sleep(5000);
                floorPlannerPage.selectAnyRoomsIfPresent(data.get("name"));
                String selectedRoomText = floorPlannerPage.getSelectedRoomFromCartLocation();

                if (selectedRoomText.contains(data.get("name"))) {
                    logger.info("Room '{}' selected successfully. Clicking 3D view.", data.get("name"));
                    floorPlannerPage.clickTo3d();
                }
                Thread.sleep(5000);

                designerPage.clickOnActions();
                Thread.sleep(2000);
                designerPage.clickGenerate2DImage();
                logger.info("Clicked 'Generate 2D Image' button.");
                Thread.sleep(5000);
                designerPage.check2DGenerationMessage();
                logger.info("Checked for 2D generation message.");

                // Generate the 2D drawing URL
                String drawingUrl = "https://2d-drawing-dev-4.homelane.com/" + projectID + "/" + data.get("id");
                logger.info("Generated 2D drawing URL: {}", drawingUrl);

                // Write the room name and URL to the file
                writer.write(data.get("name") + " : " + drawingUrl);
                writer.newLine();

                driver.get(drawingUrl);
                logger.info("Navigating to 2D drawing URL: {}", drawingUrl);
                Thread.sleep(10000);

                JavascriptExecutor js = (JavascriptExecutor) driver;
                js.executeScript("window.disableReview = true;");
                logger.info("Executed JavaScript to disable review.");

                Thread.sleep(10000);

                designerPage.clickExportButton();
                logger.info("Clicked 'Export' button.");

                designerPage.clickSkipAndContinueButton();
                logger.info("Clicked 'Skip and Continue' button.");

                // Handle new tab
                Set<String> windowHandlesBefore = driver.getWindowHandles();

                WebDriverWait wait = new WebDriverWait(driver, Duration.ofSeconds(300)); // 300 seconds wait
                wait.until(driver -> driver.getWindowHandles().size() > windowHandlesBefore.size());

                Set<String> windowHandles = driver.getWindowHandles();
                String[] handles = windowHandles.toArray(new String[0]);
                driver.switchTo().window(handles[1]);
                Thread.sleep(2000);
                driver.close();
                driver.switchTo().window(handles[0]);

                driver.get("https://spacecraft-dev-4.homelane.com/v/floorplanner/" + projectID);
                logger.info("Navigating back to floorplanner: https://spacecraft-dev-4.homelane.com/v/floorplanner/{}", projectID);
                Thread.sleep(10000);
            }
        }

        logger.info("2D image generation process completed.");
    }
}
