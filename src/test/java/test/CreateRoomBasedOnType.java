package test;

import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static utility.Utilities.handleCustomZone;


public class CreateRoomBasedOnType extends TestConfig {

    Map<String, String> listOfRooms = new HashMap<>();
    String roomId = "";
    Map<String, String> roomParams = new HashMap<>();
    Map<String, JSONObject> listOfCustomZonesData = new HashMap<>();
    JSONObject customZoneData;
    Response roomRes;
    String zoneId="";
    @Test(dataProvider = "DetailsList")
    void processMultipleRoomTypes(Map<String, String> roomDetails) throws IOException, ParseException, InterruptedException {
        // Extract room details
        String roomType = roomDetails.get("Room Type");
        String roomName = roomDetails.get("Room Name");
        roomParams.put("roomType", roomType);
        roomParams.put("name", roomName);

        // Extract module and dimension details
        String moduleId = roomDetails.get("ModuleId");
        String width = roomDetails.get("width");
        String depth = roomDetails.get("depth");
        String height = roomDetails.get("height");
        String categoryId = roomDetails.get("CategoryID");
        String subCategoryId = roomDetails.get("SubCategoryID");

        // Extract carcass and shutter details
        String carcassCode = roomDetails.get("CarcassCode");
        String carcassName = roomDetails.get("CarcassName");
        String carcassColour = roomDetails.get("CarcassColourCode");
        String shutterCategory = roomDetails.get("ShutterCategory");
        List<Map<String, String>> shutterDetailsList = new ArrayList<>();

        // Extracting shutter 1 details (always present)
        Map<String, String> shutter1 = new HashMap<>();
        shutter1.put("ShutterFinishCode", roomDetails.get("ShutterFinishCode"));
        shutter1.put("ShutterCoreCode", roomDetails.get("ShutterCoreCode"));
        shutter1.put("ShutterColourCode", roomDetails.get("ShutterColourCode"));
        shutter1.put("ShutterSide", roomDetails.get("ShutterSide"));
        shutter1.put("ShutterCategory", roomDetails.get("ShutterCategory"));

        System.out.println("shutter1 "+ shutter1);
        // Add Shutter 1 details to the list (always present)
        shutterDetailsList.add(shutter1);

        // Check if Shutter 2 details are present (check for "1" suffixed keys)
        if (!roomDetails.get("ShutterCoreCode1").isEmpty()) {
            Map<String, String> shutter2 = new HashMap<>();
            shutter2.put("ShutterFinishCode", roomDetails.get("ShutterFinishCode1"));
            shutter2.put("ShutterCoreCode", roomDetails.get("ShutterCoreCode1"));
            shutter2.put("ShutterColourCode", roomDetails.get("ShutterColourCode1"));
            shutter2.put("ShutterSide", roomDetails.get("ShutterSide1"));
            shutter2.put("ShutterCategory", roomDetails.get("ShutterCategory1"));

            // Add Shutter 2 details to the list (only if available)
            shutterDetailsList.add(shutter2);
        }
        System.out.println(shutterDetailsList);

        // Prepare zone data
        Map<String, String> zoneData = new HashMap<>();
        zoneData.put("categoryId", categoryId);
        zoneData.put("subCategoryId", subCategoryId);
        zoneData.put("categoryName", roomDetails.get("categoryName"));
        zoneData.put("subCategoryName", roomDetails.get("subCategoryName"));

        // Internal data
        String internalId = roomDetails.get("internalId");
        String section = roomDetails.get("section");
        String accessaryCode = roomDetails.get("accessoryCode");
        String wardrobeInternalId = "";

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
                System.out.println(internalSection + "   "+ internalCode);
                String sectionDimension = moduleService.internalSectionDimension(width,height,depth,moduleId,internalSection);
                Thread.sleep(5000);
                response = moduleService.addFixedInternalComponent(projectID,floorID,roomId,categoryId,subCategoryId,zoneId,moduleObjectId,moduleId,internalCode,sectionDimension,internalSection,token);
                Assert.assertEquals(200, response.getStatusCode());
            }
        }
        // Adding carcass if details are provided
        if (!carcassCode.isEmpty() && !carcassName.isEmpty() && !carcassColour.isEmpty()) {
            Response carcassResponse = moduleService.applyCarcass(projectID, floorID, roomId, zoneId, carcassCode, carcassName, moduleObjectId, carcassColour, token);
            if (carcassResponse.getStatusCode() == 200) {
                ReporterPass("Carcass applied successfully.");
            } else {
                ReporterFail("Failed to apply carcass. Status code: " + carcassResponse.getStatusCode());
            }
        }

        //Adding Accesories to the Modules
        if (roomType.equals("Kitchen")) {
         response =  moduleService.addAccessories(projectID, floorID, roomId, zoneId, categoryId, subCategoryId, moduleObjectId, shutterObjectId, moduleId, dimension, accessaryCode, token);
           if (response.getStatusCode() == 200){
               ReporterPass("Accesories added Successfully");
           }else{
               ReporterFail("Failed to Add Accessories to the Module "+ response.getStatusCode());
           }
        }

        // Apply shutters if details are provided
            if (shutterCategory.equals("WOODEN")) {
                System.out.println("11111");
                response = moduleService.applyShutter(projectID, floorID, roomId, zoneId, categoryId, subCategoryId, moduleId, moduleObjectId, shutterObjectId,shutterDetailsList, token);
            }else if(shutterCategory.equals("ALUMINIUM")){
                System.out.println("raa");
                response = moduleService.multiPartShutter(projectID,floorID,roomId,zoneId,categoryId,subCategoryId,dimension,moduleId,moduleObjectId,shutterDetailsList,token);
            }
             if (response.getStatusCode() == 200) {
                ReporterPass("Shutter applied successfully.");
            } else {
                ReporterFail("Failed to apply shutter. Status code: " + response.getStatusCode());
            }


        // Handle wardrobe-specific operations
        if (roomType.equals("LivingRoom")) {
            System.out.println(internalId);
            Response internalResponse = null;
            if (!internalId.isEmpty() && !section.isEmpty()) {
                ReporterInfo("Handling wardrobe specific operations for module ID: " + moduleId);
                String sectionDimension = moduleService.internalSectionDimension(width,height,depth,moduleId,section);
                if (subCategoryId.equals("10101") || subCategoryId.equals("10038") || subCategoryId.equals("10100")){
                    internalResponse = moduleService.addInternalComponent(projectID,floorID,roomId,categoryId,subCategoryId,zoneId,moduleObjectId,moduleId,internalId,sectionDimension,section,token);
                }else {
                    internalResponse = moduleService.replaceInternalComponent(projectID, floorID, roomId, moduleId, categoryId, categoryId, moduleObjectId, zoneId, internalId, section, sectionDimension, token);
                }
                if (internalResponse.getStatusCode() == 200) {
                    ReporterPass("Internal component added successfully.");
                    wardrobeInternalId = moduleService.getWardrobeInternalId(internalResponse, internalId);
                } else {
                    ReporterFail("Failed to add internal component. Status code: " + internalResponse.getStatusCode());
                }
            }

            if (!accessaryCode.isEmpty()) {
                Response internAccessResponse = moduleService.addInternalAccesories(projectID, floorID, roomId, categoryId, subCategoryId, width, depth, height, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessaryCode, token);
                if (internAccessResponse.getStatusCode() == 200) {
                    ReporterPass("Internal accessories added successfully.");
                } else {
                    ReporterFail("Failed to add internal accessories. Status code: " + internAccessResponse.getStatusCode());
                }
            }
        }
    }



    public void handleRoomCreation(String roomType, Map<String, String> zoneData) throws InterruptedException {
        String wallpath = "";
        String roomPath = "";
        String customzonePath = "";

        switch (roomType) {
            case "Kitchen":
                wallpath = "payloads/MultiRoomPayloads/kitchenWall.json";
                roomPath = "payloads/MultiRoomPayloads/kitchenRoom.json";
                customzonePath = "payloads/MultiRoomPayloads/kitchenCustomZone.json";
                break;
            case "LivingRoom":
                wallpath = "payloads/MultiRoomPayloads/livingRoomWall.json";
                roomPath = "payloads/MultiRoomPayloads/livingRoom.json";
                customzonePath = "payloads/MultiRoomPayloads/livingCustomZone.json";
                break;
            case "BedRoom":
                wallpath = "payloads/MultiRoomPayloads/bedRoomWall.json";
                roomPath = "payloads/MultiRoomPayloads/bedRoom.json";
                customzonePath = "payloads/MultiRoomPayloads/bedroomCustomZone.json";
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
            System.out.println(room.get("id"));
            System.out.println(room.get("roomType"));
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




    @DataProvider(name = "DetailsList")
    public Map[] DataProvider() throws IOException {
        String csvPath = "CSVinputs/data - Kitchen.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        Map[] data = new Map[details.size()];
        for (int i = 0; i < details.size(); i++) {
            data[i] = details.get(i);
        }
        return data;
    }
}


























































































































