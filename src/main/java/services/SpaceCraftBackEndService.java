package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;

import java.util.HashMap;
import java.util.Map;

import static configurator.ApiService.invokeGetRequest;
import static configurator.ApiService.invokePostRequest;
import static utility.PropertiesReader.baseURl;

public class SpaceCraftBackEndService {
    private static final Logger logger = LogManager.getLogger(SpaceCraftBackEndService.class);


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

    public Map<String, Object> getCustomerDetailsViaProjectId(String projectId, Map<String,String> token){
        Response response = invokeGetRequest(baseURl+"/api/v1.0/project/"+projectId, token);
        Map<String, Object> retrunData = new HashMap<>();
        retrunData.putAll(response.jsonPath().getMap("customer"));
        retrunData.putAll(response.jsonPath().getMap("dp"));
    return retrunData ;
    }
}
