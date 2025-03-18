package test;

import configurator.TestConfig;
import org.testng.annotations.Test;
import services.DesignerFeedBackService;
import services.RoasterService;

import static utility.PropertiesReader.dp_email;

public class AddingModuleAndPublishingQuoteTest extends TestConfig {

    @Test
    public void executeModuleAdditionAndQuotePublishing() {
        // Logging customer and project details
        System.out.println("Customer ID: " + customerId);
        System.out.println("Project ID: " + projectID);

        // Initialize required service classes
        RoasterService roasterService = new RoasterService();
        DesignerFeedBackService designerFeedBackService = new DesignerFeedBackService();

        // Update designer feedback
        designerFeedBackService.updateDesignerFeedBack(userId, dp_email);

        // End the meeting
        moduleService.endMeeting(projectID, token);

        // Send first meeting email
        roasterService.sendFirstMeetingEmail(customerId);

        // Create a new version of the quote
        roasterService.sendCreateVersionRequest(projectID, token);
    }
}
