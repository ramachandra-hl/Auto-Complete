package test;

import configurator.TestConfig;
import org.testng.annotations.Test;
import services.DesignerFeedBackService;
import services.RoasterService;

import java.util.Map;


public class EndMeetingAndPublishingQuote extends TestConfig {
    DesignerFeedBackService designerFeedBackService = new DesignerFeedBackService();
    RoasterService roasterService = new RoasterService();

    @Test
    public void meetingEndAndPublishingQuote() throws InterruptedException {

        Thread.sleep(5000);
        System.out.println(projectID);

        designerFeedBackService.updateDesignerFeedBack(userId, dpEmail);
        scBackendService.endMeeting(projectID, token);
        roasterService.sendFirstMeetingEmail(customerId);
        scBackendService.getPrice(projectID);
        roasterService.sendCreateVersionRequest(projectID, token);

    }
}
