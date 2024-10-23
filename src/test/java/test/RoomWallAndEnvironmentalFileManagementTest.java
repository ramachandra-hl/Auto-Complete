package test;

import io.restassured.response.Response;
import org.codehaus.groovy.util.ListHashMap;
import org.testng.Assert;
import org.testng.annotations.Test;
import services.EnvironmentalService;
import utility.ReadDataFromCSV;
import utility.UpdateJsons;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class RoomWallAndEnvironmentalFileManagementTest extends TestConfig {

    @Test
    void createWallRoomAndDownloadEnvironmentalFiles() {

        String csvPath = "CSVinputs/module.csv";
        List<String> validNames = new ArrayList<>();
        validNames.add("cutlist");
        validNames.add("pricepayload");
        validNames.add("boq");
        validNames.add("detailedprice");
        validNames.add("basicprice");
        validNames.add("packagelist");
        validNames.add("edgebandreport");


        Map<String, String> unitEntries = new ListHashMap<>();
        ReadDataFromCSV readDataFromCSV = new ReadDataFromCSV(csvPath);
        System.out.println(readDataFromCSV.getRowAsMap(0));
        UpdateJsons.updatePayload(readDataFromCSV.getRowAsMap(0), "payloads/addUnitEntry.json");
        EnvironmentalService environmentalService = new EnvironmentalService();
        try {
            //delete existing rooms and walls
            roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

            // Creating wall
            ReporterInfo("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
            Response wallRes = roomService.createWall(projectID, floorID, token, wallPayloadPath);
            Assert.assertEquals(wallRes.getStatusCode(), 200, "Expected status code 200 for createWall");
            ReporterPass("Wall created successfully");

            // Creating room
            ReporterInfo("Creating room for projectID: " + projectID + ", floorID: " + floorID);
            Response roomRes = roomService.createRoom(projectID, floorID, token, roomPayloadPath);
            Assert.assertEquals(roomRes.getStatusCode(), 200, "Expected status code 200 for createRoom");
            String roomId = (String) UpdateJsons.readJsonFile(roomPayloadPath).get("id");
            ReporterPass("Room created successfully with roomId: " + roomId);

            // Adding unit entry
            ReporterInfo("Adding unit entry to room with roomId: " + roomId);
            Response unitRes = moduleService.addUnitEntry(projectID, floorID, roomId, token, unitEntityPath);
            Assert.assertEquals(unitRes.getStatusCode(), 200, "Expected status code 200 for addUnitEntry");
            ReporterPass("Unit entry added successfully");

            // Downloading files for the valid names
            ReporterInfo("Downloading files for types: " + validNames);
            environmentalService.downloadByType(validNames, projectID, token);
            ReporterPass("Files downloaded successfully");

        } catch (AssertionError e) {
            ReporterFail("Test failed due to assertion error: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            ReporterFail("Test encountered an unexpected error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
