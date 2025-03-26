package test;

import models.ModuleInputData;
import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utils.ReadDataFromCSV;
import utils.Utilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CarcassFamilyFetcher extends RoomModuleHandler {

    String dataFilePath = System.getProperty("dataFile");
    List<Map<String, List<String>>> carcassDataList = new ArrayList<>();

    @Test(dataProvider = "DetailsList")
    void fetchCarcassFamilyForMultipleRoomTypes(Map<String, String> roomDetails) throws IOException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetails);
        Utilities utilities = new Utilities();

        String filePath = "reports/CarcassReports/" + projectID+".csv";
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

        handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());

        Response getZoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleInputData.getModuleId());
        List<Map<String, String>> carcassFamilyData = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").get(0);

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

    private void updateData(List<Map<String, List<String>>> data, String filePath) {
        for (Map<String, List<String>> row : data) {
            String[] headerArray = new String[row.get("headers").size()];
            headerArray = row.get("headers").toArray(headerArray);
            utilities.appendTestResultsWithHeaders(headerArray, row.get("data"), filePath);
        }
    }

    private void applySkirting(String roomType, String categoryId, String subCategoryId, String moduleId, String moduleWidth, ModuleInputData moduleData, String filePaths) throws IOException {

        Response res = moduleService.updateCounterTopSkirting(projectID, floorID, currentRoomId, categoryId, subCategoryId,
                currentZoneId, moduleId, moduleData.getSkirtingType(), "120", moduleWidth, moduleData.getSkirtingModuleId(), token);
        String skirtingDimension = "120 X 18 X " + moduleWidth;

        Map<String, List<String>> skirtingParams = new HashMap<>();
        List<String> moduleIdList = new ArrayList<>();
        moduleIdList.add(moduleId);
        moduleIdList.add(moduleData.getSkirtingModuleId());
        List<String> dimensionList = new ArrayList<>();
        dimensionList.add(dimension);
        dimensionList.add(skirtingDimension);
        skirtingParams.put("moduleIds", moduleIdList);
        skirtingParams.put("dimensions", dimensionList);

        Response getZoneDataRes = synapseService.getZoneData(roomType, currentZoneId, categoryId, subCategoryId, skirtingParams);
        List<Map<String, String>> carcassFamilyData = getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules[1].graphqlCarcasses");

        String header = "carcassFamily";
        ArrayList<String> csvHeaders = new ArrayList<>();
        ArrayList<String> carcassFamilyNames = new ArrayList<>();
        csvHeaders.add("moduleName");
        carcassFamilyNames.add(moduleData.getModuleName() + moduleData.getSkirtingType());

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
        utilities.appendTestResultsWithHeaders(headerArray, carcassFamilyNames, filePaths);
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
