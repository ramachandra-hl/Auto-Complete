package test;

import PoJoModels.ModuleInputData;
import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static utility.PropertiesReader.modulesInRoom;
import static utility.Utilities.updatePositionInModule;

public class AddingModuleWithFiller extends TestConfig {

    String dataFilePath = System.getProperty("dataFile");
    Map<String, String> roomMap = new HashMap<>();
    String currentRoomId = "";
    Map<String, String> roomParameters = new HashMap<>();
    Map<String, JSONObject> customZoneDataMap = new HashMap<>();
    JSONObject customZoneData;
    String currentZoneId = "";
    Map<String, Integer> roomTypeCountMap = new HashMap<>();
    String moduleDimension = null;
    List<String> shutterObjectIds = null;
    String moduleObjectId = null;
    String assetObjectId = null;

    @Test(dataProvider = "RoomDetailsDataProvider")
    void processMultipleRoomTypes(Map<String, String> roomDetails) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetails);

        // Room parameters
        roomParameters.put("roomType", moduleInputData.getRoomType());
        roomParameters.put("name", moduleInputData.getRoomName());

        // Fetch category details using moduleId
        Map<String, String> categoryDetails = synapseService.getCategoryDetails(moduleInputData.getModuleId());
        String categoryId = categoryDetails.get("categoryId");
        String subCategoryId = categoryDetails.get("subCategoryId");

        // Assign default roomType if null
        String roomType = moduleInputData.getRoomType();
        if (roomType == null) {
            roomType = categoryDetails.get("roomType");
        }

        // Create Zone Data Map
        Map<String, String> zoneDetails = new HashMap<>();
        zoneDetails.put("categoryId", categoryId);
        zoneDetails.put("subCategoryId", subCategoryId);
        zoneDetails.put("categoryName", categoryDetails.get("categoryName"));
        zoneDetails.put("subCategoryName", categoryDetails.get("subCategoryName"));
        zoneDetails.put("moduleName", moduleInputData.getModuleName());

        handleRoomAndModule(
                roomType, zoneDetails, moduleInputData.getModuleId(),
                moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight(),
                categoryId, subCategoryId
        );

        addFiller(moduleInputData.getFillerId());
    }

    private void handleRoomAndModule(String roomType, Map<String, String> zoneDetails, String moduleId,
                                     String moduleWidth, String moduleDepth, String moduleHeight,
                                     String categoryId, String subCategoryId) {

        // Initialize and update room type counter
        roomTypeCountMap.putIfAbsent(roomType, 0);
        roomTypeCountMap.put(roomType, roomTypeCountMap.get(roomType) + 1);

        if (roomTypeCountMap.get(roomType) % modulesInRoom == 1 && roomTypeCountMap.get(roomType) > modulesInRoom || modulesInRoom == 1) {
            Map<String, Object> roomCreationResponse = roomService.handleMultiRoomCreation(roomType, roomTypeCountMap.get(roomType),
                    projectID, floorID, zoneDetails,
                    roomMap, token);
            customZoneData = (JSONObject) roomCreationResponse.get("customZone");
            roomMap = (Map<String, String>) roomCreationResponse.get("listOfRooms");
            currentRoomId = roomCreationResponse.get("roomId").toString();
        } else {
            if (roomMap.containsKey(roomType)) {
                currentRoomId = roomMap.get(roomType);
                customZoneData = updatePositionInModule(roomType, customZoneDataMap.get(roomType), zoneDetails);
            } else {
                Map<String, Object> singleRoomResponse = roomService.handleRoomCreation(roomType, projectID, floorID, zoneDetails, token);
                customZoneData = (JSONObject) singleRoomResponse.get("customZone");
                roomMap = (Map<String, String>) singleRoomResponse.get("listOfRooms");
                currentRoomId = singleRoomResponse.get("roomId").toString();
            }
        }

        // Add custom zone
        ReporterInfo("Adding custom zone for room ID: " + currentRoomId);
        Response customZoneResponse = moduleService.addCustomZone(projectID, floorID, currentRoomId, customZoneData, token);
        if (customZoneResponse.getStatusCode() == 200) {
            currentZoneId = customZoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + currentZoneId);
            customZoneDataMap.put(roomType, customZoneData);
        } else {
            ReporterFail("Failed to add custom zone. Status code: " + customZoneResponse.getStatusCode());
        }

        // Validate and update module dimensions
        if (moduleWidth == null && moduleDepth == null && moduleHeight == null) {
            Map<String, String> moduleDimensions = synapseService.getModuleDimension(moduleId);
            moduleWidth = moduleDimensions.get("width");
            moduleHeight = moduleDimensions.get("height");
            moduleDepth = moduleDimensions.get("depth");
        } else {
            ReporterInfo("Checking module dimensions for module ID: " + moduleId);
            boolean isValidDimensions = synapseService.checkModuleDimension(moduleId, moduleWidth, moduleDepth, moduleHeight);
            if (isValidDimensions) {
                ReporterPass("Module dimensions verified successfully.");
            } else {
                ReporterFail("Module dimensions do not match.");
            }
        }

        // Add module
        Response moduleCreationResponse = moduleService.addModule(projectID, floorID, currentRoomId, currentZoneId, moduleId,
                moduleWidth, moduleDepth, moduleHeight, token);
        if (moduleCreationResponse.getStatusCode() == 200) {
            ReporterPass("Module added successfully.");
        } else {
            ReporterFail("Failed to add module. Status code: " + moduleCreationResponse.getStatusCode());
        }

        // Retrieve module details
        String moduleObjectIdentifier = moduleCreationResponse.jsonPath().getString("objectId");
        moduleObjectId = moduleCreationResponse.jsonPath().getString("miqModules[0].objectId");
        assetObjectId = moduleCreationResponse.jsonPath().getString("assets.objectId");
        shutterObjectIds = moduleCreationResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");

        moduleService.updateCounterTopSkirting(projectID, floorID, currentRoomId, categoryId, subCategoryId,
                moduleObjectId, moduleId, "", "", moduleWidth, "", token);
        moduleService.updateDimension(projectID, floorID, currentRoomId, moduleObjectIdentifier, moduleWidth, moduleDepth,
                moduleHeight, token);
    }

    public void addFiller(String fillerId) {
        Map<String, String> fillerDimensions = synapseService.getModuleDimension(fillerId);
        String fillerWidth = fillerDimensions.get("width");
        String fillerHeight = fillerDimensions.get("height");
        String fillerDepth = fillerDimensions.get("depth");

        Response fillerCreationResponse = moduleService.addModule(projectID, floorID, currentRoomId, currentZoneId, fillerId,
                fillerWidth, fillerDepth, fillerHeight, token);
        if (fillerCreationResponse.getStatusCode() == 200) {
            ReporterPass("Filler added successfully.");
        } else {
            ReporterFail("Failed to add filler. Status code: " + fillerCreationResponse.getStatusCode());
        }
    }

    @DataProvider(name = "RoomDetailsDataProvider")
    public Map[] provideRoomDetails() throws IOException {
        String csvPath = "CSVinputs/testData1.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> roomDetailsList = csvReader.readCSVAsListOfMaps();

        return roomDetailsList.toArray(new Map[0]);
    }
}
