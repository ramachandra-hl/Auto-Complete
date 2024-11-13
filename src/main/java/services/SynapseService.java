package services;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.invokeGetRequest;
import static configurator.ApiService.invokePostRequest;
import static io.restassured.RestAssured.given;
import static utility.PropertiesReader.orderProfileType;
import static utility.PropertiesReader.priceVersion;
import static utility.PropertiesReader.synapseUrl;


public class SynapseService {
    private static final Logger log = LoggerFactory.getLogger(SynapseService.class);

    public static Response getMaterialColor(String materialType, String cityId, String materialId) {
        log.info("Fetching material color for materialType: {}, cityId: {}, materialId: {}", materialType, cityId, materialId);
        String query = "{\"operationName\":\"getColourData\","
                + "\"variables\": {"
                + "\"materialType\": \"" + materialType + "\","
                + "\"cityId\": " + cityId + ","
                + "\"materialId\": \"" + materialId + "\","
                + "\"orderProfileType\": \"" + orderProfileType + "\","
                + "\"priceVersion\":\"" + priceVersion + "\""
                + "},"
                + "\"query\": \"query getColourData($materialId: String!, $materialType: String!, $category: String, $subCategory: String, $family: String, $cityId: Int!, $orderProfileType: OrderProfileType!, $priceVersion: Int) {"
                + "getColour(materialId: $materialId, cityId: $cityId, materialType: $materialType, category: $category, subCategory: $subCategory, family: $family, orderProfileType: $orderProfileType, priceVersion: $priceVersion) {"
                + "colourId colourName colourImage assetMaterialId __typename }}"
                + "\"}";

        Response response = invokePostRequest(synapseUrl + "/graphql", query);
        log.info("Received response for material color: Status code {}", response.getStatusCode());
        return response;
    }


    public static Response getInternalsQuery(String moduleId, String dimension, String applicableSection, String categoryId, String subcategoryId) {
        log.info("Fetching internals query for moduleId: {}, dimension: {}, applicableSection: {}, categoryId: {}, subcategoryId: {}",
                moduleId, dimension, applicableSection, categoryId, subcategoryId);
        String payload = "{\"operationName\":\"getInternalsQuery\"," +
                "\"variables\": {" +
                "\"moduleId\": " + moduleId + "," +
                "\"applicableSection\": \"" + applicableSection + "\"," +
                "\"dimension\": \"" + dimension + "\"," +
                "\"categoryId\": " + categoryId + "," +
                "\"subcategoryId\": " + subcategoryId +
                "}," +
                "\"query\": \"query getInternalsQuery($moduleId: Int!, $applicableSection: String!, $dimension: String!, $categoryId: Int!, $subcategoryId: Int!) {" +
                "getInternals(moduleId: $moduleId, applicableSection: $applicableSection, dimension: $dimension, categoryId: $categoryId, subcategoryId: $subcategoryId) {" +
                "internalId internalName internalDescription image brand lifestyle height accessories {" +
                "code name imageUrl minQty maxQty __typename } __typename } }\"}";

        log.debug("Payload for internals query: {}", payload);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        Response response = invokePostRequest(synapseUrl+ "/graphql", payload);
        System.out.println(response.getStatusCode());
        log.info("Received response for internals query: Status code {}", response.getStatusCode());
        return  response;
    }

    public static Response getAccDetails(String internalId, String categoryId, String subcategoryId, String width, String depth, String height) {
        log.info("Fetching accessory details for internalId: {}, categoryId: {}, subcategoryId: {}, dimensions: {}/{}/{}",
                internalId, categoryId, subcategoryId, width, depth, height);

                // Build the complete URL
        String url = synapseUrl + "/wardrobe/internal/" + internalId +
                "/category/" + categoryId +
                "/subcategory/" + subcategoryId +
                "/accessories/" + width +
                "/" + depth +
                "/" + height +
                "?orderProfileType="+orderProfileType;

        // Invoke the GET request
        Response response = invokeGetRequest(url);
        log.info("Received response for accessory details: Status code {}", response.getStatusCode());
        return response;
    }

    public boolean checkModuleDimension(String moduleId, String width, String depth, String height){
        log.info("Checking module dimensions for moduleId: {}", moduleId);
        Response res = invokeGetRequest(synapseUrl+"/modules/"+moduleId+"/dimensions");
        List<Map<String, Object>> dimensions = res.jsonPath().getList("data");
        // Iterate through each dimension map
        for (Map<String, Object> dimension : dimensions) {
            // Retrieve dimensions, converting them to strings as necessary
            String dimWidth = dimension.get("width").toString();
            String dimDepth = dimension.get("depth").toString();
            String dimHeight = dimension.get("height").toString();

            // Compare each dimension with the provided parameters
            if (dimWidth.equals(width) && dimDepth.equals(depth) && dimHeight.equals(height)) {
                return true;
            }
        }
        log.warn("No matching dimensions found for moduleId: {}", moduleId);
        return false;
    }

    public Map<String, String> getModuleDimension(String moduleId){
        log.info("Fetching module dimensions for moduleId: {}", moduleId);
        Response res = invokeGetRequest(synapseUrl+"/modules/"+moduleId);
        String minWidth = res.jsonPath().getString("minWidth");
        String minDepth = res.jsonPath().getString("minDepth");
        String minHeight = res.jsonPath().getString("minHeight");

        Map<String, String> dimension = new HashMap<>();
        dimension.put("width", minWidth);
        dimension.put("depth", minDepth);
        dimension.put("height", minHeight);
        log.info("Retrieved dimensions for moduleId {}: {}/{}/{}", moduleId, minWidth, minDepth, minHeight);
        return dimension;
    }

  public static Response getAllShutters(String categoryId, String subCategoryId, String moduleId){
      log.info("Fetching all shutters for categoryId: {}, subCategoryId: {}, moduleId: {}", categoryId, subCategoryId, moduleId);
      String payload = "{\"operationName\":\"getWardrobeMaterials\"," +
              "\"variables\":{\"cityId\":10001," +
              "\"categoryId\":" + categoryId + "," +
              "\"subCategoryId\":" + subCategoryId + "," +
              "\"moduleId\":" + moduleId + "," +
              "\"finishId\":\"\"," +
              "\"xpDoowupInHL\":true," +
              "\"orderProfileType\":\"" + orderProfileType + "\"," +
              "\"priceVersion\":" + priceVersion +
              "}," +
              "\"query\":\"query getWardrobeMaterials($categoryId: Int!, $subCategoryId: Int!, $moduleId: Int!, $cityId: Int!, $finishId: String, $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!) {\\n  getWardrobeMaterial(categoryId: $categoryId, subCategoryId: $subCategoryId, moduleId: $moduleId, cityId: $cityId, finishId: $finishId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion) {\\n    woodenMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    frameMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    multiPartShutterMaterials {\\n      shutterFinishCode\\n      shutterFinishName\\n      shutterCoreName\\n      shutterCoreCode\\n      minWidth\\n      maxWidth\\n      minHeight\\n      maxHeight\\n      __typename\\n    }\\n    glassMaterials {\\n      type\\n      materialId\\n      isMirror\\n      __typename\\n    }\\n    __typename\\n  }\\n}\\n\"}";

      Response response= invokePostRequest(synapseUrl + "/graphql", payload);
      log.info("Received response for all shutters: Status code {}", response.getStatusCode());
      return response;
  }


    public static Response getMultiPartShutter(String moduleId, String dimension,
                                               String cityId, String categoryId, String subCategoryId) {
        // Create the JSON payload with dynamic values
        System.out.println(moduleId + " "+ dimension+" "+cityId+ " "+categoryId+" "+subCategoryId);
        String payload = "{\"operationName\":\"getMultiPartShutter\"," +
                "\"variables\":{\"moduleId\":\"" + moduleId + "\"," +
                "\"applicableSection\":\"\"," +
                "\"dimension\":\"" + dimension + "\"," +
                "\"cityId\":\"" + cityId + "\"," +
                "\"categoryId\":\"" + categoryId + "\"," +
                "\"subCategoryId\":\"" + subCategoryId + "\"}," +
                "\"query\":\"query getMultiPartShutter($moduleId: Int!, $applicableSection: String!, $dimension: String, $cityId: Int!, $categoryId: Int, $subCategoryId: Int) {\\n  getMultiPartShutter(moduleId: $moduleId, applicableSection: $applicableSection, dimension: $dimension, cityId: $cityId, categoryId: $categoryId, subCategoryId: $subCategoryId) {\\n    shutterId\\n    name\\n    description\\n    modelId\\n    imageUrl\\n    category\\n    __typename\\n  }\\n}\\n\"}";

        // Invoke the POST request
        Response response = invokePostRequest(synapseUrl + "/graphql", payload);
        System.out.println(response);
        return response;
    }




}
