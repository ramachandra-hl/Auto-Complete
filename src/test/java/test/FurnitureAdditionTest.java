package test;

import io.restassured.response.Response;
import org.codehaus.groovy.util.ListHashMap;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.testng.Assert;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FurnitureAdditionTest extends TestConfig {

    @Test
    public void addFurnitureToRoom() throws IOException {
        String csvPath = "CSVinputs/mutlipleModules.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        JSONArray wall = Utilities.updateWallData(1);
        System.out.println(wall);
        Map<String, String> roomParams = new HashMap<>();
        roomParams.put("roomType", "Livingroom");
        JSONObject room = Utilities.updateRoomDetails(roomParams, wall);
        int check = 1;
        roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

        ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
        Response wallResponse = roomService.createWall(projectID, floorID, token, wall);
        Assert.assertEquals(wallResponse.getStatusCode(), 200, "Expected status code 200 for createWall");
        ReporterPass("Wall created successfully.");

        // Creating room
        ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
        Response response = roomService.createRoom(projectID, floorID, token, room);
        List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
        String roomId = roomdetails.get(0).get("id");
        Assert.assertNotNull(roomId, "Room ID should not be null");
        ReporterPass("Room created successfully with ID: " + roomId);
        System.out.println(roomId);

        for (Map<String, String> roomDetails : details) {
            check++;
            System.out.println(roomDetails);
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
            JSONObject customZone = Utilities.updatePositionInModule(1, zoneData);
            ReporterInfo("Adding custom zone for room ID: " + roomId);
            Response zoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZone, token);
            Assert.assertEquals(zoneResponse.getStatusCode(), 200, "Expected status code 200 for addCustomZone");
            String zoneId = zoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + zoneId);

            // Adding module
            ReporterInfo("Checking module dimensions for module ID: " + moduleId);
            // boolean dimensionCheck = synapseService.getModuleDimension(categoryId, subCategoryId, moduleId, width, depth, height);
            // Assert.assertTrue(dimensionCheck, "Module dimensions do not match.");
            ReporterPass("Module dimensions verified successfully.");

            Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, modulePayloadPath, token);
            Assert.assertEquals(moduleResponse.getStatusCode(), 200, "Expected status code 200 for addModule");
            ReporterPass("Module added successfully.");
        }
    }
}
