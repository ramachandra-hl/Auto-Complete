package services;

import io.restassured.response.Response;
import org.testng.Assert;
import org.testng.annotations.Test;
import utility.PropertiesReader;

import java.util.HashMap;

import static configurator.ApiService.invokeGetRequest;
import static configurator.ApiService.invokePostRequestFormDataAsUrlencoded;

public class NucleausService {

    public Response getModuleDetailsFromNucleus(String moduleId) {

        HashMap<String, String> headerData = new HashMap<>();
        headerData.put("Authorization", "Bearer " + getNuclusAuthToken());
        Response response = invokeGetRequest(PropertiesReader.nucleusUrl + "/Nucleus/Modules/" + moduleId, headerData);
        Assert.assertEquals(response.statusCode(), 200);
        return response;
    }

    public String getNuclusAuthToken() {
        HashMap<String, Object> formParams = new HashMap<>();
        formParams.put("grant_type", "password");
        formParams.put("username", "spacecraft");
        formParams.put("password", "hlspace");
        Response response = invokePostRequestFormDataAsUrlencoded(PropertiesReader.nucleusUrl + "/token", formParams);
        Assert.assertEquals(response.statusCode(), 200);
        return response.jsonPath().getString("access_token");
    }

    @Test
    public void dd(){
        Response res = getModuleDetailsFromNucleus("10197");
        System.out.println(res.asPrettyString());
    }

}
