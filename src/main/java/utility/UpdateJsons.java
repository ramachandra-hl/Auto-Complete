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

/**
 * Utility class to update JSON files with new data. This class provides methods for
 * modifying JSON payloads by adding or updating values in the JSON object or array.
 */
public class UpdateJsons {

    /**
     * Updates the JSON payload with key-value pairs from the provided map and writes it back to the file.
     *
     * @param map The map containing key-value pairs to be added/updated in the JSON.
     * @param filename The name of the JSON file to be updated.
     */
    public static void updatePayload(Map<String, String> map, String filename) {
        JSONObject jsonObject = readJsonFile(filename);
        map.forEach(jsonObject::put);  // Put all entries in the JSON object.
        writeJsonFile(filename, jsonObject);  // Write the updated JSON back to the file.
    }

    /**
     * Updates the JSON payload with key-object pairs from the provided map and writes it back to the file.
     *
     * @param map The map containing key-object pairs to be added/updated in the JSON.
     * @param filename The name of the JSON file to be updated.
     */
    public static void updatePayloadWithObject(Map<String, Object> map, String filename) {
        JSONObject jsonObject = readJsonFile(filename);
        map.forEach(jsonObject::put);  // Put all object entries in the JSON object.
        writeJsonFile(filename, jsonObject);  // Write the updated JSON back to the file.
    }

    /**
     * Updates a nested JSON object inside the main JSON file with key-object pairs from the provided map.
     *
     * @param map The map containing key-object pairs to be added/updated in the nested JSON object.
     * @param filename The name of the JSON file containing the nested object.
     * @param nestedObjectName The name of the nested object to be updated.
     * @throws IOException If there is an error reading or writing the JSON file.
     * @throws ParseException If there is an error parsing the JSON content.
     */
    public static void updatePayload(Map<String, Object> map, String filename, String nestedObjectName) throws IOException, ParseException {
        JSONObject jsonObject = readJsonFile(filename);
        JSONObject nestedObject = (JSONObject) jsonObject.get(nestedObjectName);

        // Check if the nested object exists, then update it.
        if (nestedObject != null) {
            map.forEach(nestedObject::put);  // Put entries into the nested object.
            writeJsonFile(filename, jsonObject);  // Write the updated JSON back to the file.
        } else {
            throw new IllegalArgumentException("Nested object '" + nestedObjectName + "' not found.");
        }
    }

    /**
     * Updates the first element of a JSON array with new entries from the provided map.
     *
     * @param map The map containing key-object pairs to be added/updated in the first element of the array.
     * @param filename The name of the JSON file containing the array.
     * @param nestedObjectName The name of the array to be updated.
     * @throws IOException If there is an error reading or writing the JSON file.
     * @throws ParseException If there is an error parsing the JSON content.
     */
    public static void updateJsonIfContainsArray(Map<String, Object> map, String filename, String nestedObjectName) throws IOException, ParseException {
        JSONObject jsonObject = readJsonFile(filename);
        JSONArray array = (JSONArray) jsonObject.get(nestedObjectName);

        // Check if the array exists and is not empty, then update the first element.
        if (array != null && !array.isEmpty()) {
            JSONObject firstElement = (JSONObject) array.get(0);  // Get the first element of the array.
            map.forEach(firstElement::put);  // Update the first element.
            writeJsonFile(filename, jsonObject);  // Write the updated JSON back to the file.
        } else {
            throw new IllegalArgumentException("Array '" + nestedObjectName + "' not found or is empty.");
        }
    }

    /**
     * Reads a JSON file from the given filepath and returns it as a JSONObject.
     *
     * @param filepath The path to the JSON file.
     * @return The JSON content as a JSONObject.
     * @throws RuntimeException If there is an error reading or parsing the file.
     */
    public static JSONObject readJsonFile(String filepath) {
        try (FileReader reader = new FileReader(filepath)) {
            JSONParser jsonParser = new JSONParser();
            return (JSONObject) jsonParser.parse(reader);  // Parse and return the JSON content.
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found: " + filepath, e);
        } catch (IOException | ParseException e) {
            throw new RuntimeException("Error reading or parsing file: " + filepath, e);
        }
    }

    /**
     * Writes the given JSONObject to a JSON file at the specified filepath.
     *
     * @param filepath The path to the JSON file.
     * @param jsonObject The JSONObject to be written to the file.
     * @throws RuntimeException If there is an error writing to the file.
     */
    public static void writeJsonFile(String filepath, JSONObject jsonObject) {
        try (FileOutputStream outputStream = new FileOutputStream(filepath)) {
            byte[] strToBytes = jsonObject.toJSONString().getBytes();
            outputStream.write(strToBytes);  // Write the JSON object as bytes to the file.
        } catch (Exception e) {
            throw new RuntimeException("Error writing JSON to file: " + filepath, e);
        }
    }

    /**
     * Writes the given JSONArray to a JSON file at the specified filepath.
     *
     * @param filepath The path to the JSON file.
     * @param jsonArray The JSONArray to be written to the file.
     * @throws RuntimeException If there is an error writing to the file.
     */
    public static void writeJsonFile(String filepath, JSONArray jsonArray) {
        try (FileOutputStream outputStream = new FileOutputStream(filepath)) {
            byte[] strToBytes = jsonArray.toJSONString().getBytes();
            outputStream.write(strToBytes);  // Write the JSON array as bytes to the file.
        } catch (Exception e) {
            throw new RuntimeException("Error writing JSON to file: " + filepath, e);
        }
    }

    /**
     * Converts the response object to a JSONObject.
     *
     * @param response The Response object to be converted.
     * @return The corresponding JSONObject.
     * @throws Exception If there is an error parsing the response.
     */
    public static JSONObject responseToJSONObject(Response response) throws Exception {
        JSONParser parser = new JSONParser();
        return (JSONObject) parser.parse(response.asString());  // Parse the response body as JSON.
    }
}
