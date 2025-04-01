package test;

import models.ModuleInputData;
import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import utils.DataProviderUtil;
import utils.Utilities;

import java.io.IOException;
import java.util.*;

public class CarcassFamilyFetcherTest extends RoomModuleHandler {

    String dataFilePath = System.getProperty("dataFile");
    List<Map<String, List<String>>> carcassDataList = new ArrayList<>();

    @Test(dataProvider = "MiscModuleDataProvider",dataProviderClass = DataProviderUtil.class)
    void fetchCarcassFamilyForMultipleRoomTypes(Map<String, String> roomDetails) throws IOException {
        ModuleInputData moduleInputData = new ModuleInputData(roomDetails);
        Utilities utilities = new Utilities();

        String filePath = "reports/CarcassReports/" + projectID+".csv";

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

        Response getZoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleInputData.getModuleId());
        List<Map<String, String>> carcassFamilyData = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").getFirst();

        String header = "carcassFamily";
        ArrayList<String> csvHeaders = new ArrayList<>();
        ArrayList<String> carcassFamilyNames = new ArrayList<>();
        csvHeaders.add("moduleName");
        csvHeaders.add("moduleId");
        csvHeaders.add("categoryName");
        csvHeaders.add("subCategoryName");
        carcassFamilyNames.add(moduleInputData.getModuleName());
        carcassFamilyNames.add(moduleInputData.getModuleId());
        carcassFamilyNames.add(categoryInfo.get("categoryName"));
        carcassFamilyNames.add(categoryInfo.get("subCategoryName"));

        Map<String, List<String>> csvDataMap = new HashMap<>();
        int count = 1;
        for (Map<String, String> carcass : carcassFamilyData) {
            carcassFamilyNames.add(carcass.get("carcassName"));
            csvHeaders.add(header + count);
            count++;
        }

        csvDataMap.put("headers", csvHeaders);
        csvDataMap.put("data", carcassFamilyNames);
        carcassDataList.add(csvDataMap);

        String[] headerArray = new String[csvHeaders.size()];
        headerArray = csvHeaders.toArray(headerArray);
        utilities.appendTestResultsWithHeaders(headerArray, carcassFamilyNames, filePath);

        utilities.convertCSVToExcel(filePath, "reports/CarcassReports/excel/" + projectID+".xlsx");
    }
}
