package utility;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static io.restassured.RestAssured.given;

public class Utilities {

    public static String getRandomnumber() {
        Random rnd = new Random();
        int number = rnd.nextInt(9999999);
        // System.out.println("2"+String.format("%06d", number));
        return "387" + String.format("%06d", number);

    }

    public static String getValidPhoneNumber() {
        String num = "";
        for (int i = 0; i < 100; i++) {
            num = getRandomnumber();
            if (validatePhoneNumber(num) == true)
                break;
        }
        return num;
    }

    public static boolean validatePhoneNumber(String phNum) {
        RequestSpecification req = given();
        String payload = "{\"phone\":\"" + phNum + "\",\"country\":\"IN\"}";
        req.header("referer", "https://website-preprod.homelane.com/");
        req.header("content-type", "text/plain;charset=UTF-8");

        req.body(payload);
        System.out.println(payload);
        req.contentType("text/plain");
        Response res = req.post("https://website-preprod-node.homelane.com/api/v1/validatePhone").then().extract()
                .response();
        System.out.println(res.asPrettyString());
        boolean isValid = (boolean) res.jsonPath().getMap("data").get("valid");

        return isValid;
    }

    public static String getTomorrowDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, 1);
        date = c.getTime();
        String date1 = formatter.format(date);

        return date1;

    }

    public static String getDateTwoMonthsInTheFuture() {
        // Get the current date
        LocalDate today = LocalDate.now();

        // Add two months to the current date
        LocalDate twoMonthsLater = today.plusMonths(2);

        // Define the desired date format
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        // Return the formatted date
        return twoMonthsLater.format(formatter);
    }


    public String generateUniqueKeyAndID() {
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
                String uniqueKey = utilities.generateUniqueKeyAndID();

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
        String uniqueKey = utilities.generateUniqueKeyAndID();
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

    public static JSONObject updatePositionInModule(int position, Map<String, String> zoneData) {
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

    public static JSONObject updatePositionInModule(JSONObject customzone, Map<String, String> zoneData) {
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

    public static JSONObject updatePositionInCustomZone(String filePath, Map<String, String> zoneData) {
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

    public static JSONObject handleCustomZone(String roomCategory, JSONObject customZoneData, Map<String, String> additionalZoneData) {
        JSONObject resultingCustomZone = null;
        switch (roomCategory) {
            case "Kitchen":
                resultingCustomZone = updatePositionInModule(roomCategory, customZoneData, additionalZoneData);
                break;
            case "LivingRoom":
                resultingCustomZone = updatePositionInModule(roomCategory, customZoneData, additionalZoneData);
                break;
            case "BedRoom":
                // No operation for Bedroom
                break;
            default:
                // Handle unknown room type if needed
        }
        return resultingCustomZone;
    }

    public static JSONObject updatePositionInModule(String roomCategory, JSONObject customZoneData, Map<String, String> additionalZoneData) {
        JSONObject currentCustomZoneData = null;
        try {
            currentCustomZoneData = customZoneData;
            JSONObject positionBounds = (JSONObject) currentCustomZoneData.get("position");
            System.out.println(positionBounds);

            Number currentPositionX = (Number) positionBounds.get("x");
            Number currentPositionZ = (Number) positionBounds.get("z");
            double[] targetPositionValues = getTargetValues(roomCategory);
            double maxBoundaryX = targetPositionValues[0];
            double maxBoundaryZ = targetPositionValues[1];
            double minBoundaryX = targetPositionValues[2];
            double newPositionX = currentPositionX.longValue() + 1500;

            if (newPositionX > maxBoundaryX - 300) {
                long newPositionZ = currentPositionZ.longValue() + 1500;
                newPositionX = (minBoundaryX + 300);
                positionBounds.put("z", newPositionZ);
            }

            System.out.println(newPositionX);
            positionBounds.put("x", newPositionX);

            for (Map.Entry<String, String> zoneDataEntry : additionalZoneData.entrySet()) {
                currentCustomZoneData.put(zoneDataEntry.getKey(), zoneDataEntry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return currentCustomZoneData;
    }

    public static double[] getTargetValues(String roomCategory) {
        String wallFilePath = "";

        switch (roomCategory) {
            case "Kitchen":
                wallFilePath = "payloads/MultiRoomPayloads/kitchenWall.json";
                break;
            case "LivingRoom":
                wallFilePath = "payloads/MultiRoomPayloads/livingRoomWall.json";
                break;
            case "BedRoom":
                wallFilePath = "payloads/MultiRoomPayloads/bedRoomWall.json";
                break;
            default:
                throw new IllegalArgumentException("Unknown room type: " + roomCategory);
        }

        JSONParser jsonParser = new JSONParser();
        try {
            FileReader wallFileReader = new FileReader(wallFilePath);
            JSONArray wallDataArray = (JSONArray) jsonParser.parse(wallFileReader);
            JSONObject firstWallObject = (JSONObject) wallDataArray.get(0);

            // Retrieve the starting and ending X and Y values
            double startPointY = ((Number) ((JSONObject) firstWallObject.get("startPoint")).get("y")).doubleValue();
            double endPointX = ((Number) ((JSONObject) firstWallObject.get("endPoint")).get("x")).doubleValue();
            double startPointX = ((Number) ((JSONObject) firstWallObject.get("startPoint")).get("x")).doubleValue();

            return new double[]{endPointX, startPointY, startPointX};
        } catch (FileNotFoundException e) {
            throw new RuntimeException("Wall data file not found: " + wallFilePath, e);
        } catch (IOException e) {
            throw new RuntimeException("Error reading wall data file: " + wallFilePath, e);
        } catch (ParseException e) {
            throw new RuntimeException("Error parsing wall data file: " + wallFilePath, e);
        }
    }
}
