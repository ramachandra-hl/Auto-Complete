package utils;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.FileNotFoundException;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.IOException;
import java.util.Map;

public class UpdateJsons {

    public void updatePayload(Map<String, String> map, String filename) {
        JSONObject jsonObject = readJsonFile(filename);
        jsonObject.putAll(map);
        writeJsonFile(filename, jsonObject);
    }

    public  JSONObject readJsonFile(String filepath) {
        try (FileReader reader = new FileReader(filepath)) {
            JSONParser jsonParser = new JSONParser();
            return (JSONObject) jsonParser.parse(reader);
        } catch (FileNotFoundException e) {
            throw new RuntimeException("File not found: " + filepath, e);
        } catch (IOException | ParseException e) {
            throw new RuntimeException("Error reading or parsing file: " + filepath, e);
        }
    }

    public void writeJsonFile(String filepath, JSONObject jsonObject) {
        try (FileOutputStream outputStream = new FileOutputStream(filepath)) {
            byte[] strToBytes = jsonObject.toJSONString().getBytes();
            outputStream.write(strToBytes);
        } catch (Exception e) {
            throw new RuntimeException("Error writing JSON to file: " + filepath, e);
        }
    }
}
