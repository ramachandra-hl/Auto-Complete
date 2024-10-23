package test;

import io.restassured.response.Response;

import org.testng.Assert;
import org.testng.annotations.Test;
import utility.UpdateJsons;

public class TwoDimagesTest extends TestConfig {

    @Test
    public void test(){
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
//            System.out.println("room" +roomRes.asPrettyString()+"end");
            ReporterPass("Room created successfully with roomId: " + roomId);

            // Adding unit entry
            ReporterInfo("Adding unit entry to room with roomId: " + roomId);
            Response unitRes = moduleService.addUnitEntry(projectID, floorID, roomId, token, unitEntityPath);
            Assert.assertEquals(unitRes.getStatusCode(), 200, "Expected status code 200 for addUnitEntry");
            ReporterPass("Unit entry added successfully");
            String unitId = unitRes.asPrettyString();
//            System.out.println("unit" +unitId);
//            System.out.println(unitRes.body().asPrettyString());
          Response rr =   roomService.getProjectDetails(projectID, token);
//            System.out.println(rr.asPrettyString());

            twoDImageService.generate2DImages(projectID,floorID,roomId, token);

        } catch (AssertionError e) {
            ReporterFail("Test failed due to assertion error: " + e.getMessage());
            throw e;
        } catch (Exception e) {
            ReporterFail("Test encountered an unexpected error: " + e.getMessage());
            e.printStackTrace();
        }

    }
}
