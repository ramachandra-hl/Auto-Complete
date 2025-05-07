package test;

import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import models.ModuleInputData;
import org.testng.annotations.Test;
import utils.DataProviderUtil;


import java.util.HashMap;
import java.util.Map;

public class DefaultModuleReporter extends RoomModuleHandler {
    String filePath = System.getProperty("dataFile");

    @Test(dataProvider = "MiscModuleDataProvider",dataProviderClass = DataProviderUtil.class)

    void processMultipleRoomTypes(Map<String, String> roomDetailsMap) {

        String[] headers = {"S.no", "ModuleName", "moduleId", "DefaultModulePrice"};
        String reportFilePath = "reports/PriceReports/" + projectID +".csv";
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
        Response res = scBackendService.getUnitEntryData(projectID,floorID,currentRoomId,currentZoneId,token);
        String modulePrice = res.jsonPath().getString("miqModules[0].price");
        String[] resultData = {"", moduleInputData.getModuleName(), moduleInputData.getModuleId(),modulePrice};
        utilities.appendTestResults(resultData, reportFilePath);

    }
}