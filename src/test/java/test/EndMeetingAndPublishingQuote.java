package test;


import configurator.TestConfig;
import org.testng.annotations.Test;
import services.DesignerFeedBackService;
import services.RoasterService;

import java.util.Map;


public class EndMeetingAndPublishingQuote extends TestConfig {

    @Test
    public void EndMeetingAndPublishingQuote() throws InterruptedException {
        Thread.sleep(12000);
        Map<String, Object> customerDetails  =spaceCraftBackEndService.getCustomerDetailsViaProjectId(projectID, token);

        String userId = (String) customerDetails.get("userId");
        String dp_email = (String) customerDetails.get("email");
        String customerId = (String) customerDetails.get("customerId");
        RoasterService roasterService = new RoasterService();
        DesignerFeedBackService designerFeedBackService = new DesignerFeedBackService();
        // Update designer feedback
        designerFeedBackService.updateDesignerFeedBack(userId, dp_email);
        // End the meeting
        spaceCraftBackEndService.endMeeting(projectID, token);
        // Send first meeting email
        roasterService.sendFirstMeetingEmail(customerId);

        // Create a new version of the quote
        spaceCraftBackEndService.getPrice(projectID);
        roasterService.sendCreateVersionRequest(projectID, token);
    }
}
