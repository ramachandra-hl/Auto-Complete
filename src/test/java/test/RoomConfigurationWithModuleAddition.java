package test;

import io.restassured.response.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;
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
    String dimension = null;
    List<String> shutterObjectId = null;
    String moduleObjectId = null;
    String assetObjectId = null;

    @Test(dataProvider = "DetailsList")
    void processMultipleRoomTypes(Map<String, String> roomDetails) throws IOException, ParseException, InterruptedException {
        String categoryId = null;
        String subCategoryId = null;

        // Declare variables for room details
        String roomType = getValue(roomDetails, "Room Type");
        String roomName = getValue(roomDetails, "Room Name");

// Room parameters
        roomParams.put("roomType", roomType);
        roomParams.put("name", roomName);

// Module and dimension details
        String moduleId = getValue(roomDetails, "ModuleId");
        String moduleName = getValue(roomDetails, "Modulename");
        String width = getValue(roomDetails, "width");
        String depth = getValue(roomDetails, "depth");
        String height = getValue(roomDetails, "height");

// Carcass and shutter details
        String carcassCode = getValue(roomDetails, "CarcassCode");
        String carcassName = getValue(roomDetails, "CarcassName");
        String carcassColour = getValue(roomDetails, "CarcassColourCode");
        String shutterCategory = getValue(roomDetails, "ShutterCategory");

// Internal data
        String internalWidth = getValue(roomDetails, "internalWidth");
        String internalDepth = getValue(roomDetails, "internalDepth");
        String internalHeight = getValue(roomDetails, "internalHeight");
        String internalId = getValue(roomDetails, "internalId");
        String section = getValue(roomDetails, "section");
        String accessoryCode = getValue(roomDetails, "accessoryCode");
        String wardrobeInternalId = getValue(roomDetails, "wardrobeInternalId");
        String skirtingType = getValue(roomDetails, "skirtingType");
        String skirtingHeight = getValue(roomDetails, "skirtingHeight");
        String skirtingModuleId = getValue(roomDetails, "skirtingModuleId");



// Extract shutter details dynamically
        List<Map<String, String>> shutterDetailsList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {  // Handle Shutter1 and Shutter2
            String suffix = (i == 0) ? "" : "1";  // First shutter has no suffix, second has '1'
            if (isNonEmpty(roomDetails, "ShutterCoreCode" + suffix)) {
                Map<String, String> shutter = new HashMap<>();
                shutter.put("ShutterFinishCode", getValue(roomDetails, "ShutterFinishCode" + suffix));
                shutter.put("ShutterCoreCode", getValue(roomDetails, "ShutterCoreCode" + suffix));
                shutter.put("ShutterColourCode", getValue(roomDetails, "ShutterColourCode" + suffix));
                shutter.put("ShutterSide", getValue(roomDetails, "ShutterSide" + suffix));
                shutter.put("ShutterCategory", getValue(roomDetails, "ShutterCategory" + suffix));
                shutterDetailsList.add(shutter);
            }
        }



        Map<String, String> zoneData = new HashMap<>();
        System.out.println("module Id : "+moduleId);
        Map<String, String> categoryDetails = synapseService.getCategoryDetails(moduleId);
        categoryId = categoryDetails.get("categoryId");
        subCategoryId = categoryDetails.get("subCategoryId");
        if (roomType == null) {
            roomType = categoryDetails.get("roomType");
        }
            zoneData.put("categoryId", categoryId);
            zoneData.put("subCategoryId", subCategoryId);
            zoneData.put("categoryName", categoryDetails.get("categoryName"));
            zoneData.put("subCategoryName", categoryDetails.get("subCategoryName"));
            zoneData.put("moduleName", moduleName);

        handleRoomAndModule(roomType, zoneData, moduleId, width, depth, height, categoryId, subCategoryId);
        applyCarcassForModule(carcassCode,carcassName,moduleObjectId,carcassColour);
        addAccessoriesToKitchenModule(categoryId,subCategoryId,moduleObjectId,shutterObjectId,moduleId,dimension,accessoryCode,roomType);
        applyShutterForModule(categoryId,subCategoryId,moduleId,moduleObjectId,shutterObjectId,shutterDetailsList,roomType,dimension,shutterCategory);
        processWardrobeComponents(moduleId,categoryId,subCategoryId,moduleObjectId,internalId,internalWidth,internalDepth,internalHeight,accessoryCode,roomType);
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

    private void handleRoomAndModule(String roomType, Map<String, String> zoneData, String moduleId, String width, String depth, String height, String categoryId, String subCategoryId) {
        // Initialize and update room type counter
        roomTypeCounters.putIfAbsent(roomType, 0);
        roomTypeCounters.put(roomType, roomTypeCounters.get(roomType) + 1);

        if (roomTypeCounters.get(roomType) % modulesInRoom == 1 && roomTypeCounters.get(roomType) > modulesInRoom || modulesInRoom == 1) {
            handleMultiRoomCreation(roomType, roomTypeCounters.get(roomType), zoneData);
        } else {
            if (listOfRooms.containsKey(roomType)) {
                roomId = listOfRooms.get(roomType);
                customZoneData = updatePositionInModule(roomType, listOfCustomZonesData.get(roomType), zoneData);
            } else {
                handleRoomCreation(roomType, zoneData);
            }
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

        // Add module
        Response moduleResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleId, width, depth, height, token);
        if (moduleResponse.getStatusCode() == 200) {
            ReporterPass("Module added successfully.");
        } else {
            ReporterFail("Failed to add module. Status code: " + moduleResponse.getStatusCode());
        }

        // Retrieve module details
        String moduleobjectId = moduleResponse.jsonPath().getString("objectId");
        moduleObjectId = moduleResponse.jsonPath().getString("miqModules[0].objectId");
        assetObjectId = moduleResponse.jsonPath().getString("assets.objectId");
        shutterObjectId = moduleResponse.jsonPath().get("miqModules[0].shuttersWithAccessory.objectId");
        moduleService.updateCounterTopSkirting(projectID, floorID, roomId, categoryId, subCategoryId, moduleObjectId, moduleId, "", "", width, "", token);
        moduleService.updateDimension(projectID, floorID, roomId, moduleobjectId, width, depth, height, token);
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

    public void applyCarcassForModule(String carcassCode, String carcassName, String moduleObjectId, String carcassColour) {
        if (isCarcass.equalsIgnoreCase("TRUE")) {
            System.out.println("colour "+carcassColour);
            Response carcassResponse = moduleService.applyCarcass(projectID, floorID, roomId, zoneId, carcassCode, carcassName, moduleObjectId, carcassColour, token);
            if (carcassResponse.getStatusCode() == 200) {
                ReporterPass("Carcass applied successfully.");
            } else {
                ReporterFail("Failed to apply carcass. Status code: " + carcassResponse.getStatusCode());
            }
        }
    }

    public void addAccessoriesToKitchenModule(String categoryId, String subCategoryId, String moduleObjectId, List<String> shutterObjectId, String moduleId,
                                   String dimension, String accessoryCode, String roomType) {
        if (roomType.equalsIgnoreCase("Kitchen") && isAccessories.equalsIgnoreCase("TRUE")) {
            Response response = moduleService.addAccessories(projectID, floorID, roomId, zoneId, categoryId, subCategoryId,
                    moduleObjectId, shutterObjectId, moduleId, dimension, accessoryCode, token);
            if (response.getStatusCode() == 200) {
                ReporterPass("Accessories added Successfully");
            } else {
                ReporterFail("Failed to Add Accessories to the Module " + response.getStatusCode());
            }
        }
    }

    public void applyShutterForModule( String categoryId, String subCategoryId, String moduleId, String moduleObjectId, List<String> shutterObjectId,
                                List<Map<String ,String>> shutterDetailsList, String roomType, String dimension, String shutterCategory) throws IOException, ParseException {
        Response shutterResponse = null;
        if (isShutter.equalsIgnoreCase("TRUE")) {
            switch (shutterCategory) {
                case "WOODEN":
                    shutterResponse = moduleService.applyShutter(projectID, floorID, roomId, zoneId, categoryId, subCategoryId,
                            moduleId, moduleObjectId, shutterObjectId, shutterDetailsList, roomType, dimension, token);
                    break;

                case "ALUMINIUM":
                    shutterResponse = moduleService.multiPartShutter(projectID, floorID, roomId, zoneId, moduleObjectId, shutterDetailsList, token);
                    break;

                default:
                    ReporterFail("Unknown shutter category: " + shutterCategory);
                    return;
            }

            if (shutterResponse != null && shutterResponse.getStatusCode() == 200) {
                ReporterPass("Shutter applied successfully.");
            } else if (shutterResponse != null) {
                ReporterFail("Failed to apply shutter. Status code: " + shutterResponse.getStatusCode());
            } else {
                ReporterFail("Shutter response is null. Please check the service.");
            }
        }
    }

    public void processWardrobeComponents( String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String internalId,
                                          String internalWidth, String internalDepth, String internalHeight, String accessoryCode, String roomType) {
        if (roomType.equalsIgnoreCase("LivingRoom") && isInternals.equalsIgnoreCase("TRUE")) {
            Response internalResponse = null;
            System.out.println("internalId "+internalId);
            if (internalId != null) {
                ReporterInfo("Handling wardrobe specific operations for module ID: " + moduleId);
                Map<String, String> internalDetails = synapseService.getInternalDetails(internalId);
                String section = internalDetails.get("applicableSections");
                String sectionDimension = internalWidth + " X " + internalDepth + " X " + internalHeight;

                if (subCategoryId.equals("10101") || subCategoryId.equals("10038") || subCategoryId.equals("10100") || subCategoryId.equals("10077")) {
                    internalResponse = moduleService.addInternalComponent(projectID, floorID, roomId, categoryId, subCategoryId, zoneId,
                            moduleObjectId, moduleId, internalId, sectionDimension, section, token);
                } else {
                    internalResponse = moduleService.replaceInternalComponent(projectID, floorID, roomId, moduleId, categoryId, categoryId,
                            moduleObjectId, zoneId, internalId, section, sectionDimension, token);
                }

                if (internalResponse.getStatusCode() == 200) {
                    ReporterPass("Internal component added successfully.");
                    String wardrobeInternalId = moduleService.getWardrobeInternalId(internalResponse, internalId);

                    if (accessoryCode != null) {
                        Response internAccessResponse = moduleService.addInternalAccesories(projectID, floorID, roomId, categoryId, subCategoryId,
                                internalWidth, internalDepth, internalHeight, moduleObjectId, internalId, wardrobeInternalId, zoneId, accessoryCode, token);
                        if (internAccessResponse.getStatusCode() == 200) {
                            ReporterPass("Internal accessories added successfully.");
                        } else {
                            ReporterFail("Failed to add internal accessories. Status code: " + internAccessResponse.getStatusCode());
                        }
                    }
                } else {
                    ReporterFail("Failed to add internal component. Status code: " + internalResponse.getStatusCode());
                }
            }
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


























































































































