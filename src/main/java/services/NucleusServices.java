package services;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.Assert;
import java.util.HashMap;
import java.util.Map;
import static configurator.ApiService.invokeGetRequest;

public class NucleusServices  {

public static String baseUrl =  "https://nucleus-api-preprod.homelane.com";
public static String getToken(){
    // Define the URL
    String url = baseUrl +"/token";

    Map<String, String> formParams = new HashMap<>();
    formParams.put("grant_type", "password");
    formParams.put("username", "spacecraft");
    formParams.put("password", "hlspace");

    Response response = RestAssured.given()
            .contentType("application/x-www-form-urlencoded")
            .formParams(formParams)
            .post(url);
    Assert.assertEquals(200, response.getStatusCode());
    return response.jsonPath().getString("access_token");
}

public static Response getCabinetByCategories(String category, String subCategory){

    String url = baseUrl +"/Nucleus/Categories/"+category+"/SubCategories/"+subCategory+"/CabinetMaterials";
    System.out.println(url);
    Response res = invokeGetRequest(url, getNucleusToken());
    Assert.assertEquals(200, res.getStatusCode());
    System.out.println(res.asPrettyString());
    return res;
}

public static Map<String, String> getNucleusToken(){
    Map<String, String> token = addingHeader(getToken());
    return token;
}

    public static void getShutterByCategories(String category, String subCategory){
        String url = baseUrl +"/Nucleus/Categories/"+category+"/SubCategories/"+subCategory+"/ShutterMaterials";
        System.out.println(url);
        Response res = invokeGetRequest(url, getNucleusToken());
        System.out.println(res.asPrettyString());
    }

    protected static Map<String, String> addingHeader(String token) {
        HashMap<String, String> headerData = new HashMap<String, String>();
        headerData.put("authorization","Bearer "+ token);
        return headerData;
    }

    public static void main(String[] args) {
         getShutterByCategories("10003", "10077");

//     Response ress =   getCabinetByCategories("10003","10077");
//        List<Map<String, Object> > data = ress.jsonPath().getList("data");
//        for (Map<String, Object> cabinetData : data){
//            if (cabinetData.get("materialID").toString().equals("10002")){
//                System.out.println(cabinetData.get("materialName").toString());
//            }
//        }
//        getMaterialColor("cabinet", "10002");
    }
}
