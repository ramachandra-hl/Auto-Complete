package test;

import PoJoModels.ModuleInputData;
import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;
import utility.Utilities;
import java.io.IOException;
import java.util.*;

import static utility.PropertiesReader.modulesInRoom;
import static utility.Utilities.*;


public class ApplyingCarcassBasedOnFamily extends TestConfig {

    String filePath = System.getProperty("dataFile");
    Map<String, String> listOfRooms = new HashMap<>();
    String roomId = "";
    Map<String, String> roomParams = new HashMap<>();
    Map<String, JSONObject> listOfCustomZonesData = new HashMap<>();
    JSONObject customZoneData;
    String zoneId = "";
    Map<String, Integer> roomTypeCounters = new HashMap<>();
    String dimension = null;
    String moduleObjectId = null;

    @Test(dataProvider = "DetailsList")
    void processMultipleRoomTypes(Map<String, String> roomDetailsMap) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
       Utilities utilities = new Utilities();

       String [] headers = {"S.no", "ModuleName","moduleObjectId","CarcassName", "CarcassId", "colourId", "status"};
       String filePath = "reports/CarcassReports/"+projectID+"-"+Utilities.getTodayDate();
       utilities.createCSVReport(headers,filePath );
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
     Response getZoneDataRes =  synapseService.getZoneData(roomType,zoneId,categoryId,subCategoryId,dimension,moduleInputData.getModuleId());
       List<Map<String, String> >carcassData = (List<Map<String, String>>) getZoneDataRes.jsonPath().getList("data.getZoneData.graphqlModules.graphqlCarcasses").get(0);

       int count = 0;
       for (Map<String, String> carcass : carcassData){
           String carcassCode = carcass.get("carcassCode");
           String carcassName = carcass.get("carcassName");
           Response MaterialColorCarcasResponse = synapseService.getMaterialColor("cabinet",carcassCode );
           List<Map<String, Object>> carcasColourDetailsList = MaterialColorCarcasResponse.jsonPath().getList("data.getColour");
           Map<String, String> carcasMap = new HashMap<>();
           String carcassColourId ="";
           String carcassColourName = "";
           String carcassColourImage = "";
           String carcassMaterialId = "";


           for (Map<String, Object> map : carcasColourDetailsList) {
               ++count;

               carcassColourId = map.get("colourId").toString();
               carcassColourName = map.get("colourName").toString();
               carcassColourImage = map.get("colourImage").toString();
               carcassMaterialId = map.get("assetMaterialId").toString();
               carcasMap.put("carcassCode", carcassCode);
               carcasMap.put("carcassName", carcassName);
               carcasMap.put("carcassColourCode", carcassColourId);
               carcasMap.put("carcassColourImage", carcassColourImage);
               carcasMap.put("carcassColourName", carcassColourName);
               carcasMap.put("carcassMaterialId", carcassMaterialId);
               carcasMap.put("moduleObjectId", moduleObjectId);

               Response applyCarcasMaterialResponse = moduleService.applyCarcasMaterial(projectID, floorID, roomId, zoneId, carcasMap, token);
               Assert.assertEquals(200, applyCarcasMaterialResponse.getStatusCode());
               String [] resultData= {String.valueOf(count),moduleInputData.getModuleId(),moduleObjectId,carcassCode,carcassName,carcassColourId, String.valueOf(applyCarcasMaterialResponse.getStatusCode())};
               utilities.appendTestResults(resultData,filePath);
                handleRoomAndModule(roomType,zoneData,moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight(),
                        categoryId, subCategoryId);
           }
       }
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
        moduleService.updateDimension(projectID, floorID, roomId, moduleObjectIdentifier, moduleWidth, moduleDepth, moduleHeight, token);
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
