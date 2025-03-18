package test;

import PoJoModels.ModuleInputData;
import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import org.json.simple.parser.ParseException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import java.io.IOException;
import java.util.*;


public class RoomConfigurationWithModuleAddition extends RoomModuleHandler {

    String filePath = System.getProperty("dataFile");

    @Test(dataProvider = "DetailsList")
    void processMultipleRoomTypes(Map<String, String> roomDetailsMap) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        // Room parameters
        // Room parameters
        roomConfigurationParams.put("roomType", moduleInputData.getRoomType());
        roomConfigurationParams.put("name", moduleInputData.getRoomName());

        // Fetch category details using moduleId
        Map<String, String> categoryInfo = synapseService.getCategoryDetails(moduleInputData.getModuleId());
        String categoryId = categoryInfo.get("categoryId");
        String subCategoryId = categoryInfo.get("subCategoryId");

        // If roomType is null, assign the default roomType from category details
        String roomType = moduleInputData.getRoomType();
        if (roomType == null) {
            roomType = categoryInfo.get("roomType");
        }

        // Create Zone Info Map
        Map<String, String> zoneInfo = new HashMap<>();
        zoneInfo.put("categoryId", categoryId);
        zoneInfo.put("subCategoryId", subCategoryId);
        zoneInfo.put("categoryName", categoryInfo.get("categoryName"));
        zoneInfo.put("subCategoryName", categoryInfo.get("subCategoryName"));
        zoneInfo.put("moduleName", moduleInputData.getModuleName());

        // Handle room and module configuration
        handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());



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


    public void applyCarcassForModule(String roomType, String categoryId, String subCategoryId,String moduleId, String carcassCode, String moduleObjectId, String carcassColour) {
        if (isCarcass.equalsIgnoreCase("TRUE")) {
            System.out.println("colour "+carcassColour);
            Response carcassResponse = moduleService.applyCarcass(projectID, floorID, currentRoomId, currentZoneId,roomType,categoryId,subCategoryId,moduleId,dimension, carcassCode, moduleObjectId, carcassColour, token);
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
            Response response = moduleService.addAccessories(projectID, floorID, currentRoomId, currentZoneId,"Kitchen", categoryId, subCategoryId,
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
                    shutterResponse = moduleService.applyShutter(projectID, floorID,currentRoomId, currentZoneId, categoryId, subCategoryId,
                            moduleId, moduleObjectId, shutterObjectId, shutterDetailsList, roomType, dimension, token);
                    break;

                case "ALUMINIUM":
                    shutterResponse = moduleService.multiPartShutter(projectID, floorID, currentRoomId, currentZoneId, moduleObjectId, shutterDetailsList, token);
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
                    internalResponse = moduleService.addInternalComponent(projectID, floorID, currentRoomId, categoryId, subCategoryId, currentZoneId,
                            moduleObjectId, moduleId, internalId, sectionDimension, section, token);
                } else {
                    internalResponse = moduleService.replaceInternalComponent(projectID, floorID, currentRoomId, moduleId, categoryId, categoryId,
                            moduleObjectId, currentZoneId, internalId, section, sectionDimension, token);
                }

                if (internalResponse.getStatusCode() == 200) {
                    ReporterPass("Internal component added successfully.");
                    String wardrobeInternalId = moduleService.getWardrobeInternalId(internalResponse, internalId);

                    if (accessoryCode != null) {
                        Response internAccessResponse = moduleService.addInternalAccessories(projectID, floorID, currentRoomId, categoryId, subCategoryId,
                                internalWidth, internalDepth, internalHeight, moduleObjectId, internalId, wardrobeInternalId, currentZoneId, accessoryCode, token);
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


























































































































