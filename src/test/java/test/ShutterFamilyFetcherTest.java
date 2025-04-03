package test;

import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import models.ModuleInputData;
import org.testng.annotations.Test;
import utils.DataProviderUtil;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ShutterFamilyFetcherTest extends RoomModuleHandler {

    String filePath = System.getProperty("dataFile");
    String filePath1 ="reports/ShutterReports/"+ projectID + ".csv";
    int baseSize;
    List<Map<String, List<String>>> carcassDataList = new ArrayList<>();


    @Test(dataProvider = "MiscModuleDataProvider", dataProviderClass = DataProviderUtil.class)
    void applyShutterForMultipleRoomTypes(Map<String, String> roomDetailsMap) {

        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        String roomTypeFromInput = moduleInputData.getRoomType();
        String roomType = (roomTypeFromInput != null)
                ? roomTypeFromInput.substring(0, 1).toUpperCase() + roomTypeFromInput.substring(1).toLowerCase() : null;

        roomConfigurationParams.put("roomType", roomType);
        roomConfigurationParams.put("name", moduleInputData.getRoomName());

        Map<String, String> categoryInfo = synapseService.getCategoryDetails(moduleInputData.getModuleId());
        String categoryId = categoryInfo.get("categoryId");
        String subCategoryId = categoryInfo.get("subCategoryId");

        if (roomType == null) {
            roomType = categoryInfo.get("roomType");
        }

        Map<String, String> zoneInfo = new HashMap<>();
        zoneInfo.put("categoryId", categoryId);
        zoneInfo.put("subCategoryId", subCategoryId);
        zoneInfo.put("categoryName", categoryInfo.get("categoryName"));
        zoneInfo.put("subCategoryName", categoryInfo.get("subCategoryName"));
        zoneInfo.put("moduleName", moduleInputData.getModuleName());

        handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());
        Response zoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleInputData.getModuleId());
        Response wardrobeMaterialResponse = synapseService.getWardrobeMaterialData(moduleInputData.getModuleId(), categoryId, subCategoryId);

        List<Map<String, String>> shuttersWithAccessories = (List<Map<String, String>>) zoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.shuttersWithAccessories").getFirst();
        List<Map<String, String>> graphqlExposedPanels = (List<Map<String, String>>) zoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlExposedPanels").getFirst();
        List<Map<String, String>> group25Materials = zoneDataRes.jsonPath().getList("data.getZoneData.group25Materials");
        List<Map<String, String>> visibleSideMaterials =  wardrobeMaterialResponse.jsonPath().getList("data.getWardrobeMaterial.visibleSideMaterials");
        List<Map<String, String>> woodenMaterials = wardrobeMaterialResponse.jsonPath().getList("data.getWardrobeMaterial.woodenMaterials");
        String header = "shutterFamily";

        ArrayList<String> csvHeaders = new ArrayList<>();
        ArrayList<String> shutterFamilyNames = new ArrayList<>();
        csvHeaders.add("moduleName");
        csvHeaders.add("moduleId");
        csvHeaders.add("categoryName");
        csvHeaders.add("subCategoryName");
        shutterFamilyNames.add(moduleInputData.getModuleName());
        shutterFamilyNames.add(moduleInputData.getModuleId());
        shutterFamilyNames.add(categoryInfo.get("categoryName"));
        shutterFamilyNames.add(categoryInfo.get("subCategoryName"));
        System.out.println(group25Materials);
        baseSize = shutterFamilyNames.size(); // Store initial size

        for (Map<String, String> shuttersWithAccessory : shuttersWithAccessories) {
            csvHeaders.add("component");
            shutterFamilyNames.add(shuttersWithAccessory.get("name"));
            addShutterMaterials(shuttersWithAccessory, group25Materials, woodenMaterials, shutterFamilyNames, csvHeaders, header);
        }
        for (Map<String, String> graphqlExposedPanel : graphqlExposedPanels) {
            csvHeaders.add("component");
            shutterFamilyNames.add(graphqlExposedPanel.get("panelGroup"));
            addShutterMaterials(graphqlExposedPanel, group25Materials, visibleSideMaterials, shutterFamilyNames, csvHeaders, header);
        }
    }

    private void addShutterMaterials(Map<String, String> item, List<Map<String, String>> primaryMaterials,
                                     List<Map<String, String>> secondaryMaterials, ArrayList<String> shutterFamilyNames,
                                     ArrayList<String> csvHeaders, String header) {

        System.out.println(shutterFamilyNames.size() +"familySize");
        List<Map<String, String>> materialList = new ArrayList<>();
        String checkPoint = item.getOrDefault("shutterType", null);
        if (checkPoint == null){
            materialList = item.get("panelGroup").equalsIgnoreCase("Colour Group 1-25") ? primaryMaterials : secondaryMaterials;

        }else {
            materialList = item.get("shutterType").equalsIgnoreCase("INCT-25mm-v1") ? primaryMaterials : secondaryMaterials;
        }
        Map<String, List<String>> csvDataMap = new HashMap<>();
        int count = 1;
        for (Map<String, String> material : materialList) {
            shutterFamilyNames.add(material.get("shutterFinishName") + " on " + material.get("shutterCoreName"));
            csvHeaders.add(header + count);
            count++;
        }

        csvDataMap.put("headers", csvHeaders);
        csvDataMap.put("data", shutterFamilyNames);
        carcassDataList.add(csvDataMap);

        String[] headerArray = new String[csvHeaders.size()];
        headerArray = csvHeaders.toArray(headerArray);

        utilities.appendTestResultsWithHeaders(headerArray, shutterFamilyNames, filePath1);
        if (shutterFamilyNames.size() > baseSize) {
            shutterFamilyNames.subList(baseSize, shutterFamilyNames.size()).clear();
            csvHeaders.subList(baseSize, csvHeaders.size()).clear();

        }

    }
}
