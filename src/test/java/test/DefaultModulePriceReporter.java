package test;

import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import models.ModuleInputData;
import org.testng.annotations.Test;
import utils.DataProviderUtil;


import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DefaultModulePriceReporter extends RoomModuleHandler {
    String filePath = System.getProperty("dataFile");
    int noOfModule = 1;

    @Test(dataProvider = "MiscModuleDataProvider", dataProviderClass = DataProviderUtil.class)
    void processMultipleRoomTypes(Map<String, String> roomDetailsMap) throws InterruptedException {

        String[] headers = {"S.no", "moduleId", "ModuleName", "DefaultModulePrice"};
        String reportFilePath = "reports/PriceReports/" + projectID + ".csv";
        utilities.createCSVReport(headers, reportFilePath);

        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        String roomTypeFromInput = moduleInputData.getRoomType();
        String roomType = (roomTypeFromInput != null)
                ? roomTypeFromInput.substring(0, 1).toUpperCase() + roomTypeFromInput.substring(1).toLowerCase()
                : null;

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
        String modulePrice = null;
        Thread.sleep(5000);
        Response getItemsSummary = scBackendService.getItems(projectID, token);

        List<Map<String, Object>> projectSummary = getItemsSummary.jsonPath().getList("projectSummary.rooms");

        for (Map<String, Object> room : projectSummary) {
            if (room.get("roomId").toString().equalsIgnoreCase(currentRoomId)) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) ((Map<String, Object>) room.get("fittedFurniture")).get("data");

                for (Map<String, Object> furnitureItem : data) {
                    if (furnitureItem.get("name").toString().equalsIgnoreCase(zoneInfo.get("subCategoryName"))) {
                        List<Map<String, Object>> subCategoriesData = (List<Map<String, Object>>) furnitureItem.get("subCategories");

                        for (Map<String, Object> subCat : subCategoriesData) {
                            List<Map<String, Object>> zones = (List<Map<String, Object>>) subCat.get("zones");

                            for (Map<String, Object> zone : zones) {
                                if (zone.get("objectId").toString().equalsIgnoreCase(currentZoneId)) {
                                    System.out.println("📍 Current Zone ID: " + currentZoneId);
                                    List<Map<String, Object>> modules = (List<Map<String, Object>>) zone.get("modules");
                                    if (modules != null && !modules.isEmpty()) {
                                        Object addedModulePriceInCurrentZone = modules.get(0).get("price");
                                        modulePrice = addedModulePriceInCurrentZone.toString();
                                        System.out.println("addedModulePriceInCurrentZone -> " + addedModulePriceInCurrentZone);
                                    } else {
                                        System.out.println("No modules found in this zone.");
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }


        String[] resultData = {Integer.toString(noOfModule++), moduleInputData.getModuleId(), moduleInputData.getModuleName(), modulePrice};
        utilities.appendTestResults(resultData, reportFilePath);

    }
}