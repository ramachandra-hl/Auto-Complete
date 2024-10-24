package test;

import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.Test;
import services.NucleausService;
import utility.ReadDataFromCSV;
import utility.UpdateJsons;
import utility.Utilities;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static utility.PropertiesReader.synapseUrl;

public class CreateRoomBasedOnType extends TestConfig {
    private String csvPath = "CSVinputs/data.csv";
    private ReadDataFromCSV csvReader;
    private List<Map<String, String>> data;

    Map<String, String> listOfRooms = new HashMap<>();
    String roomId = "";
    Map<String, String> roomParams = new HashMap<>();
    Map<String, JSONObject> listOfCustomZonesData = new HashMap<>();

    public CreateRoomBasedOnType() throws IOException {
        csvReader = new ReadDataFromCSV(csvPath);
        data = csvReader.readCSVAsListOfMaps();
    }


    @Test
    void processMultipleRoomTypes() throws IOException, ParseException, InterruptedException {


        roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

        for (Map<String, String> roomDetails : data) {
            String roomType = roomDetails.get("Room Type");
            String roomName = roomDetails.get("Room Name");
            roomParams.put("roomType", roomType);
            roomParams.put("name", roomName);

            String moduleId = roomDetails.get("ModuleId");
            String width = roomDetails.get("width");
            String depth = roomDetails.get("depth");
            String height = roomDetails.get("height");
            String categoryId = roomDetails.get("CategoryID");
            String subCategoryId = roomDetails.get("SubCategoryID");
            String carcassCode = roomDetails.get("CarcassCode");
            String carcassName = roomDetails.get("CarcassName");
            String carcassColour = roomDetails.get("CarcassColourName");
            String shutterCoreCode = roomDetails.get("ShutterCoreCode");
            String shutterFinishCode = roomDetails.get("ShutterFinishCode");
            String shutterCategory = roomDetails.get("ShutterCategory");
            String shutterColourCode = roomDetails.get("ShutterColourCode");


            // Prepare zone data
            Map<String, String> zoneData = new HashMap<>();
            zoneData.put("categoryId", categoryId);
            zoneData.put("subCategoryId", subCategoryId);
            zoneData.put("categoryName", roomDetails.get("categoryName"));
            zoneData.put("subCategoryName", roomDetails.get("subCategoryName"));

            // Prepare module data
            Map<String, String> moduleData = new HashMap<>();
            moduleData.put("width", width);
            moduleData.put("depth", depth);
            moduleData.put("height", height);

            //internal data

            String internalId = roomDetails.get("internalId");
            String section = roomDetails.get("section");
            String accessaryCode = roomDetails.get("accessoryCode");

            // Update module payload
            UpdateJsons.updatePayload(moduleData, modulePayloadPath);
            JSONObject customZoneData;
            String wardrobeInternalId = "";
            boolean flag = false;
            for (Map.Entry<String, String> ids : listOfRooms.entrySet()) {
                if (ids.getKey().equals(roomType)) {
                    flag = true;
                }
            }
            if (flag) {
                roomId = listOfRooms.get(roomType);
                customZoneData = Utilities.updatePositionInModule(listOfCustomZonesData.get(roomType), zoneData);
            } else {
                String wallpath = "";
                String roomPath = "";
                String customzonePath = "";

                switch (roomType) {
                    case "Kitchen":
                        wallpath = "payloads/MultiRoomPayloads/kitchenwall.json";
                        roomPath = "payloads/MultiRoomPayloads/kitchenroom.json";
                        customzonePath = "payloads/MultiRoomPayloads/kitchenCustomZone.json";
                        break;
                    case "LivingRoom":
                        wallpath = "payloads/MultiRoomPayloads/livingroomwall.json";
                        roomPath = "payloads/MultiRoomPayloads/livingroom.json";
                        customzonePath = "payloads/MultiRoomPayloads/livingCustomZone.json";

                        break;
                    case "BedRoom":
                        wallpath = "payloads/MultiRoomPayloads/bedroomWall.json";
                        roomPath = "payloads/MultiRoomPayloads/bedroom.json";
                        customzonePath = "payloads/MultiRoomPayloads/bedroomCustomZone.json";

                        break;
                    default:

                        break;
                }
                customZoneData = Utilities.updatePositionInCustomZone(customzonePath, zoneData);
                System.out.println(roomPath);
                // Creating wall
                ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
                Response wallResponse = roomService.createWall(projectID, floorID, token, wallpath);
                Assert.assertEquals(wallResponse.getStatusCode(), 200, "Expected status code 200 for createWall");
                ReporterPass("Wall created successfully.");

                // Creating room
                ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
                Response response = roomService.createRoom(projectID, floorID, token, roomPath);
                List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
                roomId = roomdetails.get(0).get("id");
                Assert.assertNotNull(roomId, "Room ID should not be null");
                ReporterPass("Room created successfully with ID: " + roomId);
                Thread.sleep(2000);
                listOfRooms.put(roomType, roomId);

            }
            ReporterInfo("Adding custom zone for room ID: " + roomId);
            Response zoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
            Assert.assertEquals(zoneResponse.getStatusCode(), 200, "Expected status code 200 for addCustomZone");
            String zoneId = zoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + zoneId);
            listOfCustomZonesData.put(roomType, customZoneData);

            ReporterInfo("Checking module dimensions for module ID: " + moduleId);
            boolean dimensionCheck = synapseService.checkModuleDimension( moduleId, width, depth, height);
            Assert.assertTrue(dimensionCheck, "Module dimensions do not match.");
            ReporterPass("Module dimensions verified successfully.");

            Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, modulePayloadPath, token);
            Assert.assertEquals(moduleResponse.getStatusCode(), 200, "Expected status code 200 for addModule");
            ReporterPass("Module added successfully.");
            System.out.println(roomId + "   e  " + zoneId + "  m  " + moduleId);

            String moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
            List<String> shutterObjectId = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");
            String uid = moduleResponse.jsonPath().getString("miqModules[0].uid");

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
                    wardrobeInternalId = moduleService.getWardrobeInternalId(internalResponse, internalId);
                }

                if (accessaryCode.isEmpty()) {
                    Response internAccessResponse = moduleService.addInternalAccesories(projectID, floorID, roomId, categoryId, subCategoryId, width, depth, height, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessaryCode, token);
                    Assert.assertEquals(internAccessResponse.getStatusCode(), 200, "Expected status code 200 for addInternalAccessories");
                    ReporterPass("Internal accessories added successfully.");
                }
            }
        }
    }

    @Test
    public void dd(){
        NucleausService nucleausService = new NucleausService();
        Response res = nucleausService.getModuleDetailsFromNucleus("10197");
        System.out.println(res.asPrettyString());
    }
}



























































































































//    @Test
//     void processRooms() throws IOException, ParseException {
//
//
//        roomService.deleteAllRoomsAndWalls(projectID, floorID, token);
//
//        for (Map<String, String> roomDetails : data) {
//            String roomType = roomDetails.get("Room Type");
//            String roomName = roomDetails.get("Room Name");
//            roomParams.put("roomType", roomType);
//            roomParams.put("name", roomName);
//
//            String moduleId = roomDetails.get("ModuleId");
//            String width = roomDetails.get("width");
//            String depth = roomDetails.get("depth");
//            String height = roomDetails.get("height");
//            String categoryId = roomDetails.get("CategoryID");
//            String subCategoryId = roomDetails.get("SubCategoryID");
//            String carcassCode = roomDetails.get("CarcassCode");
//            String carcassName = roomDetails.get("CarcassName");
//            String carcassColour = roomDetails.get("CarcassColourName");
//            String shutterCoreCode = roomDetails.get("ShutterCoreCode");
//            String shutterFinishCode = roomDetails.get("ShutterFinishCode");
//            String shutterCategory = roomDetails.get("ShutterCategory");
//            String shutterColourCode = roomDetails.get("ShutterColourCode");
//
//
//            // Prepare zone data
//            Map<String, String> zoneData = new HashMap<>();
//            zoneData.put("categoryId", categoryId);
//            zoneData.put("subCategoryId", subCategoryId);
//            zoneData.put("categoryName", roomDetails.get("categoryName"));
//            zoneData.put("subCategoryName", roomDetails.get("subCategoryName"));
//
//            // Prepare module data
//            Map<String, String> moduleData = new HashMap<>();
//            moduleData.put("width", width);
//            moduleData.put("depth", depth);
//            moduleData.put("height", height);
//
//            //internal data
//
//            String internalId = roomDetails.get("internalId");
//            String section = roomDetails.get("section");
//            String accessaryCode = roomDetails.get("accessoryCode");
//
//            // Update module payload
//            UpdateJsons.updatePayload(moduleData, modulePayloadPath);
//           JSONObject customZoneData ;
////            JSONObject  roomJson;
//            String wardrobeInternalId="";
//            boolean flag = false;
//            for(Map.Entry<String, String> ids : listOfRooms.entrySet()){
//                if (ids.getKey().equals(roomType)){
//                    flag=true;
//                }
//            }
//            if (flag){
//                roomId = listOfRooms.get(roomType);
//                customZoneData = Utilities.updatePositionInModule(listOfCustomZonesData.get(roomType), zoneData);
//            }else {
//                System.out.println(roomParams);
//            JSONArray   wallJson = Utilities.updateWallData(count*distance);
//                System.out.println(wallJson);
//           JSONObject  roomJson = Utilities.updateRoomDetails(roomParams,wallJson);
//                System.out.println(roomJson);
//             customZoneData = Utilities.updatePositionInModule(count*distance, zoneData);
//                count++;
//                // Creating wall
//                ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
//                Response wallResponse = roomService.createWall(projectID, floorID, token, wallJson);
//                Assert.assertEquals(wallResponse.getStatusCode(), 200, "Expected status code 200 for createWall");
//                ReporterPass("Wall created successfully.");
//
//                // Creating room
//                ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
//                Response response = roomService.createRoom(projectID, floorID, token, roomJson);
//                List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
//                 roomId =  roomdetails.get(0).get("id");
//                Assert.assertNotNull(roomId, "Room ID should not be null");
//                ReporterPass("Room created successfully with ID: " + roomId);
//                listOfRooms.put(roomType, roomId);
//
//            }
//            ReporterInfo("Adding custom zone for room ID: " + roomId);
//            Response zoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
//            Assert.assertEquals(zoneResponse.getStatusCode(), 200, "Expected status code 200 for addCustomZone");
//            String zoneId = zoneResponse.jsonPath().getString("objectId");
//            ReporterPass("Custom zone added successfully with ID: " + zoneId);
//            listOfCustomZonesData.put(roomType, customZoneData);
//
//
//            Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, modulePayloadPath, token);
//            Assert.assertEquals(moduleResponse.getStatusCode(), 200, "Expected status code 200 for addModule");
//            ReporterPass("Module added successfully.");
//            System.out.println(roomId+"   e  "+ zoneId+"  m  "+ moduleId);
//
//            String moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
//            List<String> shutterObjectId = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");
//            String uid = moduleResponse.jsonPath().getString("miqModules[0].uid");
//
//            // Adding carcass
//            if (!carcassCode.isEmpty() && !carcassName.isEmpty() && !carcassColour.isEmpty()) {
//                Response carcassResponse = moduleService.applyCarcass(projectID, floorID, roomId, zoneId, carcassCode, carcassName, moduleObjectId, carcassColour, token);
//                Assert.assertEquals(carcassResponse.getStatusCode(), 200, "Expected status code 200 for applyCarcass");
//                ReporterPass("Carcass applied successfully.");
//            }
//
//            // Apply Shutters
//            if (!shutterCoreCode.isEmpty() && !shutterFinishCode.isEmpty() && !shutterCategory.isEmpty() && !shutterColourCode.isEmpty()) {
//                Response shutterResponse = moduleService.applyShutter(projectID, floorID, roomId, zoneId, categoryId, subCategoryId, moduleId, shutterCoreCode, shutterFinishCode, shutterCategory, moduleObjectId, shutterObjectId, shutterColourCode, token);
//                Assert.assertEquals(shutterResponse.getStatusCode(), 200, "Expected status code 200 for applyShutter");
//                ReporterPass("Shutter applied successfully.");
//            }
//
//            // Handle additional fields for Wardrobe furniture type
//            if (categoryId.equals("10003")) {
//                if (internalId.isEmpty() && section.isEmpty()) {
//                    ReporterInfo("Handling wardrobe specific operations for module ID: " + moduleId);
//
//                    String dimension = width + " X " + depth + " X " + height;
//
//                    Response internalResponse = moduleService.addInternalComponent(projectID, floorID, roomId, moduleId, roomDetails.get("CategoryID"), roomDetails.get("SubCategoryID"), moduleObjectId, zoneId, internalId, section, dimension, token);
//                    Assert.assertEquals(internalResponse.getStatusCode(), 200, "Expected status code 200 for addInternalComponent");
//                    ReporterPass("Internal component added successfully.");
//                    wardrobeInternalId = moduleService.getWardrobeInternalId(internalResponse, internalId);
//                }
//
//                if (accessaryCode.isEmpty()) {
//                    Response internAccessResponse = moduleService.addInternalAccesories(projectID, floorID, roomId, categoryId, subCategoryId, width, depth, height, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessaryCode, token);
//                    Assert.assertEquals(internAccessResponse.getStatusCode(), 200, "Expected status code 200 for addInternalAccessories");
//                    ReporterPass("Internal accessories added successfully.");
//                }
//            }
//        }
//    }
//}
