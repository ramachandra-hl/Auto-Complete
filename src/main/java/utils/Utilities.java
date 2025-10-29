package utils;

import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;
import org.yaml.snakeyaml.Yaml;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;
import java.util.regex.Pattern;

import static io.restassured.RestAssured.given;

public class Utilities {
    private static final Logger log = LogManager.getLogger(Utilities.class);
    private static final Random random = new Random();

    public static String getRandomNumber() {
        int number = random.nextInt(9999999);
        return "387" + String.format("%06d", number);
    }

    public static String formatCurrentDate(String pattern) {
        SimpleDateFormat formatter = new SimpleDateFormat(pattern);
        return formatter.format(new Date());
    }

    public static String getValidPhoneNumber() {
        int maxAttempts = 100;

        for (int i = 0; i < maxAttempts; i++) {
            String num = getRandomNumber();
            if (validatePhoneNumber(num)) {
                return num;
            }
        }
        throw new RuntimeException("Unable to generate a valid phone number after " + maxAttempts + " attempts.");
    }


    public static boolean validatePhoneNumber(String phNum) {
        RequestSpecification req = given();
        String payload = "{\"phone\":\"" + phNum + "\",\"country\":\"IN\"}";
        req.header("referer", "https://website-preprod.homelane.com/");
        req.header("content-type", "text/plain;charset=UTF-8");
        req.body(payload);
        req.contentType("text/plain");
        Response res = req.post("https://website-preprod-node.homelane.com/api/v1/validatePhone").then().extract().response();
        return (boolean) res.jsonPath().getMap("data").get("valid");
    }

    public static String getTomorrowDate() {
        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd");
        Date date = new Date();
        Calendar c = Calendar.getInstance();
        c.setTime(date);
        c.add(Calendar.DATE, 1);
        date = c.getTime();
        return formatter.format(date);
    }

    public static String getDateTwoMonthsInTheFuture() {
        LocalDate today = LocalDate.now();
        LocalDate twoMonthsLater = today.plusMonths(2);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        return twoMonthsLater.format(formatter);
    }

    public static String generateUniqueKeyAndID() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().replace("-", "");
    }

    public static String getTodayDate() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy HH-mm-ss");
        Date date = new Date();
        return simpleDateFormat.format(date);
    }

    public static JSONObject updateRoomDetails(String roomName, JSONArray walls, String roomType) {
        JSONParser jsonParser = new JSONParser();
        String uniqueKey = generateUniqueKeyAndID();
        String filePath = getRoomPathBasedOnRoomType(roomType);
        JSONObject updatedRoomData = null;

        try (FileReader readerRoom = new FileReader(filePath)) {
            JSONObject roomData = (JSONObject) jsonParser.parse(readerRoom);
            JSONArray boundaries = (JSONArray) roomData.get("boundaryWalls");
            roomData.put("key", uniqueKey);
            roomData.put("id", uniqueKey);
            roomData.put("name", roomName);

            int minSize = Math.min(walls.size(), boundaries.size());
            for (int i = 0; i < minSize; i++) {
                JSONObject wall = (JSONObject) walls.get(i);
                JSONObject keyItem = (JSONObject) boundaries.get(i);
                String wallKey = (String) wall.get("key");
                keyItem.put("key", wallKey);
            }

            roomData.put("boundaryWalls", boundaries);
            updatedRoomData = roomData;

        } catch (FileNotFoundException e) {
            log.error("Room file not found: {}", filePath, e);
        } catch (IOException e) {
            log.error("Error reading room file: {}", filePath, e);
        } catch (Exception e) {
            log.error("An unexpected error occurred: ", e);
        }

        return updatedRoomData;
    }

    public static JSONObject updatePositionInModule(int position, Map<String, String> zoneData) {
        JSONParser jsonParser = new JSONParser();
        String filePath = "payloads/customZone.json";
        JSONObject customZoneData = null;
        try {
            FileReader readerRoom = new FileReader(filePath);
            customZoneData = (JSONObject) jsonParser.parse(readerRoom);
            JSONObject boundaries = (JSONObject) customZoneData.get("position");
            long currentX = (long) boundaries.get("x");
            boundaries.put("x", currentX + position);
            customZoneData.putAll(zoneData);
        } catch (Exception e) {
            log.error("e: ", e);
        }
        return customZoneData;
    }

    public static JSONObject updatePositionInModule(JSONObject customzone, Map<String, String> zoneData) {
        JSONObject customZoneData = null;
        try {
            customZoneData = customzone;
            customZoneData.putAll(zoneData);
        } catch (Exception e) {
            log.error("e: ", e);
        }
        return customZoneData;
    }

    public static JSONObject updatePositionInCustomZone(String filePath, Map<String, String> zoneData) {
        JSONParser jsonParser = new JSONParser();
        JSONObject customZoneData = null;

        try (FileReader readerRoom = new FileReader(filePath)) {
            customZoneData = (JSONObject) jsonParser.parse(readerRoom);
            System.out.println(customZoneData);
            for (Map.Entry<String, String> entry : zoneData.entrySet()) {
                String key = entry.getKey().trim();
                String value = entry.getValue().trim();

                if (key.equalsIgnoreCase("moduleName")) {
                    customZoneData.put("zoneName", "1_" + value);
                } else {
                    customZoneData.put(key, value);
                }
            }
        } catch (FileNotFoundException e) {
            log.error("CustomZoneFile not found: {}", filePath, e);
        } catch (IOException e) {
            log.error("Error reading file: {}", filePath, e);
        } catch (Exception e) {
            log.error("An unexpected error occurred: ", e);
        }

        return customZoneData;
    }



    public static JSONObject updatePositionInCustomZone(JSONObject customZoneData, Map<String, String> zoneData) {
        for (Map.Entry<String, String> entry : zoneData.entrySet()) {
            if (entry.getKey().equalsIgnoreCase("moduleName")) {
                customZoneData.put("zoneName", "1_" + entry.getValue());
            } else {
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
                if (zoneDataEntry.getKey().equalsIgnoreCase("moduleName")) {
                    currentCustomZoneData.put("zoneName", prevoiusZoneCount + 1 + "_" + moduleName);
                } else {
                    currentCustomZoneData.put(zoneDataEntry.getKey(), zoneDataEntry.getValue());
                }
            }
        } catch (Exception e) {
            log.error("e: ", e);
        }
        return currentCustomZoneData;
    }


    public static double[] getTargetValues(String roomCategory) {
        String wallFilePath = getWallPathBasedOnRoomType(roomCategory);

        JSONParser jsonParser = new JSONParser();
        try {
            FileReader wallFileReader = new FileReader(wallFilePath);
            JSONArray wallDataArray = (JSONArray) jsonParser.parse(wallFileReader);
            JSONObject firstWallObject = (JSONObject) wallDataArray.getFirst();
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
        if (length <= 0) return "";

        StringBuilder stringBuilder = new StringBuilder(length);

        for (int i = 0; i < length; i++) {
            int randomAscii;
            if (ThreadLocalRandom.current().nextBoolean()) {
                randomAscii = ThreadLocalRandom.current().nextInt(65, 91);
            } else {
                randomAscii = ThreadLocalRandom.current().nextInt(97, 123);
            }
            stringBuilder.append((char) randomAscii);
        }

        return stringBuilder.toString();
    }


    public static String convertDateToStringFormat() {
        Date today = new Date();

        SimpleDateFormat dayFormat = new SimpleDateFormat("d");
        SimpleDateFormat monthFormat = new SimpleDateFormat("MM");
        SimpleDateFormat yearFormat = new SimpleDateFormat("yy");

        int day = Integer.parseInt(dayFormat.format(today));
        int month = Integer.parseInt(monthFormat.format(today));
        int year = Integer.parseInt(yearFormat.format(today));

        // Mapping for months
        String[] months = {
                "", "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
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
        return days[day] + months[month] + yearInWords;
    }

    public static String convert(int number) {
        String[] ones = {"", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine", "Ten",
                "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen", "Seventeen", "Eighteen", "Nineteen"};

        String[] tens = {"", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety"};

        if (number == 0) {
            return "Zero";
        }
        String result = "";

        if (number >= 1000) {
            result += ones[number / 1000] + "Thousand";
            number %= 1000;
        }
        if (number >= 100) {
            result += ones[number / 100] + "Hundred";
            number %= 100;
        }
        if (number >= 20) {
            result += tens[number / 10];
            number %= 10;
        }
        if (number > 0) {
            result += ones[number];
        }
        return result.trim();
    }

    public static JSONArray updateWallKey(String roomType) {
        JSONParser jsonParser = new JSONParser();
        String filePath = getWallPathBasedOnRoomType(roomType);
        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);
            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);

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
        String filePath = getWallPathBasedOnRoomType(roomType);
        try {
            JSONArray newWallData = new JSONArray();
            FileReader readerWall = new FileReader(filePath);
            JSONArray wallData = (JSONArray) jsonParser.parse(readerWall);

            wallData.forEach(value -> {
                JSONObject eachWall = (JSONObject) value;
                String uniqueKey = Utilities.generateUniqueKeyAndID();
                eachWall.put("key", uniqueKey);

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

    public static JSONObject updateZoneZValueBasedOnZoneType(JSONArray wallPayload, String roomType) {
        String filePath = getCustomZoneFilePathBasedOnZoneType(roomType);
        JSONParser jsonParser = new JSONParser();
        JSONObject updatedCustomZone = new JSONObject();

        try {
            FileReader readerCustomZone = new FileReader(filePath);
            JSONObject zoneData = (JSONObject) jsonParser.parse(readerCustomZone);

            JSONObject positionBounds = (JSONObject) zoneData.get("position");
            Number currentPositionZ = (Number) positionBounds.get("z");
            positionBounds.put("z", currentPositionZ.doubleValue());

            updatedCustomZone.putAll(zoneData);
            updatedCustomZone.put("position", positionBounds);

        } catch (Exception e) {
            log.info("Error while updating zone Z value: {}", String.valueOf(e));
        }

        return updatedCustomZone;
    }

    public static String getWallPathBasedOnRoomType(String roomType) {
        String filePath;
        filePath = switch (roomType.toLowerCase()) {
            case "livingroom" -> "payloads/walls/livingRoomWall.json";
            case "kitchen" -> "payloads/walls/kitchenWall.json";
            case "bedroom" -> "payloads/walls/bedRoomWall.json";
            case "bathroom" -> "payloads/walls/bathRoomWall.json";
            case "deckokitchen" -> "payloads/walls/DeckoKitchenWall.json";
            case "deckolivingroom" -> "payloads/walls/DeckoLivingRoomWall.json";
            case "deckobedroom" -> "payloads/walls/DeckoBedRoomWall.json";
            case "deckobathroom" -> "payloads/walls/DeckoBathRoomWall.json";
            case "gola" -> "payloads/walls/GolaKitchenWall.json";
            case "gp"   -> "payloads/walls/GPKitchenWall.json";
            default -> throw new IllegalArgumentException("Invalid room type: " + roomType);
        };

        return filePath;
    }

    public static String getRoomPathBasedOnRoomType(String roomType) {

        return switch (roomType.toLowerCase()) {
            case "livingroom" -> "payloads/rooms/livingRoom.json";
            case "kitchen" -> "payloads/rooms/kitchenRoom.json";
            case "bedroom" -> "payloads/rooms/bedRoom.json";
            case "bathroom" -> "payloads/rooms/bathRoom.json";
            case "deckokitchen" -> "payloads/rooms/DeckoKitchenRoom.json";
            case "deckolivingroom" -> "payloads/rooms/DeckoLivingRoom.json";
            case "deckobedroom" -> "payloads/rooms/DeckoBedRoom.json";
            case "deckobathroom" -> "payloads/rooms/DeckoBathRoom.json";
            case "gola" -> "payloads/rooms/GolaKitchenRoom.json";
            case "gp"   -> "payloads/rooms/GPKitchenRoom.json";
            default -> throw new IllegalArgumentException("Invalid room type: " + roomType);
        };
    }

    public static String getCustomZoneFilePathBasedOnZoneType(String roomType) {

        return switch (roomType.toLowerCase()) {
            case "livingroom" -> "payloads/customZones/livingCustomZone.json";
            case "kitchen" -> "payloads/customZones/kitchenCustomZone.json";
            case "bedroom" -> "payloads/customZones/bedRoomCustomZone.json";
            case "bathroom" -> "payloads/customZones/bathRoomCustomZone.json";
            case "deckokitchen" -> "payloads/customZones/DeckoKitchenCustomZone.json";
            case "deckolivingroom" -> "payloads/customZones/DeckoLivingCustomZone.json";
            case "deckobedroom" -> "payloads/customZones/DeckoBedRoomCustomZone.json";
            case "deckobathroom" -> "payloads/customZones/DeckoBathRoomCustomZone.json";
            case "gola" -> "payloads/customZones/GolaKitchenCustomZone.json";
            case "gp"   -> "payloads/customZones/GPKitchenCustomZone.json";
            default -> throw new IllegalArgumentException("Invalid zone type: " + roomType);
        };
    }


    public static void csvToProperties(String csvFilePath, String propertiesFile) throws IOException {
        Properties properties = new Properties();

        try (BufferedReader br = new BufferedReader(new FileReader(csvFilePath));
             FileWriter writer = new FileWriter(propertiesFile)) {

            String line;
            while ((line = br.readLine()) != null) {
                String[] keyValue = line.split(",", 2);

                if (keyValue.length == 2) {
                    String key = keyValue[0].trim();
                    String value = keyValue[1].trim();
                    properties.setProperty(key, value);
                } else {
                    log.error("Invalid line in CSV: {}", line);
                }
            }
            properties.store(writer, "Generated from CSV");
            log.info("Properties file created successfully: {}", propertiesFile);
        }
    }

    public void createCSVReport(String[] headers, String filePath) {
        File file = new File(filePath);

        file.getParentFile().mkdirs();
        if (!Files.exists(Paths.get(filePath))) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
                writer.write(String.join(",", headers));
                writer.newLine();
                log.info("Test report created with headers.");
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public static Map<String, String> extractRoomTypeIdMap(Response response) {
        Map<String, String> roomTypeIdMap = new HashMap<>();

        // Get floors list from JSON path
        List<Map<String, Object>> floors = response.jsonPath().getList("floors");

        if (floors == null || floors.isEmpty()) {
            return roomTypeIdMap;
        }

        for (Map<String, Object> floor : floors) {
            // Get rooms list for each floor
            List<Map<String, Object>> rooms = (List<Map<String, Object>>) floor.get("rooms");
            if (rooms == null) continue;

            for (Map<String, Object> room : rooms) {
                String roomType = room.get("roomType").toString();
                String roomId = room.get("id").toString();
                roomTypeIdMap.put(roomType, roomId);
            }
        }

        return roomTypeIdMap;
    }


    public void appendTestResults(String[] testResults, String filepath) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filepath, true))) {

            writer.write(String.join(",", testResults));
            writer.newLine();

            log.info("Test results added to report for  {}", testResults[1]);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void appendTestResultsWithHeaders(String[] headers, List<String> values, String filePath) {
        try {
            Path path = Paths.get(filePath);
            boolean fileExists = Files.exists(path);

            List<String> lines = fileExists ? Files.readAllLines(path) : new ArrayList<>();
            List<String> existingHeaders = lines.isEmpty() ? new ArrayList<>() : new ArrayList<>(Arrays.asList(lines.getFirst().split(",")));

            if (!fileExists) {
                Files.createFile(path);
                Files.write(path, Collections.singleton(String.join(",", headers)), StandardOpenOption.CREATE);
                existingHeaders = new ArrayList<>(Arrays.asList(headers));
                lines.add(String.join(",", headers));
            }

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
                    lines.add(updatedHeaderLine);
                } else {
                    lines.set(0, updatedHeaderLine);
                }
                Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING);
            }

            Map<String, String> valueMap = new HashMap<>();
            for (int i = 0; i < headers.length; i++) {
                valueMap.put(headers[i], values.size() > i ? values.get(i) : "");
            }

            StringBuilder row = new StringBuilder();
            for (String header : existingHeaders) {
                row.append(valueMap.getOrDefault(header, "")).append(",");
            }
            row.setLength(row.length() - 1);
            Files.write(path, Collections.singleton(row.toString()), StandardOpenOption.APPEND, StandardOpenOption.CREATE);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }


    public void convertCSVToExcel(String csvFile, String excelFile) throws IOException {
        Workbook workbook = new XSSFWorkbook();
        Sheet sheet = workbook.createSheet("Sheet1");

        try (BufferedReader br = new BufferedReader(new FileReader(csvFile))) {
            String line;
            int rowNum = 0;

            while ((line = br.readLine()) != null) {
                String[] values = line.split(",");
                Row row = sheet.createRow(rowNum++);
                for (int i = 0; i < values.length; i++) {
                    Cell cell = row.createCell(i);
                    cell.setCellValue(values[i]);
                }
            }
        }

        try (FileOutputStream fileOut = new FileOutputStream(excelFile)) {
            workbook.write(fileOut);
        } finally {
            workbook.close();
        }
    }

    public static List<Map<String, String>> getCommonShutterMaterial(Response zoneResponse) {
        List<Map<String, String>> shuttersWithAccessories = (List<Map<String, String>>) zoneResponse.jsonPath().getList("data.getZoneData.graphqlModules.shuttersWithAccessories").getFirst();
        List<Map<String, String>> graphqlShutters = zoneResponse.jsonPath().getList("data.getZoneData.graphqlModules.graphqlShutters");

        for (Map<String, String> shuttersWithAccessory : shuttersWithAccessories) {
            if (shuttersWithAccessory.get("shutterType").equalsIgnoreCase("INCT-25mm-v1")) {
                return Collections.emptyList();
            }
        }
        return graphqlShutters;
    }

    public static void updateProperties(String filePath, Map<String, String> propertiesToUpdate) {
        List<String> lines = new ArrayList<>();
        Set<String> updatedKeys = new HashSet<>();
        String defaultSeparator = "="; // fallback

        try {
            Path path = Paths.get(filePath);
            List<String> allLines = Files.readAllLines(path);

            // Detect separator from existing lines
            for (String line : allLines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) continue;
                if (trimmed.contains(",")) {
                    defaultSeparator = ",";
                    break;
                }
                if (trimmed.contains("=")) {
                    defaultSeparator = "=";
                    break;
                }
            }

            // Update logic
            for (String line : allLines) {
                String trimmedLine = line.trim();

                // Preserve comment or empty
                if (trimmedLine.isEmpty() || trimmedLine.startsWith("#")) {
                    lines.add(line);
                    continue;
                }

                boolean updated = false;
                for (Map.Entry<String, String> entry : propertiesToUpdate.entrySet()) {
                    String key = entry.getKey();
                    String value = entry.getValue();

                    // Match key with = or ,
                    if (trimmedLine.matches("^" + Pattern.quote(key) + "\\s*[=,].*")) {
                        String sep = line.contains(",") ? "," : "=";

                        // Preserve comment if exists
                        String comment = "";
                        int commentIndex = line.indexOf("#");
                        if (commentIndex != -1) {
                            comment = " " + line.substring(commentIndex).trim();
                        }

                        lines.add(key + sep + value + comment);
                        updatedKeys.add(key);
                        updated = true;
                        break;
                    }
                }

                if (!updated) {
                    lines.add(line);
                }
            }

            // Add missing keys
            for (Map.Entry<String, String> entry : propertiesToUpdate.entrySet()) {
                String key = entry.getKey();
                if (!updatedKeys.contains(key)) {
                    lines.add(key + defaultSeparator + entry.getValue());
                }
            }

            Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
            log.info("✅ Properties updated: {}", propertiesToUpdate);

        } catch (IOException e) {
            log.error("❌ Failed to update properties: {}", e.getMessage());
        }
    }


    public void renamingLeadReportFile(String filePath, String finalFileName) {
        File oldFile = new File(filePath);
        String parentDir = oldFile.getParent();

        File newFile = new File(parentDir, finalFileName);
        boolean renamed = oldFile.renameTo(newFile);
        if (renamed) {
            log.info("📝 Renamed report to: {}", newFile.getAbsolutePath());
        } else {
            log.warn("⚠️ Failed to rename report file.");
        }
    }


    public static boolean isBeforeToday(String filedDate) {
        try {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy");
            LocalDate fileDateParsed = LocalDate.parse(filedDate, formatter);
            LocalDate today = LocalDate.now();
            return fileDateParsed.isBefore(today) || fileDateParsed.isAfter(today);
        } catch (DateTimeParseException e) {
            System.err.println("Invalid date format: " + filedDate);
            return false;
        }
    }

    public static List<String> parseStringList(String str) {
        str = str.replaceAll("[\\[\\]\\s]", "");
        if (str.isEmpty()) return new ArrayList<>();
        return Arrays.asList(str.split(","));
    }

    public static boolean equalsIgnoreCaseAndSpace(String str1, String str2) {
        if (str1 == null || str2 == null) return false;
        String normalizedStr1 = str1.trim().replaceAll("\\s+", "");
        String normalizedStr2 = str2.trim().replaceAll("\\s+", "");
        return normalizedStr1.equalsIgnoreCase(normalizedStr2);
    }

    // Streamline extraction with helper
    public static String getString(Map<String, Object> map, String key) {
        Object val = map.get(key);
        return val != null ? val.toString() : null;
    }

    public static String cleanString(String input) {
        if (input != null) {
            // Remove leading and trailing quotes
            if (input.startsWith("\"") && input.endsWith("\"")) {
                input = input.substring(1, input.length() - 1);
            }
            // Remove leading and trailing brackets
            if (input.startsWith("[") && input.endsWith("]")) {
                input = input.substring(1, input.length() - 1);
            }
        }
        return input;
    }
    public static void safePut(Map<String, Object> map, String key, List<String> list, int idx) {
        if (list != null && idx < list.size())
            map.put(key, list.get(idx));
    }
    public static List<String> safeParseStringList(Object obj) {
        if (obj == null) return new ArrayList<>();
        return Utilities.parseStringList(obj.toString());
    }
    public static boolean equalsIgnoreCaseOrNull(String input, Object designValue) {
        if (input != null) {
            input = input.trim();
            if (input.isEmpty() || input.equalsIgnoreCase("null")) {
                input = null;
            }
        }
        String designStr = null;
        if (designValue != null) {
            designStr = String.valueOf(designValue).trim();
            if (designStr.isEmpty() || designStr.equalsIgnoreCase("null")) {
                designStr = null;
            }
        }
        if (input == null && designStr == null) return true;
        if (input == null || designStr == null) return false;

        return input.equalsIgnoreCase(designStr);
    }


    public static InputStream getResourceAsStream(String path) {
        // Try classpath resource first (for Spring Boot / JAR)
        InputStream resource = Utilities.class.getClassLoader().getResourceAsStream(path);
        if (resource != null) {
            return resource;
        }

        // Fallback for local IntelliJ run
        try {
            if (Files.exists(Paths.get(path))) {
                return new FileInputStream(path);
            }
        } catch (Exception e) {
            System.out.println("⚠️ Unable to load resource: " + path);
        }

        return null;
    }

    public static File getResourceAsFile(String path) throws IOException {
        InputStream is = getResourceAsStream(path);
        if (is == null) {
            throw new FileNotFoundException("Resource not found: " + path);
        }

        File tempFile = File.createTempFile("config-", ".tmp");
        tempFile.deleteOnExit();

        try (OutputStream out = new FileOutputStream(tempFile)) {
            is.transferTo(out);
        }
        return tempFile;
    }

    public static void addToTestDataFromProperties(String fileName, Map<String, Object> testData) {
        Properties prop = new Properties();
        try (InputStream inputStream = Utilities.getResourceAsStream(fileName)) {
            if (inputStream != null) {
                prop.load(inputStream);
                for (String name : prop.stringPropertyNames()) {
                    testData.put(name, prop.getProperty(name));
                }
            } else {
                log.warn("⚠️ File not found in classpath or local: {}", fileName);
            }
        } catch (IOException e) {
            log.error("Failed to read {}: {}", fileName, e.getMessage(), e);
        }
    }

    public static void addToTestDataFromYml(String fileName, Map<String, Object> testData) {
        Yaml yaml = new Yaml();
        try (InputStream inputStream = Utilities.getResourceAsStream(fileName)) {
            if (inputStream != null) {
                Map<String, Object> yamlData = yaml.load(inputStream);
                if (yamlData != null) {
                    testData.putAll(yamlData);
                }
            } else {
                log.warn("⚠️ YAML not found: {}", fileName);
            }
        } catch (IOException e) {
            log.error("Failed to read {}: {}", fileName, e.getMessage(), e);
        }
    }


}
