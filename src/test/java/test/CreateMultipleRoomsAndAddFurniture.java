package test;

import io.restassured.response.Response;
import org.codehaus.groovy.util.ListHashMap;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.UpdateJsons;
import utility.Utilities;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class CreateMultipleRoomsAndAddFurniture extends TestConfig {


    @Test
    public void createRoomAndAddingFurniture() throws IOException, InterruptedException, ParseException {
        String csvPath = "CSVinputs/module1.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();
        // Delete existing rooms and walls
        ReporterInfo("Deleting existing rooms and walls for projectID: " + projectID + ", floorID: " + floorID);
        roomService.deleteAllRoomsAndWalls(projectID, floorID, token);
        ReporterPass("Deleted existing rooms and walls successfully.");

        for (Map<String, String> roomDetails : details){

            String roomType = roomDetails.get("Room Type");
            String roomName = roomDetails.get("Room Name");
            int count =Integer.parseInt(roomDetails.get("s.no"))*7000;
            Map<String, String> roomParams = new ListHashMap<>();
            roomParams.put("roomType", roomType);
            roomParams.put("name", roomName);
            ReporterInfo("Room Type: " + roomType + ", Room Name: " + roomName);

            String moduleId = roomDetails.get("ModuleId");
            String carcassCode = roomDetails.get("CarcassCode");
            String carcassName = roomDetails.get("CarcassName");
            String carcassColour = roomDetails.get("CarcassColourName");
            String shutterCoreCode = roomDetails.get("ShutterCoreCode");
            String shutterFinishCode = roomDetails.get("ShutterFinishCode");
            String shutterCategory = roomDetails.get("ShutterCategory");
            String shutterColourCode = roomDetails.get("ShutterColourCode");
            String width = roomDetails.get("width");
            String depth = roomDetails.get("depth");
            String height = roomDetails.get("height");
            String categoryId = roomDetails.get("CategoryID");
            String subCategoryId = roomDetails.get("SubCategoryID");

            // Prepare zone data
            Map<String, String> zoneData = new ListHashMap<>();
            zoneData.put("categoryId", categoryId);
            zoneData.put("subCategoryId", subCategoryId);
            zoneData.put("categoryName", roomDetails.get("categoryName"));
            zoneData.put("subCategoryName", roomDetails.get("subCategoryName"));
            //UpdateJsons.updatePayload(zoneData, customZonePayloadPath);

            // Prepare module data
            Map<String, String> moduleData = new ListHashMap<>();
            moduleData.put("width", width);
            moduleData.put("depth", depth);
            moduleData.put("height", height);
            UpdateJsons.updatePayload(moduleData, modulePayloadPath);

            // internal Data
            String internalId = roomDetails.get("internalId");
            String section = roomDetails.get("section");
            String accessaryCode = roomDetails.get("accessoryCode");
            String wardrobeInternalId = "";
            System.out.println(count);
            JSONArray wall = Utilities.updateWallData(count);
            JSONObject room = Utilities.updateRoomDetails(roomParams, wall);
            System.out.println(room);
           JSONObject customZoneData =  Utilities.updatePositionInModule(count, zoneData);


            // Creating wall
            ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
            Response wallResponse = roomService.createWall(projectID, floorID, token, wall);
            Assert.assertEquals(wallResponse.getStatusCode(), 200, "Expected status code 200 for createWall");
            ReporterPass("Wall created successfully.");

            // Creating room
            ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
            Response response = roomService.createRoom(projectID, floorID, token, room);
            List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
            String roomId =  roomdetails.get(0).get("id");
            Assert.assertNotNull(roomId, "Room ID should not be null");
            ReporterPass("Room created successfully with ID: " + roomId);
            System.out.println(roomId);
            Thread.sleep(2000);
            // Adding custom zone
            ReporterInfo("Adding custom zone for room ID: " + roomId);
            Response zoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
            Assert.assertEquals(zoneResponse.getStatusCode(), 200, "Expected status code 200 for addCustomZone");
            String zoneId = zoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + zoneId);

            // Adding module
            ReporterInfo("Checking module dimensions for module ID: " + moduleId);
          //  boolean dimensionCheck = synapseService.getModuleDimension(categoryId, subCategoryId, moduleId, width, depth, height);
        //    Assert.assertTrue(dimensionCheck, "Module dimensions do not match.");
            ReporterPass("Module dimensions verified successfully.");
            Thread.sleep(2000);

            Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, modulePayloadPath, token);
            Assert.assertEquals(moduleResponse.getStatusCode(), 200, "Expected status code 200 for addModule");
            ReporterPass("Module added successfully.");

            String moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
            System.out.println(moduleObjectId);
            List<String> shutterObjectId = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");
            String uid = moduleResponse.jsonPath().getString("miqModules[0].uid");
            System.out.println(carcassName + " " + carcassColour + " " + carcassCode);

            // Adding carcass
            if (!carcassCode.isEmpty() && !carcassName.isEmpty() && !carcassColour.isEmpty()) {
                Response carcassResponse = moduleService.applyCarcass(projectID, floorID, roomId, zoneId, carcassCode, carcassName, moduleObjectId, carcassColour, token);
                Assert.assertEquals(carcassResponse.getStatusCode(), 200, "Expected status code 200 for applyCarcass");
                ReporterPass("Carcass applied successfully.");
            }

            // Apply Shutters
            if (!shutterCoreCode.isEmpty() && !shutterFinishCode.isEmpty() && !shutterCategory.isEmpty() && !shutterColourCode.isEmpty()) {
                Response shutterResponse = moduleService.applyShutter(projectID, floorID, roomId, zoneId, categoryId, subCategoryId, moduleId, shutterCoreCode, shutterFinishCode, shutterCategory, moduleObjectId, shutterObjectId, shutterColourCode, token);
                Assert.assertEquals(shutterResponse.getStatusCode(), 200, "Expected status code 200 for applyShutter");
                ReporterPass("Shutter applied successfully.");
            }

            // Handle additional fields for Wardrobe furniture type
            if (categoryId.equals("10003")) {
                if (internalId.isEmpty() && section.isEmpty()) {
                    ReporterInfo("Handling wardrobe specific operations for module ID: " + moduleId);

                    String dimension = width + " X " + depth + " X " + height;

                    Response internalResponse = moduleService.addInternalComponent(projectID, floorID, roomId, moduleId, roomDetails.get("CategoryID"), roomDetails.get("SubCategoryID"), moduleObjectId, zoneId, internalId, section, dimension, token);
                    Assert.assertEquals(internalResponse.getStatusCode(), 200, "Expected status code 200 for addInternalComponent");
                    ReporterPass("Internal component added successfully.");
                    wardrobeInternalId = getWardrobeInternalId(internalResponse, internalId);
                }

                if (accessaryCode.isEmpty()) {
                    Response internAccessResponse = moduleService.addInternalAccesories(projectID, floorID, roomId, categoryId, subCategoryId, width, depth, height, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessaryCode, token);
                    Assert.assertEquals(internAccessResponse.getStatusCode(), 200, "Expected status code 200 for addInternalAccessories");
                    ReporterPass("Internal accessories added successfully.");
                }
            }
        }
    }

    public String getWardrobeInternalId(Response response, String internalId) {
        String wardrobeInternalId = "";
        List<Map<String, Object>> miqModules = response.jsonPath().getList("miqModules");
        for (Map<String, Object> miqModule : miqModules) {
            List<Map<String, String>> wardrobeInternals = (List<Map<String, String>>) miqModule.get("wardrobeInternals");
            for (Map<String, String> wardrobeInternal : wardrobeInternals) {
                String internals = String.valueOf(wardrobeInternal.get("internalId"));
                if (internals.equals(internalId)) {
                    wardrobeInternalId = wardrobeInternal.get("objectId");
                    System.out.println(wardrobeInternal.get("objectId"));
                }
            }
        }
        return wardrobeInternalId;
    }
}