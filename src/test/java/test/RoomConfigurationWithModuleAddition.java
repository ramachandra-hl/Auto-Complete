package test;

import PoJoModels.ModuleInputData;
import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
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
    void processMultipleRoomTypes(Map<String, String> roomDetailsMap) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        // Room parameters
        roomParams.put("roomType", moduleInputData.getRoomType());
        roomParams.put("name", moduleInputData.getRoomName());

        // Fetch category details using moduleId
        Map<String, String> categoryDetails = synapseService.getCategoryDetails(moduleInputData.getModuleId());
        String categoryId = categoryDetails.get("categoryId");
        String subCategoryId = categoryDetails.get("subCategoryId");

        // If roomType is null, assign the default roomType from category details
        String roomType = moduleInputData.getRoomType();
        if (roomType == null) {
            roomType = categoryDetails.get("roomType");
        }

        // Create Zone Data Map
        Map<String, String> zoneData = new HashMap<>();
        zoneData.put("categoryId", categoryId);
        zoneData.put("subCategoryId", subCategoryId);
        zoneData.put("categoryName", categoryDetails.get("categoryName"));
        zoneData.put("subCategoryName", categoryDetails.get("subCategoryName"));
        zoneData.put("moduleName", moduleInputData.getModuleName());
        handleRoomAndModule(
                roomType, zoneData, moduleInputData.getModuleId(),
                moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight(),
                categoryId, subCategoryId
        );

        applyCarcassForModule( roomType,categoryId,subCategoryId,moduleInputData.getModuleId(),
                moduleInputData.getCarcassCode(),
                moduleObjectId, moduleInputData.getCarcassColour()
        );

        addAccessoriesToKitchenModule(
                categoryId, subCategoryId, moduleObjectId, shutterObjectId,
                moduleInputData.getModuleId(), dimension, moduleInputData.getAccessoryCode(), roomType
        );

        applyShutterForModule(
                categoryId, subCategoryId, moduleInputData.getModuleId(), moduleObjectId,
                shutterObjectId, moduleInputData.getShutterDetailsList(), roomType,
                dimension, moduleInputData.getShutterCategory()
        );

        processWardrobeComponents(
                moduleInputData.getModuleId(), categoryId, subCategoryId, moduleObjectId,
                moduleInputData.getInternalId(), moduleInputData.getInternalWidth(),
                moduleInputData.getInternalDepth(), moduleInputData.getInternalHeight(),
                moduleInputData.getAccessoryCode(), roomType
        );

    }



    private void handleRoomAndModule(String roomType, Map<String, String> zoneDetails, String moduleIdentifier,
                                     String moduleWidth, String moduleDepth, String moduleHeight,
                                     String categoryIdentifier, String subCategoryIdentifier) {
        // Initialize and update room type counter
        roomTypeCounters.putIfAbsent(roomType, 0);
        roomTypeCounters.put(roomType, roomTypeCounters.get(roomType) + 1);

        if (roomTypeCounters.get(roomType) % modulesInRoom == 1 && roomTypeCounters.get(roomType) > modulesInRoom || modulesInRoom == 1) {
            Map<String, Object> roomCreationResponse = roomService.handleMultiRoomCreation(roomType, roomTypeCounters.get(roomType),
                    projectID, floorID, zoneDetails,
                    listOfRooms, token);
            customZoneData = (JSONObject) roomCreationResponse.get("customZone");
            listOfRooms = (Map<String, String>) roomCreationResponse.get("listOfRooms");
            roomId = roomCreationResponse.get("roomId").toString();
        } else {
            if (listOfRooms.containsKey(roomType)) {
                roomId = listOfRooms.get(roomType);
                customZoneData = updatePositionInModule(roomType, listOfCustomZonesData.get(roomType), zoneDetails);
            } else {
                Map<String, Object> singleRoomResponse = roomService.handleRoomCreation(roomType, projectID, floorID, zoneDetails, token);
                customZoneData = (JSONObject) singleRoomResponse.get("customZone");
                listOfRooms = (Map<String, String>) singleRoomResponse.get("listOfRooms");
                roomId = singleRoomResponse.get("roomId").toString();
            }
        }

        // Add custom zone
        ReporterInfo("Adding custom zone for room ID: " + roomId);
        Response customZoneResponse = moduleService.addCustomZone(projectID, floorID, roomId, customZoneData, token);
        if (customZoneResponse.getStatusCode() == 200) {
            zoneId = customZoneResponse.jsonPath().getString("objectId");
            ReporterPass("Custom zone added successfully with ID: " + zoneId);
            listOfCustomZonesData.put(roomType, customZoneData);
        } else {
            ReporterFail("Failed to add custom zone. Status code: " + customZoneResponse.getStatusCode());
        }

        // Validate and update module dimensions
        if (moduleWidth == null && moduleDepth == null && moduleHeight == null) {
            Map<String, String> moduleDimensions = synapseService.getModuleDimension(moduleIdentifier);
            moduleWidth = moduleDimensions.get("width");
            moduleHeight = moduleDimensions.get("height");
            moduleDepth = moduleDimensions.get("depth");
            dimension = moduleWidth +" X "+moduleDepth+" X "+moduleHeight;
        } else {
            ReporterInfo("Checking module dimensions for module ID: " + moduleIdentifier);
            boolean isValidDimensions = synapseService.checkModuleDimension(moduleIdentifier, moduleWidth, moduleDepth, moduleHeight);
            if (isValidDimensions) {
                dimension = moduleWidth +" X "+moduleDepth+" X "+moduleHeight;
                ReporterPass("Module dimensions verified successfully.");
            } else {
                ReporterFail("Module dimensions do not match.");
            }
        }

        // Add module
        Response moduleCreationResponse = moduleService.addModule(projectID, floorID, roomId, zoneId, moduleIdentifier,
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

        moduleService.updateCounterTopSkirting(projectID, floorID, roomId, categoryIdentifier, subCategoryIdentifier,
                moduleObjectId, moduleIdentifier, "", "", moduleWidth, "", token);
        moduleService.updateDimension(projectID, floorID, roomId, moduleObjectIdentifier, moduleWidth, moduleDepth,
                moduleHeight, token);
    }


    public void applyCarcassForModule(String roomType, String categoryId, String subCategoryId,String moduleId, String carcassCode, String moduleObjectId, String carcassColour) {
        if (isCarcass.equalsIgnoreCase("TRUE")) {
            System.out.println("colour "+carcassColour);
            Response carcassResponse = moduleService.applyCarcass(projectID, floorID, roomId, zoneId,roomType,categoryId,subCategoryId,moduleId,dimension, carcassCode, moduleObjectId, carcassColour, token);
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
            Response response = moduleService.addAccessories(projectID, floorID, roomId, zoneId,"Kitchen", categoryId, subCategoryId,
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
        String csvPath = "CSVinputs/testData1.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        Map[] data = new Map[details.size()];
        for (int i = 0; i < details.size(); i++) {
            data[i] = details.get(i);
        }
        return data;
    }

}


























































































































