package test;

import PoJoModels.ModuleInputData;
import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;

import java.io.IOException;
import java.util.*;

import static utility.PropertiesReader.modulesInRoom;
import static utility.Utilities.*;

public class ApplyingCarcassBasedOnFamily extends TestConfig {

    private static final String DATA_FILE_PATH = System.getProperty("dataFile");
    private static final String CSV_PATH = "CSVinputs/testData1.csv";
    private static final String REPORT_PATH_PREFIX = "reports/CarcassReports";

    private final Map<String, String> roomList = new HashMap<>();
    private final Map<String, String> roomParams = new HashMap<>();
    private final Map<String, JSONObject> customZoneDataList = new HashMap<>();
    private final Map<String, Integer> roomTypeCounters = new HashMap<>();

    private String roomId = "";
    private String zoneId = "";
    private JSONObject customZoneData;
    private String dimension = null;
    private List<String> shutterObjectIds = null;
    private String moduleObjectId = null;
    private String assetObjectId = null;

    @Test(dataProvider = "roomDetailsProvider")
    void processMultipleRoomTypes(Map<String, String> roomDetails) throws IOException, ParseException, InterruptedException {
        ModuleInputData moduleData = new ModuleInputData(roomDetails);
        Utilities utilities = new Utilities();

        // CSV Report Headers
        String[] headers = {"S.no", "ModuleName", "ModuleObjectId", "CarcassName", "CarcassId", "ColourId", "Status"};
        String reportFilePath = REPORT_PATH_PREFIX + projectID + "-" + Utilities.getTodayDate();
        utilities.createCSVReport(headers, reportFilePath);

        // Room parameters
        roomParams.put("roomType", moduleData.getRoomType());
        roomParams.put("name", moduleData.getRoomName());

        // Fetch category details using moduleId
        Map<String, String> categoryDetails = synapseService.getCategoryDetails(moduleData.getModuleId());
        String categoryId = categoryDetails.get("categoryId");
        String subCategoryId = categoryDetails.get("subCategoryId");

        // Determine room type
        String roomType = (moduleData.getRoomType() != null) ? moduleData.getRoomType() : categoryDetails.get("roomType");

        // Create zone data map
        Map<String, String> zoneData = new HashMap<>();
        zoneData.put("categoryId", categoryId);
        zoneData.put("subCategoryId", subCategoryId);
        zoneData.put("categoryName", categoryDetails.get("categoryName"));
        zoneData.put("subCategoryName", categoryDetails.get("subCategoryName"));
        zoneData.put("moduleName", moduleData.getModuleName());

        handleRoomAndModule(roomType, zoneData, moduleData.getModuleId(), moduleData.getWidth(), moduleData.getDepth(), moduleData.getHeight(), categoryId, subCategoryId);

        Response zoneDataResponse = synapseService.getZoneData(roomType, zoneId, categoryId, subCategoryId, dimension, moduleData.getModuleId());

        List<Map<String, String>> carcassData = (List<Map<String, String>>) zoneDataResponse.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").get(0);
        
        int count = 0;
        for (Map<String, String> carcass : carcassData) {
            String carcassCode = carcass.get("carcassCode");
            String carcassName = carcass.get("carcassName");

            Response materialColorResponse = synapseService.getMaterialColor("cabinet", carcassCode);
            List<Map<String, Object>> colorDetailsList = materialColorResponse.jsonPath().getList("data.getColour");

            for (Map<String, Object> colorData : colorDetailsList) {
                ++count;
                Map<String, String> carcassDetails = new HashMap<>();
                carcassDetails.put("carcassCode", carcassCode);
                carcassDetails.put("carcassName", carcassName);
                carcassDetails.put("carcassColourCode", colorData.get("colourId").toString());
                carcassDetails.put("carcassColourImage", colorData.get("colourImage").toString());
                carcassDetails.put("carcassColourName", colorData.get("colourName").toString());
                carcassDetails.put("carcassMaterialId", colorData.get("assetMaterialId").toString());
                carcassDetails.put("moduleObjectId", moduleObjectId);

                Response applyMaterialResponse = moduleService.applyCarcasMaterial(projectID, floorID, roomId, zoneId, carcassDetails, token);
                Assert.assertEquals(200, applyMaterialResponse.getStatusCode());

                String[] resultData = {String.valueOf(count), moduleData.getModuleId(), moduleObjectId, carcassCode, carcassName, colorData.get("colourId").toString(), String.valueOf(applyMaterialResponse.getStatusCode())};
                utilities.appendTestResults(resultData, projectID);
            }
        }
    }

    private void handleRoomAndModule(String roomType, Map<String, String> zoneDetails, String moduleId, String width, String depth, String height, String categoryId, String subCategoryId) {
        roomTypeCounters.putIfAbsent(roomType, 0);
        roomTypeCounters.put(roomType, roomTypeCounters.get(roomType) + 1);

        if (roomTypeCounters.get(roomType) % modulesInRoom == 1 && roomTypeCounters.get(roomType) > modulesInRoom || modulesInRoom == 1) {
            Map<String, Object> roomCreationResponse = roomService.handleMultiRoomCreation(roomType, roomTypeCounters.get(roomType), projectID, floorID, zoneDetails, roomList, token);
            customZoneData = (JSONObject) roomCreationResponse.get("customZone");
            roomList.putAll((Map<String, String>) roomCreationResponse.get("listOfRooms"));
            roomId = roomCreationResponse.get("roomId").toString();
        } else {
            if (roomList.containsKey(roomType)) {
                roomId = roomList.get(roomType);
                customZoneData = updatePositionInModule(roomType, customZoneDataList.get(roomType), zoneDetails);
            } else {
                Map<String, Object> singleRoomResponse = roomService.handleRoomCreation(roomType, projectID, floorID, zoneDetails, token);
                customZoneData = (JSONObject) singleRoomResponse.get("customZone");
                roomList.putAll((Map<String, String>) singleRoomResponse.get("listOfRooms"));
                roomId = singleRoomResponse.get("roomId").toString();
            }
        }

        Response customZoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
        if (customZoneResponse.getStatusCode() == 200) {
            zoneId = customZoneResponse.jsonPath().getString("objectId");
            customZoneDataList.put(roomType, customZoneData);
        }

        Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, width, depth, height, token);
        if (moduleResponse.getStatusCode() == 200) {
            moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
            assetObjectId = moduleResponse.jsonPath().getString("assets.objectId");
            shutterObjectIds = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");
        }
    }

    @DataProvider(name = "roomDetailsProvider")
    public Object[] provideRoomDetails() throws IOException {
        ReadDataFromCSV csvReader = new ReadDataFromCSV(CSV_PATH);
        List<Map<String, String>> roomData = csvReader.readCSVAsListOfMaps();
        return roomData.toArray(new Object[0]);
    }
}
