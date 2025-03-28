package services;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static utils.PropertiesReader.*;
import static utils.PropertiesReader.projectID;

public class UrlService {
    protected final static Logger logger = LoggerFactory.getLogger(UrlService.class);

    public String getUrlSpaceCraft() {
        String url = baseURl + "/security/testUrl";

        Map<String, String> cookiesMap = new HashMap<>();
        Map<String, String> payload = new HashMap<>();
        payload.put("projectId", projectID);

        Response response = invokePostRequestWithCookies(url, payload, cookiesMap);
        if (response.statusCode() != 200) {
            logger.error("Failed to initialize: {}", response.asString());
            throw new RuntimeException("Failed to initialize: " + response.asString());
        }

        return response.asPrettyString();
    }

    public String getSpaceCraftToken() {
        String url = getUrlSpaceCraft();
        String[] parts = url.split("/");
        return parts[parts.length - 1];
    }
}
