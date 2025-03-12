package services;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.testng.annotations.Test;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

 class SaveLeadApiTest {

    @Test
    public void testSaveLeadApi() {
        // Base URL
        RestAssured.baseURI = "https://rosters-preprod-new.homelane.com";

        // Store authorization token in a variable for readability
        String authToken = "Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzQyMTA5NTU0LCJpYXQiOjE3NDE2Nzc1NTQsImp0aSI6IjY1NDliZjJiMDczZTQ2NjRiZGEyMTEzYTkxN2JjYTRkIiwiaWQiOjE5MzY2MDMsImdyb3VwcyI6W119.83R9VFHaiS63AQ3e4vlfhi1YPDrjKMFfjMf8lLGoClc";

        // Create a map for form parameters
        Map<String, Object> formParams = new HashMap<>();
        formParams.put("from_name", "customer-details-form");
        formParams.put("name", "ww");
        formParams.put("email", "1234580171@yopmail.com");
        formParams.put("mobile", "1234580171");
        formParams.put("city", "1");
        formParams.put("primary_language", "English");
        formParams.put("secondary_language", "Hindi");
        formParams.put("whatsapp_opt_in", "0");
        formParams.put("channel_partner_id", "");
        formParams.put("is_showroom_order", "0");
        formParams.put("lead_type", "Walk-in");
        formParams.put("latitude", "12.9063433");
        formParams.put("longitude", "77.5856825");
        formParams.put("property_city", "Bengaluru");
        formParams.put("country", "India");
        formParams.put("searched_address", "J. P. Nagar, Bengaluru, Karnataka 560078, India");
        formParams.put("property_name", "J. P. Nagar");
        formParams.put("map_url", "https://maps.google.com/?q=J.+P.+Nagar,+Bengaluru,+Karnataka+560078,+India&ftid=0x3bae150d7349a72b:0xf3d03ea1e1dd3d46");
        formParams.put("lead_id", "");
        formParams.put("placeId", "ChIJK6dJcw0VrjsRRj3d4aE-0PM");
        formParams.put("locality", "");
        formParams.put("state", "KA");
        formParams.put("pincode", "560078");
        formParams.put("postal_code", "560067");
        formParams.put("property_type", "Apartment");
        formParams.put("property_conf", "1 BHK");
        formParams.put("possession_month", "2025-03-12");
        formParams.put("property_status", "New");
        formParams.put("iron_man_id", "948645");
        formParams.put("email_id", "1234580171@yopmail.com");

        // Create a map for headers
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "application/json, text/plain, */*");
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", authToken);
        headers.put("origin", "https://rosters-preprod-new.homelane.com");
        headers.put("priority", "u=1, i");
        headers.put("referer", "https://rosters-preprod-new.homelane.com/v2/lead_create");
        headers.put("sec-ch-ua", "\"Chromium\";v=\"134\", \"Not:A-Brand\";v=\"24\", \"Google Chrome\";v=\"134\"");
        headers.put("sec-ch-ua-mobile", "?0");
        headers.put("sec-ch-ua-platform", "\"Windows\"");
        headers.put("sec-fetch-dest", "empty");
        headers.put("sec-fetch-mode", "cors");
        headers.put("sec-fetch-site", "same-origin");
        headers.put("user-agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/134.0.0.0 Safari/537.36");

        // Perform the POST request with headers and form parameters
        Response response = given()
                .headers(headers)
                .formParams(formParams)
                .when()
                .post("/apis/leads/save_lead_new");

        // Print response details
        System.out.println("Response Status Code: " + response.getStatusCode());
        System.out.println("Response Body: " + response.getBody().asString());

        // Add assertions to validate the response
        response.then().statusCode(200); // Assuming 200 is the expected success code
    }
}