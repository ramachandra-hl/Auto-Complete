package utility;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;



import java.io.*;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

import static io.restassured.RestAssured.given;

/**
 * A utility class that provides common functions for handling random numbers, phone number validation,
 * date manipulations, UUID generation, JSON file operations, and updates.
 */
public class Utilities {


    /**
     * Generates a random 7-digit number and returns it as a formatted string prefixed with "387".
     *
     * @return A randomly generated phone number with the "387" prefix and 6 random digits.
     */
    public static String getRandomNumber() {
        Random rnd = new Random();
        int number = rnd.nextInt(9999999);
        return "387" + String.format("%06d", number);
    }

    /**
     * Generates a valid phone number by repeatedly generating random numbers until a valid one is found.
     *
     * @return A valid phone number.
     */
    public static String getValidPhoneNumber() {
        String num = "";
        for (int i = 0; i < 100; i++) {
            num = getRandomNumber();
            if (validatePhoneNumber(num))
                break;
        }
        return num;
    }

    /**
     * Validates a phone number by sending it to a validation API and checking the response.
     *
     * @param phNum The phone number to validate.
     * @return True if the phone number is valid, false otherwise.
     */
    public static boolean validatePhoneNumber(String phNum) {
        RequestSpecification req = given();
        String payload = "{\"phone\":\"" + phNum + "\",\"country\":\"IN\"}";
        req.header("referer", "https://website-preprod.homelane.com/");
        req.header("content-type", "text/plain;charset=UTF-8");
        req.body(payload);
        req.contentType("text/plain");
        Response res = req.post("https://website-preprod-node.homelane.com/api/v1/validatePhone").then().extract().response();
        boolean isValid = (boolean) res.jsonPath().getMap("data").get("valid");
        return isValid;
    }

    /**
     * Returns the date for tomorrow in the format "yyyy-MM-dd".
     *
     * @return A string representing tomorrow's date.
     */
    public static String getTomorrowDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, 1);
        date = c.getTime();
        return formatter.format(date);
    }

    /**
     * Returns the date that is two months in the future from today, in the format "yyyy-MM-dd".
     *
     * @return A string representing the date two months from today.
     */
    public static String getDateTwoMonthsInTheFuture() {
        LocalDate today = LocalDate.now();
        LocalDate twoMonthsLater = today.plusMonths(2);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return twoMonthsLater.format(formatter);
    }

    /**
     * Generates a unique key and ID using UUID and returns it as a string.
     *
     * @return A unique identifier without hyphens.
     */
    public static String generateUniqueKeyAndID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replace("-", "");
    }

    /**
     * Saves a Map object to a JSON file with pretty-print formatting.
     *
     * @param filename The name of the JSON file.
     * @param dataMap  The map of data to be written to the JSON file.
     */
    public static void saveMapToJson(String filename, Map<String, Object> dataMap) {
        ObjectMapper objectMapper = new ObjectMapper();
        try {
            objectMapper.writerWithDefaultPrettyPrinter().writeValue(new File(filename), dataMap);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Generates a UUID and returns it as a string.
     *
     * @return A new UUID in string format.
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * Updates wall data by adjusting the x-coordinate of the endpoints by adding a given width.
     *
     * @param width The width to be added to the x-coordinates of the walls.
     * @return A new JSONArray with updated wall data.
     */
    public static JSONArray updateWallDataInXAxis(int width) {
        JSONParser jsonParser = new JSONParser();
        String filePath = "payloads/wall.json";
        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);
            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);
            wallData.forEach(value -> {
                JSONObject eachWall = (JSONObject) value;
                String uniqueKey = generateUniqueKeyAndID();
                eachWall.put("key", uniqueKey);
                JSONObject endPoint = (JSONObject) eachWall.get("endPoint");
                JSONObject startPoint = (JSONObject) eachWall.get("startPoint");
                double x = Double.parseDouble(endPoint.get("x").toString());
                double xs = Double.parseDouble(startPoint.get("x").toString());
                endPoint.put("x", x + width);
                startPoint.put("x", xs + width);
                newWallData.add(eachWall);
            });
            return newWallData;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Updates room details and assigns a unique key, then adds the provided wall data.
     *
     * @param roomName A roomName contains updatedRoomName.
     * @param wallPayload       A JSONArray containing wall data.
     * @return The updated room data as a JSONObject.
     * @throws IOException If there is an issue reading the room JSON file.
     */

    public static JSONObject updateRoomPayloadBasedOnWallPayload(String roomName, JSONArray wallPayload, String roomType) {
        JSONParser jsonParser = new JSONParser();
        String uniqueKey = generateUniqueKeyAndID();
        String filePath = getRoomPathBasedOnRoomType(roomType);
        JSONObject updatedRoomPayloadData = null;

        try {
            FileReader readerRoom = new FileReader(filePath);
            JSONObject roomData = (JSONObject) jsonParser.parse(readerRoom);

            // Update room properties
            roomData.put("key", uniqueKey);
            roomData.put("id", uniqueKey);
            roomData.put("name", roomName);

            // Update wallPayload with details from the provided wallPayload array
            JSONArray updatedWalls = new JSONArray();
            JSONArray updatedBoundaryWalls = new JSONArray();

            for (int i = 0; i < wallPayload.size(); i++) {
                JSONObject wall = (JSONObject) wallPayload.get(i);
                updatedWalls.add(wall);

                // Create boundary wall entry
                JSONObject boundaryWall = new JSONObject();
                boundaryWall.put("key", wall.get("key"));
                boundaryWall.put("direction", 1); // Assuming direction remains unchanged
                updatedBoundaryWalls.add(boundaryWall);
            }

            // Update room with new wallPayload and boundary wallPayload
            roomData.put("wallPayload", updatedWalls);
            roomData.put("boundaryWalls", updatedBoundaryWalls);

            updatedRoomPayloadData = roomData;
        } catch (Exception e) {
            System.out.println(e);
        }
        return updatedRoomPayloadData;
    }

    public static JSONObject updateCustomZoneDataBasedOnTopLeftRoomCorner(JSONObject customZoneData, double[] TopLeftRoomCoordinates) {
        if (TopLeftRoomCoordinates == null || TopLeftRoomCoordinates.length < 2) {
            throw new IllegalArgumentException("TopLeftRoomCoordinates must have at least two elements (x, z)");
        }

        JSONObject position = (JSONObject) customZoneData.get("position");
        if (position == null) {
            position = new JSONObject();
        }

        // Update x and z with TopLeftRoomCoordinates
        position.put("x", TopLeftRoomCoordinates[0]);
        position.put("z", TopLeftRoomCoordinates[1]);

        // Keep y as it is
        position.put("y", position.getOrDefault("y", 0.0));

        // Update the main object
        customZoneData.put("position", position);

        return customZoneData;
    }

    public static JSONObject updateTransformPayloadBasedOnTopLeftRoomCoordinate(double[] globalTopLeftCoordinates) {
        JSONParser jsonParser = new JSONParser();
        String transformPayloadPath = "payloads/transform.json";

        try (FileReader transformReader = new FileReader(transformPayloadPath)) {
            // Parse the JSON file
            JSONObject transformData = (JSONObject) jsonParser.parse(transformReader);

            // Create a new position object
            JSONObject position = new JSONObject();
            position.put("x", globalTopLeftCoordinates[0]);  // Set x coordinate
            position.put("y", 0);                            // Default y coordinate
            position.put("z", globalTopLeftCoordinates[1]);  // Set z coordinate

            // Update the transformData with the new position
            transformData.put("position", position);

            return transformData;  // Return updated transform JSON
        } catch (IOException | ParseException e) {
            throw new RuntimeException("Error reading or parsing transform.json: " + e.getMessage(), e);
        }
    }


        public static JSONObject updateTransformPayloadBasedOnZonePosition(JSONObject customZoneData) {
        JSONParser jsonParser = new JSONParser();
        String transformPayloadPath = "payloads/transform.json";

        try (FileReader transformReader = new FileReader(transformPayloadPath)) {
            // Parse the JSON file
            JSONObject transformData = (JSONObject) jsonParser.parse(transformReader);

            // Extract position from customZoneData
            JSONObject positionBounds = (JSONObject) customZoneData.get("position");

            // Ensure positionBounds is not null before updating
            if (positionBounds != null) {
                transformData.put("position", positionBounds);
            } else {
                throw new RuntimeException("Missing 'position' key in customZoneData");
            }

            return transformData;  // Return updated transform JSON
        } catch (IOException | ParseException e) {
            throw new RuntimeException("Error reading or parsing transform.json: " + e.getMessage(), e);
        }
    }

        /**
         * Updates position data in a module with the provided position and zone data.
         *
         * @param position The position value to update.
         * @param zoneData A map containing zone data to update.
         * @return The updated custom zone data as a JSONObject.
         */
    public static JSONObject updatePositionOfModule(int position, Map<String, String> zoneData) {
        JSONParser jsonParser = new JSONParser();
        String filePath = "payloads/customZone.json";
        JSONObject customZoneData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
            customZoneData = (JSONObject) jsonParser.parse(readerRoom);
            JSONObject boundaries = (JSONObject) customZoneData.get("position");
            long currentX = (long) boundaries.get("x");
            long currentZ = (long) boundaries.get("z");
            boundaries.put("x", currentX + position);
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }



    /**
     * Updates position data in a custom zone based on the provided custom zone and zone data.
     *
     * @param customzone The existing custom zone data as a JSONObject.
     * @param zoneData   A map containing the zone data to update.
     * @return The updated custom zone data as a JSONObject.
     */
    public static JSONObject updatePositionOfModule(JSONObject customzone, Map<String, String> zoneData) {
        JSONObject customZoneData = null;
        try {
            customZoneData = customzone;
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }

    /**
     * Updates the position of a custom zone based on a given file path and zone data.
     *
     * @param filePath The path to the custom zone JSON file.
     * @param zoneData A map containing the zone data to update.
     * @return The updated custom zone data as a JSONObject.
     */
    public static JSONObject updatePositionInCustomZone(String filePath, Map<String, String> zoneData) {
        JSONParser jsonParser = new JSONParser();
        JSONObject customZoneData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
            customZoneData = (JSONObject) jsonParser.parse(readerRoom);
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }

    public static JSONObject updatePositionForTransformUnitEntry(String paramsFilePath) {
        JSONParser jsonParser = new JSONParser();
        JSONObject updatedZoneData = null;

        try {
            // Read position data from the params file
            FileReader paramsFileReader = new FileReader(paramsFilePath);
            JSONObject paramsData = (JSONObject) jsonParser.parse(paramsFileReader);
            JSONObject paramsPosition = (JSONObject) paramsData.get("position");

            // Read the constant zone file
            FileReader constantFileReader = new FileReader("payloads/transform.json");
            updatedZoneData = (JSONObject) jsonParser.parse(constantFileReader);

            // Update only the position in the constant file
            updatedZoneData.put("position", paramsPosition);

            // Write updated data back to the constant file
            UpdateJsons.writeJsonFile("payloads/transform.json", updatedZoneData);

        } catch (Exception e) {
            System.out.println("Error while updating position: " + e.getMessage());
        }

        return updatedZoneData;
    }


    public static JSONObject updatePositionInCustomZone(JSONObject customZoneData, Map<String, String> zoneData) {
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
        return customZoneData;
    }

    /**
     * Handles updates to custom zones based on room category and additional zone data.
     *
     * @param roomCategory       The category of the room (e.g., Kitchen, LivingRoom, BedRoom).
     * @param customZoneData     The existing custom zone data.
     * @param additionalZoneData Additional data to update in the custom zone.
     * @return The resulting custom zone data as a JSONObject.
     */
    public static JSONObject handleCustomZone(String roomCategory, JSONObject customZoneData, Map<String, String> additionalZoneData) {
        JSONObject resultingCustomZone = null;
        switch (roomCategory) {
            case "Kitchen":
            case "LivingRoom":
                resultingCustomZone = updatePositionOfModule(roomCategory, customZoneData, additionalZoneData);
                break;
            case "BedRoom":
                break;
            default:
                break;
        }
        return resultingCustomZone;
    }

    /**
     * Updates the position in a module for a given room category, adjusting the X and Z values based on boundaries.
     *
     * @param roomCategory       The category of the room (e.g., Kitchen, LivingRoom).
     * @param customZoneData     The existing custom zone data.
     * @param additionalZoneData Additional data to update in the custom zone.
     * @return The updated custom zone data as a JSONObject.
     */
    public static JSONObject updatePositionOfModule(String roomCategory, JSONObject customZoneData, Map<String, String> additionalZoneData) {
        JSONObject currentCustomZoneData = null;
        try {
            currentCustomZoneData = customZoneData;
            JSONObject positionBounds = (JSONObject) currentCustomZoneData.get("position");
            Number currentPositionX = (Number) positionBounds.get("x");
            Number currentPositionZ = (Number) positionBounds.get("z");
            double[] targetPositionValues = getTargetValues(roomCategory);
            //endPointX, startPointY, startPointX
            double maxBoundaryX = targetPositionValues[0];
            double maxBoundaryZ = targetPositionValues[1];
            double minBoundaryX = targetPositionValues[2];
            double newPositionX = currentPositionX.longValue() + 2000;
            if (newPositionX > (maxBoundaryX - 500)) {
                long newPositionZ = currentPositionZ.longValue() + 2000;
                newPositionX = (minBoundaryX + 1500);
                positionBounds.put("z", newPositionZ);
            }

            positionBounds.put("x", newPositionX);
            for (Map.Entry<String, String> zoneDataEntry : additionalZoneData.entrySet()) {
                currentCustomZoneData.put(zoneDataEntry.getKey(), zoneDataEntry.getValue());
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return currentCustomZoneData;
    }




    public static JSONObject updateUnitPosition(String roomType, JSONObject zoneData) {
        JSONObject updatedZoneData = null;
        try {
            updatedZoneData = zoneData;
            JSONObject position = (JSONObject) updatedZoneData.get("position");

            Number currentX = (Number) position.get("x");
            Number currentZ = (Number) position.get("z");

            double[] boundaryLimits = getTargetValues(roomType);
            double maxX = boundaryLimits[0];
            double maxZ = boundaryLimits[1];
            double minX = boundaryLimits[2];

            double newX = currentX.longValue() + 2000;
            if (newX > (maxX - 500)) {
                long newZ = currentZ.longValue() + 2000;
                newX = (minX + 1500);
                position.put("z", newZ);
            }
        } catch (Exception e) {
            System.out.println("Error updating unit position: " + e.getMessage());
        }
        System.out.println("updated transform data "+updatedZoneData);
        return updatedZoneData;
    }


    /**
     * Retrieves the target boundary values for a given room category.
     *
     * @param roomCategory The category of the room (e.g., Kitchen, LivingRoom).
     * @return An array containing boundary values [maxBoundaryX, maxBoundaryZ, minBoundaryX].
     */
    public static double[] getTargetValues(String roomCategory) {
        String wallFilePath = getWallPathBasedOnRoomType(roomCategory);

        JSONParser jsonParser = new JSONParser();
        try {
            FileReader wallFileReader = new FileReader(wallFilePath);
            JSONArray wallDataArray = (JSONArray) jsonParser.parse(wallFileReader);
            JSONObject firstWallObject = (JSONObject) wallDataArray.get(0);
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

    public static String generateRandomString(int length) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz";
        Random random = new Random();
        StringBuilder stringBuilder = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int index = random.nextInt(characters.length());
            stringBuilder.append(characters.charAt(index));
        }

        return stringBuilder.toString();
    }


    public static JSONArray updateWallDataInYAxis(int width, String roomType) {
        JSONParser jsonParser = new JSONParser();
        String filePath = getWallPathBasedOnRoomType(roomType);  // Get the file path based on room type

        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);
            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);
            System.out.println("wallData-> "+wallData);
            // Process each wall data
            wallData.forEach(value -> {
                JSONObject eachWall = (JSONObject) value;
                String uniqueKey = Utilities.generateUniqueKeyAndID();
                eachWall.put("key", uniqueKey);

                // Update Y-axis data for each wall
                JSONObject endPoint = (JSONObject) eachWall.get("endPoint");
                JSONObject startPoint = (JSONObject) eachWall.get("startPoint");
                double y = Double.parseDouble(endPoint.get("y").toString());
                double ys = Double.parseDouble(startPoint.get("y").toString());

                endPoint.put("y", y + width);
                startPoint.put("y", ys + width);
                newWallData.add(eachWall);
            });
            System.out.println("new wallData"+newWallData);
            return newWallData;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static JSONObject updateZoneZValueBasedOnZoneType(int distance, String roomType) {
        String filePath = getCustomZoneFilePathBasedOnZoneType(roomType);
        JSONParser jsonParser = new JSONParser();
        JSONObject updatedCustomZone = new JSONObject();

        try {
            FileReader readerCustomZone = new FileReader(filePath);
            JSONObject zoneData = (JSONObject) jsonParser.parse(readerCustomZone);

            // Get the position bounds and update the Z value
            JSONObject positionBounds = (JSONObject) zoneData.get("position");
            Number currentPositionZ = (Number) positionBounds.get("z");
            positionBounds.put("z", currentPositionZ.doubleValue());

            // Update the zoneData with the new position
            updatedCustomZone.putAll(zoneData);  // Adding all key-value pairs from zoneData
            updatedCustomZone.put("position", positionBounds);

        } catch (Exception e) {
            System.out.println("Error while updating zone Z value: " + e);
        }

        return updatedCustomZone;
    }

    public static JSONObject updateZonePositionZ(int distance) {
        String filePath = "payloads/transform.json";
        JSONParser jsonParser = new JSONParser();
        JSONObject updatedZoneData = new JSONObject();  // Initialize updatedZoneData

        try {
            FileReader zoneFileReader = new FileReader(filePath);
            JSONObject zoneData = (JSONObject) jsonParser.parse(zoneFileReader);

            // Get the position and update the Z value
            JSONObject position = (JSONObject) zoneData.get("position");
            Number currentZ = (Number) position.get("z");
            position.put("z", currentZ.doubleValue()+ distance);

            // Update zoneData with the new position
            updatedZoneData.putAll(zoneData);  // Adding all key-value pairs from zoneData
            updatedZoneData.put("position", position);

        } catch (Exception e) {
            System.out.println("Error while updating zone Z position: " + e);
        }

        return updatedZoneData;
    }
    public static double[] getTopmostLeftCoordinatesFromWallpayload(JSONArray wallPayload) {
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;

        for (Object obj : wallPayload) {
            JSONObject wall = (JSONObject) obj;

            JSONObject startPoint = (JSONObject) wall.get("startPoint");
            JSONObject endPoint = (JSONObject) wall.get("endPoint");

            double startX = Double.parseDouble(startPoint.get("x").toString());
            double startY = Double.parseDouble(startPoint.get("y").toString());
            double endX = Double.parseDouble(endPoint.get("x").toString());
            double endY = Double.parseDouble(endPoint.get("y").toString());

            // Find the smallest x and y values
            minX = Math.min(minX, Math.min(startX, endX));
            minY = Math.min(minY, Math.min(startY, endY));
        }

        return new double[]{minX, minY};
    }

    public static double[] getTopLeftCoordinateFromWallPayloadPath(String filePath) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        JsonNode walls = objectMapper.readTree(new File(filePath));

        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;

        for (JsonNode wall : walls) {
            JsonNode startPoint = wall.get("startPoint");
            JsonNode endPoint = wall.get("endPoint");

            if (startPoint != null && endPoint != null) {
                double startX = startPoint.get("x").asDouble();
                double startY = startPoint.get("y").asDouble();
                double endX = endPoint.get("x").asDouble();
                double endY = endPoint.get("y").asDouble();

                // Update minX and minY for the top-left coordinate
                minX = Math.min(minX, Math.min(startX, endX));
                minY = Math.min(minY, Math.min(startY, endY));
            }
        }

        return new double[]{minX, minY};
    }


    public static String getWallPathBasedOnRoomType(String roomType) {
        String filePath = "";
        System.out.println(roomType);
        switch (roomType.toLowerCase()) {
            case "livingroom":
                filePath = "payloads/livingRoomWall.json";
                break;
            case "kitchen":
                filePath = "payloads/kitchenWall.json";
                break;
            case "bedroom":
                filePath = "payloads/bedRoomWall.json";
                break;
            case "bathroom":
                filePath = "payloads/bathRoomWall.json";
                break;
            case "deckokitchen":
                filePath = "payloads/DeckoKitchenWall.json";
                break;
            case "deckolivingroom":
                  filePath = "payloads/DeckoLivingRoomWall.json";
                break;
            case "deckobedroom":
                 filePath = "payloads/DeckoBedRoomWall.json";
                break;
            case "deckobathroom":
                filePath = "payloads/DeckoBathRoomWall.json";
                break;
            default:
                throw new IllegalArgumentException("Invalid room type: " + roomType);
        }

        return filePath;
    }

    public static String getRoomPathBasedOnRoomType(String roomType) {
        String roomPath = "";

        switch (roomType.toLowerCase()) {
            case "livingroom":
                roomPath = "payloads/livingRoom.json";
                break;
            case "kitchen":
                roomPath = "payloads/kitchenRoom.json";
                break;
            case "bedroom":
                roomPath = "payloads/bedRoom.json";
                break;
            case "bathroom":
                roomPath = "payloads/bathRoom.json";
                break;
            case "deckokitchen":
                roomPath = "payloads/DeckoKitchen.json";
                break;
            case "deckolivingroom":
                roomPath = "payloads/DeckoLivingRoom.json";
                break;
            case "deckobedroom":
                roomPath = "payloads/DeckoBedRoom.json";
                break;
            case "deckobathroom":
                roomPath = "payloads/DeckoBathRoom.json";
                break;
            default:
                throw new IllegalArgumentException("Invalid room type: " + roomType);
        }

        return roomPath;
    }

    public static String getCustomZoneFilePathBasedOnZoneType(String roomType) {
        String filePath = "";

        switch (roomType.toLowerCase()) {
            case "livingroom":
                filePath = "payloads/livingCustomZone.json";
                break;
            case "kitchen":
                filePath = "payloads/kitchenCustomZone.json";
                break;
            case "bedroom":
                filePath = "payloads/bedRoomCustomZone.json";
                break;
            case "bathroom":
                filePath = "payloads/bathRoomCustomZone.json";
                break;
            case "deckokitchen":
                filePath = "payloads/DeckoKitchenCustomZone.json";
                break;
            case "deckolivingroom":
                 filePath = "payloads/DeckoLivingCustomZone.json";
                break;
            case "deckobedroom":
                 filePath = "payloads/DeckoBedRoomCustomZone.json";
                break;
             case "deckobathroom":
                 filePath ="payloads/DeckoBathRoomCustomZone.json";
                 break;
            default:
                throw new IllegalArgumentException("Invalid zone type: " + roomType);
        }

        return filePath;
    }

    public static boolean isNonEmpty(Map<String, String> map, String key) {
        return map.containsKey(key) && map.get(key) != null && !map.get(key).trim().isEmpty();
    }


    public static void csvToProperties(String csvFilePath, String propertiesFile) throws IOException {
        Properties properties = new Properties();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath));
             FileWriter writer = new FileWriter(propertiesFile)) {

            String line;
            while ((line = br.readLine()) != null) {
                // Split the CSV line by commas (adjust the delimiter if necessary)
                String[] keyValue = line.split(",", 2);

                if (keyValue.length == 2) {
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();

                    // Add the key-value pair to the properties object
                    properties.setProperty(key, value);
                } else {
                    System.err.println("Invalid line in CSV: " + line);
                }
            }

            // Write properties to the output file
            properties.store(writer, "Generated from CSV");
            System.out.println("Properties file created successfully: " + propertiesFile);
        }
    }

}
