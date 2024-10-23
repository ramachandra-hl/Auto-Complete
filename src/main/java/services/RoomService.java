package services;

import configurator.BaseClass;
import io.restassured.response.Response;
import org.apache.logging.log4j.Level;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import utility.UpdateJsons;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static configurator.ApiService.*;

import static utility.PropertiesReader.baseURl;


public class RoomService {
    protected final static Logger log = LoggerFactory.getLogger(BaseClass.class);
    Response response;

    public Response getProjectDetails(String projectId, Map<String, String> token) {

        response = invokeGetRequest(baseURl + "/api/v1.0/project/" + projectId, token);
//		System.out.println(baseScUrl + "/api/v1.0/project/" + projectId);
//		System.out.println(response.body().asPrettyString());
        Assert.assertEquals(response.statusCode(), 200, response.body().asPrettyString());
        return response;

    }

    public Response createWall(String projectId, String floorId, Map<String, String> token, String fileName) {

        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", fileName, token);
        Assert.assertEquals(200, response.statusCode());
//         System.out.println(response.body().asPrettyString());

        return response;
    }

    public Response createRoom(String projectId, String floorId, Map<String, String> token, String fileName) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", fileName, token);
//        System.out.println(response.body().asPrettyString());
        Assert.assertEquals(200, response.statusCode());
        return response;
    }
    public Response createWall(String projectId, String floorId, Map<String, String> token, JSONArray data) {

        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", data, token);
        System.out.println(response.body().asPrettyString());
        Assert.assertEquals(200, response.statusCode());
//

        return response;
    }

    public Response createRoom(String projectId, String floorId, Map<String, String> token, JSONObject data) {
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/room", data, token);
//        System.out.println(response.body().asPrettyString());
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    public Response deleteRoom(String projectId, String floorId, String roomId, Map<String, String> token) {
//        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId);
        response = invokeDeleteRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId, token);
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    public Response deleteWall(String projectId, String floorId, JSONArray payload, Map<String, String> token) {
        response = invokeDeleteRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/walls", payload, token);
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    public void deleteAllRoomsAndWalls(String projectId, String floorId, Map<String, String> headers) {
        Response projectDetails = getProjectDetails(projectId, headers);
        List<String> roomIds = (List<String>) projectDetails.jsonPath().getList("floors.rooms.id").get(0);
        Set<Object> walllIds = projectDetails.jsonPath().getMap("floors.floorWalls[0]").keySet();
        if (roomIds != null && !roomIds.isEmpty()) {
//            System.out.println(roomIds);
            for (String roomId : roomIds) {
//                System.out.println(roomId);
                Response res1 = deleteRoom(projectId, floorId, roomId, headers);
            }
            JSONArray jsonArray = new JSONArray();

            for (Object wallId : walllIds) {
                jsonArray.add(wallId.toString());
            }
            Response res2 = deleteWall(projectId, floorId, jsonArray, headers);

        } else {
            System.out.println("No rooms found.");
        }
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
//        System.out.println(response.body().asPrettyString());
        List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
        return roomdetails.get(0).get("id");
    }

    public String createRoom(String projectId, String floorId, String roomType, Map<String, String> token) {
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
//        System.out.println(response.body().asPrettyString());
        List<Map<String, String>> roomdetails = response.jsonPath().getList("rooms");
        return roomdetails.get(0).get("id");

    }

}
