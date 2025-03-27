package services;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import payloadHelper.SynapsePayloadHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.*;
import static utils.PropertiesReader.*;

public class SynapseService {
    private static final Logger log = LoggerFactory.getLogger(SynapseService.class);
    SynapsePayloadHelper synapsePayloadHelper = new SynapsePayloadHelper();
    /**
     * Fetches material color details for a given material type, city, and material ID.
     *
     * @param materialType The type of the material.
     * @param materialId The ID of the material.
     * @return The response from the GraphQL API with the material color details.
     */
    public  Response getMaterialColor(String materialType, String materialId) {
     log.info("Fetching material color for materialType: {}, cityId: {}, materialId: {}", materialType, cityId, materialId);
        // Send the POST request to fetch the material color data
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getMaterialColorPayload(materialType,materialId));
        if (response.getStatusCode()!=200) {
            log.info("Received response for material color: Status code {}", response.getStatusCode());
        }
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    /**
     * Fetches internal details based on module, dimension, section, category, and subcategory.
     *
     * @param moduleId The ID of the module.
     * @param dimension The dimension of the internal.
     * @param applicableSection The section where the internal is applicable.
     * @param categoryId The ID of the category.
     * @param subcategoryId The ID of the subcategory.
     * @return The response containing internal details from the GraphQL API.
     */
    public  Response getInternalsQuery(String moduleId, String dimension, String applicableSection, String categoryId, String subcategoryId) {
        log.info("Fetching internals query for moduleId: {}, dimension: {}, applicableSection: {}, categoryId: {}, subcategoryId: {}",
                moduleId, dimension, applicableSection, categoryId, subcategoryId);

        // Make the POST request to fetch internal data
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getInternalsQueryPayload(moduleId,dimension,applicableSection,categoryId,subcategoryId));
        log.info("Received response for internals query: Status code {}", response.getStatusCode());
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    /**
     * Fetches accessory details based on internal ID, category, subcategory, and dimensions.
     *
     * @param internalId The ID of the internal component.
     * @param categoryId The ID of the category.
     * @param subcategoryId The ID of the subcategory.
     * @param width The width of the accessory.
     * @param depth The depth of the accessory.
     * @param height The height of the accessory.
     * @return The response containing accessory details.
     */
    public  Response getAccDetails(String internalId, String categoryId, String subcategoryId, String width, String depth, String height) {
        log.info("Fetching accessory details for internalId: {}, categoryId: {}, subcategoryId: {}, dimensions: {}/{}/{}",
                internalId, categoryId, subcategoryId, width, depth, height);

        // Build the URL with dynamic parameters
        String url = synapseUrl + "/wardrobe/internal/" + internalId +
                "/category/" + categoryId +
                "/subcategory/" + subcategoryId +
                "/accessories/" + width +
                "/" + depth +
                "/" + height +
                "?orderProfileType=" + orderProfileType;

        // Send a GET request for accessory details
        Response response = invokeGetRequest(url);
        log.info("Received response for accessory details: Status code {}", response.getStatusCode());
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    /**
     * Checks if the module has a dimension that matches the given width, depth, and height.
     *
     * @param moduleId The ID of the module.
     * @param width The width to check.
     * @param depth The depth to check.
     * @param height The height to check.
     * @return true if the dimension exists, false otherwise.
     */
    public boolean checkModuleDimension(String moduleId, String width, String depth, String height) {
        log.info("Checking module dimensions for moduleId: {}", moduleId);
        // Make a GET request to retrieve the dimensions for the module
        Response res = invokeGetRequest(synapseUrl + "/modules/" + moduleId + "/dimensions");
        List<Map<String, Object>> dimensions = res.jsonPath().getList("data");

        // Iterate through the list of dimensions to find a match
        for (Map<String, Object> dimension : dimensions) {
            String dimWidth = dimension.get("width").toString();
            String dimDepth = dimension.get("depth").toString();
            String dimHeight = dimension.get("height").toString();

            // Compare the provided dimensions with the module's dimensions
            if (dimWidth.equals(width) && dimDepth.equals(depth) && dimHeight.equals(height)) {
                return true;
            }
        }
        log.warn("No matching dimensions found for moduleId: {}", moduleId);
        return false;
    }

    /**
     * Fetches the minimum dimensions (width, depth, and height) for a module.
     *
     * @param moduleId The ID of the module.
     * @return A map containing the minimum dimensions (width, depth, height).
     */
    public Map<String, String> getModuleDimension(String moduleId) {
        log.info("Fetching module dimensions for moduleId: {}", moduleId);
        Response res = invokeGetRequest(synapseUrl + "/modules/" + moduleId);
       String midWidth;
       int minWidth = Integer.parseInt(res.jsonPath().getString("minWidth"));
        String maxDepth = res.jsonPath().getString("maxDepth");
        String maxHeight = res.jsonPath().getString("maxHeight");
        int maxWidth = Integer.parseInt(res.jsonPath().getString("maxWidth"));
        int nsWidthStep = Integer.parseInt(res.jsonPath().getString("nsWidthStep"));
        if (nsWidthStep!=0){
            midWidth =String.valueOf ((maxWidth+minWidth)/2);
        }else {
            int reminder = ((maxWidth+minWidth)%2);
            if (reminder==0){
                midWidth =String.valueOf ((maxWidth+minWidth)/2);
            }else {
                midWidth =String.valueOf (((maxWidth+minWidth)/2)-reminder);
            }
        }

        // Store dimensions in a map and return
        Map<String, String> dimension = new HashMap<>();
        dimension.put("width", midWidth);
        dimension.put("depth", maxDepth);
        dimension.put("height", maxHeight);
        log.info("Retrieved dimensions for moduleId {}: {}/{}/{}", moduleId, midWidth, maxDepth, maxHeight);
        return dimension;
    }

    /**
     * Fetches all shutters based on category, subcategory, and module ID.
     *
     * @param categoryId The ID of the category.
     * @param subCategoryId The ID of the subcategory.
     * @param moduleId The ID of the module.
     * @return The response containing all shutters from the GraphQL API.
     */
    public  Response getAllShutters(String categoryId, String subCategoryId, String moduleId) {
        log.info("Fetching all shutters for categoryId: {}, subCategoryId: {}, moduleId: {}", categoryId, subCategoryId, moduleId);
        // Send the POST request for shutters
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getAllShuttersPayload(categoryId,subCategoryId,moduleId));
        log.info("Received response for all shutters: Status code {}", response.getStatusCode());
        return response;
    }
    public  Response getZoneData(String roomType, String zoneId, String categoryId, String subCategoryId,Map<String, List<String>> params) {
        log.info("Fetching zone data for roomType: {}, zoneId: {}, categoryId: {}, subCategoryId: {}", roomType, zoneId, categoryId, subCategoryId);


        // Send the POST request for zone data
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getZoneDataPayload(roomType,zoneId,categoryId,subCategoryId,params));
        log.info("Received response for zone data: Status code {}", response.getStatusCode());
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }


    public  Response getZoneData(String roomType, String zoneId, String categoryId, String subCategoryId, String dimension, String moduleId) {
            log.info("Fetching zone data for roomType: {}, zoneId: {}, categoryId: {}, subCategoryId: {}", roomType, zoneId, categoryId, subCategoryId);


        // Send the POST request for zone data
        Response response = invokePostRequest(synapseUrl + "/graphql",  synapsePayloadHelper.getZoneDataPayload(roomType,zoneId,categoryId,subCategoryId,dimension,moduleId));
        log.info("Received response for zone data: Status code {}", response.getStatusCode());
            Assert.assertEquals(200, response.getStatusCode());
            return response;
    }



    /**
     * Fetches multi-part shutter details based on module, dimension, city, category, and subcategory.
     *
     * @param moduleId The ID of the module.
     * @param dimension The dimension for the shutter.
     * @param categoryId The ID of the category.
     * @param subCategoryId The ID of the subcategory.
     * @return The response containing multi-part shutter details.
     */
    public  Response getMultiPartShutter(String moduleId, String dimension,String categoryId, String subCategoryId) {
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.MultiPartShutterPayload(moduleId,dimension,categoryId,subCategoryId));
        System.out.println(response);
        return response;
    }

    public  Response  getShutterFamily(){
        Response response = invokeGetRequest(synapseUrl + "/materials/shutter/families/design");
        // Print the response for debugging
        System.out.println("url : " + synapseUrl + "/graphql");
        return response;
    }

    public  Response checkWoodenSkirtingApplicable(String categoryId, String subCategoryId, String zoneId, String moduleWidth, String skirtingModuleId, String moduleId) {
        String payload = synapsePayloadHelper.woodenSkirtingApplicablePayload( categoryId,  subCategoryId, zoneId, moduleWidth,  skirtingModuleId, moduleId);
        return invokePostRequest(synapseUrl + "/unitEntry/checkWoodenSkirtingApplicable?orderProfileType=" + orderProfileType, payload);
    }


    public Map<String, String> getCategoryDetails(String moduleId) {
        Response response = invokeGetRequest(synapseUrl + "/category/module/" + moduleId);
        Map<String, String> categoryDetails = new HashMap<>();
        Assert.assertEquals(200, response.getStatusCode());

        String categoryId = response.jsonPath().getString("[0].categoryId");
        String categoryName = response.jsonPath().getString("[0].categoryName");
        String subCategoryId = response.jsonPath().getString("[0].subCategoryId");
        String subCategoryName = response.jsonPath().getString("[0].subCategoryName");

        categoryDetails.put("categoryId", categoryId);
        categoryDetails.put("categoryName", categoryName);
        categoryDetails.put("subCategoryId", subCategoryId);
        categoryDetails.put("subCategoryName", subCategoryName);

        List<String> roomTypes = response.jsonPath().getList("[0].roomTypes");

        // Pick the first available room type from the list
        for (String room : roomTypes) {
            String mappedRoomType = ROOM_TYPE_MAPPING.get(room);
            if (mappedRoomType != null) {
                categoryDetails.put("roomType", mappedRoomType);
                break;  // Stop after the first match
            }
        }

        return categoryDetails;
    }

    // Room type mapping stored statically for better performance
    private static final Map<String, String> ROOM_TYPE_MAPPING = new HashMap<>();
    static {
        ROOM_TYPE_MAPPING.put("BEDROOM", "Bedroom");
        ROOM_TYPE_MAPPING.put("BEDROOM_ELEMENTAL", "Deckobedroom");
        ROOM_TYPE_MAPPING.put("LIVINGROOM", "Livingroom");
        ROOM_TYPE_MAPPING.put("LIVINGROOM_ELEMENTAL", "Deckolivingroom");
        ROOM_TYPE_MAPPING.put("KITCHEN", "Kitchen");
        ROOM_TYPE_MAPPING.put("KITCHEN_ELEMENTAL", "Deckokitchen");
        ROOM_TYPE_MAPPING.put("BATHROOM", "Bathroom");
        ROOM_TYPE_MAPPING.put("BATHROOM_ELEMENTAL", "Deckobathroom");
    }


    public Map<String, String> getInternalDetails(String internalModuleId){
        Map<String, String> internalDetails = new HashMap<>();
      Response response = invokeGetRequest(synapseUrl+"/wardrobe/internal/"+internalModuleId);

      Assert.assertEquals(200, response.getStatusCode());
        String width = response.jsonPath().getString("width.min");
        String depth = response.jsonPath().getString("depth.min");
        String height = response.jsonPath().getString("height.min");
        String applicableSections = response.jsonPath().getString("applicableSections");

        // Convert to Double to avoid format exception
        double widthValue = Double.parseDouble(width);
        double depthValue = Double.parseDouble(depth);
        double heightValue = Double.parseDouble(height);

        String sectionDimension = String.format("%.0f X %.0f X %.0f", widthValue, depthValue, heightValue);

        internalDetails.put("sectionDimension", sectionDimension);
      internalDetails.put("applicableSections", applicableSections);
        return internalDetails;
    }

    public Response getZoneCatalog(String roomType, String elementalType){
        Response response = invokePostRequest(synapseUrl+"/graphql",synapsePayloadHelper.getZoneCatalogPayload(roomType, elementalType));
        Assert.assertEquals(200,response.getStatusCode(), response.asPrettyString());
        return response;
    }
}
