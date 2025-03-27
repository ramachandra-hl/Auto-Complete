package test;

import models.ModuleInputData;
import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ReadDataFromCSV;
import utils.Utilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ApplyShutterBasedOnFamily extends RoomModuleHandler {
    String filePath = System.getProperty("dataFile");

    @Test(dataProvider = "DetailsList")
    void applyShutterForMultipleRoomTypes(Map<String, String> roomDetailsMap) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        Utilities utilities = new Utilities();

        String[] headers = {"S.no", "ModuleName", "moduleId", "shutterName", "shutterCoreCode", "shutterFinishCode", "colourId", "status"};
        String reportFilePath = "reports/ShutterReports/" + projectID + "-" + Utilities.getTodayDate()+".csv";
        utilities.createCSVReport(headers, reportFilePath);

        // Room parameters
        String roomTypeFromInput = moduleInputData.getRoomType();
        String roomType = (roomTypeFromInput != null)
                ? roomTypeFromInput.substring(0, 1).toUpperCase() + roomTypeFromInput.substring(1).toLowerCase()
                : null;

        roomConfigurationParams.put("roomType", roomType);
        roomConfigurationParams.put("name", moduleInputData.getRoomName());

        // Fetch category details using moduleId
        Map<String, String> categoryInfo = synapseService.getCategoryDetails(moduleInputData.getModuleId());
        String categoryId = categoryInfo.get("categoryId");
        String subCategoryId = categoryInfo.get("subCategoryId");

        // If roomType is null, assign the default roomType from category details

        if (roomType == null) {
            roomType = categoryInfo.get("roomType");
        }

        // Create Zone Info Map
        Map<String, String> zoneInfo = new HashMap<>();
        zoneInfo.put("categoryId", categoryId);
        zoneInfo.put("subCategoryId", subCategoryId);
        zoneInfo.put("categoryName", categoryInfo.get("categoryName"));
        zoneInfo.put("subCategoryName", categoryInfo.get("subCategoryName"));
        zoneInfo.put("moduleName", moduleInputData.getModuleName());

        // Handle Room and Module Creation
        handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());

        // Get Zone Data and Process Shutters
        Response getZoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleInputData.getModuleId());
        List<Map<String, String>> shutterGaphqils = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlShutters").get(0);
        List<String> coreNames = new ArrayList<>();
        int count = 0;

        for (Map<String, String> shutter : shutterGaphqils) {
            String shutterCoreName = shutter.get("shutterCoreName");
            if (!coreNames.contains(shutterCoreName)) {
                coreNames.add(shutterCoreName);
                Map<String, Object> shutterMap = new HashMap<>();
                count++;

                // Fetch Material Color for Shutter
                Response materialColorShutterResponse = synapseService.getMaterialColor("shutter", shutter.get("shutterFinishCode"));
                List<Map<String, Object>> shutterColourDetailsList = materialColorShutterResponse.jsonPath().getList("data.getColour");

                for (Map<String, Object> color : shutterColourDetailsList) {
                    shutterMap.put("shutterColourName", color.get("colourName"));
                    shutterMap.put("shutterColourImage", color.get("colourImage"));
                    shutterMap.put("shutterMaterialIdMaterialId", color.get("assetMaterialId"));
                    shutterMap.put("shutterColourCode", color.get("colourId"));
                    break;
                }

                // Add Shutter Details to Map
                shutterMap.put("shutterCoreCode", shutter.get("shutterCoreCode"));
                shutterMap.put("shutterCoreName", shutterCoreName);
                shutterMap.put("shutterFinishCode", shutter.get("shutterFinishCode"));
                shutterMap.put("shutterFinishName", shutter.get("shutterFinishName"));
                shutterMap.put("shutterCategory", shutter.get("shutterCategory"));
                shutterMap.put("moduleObjectId", moduleObjectId);

                // Apply Shutter Material
                Response applyShutterMaterialResponse = moduleService.applyShutterMaterial(projectID, floorID, currentRoomId, currentZoneId, shutterMap, shutterObjectId, token);

                // Validate Response and Log Results
                Assert.assertEquals(applyShutterMaterialResponse.getStatusCode(), 200, "Failed to apply shutter material for module: " + moduleInputData.getModuleName());
                String[] resultData = {String.valueOf(count), moduleInputData.getModuleName(), moduleInputData.getModuleId(), shutter.get("shutterCoreCode"), shutterCoreName, shutter.get("shutterFinishCode"), String.valueOf(applyShutterMaterialResponse.getStatusCode())};
                utilities.appendTestResults(resultData, reportFilePath);

                // Handle Room and Module Again
                handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());
            }
        }
    }

    @DataProvider(name = "DetailsList")
    public Map[] DataProvider() throws IOException {
        String csvPath = "CSVinputs/testData1.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        Map[] data = new Map[details.size()];
        for (int i = 0; i < details.size(); i++) {
            data[i] = details.get(i);
        }
        return data;
    }
}
