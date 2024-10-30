package test;

import io.restassured.response.Response;
import org.testng.annotations.Test;
import services.SynapseService;

import java.util.List;
import java.util.Map;

import static services.SynapseService.*;

public class DeleteRoomsInFloor extends TestConfig {

    @Test
    public void deleteRooms() {
        // Delete existing rooms and walls
        ReporterInfo("Deleting existing rooms and walls for projectID: " + projectID + ", floorID: " + floorID);

        Response deleteResponse = roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

        if (deleteResponse.getStatusCode() == 200) {
            ReporterPass("Deleted existing rooms and walls successfully.");
        } else {
            ReporterFail("Failed to delete existing rooms and walls. Status code: " + deleteResponse.getStatusCode());
        }
    }
}
