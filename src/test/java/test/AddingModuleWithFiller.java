package test;

import PoJoModels.ModuleInputData;
import io.restassured.response.Response;
import org.json.simple.parser.ParseException;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import utility.ReadDataFromCSV;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


public class ModuleFillerAdder extends RoomModuleHandler {

    String dataFilePath = System.getProperty("dataFile");

    @Test(dataProvider = "RoomDetailsDataProvider")
    void fillerAddition(Map<String, String> roomDetails) throws IOException, ParseException, InterruptedException {
        // Create POJO from map
        ModuleInputData moduleInputData = new ModuleInputData(roomDetails);
        // Room parameters
        roomConfigurationParams.put("roomType", moduleData.getRoomType());
        roomConfigurationParams.put("name", moduleData.getRoomName());

        // Fetch category details using moduleId
        Map<String, String> categoryInfo = synapseService.getCategoryDetails(moduleData.getModuleId());
        String categoryId = categoryInfo.get("categoryId");
        String subCategoryId = categoryInfo.get("subCategoryId");

        // If roomType is null, assign the default roomType from category details
        String roomType = moduleData.getRoomType();
        if (roomType == null) {
            roomType = categoryInfo.get("roomType");
        }

        // Create Zone Info Map
        Map<String, String> zoneInfo = new HashMap<>();
        zoneInfo.put("categoryId", categoryId);
        zoneInfo.put("subCategoryId", subCategoryId);
        zoneInfo.put("categoryName", categoryInfo.get("categoryName"));
        zoneInfo.put("subCategoryName", categoryInfo.get("subCategoryName"));
        zoneInfo.put("moduleName", moduleData.getModuleName());

        handleRoomAndModule(roomType, zoneInfo, moduleData.getModuleId(), moduleData.getWidth(), moduleData.getDepth(), moduleData.getHeight());

        addFiller(moduleData.getFillerId());
    }

    public void addFiller(String fillerId) {
        Map<String, String> fillerDimensions = synapseService.getModuleDimension(fillerId);
        String fillerWidth = fillerDimensions.get("width");
        String fillerHeight = fillerDimensions.get("height");
        String fillerDepth = fillerDimensions.get("depth");

        Response fillerCreationResponse = moduleService.addModule(projectID, floorID, currentRoomId, currentZoneId, fillerId,
                fillerWidth, fillerDepth, fillerHeight, token);
        if (fillerCreationResponse.getStatusCode() == 200) {
            ReporterPass("Filler added successfully.");
        } else {
            ReporterFail("Failed to add filler. Status code: " + fillerCreationResponse.getStatusCode());
        }
    }

    @DataProvider(name = "RoomDetailsDataProvider")
    public Map[] provideRoomDetails() throws IOException {
        String csvPath = "CSVinputs/testData1.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> roomDetailsList = csvReader.readCSVAsListOfMaps();

        return roomDetailsList.toArray(new Map[0]);
    }
}
