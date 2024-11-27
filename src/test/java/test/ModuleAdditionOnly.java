package test;

import io.restassured.response.Response;
import org.codehaus.groovy.util.ListHashMap;
import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static utility.Utilities.handleCustomZone;

public class ModuleAdditionOnly extends TestConfig {

    Map<String, String> listOfRooms = new HashMap<>();
    String roomId = "";
    Map<String, String> roomParams = new HashMap<>();
    Map<String, JSONObject> listOfCustomZonesData = new HashMap<>();
    JSONObject customZoneData;
    Response roomRes;
    String zoneId="";

    @Test
    public void addFurnitureToRoom() throws IOException {


        String csvPath = System.getProperty("filePath");
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();
        roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

        for (Map<String, String> roomDetails : details) {
            System.out.println(roomDetails);
            String roomType = roomDetails.get("Room Type");
            String width = roomDetails.get("width");
            String depth = roomDetails.get("depth");
            String height = roomDetails.get("height");
            String categoryId = roomDetails.get("CategoryID");
            String subCategoryId = roomDetails.get("SubCategoryID");
            String moduleId = roomDetails.get("ModuleId");

            Map<String, String> zoneData = new ListHashMap<>();
            zoneData.put("categoryId", categoryId);
            zoneData.put("subCategoryId", subCategoryId);
            zoneData.put("categoryName", roomDetails.get("categoryName"));
            zoneData.put("subCategoryName", roomDetails.get("subCategoryName"));

            // Check if the room already exists
            if (listOfRooms.containsKey(roomType)) {
                System.out.println(listOfRooms.get(roomType));
                roomId = listOfRooms.get(roomType);
                customZoneData = handleCustomZone(roomType,listOfCustomZonesData.get(roomType), zoneData);
            } else {
                handleRoomCreation(roomType, zoneData);
            }

            // Add custom zone
            ReporterInfo("Adding custom zone for room ID: " + roomId);
            Response zoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
            if (zoneResponse.getStatusCode() == 200) {
                zoneId = zoneResponse.jsonPath().getString("objectId");
                ReporterPass("Custom zone added successfully with ID: " + zoneId);
                listOfCustomZonesData.put(roomType, customZoneData);
            } else {
                ReporterFail("Failed to add custom zone. Status code: " + zoneResponse.getStatusCode());
            }


            // Validate and update module dimensions
            if (width.isEmpty() && depth.isEmpty() && height.isEmpty()) {
                Map<String, String> dimension = synapseService.getModuleDimension(moduleId);
                width = dimension.get("width");
                height = dimension.get("height");
                depth = dimension.get("depth");
            } else {
                ReporterInfo("Checking module dimensions for module ID: " + moduleId);
                boolean dimensionCheck = synapseService.checkModuleDimension(moduleId, width, depth, height);
                if (dimensionCheck) {
                    ReporterPass("Module dimensions verified successfully.");
                } else {
                    ReporterFail("Module dimensions do not match.");
                }
            }
            String dimension = width + " X " + depth + " X " + height;

            // Add module
            Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, width, depth, height, token);
            if (moduleResponse.getStatusCode() == 200) {
                ReporterPass("Module added successfully.");
            } else {
                ReporterFail("Failed to add module. Status code: " + moduleResponse.getStatusCode());
            }
            // Retrieve module details
            String moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
            List<String> shutterObjectId = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");

            // check its module required internals
            Map<String, Map<String, String>> internals = moduleService.getInternals();
            if(internals.keySet().contains(moduleId)){
                Map<String, String> internalIDs = internals.get(moduleId);
                for (Map.Entry<String, String> internal : internalIDs.entrySet()){
                    String internalSection = internal.getKey();
                    String internalCode = internal.getValue();
                    String sectionDimension = moduleService.internalSectionDimension(width,height,depth,moduleId,internalSection);
                    response = moduleService.addFixedInternalComponent(projectID,floorID,roomId,categoryId,subCategoryId,zoneId,moduleObjectId,moduleId,internalCode,sectionDimension,internalSection,token);
                    Assert.assertEquals(200, response.getStatusCode());
                }
            }
        }
    }

    public void handleRoomCreation(String roomType, Map<String, String> zoneData)  {
        String wallpath = "";
        String roomPath = "";
        String customzonePath = "";
        String filePath = "payloads";
        switch (roomType) {
            case "Kitchen":
                wallpath = filePath+"/kitchenWall.json";
                roomPath = filePath+"/kitchenRoom.json";
                customzonePath = filePath+"/kitchenCustomZone.json";
                break;
            case "LivingRoom":
                wallpath = filePath+"/livingRoomWall.json";
                roomPath = filePath+"/livingRoom.json";
                customzonePath = filePath+"/livingCustomZone.json";
                break;
            case "BedRoom":
                wallpath = filePath+"/bedRoomWall.json";
                roomPath = filePath+"/bedRoom.json";
                customzonePath = filePath+"/bedRoomCustomZone.json";
                break;
            case "BathRoom" :
                wallpath = filePath+"/bathRoomWall.json";
                roomPath = filePath+"/bathRoom.json";
                customzonePath = filePath+"/bathRoomCustomZone.json";
                break;

            default:
                ReporterFail("Unknown room type: " + roomType);
                return; // Exit method if room type is unknown
        }

        customZoneData = Utilities.updatePositionInCustomZone(customzonePath, zoneData);

        // Creating wall
        ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
        Response wallResponse = roomService.createWall(projectID, floorID, token, wallpath);
        if (wallResponse.getStatusCode() == 200) {
            ReporterPass("Wall created successfully.");
        } else {
            ReporterFail("Failed to create wall. Status code: " + wallResponse.getStatusCode());
            return; // Exit if wall creation fails
        }

        // Creating room
        ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
        roomRes = roomService.createRoom(projectID, floorID, token, roomPath);
        List<Map<String, Object>> rooms = roomRes.jsonPath().getList("rooms");
        boolean roomFound = false;

        for (Map<String, Object> room : rooms) {
            if (room.get("roomType").toString().equalsIgnoreCase(roomType)) {
                roomId = (String) room.get("id");
                roomFound = true;
                break; // Exit loop once room is found
            }
        }

        if (roomFound) {
            ReporterPass("Room created successfully with ID: " + roomId);
            listOfRooms.put(roomType, roomId);
        } else {
            ReporterFail("Room ID should not be null for room type: " + roomType);
        }
    }

}
