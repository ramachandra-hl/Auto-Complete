package services;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.HashMap;
import java.util.Map;

import static utility.PropertiesReader.*;
import static utility.PropertiesReader.projectID;

public class UrlService {

    // Logger setup
    protected final static Logger logger = LoggerFactory.getLogger(UrlService.class);

    /**
     * Sends a POST request to the /security/testUrl endpoint and logs the response.
     *
     * @return The response body as a String.
     */
    public String getUrlSpaceCraft() {
        // Build the full URL by concatenating the base URL and endpoint
        String url = baseURl + "/security/testUrl";
        System.out.println(url);

        // Set up the cookies and payload (empty cookies and projectID in the payload)
        Map<String, String> cookiesMap = new HashMap<>();
        Map<String, String> payload = new HashMap<>();
        payload.put("projectId", projectID);

        // Log the payload
        logger.debug("Payload for request: {}", payload);

        // Send the POST request with cookies and the payload
        Response response = invokePostRequestWithCookies(url, payload, cookiesMap);

        // Log the response status and body
        logger.debug("Response status code: {}", response.statusCode());
        logger.debug("Response body: {}", response.asPrettyString());

        // Check if the response status code is 200 (OK), if not throw an exception
        if (response.statusCode() != 200) {
            logger.error("Failed to initialize: {}", response.asString());
            throw new RuntimeException("Failed to initialize: " + response.asString());
        }

        // Log the success message and return the response body as a String
        logger.info("Successfully initialized SpaceCraft with project ID: {}", projectID);
        return response.asPrettyString();
    }

    /**
     * Extracts the SpaceCraft token from the URL response.
     *
     * @return The token extracted from the URL.
     */
    public String getSpaceCraftToken() {
        // Get the URL from the getUrlSpaceCraft() method
        String url = getUrlSpaceCraft();

        // Split the URL by "/" and extract the last part (the token)
        String[] parts = url.split("/");
        String token = parts[parts.length - 1];

        // Log the extracted token
        logger.debug("Extracted SpaceCraft token: {}", token);

        // Return the extracted token
        return token;
    }
}
