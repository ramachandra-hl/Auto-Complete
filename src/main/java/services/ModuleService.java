package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.testng.Assert;
import payloadHelper.ModuleServicePayloadHelper;
import utils.UpdateJsons;
import utils.Utilities;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.*;
import static configurator.BaseClass.orderProfileType;
import static utils.PropertiesReader.baseURl;
import static utils.Utilities.cleanString;
import static utils.Utilities.getString;

public class ModuleService {
    private static final Logger logger = LogManager.getLogger(ModuleService.class);
    UpdateJsons updateJsons = new UpdateJsons();
    ModuleServicePayloadHelper moduleServicePayloadHelper = new ModuleServicePayloadHelper();
    Response response;
    SynapseService synapseService = new SynapseService();


    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String width, String depth, String height, Map<String, String> token) {
        Map<String, String> moduleData = new HashMap<>();
        moduleData.put("width", width);
        moduleData.put("depth", depth);
        moduleData.put("height", height);
        String modulePayloadPath = "payloads/addModule.json";
        updateJsons.updatePayloadFromMap(moduleData, modulePayloadPath);

        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, modulePayloadPath, token);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
        logger.info("Module with dimensions is successfully added");
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, JSONObject data, Map<String, String> token) {

        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", data, token);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response deleteCustomZone(String projectId, String floorId, String roomId, String zoneId, Map<String, String> token) {

        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/"+zoneId, token);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
        logger.info("zone is successfully deleted");
        return response;
    }

    public Response applyCarcassMaterial(String projectId, String floorId, String roomId, String uId, Map<String, String> payloadData, Map<String, String> token) {
        return response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/carcass", moduleServicePayloadHelper.carcassMaterialPayload(payloadData), token);
    }

    public void updateDimension(String projectId, String floorId, String roomId, String unitEntryId, String width, String length, String height, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.dimensionPayload(width, length, height);
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/dimension", payload, token);
        Assert.assertEquals(200, response.getStatusCode(), response.asPrettyString());
    }


    public Response updateCounterTopSkirting(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String zoneId, String moduleId, String skirtingType, String skirtingHeight, String skirtingWidth, String skirtingModuleId, Map<String, String> token) {
        Response updateSkirtingResponse = null;
        Response checkResponse = synapseService.checkWoodenSkirtingApplicable(categoryId, subCategoryId, zoneId, skirtingWidth, skirtingModuleId, moduleId);
        if (checkResponse.asPrettyString().equalsIgnoreCase("true")) {
            String payload = moduleServicePayloadHelper.counterTopSkirtingPayload(skirtingType, skirtingHeight, skirtingWidth, skirtingModuleId);
            updateSkirtingResponse = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitentry/" + zoneId + "/countertopskirting", payload, token);
            Assert.assertEquals(200, updateSkirtingResponse.getStatusCode(), updateSkirtingResponse.asPrettyString());
            System.out.println("skirting Updated");
        }
        return updateSkirtingResponse;
    }


    public Response applyCarcass(String projectId, String floorId, String roomId, String zoneId, String roomType, String categoryId, String subCategoryId, String moduleId, String dimension, String carcassCode, String moduleObjectId, String carcassColourId, Map<String, String> token) {
        Response getZoneDataRes = synapseService.getZoneData(roomType, zoneId, categoryId, subCategoryId, dimension, moduleId);
        List<Map<String, String>> carcassData = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").getFirst();
        String carcassName = "";
        for (Map<String, String> carcass : carcassData) {
            if (carcass.get("carcassCode").equalsIgnoreCase(carcassCode)) {
                carcassName = carcass.get("carcassName");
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


    public Response applyShutterMaterial(String projectId, String floorId, String roomId, String uId, Map<String, Object> payloadData, List<Map<String,String>> shutterAccessoriesData, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.createShutterMaterialPayload(payloadData, shutterAccessoriesData);
        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/shutterFascia", payload, token);
        Assert.assertEquals(200, response.getStatusCode(),response.asPrettyString());
        return response;
    }

    public Response updateShutterType(String projectId, String floorId, String roomId, String zoneId, String moduleObjectId, String finishCategory, String shutterSubTypeId, String designType,Map<String, String> token) {
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneId + "/updateShutterType";

        String payload = moduleServicePayloadHelper.updateShutterTypePayload(moduleObjectId, finishCategory, shutterSubTypeId, designType);
        Response response = invokePutRequest(url, payload, token);
        Assert.assertEquals(200, response.getStatusCode(), response.asPrettyString());
        logger.info("Shutter type updated successfully for module object ID: {}", moduleObjectId);
        return response;
    }

    public Response applyGroupPanel(String projectId, String floorId, String roomId, String uId, Map<String, Object> payloadData, List<Map<String,String>> groupPanelsData, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.groupPanelPayload(payloadData, groupPanelsData);
        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/groupPanel", payload, token);
        Assert.assertEquals(200, response.getStatusCode());
        return response;
    }

    public Response applyShutterKitchenDC(String projectId, String floorId, String roomId, String uid, String categoryId,
                                           String subCategoryId, String moduleId, String moduleObjectId,
                                           Map<String, Object> shutterDetails,
                                          List<Map<String, String>> shutterAccesoriesData,
                                           String roomType, String dimension,
                                           Map<String, String> token) {

        Response response = null;
        String designType = shutterDetails.getOrDefault("designName", "").toString();
        String finishCategory = null;
        String shutterSubTypeId = null;
        Response zoneDataRes = synapseService.getZoneData(roomType, uid, categoryId, subCategoryId, dimension, moduleId);
        List<Map<String, Object>> finishCategories = zoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.finishCategories[0]");
        outer:
        for (Map<String, Object> finishCategoryData : finishCategories) {
            finishCategory = finishCategoryData.get("finishName").toString();
            List<Map<String, Object>> shutterDesigns = (List<Map<String, Object>>) finishCategoryData.get("shutterDesigns");

            for (Map<String, Object> shutterDesign : shutterDesigns) {
                if (shutterDesign.get("name").toString().equalsIgnoreCase(designType)) {
                    shutterSubTypeId = shutterDesign.get("shutterSubTypeId").toString();
                    break outer; // exits both loops immediately
                }
            }
        }
       Response res = updateShutterType(projectId, floorId, roomId, uid, moduleObjectId, designType,finishCategory,shutterSubTypeId, token);
         shutterAccesoriesData = res.jsonPath().get("miqModules[0].shuttersWithAccessory");
        applyShutter(projectId, floorId, roomId, uid, categoryId, subCategoryId, moduleId, moduleObjectId, shutterAccesoriesData,null , shutterDetails, roomType, dimension, token);
        return response;
            }

    public Response applyShutter(String projectId, String floorId, String roomId, String uid, String categoryId,
                                 String subCategoryId, String moduleId, String moduleObjectId,
                                 List<Map<String, String>> shutterObjectData,
                                 List<Map<String, String>> groupPanelsData,
                                 Map<String, Object> shutterDetails,
                                 String roomType, String dimension,
                                 Map<String, String> token) {
        // Extract and validate required fields
        String shutterCoreCode = String.valueOf(shutterDetails.getOrDefault("shutterCoreCode", "")).trim();
        String shutterFinishCode = String.valueOf(shutterDetails.getOrDefault("shutterFinishCode", "")).trim();
        String shutterColourCode = String.valueOf(shutterDetails.getOrDefault("shutterColourCode", "")).trim();
        if (shutterCoreCode.isEmpty() || shutterFinishCode.isEmpty() || shutterColourCode.isEmpty()) {
            return null;
        }
        String shutterCategory = orderProfileType.equalsIgnoreCase("DC") ? "" : String.valueOf(shutterDetails.getOrDefault("shutterCategory", "")).trim();
        String component = shutterDetails.get("component") != null ? String.valueOf(shutterDetails.get("component")) : null;
        Map<String, Object> shutterDesignData = (Map<String, Object>) shutterDetails.get("shutterDesignData");

        // Get materials and data
        Response zoneDataRes = synapseService.getZoneData(roomType, uid, categoryId, subCategoryId, dimension, moduleId);
        List<Map<String, String>> applicableMaterials = new ArrayList<>();
        List<Map<String, String>> applicableShutterData = shutterObjectData;
        boolean isExposePanel = false;

        if (component == null) {
            applicableMaterials = zoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlShutters[0]");
        } else {
            Response wardrobeMaterialResponse = synapseService.getWardrobeMaterialData(moduleId, categoryId, subCategoryId);
            List<Map<String, String>> group25Materials = zoneDataRes.jsonPath().getList("data.getZoneData.group25Materials");
            List<Map<String, String>> visibleSideMaterials = wardrobeMaterialResponse.jsonPath().getList("data.getWardrobeMaterial.visibleSideMaterials");
            List<Map<String, String>> woodenMaterials = wardrobeMaterialResponse.jsonPath().getList("data.getWardrobeMaterial.woodenMaterials");
            for (Map<String, String> shutterData : shutterObjectData) {
                if (Utilities.equalsIgnoreCaseAndSpace(component, shutterData.get("shutterName"))) {
                    applicableMaterials = component.contains("25") ? group25Materials : woodenMaterials;
                    break;
                }
            }
            for (Map<String, String> groupPanel : groupPanelsData) {
                if (Utilities.equalsIgnoreCaseAndSpace(component, groupPanel.get("name"))) {
                    applicableMaterials = component.contains("25") ? group25Materials : visibleSideMaterials;
                    applicableShutterData = groupPanelsData;
                    isExposePanel = true;
                    break;
                }
            }
        }

        // Find material details
        String coreName = "", finishName = "", designType = "", finishCategory = "", finishType = "";
        for (Map<String, String> mat : applicableMaterials) {
            if (shutterCoreCode.equals(mat.get("shutterCoreCode")) && shutterFinishCode.equals(mat.get("shutterFinishCode"))) {
                coreName = mat.getOrDefault("shutterCoreName", "");
                finishName = mat.getOrDefault("shutterFinishName", "");
                designType = mat.getOrDefault("shutterDesignType", "");
                finishType = mat.getOrDefault("shutterFinishType", "");
                finishCategory = mat.getOrDefault("shutterFinishCategory", "");
                break;
            }
        }

        // Get color details
        Map<String, Object> shutterMap = new HashMap<>();
        Response colorRes = synapseService.getMaterialColor("shutter", shutterFinishCode);
        List<Map<String, Object>> colorList = colorRes.jsonPath().getList("data.getColour");
        if (false) {
            for (Map<String, Object> color : colorList) {
                if (shutterColourCode.equals(String.valueOf(color.get("colourId")))) {
                    shutterMap.put("shutterColourName", color.get("colourName"));
                    shutterMap.put("shutterColourImage", color.get("colourImage"));
                    shutterMap.put("shutterMaterialId", color.get("assetMaterialId"));
                    shutterMap.put("finishGroup", color.get("finishGroup"));
                    shutterMap.put("shutterColourCode", shutterColourCode);
                    break;
                }
            }
        }

        // Populate shutterMap
        shutterMap.put("shutterCoreCode", shutterCoreCode);
        shutterMap.put("shutterCoreName", coreName);
        shutterMap.put("shutterFinishCode", shutterFinishCode);
        shutterMap.put("shutterFinishName", finishName);
        shutterMap.put("shutterCategory", shutterCategory);
        shutterMap.put("moduleObjectId", moduleObjectId);
        shutterMap.put("designType", designType);
        shutterMap.put("finishType", finishType);
        shutterMap.put("finishCategory", finishCategory);
        shutterMap.put("component", component);
        shutterMap.put("shutterDesignData", shutterDesignData);
        shutterMap.put("glassColorCode","10234");
        shutterMap.put("glassColorName","Plain Mirror-DC");
        shutterMap.put("glassColorImage", "https://d2sy33g84bb5i8.cloudfront.net/materials/fe093301-89f9-4d10-9390-d6474190cd6f");
        shutterMap.put("glassMaterialId", "722db283-c0ab-42bd-8489-d29a9c13b378");
        shutterMap.put("glassMaterialName", "Plain Mirror-DC");
//        shutterMap.put("finishCategory",shutterDetails.get("finishCategory"));
//        shutterMap.put("designType","Aluminium");
//        shutterMap.put("shutterCategory",shutterCategory);

        // Call appropriate method
        Response response;
        if (isExposePanel) {
            response = applyGroupPanel(projectId, floorId, roomId, uid, shutterMap, applicableShutterData, token);
        } else {
            response = applyShutterMaterial(projectId, floorId, roomId, uid, shutterMap, applicableShutterData, token);
        }
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }




    public Response replaceInternalComponent(String pID, String fId, String rId, String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String unitEntryId, String internalId, String dimension, String section, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.replaceInternalPayload(moduleId, categoryId, subCategoryId, moduleObjectId, internalId, dimension, section);
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + pID + "/floors/" + fId + "/rooms/" + rId + "/unitEntries/" + unitEntryId + "/replaceModules", payload, token);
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

            Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
            logger.info("Internal accessories successfully added.");
            return response;
        } else {
            logger.warn("Internal accessory code not applicable: {}", internalCode);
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
                                                 String frameCode, String frameColorCode,Map<String, Object> designData, Map<String, String> token) {

        String url = baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId +
                "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/aluminiumshutters";

        Map<String, Object> multiPartShutterData = new HashMap<>();
        Map<String, Object> payloadData = new HashMap<>();

        // Build shutterIdsMap
        Map<String, Object> shutterIdsMap = new HashMap<>();
        for (Map.Entry<String, String> entry : shutterIds.entrySet()) {
            shutterIdsMap.put(entry.getKey(), Integer.parseInt(entry.getValue()));
        }

        if (!orderProfileType.equalsIgnoreCase("DC")) {
            // Get color material data
            Response colorResponse = synapseService.getMaterialColor("shutter", frameCode);
            List<Map<String, Object>> colours = colorResponse.jsonPath().getList("data.getColour");

            String frameColorName = "";
            String frameColourImage = "";
            String frameMaterialId = "";

            for (Map<String, Object> colourData : colours) {
                if (frameColorCode.equals(colourData.get("colourId").toString())) {
                    frameColorName = colourData.get("colourName").toString();
                    frameColourImage = colourData.get("colourImage").toString();
                    frameMaterialId = colourData.get("assetMaterialId").toString();
                    break;
                }
            }

            // Store color details for return
            Map<String, String> colorDetails = new HashMap<>();
            colorDetails.put("frameColorName", frameColorName);
            colorDetails.put("frameColourImage", frameColourImage);
            colorDetails.put("frameMaterialId", frameMaterialId);

            multiPartShutterData.put("frameCode", frameCode);
            multiPartShutterData.put("colorDetails", colorDetails);

            // Build payloadData map
            payloadData.put("frameCode", frameCode);
            payloadData.put("frameColorCode", frameColorCode);
            payloadData.put("frameColorName", frameColorName);
            payloadData.put("frameColourImage", frameColourImage);
            payloadData.put("frameMaterialId", frameMaterialId);
        }
        payloadData.put("moduleObjectId", moduleObjectId);
        payloadData.put("designData", designData != null ? designData : "{}");

        // Use the map-based aluminiumShutterPayload method
        String payload = moduleServicePayloadHelper.aluminiumShutterPayload(payloadData, shutterIdsMap);
        Response res = invokePostRequest(url, payload, token);
        Assert.assertEquals(200, res.getStatusCode(), res.asPrettyString());
        // Parse response and collect shutter info
        Map<String, Map<String, Object>> shutterDataMap = new HashMap<>();
        for (String side : shutterIds.keySet()) {
            String shutterPath = "wardrobeShutters." + side;

            Map<String, Object> shutterDetails = new HashMap<>();
            shutterDetails.put("shutterId", res.jsonPath().getString(shutterPath + ".objectId"));
            if (orderProfileType.equalsIgnoreCase("DC")) {
                shutterDetails.put("name", res.jsonPath().getString(shutterPath + ".frameName"));
            } else {
                shutterDetails.put("name", res.jsonPath().getString(shutterPath + ".name"));
            }

            shutterDetails.put("panels", res.jsonPath().getList(shutterPath + ".panels").get(0));
            shutterDataMap.put(side, shutterDetails);
        }

        logger.info("Extracted shutter data: {}", shutterDataMap);
        multiPartShutterData.put("shutters", shutterDataMap);

        return multiPartShutterData;
    }

    public Response multiPartShutter(String projectId, String floorId, String roomId, String unitEntryId, String moduleId, String categoryId, String subCategoryId,
                                     String moduleObjectId, Map<String, Object> shutterDetailsList, Map<String, String> token) {

        Response res;
        Map<String, Object> shuttersData;
        Map<String, String> shutterIds = new HashMap<>();
        Map<String, Object> designData = new HashMap<>();
        Map<String, Object> panelData = new HashMap<>();
         Map<String, Object> panelDataMap = new HashMap<>();


        String shutterCode = getString(shutterDetailsList, "shutterCode");
        String frameCode = getString(shutterDetailsList, "frameCode");
        String frameFinishCode = getString(shutterDetailsList, "frameFinishCode");
        String shutterCategory = getString(shutterDetailsList, "ShutterCategory");
        String frameColorCode = getString(shutterDetailsList, "frameColourCode");
        String side = getString(shutterDetailsList, "shutterSide");
        designData = (Map<String, Object>) shutterDetailsList.get("shutterDesignData");
        String panelIds = getString(shutterDetailsList, "panelIds");
        String panelCoreCode = getString(shutterDetailsList, "panelCoreCode");
        String panelFinishCode = getString(shutterDetailsList, "panelFinishCode");
        String panelColorCode = getString(shutterDetailsList, "panelColourCode");


        if (shutterCode == null) throw new IllegalArgumentException("shutterCode is required");
        shutterCode = shutterCode.replaceAll("[{} ]", "");
        String[] pairs = shutterCode.split(",");
        for (String pair : pairs) {
            String[] kv = pair.split("=");
            if (kv.length == 2) {
                shutterIds.put(kv[0], kv[1]);
            }
        }

        // Get Shutter Details
        shuttersData = aluminiumShutters(projectId, floorId, roomId, unitEntryId, moduleObjectId, shutterIds, frameCode, frameColorCode, designData, token);
        if (frameFinishCode == null || frameColorCode == null) {
            throw new IllegalStateException("frameCode or frameColorCode is null. Cannot proceed with multiPartShutter.");
        }
        if (orderProfileType.equalsIgnoreCase("DC")) {
            Response colorResponse = synapseService.getMaterialColor("shutter", frameFinishCode);
            List<Map<String, Object>> colours = colorResponse.jsonPath().getList("data.getColour");
            String frameColorName = "";
            String frameColourImage = "";
            String frameMaterialId = "";
            for (Map<String, Object> colourData : colours) {
                if (frameColorCode.equals(String.valueOf(colourData.get("colourId")))) {
                    frameColorName = String.valueOf(colourData.get("colourName"));
                    frameColourImage = String.valueOf(colourData.get("colourImage"));
                    frameMaterialId = String.valueOf(colourData.get("assetMaterialId"));
                    break;
                }
            }
            Map<String, String> colorDetails = new HashMap<>();
            colorDetails.put("frameColorName", frameColorName);
            colorDetails.put("frameColourImage", frameColourImage);
            colorDetails.put("frameMaterialId", frameMaterialId);
            shuttersData.put("frameCode", frameCode);
            shuttersData.put("colorDetails", colorDetails);
            panelData.put("colourCode", panelColorCode);
            panelData.put("coreCode", panelCoreCode);
            panelData.put("finishCode", panelFinishCode);
            panelData.put("panelId", panelIds);
            Response panelcolorResponse = synapseService.getMaterialColor("shutter", panelFinishCode);
            List<Map<String, Object>> panelColours = panelcolorResponse.jsonPath().getList("data.getColour");
            for (Map<String, Object> colourData : panelColours) {
                if (frameColorCode.equals(String.valueOf(colourData.get("colourId")))) {
                    panelData.put("colourName", String.valueOf(colourData.get("colourName")));
                    panelData.put("colourImage", String.valueOf(colourData.get("colourImage")));
                    panelData.put("materialId", String.valueOf(colourData.get("assetMaterialId")));
                    break;
                }
            }
            Response wardrobeMaterialDataResponse = synapseService.getWardrobeMaterialData(moduleId, categoryId, subCategoryId);
            List<Map<String, String>> multipartShutterMaterials = wardrobeMaterialDataResponse.jsonPath().getList("data.getWardrobeMaterial.multiPartShutterMaterials");
            for (Map<String, String> material : multipartShutterMaterials) {
                if (panelCoreCode != null && panelFinishCode != null
                        && panelCoreCode.equals(material.get("shutterCoreCode"))
                        && panelFinishCode.equals(material.get("shutterFinishCode"))) {
                    panelData.put("coreName", material.get("shutterCoreName"));
                    panelData.put("finishName", material.get("shutterFinishName"));
                    break;
                }
            }
        }
        String shutterObjectIdLeft = null;
        String shutterObjectIdRight = null;
        String frameNameLeft = null;
        String frameNameRight = null;
        Map<String, Object> shutters = (Map<String, Object>) shuttersData.get("shutters");
        // Combine left/right panel logic
        for (String sideKey : new String[]{"LEFT", "RIGHT"}) {
            if (shutters != null && shutters.containsKey(sideKey)) {
                Map<String, Object> shutterMap = (Map<String, Object>) shutters.get(sideKey);
                String shutterObjectId = cleanString(shutterMap.get("shutterId").toString());
                String frameName = cleanString(shutterMap.get("name").toString());
                List<Map<String, Object>> panelsList = (List<Map<String, Object>>) shutterMap.get("panels");
                if (panelsList == null) continue;
                for (Map<String, Object> panel : panelsList) {
                    if (panel.containsKey("panelID") && String.valueOf(panel.get("panelID")).equalsIgnoreCase(panelIds)) {
                        List<Map<String, Object>> panelDataList = new ArrayList<>();
                        panelDataList.add(panelData);
                        panelDataMap.put(sideKey.toLowerCase() + "Panels", panelDataList);
                        if (sideKey.equalsIgnoreCase("LEFT")) {
                            shutterObjectIdLeft = shutterObjectId;
                            frameNameLeft = frameName;
                        } else {
                            shutterObjectIdRight = shutterObjectId;
                            frameNameRight = frameName;
                        }
                    }
                }
            }
        }
        // Extract additional frame details
        Map<String, String> colorDetails = (Map<String, String>) shuttersData.get("colorDetails");
        String frameColorName = colorDetails.get("frameColorName");
        String frameColourImage = colorDetails.get("frameColourImage");
        String frameMaterialId = colorDetails.get("frameMaterialId");
        // Generate the JSON payload using the helper method
        String jsonPayload = moduleServicePayloadHelper.getMultiPartShutterPayload(
                moduleObjectId, shutterCategory, frameFinishCode, frameColorName, frameColorCode,
                frameColourImage, frameMaterialId, shutterObjectIdLeft, frameNameLeft,
                shutterObjectIdRight, frameNameRight, panelDataMap
        );
        String url = baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId +
                "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/material/multiPartShutter";
        res = invokePutRequest(url, jsonPayload, token);
        Assert.assertEquals(200, res.getStatusCode(), res.asPrettyString());
        return res;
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

    public Map<String, String> getAccessories(String roomType, String zoneId, String categoryId, String subCategoryId, String moduleId, String dimension, String accesoryCode) {
        Response response = synapseService.getZoneData(roomType, zoneId, categoryId, subCategoryId, moduleId, dimension);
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

    public void applyCarcassForModule(String projectId, String floorId, String roomId, String zoneId, String roomType, String categoryId, String subCategoryId, String moduleId, String carcassCode, String moduleObjectId, String carcassColour, String dimension,String isCarcass, Map<String, String> token) {
        if (isCarcass.equalsIgnoreCase("TRUE")) {
            System.out.println("Applying colour for carcass: " + carcassColour);
            Response carcassResponse = applyCarcass(projectId, floorId, roomId, zoneId, roomType, categoryId, subCategoryId, moduleId, dimension, carcassCode, moduleObjectId, carcassColour, token);
            if (carcassResponse.getStatusCode() == 200) {
                logger.info("Carcass applied successfully.");
            } else {
                logger.error("Failed to apply carcass. Status code: {}", carcassResponse.getStatusCode());
            }
        }
    }
    public void addAccessoriesToKitchenModule(String projectId, String floorId, String roomId, String zoneId,String categoryId, String subCategoryId, String moduleObjectId, List<String> shutterObjectId, String moduleId,
                                              String dimension, String accessoryCode, String roomType, String isAccessories, Map<String, String> token) {
        if (roomType.equalsIgnoreCase("Kitchen") && isAccessories.equalsIgnoreCase("TRUE")) {
            Response response = addAccessories(projectId, floorId, roomId, zoneId, "Kitchen", categoryId, subCategoryId,
                    moduleObjectId, shutterObjectId, moduleId, dimension, accessoryCode, token);
            if (response.getStatusCode() == 200) {
                logger.info("Accessories added Successfully");
            } else {
                logger.error("Failed to Add Accessories to the Module {}", response.getStatusCode());
            }
        }
    }
    public void applyShutterForModule(String projectId, String floorId, String roomId, String zoneId, String categoryId,
                                      String subCategoryId, String moduleId, String moduleObjectId, List<Map<String, String>> shutterObjectId,
                                      List<Map<String, String>> groupPanelsData, Map<String, Object> shutterDetailsList, String roomType, String dimension,
                                      String shutterCategory, String isShutter, Map<String, String> token) {
        if (!isShutter.equalsIgnoreCase("TRUE")) return;
        if (orderProfileType.equalsIgnoreCase("DC")) {
            if (roomType.equalsIgnoreCase("Kitchen")) {
                applyShutterKitchenDC(projectId, floorId, roomId, zoneId, categoryId, subCategoryId, moduleId, moduleObjectId, shutterDetailsList,shutterObjectId, roomType, dimension, token);
            } else {
                applyShutterMaterialsForDC(projectId, floorId, roomId, zoneId, categoryId, subCategoryId, moduleId, moduleObjectId, shutterObjectId, groupPanelsData, shutterDetailsList, roomType, dimension, token);
            }
        }else {
            String componentStr = shutterDetailsList.get("components").toString();
            List<String> components = componentStr != null ? Utilities.parseStringList(componentStr) : new ArrayList<>();

            if (components.isEmpty()) {
                // No components specified, single call
                Response shutterResponse = null;
                if ("WOODEN".equalsIgnoreCase(shutterCategory)) {
                    shutterResponse = applyShutter(projectId, floorId, roomId, zoneId, categoryId, subCategoryId,
                            moduleId, moduleObjectId, shutterObjectId, groupPanelsData, shutterDetailsList, roomType, dimension, token);
                } else if ("ALUMINIUM".equalsIgnoreCase(shutterCategory)) {
                    shutterResponse = multiPartShutter(projectId, floorId, roomId, zoneId, moduleId, categoryId, subCategoryId, moduleObjectId, shutterDetailsList, token);
                } else {
                    logger.error("Unknown shutter category: {}", shutterCategory);
                    return;
                }
                if (shutterResponse != null && shutterResponse.getStatusCode() == 200) {
                    logger.info("Shutter applied successfully for component: {}", moduleObjectId);
                } else if (shutterResponse != null) {
                    logger.error("Failed to apply shutter for component {}. Status code: {}", moduleObjectId, shutterResponse.getStatusCode());
                } else {
                    logger.error("Shutter response is null for component: {}", moduleObjectId);
                }
                return;
            }
            // Multiple components
            List<String> shutterCoreCodes = Utilities.parseStringList(String.valueOf(shutterDetailsList.getOrDefault("ShutterCoreCode", "")));
            List<String> shutterFinishCodes = Utilities.parseStringList(String.valueOf(shutterDetailsList.getOrDefault("ShutterFinishCode", "")));
            List<String> colorCodes = Utilities.parseStringList(String.valueOf(shutterDetailsList.getOrDefault("ShutterColourCode", "")));
            for (int i = 0; i < components.size(); i++) {
                Map<String, Object> individualShutterDetails = new HashMap<>();
                individualShutterDetails.put("ShutterCoreCode", shutterCoreCodes.get(i));
                individualShutterDetails.put("ShutterFinishCode", shutterFinishCodes.get(i));
                individualShutterDetails.put("ShutterColourCode", colorCodes.get(i));
                individualShutterDetails.put("component", components.get(i));
                individualShutterDetails.put("ShutterCategory", shutterCategory);
                logger.info("Started to apply Shutter material for component: {}", components.get(i));
                Response shutterResponse = null;
                if ("WOODEN".equalsIgnoreCase(shutterCategory)) {
                    shutterResponse = applyShutter(projectId, floorId, roomId, zoneId, categoryId, subCategoryId,
                            moduleId, moduleObjectId, shutterObjectId, groupPanelsData, individualShutterDetails, roomType, dimension, token);
                } else if ("ALUMINIUM".equalsIgnoreCase(shutterCategory)) {
                    shutterResponse = multiPartShutter(projectId, floorId, roomId, zoneId, moduleId, categoryId, subCategoryId, moduleObjectId, individualShutterDetails, token);
                }
                if (shutterResponse != null && shutterResponse.getStatusCode() == 200) {
                    logger.info("Shutter applied successfully for component: {}", components.get(i));
                } else if (shutterResponse != null) {
                    logger.error("Failed to apply shutter for component {}. Status code: {}", components.get(i), shutterResponse.getStatusCode());
                } else {
                    logger.error("Shutter response is null for component: {}", components.get(i));
                }
            }
        }
        }

    public void applyShutterMaterialsForDC(String projectId, String floorId, String roomId, String zoneId, String categoryId, String subCategoryId,
                                                String moduleId, String moduleObjectId, List<Map<String, String>> shutterObjectData,
                                                List<Map<String, String>> groupPanelsData, Map<String, Object> shutterDetailsList,
                                                String roomType, String dimension, Map<String, String> token) {
        Response ShutterDesignresponse = synapseService.getShutterDesignData(moduleId, dimension);
        List<Map<String, Object>> shutterDesigns = ShutterDesignresponse.jsonPath().getList("data.getWardrobeShutterDesigns");
        Map<String, String> shutterDesignData = new HashMap<>();
        for (Map<String, Object> design : shutterDesigns) {
            String wardrobeShutterType = String.valueOf(design.get("wardrobeShutterType"));
            shutterDesignData.put("finishCategory", String.valueOf(design.get("finishCategory")));
            shutterDesignData.put("finishType", String.valueOf(design.get("finishType")));
            shutterDesignData.put("designName", String.valueOf(design.get("designName")));
            shutterDesignData.put("shutterImage", String.valueOf(design.get("shutterImage")));
            shutterDetailsList.put("shutterDesignData", shutterDesignData);
            if ("WOODEN".equalsIgnoreCase(wardrobeShutterType)) {
                applyShutter(projectId, floorId, roomId, zoneId, categoryId, subCategoryId,
                        moduleId, moduleObjectId, shutterObjectData, groupPanelsData, shutterDetailsList, roomType, dimension, token);
            } else if ("ALUMINIUM".equalsIgnoreCase(wardrobeShutterType)) {
                List<Map<String, Object>> shutterData = (List<Map<String, Object>>) design.get("shutterData");
                Map<String, Integer> sectionIdMap = new HashMap<>();
                for (Map<String, Object> item : shutterData) {
                    sectionIdMap.put(String.valueOf(item.get("applicableSection")), (Integer) item.get("id"));
                }
                String shutterIds = sectionIdMap.toString().replaceAll(" ", "");
                shutterDetailsList.put("shutterCode", shutterIds);
                shutterDetailsList.put("shutterCategory", wardrobeShutterType);
                try {
                    Response response = multiPartShutter(projectId, floorId, roomId, zoneId, moduleId, categoryId, subCategoryId, moduleObjectId, shutterDetailsList, token);
                    if (response != null && response.getStatusCode() == 200) {
                        logger.info("Aluminium shutter applied successfully.");
                    } else {
                        logger.error("Failed to apply aluminium shutter. Status code: {}", response != null ? response.getStatusCode() : "null");
                    }
                } catch (Exception e) {
                    logger.error("Error applying aluminium shutter: {}", e.getMessage());
                }
            } else {
                logger.error("Unknown wardrobe shutter type: {}", wardrobeShutterType);
            }
            break;
        }
    }

    public void processWardrobeComponents(String projectId, String floorId, String roomId, String zoneId,String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String internalId,
                                          String internalWidth, String internalDepth, String internalHeight, String accessoryCode, String roomType, String isInternals, Map<String,String> token) {
        if (isInternals.equalsIgnoreCase("TRUE")) {
            Response internalResponse;

            if (internalId != null) {
                logger.info("Handling wardrobe specific operations for module ID: {}", moduleId);
                Map<String, String> internalDetails = synapseService.getInternalDetails(internalId);
                String section = internalDetails.get("applicableSections");
                String sectionDimension = internalDetails.get("sectionDimension");

                if (subCategoryId.equals("10101") || subCategoryId.equals("10038") || subCategoryId.equals("10100") || subCategoryId.equals("10077")) {
                    internalResponse = addInternalComponent(projectId, floorId, roomId, categoryId, subCategoryId, zoneId,
                            moduleObjectId, moduleId, internalId, sectionDimension, section, token);
                } else {
                    internalResponse = replaceInternalComponent(projectId, floorId,roomId, moduleId, categoryId, categoryId,
                            moduleObjectId, zoneId, internalId, section, sectionDimension, token);
                }

                if (internalResponse.getStatusCode() == 200) {
                    logger.info("Internal component added successfully.");
                    String wardrobeInternalId = getWardrobeInternalId(internalResponse, internalId);

                    if (accessoryCode != null) {
                        Response internAccessResponse = addInternalAccessories(projectId, floorId, roomId, categoryId, subCategoryId,
                                internalWidth, internalDepth, internalHeight, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessoryCode, token);
                        if (internAccessResponse.getStatusCode() == 200) {
                            logger.info("Internal accessories added successfully.");
                        } else {
                            logger.error("Failed to add internal accessories. Status code: {}", internAccessResponse.getStatusCode());
                        }
                    }
                } else {
                    logger.error("Failed to add internal component. Status code: {}", internalResponse.getStatusCode());
                }
            }
        }
    }

    }


