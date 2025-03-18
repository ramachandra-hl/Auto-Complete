package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import payloadHelper.ModuleServicePayloadHelper;
import utility.UpdateJsons;

import java.io.IOException;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.*;
import static utility.PropertiesReader.baseURl;

public class ModuleService {
    private static final Logger logger = LogManager.getLogger(ModuleService.class);
    UpdateJsons updateJsons = new UpdateJsons();
    ModuleServicePayloadHelper moduleServicePayloadHelper  = new ModuleServicePayloadHelper();
    Response response;
  SynapseService synapseService = new SynapseService();

    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String fileName, Map<String, String> token) {
        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, fileName, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        logger.info("Module is successfully added");
        return response;
    }

    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String width, String depth, String height, Map<String, String> token) {
        Map<String, String> moduleData = new HashMap<>();
        moduleData.put("width", width);
        moduleData.put("depth", depth);
        moduleData.put("height", height);
        String modulePayloadPath = "payloads/addModule.json";
        updateJsons.updatePayload(moduleData,modulePayloadPath);

        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, modulePayloadPath, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        logger.info("Module with dimensions is successfully added");
        return response;
    }


    public Response deleteModule(String projectId, String floorId, String roomId, String unitEntryID, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitEntry/" + unitEntryID + "/module", fileName, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        logger.info("Module is successfully deleted");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, String filename, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", filename, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, JSONObject data, Map<String, String> token) {

        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", data, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response applyCarcassMaterial(String projectId, String floorId, String roomId, String uId, Map<String, String> payloadData, Map<String, String> token) {
        return response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/carcass", moduleServicePayloadHelper.carcassMaterialPayload(payloadData), token);
    }

    public void updateDimension(String projectId, String floorId, String roomId, String unitEntryId, String width, String length, String height, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.dimensionPayLoad(width,length,height);
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/dimension", payload, token);
        Assert.assertEquals(200, response.getStatusCode(),response.asPrettyString());
    }


    public Response updateCounterTopSkirting(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String zoneId, String moduleId, String skirtingType, String skirtingHeight, String skirtingWidth, String skirtingModuleId, Map<String, String> token) {
        Response updateSkirtingResponse = null;
        Response checkResponse = synapseService.checkWoodenSkirtingApplicable(categoryId, subCategoryId, zoneId, skirtingWidth, skirtingModuleId, moduleId);
        if (checkResponse.asPrettyString().equalsIgnoreCase("true")) {
            String payload = moduleServicePayloadHelper.counterTOpSkirtingPayload(skirtingType,skirtingHeight,skirtingWidth,skirtingModuleId);
            updateSkirtingResponse = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitentry/" + zoneId + "/countertopskirting", payload, token);
            Assert.assertEquals(200, updateSkirtingResponse.getStatusCode(),updateSkirtingResponse.asPrettyString());
            System.out.println("skirting Updated" );
        }
        return updateSkirtingResponse;
    }


    public Response applyCarcass(String projectId, String floorId, String roomId, String zoneId,String roomType, String categoryId,String subCategoryId,String moduleId,String dimension, String carcassCode, String moduleObjectId, String carcassColourId, Map<String, String> token) {
        Response getZoneDataRes =  synapseService.getZoneData(roomType,zoneId,categoryId,subCategoryId,dimension,moduleId);
        List<Map<String, String> >carcassData = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").get(0);
        String carcassName = "";
        for (Map<String,String> carcass : carcassData){
            if (carcass.get("carcassCode").equalsIgnoreCase(carcassCode)){
                carcassName=carcass.get("carcassName");
            }
        }

        Response MaterialColorCarcasResponse = synapseService.getMaterialColor("cabinet", carcassCode);
        List<Map<String, Object>> carcasColourDetailsList = MaterialColorCarcasResponse.jsonPath().getList("data.getColour");


        Map<String, String> carcasMap = new HashMap<>();
        String carcassColourName = "";
        String carcassColourImage = "";
        String carcassMaterialId = "";


        for (Map<String, Object> map : carcasColourDetailsList) {
            if (map.get("colourId").toString().equals(carcassColourId)) {
                carcassColourName = map.get("colourName").toString();
                carcassColourImage = map.get("colourImage").toString();
                carcassMaterialId = map.get("assetMaterialId").toString();
            }
        }

        carcasMap.put("carcassCode", carcassCode);
        carcasMap.put("carcassName", carcassName);
        carcasMap.put("carcassColourCode", carcassColourId);
        carcasMap.put("carcassColourImage", carcassColourImage);
        carcasMap.put("carcassColourName", carcassColourName);
        carcasMap.put("carcassMaterialId", carcassMaterialId);
        carcasMap.put("moduleObjectId", moduleObjectId);


        Response applyCarcasMaterialResponse = applyCarcassMaterial(projectId, floorId, roomId, zoneId, carcasMap, token);
        Assert.assertEquals(200, applyCarcasMaterialResponse.getStatusCode());
        return applyCarcasMaterialResponse;
    }


    public Response applyShutterMaterial(String projectId, String floorId, String roomId, String uId, Map<String, Object> payloadData, List<String> shutterObjectId, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.shutterMaterialPayload(payloadData,shutterObjectId);
        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/shutterFascia", payload, token);
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    public Response applyShutter(String projectId, String floorId, String roomId, String uid, String categoryId, String subCategoryId, String moduleId, String moduleObjectId, List<String> shutterObjectId, List<Map<String, String>> shutterDetails, String roomType, String dimension, Map<String, String> token) throws IOException, ParseException {

        Response applyShutteraterialResponse = null;
        String shutterCoreCode = shutterDetails.get(0).get("ShutterCoreCode");
        String shutterFinishCode = shutterDetails.get(0).get("ShutterFinishCode");
        String shutterCategory = shutterDetails.get(0).get("ShutterCategory");
        String shutterColourCode = shutterDetails.get(0).get("ShutterColourCode");

        if (!shutterCoreCode.isEmpty() && !shutterFinishCode.isEmpty() && !shutterCategory.isEmpty() && !shutterColourCode.isEmpty()) {
            Response res = synapseService.getZoneData(roomType, uid, categoryId, subCategoryId, dimension, moduleId);
            // Extracting each list of materials
            System.out.println(res.asPrettyString());
            List<Map<String, String>> woodenShutterMaterials = (List<Map<String, String>>) res.jsonPath().getList("data.getZoneData.graphqlModules.graphqlShutters").get(0);
             String shutterCoreName = "";
            String shutterFinishName = "";
            for (Map<String, String> shutterDetail : woodenShutterMaterials) {
                if (shutterDetail.get("shutterCoreCode").equals(shutterCoreCode) && shutterDetail.get("shutterFinishCode").equals(shutterFinishCode)) {
                    shutterCoreName = shutterDetail.get("shutterCoreName");
                    shutterFinishName = shutterDetail.get("shutterFinishName");
                    break;
                }
            }
            Map<String, Object> shutterMap = new HashMap<>();

            Response MaterialColorShutterResponse = synapseService.getMaterialColor("shutter", shutterFinishCode);

            List<Map<String, Object>> shutterColourDetailsList = MaterialColorShutterResponse.jsonPath().getList("data.getColour");
            for (Map<String, Object> color : shutterColourDetailsList) {
                if (color.get("colourId").equals(shutterColourCode)) {
                    shutterMap.put("shutterColourName", color.get("colourName"));
                    shutterMap.put("shutterColourImage", color.get("colourImage"));
                    shutterMap.put("shutterMaterialIdMaterialId", color.get("assetMaterialId"));
                    shutterMap.put("shutterColourCode", shutterColourCode);
                    break;
                }
            }
            shutterMap.put("shutterCoreCode", shutterCoreCode);
            shutterMap.put("shutterCoreName", shutterCoreName);
            shutterMap.put("shutterFinishCode", shutterFinishCode);
            shutterMap.put("shutterFinishName", shutterFinishName);
            shutterMap.put("shutterCategory", shutterCategory);
            shutterMap.put("moduleObjectId", moduleObjectId);

            applyShutteraterialResponse = applyShutterMaterial(projectId, floorId, roomId, uid, shutterMap, shutterObjectId, token);
            Assert.assertEquals(200, applyShutteraterialResponse.getStatusCode());
        }
        return applyShutteraterialResponse;
    }


    public Response replaceInternalComponent(String pID, String fId, String rId, String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String unitEntryId, String internalId, String dimension, String section, Map<String, String> token) {
        String payload =moduleServicePayloadHelper.replaceInternalPayload(moduleId,categoryId,subCategoryId,moduleObjectId, internalId,dimension, section);
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + pID + "/floors/" + fId + "/rooms/" + rId + "/unitEntries/" + unitEntryId + "/replaceModules", payload, token);
        System.out.println(response.asPrettyString());
        Assert.assertEquals(response.statusCode(), 200);
        logger.info("Internal component successfully added.");
        return response;
    }

    public Response addInternalAccessories(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String width, String depth, String height, String moduleObjectId, String internalId, String wardrobeInternalId, String unitEntryId, String internalCode, Map<String, String> token) {
        Response accessoriesRes = synapseService.getAccDetails(internalId, categoryId, subCategoryId, width, depth, height);
        List<Map<String, Object>> accessoriesData = accessoriesRes.jsonPath().getList("data");


        boolean flag = false;
        String internalName = "";
        for (Map<String, Object> item : accessoriesData) {
            String code = (String) item.get("code");
            if (code.equals(internalCode)) {
                flag = true;
                internalName = (String) item.get("name");
                break; // No need to continue if found
            }
        }

        if (flag) {
            String payload = "{\n" +
                    "    \"code\": \"" + internalCode + "\",\n" +
                    "    \"name\": \"" + internalName + "\",\n" +
                    "    \"distanceFromTop\": 241,\n" +
                    "    \"xoffset\": 18.5,\n" +
                    "    \"yoffset\": 1823,\n" +
                    "    \"zoffset\": 28\n" +
                    "}";

            response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntry/" + unitEntryId + "/module/" + moduleObjectId + "/wardrobeInternal/" + wardrobeInternalId + "/wardrobeInternalAccessory", payload, token);

            Assert.assertEquals(response.getStatusCode(), 200,response.asPrettyString());
            logger.info("Internal accessories successfully added.");
            return response;
        } else {
            logger.warn("Internal accessory code not applicable: " + internalCode);
            return null;
        }
    }


    public String getWardrobeInternalId(Response response, String internalId) {
        String wardrobeInternalId = "";
        List<Map<String, Object>> miqModules = response.jsonPath().getList("miqModules");
        for (Map<String, Object> miqModule : miqModules) {
            List<Map<String, String>> wardrobeInternals = (List<Map<String, String>>) miqModule.get("wardrobeInternals");
            for (Map<String, String> wardrobeInternal : wardrobeInternals) {
                String internals = String.valueOf(wardrobeInternal.get("internalId"));
                if (internals.equals(internalId)) {
                    wardrobeInternalId = wardrobeInternal.get("objectId");
                }
            }
        }
        return wardrobeInternalId;
    }

    public Map<String, Object> aluminiumShutters(String projectId, String floorId, String roomId,
                                                 String unitEntryId, String moduleObjectId, Map<String, String> shutterIds,
                                                 String frameCode, String frameColorCode, Map<String, String> token) {

        // Construct the URL for the API endpoint
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId +
                "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/aluminiumshutters";

        // Initialize the map to store the shutter data
        Map<String, Object> multiPartShutterData = new HashMap<>();
        String frameColorName = "";
        String frameColourImage = "";
        String frameMaterialId = "";
        // Get color material data
        Response colorResponse = synapseService.getMaterialColor("shutter", frameCode);

        // Extract the color data from the response
        List<Map<String, Object>> colours = colorResponse.jsonPath().getList("data.getColour");
        for (Map<String, Object> colourData : colours) {
            if (colourData.get("colourId").toString().equals(frameColorCode)) {
                frameColorName = colourData.get("colourName").toString();
                frameColourImage = colourData.get("colourImage").toString();
                frameMaterialId = colourData.get("assetMaterialId").toString();
                break;
            }
        }
        // Populate the multiPartShutterData map with frame data
        multiPartShutterData.put("frameCode", frameCode);
        multiPartShutterData.put("frameColorName", frameColorName);
        multiPartShutterData.put("frameColourImage", frameColourImage);
        multiPartShutterData.put("frameMaterialId", frameMaterialId);

        // Add the color details to multiPartShutterData
        Map<String, String> colorDetails = new HashMap<>();
        colorDetails.put("frameColorName", frameColorName);
        colorDetails.put("frameColourImage", frameColourImage);
        colorDetails.put("frameMaterialId", frameMaterialId);
        multiPartShutterData.put("colorDetails", colorDetails);

        // Construct the JSON payload dynamically
        StringBuilder shutterIdsJson = new StringBuilder();
        for (Map.Entry<String, String> entry : shutterIds.entrySet()) {
            if (!shutterIdsJson.isEmpty()) {
                shutterIdsJson.append(",");
            }
            shutterIdsJson.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
        }

        // Construct the payload
        String payload = moduleServicePayloadHelper.aluminiumShutterPayLoad( moduleObjectId,  shutterIdsJson, frameCode,  frameColorCode, frameColorName, frameColourImage, frameMaterialId);

            Response res = invokePostRequest(url, payload, token);
        Assert.assertEquals(200, res.getStatusCode(),res.asPrettyString());

        // Extract data for shutters dynamically
        Map<String, Map<String, Object>> shutterDataMap = new HashMap<>();
        for (String side : shutterIds.keySet()) {
            String shutterPath = "wardrobeShutters." + side;

            String responseShutterId = res.jsonPath().getString(shutterPath + ".objectId");
            String name = res.jsonPath().getString(shutterPath + ".name");
            List<Map<String, Object>> panels = res.jsonPath().getList(shutterPath + ".panels");

            // Store the extracted data for each shutter side
            Map<String, Object> shutterDetails = new HashMap<>();
            shutterDetails.put("shutterId", responseShutterId);
            shutterDetails.put("name", name);
            //   shutterDetails.put("panels", panels);

            shutterDataMap.put(side, shutterDetails);
        }
        // Log the extracted shutter data for debugging
        logger.info("Extracted shutter data: {}", shutterDataMap);
        // Add the extracted shutter data to multiPartShutterData
        multiPartShutterData.put("shutters", shutterDataMap);

        return multiPartShutterData;
    }

    public Response multiPartShutter(String projectId, String floorId, String roomId, String unitEntryId,
                                     String moduleObjectId, List<Map<String, String>> shutterDetailsList,
                                     Map<String, String> token) {

        Response res;
        Map<String, Object> shuttersData = new HashMap<>();
        Map<String, String> shutterIds = new HashMap<>();
        String frameCode = "";
        String frameFinishCode = "";
        String shutterCategory = "";
        String frameColorCode = "";

        // Process shutter details
        for (Map<String, String> shutterDetails : shutterDetailsList) {
            frameCode = shutterDetails.get("ShutterCoreCode");
            frameFinishCode = shutterDetails.get("ShutterFinishCode");
            shutterCategory = shutterDetails.get("ShutterCategory");
            frameColorCode = shutterDetails.get("ShutterColourCode");
            String side = shutterDetails.get("ShutterSide");
            shutterIds.put(side, frameCode);
        }

        String url = baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId +
                "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/material/multiPartShutter";

        // Get Shutter Details
        shuttersData = aluminiumShutters(projectId, floorId, roomId, unitEntryId, moduleObjectId, shutterIds, frameFinishCode, frameColorCode, token);

        String shutterObjectIdLeft = null;
        String shutterObjectIdRight = null;
        String frameNameLeft = null;
        String frameNameRight = null;

        Map<String, Object> shutters = (Map<String, Object>) shuttersData.get("shutters");

        if (shutters.containsKey("LEFT")) {
            shutterObjectIdLeft = cleanString(((Map<String, String>) shutters.get("LEFT")).get("shutterId"));
            frameNameLeft = cleanString(((Map<String, String>) shutters.get("LEFT")).get("name"));
        }

        if (shutters.containsKey("RIGHT")) {
            shutterObjectIdRight = cleanString(((Map<String, String>) shutters.get("RIGHT")).get("shutterId"));
            frameNameRight = cleanString(((Map<String, String>) shutters.get("RIGHT")).get("name"));
        }

        // Extract additional frame details
        String frameColorName = shuttersData.get("frameColorName").toString();
        String frameColourImage = shuttersData.get("frameColourImage").toString();
        String frameMaterialId = shuttersData.get("frameMaterialId").toString();

        // Generate the JSON payload using the helper method
        String jsonPayload = moduleServicePayloadHelper.getMultiPartShutterPayload(
                moduleObjectId, shutterCategory, frameCode, frameColorName, frameColorCode,
                frameColourImage, frameMaterialId, shutterObjectIdLeft, frameNameLeft,
                shutterObjectIdRight, frameNameRight
        );

        res = invokePutRequest(url, jsonPayload, token);
        Assert.assertEquals(200, res.getStatusCode());

        return res;
    }


    // Helper method to clean string (remove surrounding quotes)
    private String cleanString(String input) {
        if (input != null && input.startsWith("\"") && input.endsWith("\"")) {
            return input.substring(1, input.length() - 1);
        }
        return input;
    }

    public Response addAccessories(String projectId, String floorId, String roomId, String unitEntryId,
                                   String roomType, String categoryId, String subCategoryId,
                                   String moduleObjectId, List<String> shutterObjectIds,
                                   String moduleId, String dimension, String code,
                                   Map<String, String> token) {

        String url = baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId +
                "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/accessories";

        Map<String, String> accessoryData = getAccessories(roomType, unitEntryId, categoryId, subCategoryId, moduleId, dimension, code);

        // Get the payload from the helper class
        String requestBody = moduleServicePayloadHelper.getAddAccessoriesPayload(moduleObjectId, shutterObjectIds, accessoryData);

        Response response = invokePutRequest(url, requestBody, token);
        Assert.assertEquals(200, response.getStatusCode());

        return response;
    }

    public Map<String, String> getAccessories(String roomType,String zoneId, String categoryId, String subCategoryId, String moduleId, String dimension, String accesoryCode) {
        Response response = synapseService.getZoneData(roomType,zoneId, categoryId, subCategoryId, moduleId, dimension);
        List<Map<String, Object>> cabinetAccessories = response.jsonPath().getList("data.getZoneData.graphqlModules[0].cabinetAccessories");
        List<Map<String, Object>> shutterAccessories = response.jsonPath().getList("data.getZoneData.graphqlModules[0].shuttersWithAccessories");
        Map<String, String> accessoriesData = new HashMap<>();

        boolean checkFlag = false;
        if (cabinetAccessories != null) {
            for (Map<String, Object> cabinetAccessory : cabinetAccessories) {
                if (cabinetAccessory.get("code").toString().equals(accesoryCode)) {
                    checkFlag = true;
                    accessoriesData.put("cabinateCode", cabinetAccessory.get("code").toString());
                    accessoriesData.put("cabinateIsEnabled", cabinetAccessory.get("isEnabled").toString());
                    accessoriesData.put("cabinateName", cabinetAccessory.get("name").toString());
                    accessoriesData.put("cabinateImgUrl", cabinetAccessory.get("imageUrl").toString());
                    accessoriesData.put("cabinateHtcMotion", cabinetAccessory.get("htcMotion").toString());
                    accessoriesData.put("cabinateHtcMake", cabinetAccessory.get("htcMake").toString());
                }
            }
        }

        if (!checkFlag) {
            if (shutterAccessories != null) {
                for (Map<String, Object> shutterAccessory : shutterAccessories) {
                    List<Map<String, Object>> accessories = (List<Map<String, Object>>) shutterAccessory.get("accessories");
                    for (Map<String, Object> accessory : accessories) {
                        if (accessory.get("code").toString().equals(accesoryCode)) {
                            accessoriesData.put("shutterCode", accessory.get("code").toString());
                            accessoriesData.put("shutterIsEnabled", accessory.get("isEnabled").toString());
                            accessoriesData.put("shutterName", accessory.get("name").toString());
                            accessoriesData.put("shutterImgUrl", accessory.get("imageUrl").toString());
                            accessoriesData.put("shutterHtcMotion", accessory.get("htcMotion").toString());
                            accessoriesData.put("shutterHtcMake", accessory.get("htcMake").toString());
                        }
                    }

                }
            }

        }
        return accessoriesData;
    }



    public Response addInternalComponent(String projectId, String floorId, String roomId,
                                         String categoryId, String subCategoryId,
                                         String unitEntryId, String moduleObjectId,
                                         String moduleId, String internalId,
                                         String dimension, String section,
                                         Map<String, String> token) {

        Response internalDetails = synapseService.getInternalsQuery(moduleId, dimension, section, categoryId, subCategoryId);
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId +
                "/room/" + roomId + "/unitEntry/" + unitEntryId + "/addInternalComponent";

        List<Integer> internalIds = internalDetails.jsonPath().getList("data.getInternals.internalId");
        String[] dimensionParts = dimension.split(" X ");
        String height = dimensionParts[dimensionParts.length - 1];

        boolean flag = internalIds.contains(Integer.parseInt(internalId));

        if (flag) {
            // Get the payload from the helper class
            String jsonPayload = moduleServicePayloadHelper.getAddInternalComponentPayload(moduleObjectId, dimension, internalId, section, height);

            Response response = invokePostRequest(url, jsonPayload, token);
            Assert.assertEquals(200, response.getStatusCode());
            return response;
        }

        return null;
    }
}


