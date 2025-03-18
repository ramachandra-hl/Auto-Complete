package services;

import io.restassured.response.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import utility.Utilities;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static configurator.ApiService.*;

import static utility.PropertiesReader.baseURl;
import static utility.PropertiesReader.modulesInRoom;
import static utility.Utilities.*;


/**
 * RoomService provides an API to manage project details, rooms, and walls.
 * This includes operations for retrieving project details, creating and deleting rooms and walls.
 */
public class RoomService  {
    protected final static Logger log = LoggerFactory.getLogger(RoomService.class);
    Response response;

    /**
     * Retrieves the details of a project based on the provided project ID.
     *
     * @param projectId The project ID for which details are being fetched.
     * @param token A map containing authentication tokens for the request.
     * @return The response containing project details.
     */

    public Response getProjectDetails(String projectId, Map<String, String> token) {
        log.info("Fetching project details for project ID: {}", projectId);
        response = invokeGetRequest(baseURl + "/api/v1.0/project/" + projectId, token);
        Assert.assertEquals(response.statusCode(), 200, response.body().asPrettyString());
        log.info("Project details retrieved successfully.");
        return response;

    }
    /**
     * Creates a wall for a specific project and floor using a JSON file containing wall data.
     *
     * @param projectId The project ID in which the wall will be created.
     * @param floorId The floor ID where the wall will be added.
     * @param token A map containing authentication tokens for the request.
     * @param fileName The name of the file containing the wall data.
     * @return The response containing the wall creation status.
     */

    public Response createWall(String projectId, String floorId, Map<String, String> token, String fileName) {
        log.info("Creating wall for project ID: {} and floor ID: {} using file: {}", projectId, floorId, fileName);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", fileName, token);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
        log.info("Wall created successfully.");
        return response;
    }


    /**
     * Creates a wall for a specific project and floor using a provided JSON array as payload.
     *
     * @param projectId The project ID in which the wall will be created.
     * @param floorId The floor ID where the wall will be added.
     * @param token A map containing authentication tokens for the request.
     * @param data The wall data as a JSONArray.
     * @return The response containing the wall creation status.
     */

    public Response createWall(String projectId, String floorId, Map<String, String> token, JSONArray data) {
        log.info("Creating wall for project ID: {} and floor ID: {} with provided data.", projectId, floorId);
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", data, token);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
        log.info("Wall created successfully.");
        return response;
    }

    public Response createRoom(String projectId, String floorId, Map<String, String> token, String fileName) {
        log.info("Creating room for project ID: {} and floor ID: {} using file: {}", projectId, floorId, fileName);
         Response Roomresponse = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", fileName, token);
        Assert.assertEquals(200, Roomresponse.statusCode(), Roomresponse.asPrettyString());
        log.info("Room created successfully.");
        return Roomresponse;
    }


    /**
     * Creates a room for a specific project and floor using a provided JSON object as payload.
     *
     * @param projectId The project ID in which the room will be created.
     * @param floorId The floor ID where the room will be added.
     * @param token Authentication token for authorization.
     * @param data The room data as a JSONObject.
     * @return The response containing the room creation status.
     */

    public Response createRoom(String projectId, String floorId, Map<String, String> token, JSONObject data) {
        log.info("Creating room for project ID: {} and floor ID: {} with provided data.", projectId, floorId);
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", data, token);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
        log.info("Room created successfully.");
        return response;
    }

    /**
     * Deletes a specific room from a project and floor based on the provided room ID.
     *
     * @param projectId The project ID from which the room will be deleted.
     * @param floorId The floor ID from which the room will be deleted.
     * @param roomId The ID of the room to be deleted.
     * @param token Authentication token for authorization.
     * @return The response containing the room deletion status.
     */

    public Response deleteRoom(String projectId, String floorId, String roomId, Map<String, String> token) {
        log.info("Deleting room with ID: {} from project ID: {} and floor ID: {}", roomId, projectId, floorId);
        response = invokeDeleteRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        log.info("Room with ID: {} deleted successfully.", roomId);
        return response;
    }

    /**
     * Deletes walls from a specific project and floor using the provided payload.
     *
     * @param projectId The project ID from which the walls will be deleted.
     * @param floorId The floor ID from which the walls will be deleted.
     * @param payload The list of wall IDs to be deleted.
     * @param token Authentication token for authorization.
     * @return The response containing the wall deletion status.
     */

    public Response deleteWall(String projectId, String floorId, JSONArray payload, Map<String, String> token) {
        log.info("Deleting walls for project ID: {} and floor ID: {}", projectId, floorId);
        response = invokeDeleteRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", payload, token);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        log.info("Walls deleted successfully.");
        return response;
    }

    /**
     * Deletes all rooms and walls from a project and floor.
     * This method retrieves the project details, extracts the room and wall IDs, and then deletes them.
     *
     * @param projectId The project ID from which rooms and walls will be deleted.
     * @param floorId The floor ID from which rooms and walls will be deleted.
     * @param headers The headers for the request, including the authentication token.
     * @return The response containing the status of room and wall deletion.
     */

    public Response deleteAllRoomsAndWalls(String projectId, String floorId, Map<String, String> headers) {

        log.info("Deleting all rooms and walls for project ID: {} and floor ID: {}", projectId, floorId);
        // Retrieve project details
        Response projectDetails = getProjectDetails(projectId, headers);

        // Extract room IDs
        List<String> roomIds = (List<String>) projectDetails.jsonPath().getList("floors.rooms.id").get(0);        // Extract wall IDs
        Set<Object> wallIds = projectDetails.jsonPath().getMap("floors.floorWalls[0]").keySet();

        // Delete rooms if found
        if (roomIds != null && !roomIds.isEmpty()) {
            for (String roomId : roomIds) {
                Response res1 = deleteRoom(projectId, floorId, roomId, headers);
                if (res1.getStatusCode() == 200) {
                    log.info("Deleted room with ID: {}", roomId);
                } else {
                    log.warn("Failed to delete room with ID: {}. Status code: {}", roomId, res1.getStatusCode());
                }
            }
        } else {
            log.warn("No rooms found to delete.");
        }

        // Prepare to delete walls
        if (wallIds != null && !wallIds.isEmpty()) {
            JSONArray jsonArray = new JSONArray();
            for (Object wallId : wallIds) {
                jsonArray.add(wallId.toString());
            }

            Response res2 = deleteWall(projectId, floorId, jsonArray, headers);
            if (res2.getStatusCode() == 200) {
                log.info("Deleted walls successfully.");
            } else {
                log.warn("Failed to delete walls. Status code: {}", res2.getStatusCode());
            }
        } else {
            log.warn("No walls found to delete.");
        }
        return projectDetails;
    }

    public  Map<String, Object> createMultiRooms(int count, String roomType){
        Map<String, Object> updatedPayloads = new HashMap<>();
        int quotient = count / modulesInRoom;
        int remainder = count % modulesInRoom;
        if (remainder == 1){
            int width = 15000 * quotient;
            JSONArray updatedWallData  =updateWallDataInYAxis(width,roomType);
            String roomName = roomType+quotient;
            JSONObject updateRoomData = updateRoomDetails(roomName,updatedWallData,roomType);
            JSONObject updatedCustomZone = updateZoneZValueBasedOnZoneType(updatedWallData,roomType);
            updatedPayloads.put("wallPayload", updatedWallData);
            updatedPayloads.put("roomPayload", updateRoomData);
            updatedPayloads.put("customZonePayload", updatedCustomZone);
            return updatedPayloads;

        }
        return updatedPayloads;
    }



    public Map<String, Object> handleRoomCreation(String roomType, String projectID, String floorID, Map<String, String> zoneData, Map<String, String> token ) {
        JSONArray wallPayLoad= updateWallKey(roomType);
        JSONObject roomPayload = updateRoomDetails(roomType,wallPayLoad,roomType);
        String roomId = null ;
        String roomName = roomPayload.get("name").toString();
        String customzonePath = getCustomZoneFilePathBasedOnZoneType(roomType);
        Map<String, String> listOfRooms = new HashMap<>();
        Map<String, Object> res = new HashMap<>();

      JSONObject  customZoneData = Utilities.updatePositionInCustomZone(customzonePath, zoneData);
        // Creating wall

        Response wallResponse = createWall(projectID, floorID, token, wallPayLoad);
        if (wallResponse.getStatusCode() == 200) {
            log.info("Wall created successfully.");
        } else {
            log.error("Failed to create wall. Status code: " + wallResponse.getStatusCode());
            return null;
        }

        // Creating room
        log.info("Creating room for projectID: " + projectID + ", floorID: " + floorID);
        Response roomRes = createRoom(projectID, floorID, token, roomPayload);
        List<Map<String, Object>> rooms = roomRes.jsonPath().getList("rooms");
        boolean roomFound = false;

        for (Map<String, Object> room : rooms) {
            if (room.get("name").toString().equalsIgnoreCase(roomName)) {
                roomId = (String) room.get("id");
                res.put("roomId", roomId);
                roomFound = true;
            }
        }

        if (roomFound) {
          log.info("Room created successfully with ID: " + roomId);
            listOfRooms.put(roomType, roomId);
            res.put("customZone", customZoneData);
            res.put("listOfRooms", listOfRooms);
            return res;
        } else {
           log.error("Room ID should not be null for room type: " + roomType);
        }
        return res;
    }

    public Map<String, Object> handleMultiRoomCreation(String roomType, int count, String projectID, String floorID,  Map<String, String> zoneData,Map<String, String> listOfRooms, Map<String, String> token) {
        Map<String, Object> payloads = createMultiRooms(count, roomType);
        JSONObject roomPayload = (JSONObject) payloads.get("roomPayload");
        JSONArray wallPayload = (JSONArray) payloads.get("wallPayload");
        JSONObject zonePayload = (JSONObject) payloads.get("customZonePayload");
        String roomName = roomPayload.get("name").toString();
        String roomId = null;
        Map<String, Object> res = new HashMap<>();

       JSONObject customZoneData = Utilities.updatePositionInCustomZone(zonePayload, zoneData);

        // Creating wall
        log.info("Creating wall for projectID: " + projectID + ", floorID: " + floorID);
        Response wallResponse = createWall(projectID, floorID, token, wallPayload);
        if (wallResponse.getStatusCode() == 200) {
            log.info("Wall created successfully.");
        } else {
            log.error("Failed to create wall. Status code: " + wallResponse.getStatusCode());
            return null; // Exit if wall creation fails
        }

        // Creating room
        log.info("Creating room for projectID: " + projectID + ", floorID: " + floorID);
      Response  roomRes = createRoom(projectID, floorID, token, roomPayload);
        List<Map<String, Object>> rooms = roomRes.jsonPath().getList("rooms");
        boolean roomFound = false;
        for (Map<String, Object> room : rooms) {
            if (room.get("name").toString().equalsIgnoreCase(roomName)) {
                roomId = (String) room.get("id");
                res.put("roomId", roomId);
                roomFound = true;
            }
        }

        if (roomFound) {
            log.info("Room created successfully with ID: " + roomId);
            listOfRooms.put(roomType, roomId);
            res.put("customZone", customZoneData);
            res.put("listOfRooms", listOfRooms);
            return res;
        } else {
            log.error("Room ID should not be null for room type: " + roomType);
        }
        return res;
    }

}
