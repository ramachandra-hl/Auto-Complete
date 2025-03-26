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
import java.util.*;

public class ApplyingCarcassBasedOnFamily extends RoomModuleHandler {

    String filePath = System.getProperty("dataFile");

    @Test(dataProvider = "DetailsList")
    void applyCarcassMaterialToModules(Map<String, String> roomDetailsMap) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        Utilities utilities = new Utilities();

        // Define headers for CSV report
        String[] headers = {"S.no", "ModuleName", "moduleId", "CarcassName", "CarcassId", "colourId", "status"};
        String filePath = "reports/CarcassReports/" + projectID + "-" + Utilities.getTodayDate()+".csv";
        utilities.createCSVReport(headers, filePath);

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

        // Handle room and module configuration
        handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());

        // Get zone data for carcasses
        Response getZoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleInputData.getModuleId());
        List<Map<String, String>> carcassData = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").get(0);

        int count = 0;
        // Process each carcass
        for (Map<String, String> carcass : carcassData) {
            String carcassCode = carcass.get("carcassCode");
            String carcassName = carcass.get("carcassName");

            // Fetch material color details for carcass
            Response materialColorResponse = synapseService.getMaterialColor("cabinet", carcassCode);
            List<Map<String, Object>> carcassColourDetails = materialColorResponse.jsonPath().getList("data.getColour");

            // Process each color variation for the carcass
            for (Map<String, Object> colorMap : carcassColourDetails) {
                ++count;

                // Extract carcass color details
                String carcassColourId = colorMap.get("colourId").toString();
                String carcassColourName = colorMap.get("colourName").toString();
                String carcassColourImage = colorMap.get("colourImage").toString();
                String carcassMaterialId = colorMap.get("assetMaterialId").toString();

                Map<String, String> carcassDataMap = createCarcassDataMap(carcassCode, carcassName, carcassColourId, carcassColourImage, carcassColourName, carcassMaterialId);

                // Apply carcass material to the module
                Response applyCarcassMaterialResponse = moduleService.applyCarcassMaterial(projectID, floorID, currentRoomId, currentZoneId, carcassDataMap, token);

                // Assert that the response status code is 200
                Assert.assertEquals(applyCarcassMaterialResponse.getStatusCode(), 200, "Failed to apply carcass material.");

                // Prepare result data for the report
                String[] resultData = {String.valueOf(count), moduleInputData.getModuleName(), moduleInputData.getModuleId(), carcassCode, carcassName, carcassColourId, String.valueOf(applyCarcassMaterialResponse.getStatusCode())};
                utilities.appendTestResults(resultData, filePath);

                // Reapply room and module configuration after each carcass is processed
                handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());
            }
        }
    }

    // Helper method to create a map for carcass data
    private Map<String, String> createCarcassDataMap(String carcassCode, String carcassName, String carcassColourId, String carcassColourImage, String carcassColourName, String carcassMaterialId) {
        Map<String, String> carcassDataMap = new HashMap<>();
        carcassDataMap.put("carcassCode", carcassCode);
        carcassDataMap.put("carcassName", carcassName);
        carcassDataMap.put("carcassColourCode", carcassColourId);
        carcassDataMap.put("carcassColourImage", carcassColourImage);
        carcassDataMap.put("carcassColourName", carcassColourName);
        carcassDataMap.put("carcassMaterialId", carcassMaterialId);
        carcassDataMap.put("moduleObjectId", moduleObjectId);
        return carcassDataMap;
    }

    @DataProvider(name = "DetailsList")
    public Map[] DataProvider() throws IOException {
        String csvPath = "CSVinputs/testData1.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        return details.toArray(new Map[0]);
    }
}
