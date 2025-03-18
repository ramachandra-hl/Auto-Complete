package services;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import payloadHelper.DesignerFeedBackPayloadHelper;

import static configurator.ApiService.*;
import static utility.PropertiesReader.*;

public class DesignerFeedBackService {
    private static final Logger log = LoggerFactory.getLogger(DesignerFeedBackService.class);
    DesignerFeedBackPayloadHelper designerFeedBackPayloadHelper = new DesignerFeedBackPayloadHelper();

    public void updateFeedBackSet1(String userId, String dpId) {
        log.info("Updating Feedback Set 1 for userId: {}, dpId: {}", userId, dpId);
        String payload = designerFeedBackPayloadHelper.getFeedbackPayloadSet1(userId, dpId);
        Response response = invokePostRequest(roasterBaseUrl + "/apis/feedback/set_feedback", payload);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
    }

    public void updateFeedBackSet2(String userId, String dpId) {
        log.info("Updating Feedback Set 2 for userId: {}, dpId: {}", userId, dpId);
        String payload = designerFeedBackPayloadHelper.getFeedbackPayloadSet2(userId, dpId);
        Response response = invokePostRequest(roasterBaseUrl + "/apis/feedback/set_feedback", payload);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
    }

    public void updateFeedBackSet3(String userId, String dpId) {
        log.info("Updating Feedback Set 3 for userId: {}, dpId: {}", userId, dpId);
        String payload = designerFeedBackPayloadHelper.getFeedbackPayloadSet3(userId, dpId);
        Response response = invokePostRequest(roasterBaseUrl + "/apis/feedback/set_feedback", payload);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
    }

    public void updateFeedbackStatus(String userId, String dpId) {
        log.info("Checking Feedback Status for userId: {}, dpId: {}", userId, dpId);
        String payload = designerFeedBackPayloadHelper.getFeedbackStatusPayload(userId, dpId);
        Response response = invokePostRequest(roasterBaseUrl + "/apis/feedback/is_scvm_feedback_done", payload);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
    }

    public void updateDesignerFeedBack(String userId,String dpId){
        DesignerFeedBackService designerFeedBackService = new DesignerFeedBackService();
        designerFeedBackService.updateFeedBackSet1(userId,dpId);
        designerFeedBackService.updateFeedBackSet2(userId,dpId);
        designerFeedBackService.updateFeedBackSet3(userId,dpId);
        designerFeedBackService.updateFeedbackStatus(userId,dpId);
    }
}
