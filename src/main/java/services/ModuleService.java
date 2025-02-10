package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import utility.UpdateJsons;

import java.io.File;
import java.io.IOException;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.*;

import static services.SynapseService.*;
import static utility.PropertiesReader.*;

public class ModuleService {
    private static final Logger logger = LogManager.getLogger(ModuleService.class);
    Response response;

    public Response addUnitEntry(String projectId, String floorId, String roomId, Map<String, String> token, String fileName) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("UnitEntry is successfully added");
        return response;
    }

    public Response deleteUnitEntry(String projectId, String floorId, String roomId, String unitEntityId, Map<String, String> token) {
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntityId, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("UnitEntry is successfully deleted");

        return response;
    }

    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String fileName, Map<String, String> token) {
        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, fileName, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Module is successfully added");
        return response;
    }


    public Response addPositionOfModule(String projectId, String floorId, String roomId, String zoneID,JSONObject data , Map<String, String> token) {
        System.out.println(baseURl+"/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/"+zoneID+"/transform");
        response = invokePostRequestForTransform(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/"+zoneID+"/transform", data, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Module  is placed successfully in correct position in 2D");
        return response;
    }
    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String width, String depth, String height, Map<String, String> token) {
        Map<String, String> moduleData = new HashMap<>();
        moduleData.put("width", width);
        moduleData.put("depth", depth);
        moduleData.put("height", height);
        String modulePayloadPath = "payloads/addModule.json";
        UpdateJsons.updatePayload(moduleData, modulePayloadPath);

        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, modulePayloadPath, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Module with dimensions is successfully added");
        return response;
    }


    public Response deleteModule(String projectId, String floorId, String roomId, String unitEntryID, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitEntry/" + unitEntryID + "/module", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Module is successfully deleted");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, String filename, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", filename, token);
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, JSONObject data, Map<String, String> token) {
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", data, token);
        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone");
        Assert.assertEquals(200, response.statusCode());
        if(response.getStatusCode()!= 200) {
            logger.debug("Response: " + response.body().asPrettyString());
        }
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response applyCarcasMaterial(String projectId, String floorId, String roomId, String uId, Map<String, String> payloadData, Map<String, String> token) {

        String payload = "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"carcassMaterial\": {\r\n" + "				\"carcassName\": \"" + payloadData.get("carcassName") + "\",\r\n" + "				\"carcassCode\": \"" + payloadData.get("carcassCode") + "\",\r\n" + "				\"carcassColourCode\": \"" + payloadData.get("carcassColourCode") + "\",\r\n" + "				\"carcassColourImage\": \"" + payloadData.get("carcassColourImage") + "\",\r\n" + "				\"carcassColourName\": \"" + payloadData.get("carcassColourName") + "\",\r\n" + "				\"carcassMaterialId\": \"" + payloadData.get("carcassMaterialId") + "\",\r\n" + "				\"carcassMirrorData\": {\r\n" + "					\"meshId\": null,\r\n" + "					\"position\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					},\r\n" + "					\"rotation\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					}\r\n" + "				}\r\n" + "			}\r\n" + "		}\r\n" + "	]\r\n" + "}";
        return response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/carcass", payload, token);
    }


    public Response translateZoneAndModule(String projectId, String floorId, String roomId, String objectId, String moduleObjectId,String xPosition, String zPosition, Map<String, String> token){
        String payload = "{"
                + "\"multiPositionInput\":{"
                + "\"objectId\":\""+objectId+"\","
                + "\"position\":{"
                + "\"x\":\""+xPosition+"\","
                + "\"y\":0,"
                + "\"z\":\""+zPosition+"\""
                + "},"
                + "\"rotation\":{"
                + "\"x\":0,"
                + "\"y\":0,"
                + "\"z\":0"
                + "},"
                + "\"scale\":{"
                + "\"x\":1,"
                + "\"y\":1,"
                + "\"z\":1"
                + "}"
                + "},"
                + "\"translations\":[{"
                + "\"moduleObjectId\":\""+moduleObjectId+"\","
                + "\"position\":{"
                + "\"x\":0,"
                + "\"y\":0,"
                + "\"z\":0"
                + "},"
                + "\"rotate\":{"
                + "\"x\":0,"
                + "\"y\":0,"
                + "\"z\":0"
                + "},"
                + "\"scale\":{"
                + "\"x\":1,"
                + "\"y\":1,"
                + "\"z\":1"
                + "}"
                + "}]"
                + "}";
     response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/"+floorId+"/room/"+roomId+"/customzone/"+objectId+"/translateZoneAndModule", payload, token);
     Assert.assertEquals(200, response.getStatusCode());
        System.out.println("translate  "+payload);
     return response;
    }

    public Response updateDimension(String projectId, String floorId, String roomId,String unitEntryId, String width, String length, String height, Map<String, String> token){
        String payload = "{" +
                "\"width\": " + width + "," +
                "\"length\": " + length + "," +
                "\"height\": " + height + "}";

        response = invokePutRequest(baseURl +  "/api/v1.0/project/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/unitEntries/"+unitEntryId+"/dimension", payload, token);
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }



    public Response updateCounterTopSkirting(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String zoneId, String moduleId, String skirtingType, String skirtingHeight, String skirtingWidth, String skirtingModuleId, Map<String, String> token ){
Response updateSkirtingResponse = null;
   Response checkResponse = checkWoodenSkirtingApplicable(categoryId,subCategoryId,zoneId,skirtingWidth,skirtingModuleId,moduleId);
   if (checkResponse.asPrettyString().equalsIgnoreCase("true")) {
       String payload = "{"
               + "\"skirtingWidths\":[{"
               + "\"moduleId\":\"" + skirtingModuleId + "\","
               + "\"dimension\":\"" + skirtingHeight + " X 18 X" + skirtingWidth + "\","
               + "\"position\":{\"x\":200,\"y\":54,\"z\":185.20949999999993},"
               + "\"orientation\":{\"x\":0,\"y\":0,\"z\":1.5707963267948966}"
               + "}],"
               + "\"countertopDimensions\":[]"
               + "}";

       updateSkirtingResponse = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitentry/" + zoneId + "/countertopskirting", payload, token);
       System.out.println(updateSkirtingResponse.asPrettyString());
       Assert.assertEquals(200, updateSkirtingResponse.getStatusCode());
   }
        return updateSkirtingResponse;
    }


    public Response applyCarcass(String projectId, String floorId, String roomId, String uid, String carcassCode, String carcassName, String moduleObjectId, String carcassColourId, Map<String, String> token)  {
        Response MaterialColorCarcasResponse = getMaterialColor("cabinet", carcassCode);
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


        Response applyCarcasMaterialResponse = applyCarcasMaterial(projectId, floorId, roomId, uid, carcasMap, token);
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

                + "			\"shutterMaterials\": [\r\n" + subPayload + "			]\r\n" + "		}\r\n" + "	]\r\n" + "}\r\n" + "";

        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/shutterFascia", payload, token);
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    public Map<String, String> getShutterFamilyDetails(String familyVariantId) {
        Response response = getShutterFamily();
        List<Map<String, Object>> shutterFamilyDetails = response.jsonPath().get();

        for (Map<String, Object> shutterFamily : shutterFamilyDetails) {
            String finishCode = shutterFamily.get("familyVariantId").toString();
            if (finishCode.equals(familyVariantId)) {
                Map<String, String> result = new HashMap<>();
                if(shutterFamily.get("subDesign") != null) {
                    Map<String, String> subDesignData = (Map<String, String>) shutterFamily.get("subDesign");
                    result.put("subDesignName", subDesignData.get("designName"));
                    result.put("subDesignId", String.valueOf( subDesignData.get("designID")));
                    result.put("designCode",  String.valueOf(  shutterFamily.get("designCode")));
                }
                return result;
            }
        }

        return null;
    }


    public Response applyShutter(String projectId, String floorId, String roomId, String uid, String categoryId, String subCategoryId, String moduleId, String moduleObjectId, List<String> shutterObjectId,List<Map<String, String>> shutterDetails,String roomType,String dimension, Map<String, String> token) throws IOException, ParseException {

        Response applyShutteraterialResponse = null;
        String shutterCoreCode = shutterDetails.get(0).get("ShutterCoreCode");
        String shutterFinishCode = shutterDetails.get(0).get("ShutterFinishCode");
        String shutterCategory = shutterDetails.get(0).get("ShutterCategory");
        String shutterColourCode = shutterDetails.get(0).get("ShutterColourCode");

        if (!shutterCoreCode.isEmpty() && !shutterFinishCode.isEmpty() && !shutterCategory.isEmpty() && !shutterColourCode.isEmpty()) {
            Response res = getZoneData(roomType, uid,categoryId, subCategoryId, dimension, moduleId);
            // Extracting each list of materials
            List<Map<String, String>> woodenMaterials = res.jsonPath().getList("data.getZoneData.visibleSideMaterials");
            List<Map<String, String>> visibleSideMaterials = res.jsonPath().getList("data.getZoneData.group25Materials");
            List<Map<String, String>> multiPartShutterMaterials = res.jsonPath().getList("data.getZoneData.groupOSLMaterials");
            String shutterCoreName = "";
            String shutterFinishName = "";

            // Combining all materials into one list
            List<Map<String, String>> allShutterDetails = new ArrayList<>();
            allShutterDetails.addAll(woodenMaterials);
            allShutterDetails.addAll(visibleSideMaterials);
            allShutterDetails.addAll(multiPartShutterMaterials);
            for (Map<String, String> shutterDetail : allShutterDetails) {
                if (shutterDetail.get("shutterCoreCode").equals(shutterCoreCode) && shutterDetail.get("shutterFinishCode").equals(shutterFinishCode)) {
                    shutterCoreName = shutterDetail.get("shutterCoreName");
                    shutterFinishName = shutterDetail.get("shutterFinishName");
                    break;
                }
            }
            Map<String, Object> shutterMap = new HashMap<>();

            Response MaterialColorShutterResponse = getMaterialColor("shutter", shutterFinishCode);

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

            applyShutteraterialResponse   = applyShutterMaterial(projectId, floorId, roomId, uid, shutterMap, shutterObjectId, token);
            Assert.assertEquals(200, applyShutteraterialResponse.getStatusCode());
        }
        return applyShutteraterialResponse;
    }


    public Response replaceInternalComponent(String pID, String fId, String rId, String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String unitEntryId, String internalId, String dimension, String section, Map<String, String> token) {
        Response internalDetails = getInternalsQuery(moduleId, section, dimension, categoryId, subCategoryId);
        List<Integer> internalIds = internalDetails.jsonPath().getList("data.getInternals.internalId");

        boolean flag = false;
        for (int intern : internalIds) {
            if (intern == Integer.parseInt(internalId)) {
                flag = true;
                break; // No need to continue if found
            }
        }

        if (flag) {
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

            Assert.assertEquals(response.statusCode(), 200);
            logger.info("Internal component successfully added.");
            return response;
        } else {
            logger.warn("Internal ID not applicable: " + internalId);
            return null;
        }
    }

    public Response addInternalAccesories(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String width, String depth, String height, String moduleObjectId, String internalId, String wardrobeInternalId, String unitEntryId, String internalCode, Map<String, String> token) {
        Response accessoriesRes = getAccDetails(internalId, categoryId, subCategoryId, width, depth, height);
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

//            System.out.println("Payload for internal accessories: " + payload);

            response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntry/" + unitEntryId + "/module/" + moduleObjectId + "/wardrobeInternal/" + wardrobeInternalId + "/wardrobeInternalAccessory", payload, token);

            Assert.assertEquals(response.getStatusCode(), 200);
            if(response.getStatusCode()!= 200) {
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
        Response colorResponse = getMaterialColor("shutter", frameCode);
//        logger.info("Color response: {}", colorResponse.asPrettyString());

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
                "\"shutterIds\":{" + shutterIdsJson.toString() + "}," +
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
   public void multiTransform(String projectId, String floorId, String roomId,String moduleObjectId, JSONObject customZone, Map<String, String> token ){
       JSONObject position = (JSONObject) customZone.get("position");
       String x = (String) position.get("x").toString();
       String z = (String) position.get("z").toString();

       String payload = "[{\"objectId\":\"" + moduleObjectId + "\","
               + "\"position\":{\"x\":" + x + ",\"y\":" + "0" + ",\"z\":" + z + "},"
               + "\"rotation\":{\"x\":0,\"y\":0,\"z\":0},"
                + "\"scale\":{\"x\":1,\"y\":1,\"z\":1}}]";

         Response mutlitransformResponse = invokePutRequest(baseURl + "/api/v1.0/project/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/unitEntries/multiTransform", payload, token );
       System.out.println(baseURl + "/api/v1.0/project/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/unitEntries/multiTransform");
         Assert.assertEquals(200,mutlitransformResponse.getStatusCode());

   }

    public void transformUnitEntry(String projectId, String floorId, String roomId,String moduleObjectId, JSONObject unitEntrydata, Map<String, String> token ){


        File payload =  new File("payloads/transform.json");
//                "{\"position\":{\"x\":" + x + ",\"y\":" + "0" + ",\"z\":" + z + "},"
//                            + "\"rotation\":{\"x\":0,\"y\":0,\"z\":0},"
//                            + "\"scale\":{\"x\":1,\"y\":1,\"z\":1}}";

        Response transformUnitEntryResponse = invokePutRequest(baseURl + "/api/v1.0/project/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/unitEntries/"+moduleObjectId+"/transform", unitEntrydata.toString(), token );
        System.out.println(baseURl + "/api/v1.0/project/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/unitEntries/"+moduleObjectId+"/transform");
        System.out.println(transformUnitEntryResponse.asPrettyString());
        Assert.assertEquals(200,transformUnitEntryResponse.getStatusCode());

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
        Map<String , Object > shutters = (Map<String, Object>) shuttersData.get("shutters");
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

    public String panelUpdate(String panelId, String categoryId, String subCategoryId, String materialId, String moduleId, String materialType, String colourId) {
        Map<String, String> panel = new HashMap<>();

        Response allShutters = getAllShutters(categoryId, subCategoryId, moduleId);

        List<Map<String, String>> woodenMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.woodenMaterials");
        List<Map<String, String>> visibleSideMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.visibleSideMaterials");
        List<Map<String, String>> multiPartShutterMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.multiPartShutterMaterials");
        List<Map<String, String>> glassMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.glassMaterials");
        // Combining all materials into one list
        List<Map<String, String>> allShutterDetails = new ArrayList<>();
        allShutterDetails.addAll(woodenMaterials);
        allShutterDetails.addAll(visibleSideMaterials);
        allShutterDetails.addAll(multiPartShutterMaterials);

        // Populate panel details based on core code
        for (Map<String, String> shutter : allShutterDetails) {
            if ("10075".equals(shutter.get("shutterCoreCode"))) {
                panel.put("coreCode", shutter.get("shutterCoreCode"));
                panel.put("coreName", shutter.get("shutterCoreName"));
                panel.put("finishCode", shutter.get("shutterFinishCode"));
                panel.put("finishName", shutter.get("shutterFinishName"));
            }
        }
        if(panel.isEmpty()){
            for (Map<String, String> glassMaterial : glassMaterials) {
                if ("10075".equals(glassMaterial.get("shutterCoreCode"))) {
                    panel.put("coreCode", glassMaterial.get("shutterCoreCode"));
                    panel.put("coreName", glassMaterial.get("shutterCoreName"));
                    panel.put("finishCode", glassMaterial.get("shutterFinishCode"));
                    panel.put("finishName", glassMaterial.get("shutterFinishName"));
                }
            }

        }

        Response getColor = getMaterialColor("shutter", materialId);

        List<Map<String, Object>> colours = getColor.jsonPath().getList("data.getColour");
        for (Map<String, Object> colour : colours) {
            if ("12626".equals(colour.get("colourId").toString())) {
                panel.put("colourCode", colour.get("colourId").toString());
                panel.put("colourName", colour.get("colourName").toString());
                panel.put("colourImage", colour.get("colourImage").toString());
                panel.put("materialId", colour.get("assetMaterialId").toString());
            }
        }
        // Constructing the formatted string with null checks
        String formattedString = "{\n" +
                "    \"panelId\": " + panelId + ",\n" +
                "    \"coreCode\": \"" + (panel.get("coreCode") != null ? panel.get("coreCode") : "null") + "\",\n" +
                "    \"coreName\": \"" + (panel.get("coreName") != null ? panel.get("coreName") : "null") + "\",\n" +
                "    \"finishCode\": \"" + (panel.get("finishCode") != null ? panel.get("finishCode") : "null") + "\",\n" +
                "    \"finishName\": \"" + (panel.get("finishName") != null ? panel.get("finishName") : "null") + "\",\n" +
                "    \"colourCode\": \"" + (panel.get("colourCode") != null ? panel.get("colourCode") : "null") + "\",\n" +
                "    \"colourName\": \"" + (panel.get("colourName") != null ? panel.get("colourName") : "null") + "\",\n" +
                "    \"colourImage\": \"" + (panel.get("colourImage") != null ? panel.get("colourImage") : "null") + "\",\n" +
                "    \"materialId\": \"" + (panel.get("materialId") != null ? panel.get("materialId") : "null") + "\",\n" +
                "    \"glassMaterialName\": " + (panel.get("glassMaterialName") != null ? "\"" + panel.get("glassMaterialName") + "\"" : "null") + ",\n" +
                "    \"glassColorCode\": " + (panel.get("glassColorCode") != null ? "\"" + panel.get("glassColorCode") + "\"" : "null") + ",\n" +
                "    \"glassColorName\": " + (panel.get("glassColorName") != null ? "\"" + panel.get("glassColorName") + "\"" : "null") + ",\n" +
                "    \"glassMaterialId\": " + (panel.get("glassMaterialId") != null ? "\"" + panel.get("glassMaterialId") + "\"" : "null") + "\n" +
                "}";
        return formattedString;
    }


    public String panelUpdate(String panelId, String categoryId, String subCategoryId, String materialId, String moduleId, String materialType) {
        Map<String, String> panel = new HashMap<>();

        // Log method entry
        logger.info("Entering panelUpdate method with panelId: {}, categoryId: {}, subCategoryId: {}, materialType: {}",
                panelId, categoryId, subCategoryId, materialType);

        Response allShutters = getAllShutters(categoryId, subCategoryId, moduleId);
        logger.debug("Response from getAllShutters: {}", allShutters.asPrettyString());

        List<Map<String, String>> woodenMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.woodenMaterials");
        List<Map<String, String>> visibleSideMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.visibleSideMaterials");
        List<Map<String, String>> multiPartShutterMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.multiPartShutterMaterials");
        List<Map<String, String>> glassMaterials = allShutters.jsonPath().getList("data.getWardrobeMaterial.glassMaterials");

        // Combining all materials into one list
        List<Map<String, String>> allShutterDetails = new ArrayList<>();
        allShutterDetails.addAll(woodenMaterials);
        allShutterDetails.addAll(visibleSideMaterials);
        allShutterDetails.addAll(multiPartShutterMaterials);

        // Check if the materials list is empty
        if (allShutterDetails.isEmpty()) {
            logger.error("No shutter details found for the given materials.");
            return null;
        }

        // Populate panel details based on core code
        if (materialType.equals("laminated")) {
            logger.info("Processing laminated material.");

            Map<String, String> shutter = allShutterDetails.get(0);
            panel.put("coreCode", shutter.get("shutterCoreCode"));
            panel.put("coreName", shutter.get("shutterCoreName"));
            panel.put("finishCode", shutter.get("shutterFinishCode"));
            panel.put("finishName", shutter.get("shutterFinishName"));

            Response getColor = getMaterialColor("shutter", "10063-10227");
            if (getColor.jsonPath().getList("data.getColour").isEmpty()) {
                logger.error("No color found for laminated material.");
                return null;
            }

            Map<String, String> colour = (Map<String, String>) getColor.jsonPath().getList("data.getColour").get(1);
            panel.put("colourCode", colour.get("colourId").toString());
            panel.put("colourName", colour.get("colourName").toString());
            panel.put("colourImage", colour.get("colourImage").toString());
            panel.put("materialId", colour.get("assetMaterialId").toString());

            logger.debug("Laminated material processed. Colour details: {}", colour);

        } else {
            logger.info("Processing glass material: {}", materialType);

            Response getColor = getMaterialColor("glass", materialType);

            if (getColor.jsonPath().getList("data.getColour").isEmpty()) {
                logger.error("No color found for glass material: {}", materialType);
                return null;
            }

            Map<String, String> color = (Map<String, String>) getColor.jsonPath().getList("data.getColour").get(0);
            panel.put("glassMaterialName", materialType);
            panel.put("glassMaterialId", color.get("assetMaterialId"));
            panel.put("glassColorCode", color.get("colourId"));
            panel.put("glassColorName", color.get("colourName"));

            logger.debug("Glass material processed. Color details: {}", color);

        }

        // Constructing the formatted string with null checks
        String formattedString = "{\n" +
                "    \"panelId\": " + panelId + ",\n" +
                "    \"coreCode\": \"" + (panel.get("coreCode") != null ? panel.get("coreCode") : "null") + "\",\n" +
                "    \"coreName\": \"" + (panel.get("coreName") != null ? panel.get("coreName") : "null") + "\",\n" +
                "    \"finishCode\": \"" + (panel.get("finishCode") != null ? panel.get("finishCode") : "null") + "\",\n" +
                "    \"finishName\": \"" + (panel.get("finishName") != null ? panel.get("finishName") : "null") + "\",\n" +
                "    \"colourCode\": \"" + (panel.get("colourCode") != null ? panel.get("colourCode") : "null") + "\",\n" +
                "    \"colourName\": \"" + (panel.get("colourName") != null ? panel.get("colourName") : "null") + "\",\n" +
                "    \"colourImage\": \"" + (panel.get("colourImage") != null ? panel.get("colourImage") : "null") + "\",\n" +
                "    \"materialId\": \"" + (panel.get("materialId") != null ? panel.get("materialId") : "null") + "\",\n" +
                "    \"glassMaterialName\": " + (panel.get("glassMaterialName") != null ? "\"" + panel.get("glassMaterialName") + "\"" : "null") + ",\n" +
                "    \"glassColorCode\": " + (panel.get("glassColorCode") != null ? "\"" + panel.get("glassColorCode") + "\"" : "null") + ",\n" +
                "    \"glassColorName\": " + (panel.get("glassColorName") != null ? "\"" + panel.get("glassColorName") + "\"" : "null") + ",\n" +
                "    \"glassMaterialId\": " + (panel.get("glassMaterialId") != null ? "\"" + panel.get("glassMaterialId") + "\"" : "null") + "\n" +
                "}";

        // Log the formatted result
        logger.info("Formatted panel update string: {}", formattedString);
        return formattedString;
    }

    public Response addAccessories(String projectId, String floorId, String roomId,String unitEntryId,String categoryId, String subCategoryId, String moduleObjectId, List<String> shutterObjectIds, String moduleId,String dimension, String code, Map<String,String>token){

        String url = baseURl+"/api/v1.0/projects/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/unitEntries/"+unitEntryId+"/accessories";
        Map<String, String> accessoryData = getAccessories(unitEntryId,categoryId,subCategoryId, moduleId, dimension,code);
        String requestBody="";
        if (accessoryData.get("cabinateCode")!= null) {
            requestBody ="{\n" +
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
                    "            \"code\": "+ Integer.parseInt(accessoryData.get("cabinateCode"))+",\n" +  // Use the code from the accessoryData map\n" +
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
        }
        else{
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

//        System.out.println(requestBody);
        response = invokePutRequest(url, requestBody, token);
        Assert.assertEquals(200, response.getStatusCode());
   return response;
    }

    public Map<String, String> getAccessories(String zoneId, String categoryId, String subCategoryId, String moduleId, String dimension, String accesoryCode){
        Response response =  getZoneData(zoneId,categoryId,subCategoryId,moduleId,dimension);
        List<Map<String, Object>> cabinetAccessories = response.jsonPath().getList("data.getZoneData.graphqlModules[0].cabinetAccessories");
        List<Map<String, Object>>shutterAccessories = response.jsonPath().getList("data.getZoneData.graphqlModules[0].shuttersWithAccessories");
        Map<String, String> accessoriesData = new HashMap<>();

        boolean checkFlag = false;
        if (cabinetAccessories != null) {
            for (Map<String, Object> cabinetAccessory : cabinetAccessories){
                if (cabinetAccessory.get("code").toString().equals(accesoryCode)){
                    checkFlag = true;
                    accessoriesData.put("cabinateCode",cabinetAccessory.get("code").toString());
                    accessoriesData.put("cabinateIsEnabled", cabinetAccessory.get("isEnabled").toString());
                    accessoriesData.put("cabinateName", cabinetAccessory.get("name").toString());
                    accessoriesData.put("cabinateImgUrl", cabinetAccessory.get("imageUrl").toString());
                    accessoriesData.put("cabinateHtcMotion", cabinetAccessory.get("htcMotion").toString());
                    accessoriesData.put("cabinateHtcMake", cabinetAccessory.get("htcMake").toString());
                }
            }
        }
//        System.out.println(checkFlag);
        if (!checkFlag){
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
        return  accessoriesData;
    }


    public String internalSectionDimension(String width, String height, String depth, String moduleId, String side) {
        try {
            int intWidth = Integer.parseInt(width);
            double intHeight = Double.parseDouble(height);
            double intDepth = Double.parseDouble(depth);

            double sectionWidth;

            System.out.println("module  ID: " + moduleId + ", Side: " + side);
            System.out.println("Original Dimensions: " + width + " X " + height + " X " + depth);

            switch (moduleId) {
                case "12675":
                    switch (side) {
                        case "LEFT":
                        case "RIGHT":
                            sectionWidth = ((intWidth - (5 * 18)) / 2.0) * (2.0 / 3);
                            break;
                        case "MIDLEFT":
                        case "MIDRIGHT":
                            sectionWidth = ((intWidth - (5 * 18)) / 2.0) * (1.0 / 3);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;

                case "12674":
                    switch (side) {
                        case "LEFT":
                        case "RIGHT":
                            sectionWidth = ((intWidth - (5 * 18)) / 2.0) * (1.0 / 3);
                            break;
                        case "MIDLEFT":
                        case "MIDRIGHT":
                            sectionWidth = ((intWidth - (5 * 18)) / 2.0) * (2.0 / 3);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;

                case "12673":
                    switch (side) {
                        case "LEFT":
                        case "RIGHT":
                        case "MIDRIGHT":
                        case "MIDLEFT":
                            sectionWidth = ((intWidth - (5 * 18)) / 4.0);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;
                case "12672":
                case "12649":
                    switch (side) {
                        case "LEFT":
                        case "RIGHT":
                            sectionWidth = ((intWidth - (3 * 18)) / 2.0);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;

                case "12650":
                    switch (side) {
                        case "LEFT":
                        case "RIGHT":
                        case "MID":
                            sectionWidth = ((intWidth - (4 * 18)) / 2.0);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;

                case "12648":
                    switch (side) {
                        case "MID":
                            sectionWidth = (intWidth - 32.0);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;

                case "12647":
                    switch (side) {
                        case "LEFT":
                            sectionWidth = (intWidth - (3 * 18)) * (2.0 / 3);
                            break;
                        case "RIGHT":
                            sectionWidth = (intWidth - (3 * 18)) * (1.0 / 3);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;
                case "12646":
                    switch (side) {
                        case "RIGHT":
                            sectionWidth = (intWidth - (3 * 18)) * (2.0 / 3);
                            break;
                        case "LEFT":
                            sectionWidth = (intWidth - (3 * 18)) * (1.0 / 3);
                            break;
                        default:
                            sectionWidth = intWidth;
                            break;
                    }
                    break;

                default:
                    return String.format("%s X %s X %s", width, depth, height);
            }


            return String.format("%.0f X %.0f X %.0f", sectionWidth, intDepth, intHeight);
        } catch (NumberFormatException e) {
            System.err.println("Invalid input dimensions: " + e.getMessage());
            return "Invalid input dimensions";
        }
    }


    public  Response addInternalComponent(String projectId, String floorId, String roomId,String categoryId, String subCategoryId, String unitEntryId,String moduleObjectId, String moduleId,String internalId, String dimension,String section, Map<String, String> token) {

        Response internalDetails = getInternalsQuery(moduleId,dimension,section, categoryId, subCategoryId);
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

    public  Response addFixedInternalComponent(String projectId, String floorId, String roomId,String categoryId, String subCategoryId, String unitEntryId,String moduleObjectId, String moduleId,String internalId, String dimension,String section, Map<String, String> token) {

        Response internalDetails = getInternalsQuery(moduleId,dimension,section, categoryId, subCategoryId);
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitEntry/" + unitEntryId + "/addInternalComponent";
        List<Integer> internalIds = internalDetails.jsonPath().getList("data.getInternals.internalId");
        String[] dimensionParts = dimension.split(" X ");
        String height = dimensionParts[dimensionParts.length - 1];
        boolean flag = false;
        for (int intern : internalIds) {
            if (intern == Integer.parseInt(internalId)) {
                System.out.println(internalId);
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
                    + "    \"position\":{\"x\":0,\"y\":118,\"z\":0},"
                    + "    \"rotation\":{\"x\":0,\"y\":0,\"z\":0}"
                    + "  }"
                    + "]"
                    + "}";


            response = invokePostRequest(url, jsonPayload, token);
            System.out.println(jsonPayload);
            Assert.assertEquals(200, response.getStatusCode());
        }
        return response;
    }
    Map<String, Map<String, String>> internals = new HashMap<>();

    public ModuleService()  {
    internals.put("12672", Map.of(
            "LEFT", "15092",
            "RIGHT", "15093"
    ));
    internals.put("12673", Map.of(
            "LEFT", "15128",
            "RIGHT", "15129",
            "MIDRIGHT", "15131",
            "MIDLEFT", "15130"
    ));
    internals.put("12674", Map.of(
            "LEFT", "15198",
            "RIGHT", "15200",
            "MIDRIGHT", "15201",
            "MIDLEFT", "15199"
    ));
    internals.put("12675", Map.of(
            "LEFT", "15204",
            "RIGHT", "15205",
            "MIDRIGHT", "15207",
            "MIDLEFT", "15206"
    ));
    internals.put("12646", Map.of(
            "LEFT", "14899",
            "RIGHT", "14900"
    ));
    internals.put("12647", Map.of(
            "LEFT", "14917",
            "RIGHT", "14918"
    ));
    internals.put("12648", Map.of(
            "MID", "14935"
    ));
    internals.put("12649", Map.of(
            "LEFT", "14999",
            "RIGHT", "15000"
    ));
    internals.put("12650", Map.of(
            "LEFT", "15037",
            "RIGHT", "15038",
            "MID", "15039"
    ));
    internals.put("11692", Map.of(
            "MID", "14828"
    ));
    internals.put("11666", Map.of(
            "LEFT", "14752",
            "RIGHT", "14753"
    ));
    internals.put("11693", Map.of(
            "MID", "14828"
    ));
    internals.put("11694", Map.of(
            "MID", "14828"
    ));
}
    public Map<String, Map<String, String>> getInternals() {
        return internals;
    }

}


