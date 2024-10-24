package services;

import io.restassured.response.Response;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.invokeGetRequest;
import static configurator.ApiService.invokePostRequest;
import static utility.PropertiesReader.orderProfileType;
import static utility.PropertiesReader.priceVersion;
import static utility.PropertiesReader.synapseUrl;


public class SynapseService {

    public static Response getMaterialColor(String materialType, String cityId, String materialId) {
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
        return response;
    }


    public static Response getInternalsQuery(String moduleId, String dimension, String applicableSection, String categoryId, String subcategoryId) {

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
        System.out.println(payload);
        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        Response response = invokePostRequest(synapseUrl+ "/graphql", payload);
        System.out.println(response.getStatusCode());

        return  response;
    }

    public static Response getAccDetails(String internalId, String categoryId, String subcategoryId, String width, String depth, String height) {
        // Build the complete URL
        String url = synapseUrl + "/wardrobe/internal/" + internalId +
                "/category/" + categoryId +
                "/subcategory/" + subcategoryId +
                "/accessories/" + width +
                "/" + depth +
                "/" + height +
                "?orderProfileType="+orderProfileType;

        // Invoke the GET request
        return invokeGetRequest(url);
    }

    public boolean checkModuleDimension(String moduleId, String width, String depth, String height){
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
        return false;
    }

  public static Response getAllShutters(String categoryId, String subCategoryId, String moduleId){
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
        return response;
  }
}
