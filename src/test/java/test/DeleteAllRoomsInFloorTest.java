package test;

import configurator.TestConfig;
import io.restassured.response.Response;
import org.testng.annotations.Test;

public class DeleteAllRoomsInFloorTest extends TestConfig {

    @Test
    public void deleteRooms() {
        ReporterInfo("Deleting existing rooms and walls for projectID: " + projectID + ", floorID: " + floorID);
      Boolean isAllRoomsDeleted=   roomService.deleteAllRoomsAndWalls(projectID, floorID, token);

        if (isAllRoomsDeleted) {
            ReporterPass("Deleted existing rooms and walls successfully.");
        } else {
            ReporterFail("Failed to delete existing rooms and walls.");
        }
    }
}
