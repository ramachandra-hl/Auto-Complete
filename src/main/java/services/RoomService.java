package services;

import configurator.BaseClass;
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


public class RoomService {
    protected final static Logger log = LoggerFactory.getLogger(RoomService.class);
    Response response;

    public Response getProjectDetails(String projectId, Map<String, String> token) {
        log.info("Fetching project details for project ID: {}", projectId);
        response = invokeGetRequest(baseURl + "/api/v1.0/project/" + projectId, token);
        Assert.assertEquals(response.statusCode(), 200, response.body().asPrettyString());
        log.info("Project details retrieved successfully.");
        return response;

    }

    public Response createWall(String projectId, String floorId, Map<String, String> token, String fileName) {
        log.info("Creating wall for project ID: {} and floor ID: {} using file: {}", projectId, floorId, fileName);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        log.info("Wall created successfully.");
        return response;
    }

    public Response createRoom(String projectId, String floorId, Map<String, String> token, String fileName) {
        log.info("Creating room for project ID: {} and floor ID: {} using file: {}", projectId, floorId, fileName);
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        log.info("Room created successfully.");
        return response;
    }
    public Response createWall(String projectId, String floorId, Map<String, String> token, JSONArray data) {
        log.info("Creating wall for project ID: {} and floor ID: {} with provided data.", projectId, floorId);
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", data, token);
        Assert.assertEquals(200, response.statusCode());
        log.info("Wall created successfully.");
        return response;
    }

    public Response createRoom(String projectId, String floorId, Map<String, String> token, JSONObject data) {
        log.info("Creating room for project ID: {} and floor ID: {} with provided data.", projectId, floorId);
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", data, token);
        Assert.assertEquals(200, response.statusCode());
        log.info("Room created successfully.");
        return response;
    }

    public Response deleteRoom(String projectId, String floorId, String roomId, Map<String, String> token) {
        log.info("Deleting room with ID: {} from project ID: {} and floor ID: {}", roomId, projectId, floorId);
        response = invokeDeleteRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId, token);
        Assert.assertEquals(200, response.statusCode());
        log.info("Room with ID: {} deleted successfully.", roomId);
        return response;
    }

    public Response deleteWall(String projectId, String floorId, JSONArray payload, Map<String, String> token) {
        log.info("Deleting walls for project ID: {} and floor ID: {}", projectId, floorId);
        response = invokeDeleteRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", payload, token);
        Assert.assertEquals(200, response.statusCode());
        log.info("Walls deleted successfully.");
        return response;
    }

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
    public String createRoom(String projectId, String floorId, String roomType, String roomName, Map<String, String> token) {
        log.info("Creating room of type: {} with name: {} for project ID: {} and floor ID: {}", roomType, roomName, projectId, floorId);
        String filepath2 = "payloads";
        String jsonFile = "";
        switch (roomType) {
            case "LivingRoom":
                jsonFile = filepath2 + "/livingRoom.json";
                break;
            case "Kitchen":
                jsonFile = filepath2 + "/kitchen.json";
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

    public String createRoom(String projectId, String floorId, String roomType, Map<String, String> token) {
        log.info("Creating room of type: {} with name: {} for project ID: {} and floor ID: {}", roomType, projectId, floorId);
        String filepath2 = "payloads";
        String jsonFile = "";
        switch (roomType) {
            case "LivingRoom":
                jsonFile = filepath2 + "/livingRoom.json";
                break;
            case "Kitchen":
                jsonFile = filepath2 + "/kitchen.json";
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

}
