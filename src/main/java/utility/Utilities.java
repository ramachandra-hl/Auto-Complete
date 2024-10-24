package utility;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class Utilities {

    public  String generateUniqueKeyAndID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replace("-", "");
    }
    public static void saveMapToJson(String filename, Map<String, Object> dataMap) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filename), dataMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    public static JSONArray updateWallData(int width) {
        JSONParser jsonParser = new JSONParser();
        String filePath = "payloads/wall.json";
        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);

            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);
            wallData.forEach(value -> {
                JSONObject eachWall = (JSONObject) value;
                Utilities utilities = new Utilities();
                String uniqueKey =utilities.generateUniqueKeyAndID();

                eachWall.put("key", uniqueKey);
                JSONObject endPoint = (JSONObject) eachWall.get("endPoint");
                JSONObject startPoint = (JSONObject) eachWall.get("startPoint");
                // Parse x, y coordinates for both end and start points
                double x = Double.parseDouble(endPoint.get("x").toString());
                double xs = Double.parseDouble(startPoint.get("x").toString());
                // Adjust coordinates by adding the width
                double newX = x + width;
                double newXS = xs + width;

                // Update JSON objects with new values
                endPoint.put("x", newX);
                startPoint.put("x", newXS);

                newWallData.add(eachWall);
            });
            return newWallData;

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public static JSONObject updateRoomDetails(Map roomDetails, JSONArray walls) throws IOException {
        JSONParser jsonParser = new JSONParser();
        Utilities utilities = new Utilities();
        String uniqueKey =utilities.generateUniqueKeyAndID();
        String filePath = "payloads/room.json";
        JSONObject UpdatedRoomData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
            JSONObject roomData = (JSONObject) jsonParser.parse(readerRoom);
            JSONArray boundaries = (JSONArray) roomData.get("boundaryWalls");
            roomData.put("key", uniqueKey);
            roomData.put("id", uniqueKey);
            roomDetails.forEach((key, value) -> {
                roomData.put(key, value);
            });
            for (int i = 0; i < walls.size(); i++) {
                JSONObject wall = (JSONObject) walls.get(i);
                JSONObject keyItem = (JSONObject) boundaries.get(i);

                String wallKey = (String) wall.get("key");
                keyItem.put("key", wallKey);
            }
            roomData.put("boundaryWalls", boundaries);
            UpdatedRoomData = roomData;
        } catch (Exception e) {
            System.out.println(e);
        }
        return UpdatedRoomData;
    }

    public static JSONObject updatePositionInModule(int position, Map<String, String> zoneData)  {
        JSONParser jsonParser = new JSONParser();
        String filePath = "payloads/customZone.json";
        JSONObject customZoneData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
             customZoneData = (JSONObject) jsonParser.parse(readerRoom);
            JSONObject boundaries = (JSONObject) customZoneData.get("position");
            // Safely retrieve and update position values
            long currentX = (long) boundaries.get("x");
            long currentZ = (long) boundaries.get("z");


            boundaries.put("x", currentX + position);
//            boundaries.put("z", currentZ-(position/2));

            // Update customZoneData with values from zoneData
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }

    public static JSONObject updatePositionInModule( JSONObject customzone, Map<String, String> zoneData)  {
        JSONObject customZoneData = null;
        try {
            customZoneData = customzone;
            // Update customZoneData with values from zoneData
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }

    public static JSONObject updatePositionInCustomZone( String filePath, Map<String, String> zoneData)  {
        JSONParser jsonParser = new JSONParser();
        JSONObject customZoneData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
            customZoneData = (JSONObject) jsonParser.parse(readerRoom);
            // Update customZoneData with values from zoneData
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }
}
