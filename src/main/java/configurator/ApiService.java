package configurator;

import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import io.restassured.response.Response;
import io.restassured.specification.MultiPartSpecification;
import io.restassured.specification.RequestSpecification;
import org.json.simple.JSONArray;
import org.json.simple.JSONObject;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

public class ApiService {

    public static Response invokePostRequestWithFile(String url, String filePath, Map<String, String> headers) {
        File payload = new File(filePath);

        return given()
                .headers(headers)
                .contentType("application/json")
                .body(payload)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokePostRequest(String url, JSONArray data, Map<String, String> headers) {

        return given()
                .headers(headers)
                .contentType("application/json")
                .body(data)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokePostRequest(String url, JSONObject data) {

        return given()
                .contentType("application/json")
                .body(data)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePostRequest(String url, JSONObject data, Map<String, String> headers) {

        return given()
                .headers(headers)
                .contentType("application/json")
                .body(data)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokePostRequest(String url, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePostRequest(String url, Map<String, Object> formData,
                                             Map<String, String> headerData, Map<String, String> cookeis) {

        return given()
                .headers(headerData)
                .contentType("application/json")
                .cookies(cookeis)
                .body(formData)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePostRequestWithMapOfObjet(String url, Map<String, Object> formData, Map<String, String> headers, Map<String,String> cookies ) {
        return RestAssured.given()
                .headers(headers)
                .cookies(cookies)
                .contentType(ContentType.URLENC)
                .formParams(formData)
                .post(url);
    }

    public static Response invokePostRequestWithMultiPart(String url, Map<Object, Object> formData) {
        RequestSpecification request = given()
                .contentType("multipart/form-data");
        // Add each entry as a separate multiPart field
        for (Map.Entry<Object, Object> entry : formData.entrySet()) {
            request.multiPart((String) entry.getKey(), entry.getValue());
        }
        return request
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }


    public static Response invokePostRequestWithMultiPart(String url, Map<String, Object> formData, Map<String, String> headers,Map<String, String> cookieData) {
        // Create a RestAssured request
        var request = RestAssured.given().headers(headers).cookies(cookieData).contentType(ContentType.MULTIPART);

        // Iterate through the form data map
        for (Map.Entry<String, Object> entry : formData.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();

            // If the value is a File (for file uploads), use multiPart for file
            if (value instanceof File) {
                request.multiPart(key, (File) value);
            } else if (value instanceof String) {
                // If the value is a String, use multiPart for regular form fields
                request.multiPart(key, (String) value);
            } else if (value instanceof Integer) {
                // If the value is an Integer, convert to String and use multiPart
                request.multiPart(key, value.toString());
            } else {
                // If it's some other type, just convert it to a String and send it
                request.multiPart(key, value.toString());
            }
        }

        // Send the POST request and return the response
        return request.post(url);
    }
    public static Response invokePostRequest(String url, String payload) {
        return given()
                .contentType("application/json")
                .body(payload)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePostRequest(String url, String payload, Map<String, String> token) {
        return given()
                .headers(token)
                .contentType("application/json")
                .body(payload)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokePostRequestWithForm(String url, Map<String, String> payload, Map<String, String> token) {
        return given()
                .headers(token)
                .contentType("application/json")
                .formParams(payload)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }
  public static   Response invokePostRequestFormDataAsUrlencoded(String url, Map<String, Object> formData) {
        // Create a POST request with URL-encoded form data and return the response
        return given()
                .contentType("application/x-www-form-urlencoded")
                .formParams(formData) // Directly add form parameters
                .post(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokePutRequest(String url, Map<String, String> headers) {
        return given()
                .headers(headers)
                .when()
                .put(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePutRequest(String url,JSONObject payload, Map<String, String> headers) {
        return given()
                .headers(headers)
                .body(payload)
                .when()
                .put(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePutRequest(String url, String jsonPayload, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .body(jsonPayload)
                .when()
                .put(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokePutRequest(String url, File jsonPayload, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .body(jsonPayload)
                .when()
                .put(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokePatchRequest(String url, String jsonPayload, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .body(jsonPayload)
                .when()
                .patch(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokeDeleteRequest(String url,  Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .when()
                .delete(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokeDeleteRequest(String url, String jsonPayload, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .body(jsonPayload)
                .when()
                .delete(url)
                .then()
                .extract()
                .response();
    }
    public static Response invokeDeleteRequest(String url, JSONArray jsonPayload, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .body(jsonPayload)
                .when()
                .delete(url)
                .then()
                .extract()
                .response();
    }


    public static  Response invokeGetRequest(String url) {
        return given()
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }

    public static  Response invokeGetRequest(String url, Map<String, String> headers) {
        return given()
                .headers(headers)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokeGetRequestWithHeaders(String url, Map<String, String> headers) {
        return given()
                .headers(headers)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }

    public static  Response invokeGetRequestWithCookies(String url, Map<String, String> headers, Map<String, String> cookies) {
        return given()
                .headers(headers)
                .cookies(cookies)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokeGetRequestWithQueryParams(String url,Map<String, String> payLoad, Map<String, String> headers, Map<String, String> cookies) {
        return given()
                .headers(headers)
                .cookies(cookies)
                .contentType("application/json")
                .queryParams(payLoad)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }


    public static  Response invokeGetRequestWithHeadersAndQueryParams(String url, Map<String, String> headers, Map<String, String> queryParams) {
        return given()
                .headers(headers)
                .queryParams(queryParams)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }

    public static  Response invokePostGraphqlQuery(String url, String query) {
        return given()
                .contentType("application/json")
                .body(query)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    protected Map<String, String> addingHeader(String token) {
        HashMap<String, String> headerData = new HashMap<String, String>();
        headerData.put("Authorization", token);
        return headerData;
    }

    public static Response invokePostRequestWithCookies(String url,Map<String, String> payLoad, Map<String, String> cookies) {

        return given()
                .cookies(cookies)
                .contentType("application/json")
                .body(payLoad)
                .when()
                .post(url)
                .then()
                .extract()
                .response();
    }

    public static Response invokeGetRequestWithQueryParams(String url,Map<String, String> payLoad, Map<String, String> headers) {
        return given()
                .headers(headers)
                .contentType("application/json")
                .queryParams(payLoad)
                .when()
                .get(url)
                .then()
                .extract()
                .response();
    }
}

