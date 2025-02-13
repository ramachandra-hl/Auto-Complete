package test;

import io.restassured.response.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

import static utility.PropertiesReader.modulesInRoom;
import static utility.Utilities.*;


public class RoomConfigurationWithModuleAddition extends TestConfig {

    String filePath = System.getProperty("dataFile");
    Map<String, String> listOfRooms = new HashMap<>();
    String roomId = "";
    Map<String, String> roomParams = new HashMap<>();
    Map<String, JSONObject> listOfCustomZonesData = new HashMap<>();
    JSONObject customZoneData;
    Response roomRes;
    String zoneId = "";
    Map<String, Integer> roomTypeCounters = new HashMap<>();
    @Test(dataProvider = "DetailsList")
    void processMultipleRoomTypes(Map<String, String> roomDetails) throws IOException, ParseException, InterruptedException {
        // Declare variables for room details
        String roomType = null;
        String roomName = null;

// Declare variables for module and dimension details
        String moduleId = null;
        String width = null;
        String depth = null;
        String height = null;
        String categoryId = null;
        String subCategoryId = null;

// Declare variables for carcass and shutter details
        String carcassCode = null;
        String carcassName = null;
        String carcassColour = null;
        String shutterCategory = null;
        List<Map<String, String>> shutterDetailsList = new ArrayList<>();

// Declare variables for internal data
        String internalId = null;
        String section = null;
        String accessoryCode = null;
        String wardrobeInternalId = null;

        String skirtingType = null;
        String skirtingHeight = null;
        String skirtingModuleId = null;

        String internalWidth = null;
        String internalDepth = null;
        String  internalHeight = null;

        if (isNonEmpty(roomDetails, "internalWidth")) {
            internalWidth = roomDetails.get("internalWidth");
        }
        if (isNonEmpty(roomDetails, "internalDepth")) {
            internalDepth = roomDetails.get("internalDepth");
        }
        if (isNonEmpty(roomDetails, "internalHeight")) {
            internalHeight = roomDetails.get("internalHeight");
        }

// Extract room details
        if (isNonEmpty(roomDetails, "Room Type")) {
            roomType = roomDetails.get("Room Type");
            roomParams.put("roomType", roomType);
        }
        if (isNonEmpty(roomDetails, "Room Name")) {
            roomName = roomDetails.get("Room Name");
            roomParams.put("name", roomName);
        }

// Extract module and dimension details
        if (isNonEmpty(roomDetails, "ModuleId")) {
            moduleId = roomDetails.get("ModuleId");
        }
        if (isNonEmpty(roomDetails, "width")) {
            width = roomDetails.get("width");
        }
        if (isNonEmpty(roomDetails, "depth")) {
            depth = roomDetails.get("depth");
        }
        if (isNonEmpty(roomDetails, "height")) {
            height = roomDetails.get("height");
        }
        if (isNonEmpty(roomDetails, "CategoryID")) {
            categoryId = roomDetails.get("CategoryID");
        }
        if (isNonEmpty(roomDetails, "SubCategoryID")) {
            subCategoryId = roomDetails.get("SubCategoryID");
        }

// Extract carcass and shutter details
        if (isNonEmpty(roomDetails, "CarcassCode")) {
            carcassCode = roomDetails.get("CarcassCode");
        }
        if (isNonEmpty(roomDetails, "CarcassName")) {
            carcassName = roomDetails.get("CarcassName");
        }
        if (isNonEmpty(roomDetails, "CarcassColourCode")) {
            carcassColour = roomDetails.get("CarcassColourCode");
        }
        if (isNonEmpty(roomDetails, "ShutterCategory")) {
            shutterCategory = roomDetails.get("ShutterCategory");
        }

// Extracting shutter 1 details (always present)
        Map<String, String> shutter1 = new HashMap<>();
        if (isNonEmpty(roomDetails, "ShutterFinishCode")) {
            shutter1.put("ShutterFinishCode", roomDetails.get("ShutterFinishCode"));
        }
        if (isNonEmpty(roomDetails, "ShutterCoreCode")) {
            shutter1.put("ShutterCoreCode", roomDetails.get("ShutterCoreCode"));
        }
        if (isNonEmpty(roomDetails, "ShutterColourCode")) {
            shutter1.put("ShutterColourCode", roomDetails.get("ShutterColourCode"));
        }
        if (isNonEmpty(roomDetails, "ShutterSide")) {
            shutter1.put("ShutterSide", roomDetails.get("ShutterSide"));
        }
        if (isNonEmpty(roomDetails, "ShutterCategory")) {
            shutter1.put("ShutterCategory", roomDetails.get("ShutterCategory"));
        }

// Add Shutter 1 details to the list (always present)
        shutterDetailsList.add(shutter1);

// Check if Shutter 2 details are present (check for "1" suffixed keys)
        if (isNonEmpty(roomDetails, "ShutterCoreCode1")) {
            Map<String, String> shutter2 = new HashMap<>();
            if (isNonEmpty(roomDetails, "ShutterFinishCode1")) {
                shutter2.put("ShutterFinishCode", roomDetails.get("ShutterFinishCode1"));
            }
            if (isNonEmpty(roomDetails, "ShutterCoreCode1")) {
                shutter2.put("ShutterCoreCode", roomDetails.get("ShutterCoreCode1"));
            }
            if (isNonEmpty(roomDetails, "ShutterColourCode1")) {
                shutter2.put("ShutterColourCode", roomDetails.get("ShutterColourCode1"));
            }
            if (isNonEmpty(roomDetails, "ShutterSide1")) {
                shutter2.put("ShutterSide", roomDetails.get("ShutterSide1"));
            }
            if (isNonEmpty(roomDetails, "ShutterCategory1")) {
                shutter2.put("ShutterCategory", roomDetails.get("ShutterCategory1"));
            }

            shutterDetailsList.add(shutter2);
        }
        System.out.println(shutterDetailsList);

// Prepare zone data
//        Map<String, String> zoneData = new HashMap<>();
//        if (isNonEmpty(roomDetails, "CategoryID")) {
//            zoneData.put("categoryId", categoryId);
//        }
//        if (isNonEmpty(roomDetails, "SubCategoryID")) {
//            zoneData.put("subCategoryId", subCategoryId);
//        }
//        if (isNonEmpty(roomDetails, "categoryName")) {
//            zoneData.put("categoryName", roomDetails.get("categoryName"));
//        }
//        if (isNonEmpty(roomDetails, "subCategoryName")) {
//            zoneData.put("subCategoryName", roomDetails.get("subCategoryName"));
//        }

// Internal data
        if (isNonEmpty(roomDetails, "internalId")) {
            internalId = roomDetails.get("internalId");
        }
        if (isNonEmpty(roomDetails, "section")) {
            section = roomDetails.get("section");
        }
        if (isNonEmpty(roomDetails, "accessoryCode")) {
            accessoryCode = roomDetails.get("accessoryCode");
        }
        if (isNonEmpty(roomDetails, "wardrobeInternalId")) {
            wardrobeInternalId = roomDetails.get("wardrobeInternalId");
        }

        if (isNonEmpty(roomDetails, "skirtingType")) {
            skirtingType = roomDetails.get("skirtingType");
        }
        if (isNonEmpty(roomDetails, "skirtingHeight")) {
            skirtingHeight = roomDetails.get("skirtingHeight");
        }
        if (isNonEmpty(roomDetails, "skirtingModuleId")) {
            skirtingModuleId = roomDetails.get("skirtingModuleId");
        }



        System.out.println("internal ID : " + internalId);
        Map<String, String> zoneData = new HashMap<>();
        Map<String, String> categoryDetails = synapseService.getCategoryDetails(moduleId);
        categoryId = categoryDetails.get("categoryId");
        subCategoryId = categoryDetails.get("subCategoryId");
        roomType = categoryDetails.get("roomType");
            zoneData.put("categoryId", categoryId);
            zoneData.put("subCategoryId", subCategoryId);
            zoneData.put("categoryName", categoryDetails.get("categoryName"));
            zoneData.put("subCategoryName", categoryDetails.get("subCategoryName"));




        // Initialize the counter for the room type if it doesn't exist
        roomTypeCounters.putIfAbsent(roomType, 0);
        // Increment the counter for the room type
        roomTypeCounters.put(roomType, roomTypeCounters.get(roomType) + 1);
        if (roomTypeCounters.get(roomType) % modulesInRoom == 1 && roomTypeCounters.get(roomType) > modulesInRoom || modulesInRoom == 1) {
            // Call the separate method for the room type
            handleMultiRoomCreation(roomType, roomTypeCounters.get(roomType), zoneData);
        } else {

            // Check if the room already exists
            if (listOfRooms.containsKey(roomType)) {
                System.out.println(listOfRooms.get(roomType));
                roomId = listOfRooms.get(roomType);
                customZoneData = updatePositionInModule(roomType, listOfCustomZonesData.get(roomType), zoneData);
            } else {
                handleRoomCreation(roomType, zoneData);
            }
        }

        // Add custom zone
        ReporterInfo("Adding custom zone for room ID: " + roomId);
        Response zoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
        System.out.println("CD " + customZoneData);
        if (zoneResponse.getStatusCode() == 200) {
            zoneId = zoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + zoneId);
            listOfCustomZonesData.put(roomType, customZoneData);
        } else {
            ReporterFail("Failed to add custom zone. Status code: " + zoneResponse.getStatusCode());
        }

        // Validate and update module dimensions
        if (width == null && depth == null && height == null) {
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
      String moduleobjectId = moduleResponse.jsonPath().getString("objectId");

        String moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
        String assetObjectId = moduleResponse.jsonPath().getString("assets.objectId");
        List<String> shutterObjectId = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");
//        moduleService.updateCounterTopSkirting(projectID,floorID,roomId,categoryId,subCategoryId,moduleobjectId,moduleId,skirtingType,skirtingHeight,width,skirtingModuleId,token);
      //  moduleService.updateDimension(projectID,floorID,roomId,moduleobjectId,width,depth,height,token);
        // check its module required internals
//        Map<String, Map<String, String>> internals = moduleService.getInternals();
//        if (internals.keySet().contains(moduleId)) {
//            Map<String, String> internalIDs = internals.get(moduleId);
//            for (Map.Entry<String, String> internal : internalIDs.entrySet()) {
//                String internalSection = internal.getKey();
//                String internalCode = internal.getValue();
//                String sectionDimension = moduleService.internalSectionDimension(width, height, depth, moduleId, internalSection);
//                Thread.sleep(5000);
//                response = moduleService.addFixedInternalComponent(projectID, floorID, roomId, categoryId, subCategoryId, zoneId, moduleObjectId, moduleId, internalCode, sectionDimension, internalSection, token);
//                Assert.assertEquals(200, response.getStatusCode());
//            }
//        }
        // Adding carcass if details are provided
//        if (carcassCode != null && carcassName != null && carcassColour != null) {
//            System.out.println(carcassCode);
//            Response carcassResponse = moduleService.applyCarcass(projectID, floorID, roomId, zoneId, carcassCode, carcassName, moduleObjectId, carcassColour, token);
//            if (carcassResponse.getStatusCode() == 200) {
//                ReporterPass("Carcass applied successfully.");
//            } else {
//                ReporterFail("Failed to apply carcass. Status code: " + carcassResponse.getStatusCode());
//            }
//        }
//
//        //Adding Accesories to the Modules
//        if (roomType.equalsIgnoreCase("Kitchen") && accessoryCode != null) {
//            System.out.println(accessoryCode);
//            response = moduleService.addAccessories(projectID, floorID, roomId, zoneId, categoryId, subCategoryId, moduleObjectId, shutterObjectId, moduleId, dimension, accessoryCode, token);
//            if (response.getStatusCode() == 200) {
//                ReporterPass("Accesories added Successfully");
//            } else {
//                ReporterFail("Failed to Add Accessories to the Module " + response.getStatusCode());
//            }
//        }
//        Response shutterResponse = null;

// Apply shutters if details are provided
//        if (shutterCategory != null) {
//            switch (shutterCategory) {
//                case "WOODEN":
//                    shutterResponse = moduleService.applyShutter(
//                            projectID, floorID, roomId, zoneId, categoryId, subCategoryId,
//                            moduleId, moduleObjectId, shutterObjectId, shutterDetailsList,
//                            roomType, dimension, token
//                    );
//                    break;
//
//                case "ALUMINIUM":
//                    shutterResponse = moduleService.multiPartShutter(
//                            projectID, floorID, roomId, zoneId, moduleObjectId, shutterDetailsList, token
//                    );
//                    break;
//
//                default:
//                    ReporterFail("Unknown shutter category: " + shutterCategory);
//                    return; // Exit early if the shutter category is invalid
//            }
//
//            // Check response status
//            if (shutterResponse != null && shutterResponse.getStatusCode() == 200) {
//                System.out.println(shutterResponse.asPrettyString());
//                ReporterPass("Shutter applied successfully.");
//            } else if (shutterResponse != null) {
//                ReporterFail("Failed to apply shutter. Status code: " + shutterResponse.getStatusCode());
//            } else {
//                ReporterFail("Shutter response is null. Please check the service.");
//            }
//        }


        // Handle wardrobe-specific operations
         if (roomType.equalsIgnoreCase("LivingRoom")) {
            System.out.println(internalId);
            Response internalResponse = null;
            if (internalId != null) {
                ReporterInfo("Handling wardrobe specific operations for module ID: " + moduleId);
               // String sectionDimension = moduleService.internalSectionDimension(width, height, depth, moduleId, section);
                Map<String, String> internalDetails = synapseService.getInternalDetails(internalId);
                section = internalDetails.get("applicableSections");
                String sectionDimension =  internalWidth + " X " + internalDepth + " X " + internalHeight;
                if (subCategoryId.equals("10101") || subCategoryId.equals("10038") || subCategoryId.equals("10100") || subCategoryId.equals("10077")) {
                    internalResponse = moduleService.addInternalComponent(projectID, floorID, roomId, categoryId, subCategoryId, zoneId, moduleObjectId, moduleId, internalId, sectionDimension, section, token);
                } else {
                    internalResponse = moduleService.replaceInternalComponent(projectID, floorID, roomId, moduleId, categoryId, categoryId, moduleObjectId, zoneId, internalId, section, sectionDimension, token);
                }
                if (internalResponse.getStatusCode() == 200) {
                    ReporterPass("Internal component added successfully.");
                    wardrobeInternalId = moduleService.getWardrobeInternalId(internalResponse, internalId);
                } else {
                    ReporterFail("Failed to add internal component. Status code: " + internalResponse.getStatusCode());
                }
            }

            if (accessoryCode != null) {
                Response internAccessResponse = moduleService.addInternalAccesories(projectID, floorID, roomId, categoryId, subCategoryId, width, depth, height, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessoryCode, token);
                if (internAccessResponse.getStatusCode() == 200) {
                    ReporterPass("Internal accessories added successfully.");
                } else {
                    ReporterFail("Failed to add internal accessories. Status code: " + internAccessResponse.getStatusCode());
                }
            }
        }
    }


    public void handleRoomCreation(String roomType, Map<String, String> zoneData) {
        JSONArray wallPayLoad= updateWallKey(roomType);
        JSONObject roomPayload = updateRoomDetails(roomType,wallPayLoad,roomType);

        String roomName = roomPayload.get("name").toString();
        String customzonePath = getCustomZoneFilePathBasedOnZoneType(roomType);

     customZoneData = Utilities.updatePositionInCustomZone(customzonePath, zoneData);
        // Creating wall
        ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
        Response wallResponse = roomService.createWall(projectID, floorID, token, wallPayLoad);
        if (wallResponse.getStatusCode() == 200) {
            ReporterPass("Wall created successfully.");
        } else {
            ReporterFail("Failed to create wall. Status code: " + wallResponse.getStatusCode());
            return; // Exit if wall creation fails
        }

        // Creating room
        ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
        roomRes = roomService.createRoom(projectID, floorID, token, roomPayload);
        List<Map<String, Object>> rooms = roomRes.jsonPath().getList("rooms");
        boolean roomFound = false;

        for (Map<String, Object> room : rooms) {
            if (room.get("name").toString().equalsIgnoreCase(roomName)) {
                roomId = (String) room.get("id");
                roomFound = true;
            }
        }

        if (roomFound) {
            ReporterPass("Room created successfully with ID: " + roomId);
            listOfRooms.put(roomType, roomId);
        } else {
            ReporterFail("Room ID should not be null for room type: " + roomType);
        }
    }


    public void handleMultiRoomCreation(String roomType, int count, Map<String, String> zoneData) {
        Map<String, Object> payloads = roomService.createMultiRooms(count, roomType);
        JSONObject roomPayload = (JSONObject) payloads.get("roomPayload");
        JSONArray wallPayload = (JSONArray) payloads.get("wallPayload");
        JSONObject zonePayload = (JSONObject) payloads.get("customZonePayload");
        String roomName = roomPayload.get("name").toString();
        customZoneData = Utilities.updatePositionInCustomZone(zonePayload, zoneData);

        // Creating wall
        ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
        Response wallResponse = roomService.createWall(projectID, floorID, token, wallPayload);
        if (wallResponse.getStatusCode() == 200) {
            ReporterPass("Wall created successfully.");
        } else {
            ReporterFail("Failed to create wall. Status code: " + wallResponse.getStatusCode());
            return; // Exit if wall creation fails
        }

        // Creating room
        ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
        roomRes = roomService.createRoom(projectID, floorID, token, roomPayload);
        List<Map<String, Object>> rooms = roomRes.jsonPath().getList("rooms");
        boolean roomFound = false;
        for (Map<String, Object> room : rooms) {
            if (room.get("name").toString().equalsIgnoreCase(roomName)) {
                roomId = (String) room.get("id");
                roomFound = true;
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
        String csvPath = "CSVinputs/InternalsModules .csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        Map[] data = new Map[details.size()];
        for (int i = 0; i < details.size(); i++) {
            data[i] = details.get(i);
        }
        return data;
    }

}


























































































































