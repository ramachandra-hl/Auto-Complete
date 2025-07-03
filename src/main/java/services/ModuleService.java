package services;

import io.restassured.response.Response;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.JSONObject;
import org.testng.Assert;
import payloadHelper.ModuleServicePayloadHelper;
import utils.UpdateJsons;
import utils.Utilities;

import java.util.*;

import static configurator.ApiService.*;
import static configurator.BaseClass.orderProfileType;
import static utils.PropertiesReader.baseURl;
import static utils.Utilities.*;

public class ModuleService {
    private static final Logger logger = LogManager.getLogger(ModuleService.class);

    UpdateJsons updateJsons = new UpdateJsons();
    ModuleServicePayloadHelper moduleServicePayloadHelper = new ModuleServicePayloadHelper();
    Response response;
    SynapseService synapseService = new SynapseService();

    public Response addCustomZone(String projectId, String floorId, String roomId, JSONObject data, Map<String, String> token) {

        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", data, token);
        Assert.assertEquals(response.statusCode(), 200, response.asPrettyString());
        logger.info("Custom zone is successfully added");
        return response;
    }

    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String width, String depth, String height, Map<String, String> token) {
        Map<String, String> moduleData = new HashMap<>();
        moduleData.put("width", width);
        moduleData.put("depth", depth);
        moduleData.put("height", height);
        String modulePayloadPath = "payloads/addModule.json";
        updateJsons.updatePayloadFromMap(moduleData, modulePayloadPath);

        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, modulePayloadPath, token);
        Assert.assertEquals(response.statusCode(), 200, response.asPrettyString());
        logger.info("Module with dimensions is successfully added");
        return response;
    }

    public void updateDimension(String projectId, String floorId, String roomId, String unitEntryId, String width, String length, String height, Map<String, String> token) {
        String payload = moduleServicePayloadHelper.dimensionPayload(width, length, height);
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntryId + "/dimension", payload, token);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
    }


    public Response deleteCustomZone(String projectId, String floorId, String roomId, String zoneId, Map<String, String> token) {

        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + zoneId, token);
        Assert.assertEquals(response.statusCode(), 200, response.asPrettyString());
        logger.info("zone is successfully deleted");
        return response;
    }

    public void applyCarcassForModule(String projectId, String floorId, String roomId, String zoneId, String roomType, String categoryId, String subCategoryId, String moduleId, String carcassCode, String moduleObjectId, String carcassColour, String dimension, String isCarcass, Map<String, String> token) {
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
        Assert.assertEquals(applyCarcasMaterialResponse.getStatusCode(), 200);
        return applyCarcasMaterialResponse;
    }

    public Response applyCarcassMaterial(String projectId, String floorId, String roomId, String uId, Map<String, String> payloadData, Map<String, String> token) {
        return response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/carcass", moduleServicePayloadHelper.carcassMaterialPayload(payloadData), token);
    }


    public void applyShutterForModule(
            String projectID, String floorID, String currentRoomId, String currentZoneId,
            String categoryId, String subCategoryId, String moduleIdFromInput, String miqModuleObjectId,
            List<Map<String, String>> miqModulesShutterWithAccessory, List<Map<String, String>> miqModulesGroupsPanels,
            Map<String, Object> shutterDetailsListFromInput, String roomType, String dimension,
            String shutterCategoryFromInput, String isShutter, Map<String, String> token
    ) {
        if (!"TRUE".equalsIgnoreCase(isShutter)) return;

        if ("DC".equalsIgnoreCase(orderProfileType)) {
            if ("Kitchen".equalsIgnoreCase(roomType)) {
                applyShutterForKitchenInDC(projectID, floorID, currentRoomId, currentZoneId, categoryId, subCategoryId, moduleIdFromInput, miqModuleObjectId, shutterDetailsListFromInput, miqModulesShutterWithAccessory, roomType, dimension, token);
            } else {
                applyShutterMaterialsForDC(projectID, floorID, currentRoomId, currentZoneId, categoryId, subCategoryId, moduleIdFromInput, miqModuleObjectId, miqModulesShutterWithAccessory, miqModulesGroupsPanels, shutterDetailsListFromInput, roomType, dimension, token);
            }
            return;
        }
        Response shutterResponse = handleBySingleComponent(projectID, floorID, currentRoomId, currentZoneId, categoryId, subCategoryId, moduleIdFromInput, miqModuleObjectId, miqModulesShutterWithAccessory, miqModulesGroupsPanels, shutterDetailsListFromInput, roomType, dimension, shutterCategoryFromInput, token);
        logShutterResponse(shutterResponse, miqModuleObjectId);

    }


    private Response handleBySingleComponent(
            String projectID, String floorID, String currentRoomId, String currentZoneId, String categoryId, String subCategoryId,
            String moduleIdFromInput, String miqModuleObjectId, List<Map<String, String>> miqModulesShutterWithAccessory,
            List<Map<String, String>> miqModulesGroupsPanels, Map<String, Object> shutterDetailsListFromInput,
            String roomType, String dimension, String shutterCategoryFromInput, Map<String, String> token

    ) {
        if ("WOODEN".equalsIgnoreCase(shutterCategoryFromInput)) {
            return applyShutter(projectID, floorID, currentRoomId, currentZoneId, categoryId, subCategoryId, moduleIdFromInput, miqModuleObjectId, miqModulesShutterWithAccessory, miqModulesGroupsPanels, shutterDetailsListFromInput, roomType, dimension, token);
        } else if ("ALUMINIUM".equalsIgnoreCase(shutterCategoryFromInput)) {
            return multiPartShutter(projectID, floorID, currentRoomId, currentZoneId, moduleIdFromInput, categoryId, subCategoryId, miqModuleObjectId, shutterDetailsListFromInput, token);
        } else {
            logger.error("Unknown shutter category: {}", shutterCategoryFromInput);
            return null;
        }
    }


    public void applyShutterForKitchenInDC(String projectID, String floorID, String currentRoomId, String currentZoneId, String categoryId,
                                           String subCategoryId, String moduleIdFromInput, String miqModuleObjectId,
                                           Map<String, Object> shutterDetailsListFromInput,
                                           List<Map<String, String>> miqModulesShutterWithAccessory,
                                           String roomType, String dimension,
                                           Map<String, String> token) {

        String finishCategoryName = String.valueOf(shutterDetailsListFromInput.getOrDefault("finishCategoryName", ""));
        String shutterTypeName = String.valueOf(shutterDetailsListFromInput.getOrDefault("shutterDesignsName", ""));
        String finishCategory = null;
        String shutterSubTypeId = null;

        Response zoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleIdFromInput);
        List<Map<String, Object>> finishCategories = zoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.finishCategories");

        outer:
        for (Map<String, Object> finishCategoryData : finishCategories) {
            String currentFinishCategory = String.valueOf(finishCategoryData.get("finishName"));
            if (!currentFinishCategory.equalsIgnoreCase(finishCategoryName)) {
                continue;
            }

            List<Map<String, Object>> shutterDesigns = (List<Map<String, Object>>) finishCategoryData.get("shutterDesigns");
            if (shutterDesigns == null) continue;

            for (Map<String, Object> shutterDesign : shutterDesigns) {
                String currentShutterName = String.valueOf(shutterDesign.get("name"));
                if (currentShutterName.equalsIgnoreCase(shutterTypeName)) {
                    finishCategory = currentFinishCategory;
                    shutterSubTypeId = String.valueOf(shutterDesign.get("shutterSubTypeId"));
                    break outer;
                }
            }
        }

        Response shutterTypeResponse = updateShutterType(projectID, floorID, currentRoomId, currentZoneId, miqModuleObjectId, shutterTypeName, finishCategory, shutterSubTypeId, token);

        List<Map<String, String>> shuttersWithAccessory = shutterTypeResponse.jsonPath().getList("miqModules[0].shuttersWithAccessory");
        if (shuttersWithAccessory != null) {
            miqModulesShutterWithAccessory = shuttersWithAccessory;
        }

        applyShutter(projectID, floorID, currentRoomId, currentZoneId, categoryId, subCategoryId, moduleIdFromInput, miqModuleObjectId,
                miqModulesShutterWithAccessory, null, shutterDetailsListFromInput, roomType, dimension, token);
    }

    public Response updateShutterType(String projectId, String floorId, String roomId, String zoneId, String moduleObjectId, String finishCategory, String shutterSubTypeId, String designType, Map<String, String> token) {
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneId + "/updateShutterType";

        String payload = moduleServicePayloadHelper.updateShutterTypePayload(moduleObjectId, finishCategory, shutterSubTypeId, designType);
        Response response = invokePutRequest(url, payload, token);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
        logger.info("Shutter type updated successfully for module object ID: {}", moduleObjectId);
        return response;
    }


    public void applyShutterMaterialsForDC(
            String projectID, String floorID, String currentRoomId, String currentZoneId, String categoryId, String subCategoryId,
            String moduleIdFromInput, String miqModuleObjectId, List<Map<String, String>> miqModulesShutterWithAccessory,
            List<Map<String, String>> miqModulesGroupsPanels, Map<String, Object> shutterDetailsListFromInput,
            String roomType, String dimension, Map<String, String> token) {

        String finishCategory = (String) shutterDetailsListFromInput.get("finishCategory");
        String finishType = (String) shutterDetailsListFromInput.get("finishType");
        String finishSubType = (String) shutterDetailsListFromInput.get("finishSubType");
        String designName = (String) shutterDetailsListFromInput.get("designName");

        Response shutterDesignResponse = synapseService.getShutterDesignData(moduleIdFromInput, dimension);
        List<Map<String, Object>> shutterDesigns = shutterDesignResponse.jsonPath().getList("data.getWardrobeShutterDesigns");

        boolean found = false;
        for (Map<String, Object> design : shutterDesigns) {

            if (equalsIgnoreCaseOrNull(finishCategory, design.get("finishCategory")) &&
                    equalsIgnoreCaseOrNull(finishType, design.get("finishType")) &&
                    equalsIgnoreCaseOrNull(finishSubType, design.get("finishSubType")) &&
                    equalsIgnoreCaseOrNull(designName, design.get("designName"))) {

                Map<String, String> shutterDesignData = new HashMap<>();
                shutterDesignData.put("finishCategory", String.valueOf(design.get("finishCategory")));
                shutterDesignData.put("finishType", String.valueOf(design.get("finishType")));
                shutterDesignData.put("finishSubType", String.valueOf(design.get("finishSubType")));
                shutterDesignData.put("designName", String.valueOf(design.get("designName")));
                shutterDesignData.put("shutterImage", String.valueOf(design.get("shutterImage")));
                shutterDetailsListFromInput.put("shutterDesignData", shutterDesignData);

                List<Map<String, Object>> shutterData = (List<Map<String, Object>>) design.get("shutterData");
                Map<String, Integer> sectionIdMap = new HashMap<>();
                for (Map<String, Object> item : shutterData) {
                    sectionIdMap.put(String.valueOf(item.get("applicableSection")), (Integer) item.get("id"));
                }
                String shutterIds = sectionIdMap.toString().replaceAll(" ", "");
                shutterDetailsListFromInput.put("shutterCode", shutterIds);
                shutterDetailsListFromInput.put("shutterCategory", String.valueOf(design.get("wardrobeShutterType")));

                try {
                    Response response = multiPartShutter(projectID, floorID, currentRoomId, currentZoneId, moduleIdFromInput, categoryId, subCategoryId, miqModuleObjectId, shutterDetailsListFromInput, token);
                    if (response != null && response.getStatusCode() == 200) {
                        logger.info("Shutter applied successfully.");
                    } else {
                        logger.error("Failed to apply shutter. Status code: {}", response != null ? response.getStatusCode() : "null");
                    }
                } catch (Exception e) {
                    logger.error("Error applying shutter: {}", e.getMessage());
                }
                found = true;
                break;
            }
        }

        if (!found) {
            logger.error("No matching shutter design found for given parameters: finishCategory={}, finishType={}, finishSubType={}, designName={}",
                    finishCategory, finishType, finishSubType, designName);
        }
    }


    public Response applyShutter(String projectID, String floorID, String currentRoomId, String currentZoneId, String categoryId,
                                 String subCategoryId, String moduleIdFromInput, String miqModuleObjectId,
                                 List<Map<String, String>> miqModulesShutterWithAccessory,
                                 List<Map<String, String>> miqModulesGroupsPanels,
                                 Map<String, Object> shutterDetailsListFromInput,
                                 String roomType, String dimension,
                                 Map<String, String> token) {

        String shutterCoreCode = String.valueOf(shutterDetailsListFromInput.getOrDefault("shutterCoreCode", "")).trim();
        String shutterFinishCode = String.valueOf(shutterDetailsListFromInput.getOrDefault("shutterFinishCode", "")).trim();
        String shutterColourCode = String.valueOf(shutterDetailsListFromInput.getOrDefault("shutterColourCode", "")).trim();

        if (!Objects.equals(orderProfileType, "DC")) {
            if (shutterCoreCode.isEmpty() || shutterFinishCode.isEmpty() || shutterColourCode.isEmpty()) {
                return null;
            }
        }

        Response zoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleIdFromInput);

        Map<String, List<Map<String, String>>> applicableMaterialForAllComponent = new HashMap<>();
        Map<String, List<Map<String, String>>> applicableMaterialForAllGroupPanels = new HashMap<>();

        Response wardrobeMaterialResponse = synapseService.getWardrobeMaterialData(moduleIdFromInput, categoryId, subCategoryId);
        List<Map<String, String>> group25Materials = zoneDataRes.jsonPath().getList("data.getZoneData.group25Materials");
        List<Map<String, String>> visibleSideMaterials = wardrobeMaterialResponse.jsonPath().getList("data.getWardrobeMaterial.visibleSideMaterials");
        List<Map<String, String>> woodenMaterials = wardrobeMaterialResponse.jsonPath().getList("data.getWardrobeMaterial.woodenMaterials");

        for (Map<String, String> shutterData : miqModulesShutterWithAccessory) {
            String shutterObjectId = shutterData.get("objectId");
            String shutterName = shutterData.get("shutterName");
            System.out.println("shutterName -> " + shutterName + " And Its Object ID:  " + shutterObjectId);
            if (shutterName != null) {
                List<Map<String, String>> materialList = shutterName.contains("25") ? group25Materials : woodenMaterials;
                applicableMaterialForAllComponent.put(shutterObjectId, materialList);
            }
        }

        for (Map<String, String> groupPanel : miqModulesGroupsPanels) {
            String groupPanelId = groupPanel.get("groupPanelId");
            String panelName = groupPanel.get("name");
            System.out.println("Group Panel Name -> " + panelName + " And Its Object ID :" + groupPanelId);
            if (panelName != null) {
                List<Map<String, String>> materialList = panelName.contains("25") ? group25Materials : visibleSideMaterials;
                applicableMaterialForAllGroupPanels.put(groupPanelId, materialList);
            }
        }

        Map<String, Map<String, String>> materialDetailsForComponents =
                buildMaterialDetailsForComponents(applicableMaterialForAllComponent, "accessoryComponent", shutterCoreCode, shutterFinishCode, shutterColourCode);
        Map<String, Map<String, String>> materialDetailsForGroupPanels =
                buildMaterialDetailsForComponents(applicableMaterialForAllGroupPanels, "groupPanelsComponent", shutterCoreCode, shutterFinishCode, shutterColourCode);

        System.out.println("Components material map size: " + materialDetailsForComponents.size());
        System.out.println("GroupPanels material map size: " + materialDetailsForGroupPanels.size());

        Response response = null;

        if (!materialDetailsForComponents.isEmpty()) {

            Response shutterRes = applyShutterMaterial(projectID, floorID, currentRoomId, currentZoneId,
                    materialDetailsForComponents, miqModuleObjectId, token);
            Assert.assertEquals(shutterRes.getStatusCode(), 200, "Shutter material application failed");
            response = shutterRes;
        }

        if (!materialDetailsForGroupPanels.isEmpty()) {
            Response groupPanelRes = applyGroupPanel(projectID, floorID, currentRoomId, currentZoneId,
                    materialDetailsForGroupPanels, miqModuleObjectId, token);
            Assert.assertEquals(groupPanelRes.getStatusCode(), 200, "Group panel material application failed");
            response = groupPanelRes;
        }

        return response;
    }


    public Map<String, Map<String, String>> buildMaterialDetailsForComponents(
            Map<String, List<Map<String, String>>> applicableMaterialForAllComponent, String shutterComponent,
            String shutterCoreCode,
            String shutterFinishCode,
            String shutterColourCode

    ) {
        String finalComponentId;
        if ("accessoryComponent".equalsIgnoreCase(shutterComponent)) {
            finalComponentId = "shutterObjectId";
        } else if ("groupPanelsComponent".equalsIgnoreCase(shutterComponent)) {
            finalComponentId = "groupPanelId";
        } else {
            finalComponentId = null;
        }

        Map<String, Map<String, String>> materialDetailsForComponents = new HashMap<>();

        for (Map.Entry<String, List<Map<String, String>>> entry : applicableMaterialForAllComponent.entrySet()) {
            String componentName = entry.getKey();
            boolean currentComponent = false;
            List<Map<String, String>> materials = entry.getValue();

            String coreName = "", finishName = "", designType = "", finishType = "", finishCategory = "";

            for (Map<String, String> mat : materials) {
                if (shutterCoreCode.equals(mat.get("shutterCoreCode")) && shutterFinishCode.equals(mat.get("shutterFinishCode"))) {

                    coreName = mat.getOrDefault("shutterCoreName", "");
                    finishName = mat.getOrDefault("shutterFinishName", "");
                    designType = mat.getOrDefault("shutterDesignType", "");
                    finishType = mat.getOrDefault("shutterFinishType", "");
                    finishCategory = mat.getOrDefault("shutterFinishCategory", "");
                    currentComponent = true;
                    break;
                }
            }

            if (currentComponent) {
                Map<String, String> detailsMap = new HashMap<>();
                detailsMap.put("coreName", coreName);
                detailsMap.put("finishName", finishName);
                detailsMap.put("designType", designType);
                detailsMap.put("finishType", finishType);
                detailsMap.put("finishCategory", finishCategory);
                detailsMap.put("coreCode", shutterCoreCode);
                detailsMap.put(finalComponentId, componentName);
                detailsMap.put("finishCode", shutterFinishCode);
                fillShutterColorDetails(detailsMap, "shutter", shutterFinishCode, shutterColourCode);

                if (!detailsMap.isEmpty()) {
                    materialDetailsForComponents.put(componentName, detailsMap);
                }
            }
        }

        return materialDetailsForComponents;
    }


    public void fillShutterColorDetails(Map<String, String> detailsMap, String materialType, String finishCode, String colourCode) {

        Response colorRes = synapseService.getMaterialColor(materialType, finishCode);
        List<Map<String, Object>> colorList = colorRes.jsonPath().getList("data.getColour");
        if (colorList != null) {
            for (Map<String, Object> color : colorList) {
                if (colourCode.equals(String.valueOf(color.get("colourId")))) {
                    detailsMap.put("colourName", (String) color.get("colourName"));
                    detailsMap.put("colourImage", (String) color.get("colourImage"));
                    detailsMap.put("materialId", (String) color.get("assetMaterialId"));
                    detailsMap.put("finishGroup", (String) color.get("finishGroup"));
                    detailsMap.put("colourCode", colourCode);
                    break;
                }
            }
        }
    }

    private void fillGlassDetails(Map<String, Object> shutterMap) {
        shutterMap.put("glassColorCode", "10234");
        shutterMap.put("glassColorName", "Plain Mirror-DC");
        shutterMap.put("glassColorImage", "https://d2sy33g84bb5i8.cloudfront.net/materials/fe093301-89f9-4d10-9390-d6474190cd6f");
        shutterMap.put("glassMaterialId", "722db283-c0ab-42bd-8489-d29a9c13b378");
        shutterMap.put("glassMaterialName", "Plain Mirror-DC");
    }


    public Response applyGroupPanel(String projectID, String floorID, String currentRoomId, String currentZoneId, Map<String, Map<String, String>> materialDetailsForGroupPanels, String miqModuleObjectId, Map<String, String> token) {
        String payloadPath = "payloads/material/groupPanel.json";
        String payload = moduleServicePayloadHelper.generateShutterMaterialPayload(materialDetailsForGroupPanels, miqModuleObjectId, payloadPath);

        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectID + "/floors/" + floorID + "/rooms/" + currentRoomId + "/unitEntries/" + currentZoneId + "/material/groupPanel", payload, token);
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }

    public Response applyShutterMaterial(String projectID, String floorID, String currentRoomId, String currentZoneId, Map<String, Map<String, String>> materialDetailsForComponents, String miqModuleObjectId, Map<String, String> token) {
        String payloadPath = "payloads/material/shutterFascia.json";
        String payload = moduleServicePayloadHelper.generateShutterMaterialPayload(materialDetailsForComponents, miqModuleObjectId, payloadPath);
        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectID + "/floors/" + floorID + "/rooms/" + currentRoomId + "/unitEntries/" + currentZoneId + "/material/shutterFascia", payload, token);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
        return response;
    }


    public Response multiPartShutter(String projectID, String floorID, String currentRoomId, String currentZoneId, String moduleIdFromInput, String categoryId, String subCategoryId,
                                     String miqModuleObjectId, Map<String, Object> shutterDetailsListFromInput, Map<String, String> token) {

        Response res;
        Map<String, Object> shuttersData;
        Map<String, String> shutterIds = new HashMap<>();
        Map<String, Object> designData = new HashMap<>();
        Map<String, Object> panelData = new HashMap<>();
        Map<String, Object> panelDataMap = new HashMap<>();


        String shutterCode = getString(shutterDetailsListFromInput, "shutterCode");
        String frameCode = getString(shutterDetailsListFromInput, "frameCode");
        String frameFinishCode = getString(shutterDetailsListFromInput, "frameFinishCode");
        String shutterCategory = getString(shutterDetailsListFromInput, "ShutterCategory");
        String frameColorCode = getString(shutterDetailsListFromInput, "frameColourCode");
        String side = getString(shutterDetailsListFromInput, "shutterSide");
        designData = (Map<String, Object>) shutterDetailsListFromInput.get("shutterDesignData");
        String panelIds = getString(shutterDetailsListFromInput, "panelIds");
        String panelCoreCode = getString(shutterDetailsListFromInput, "panelCoreCode");
        String panelFinishCode = getString(shutterDetailsListFromInput, "panelFinishCode");
        String panelColorCode = getString(shutterDetailsListFromInput, "panelColourCode");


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
        shuttersData = aluminiumShutters(projectID, floorID, currentRoomId, currentZoneId, miqModuleObjectId, shutterIds, frameCode, frameColorCode, designData, token);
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
            Response wardrobeMaterialDataResponse = synapseService.getWardrobeMaterialData(moduleIdFromInput, categoryId, subCategoryId);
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
                miqModuleObjectId, shutterCategory, frameFinishCode, frameColorName, frameColorCode,
                frameColourImage, frameMaterialId, shutterObjectIdLeft, frameNameLeft,
                shutterObjectIdRight, frameNameRight, panelDataMap
        );
        String url = baseURl + "/api/v1.0/projects/" + projectID + "/floors/" + floorID +
                "/rooms/" + currentRoomId + "/unitEntries/" + currentZoneId + "/material/multiPartShutter";
        res = invokePutRequest(url, jsonPayload, token);
        Assert.assertEquals(res.getStatusCode(), 200, res.asPrettyString());
        return res;
    }

    public Map<String, Object> aluminiumShutters(String projectId, String floorId, String roomId,
                                                 String unitEntryId, String moduleObjectId, Map<String, String> shutterIds,
                                                 String frameCode, String frameColorCode, Map<String, Object> designData, Map<String, String> token) {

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
        Assert.assertEquals(res.getStatusCode(), 200, res.asPrettyString());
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
        Assert.assertEquals(response.getStatusCode(), 200);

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
            Assert.assertEquals(response.getStatusCode(), 200);
            return response;
        }

        return null;
    }


    public void addAccessoriesToKitchenModule(String projectId, String floorId, String roomId, String zoneId, String categoryId, String subCategoryId, String moduleObjectId, List<String> shutterObjectId, String moduleId,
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


    public void processWardrobeComponents(String projectId, String floorId, String roomId, String zoneId, String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String internalId,
                                          String internalWidth, String internalDepth, String internalHeight, String accessoryCode, String roomType, String isInternals, Map<String, String> token) {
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
                    internalResponse = replaceInternalComponent(projectId, floorId, roomId, moduleId, categoryId, categoryId,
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

    public Response updateCounterTopSkirting(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String zoneId, String moduleId, String skirtingType, String skirtingHeight, String skirtingWidth, String skirtingModuleId, Map<String, String> token) {
        Response updateSkirtingResponse = null;
        Response checkResponse = synapseService.checkWoodenSkirtingApplicable(categoryId, subCategoryId, zoneId, skirtingWidth, skirtingModuleId, moduleId);
        if (checkResponse.asPrettyString().equalsIgnoreCase("true")) {
            String payload = moduleServicePayloadHelper.counterTopSkirtingPayload(skirtingType, skirtingHeight, skirtingWidth, skirtingModuleId);
            updateSkirtingResponse = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitentry/" + zoneId + "/countertopskirting", payload, token);
            Assert.assertEquals(updateSkirtingResponse.getStatusCode(), 200, updateSkirtingResponse.asPrettyString());
            System.out.println("skirting Updated");
        }
        return updateSkirtingResponse;
    }

    private void logShutterResponse(Response response, String componentId) {
        if (response != null && response.getStatusCode() == 200) {
            logger.info("Shutter applied successfully for Module: {}", componentId);
        } else if (response != null) {
            logger.error("Failed to apply shutter for module {}. Status code: {}", componentId, response.getStatusCode());
        } else {
            logger.error("Shutter response is null for module: {}", componentId);
        }
    }

}


