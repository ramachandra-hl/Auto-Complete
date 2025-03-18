package test;

import configurator.TestConfig;
import io.restassured.response.Response;
import org.json.simple.JSONObject;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static utility.PropertiesReader.*;
import static utility.Utilities.updatePositionInModule;

public class RoomModuleHandler extends TestConfig {
    Map<String, String> roomRegistry = new HashMap<>();
    Map<String, JSONObject> customZonesDataRegistry = new HashMap<>();
    JSONObject currentCustomZoneData;
    Map<String, Integer> roomTypeCounts = new HashMap<>();
    Map<String, String> roomConfigurationParams = new HashMap<>();
    String dimension = null;
    String moduleObjectId = null;
    String currentRoomId = null;
    String currentZoneId = null;
    List<String> shutterObjectId = null;
    String assetObjectId = null;
    public void handleRoomAndModule(String roomType, Map<String, String> zoneDetails, String moduleId,
                                     String moduleWidth, String moduleDepth, String moduleHeight) {

        // Initialize and update room type counter
        roomTypeCounts.putIfAbsent(roomType, 0);
        roomTypeCounts.put(roomType, roomTypeCounts.get(roomType) + 1);

        if (roomTypeCounts.get(roomType) % modulesInRoom == 1 && roomTypeCounts.get(roomType) > modulesInRoom || modulesInRoom == 1) {
            Map<String, Object> roomCreationResponse = roomService.handleMultiRoomCreation(roomType, roomTypeCounts.get(roomType),
                    projectID, floorID, zoneDetails,
                    roomRegistry, token);
            currentCustomZoneData = (JSONObject) roomCreationResponse.get("customZone");
            roomRegistry = (Map<String, String>) roomCreationResponse.get("listOfRooms");
            currentRoomId = roomCreationResponse.get("roomId").toString();
        } else {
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

        // Validate and update module dimensions
        if (moduleWidth == null && moduleDepth == null && moduleHeight == null) {
            Map<String, String> moduleDimensions = synapseService.getModuleDimension(moduleId);
            moduleWidth = moduleDimensions.get("width");
            moduleHeight = moduleDimensions.get("height");
            moduleDepth = moduleDimensions.get("depth");
            dimension = moduleWidth +" X "+moduleDepth+" X "+moduleHeight;
        } else {
            ReporterInfo("Checking module dimensions for module ID: " + moduleId);
            boolean isValidDimensions = synapseService.checkModuleDimension(moduleId, moduleWidth, moduleDepth, moduleHeight);
            if (isValidDimensions) {
                dimension = moduleWidth +" X "+moduleDepth+" X "+moduleHeight;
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
        shutterObjectId = moduleCreationResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");

        moduleService.updateDimension(projectID, floorID, currentRoomId, moduleObjectIdentifier, moduleWidth, moduleDepth,
                moduleHeight, token);
        moduleService.updateDimension(projectID, floorID, currentRoomId, moduleObjectIdentifier, moduleWidth, moduleDepth, moduleHeight, token);
    }
}
