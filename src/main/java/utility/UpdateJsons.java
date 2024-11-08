package utility;

import io.restassured.response.Response;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

public class UpdateJsons {
        public static void updatePayload(Map<String, String> map, String filename)  {
            JSONObject jsonObject = readJsonFile(filename);
            map.forEach(jsonObject::put);
            writeJsonFile(filename, jsonObject);
        }
    public static void updatePayloadWithObject(Map<String, Object> map, String filename)  {
        JSONObject jsonObject = readJsonFile(filename);
        map.forEach(jsonObject::put);
        writeJsonFile(filename, jsonObject);
    }

        public static void updatePayload(Map<String, Object> map, String filename, String nestedObjectName) throws IOException, ParseException {
            JSONObject jsonObject = readJsonFile(filename);
            JSONObject nestedObject = (JSONObject) jsonObject.get(nestedObjectName);
            if (nestedObject != null) {
                map.forEach(nestedObject::put);
                writeJsonFile(filename, jsonObject);
            } else {
                throw new IllegalArgumentException("Nested object '" + nestedObjectName + "' not found.");
            }
        }

        // Updates the first element of a JSON array with new entries from the provided map

        public static void updateJsonIfContainsArray(Map<String, Object> map, String filename, String nestedObjectName) throws IOException, ParseException {
            JSONObject jsonObject = readJsonFile(filename);
            JSONArray array = (JSONArray) jsonObject.get(nestedObjectName);
            if (array != null && !array.isEmpty()) {
                JSONObject firstElement = (JSONObject) array.get(0);
                map.forEach(firstElement::put);
                writeJsonFile(filename, jsonObject);
            } else {
                throw new IllegalArgumentException("Array '" + nestedObjectName + "' not found or is empty.");
            }
        }

        // Reads a JSON file and returns it as a JSONObject
        public static JSONObject readJsonFile(String filepath)  {
            try (FileReader reader = new FileReader(filepath)) {
                JSONParser jsonParser = new JSONParser();
                return (JSONObject) jsonParser.parse(reader);
            }catch (FileNotFoundException e) {
                throw new RuntimeException(e);
            } catch (IOException e) {
                throw new RuntimeException(e);
            } catch (ParseException e) {
                throw new RuntimeException(e);
            }

        }

        // Writes a JSONObject to a JSON file
        public static void writeJsonFile(String filepath, JSONObject jsonObject)  {
            try (FileOutputStream outputStream = new FileOutputStream(filepath)) {
                byte[] strToBytes = jsonObject.toJSONString().getBytes();
                outputStream.write(strToBytes);
            }catch (Exception e){
                System.out.println(e);
            }
        }
    public static void writeJsonFile(String filepath, JSONArray jsonArray)  {
        try (FileOutputStream outputStream = new FileOutputStream(filepath)) {
            byte[] strToBytes = jsonArray.toJSONString().getBytes();
            outputStream.write(strToBytes);
        }catch (Exception e){
            System.out.println(e);
        }
    }

        public static JSONObject responseToJSONObject(Response response) throws Exception {
            JSONParser parser = new JSONParser();
            return (JSONObject) parser.parse(response.asString());
        }
}
