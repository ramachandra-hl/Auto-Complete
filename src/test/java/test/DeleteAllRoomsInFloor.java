package test;

import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;


public class DeleteAllRoomsInFloor extends TestConfig {

    @Test
    public void deleteRooms() {
        // Delete existing rooms and walls
        ReporterInfo("Deleting existing rooms and walls for projectID: " + projectID + ", floorID: " + floorID);

        Response deleteResponse = roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

        if (deleteResponse.getStatusCode() == 200) {
            roomService.deleteAllRoomsAndWalls(projectID, floorID, token);
            ReporterPass("Deleted existing rooms and walls successfully.");
        } else {
            ReporterFail("Failed to delete existing rooms and walls. Status code: " + deleteResponse.getStatusCode());
        }
    }
}
