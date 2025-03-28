package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.Map;

import static configurator.ApiService.invokeGetRequest;
import static configurator.ApiService.invokePostRequest;
import static utils.PropertiesReader.baseURl;

public class ScBackendService {
    private static final Logger logger = LogManager.getLogger(ScBackendService.class);


    public void endMeeting(String projectId, Map<String,String> token){
        Response response =  invokePostRequest(baseURl+"/api/v1.0/project/" + projectId +"/meeting",token);
        Assert.assertEquals(200, response.getStatusCode(), response.asPrettyString());
        logger.info("Meeting Ended Successfully");
    }

    public void getPrice(String projectId){
        Response response = invokeGetRequest(baseURl +"/price/"+projectId);
        Assert.assertEquals(200,response.getStatusCode(),response.asPrettyString());
        System.out.println(response.asPrettyString());
    }
}
