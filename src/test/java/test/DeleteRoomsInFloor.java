package test;

import org.testng.annotations.Test;

public class DeleteRoomsInFloor extends TestConfig {

    @Test
    public void deleteRooms() {
        // Delete existing rooms and walls
        ReporterInfo("Deleting existing rooms and walls for projectID: " + projectID + ", floorID: " + floorID);
        roomService.deleteAllRoomsAndWalls(projectID, floorID, token);
        ReporterPass("Deleted existing rooms and walls successfully.");
    }
}
