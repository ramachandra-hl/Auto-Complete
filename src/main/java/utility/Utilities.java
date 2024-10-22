package utility;

import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.File;
import java.io.IOException;
import java.util.Map;
import java.util.UUID;

public class Utilities {

    public static String generateUniqueKeyAndID() {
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

}
