package utility;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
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
   UpdateJsons updateJsons = new UpdateJsons();
    /**
     * Generates a random 7-digit number and returns it as a formatted string prefixed with "387".
     *
     * @return A randomly generated phone number with the "387" prefix and 6 random digits.
     */
    public static String getRandomnumber() {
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
            num = getRandomnumber();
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
    public  static String getTodayDate(){
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy HH-mm-ss");
        Date date = new Date();
        String todayTime = simpleDateFormat.format(date);
    return todayTime;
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
     * @param walls       A JSONArray containing wall data.
     * @return The updated room data as a JSONObject.
     * @throws IOException If there is an issue reading the room JSON file.
     */
    public static JSONObject updateRoomDetails(String roomName, JSONArray walls, String roomType)  {
        JSONParser jsonParser = new JSONParser();
        String uniqueKey = generateUniqueKeyAndID();
        String filePath = getRoomPathBasedOnRoomType(roomType);
        JSONObject updatedRoomData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
            JSONObject roomData = (JSONObject) jsonParser.parse(readerRoom);
            JSONArray boundaries = (JSONArray) roomData.get("boundaryWalls");
            roomData.put("key", uniqueKey);
            roomData.put("id", uniqueKey);
            roomData.put("name", roomName );
            for (int i = 0; i < walls.size(); i++) {
                JSONObject wall = (JSONObject) walls.get(i);
                JSONObject keyItem = (JSONObject) boundaries.get(i);
                String wallKey = (String) wall.get("key");
                keyItem.put("key", wallKey);
            }
            roomData.put("boundaryWalls", boundaries);
            updatedRoomData = roomData;
        } catch (Exception e) {
            System.out.println(e);
        }
        return updatedRoomData;
    }

    /**
     * Updates position data in a module with the provided position and zone data.
     *
     * @param position The position value to update.
     * @param zoneData A map containing zone data to update.
     * @return The updated custom zone data as a JSONObject.
     */
    public static JSONObject updatePositionInModule(int position, Map<String, String> zoneData) {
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
    public static JSONObject updatePositionInModule(JSONObject customzone, Map<String, String> zoneData) {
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
                if (entry.getKey().equalsIgnoreCase("moduleName")){
                    customZoneData.put("zoneName", "1_"+entry.getValue());
                }else {
                    customZoneData.put(entry.getKey(), entry.getValue());
                }
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return customZoneData;
    }


    public static JSONObject updatePositionInCustomZone(JSONObject customZoneData, Map<String, String> zoneData) {
        for (Map.Entry<String, String> entry : zoneData.entrySet()) {
            if (entry.getKey().equalsIgnoreCase("moduleName")){
                customZoneData.put("zoneName", "1_"+entry.getValue());
            }else {
                customZoneData.put(entry.getKey(), entry.getValue());
            }
            }
        return customZoneData;
    }

    public static JSONObject updatePositionInModule(String roomCategory, JSONObject customZoneData, Map<String, String> additionalZoneData) {
        JSONObject currentCustomZoneData = null;
        try {
            currentCustomZoneData = customZoneData;
            JSONObject positionBounds = (JSONObject) currentCustomZoneData.get("position");
            String previousZoneName = (String) currentCustomZoneData.get("zoneName");
            int prevoiusZoneCount = Integer.parseInt(String.valueOf(previousZoneName.charAt(0)));
            Number currentPositionX = (Number) positionBounds.get("x");
            Number currentPositionZ = (Number) positionBounds.get("z");
            double[] targetPositionValues = getTargetValues(roomCategory);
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
            String moduleName = additionalZoneData.get("moduleName");
            for (Map.Entry<String, String> zoneDataEntry : additionalZoneData.entrySet()) {
                if (zoneDataEntry.getKey().equalsIgnoreCase("moduleName")){
                    currentCustomZoneData.put("zoneName", String.valueOf(prevoiusZoneCount+1)+"_"+moduleName);
                }else {
                    currentCustomZoneData.put(zoneDataEntry.getKey(), zoneDataEntry.getValue());
                }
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

    public static String convertDateToStringFormat() {
        Date today = new Date();

        // Extract day, month, and year
        SimpleDateFormat dayFormat = new SimpleDateFormat("d");
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM");
        SimpleDateFormat yearFormat = new SimpleDateFormat("yy"); // Only last two digits of year

        int day = Integer.parseInt(dayFormat.format(today));
        int month = Integer.parseInt(monthFormat.format(today));
        int year = Integer.parseInt(yearFormat.format(today));

        // Mapping for months
        String[] months = {
                "", "january", "february", "march", "april", "may", "june",
                "july", "august", "september", "october", "november", "december"
        };

        // Mapping for day numbers
        String[] days = {
                "", "first", "second", "third", "fourth", "fifth", "sixth", "seventh",
                "eighth", "ninth", "tenth", "eleventh", "twelfth", "thirteenth", "fourteenth",
                "fifteenth", "sixteenth", "seventeenth", "eighteenth", "nineteenth", "twentieth",
                "twentyfirst", "twentysecond", "twentythird", "twentyfourth", "twentyfifth",
                "twentysixth", "twentyseventh", "twentyeighth", "twentyninth", "thirtieth",
                "thirtyfirst"
        };

        // Convert year to words
        Map<Character, String> numberWords = new HashMap<>();
        numberWords.put('0', "zero");
        numberWords.put('1', "one");
        numberWords.put('2', "two");
        numberWords.put('3', "three");
        numberWords.put('4', "four");
        numberWords.put('5', "five");
        numberWords.put('6', "six");
        numberWords.put('7', "seven");
        numberWords.put('8', "eight");
        numberWords.put('9', "nine");

        StringBuilder yearInWords = new StringBuilder();
        for (char digit : String.valueOf(year).toCharArray()) {
            yearInWords.append(numberWords.get(digit));
        }
        // Construct final output
        return days[day] + months[month] + yearInWords.toString();
    }

    public static String convert(int number) {
        String[] ones = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
                "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};

        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        final String[] thousands = {"", "Thousand"};

        if (number == 0) {
            return "Zero";
        }

        String result = "";

        // Check for thousands
        if (number >= 1000) {
            result += ones[number / 1000] + " Thousand ";
            number %= 1000;
        }

        // Check for hundreds
        if (number >= 100) {
            result += ones[number / 100] + " Hundred ";
            number %= 100;
        }

        // Check for tens and ones
        if (number >= 20) {
            result += tens[number / 10] + " ";
            number %= 10;
        }

        // Add ones place
        if (number > 0) {
            result += ones[number];
        }

        return result.trim(); // Trim to remove extra spaces
    }

    public static JSONArray updateWallKey(String roomType) {
        JSONParser jsonParser = new JSONParser();
        String filePath = getWallPathBasedOnRoomType(roomType);
        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);
            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);

            // Process each wall data
            wallData.forEach(value -> {
                JSONObject eachWall = (JSONObject) value;
                String uniqueKey = Utilities.generateUniqueKeyAndID();
                eachWall.put("key", uniqueKey);
                newWallData.add(eachWall);
            });
            return newWallData;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }


    public static JSONArray updateWallDataInYAxis(int width, String roomType) {
        JSONParser jsonParser = new JSONParser();
        String filePath = getWallPathBasedOnRoomType(roomType);  // Get the file path based on room type

        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);
            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);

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

            return newWallData;
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static JSONObject updateZoneZValueBasedOnZoneType( JSONArray wallPayload, String roomType) {
        String filePath = getCustomZoneFilePathBasedOnZoneType(roomType);
        JSONParser jsonParser = new JSONParser();
        JSONObject updatedCustomZone = new JSONObject();

        try {
            FileReader readerCustomZone = new FileReader(filePath);
            JSONObject zoneData = (JSONObject) jsonParser.parse(readerCustomZone);

            // Get the position bounds and update the Z value
            JSONObject positionBounds = (JSONObject) zoneData.get("position");
            Number currentPositionZ = (Number) positionBounds.get("z");
            Number currentPositionx = (Number) positionBounds.get("z");
            JSONObject walls = (JSONObject) wallPayload.get(0);
            JSONObject firstWall = (JSONObject) walls.get("startPoint");
            Number startingPointTopCornerY = (Number) firstWall.get("y");
            Number startingPointTopCornerX = (Number) firstWall.get("x");
            positionBounds.put("z", currentPositionZ.doubleValue());
           // positionBounds.put("x", startingPointTopCornerX.doubleValue());
//            positionBounds.put("z", startingPointTopCornerX.doubleValue() - distance);

            // Update the zoneData with the new position
            updatedCustomZone.putAll(zoneData);  // Adding all key-value pairs from zoneData
            updatedCustomZone.put("position", positionBounds);

        } catch (Exception e) {
            System.out.println("Error while updating zone Z value: " + e);
        }

        return updatedCustomZone;
    }

    public static JSONObject updateZonePositionZ(int distance) {
        String filePath = "payloads/transformUnitEntry.json";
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
    public static  String getValue(Map<String, String> map, String key) {
        return map.containsKey(key) && map.get(key) != "" ? map.get(key) : null;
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

    // Method to create a CSV file with dynamic headers (if not exists)
    public  void createCSVReport(String[] headers,String filePath ) {
        if (!Files.exists(Paths.get(filePath))) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
                writer.write(String.join(",", headers)); // Write headers
                writer.newLine();
                System.out.println("Test report created with headers.");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    // Method to append test results to the CSV file
    public  void appendTestResults(String[] testResults, String filepath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath, true))) {

                writer.write(String.join(",", testResults));
                writer.newLine();

            System.out.println("Test results added to report.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Method to append test results to CSV file
    public void appendTestResultsToCSV(List<String> values, String filePath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(String.join(",", values)); // Write values as a new row
            writer.newLine();
            System.out.println("Test results added to the report.");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


        // Method to append test results with headers
        public void appendTestResultsWithHeaders(String[] headers, List<String> values, String filePath) {
            try {
                Path path = Paths.get(filePath);
                boolean fileExists = Files.exists(path);

                List<String> lines = fileExists ? Files.readAllLines(path) : new ArrayList<>();
                List<String> existingHeaders = lines.isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(lines.get(0).split(",")));

                // If the file does not exist, create it with headers
                if (!fileExists) {
                    Files.createFile(path);
                    Files.write(path, Collections.singleton(String.join(",", headers)), StandardOpenOption.CREATE);
                    existingHeaders = new ArrayList<>(Arrays.asList(headers));
                    lines.add(String.join(",", headers));
                }

                // Identify new headers and update the header row if needed
                List<String> newHeaders = new ArrayList<>();
                for (String header : headers) {
                    if (!existingHeaders.contains(header)) {
                        newHeaders.add(header);
                    }
                }

                if (!newHeaders.isEmpty()) {
                    existingHeaders.addAll(newHeaders);
                    String updatedHeaderLine = String.join(",", existingHeaders);

                    if (lines.isEmpty()) {
                        lines.add(updatedHeaderLine); // Add header if file was empty
                    } else {
                        lines.set(0, updatedHeaderLine); // Update existing header line
                    }

                    Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING); // Overwrite only headers, keep existing data
                }

                // Prepare the row with existing and new headers
                Map<String, String> valueMap = new HashMap<>();
                for (int i = 0; i < headers.length; i++) {
                    valueMap.put(headers[i], values.size() > i ? values.get(i) : ""); // Prevent IndexOutOfBoundsException
                }

                StringBuilder row = new StringBuilder();
                for (String header : existingHeaders) {
                    row.append(valueMap.getOrDefault(header, "")).append(",");
                }
                row.setLength(row.length() - 1); // Remove trailing comma

                // Append the row
                Files.write(path, Collections.singleton(row.toString()), StandardOpenOption.APPEND, StandardOpenOption.CREATE);

                System.out.println("Test results added to the report.");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }


    public  void convertCSVToExcel(String csvFile, String excelFile) throws IOException {
        // Create a workbook and a sheet
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        // Read the CSV file
        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int rowNum = 0;

            // Read each line of the CSV file and add it to the Excel sheet
            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");  // Assuming CSV is comma-separated
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < values.length; i++) {
                    Cell cell = row.createCell(i);
                    cell.setCellValue(values[i]);
                }
            }
        }

        // Write the Excel file to disk
        try (FileOutputStream fileOut = new FileOutputStream(excelFile)) {
            workbook.write(fileOut);
        } finally {
            workbook.close();
        }
    }

    public void updateProperty(String key, String newValue) {
        // Define the properties file path
        String propertiesFilePath = "Configurations/userConfigurations.properties";

        // Load the existing properties
        Properties properties = new Properties();
        try (FileInputStream inputStream = new FileInputStream(propertiesFilePath)) {
            // Load the properties file
            properties.load(inputStream);

            // Update the property with the new value
            properties.setProperty(key, newValue);

            // Save the updated properties to the file
            try (FileOutputStream outputStream = new FileOutputStream(propertiesFilePath)) {
                properties.store(outputStream, "Updated property " + key);
            }

            System.out.println("Property updated successfully!");
        } catch (IOException e) {
            e.printStackTrace();
            System.out.println("Error occurred while updating the properties file.");
        }
    }


}
