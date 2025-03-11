package services;

import io.restassured.response.Response;
import org.json.simple.JSONArray;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.invokeGetRequest;
import static configurator.ApiService.invokePostRequest;
import static utility.PropertiesReader.orderProfileType;
import static utility.PropertiesReader.priceVersion;
import static utility.PropertiesReader.synapseUrl;
import static utility.PropertiesReader.cityId;

public class SynapseService {
    private static final Logger log = LoggerFactory.getLogger(SynapseService.class);

    /**
     * Fetches material color details for a given material type, city, and material ID.
     *
     * @param materialType The type of the material.
     * @param materialId The ID of the material.
     * @return The response from the GraphQL API with the material color details.
     */
    public  Response getMaterialColor(String materialType, String materialId) {
     log.info("Fetching material color for materialType: {}, cityId: {}, materialId: {}", materialType, cityId, materialId);
        String query = "{\"operationName\":\"getColourData\","
                + "\"variables\": {"
                + "\"materialType\": \"" + materialType + "\","
                + "\"cityId\": " + cityId + ","
                + "\"materialId\": \"" + materialId + "\","
                + "\"finishId\": \"\","
                + "\"orderProfileType\": \"" + orderProfileType + "\","
                + "\"priceVersion\": \"" + priceVersion + "\","
                + "\"paymentStage\": 0,"
                + "\"projectCreationDate\": " + "1733715255413"
                + "},"
                + "\"query\": \"query getColourData($materialId: String!, $materialType: String!, $category: String, $subCategory: String, $family: String, $cityId: Int!, $orderProfileType: OrderProfileType!, $priceVersion: Int, $finishId: String, $paymentStage: Int, $projectCreationDate: String) {"
                + "getColour(materialId: $materialId, cityId: $cityId, materialType: $materialType, category: $category, subCategory: $subCategory, family: $family, orderProfileType: $orderProfileType, priceVersion: $priceVersion, finishId: $finishId, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate) {"
                + "colourId colourName colourImage assetMaterialId __typename }}"
                + "\"}";


        // Send the POST request to fetch the material color data
        Response response = invokePostRequest(synapseUrl + "/graphql", query);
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
        String payload = "{\"operationName\":\"getInternalsQuery\","
                + "\"variables\": {"
                + "\"moduleId\": " + moduleId + ","
                + "\"applicableSection\": \"" + applicableSection + "\","
                + "\"dimension\": \"" + dimension + "\","
                + "\"categoryId\": " + categoryId + ","
                + "\"subcategoryId\": " + subcategoryId
                + "},"
                + "\"query\": \"query getInternalsQuery($moduleId: Int!, $applicableSection: String!, $dimension: String!, $categoryId: Int!, $subcategoryId: Int!) {"
                + "getInternals(moduleId: $moduleId, applicableSection: $applicableSection, dimension: $dimension, categoryId: $categoryId, subcategoryId: $subcategoryId) {"
                + "internalId internalName internalDescription image brand lifestyle height accessories {"
                + "code name imageUrl minQty maxQty __typename } __typename } }\"}";

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        // Make the POST request to fetch internal data
        Response response = invokePostRequest(synapseUrl + "/graphql", payload);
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
        // Make a GET request to retrieve the module data
        Response res = invokeGetRequest(synapseUrl + "/modules/" + moduleId);
       String midWidth = null;
       String midDepth = null;
       String midHeight=null;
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
        String payload = "{\"operationName\":\"getWardrobeMaterials\","
                + "\"variables\":{\"cityId\":"+cityId+","
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"moduleId\":" + moduleId + ","
                + "\"finishId\":\"\","
                + "\"xpDoowupInHL\":true,"
                + "\"orderProfileType\":\"" + orderProfileType + "\","
                + "\"priceVersion\":" + priceVersion
                + "},"
                + "\"query\":\"query getWardrobeMaterials($categoryId: Int!, $subCategoryId: Int!, $moduleId: Int!, $cityId: Int!, $finishId: String, $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!) {\\n  getWardrobeMaterial(categoryId: $categoryId, subCategoryId: $subCategoryId, moduleId: $moduleId, cityId: $cityId, finishId: $finishId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion) {\\n    woodenMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    frameMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    multiPartShutterMaterials {\\n      shutterFinishCode\\n      shutterFinishName\\n      shutterCoreName\\n      shutterCoreCode\\n      minWidth\\n      maxWidth\\n      minHeight\\n      maxHeight\\n      __typename\\n    }\\n    glassMaterials {\\n      type\\n      materialId\\n      isMirror\\n      __typename\\n    }\\n    __typename\\n  }\\n}\\n\"}";

        // Send the POST request for shutters
        Response response = invokePostRequest(synapseUrl + "/graphql", payload);
        log.info("Received response for all shutters: Status code {}", response.getStatusCode());
        return response;
    }
    public  Response getZoneData(String roomType, String zoneId, String categoryId, String subCategoryId,Map<String, List<String>> params) {
        log.info("Fetching zone data for roomType: {}, zoneId: {}, categoryId: {}, subCategoryId: {}", roomType, zoneId, categoryId, subCategoryId);

        // Constructing the moduleIds payload dynamically using the passed parameters
        List<String> moduleIds = params.get("moduleIds");
        List<String> dimensions = params.get("dimensions");

        String moduleIdsPayload = "[";
        for (int i = 0; i < moduleIds.size(); i++) {
            if (i > 0) {
                moduleIdsPayload += ", "; // Add a comma between items
            }
            moduleIdsPayload += "{\"moduleId\":\"" + moduleIds.get(i) +
                    "\",\"dimension\":\"" + dimensions.get(i) + "\",\"selectedShutterDesign\":\"\"}";
        }
        moduleIdsPayload += "]";
        // Constructing the final payload dynamically
        String payload = "{\"query\":\"query getZoneDataQuery($roomType: String!, $zoneId: String!, $categoryId: String!, $subCategoryId: String!, $completeData: Boolean!, $cityId: Int!, $profileType: ProfileType!, $moduleIds: [ModuleWithDimension], $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!, $paymentStage: Int, $projectCreationDate: String, $isElemental: Boolean) {\\n  getZoneData(roomType: $roomType, zoneId: $zoneId, subCategoryId: $subCategoryId, categoryId: $categoryId, completeData: $completeData, moduleIds: $moduleIds, profileType: $profileType, cityId: $cityId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate, isElemental: $isElemental) {\\n    name\\n    imageUrl\\n    editable\\n    zoneId\\n    categoryId\\n    counterType\\n    graphqlModules {\\n      hingeMotion\\n      tcMotion\\n      hasCounterTop\\n      allowNSWidth\\n      allowNSDepth\\n      allowNSHeight\\n      nsWidthStep\\n      nsDepthStep\\n      nsHeightStep\\n      maxDepth\\n      maxHeight\\n      maxWidth\\n      minDepth\\n      minHeight\\n      minWidth\\n      hasMirror\\n      hasSkirting\\n      shutterOnly\\n      cabinetOnly\\n      nucleusModuleId\\n      wardrobeType\\n      assetModuleId\\n      applicableSections\\n      modelId\\n      moduleImage\\n      moduleName\\n      moduleDimension {\\n        dimensionId\\n        dimensionName\\n        width\\n        depth\\n        height\\n        __typename\\n      }\\n      partType\\n      accessoryCapMin\\n      accessoryCapMax\\n      cabinetAccesoryCap\\n      cabinetAccessories {\\n        minQty\\n        maxQty\\n        addOns {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        code\\n        cutleries {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        isEnabled\\n        name\\n        price\\n        imageUrl\\n        htcMotion\\n        htcMake\\n        __typename\\n      }\\n      shuttersWithAccessories {\\n        shutterId\\n        jaali\\n        shutterType\\n        name\\n        hasGlass\\n        hasAluminium\\n        allowMirror\\n        handlePositions {\\n          positionId\\n          desc\\n          location\\n          xOffset\\n          yOffset\\n          zOffset\\n          rotationFromXY\\n          rotationInXY\\n          forBase\\n          forWall\\n          forTall\\n          __typename\\n        }\\n        accessories {\\n          minQty\\n          maxQty\\n          addOns {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          code\\n          cutleries {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          isEnabled\\n          name\\n          price\\n          imageUrl\\n          htcMotion\\n          htcMake\\n          __typename\\n        }\\n        familyNotApplicable\\n        shutterHeight\\n        shutterWidth\\n        widthFormula\\n        heightFormula\\n        allowTopExt\\n        maxTopExt\\n        allowSideExt\\n        maxSideExt\\n        allow2SideExt\\n        __typename\\n      }\\n      graphqlShutters {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        shutterCategory\\n        orderProfileTypes\\n        __typename\\n      }\\n      graphqlCarcasses {\\n        carcassCode\\n        carcassName\\n        __typename\\n      }\\n      graphqlGlassPanels {\\n        isGlass\\n        epId\\n        panelGroup\\n        panelName\\n        __typename\\n      }\\n      graphqlExposedPanels {\\n        epId\\n        panelName\\n        panelType\\n        meshId\\n        isSkirting\\n        useShutterFinish\\n        hasMirror\\n        allowExposed\\n        panelGroup\\n        __typename\\n      }\\n      jaaliTypes {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        __typename\\n      }\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    group25Materials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupOSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupBSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    __typename\\n  }\\n}\","
                + "\"variables\":{"
                + "\"cityId\":"+cityId+","
                + "\"roomType\":\"" + roomType + "\","
                + "\"zoneId\":\"" + zoneId + "\","
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"moduleIds\":" + moduleIdsPayload + ","
                + "\"completeData\":true,"
                + "\"profileType\":\"REGULAR\","
                + "\"xpDoowupInHL\":true,"
                + "\"orderProfileType\":\""+orderProfileType+"\","
                + "\"priceVersion\":\""+priceVersion+"\","
                + "\"paymentStage\":0,"
                + "\"projectCreationDate\":\"1733807311996\","
                + "\"isElemental\":false"
                + "}}";
        System.out.println("payload : "+ payload);
        // Send the POST request for zone data
        Response response = invokePostRequest(synapseUrl + "/graphql", payload);
        log.info("Received response for zone data: Status code {}", response.getStatusCode());
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }


    public  Response getZoneData(String roomType, String zoneId, String categoryId, String subCategoryId, String dimension, String moduleId) {
            log.info("Fetching zone data for roomType: {}, zoneId: {}, categoryId: {}, subCategoryId: {}", roomType, zoneId, categoryId, subCategoryId);

            // Constructing the moduleIds payload dynamically using the passed parameters
            String moduleIdsPayload = "[{\"moduleId\":\"" + moduleId + "\",\"dimension\":\"" + dimension + "\",\"selectedShutterDesign\":\"\"}]";

            // Constructing the final payload dynamically
            String payload = "{\"query\":\"query getZoneDataQuery($roomType: String!, $zoneId: String!, $categoryId: String!, $subCategoryId: String!, $completeData: Boolean!, $cityId: Int!, $profileType: ProfileType!, $moduleIds: [ModuleWithDimension], $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!, $paymentStage: Int, $projectCreationDate: String, $isElemental: Boolean) {\\n  getZoneData(roomType: $roomType, zoneId: $zoneId, subCategoryId: $subCategoryId, categoryId: $categoryId, completeData: $completeData, moduleIds: $moduleIds, profileType: $profileType, cityId: $cityId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate, isElemental: $isElemental) {\\n    name\\n    imageUrl\\n    editable\\n    zoneId\\n    categoryId\\n    counterType\\n    graphqlModules {\\n      hingeMotion\\n      tcMotion\\n      hasCounterTop\\n      allowNSWidth\\n      allowNSDepth\\n      allowNSHeight\\n      nsWidthStep\\n      nsDepthStep\\n      nsHeightStep\\n      maxDepth\\n      maxHeight\\n      maxWidth\\n      minDepth\\n      minHeight\\n      minWidth\\n      hasMirror\\n      hasSkirting\\n      shutterOnly\\n      cabinetOnly\\n      nucleusModuleId\\n      wardrobeType\\n      assetModuleId\\n      applicableSections\\n      modelId\\n      moduleImage\\n      moduleName\\n      moduleDimension {\\n        dimensionId\\n        dimensionName\\n        width\\n        depth\\n        height\\n        __typename\\n      }\\n      partType\\n      accessoryCapMin\\n      accessoryCapMax\\n      cabinetAccesoryCap\\n      cabinetAccessories {\\n        minQty\\n        maxQty\\n        addOns {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        code\\n        cutleries {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        isEnabled\\n        name\\n        price\\n        imageUrl\\n        htcMotion\\n        htcMake\\n        __typename\\n      }\\n      shuttersWithAccessories {\\n        shutterId\\n        jaali\\n        shutterType\\n        name\\n        hasGlass\\n        hasAluminium\\n        allowMirror\\n        handlePositions {\\n          positionId\\n          desc\\n          location\\n          xOffset\\n          yOffset\\n          zOffset\\n          rotationFromXY\\n          rotationInXY\\n          forBase\\n          forWall\\n          forTall\\n          __typename\\n        }\\n        accessories {\\n          minQty\\n          maxQty\\n          addOns {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          code\\n          cutleries {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          isEnabled\\n          name\\n          price\\n          imageUrl\\n          htcMotion\\n          htcMake\\n          __typename\\n        }\\n        familyNotApplicable\\n        shutterHeight\\n        shutterWidth\\n        widthFormula\\n        heightFormula\\n        allowTopExt\\n        maxTopExt\\n        allowSideExt\\n        maxSideExt\\n        allow2SideExt\\n        __typename\\n      }\\n      graphqlShutters {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        shutterCategory\\n        orderProfileTypes\\n        __typename\\n      }\\n      graphqlCarcasses {\\n        carcassCode\\n        carcassName\\n        __typename\\n      }\\n      graphqlGlassPanels {\\n        isGlass\\n        epId\\n        panelGroup\\n        panelName\\n        __typename\\n      }\\n      graphqlExposedPanels {\\n        epId\\n        panelName\\n        panelType\\n        meshId\\n        isSkirting\\n        useShutterFinish\\n        hasMirror\\n        allowExposed\\n        panelGroup\\n        __typename\\n      }\\n      jaaliTypes {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        __typename\\n      }\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    group25Materials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupOSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupBSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    __typename\\n  }\\n}\","
                    + "\"variables\":{"
                    + "\"cityId\":"+cityId+","
                    + "\"roomType\":\"" + roomType + "\","
                    + "\"zoneId\":\"" + zoneId + "\","
                    + "\"categoryId\":" + categoryId + ","
                    + "\"subCategoryId\":" + subCategoryId + ","
                    + "\"moduleIds\":" + moduleIdsPayload + ","
                    + "\"completeData\":true,"
                    + "\"profileType\":\"REGULAR\","
                    + "\"xpDoowupInHL\":true,"
                    + "\"orderProfileType\":\""+orderProfileType+"\","
                    + "\"priceVersion\":\""+priceVersion+"\","
                    + "\"paymentStage\":0,"
                    + "\"projectCreationDate\":\"1733807311996\","
                    + "\"isElemental\":false"
                    + "}}";
            System.out.println("payload : "+ payload);
        // Send the POST request for zone data
        Response response = invokePostRequest(synapseUrl + "/graphql", payload);
        log.info("Received response for zone data: Status code {}", response.getStatusCode());
            Assert.assertEquals(200, response.getStatusCode());
            return response;
    }



    /**
     * Fetches multi-part shutter details based on module, dimension, city, category, and subcategory.
     *
     * @param moduleId The ID of the module.
     * @param dimension The dimension for the shutter.
     * @param cityId The ID of the city.
     * @param categoryId The ID of the category.
     * @param subCategoryId The ID of the subcategory.
     * @return The response containing multi-part shutter details.
     */
    public  Response getMultiPartShutter(String moduleId, String dimension,
                                               String cityId, String categoryId, String subCategoryId) {
        // Log the parameters for debugging
        System.out.println(moduleId + " " + dimension + " " + cityId + " " + categoryId + " " + subCategoryId);
        String payload = "{\"operationName\":\"getMultiPartShutter\","
                + "\"variables\":{\"moduleId\":\"" + moduleId + "\","
                + "\"applicableSection\":\"\","
                + "\"dimension\":\"" + dimension + "\","
                + "\"cityId\":\"" + cityId + "\","
                + "\"categoryId\":\"" + categoryId + "\","
                + "\"subCategoryId\":\"" + subCategoryId + "\"},"
                + "\"query\":\"query getMultiPartShutter($moduleId: Int!, $applicableSection: String!, $dimension: String, $cityId: Int!, $categoryId: Int, $subCategoryId: Int) {\\n  getMultiPartShutter(moduleId: $moduleId, applicableSection: $applicableSection, dimension: $dimension, cityId: $cityId, categoryId: $categoryId, subCategoryId: $subCategoryId) {\\n    shutterId\\n    name\\n    description\\n    modelId\\n    imageUrl\\n    category\\n    __typename\\n  }\\n}\\n\"}";

        System.out.println(payload);
        // Make the POST request for multi-part shutter data
        Response response = invokePostRequest(synapseUrl + "/graphql", payload);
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
        String payload = "{"
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"zoneCode\":\"" + zoneId + "\","
                + "\"modulesWithWidth\":[{\"moduleId\":\"" + moduleId + "\",\"width\":\"" + moduleWidth + "\"}],"
                + "\"skirtingModuleId\":\"" + skirtingModuleId + "\""
                + "}";
        Response response = invokePostRequest(synapseUrl + "/unitEntry/checkWoodenSkirtingApplicable?orderProfileType=" + orderProfileType, payload);
        return response;
    }


    public   Map<String, String> getCategoryDetails(String moduleId){
      Response response = invokeGetRequest(synapseUrl+"/category/module/"+moduleId);
      Map<String, String> categoryDetails =  new HashMap<>();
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
        String roomType = null;
        for (String room : roomTypes){
            if (room.equalsIgnoreCase("LIVINGROOM_ELEMENTAL")){
              roomType = "DeckoLivingRoom";
            }
          else if (room.equalsIgnoreCase("LIVINGROOM") ){
                roomType = "Livingroom";
            }
        }
        if (roomType != null){
            categoryDetails.put("roomType", roomType);
        }else{
            categoryDetails.put("roomType", roomTypes.get(0).toLowerCase());
        }
        return categoryDetails;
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
}
