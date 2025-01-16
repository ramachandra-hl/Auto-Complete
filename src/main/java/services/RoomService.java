package services;

import io.restassured.response.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import utility.UpdateJsons;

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
public class RoomService {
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
        System.out.println(response.asPrettyString());
        Assert.assertEquals(200, response.statusCode());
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
        Assert.assertEquals(200, response.statusCode());
        log.info("Wall created successfully.");
        return response;
    }

    public Response createRoom(String projectId, String floorId, Map<String, String> token, String fileName) {
        log.info("Creating room for project ID: {} and floor ID: {} using file: {}", projectId, floorId, fileName);
         Response Roomresponse = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", fileName, token);
        Assert.assertEquals(200, Roomresponse.statusCode());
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
        Assert.assertEquals(200, response.statusCode());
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
        Assert.assertEquals(200, response.statusCode());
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
        Assert.assertEquals(200, response.statusCode());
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

    /**
     * Helper method to create a room payload with the necessary data.
     *
     * @param key The unique identifier for the room.
     * @param roomType The type of room (e.g., "LivingRoom", "Kitchen").
     * @param roomName The name of the room.
     * @return A map containing the room payload data.
     */


    private Map<String, Object> createRoomPayload(String key, String roomType, String roomName) {
        Map<String, Object> payloadData = new HashMap<>();
        payloadData.put("key", key);
        payloadData.put("id", key);
        payloadData.put("roomType", roomType);
        if (roomName != null) {
            payloadData.put("name", roomName);
        }
        return payloadData;
    }

    /**
     * Creates a room of a specific type (e.g., LivingRoom, Kitchen) with a provided name.
     *
     * @param projectId The project ID where the room will be created.
     * @param floorId The floor ID where the room will be added.
     * @param roomType The type of room (e.g., LivingRoom, Kitchen).
     * @param roomName The name of the room.
     * @param token Authentication token for authorization.
     * @return The ID of the created room.
     */

    public String createRoom(String projectId, String floorId, String roomType, String roomName, Map<String, String> token) {
        log.info("Creating room of type: {} with name: {} for project ID: {} and floor ID: {}", roomType, roomName, projectId, floorId);
        String filepath2 = "payloads";
        String jsonFile = "";
        switch (roomType) {
            case "LivingRoom":
                jsonFile = filepath2 + "/livingRoom.json";
                break;
            case "Kitchen":
                jsonFile = filepath2 + "/kitchenRoom.json";
                break;

            case "Bedroom":
                jsonFile = filepath2 + "/bedRoom.json";
                break;

            case "Bathroom":
                jsonFile = filepath2 + "/bathRoom.json";
                break;
        }
        Map<String, String> payload = new HashMap<>();
        payload.put("name", roomName);
        UpdateJsons.updatePayload(payload, jsonFile);

        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room",
                jsonFile, token);
        Assert.assertEquals(200, response.statusCode());
        List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
        return roomdetails.get(0).get("id");
    }

    /**
     * Creates a room of a specific type (e.g., LivingRoom, Kitchen) without a specified room name.
     *
     * @param projectId The project ID where the room will be created.
     * @param floorId The floor ID where the room will be added.
     * @param roomType The type of room (e.g., LivingRoom, Kitchen).
     * @param token Authentication token for authorization.
     * @return The ID of the created room.
     */

    public String createRoom(String projectId, String floorId, String roomType, Map<String, String> token) {
        log.info("Creating room of type: {} with name: {} for project ID: {} and floor ID: {}", roomType, projectId, floorId);
        String filepath2 = "payloads";
        String jsonFile = "";
        switch (roomType) {
            case "LivingRoom":
                jsonFile = filepath2 + "/livingRoom.json";
                break;
            case "Kitchen":
                jsonFile = filepath2 + "/kitchenRoom.json";
                break;

            case "Bedroom":
                jsonFile = filepath2 + "/bedRoom.json";
                break;

            case "Bathroom":
                jsonFile = filepath2 + "/bathRoom.json";
                break;
        }
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room",
                jsonFile, token);
        Assert.assertEquals(200, response.statusCode());
        List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
        return roomdetails.get(0).get("id");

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
            JSONObject updatedCustomZone = updateZoneZValueBasedOnZoneType(width,roomType);
            updatedPayloads.put("wallPayload", updatedWallData);
            updatedPayloads.put("roomPayload", updateRoomData);
            updatedPayloads.put("customZonePayload", updatedCustomZone);
            return updatedPayloads;

        }
        return updatedPayloads;
    }

    public static void main(String[] args) {
        new RoomService().createMultiRooms(11, "LivingRoom");
        System.out.println(1111);
    }

}
