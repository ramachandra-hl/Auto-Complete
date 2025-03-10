package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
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
    Response response;
  SynapseService synapseService = new SynapseService();
    public Response addUnitEntry(String projectId, String floorId, String roomId, Map<String, String> token, String fileName) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        if (response.getStatusCode() != 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("UnitEntry is successfully added");
        return response;
    }

    public Response deleteUnitEntry(String projectId, String floorId, String roomId, String unitEntityId, Map<String, String> token) {
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntityId, token);
        Assert.assertEquals(200, response.statusCode());
        if (response.getStatusCode() != 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("UnitEntry is successfully deleted");

        return response;
    }

    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String fileName, Map<String, String> token) {
        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, fileName, token);
        Assert.assertEquals(200, response.statusCode());
        if (response.getStatusCode() != 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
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
        if (response.getStatusCode() != 200) {
            logger.debug(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID);
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Module with dimensions is successfully added");
        return response;
    }


    public Response deleteModule(String projectId, String floorId, String roomId, String unitEntryID, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitEntry/" + unitEntryID + "/module", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        if (response.getStatusCode() != 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Module is successfully deleted");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, String filename, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", filename, token);
        Assert.assertEquals(200, response.statusCode());
        if (response.getStatusCode() != 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, JSONObject data, Map<String, String> token) {

        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", data, token);
        Assert.assertEquals(200, response.statusCode());
        if (response.getStatusCode() != 200) {
          logger.debug(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone");
           logger.debug(data);
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response applyCarcasMaterial(String projectId, String floorId, String roomId, String uId, Map<String, String> payloadData, Map<String, String> token) {

        String payload = "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"carcassMaterial\": {\r\n" + "				\"carcassName\": \"" + payloadData.get("carcassName") + "\",\r\n" + "				\"carcassCode\": \"" + payloadData.get("carcassCode") + "\",\r\n" + "				\"carcassColourCode\": \"" + payloadData.get("carcassColourCode") + "\",\r\n" + "				\"carcassColourImage\": \"" + payloadData.get("carcassColourImage") + "\",\r\n" + "				\"carcassColourName\": \"" + payloadData.get("carcassColourName") + "\",\r\n" + "				\"carcassMaterialId\": \"" + payloadData.get("carcassMaterialId") + "\",\r\n" + "				\"carcassMirrorData\": {\r\n" + "					\"meshId\": null,\r\n" + "					\"position\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					},\r\n" + "					\"rotation\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					}\r\n" + "				}\r\n" + "			}\r\n" + "		}\r\n" + "	]\r\n" + "}";
        return response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/carcass", payload, token);
    }

    public Response updateDimension(String projectId, String floorId, String roomId, String unitEntryId, String width, String length, String height, Map<String, String> token) {
        String payload = "{" +
                "\"width\": " + width + "," +
                "\"length\": " + length + "," +
                "\"height\": " + height + "}";

        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/dimension", payload, token);
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }


    public Response updateCounterTopSkirting(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String zoneId, String moduleId, String skirtingType, String skirtingHeight, String skirtingWidth, String skirtingModuleId, Map<String, String> token) {
        Response updateSkirtingResponse = null;
        Response checkResponse = synapseService.checkWoodenSkirtingApplicable(categoryId, subCategoryId, zoneId, skirtingWidth, skirtingModuleId, moduleId);
        if (checkResponse.asPrettyString().equalsIgnoreCase("true")) {
            String payload = "{"
                    + "\"skirtingType\":\"" + skirtingType + "\","
                    + "\"leg\":{"
                    + "\"height\":" + skirtingHeight
                    + "},"
                    + "\"skirtingWidths\":[{"
                    + "\"moduleId\":\"" + skirtingModuleId + "\","
                    + "\"dimension\":\"" + skirtingHeight + " X 18 X " + skirtingWidth + "\","
                    + "\"position\":{\"x\":132,\"y\":64,\"z\":132.26000000000022},"
                    + "\"orientation\":{\"x\":0,\"y\":0,\"z\":1.5707963267948966}"
                    + "}],"
                    + "\"countertopDimensions\":[]"
                    + "}";


            updateSkirtingResponse = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitentry/" + zoneId + "/countertopskirting", payload, token);
            System.out.println();
            Assert.assertEquals(200, updateSkirtingResponse.getStatusCode());
            System.out.println(updateSkirtingResponse.asPrettyString());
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


        Response applyCarcasMaterialResponse = applyCarcasMaterial(projectId, floorId, roomId, zoneId, carcasMap, token);
        Assert.assertEquals(200, applyCarcasMaterialResponse.getStatusCode());
        return applyCarcasMaterialResponse;
    }


    public Response applyShutterMaterial(String projectId, String floorId, String roomId, String uId, Map<String, Object> payloadData, List<String> shutterObjectId, Map<String, String> token) {
        String str = "";
        String coreCode = (String) payloadData.get("shutterCoreCode");
        String coreName = (String) payloadData.get("shutterCoreName");
        String finishCode = (String) payloadData.get("shutterFinishCode");
        String finishName = (String) payloadData.get("shutterFinishName");
        String shutterColourCode = (String) payloadData.get("shutterColourCode");
        String colourNam = (String) payloadData.get("shutterColourName");
        String materialId = (String) payloadData.get("shutterMaterialIdMaterialId");
        Map<String, String> subDesignDetails = getShutterFamilyDetails(finishCode);
        String designCode = subDesignDetails.get("designCode");
        String subDesignId = subDesignDetails.get("subDesignId");
        String subDesignName = subDesignDetails.get("subDesignName");
        int count = 0;
        int total = shutterObjectId.size();
        for (String sI : shutterObjectId) {
            count++;
            str += "                {\r\n"
                    + "                    \"shutterObjectId\": \"" + sI + "\",\r\n"
                    + "                    \"coreCode\": \"" + coreCode + "\",\r\n"
                    + "                    \"coreName\": \"" + coreName + "\",\r\n"
                    + "                    \"finishCode\": \"" + finishCode + "\",\r\n"
                    + "                    \"finishName\": \"" + finishName + "\",\r\n"
                    + "                    \"colourCode\": \"" + shutterColourCode + "\",\r\n"
                    + "                    \"colourName\": \"" + colourNam + "\",\r\n"
                    + "                    \"materialId\": \"" + materialId + "\",\r\n"
                    + "                    \"glassAnnotation\": null,\r\n"
                    + "                    \"glassColorCode\": null,\r\n"
                    + "                    \"glassColorName\": null,\r\n"
                    + "                    \"glassColourImage\": null,\r\n"
                    + "                    \"glassMaterialId\": null,\r\n"
                    + "                    \"glassMaterialName\": null,\r\n"
                    + "                    \"mirrorData\": null,\r\n"
                    + "                    \"designCode\": \"" + designCode + "\",\r\n"
                    + "                    \"subDesignName\": \"" + subDesignName + "\",\r\n"
                    + "                    \"subDesignId\": \"" + subDesignId + "\"\r\n"
                    + "                }\r\n";

            if (count < total) {
                str += ",\r\n";
            } else {
                str += "\r\n";
            }
        }

        String subPayload = str.substring(0, str.length() - 1);

        String payload = "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"shutterCategory\": \"" + payloadData.get("shutterCategory") + "\",\r\n" + "			\"updateGroupPanels\": true,\r\n"

                + "			\"shutterMaterials\": [\r\n" + subPayload + "			]\r\n" + "		}\r\n" + "	]\r\n" + "}\r\n";
        System.out.println(payload);

        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/shutterFascia", payload, token);
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    public Map<String, String> getShutterFamilyDetails(String familyVariantId) {
        Response response = synapseService.getShutterFamily();
        List<Map<String, Object>> shutterFamilyDetails = response.jsonPath().get();

        for (Map<String, Object> shutterFamily : shutterFamilyDetails) {
            String finishCode = shutterFamily.get("familyVariantId").toString();
            if (finishCode.equals(familyVariantId)) {
                Map<String, String> result = new HashMap<>();
                if (shutterFamily.get("subDesign") != null) {
                    Map<String, String> subDesignData = (Map<String, String>) shutterFamily.get("subDesign");
                    result.put("subDesignName", subDesignData.get("designName"));
                    result.put("subDesignId", String.valueOf(subDesignData.get("designID")));
                    result.put("designCode", String.valueOf(shutterFamily.get("designCode")));
                }
                return result;
            }
        }

        return null;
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
        String payload = "{\n" +
                "    \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                "    \"newModuleId\": " + moduleId + ",\n" +
                "    \"categoryId\": " + categoryId + ",\n" +
                "    \"subCategoryId\": " + subCategoryId + ",\n" +
                "    \"isGola\": true,\n" +
                "    \"internals\": [\n" +
                "        {\n" +
                "            \"internalId\": " + internalId + ",\n" +
                "            \"section\": \"" + dimension + "\",\n" +
                "            \"dimension\": \"" + section + "\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"profileType\": null\n" +
                "}";

        response = invokePutRequest(baseURl + "/api/v1.0/project/" + pID + "/floors/" + fId + "/rooms/" + rId + "/unitEntries/" + unitEntryId + "/replaceModules", payload, token);
        System.out.println(response.asPrettyString());
        Assert.assertEquals(response.statusCode(), 200);
        logger.info("Internal component successfully added.");
        return response;
    }

    public Response addInternalAccesories(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String width, String depth, String height, String moduleObjectId, String internalId, String wardrobeInternalId, String unitEntryId, String internalCode, Map<String, String> token) {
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

            Assert.assertEquals(response.getStatusCode(), 200);
            if (response.getStatusCode() != 200) {
                logger.debug("Response: " + response.body().asPrettyString());
            }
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

        logger.debug("Frame details: Code: {}, Color Code: {}, Color Image: {}, Material ID: {}",
                frameCode, frameColorCode, frameColourImage, frameMaterialId);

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
            if (shutterIdsJson.length() > 0) {
                shutterIdsJson.append(",");
            }
            shutterIdsJson.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
        }

        // Construct the payload
        String payload = "[{" +
                "\"moduleId\":\"" + moduleObjectId + "\"," +
                "\"isSectionEnabled\":{}," +
                "\"shutterIds\":{" + shutterIdsJson + "}," +
                "\"frameData\":{" +
                "\"frameCode\":\"" + frameCode + "\"," +
                "\"frameColorCode\":\"" + frameColorCode + "\"," +
                "\"frameColorName\":\"" + frameColorName + "\"," +
                "\"frameColourImage\":\"" + frameColourImage + "\"," +
                "\"frameMaterialId\":\"" + frameMaterialId + "\"," +
                "\"frameName\":\"Aluminium Profile With Lipping With Handle AlPro\"" +
                "}," +
                "\"selectedShutterDesign\":\"\"" +
                "}]";

        // Send the request and assert the response status
        logger.info("Sending request to URL: {}", url);
//        logger.debug("Payload: {}", payload);

        Response res = invokePostRequest(url, payload, token);

        Assert.assertEquals(200, res.getStatusCode());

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


    public Response multiPartShutter(String projectId, String floorId, String roomId, String unitEntryId, String moduleObjectId, List<Map<String, String>> shutterDetailsList, Map<String, String> token) {

        Response res = null;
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
        shuttersData = aluminiumShutters(projectId, floorId, roomId, unitEntryId, moduleObjectId, shutterIds, frameFinishCode, frameColorCode, token);
        String shutterObjectIdLeft = null;
        String shutterObjectIdRight = null;
        String frameNameLeft = null;
        String frameNameRight = null;
        Map<String, Object> shutters = (Map<String, Object>) shuttersData.get("shutters");
        // Handle LEFT shutter if it exists
        if (shutters.containsKey("LEFT")) {
            shutterObjectIdLeft = cleanString(((Map<String, String>) shutters.get("LEFT")).get("shutterId"));
            frameNameLeft = cleanString(((Map<String, String>) shutters.get("LEFT")).get("name"));
        }

        // Handle RIGHT shutter if it exists
        if (shutters.containsKey("RIGHT")) {
            shutterObjectIdRight = cleanString(((Map<String, String>) shutters.get("RIGHT")).get("shutterId"));
            frameNameRight = cleanString(((Map<String, String>) shutters.get("RIGHT")).get("name"));
        }

        // Extract additional frame details
        String frameColorName = shuttersData.get("frameColorName").toString();
        String frameColourImage = shuttersData.get("frameColourImage").toString();
        String frameMaterialId = shuttersData.get("frameMaterialId").toString();

        // Construct the final JSON manually using string concatenation
        String json = "{\n"
                + "\"modules\": [\n"
                + "{\n"
                + "\"moduleObjectId\": \"" + moduleObjectId + "\",\n"
                + "\"shutterCategory\": \"" + shutterCategory + "\",\n";

// Only add multipartShutters if at least one shutter exists
        if (shutterObjectIdLeft != null || shutterObjectIdRight != null) {
            json += "\"multipartShutters\": {\n";

            boolean hasLeft = false; // To track if LEFT section exists
            if (shutterObjectIdLeft != null) {
                json += "\"LEFT\": {\n"
                        + "\"shutterObjectId\": \"" + shutterObjectIdLeft + "\",\n"
                        + "\"frameName\": \"" + frameNameLeft + "\",\n"
                        + "\"frameCode\": \"" + frameCode + "\",\n"
                        + "\"frameColorName\": \"" + frameColorName + "\",\n"
                        + "\"frameColorCode\": \"" + frameColorCode + "\",\n"
                        + "\"frameColourImage\": \"" + frameColourImage + "\",\n"
                        + "\"frameMaterialId\": \"" + frameMaterialId + "\",\n"
                        + "\"panels\": []\n"
                        + "}";
                hasLeft = true; // Mark LEFT as added
            }

            if (shutterObjectIdRight != null) {
                if (hasLeft) {
                    json += ",\n"; // Add comma only if LEFT exists
                }
                json += "\"RIGHT\": {\n"
                        + "\"shutterObjectId\": \"" + shutterObjectIdRight + "\",\n"
                        + "\"frameName\": \"" + frameNameRight + "\",\n"
                        + "\"frameCode\": \"" + frameCode + "\",\n"
                        + "\"frameColorName\": \"" + frameColorName + "\",\n"
                        + "\"frameColorCode\": \"" + frameColorCode + "\",\n"
                        + "\"frameColourImage\": \"" + frameColourImage + "\",\n"
                        + "\"frameMaterialId\": \"" + frameMaterialId + "\",\n"
                        + "\"panels\": []\n"
                        + "}";
            }
            json += "\n}\n"; // Close multipartShutters
        } else {
            logger.warn("No shutters available to include in the multipartShutters section.");
        }

        json += "}\n"
                + "]\n"
                + "}";


        logger.info("Sending PUT request to URL: {}", url);
        logger.debug("Payload: {}", json);

        res = invokePutRequest(url, json, token);
        logger.info("Response: {}", res.asPrettyString());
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

    public Response addAccessories(String projectId, String floorId, String roomId, String unitEntryId,String roomType, String categoryId, String subCategoryId, String moduleObjectId, List<String> shutterObjectIds, String moduleId, String dimension, String code, Map<String, String> token) {

        String url = baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/accessories";
        Map<String, String> accessoryData = getAccessories(roomType,unitEntryId, categoryId, subCategoryId, moduleId, dimension, code);
        String requestBody = "";
        if (accessoryData.get("cabinateCode") != null) {
            requestBody = "{\n" +
                    "  \"modules\": [\n" +
                    "    {\n" +
                    "      \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                    "      \"shutterAccessories\": [\n" +
                    "        {\n" +
                    "          \"shutterObjectId\": \"" + (shutterObjectIds != null && !shutterObjectIds.isEmpty() ? shutterObjectIds.get(0) : "") + "\",\n" +
                    "          \"accessory\": {},\n" +
                    "          \"addOnAccessories\": [],\n" +
                    "          \"cutleryAccessories\": []\n" +
                    "        }\n" +
                    "      ],\n" +
                    "      \"cabinetAccessories\": [\n" +
                    "        {\n" +
                    "          \"accessory\": {\n" +
                    "            \"code\": " + Integer.parseInt(accessoryData.get("cabinateCode")) + ",\n" +  // Use the code from the accessoryData map\n" +
                    "            \"name\": \"" + accessoryData.get("cabinateName") + "\",\n" + // Use the name from the accessoryData map\n" +
                    "            \"quantity\": 1,\n" +
                    "            \"enabled\": " + (accessoryData.get("cabinateIsEnabled") != null ? accessoryData.get("cabinateIsEnabled") : "false") + ",\n" +
                    "            \"image\": \"" + accessoryData.get("cabinateImgUrl") + "\",\n" + // Use the imageUrl from accessoryData map\n" +
                    "            \"htcMotion\": \"" + accessoryData.get("cabinateHtcMotion") + "\",\n" + // Use htcMotion from accessoryData\n" +
                    "            \"htcMake\": \"" + accessoryData.get("cabinateHtcMake") + "\",\n" + // Use htcMake from accessoryData\n" +
                    "            \"softClose\": " + (accessoryData.get("cabinateIsEnabled") != null ? accessoryData.get("cabinateIsEnabled") : "false") + "\n" +
                    "          },\n" +
                    "          \"addOnAccessories\": [],\n" +
                    "          \"cutleryAccessories\": []\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}";
        } else {
            requestBody = "{\n" +
                    "  \"modules\": [\n" +
                    "    {\n" +
                    "      \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                    "      \"shutterAccessories\": [\n";

            // Loop over the list of shutterObjectIds and add accessories data
            boolean isFirstShutter = true;
            for (String shutterObjectId : shutterObjectIds) {
                if (isFirstShutter) {

                    String shutterCode = accessoryData.get("shutterCode");
                    String shutterName = accessoryData.get("shutterName");
                    String shutterIsEnabled = accessoryData.get("shutterIsEnabled");
                    String shutterImgUrl = accessoryData.get("shutterImgUrl");
                    String shutterHtcMotion = accessoryData.get("shutterHtcMotion");
                    String shutterHtcMake = accessoryData.get("shutterHtcMake");

                    requestBody += "      {\n" +
                            "        \"shutterObjectId\": \"" + shutterObjectId + "\",\n" +
                            "        \"accessory\": {\n" +
                            "          \"code\": \"" + shutterCode + "\",\n" +
                            "          \"name\": \"" + shutterName + "\",\n" +
                            "          \"quantity\": 1,\n" +
                            "          \"enabled\": " + shutterIsEnabled + ",\n" +
                            "          \"image\": \"" + shutterImgUrl + "\",\n" +
                            "          \"htcMotion\": \"" + shutterHtcMotion + "\",\n" +
                            "          \"htcMake\": \"" + shutterHtcMake + "\",\n" +
                            "          \"softClose\": " + shutterIsEnabled + "\n" +
                            "        },\n" +
                            "        \"addOnAccessories\": [],\n" +
                            "        \"cutleryAccessories\": []\n" +
                            "      },\n";
                    isFirstShutter = false;
                } else {
                    // For the other shutters, leave the accessory data empty or provide defaults
                    requestBody += "      {\n" +
                            "        \"shutterObjectId\": \"" + shutterObjectId + "\",\n" +
                            "        \"accessory\": {},\n" +
                            "        \"addOnAccessories\": [],\n" +
                            "        \"cutleryAccessories\": []\n" +
                            "      },\n";
                }
            }

            if (shutterObjectIds.size() > 0) {
                requestBody = requestBody.substring(0, requestBody.length() - 2);
            }

            requestBody += "\n      ],\n";

            // Handle cabinetAccessories (you can modify this as needed)
            requestBody += "      \"cabinetAccessories\": []\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}\n";
        }

        response = invokePutRequest(url, requestBody, token);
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



    public Response addInternalComponent(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String unitEntryId, String moduleObjectId, String moduleId, String internalId, String dimension, String section, Map<String, String> token) {

        Response internalDetails = synapseService.getInternalsQuery(moduleId, dimension, section, categoryId, subCategoryId);
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitEntry/" + unitEntryId + "/addInternalComponent";

        List<Integer> internalIds = internalDetails.jsonPath().getList("data.getInternals.internalId");
        String[] dimensionParts = dimension.split(" X ");
        String height = dimensionParts[dimensionParts.length - 1];
        boolean flag = false;
        for (int intern : internalIds) {
            if (intern == Integer.parseInt(internalId)) {
                flag = true;
                break; // No need to continue if found
            }
        }
        if (flag) {
            String jsonPayload = "{"
                    + "\"moduleObjectId\":\"" + moduleObjectId + "\","
                    + "\"internals\":["
                    + "  {"
                    + "    \"dimension\":\"" + dimension + "\","
                    + "    \"internalId\":" + internalId + ","
                    + "    \"section\":\"" + section + "\","
                    + "    \"height\":" + height + ","
                    + "    \"internalProperty\":\"fixed\","
                    + "    \"position\":{\"x\":0,\"y\":334,\"z\":0},"
                    + "    \"rotation\":{\"x\":0,\"y\":0,\"z\":0}"
                    + "  }"
                    + "]"
                    + "}";

            response = invokePostRequest(url, jsonPayload, token);
            Assert.assertEquals(200, response.getStatusCode());
        }
        return response;
    }

}


