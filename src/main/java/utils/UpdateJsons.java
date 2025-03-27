package utils;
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
    public void updatePayload(Map<String, String> map, String filename) {
        JSONObject jsonObject = readJsonFile(filename);
        jsonObject.putAll(map);  // Put all entries in the JSON object.
        writeJsonFile(filename, jsonObject);  // Write the updated JSON back to the file.
    }

    /**
     * Reads a JSON file from the given filepath and returns it as a JSONObject.
     *
     * @param filepath The path to the JSON file.
     * @return The JSON content as a JSONObject.
     * @throws RuntimeException If there is an error reading or parsing the file.
     */
    public  JSONObject readJsonFile(String filepath) {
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
    public void writeJsonFile(String filepath, JSONObject jsonObject) {
        try (FileOutputStream outputStream = new FileOutputStream(filepath)) {
            byte[] strToBytes = jsonObject.toJSONString().getBytes();
            outputStream.write(strToBytes);  // Write the JSON object as bytes to the file.
        } catch (Exception e) {
            throw new RuntimeException("Error writing JSON to file: " + filepath, e);
        }
    }
}
