package utils;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.json.simple.JSONObject;
import org.json.simple.parser.JSONParser;
import org.json.simple.parser.ParseException;

import java.io.*;
import java.util.Map;

public class UpdateJsons {
    private static final ObjectMapper objectMapper = new ObjectMapper();

    public void updatePayloadFromMap(Map<String, String> map, String filename) {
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
    public String updatePayloadFromMap(String filePath, Map<String, Object> updatedData)  {
        JsonNode rootNode;
        try {
            rootNode = objectMapper.readTree(new File(filePath));
            updateNode((ObjectNode) rootNode, updatedData);
            return objectMapper.writeValueAsString(rootNode);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    private static void updateNode(ObjectNode node, Map<String, Object> updates) {
        for (Map.Entry<String, Object> entry : updates.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            if (value instanceof Map) {
                if (node.has(key) && node.get(key).isObject()) {
                    updateNode((ObjectNode) node.get(key), (Map<String, Object>) value);
                } else {
                    node.set(key, objectMapper.valueToTree(value));
                }
            } else if (value instanceof Iterable) {
                node.set(key, objectMapper.valueToTree(value));
            } else {
                node.putPOJO(key, value);
            }
        }
    }
}
