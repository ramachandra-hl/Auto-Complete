package configurator;

import io.restassured.response.Response;
import org.json.simple.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static utils.PropertiesReader.modulesInRoom;
import static utils.Utilities.updatePositionInModule;

public class RoomModuleHandler extends TestConfig {
    public static final String OBJECT_ID = "objectId";
    public static final String MIQ_MODULES_OBJECT_ID = "miqModules[0].objectId";
    public static final String ASSETS_OBJECT_ID = "assets.objectId";
    public static final String SHUTTERS_ACCESSORY_ID = "miqModules[0].shuttersWithAccessory.objectId";

    public Map<String, String> roomRegistry = new HashMap<>();
    public Map<String, JSONObject> customZonesDataRegistry = new HashMap<>();
    public Map<String, Integer> roomTypeCounts = new HashMap<>();
    public Map<String, String> roomConfigurationParams = new HashMap<>();

    public String currentRoomId = null;
    public String dimension = null;
    public JSONObject currentCustomZoneData;
    public String currentZoneId = null;

    public String moduleObjectIdentifier = null;
    public String moduleObjectId = null;
    public String assetObjectId = null;
    public List<String> shutterObjectId = null;



    public void handleRoomAndModule(String roomType, Map<String, String> zoneDetails, String moduleId,
                                    String moduleWidth, String moduleDepth, String moduleHeight) {

        updateRoomTypeCount(roomType);
        if (shouldCreateNewRoom(roomType)) {
            createNewRoom(roomType, zoneDetails);
        } else {
            assignExistingRoom(roomType, zoneDetails);
        }

        // Add custom zone
        ReporterInfo("Adding custom zone for room ID: " + currentRoomId);
        Response customZoneResponse = moduleService.addCustomZone(projectID, floorID, currentRoomId, currentCustomZoneData, token);
        if (customZoneResponse.getStatusCode() == 200) {
            currentZoneId = customZoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + currentZoneId);
            customZonesDataRegistry.put(roomType, currentCustomZoneData);
        } else {
            ReporterFail("Failed to add custom zone. Status code: " + customZoneResponse.getStatusCode());
        }

        Map<String, String> updatedValues = validateAndUpdateModuleDimensions(moduleId, moduleWidth, moduleDepth, moduleHeight);
        moduleWidth = updatedValues.get("width");
        moduleDepth = updatedValues.get("depth");
        moduleHeight = updatedValues.get("height");

        addingModule(moduleId, moduleWidth, moduleDepth, moduleHeight);

    }

    private void updateRoomTypeCount(String roomType) {
        roomTypeCounts.merge(roomType, 1, Integer::sum);
    }

    private boolean shouldCreateNewRoom(String roomType) {
        int count = roomTypeCounts.get(roomType);
        return count % modulesInRoom == 1 && count > modulesInRoom || modulesInRoom == 1;
    }

    private void createNewRoom(String roomType, Map<String, String> zoneDetails) {

        Map<String, Object> roomCreationResponse = roomService.handleMultiRoomCreation(roomType, roomTypeCounts.get(roomType),
                projectID, floorID, zoneDetails,
                roomRegistry, token);
        currentCustomZoneData = (JSONObject) roomCreationResponse.get("customZone");
        roomRegistry = (Map<String, String>) roomCreationResponse.get("listOfRooms");
        currentRoomId = roomCreationResponse.get("roomId").toString();

    }


    private void assignExistingRoom(String roomType, Map<String, String> zoneDetails) {
        if (roomRegistry.containsKey(roomType)) {
            currentRoomId = roomRegistry.get(roomType);
            currentCustomZoneData = updatePositionInModule(roomType, customZonesDataRegistry.get(roomType), zoneDetails);
        } else {
            Map<String, Object> singleRoomResponse = roomService.handleRoomCreation(roomType, projectID, floorID, zoneDetails, token);
            currentCustomZoneData = (JSONObject) singleRoomResponse.get("customZone");
            roomRegistry = (Map<String, String>) singleRoomResponse.get("listOfRooms");
            currentRoomId = singleRoomResponse.get("roomId").toString();
        }

    }

    private Map<String, String> validateAndUpdateModuleDimensions(String moduleId, String moduleWidth, String moduleDepth, String moduleHeight) {
        Map<String, String> updatedDimensions = new HashMap<>();

        if (moduleWidth == null || moduleDepth == null || moduleHeight == null) {
            Map<String, String> moduleDimensions = synapseService.getModuleDimension(moduleId);
            moduleWidth = moduleDimensions.get("width");
            moduleHeight = moduleDimensions.get("height");
            moduleDepth = moduleDimensions.get("depth");
        }

        dimension = moduleWidth + " X " + moduleDepth + " X " + moduleHeight;

        if (!synapseService.checkModuleDimension(moduleId, moduleWidth, moduleDepth, moduleHeight)) {
            ReporterFail("Module dimensions do not match.");
        } else {
            ReporterPass("Module dimensions verified successfully.");
        }

        updatedDimensions.put("width", moduleWidth);
        updatedDimensions.put("depth", moduleDepth);
        updatedDimensions.put("height", moduleHeight);

        return updatedDimensions;
    }


    private void addingModule(String moduleId, String moduleWidth, String moduleDepth, String moduleHeight) {
        Response response = moduleService.addModule(projectID, floorID, currentRoomId, currentZoneId, moduleId,
                moduleWidth, moduleDepth, moduleHeight, token);

        if (response.getStatusCode() == 200) {
            ReporterPass("Module added successfully.");
            extractModuleDetails(response, moduleWidth, moduleDepth, moduleHeight);
        } else {
            ReporterFail("Failed to add module.  Status code: " + response.getStatusCode());
        }
    }

    private void extractModuleDetails(Response response, String moduleWidth, String moduleDepth, String moduleHeight) {
        moduleObjectIdentifier = response.jsonPath().getString(OBJECT_ID);
        moduleObjectId = response.jsonPath().getString(MIQ_MODULES_OBJECT_ID);
        assetObjectId = response.jsonPath().getString(ASSETS_OBJECT_ID);
        shutterObjectId = response.jsonPath().get(SHUTTERS_ACCESSORY_ID);
        moduleService.updateDimension(projectID, floorID, currentRoomId, moduleObjectIdentifier, moduleWidth, moduleDepth, moduleHeight, token);
    }
}