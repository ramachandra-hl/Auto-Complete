package test;

import configurator.UIBaseClass;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.Test;
import pageObject.IndexPage;

import java.util.HashMap;
import java.util.Map;

import static utility.PropertiesReader.baseURl;
import static utility.PropertiesReader.cookies;
import static utility.PropertiesReader.projectID;

public class InitializeSpaceCraft extends UIBaseClass {
    private static final Logger logger = LoggerFactory.getLogger(InitializeSpaceCraft.class);

    @Test
    public void intialize() throws InterruptedException {
        String url = getUrlSpaceCraft();
        webDriver.get(url);

        IndexPage indexPage = new IndexPage();
        Thread.sleep(10000);
        indexPage.skipButtonClick();
    }

    public String getUrlSpaceCraft() {
        String url = baseURl + "/security/testUrl";
        Map<String, String> cookiesMap = new HashMap<>();
        Map<String, String> payload = new HashMap<>();

        // Set cookies
        cookiesMap.put("Cookie", cookies);
        logger.debug("Using cookies: {}", cookiesMap);

        // Set payload
        payload.put("projectId", projectID);
        logger.debug("Payload for request: {}", payload);

        // Make the POST request with cookies
        Response response = invokePostRequestWithCookies(url, payload, cookiesMap);

        // Log response status and body
        logger.debug("Response status code: {}", response.statusCode());
        logger.debug("Response body: {}", response.asPrettyString());

        // Check the response status
        if (response.statusCode() != 200) {
            logger.error("Failed to initialize: {}", response.asString());
            throw new RuntimeException("Failed to initialize: " + response.asString());
        }

        logger.info("Successfully initialized SpaceCraft with project ID: {}", projectID);
        return response.asPrettyString();
    }
}
