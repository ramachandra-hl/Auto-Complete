package services;

import configurator.BaseClass;
import io.restassured.response.Response;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import utility.PropertiesReader;
import utility.Utilities;

import java.io.File;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static utility.Utilities.generateRandomString;

public class RoasterService extends BaseClass {

    private final static Logger log = LogManager.getLogger(RoasterService.class);
    Response response;
    String baseUrl = "https://rosters-preprod-new.homelane.com";
    Map<String, String> data;
    static String token = generateToken();

    // Returns the common headers to be used for making requests.
    public static Map<String, String> commonHeaders() {
        // Initialize a map to hold the headers.
        Map<String, String> headers = new HashMap<>();

        // Set common request headers.
        headers.put("accept", "application/json, text/plain, */*");
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", "Bearer " + token);
        headers.put("source", "spaceCraft");
        // Return the constructed headers.
        return headers;
    }

    // This method creates a new lead by calling several helper methods.
    public Map<String, String> doCreateProLead(String email, String installationCity) throws InterruptedException {
        // Initialize a map to store user data.
        Map<String, String> userData = new HashMap<>();

        // Generate customer details and store them in a map.
        Map<String, String> custmDetails = leadGen(email);

        // Extract userId from customer details.
        String userId = custmDetails.get("userId");
        String userData1 =  getUserData(userId);
        System.out.println(userData1);
        System.out.println("kk");
//        System.out.println(userData1.get("lastMeetingInfo"));

        System.out.println("keerthi");
        // Update the user's address based on userId.
        updateAdress(userId);
        updateStakeholders(userData1, custmDetails.get("userId"));
        // Generate project details and store them in the userData map.
        Map<String, String> projectDetails = updateCustmDetails(userId, email, installationCity);

        // Populate userData with project and customer details.
        userData.put("projectId", projectDetails.get("project_id"));
        userData.put("floorId", projectDetails.get("floor_id"));
        userData.put("userId", userId);
        userData.put("customerId", custmDetails.get("customerId"));
        userData.put("email", email);

        // Print the collected user data for debugging.
        System.out.println(userData);

        // Return the user data.
        return userData;
    }

    // This method generates customer details and manages the lead creation process.
    private Map<String, String> leadGen(String email) throws InterruptedException {
        // Save the initial lead data and retrieve the SFLeadId.
        Map<String, String> custmDetails = setCustomerAndPropertyDetails(email);
        String id = custmDetails.get("SFLeadId");

        // Simulate a delay to ensure data is processed.
        Thread.sleep(5000);

        // Save additional lead property data and retrieve the userId.
        String userId = setRequrements(id);
        custmDetails.put("userId", userId);

        // Simulate further delays for additional lead processing.
        Thread.sleep(5000);

        // Complete other lead steps.
        setTimelineDetails(id);
        Thread.sleep(5000);
        setAppointmentDetails(id);

        // Return the final customer details.
        return custmDetails;
    }

    // This method saves the first set of lead details (e.g., customer details form).
    public Map<String, String> setCustomerAndPropertyDetails(String email) {
        log.log(Level.INFO, "Submitting customer-details-form");

        // Set up the request body for the customer details form.
        Map<String, Object> body = new HashMap<>();
        body.put("from_name", "customer-details-form");
        body.put("name", "HLQA"+generateRandomString(5));
        body.put("email", email);
        body.put("mobile", Utilities.getValidPhoneNumber());
        body.put("city", testData.get("city"));
        body.put("primary_language", "English");
        body.put("secondary_language", "Hindi");
        body.put("whatsapp_opt_in", "0");
        body.put("channel_partner_id", testData.get("channel_partner_id"));
        body.put("is_showroom_order", "0");
        body.put("lead_type", "Walk-in");
        body.put("latitude", testData.get("latitude"));
        body.put("longitude", testData.get("longitude"));
        body.put("property_city", testData.get("property_city"));
        body.put("country", testData.get("country"));
        body.put("searched_address", testData.get("searched_address"));
        body.put("property_name", testData.get("property_name"));
        body.put("map_url", testData.get("map_url"));
        body.put("lead_id", testData.get("lead_id"));
        body.put("placeId", testData.get("placeId"));
        body.put("locality", testData.get("locality"));
        body.put("state", testData.get("state"));
        body.put("postal_code", testData.get("postal_code"));
        body.put("property_type", testData.get("property_type"));
        body.put("property_conf", testData.get("property_conf"));
        body.put("possession_month", Utilities.getTomorrowDate());
        body.put("property_status", testData.get("property_status"));
        body.put("iron_man_id", testData.get("iron_man_id"));
        body.put("email_id", email);

        // Print the headers being sent with the request for debugging.
        System.out.println(commonHeaders());

        // Invoke the POST request to save the lead and check the response.
        Response res = invokePostRequestWithMapOfObjet(baseUrl + "/apis/leads/save_lead_new", body, commonHeaders());
        System.out.println(res.asPrettyString());

        // Assert that the response status is 200 (OK).
        Assert.assertEquals(200, res.getStatusCode());

        // Extract the SFLeadId and customerId from the response and return as a map.
        Map<String, String> custmDetails = new HashMap<>();
        String SFLeadId = res.jsonPath().getString("data.sf_lead_id");
        String customerId = res.jsonPath().getString("data.customer_id");
        System.out.println(SFLeadId);
        System.out.println(customerId);
        custmDetails.put("SFLeadId", SFLeadId);
        custmDetails.put("customerId", customerId);

        // Return the customer details.
        return custmDetails;
    }

    // This method saves the property details for a lead.
    public String setRequrements(String SFLeadId) {
        log.log(Level.INFO, "Submitting property-details-form");

        // Set up the request body for the property details form.
        Map<String, Object> body = new HashMap<>();
        body.put("from_name", "requirements-form");
        body.put("lead_id", SFLeadId);
        body.put("kitchen", "Yes");
        body.put("wardrobes", "0");
        body.put("modular_storage", "No");
        body.put("lose_furniture", "No");
        body.put("hds", "0");
        body.put("budget_range", "1.5L - 4L");
        body.put("postal_code", "111111");

        // Print the body content for debugging.
        System.out.println(body);

        // Send the POST request to save the property details.
        Response res = invokePostRequestWithMapOfObjet(baseUrl + "/apis/leads/save_lead_new", body, commonHeaders());
        System.out.println(res.asPrettyString());

        // Assert that the response status is 200 (OK).
        Assert.assertEquals(200, res.getStatusCode());

        // Extract the userId from the response and return it.
        String user_id = res.jsonPath().get("data.user_id");
        System.out.println(user_id);
        return user_id;
    }

    // This method saves the timeline details for a lead.
    public void setTimelineDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting timelines-form");

        // Set up the request body for the timelines form.
        Map<String, Object> formData = new HashMap<>();
        formData.put("from_name", "timelines-form");
        formData.put("lead_id", SFLeadId);
        formData.put("move_in_date", Utilities.getDateTwoMonthsInTheFuture());

        // Print the form data for debugging.
        System.out.println(formData);

        // Send the POST request to save the timeline details.
        response = invokePostRequestWithMapOfObjet(baseUrl + "/apis/leads/save_lead_new", formData, commonHeaders());
        log.log(Level.DEBUG, response.body().asString());

        Assert.assertEquals(200, response.statusCode());
    }

    // This method saves the appointment details for a lead.
    public void setAppointmentDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting appointment-form");

        // Set up the request body for the appointment form.
        Map<String, Object> formData = new HashMap<>();
        formData.put("from_name", "appointments-form");
        formData.put("appointment_venue", testData.get("appointment_venue"));
        formData.put("lead_id", SFLeadId);
        formData.put("appointment_type", "Virtual Meeting");
        formData.put("appointment_date_and_time", Utilities.getTomorrowDate());

        // Send the POST request to save the appointment details.
        response = invokePostRequestWithMapOfObjet(baseUrl + "/apis/leads/save_lead_new", formData, commonHeaders());
        log.log(Level.DEBUG, response.body().asString());

        // Assert that the response status is 200 (OK).
        Assert.assertEquals(200, response.statusCode());
    }

    public void updateStakeholders(String userId, String customerId){

        String payload = "{\n" +
                "    \"users\": [\n" +
                "        {\n" +
                "            \"id\": \""+userId+"\",\n" +
                "            \"roleName\": \"dp\",\n" +
                "            \"is_curated\": \"No\",\n" +
                "            \"isNewDp\": false,\n" +
                "            \"reason\": \"No Matching DPs available\"\n" +
                "    }],\n" +
                "    \"customerID\": \""+customerId+"\",\n" +
                "    \"loggedInUserID\": \""+testData.get("logged_in_user_id")+"\"\n" +
                "}";
        System.out.println(payload);
           response = invokePostRequest(baseUrl+"/apis/user_hierarchy/update_stakeholders", payload,commonHeaders());
        System.out.println(response.asPrettyString());
           Assert.assertEquals(200, response.getStatusCode());
    }

public String getCustomerDetails(String customerID){
    String url = "https://rosters-preprod-new.homelane.com/apis/Customer_detail_v2/get_customer_details";

    // Define the query parameters (cust_id)
    Map<String, String> payLoad = new HashMap<>();
    payLoad.put("cust_id", customerID);

     response = invokeGetRequestWithQueryParams(url, payLoad, commonHeaders());
    Assert.assertEquals(200,response.getStatusCode());
    System.out.println(response.asPrettyString());
  String id = response.jsonPath().getString("data.lastMeetingInfo.lastMeetingInfo[0].created_by");
    System.out.println(id);
    System.out.println("llllllllllll");
  return id;
}

    public void assignNearst_Pv_City(String cityName) {

        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("lat_lng", "12.9715987,77.5945627");
        response = invokeGetRequestWithQueryParams(baseUrl + "/apis/user/assign_nearest_pv_city/", payLoad, commonHeaders());
        System.out.println(response.asPrettyString());
        Assert.assertEquals(200, response.getStatusCode());
        System.out.println(response.jsonPath().getString("data.nearest_city_id"));
        System.out.println(response.jsonPath().getString("data.nearest_city_name"));

    }

    public void getShowRoomList(String city, String userId) {
        String url = "https://rosters-preprod-new.homelane.com/apis/Customer_detail_v2/getShowroomsList/";
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("city_name", city);
        payLoad.put("user_id", userId);

        Response res = invokeGetRequestWithQueryParams(url, payLoad, commonHeaders());
        System.out.println(res.asPrettyString());
        Assert.assertEquals(200, res.getStatusCode());

    }

    public void updateAdress(String userId) {
        log.log(Level.INFO, "Executing updateAdress Method");

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("userID", userId);
        dataMap.put("logged_in_user_id", testData.get("logged_in_user_id"));
        dataMap.put("customer_address", testData.get("customer_address"));
        dataMap.put("google_address", testData.get("google_address"));
        dataMap.put("latitude", testData.get("latitude"));
        dataMap.put("longitude", testData.get("longitude"));
        dataMap.put("address", testData.get("address"));
        dataMap.put("name", testData.get("name"));
        dataMap.put("project_unique_id", "ChIJbU60yXAWrjsR4E9-UejD3_g");
        dataMap.put("location_type", "Site Visit");
        dataMap.put("city_id", testData.get("city_id"));
        dataMap.put("ins_city_id", testData.get("ins_city_id"));
        dataMap.put("ins_city", testData.get("ins_city"));
        dataMap.put("user_ins_city", testData.get("user_ins_city"));
        dataMap.put("pincode2", testData.get("pincode2"));
        dataMap.put("insShowroom", testData.get("appointment_venue"));
        dataMap.put("project_name", testData.get("project_name"));
        dataMap.put("flat_house_no", 11);
        dataMap.put("property_type", "Apartment");


        response = invokePostRequestWithMapOfObjet(baseUrl + "/welcome/updateAddressToZohoAndLocalDB", dataMap, commonHeaders());
        log.log(Level.INFO, response.body().asString());
        System.out.println(dataMap);
        Assert.assertEquals(200, response.statusCode());
        log.log(Level.INFO, "Address Updated Sucessfully");
    }

    public Map<String, String> updateCustmDetails(String userId, String email, String installationCity) {

        Map<String, String> result = new HashMap<>();
        // Construct the request body dynamically using the userId and email parameters
        String requestBody = "{\"user_id\":\"" + userId + "\"," + "\"email\":\"" + email + "\"," + "\"dp_email\":\"" + testData.get("dp_email") + "\"," + "\"property_type\":\"Apartment\"," + "\"property_config\":\"1 BHK\"," + "\"built_up\":\"999\"," + "\"move_in_date\":\"2024-11-12T18:30:00.000Z\"," + "\"city\":\"" + installationCity + "\"," + "\"address\":\"273831111, 11\"," + "\"checkInFlag\":false," + "\"isPro\":\"1\"," + "\"autoCreateProject\":false," + "\"possession\":1}";
        System.out.println(requestBody);
        // Call the API method
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "application/json, text/plain, */*");
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", "Bearer " + token);
          headers.put("cookie", "traffic_source=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null|landingpage=website-preprod.homelane.com/sc-quotes/f4f1cdc0-fd30-46e9-9489-ea3a57e23d67; first_interaction=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null; session_date=28/10/2024; _vwo_uuid=D1A268D4533A6473771A699F20BA9B8BD; _vwo_ds=3%241730118359%3A29.97085574%3A%3A; _vis_opt_s=1%7C; _gcl_au=1.1.1686710418.1730118360; _tgpc=3a42702c-7149-577f-aaeb-30f67eb88b61; _tglksd=eyJzIjoiY2QxZTBlY2EtZmRkNS01ZjU0LWFkOWUtYzRjY2RjYjM4MTg2Iiwic3QiOjE3MzAxMTgzNjAzMjIsInNvZCI6InNwYWNlY3JhZnQtZGV2LTQuaG9tZWxhbmUuY29tIiwic29kdCI6MTczMDExODM2MDMyMiwic29kcyI6ImMiLCJzb2RzdCI6MTczMDExODM2NjAxNn0=; _uetvid=cae339e0952711efb3152f107db8041e; _ga_G0HBTJ9HSK=GS1.2.1730118362.1.1.1730118366.56.0.0; cto_bundle=hiXJV18lMkJsWk9yWThCRmJNZHhaWW5PJTJGUmxkZWE1ZGFYMjBXOVZXWnJObFVGWCUyQlltc0JreGdvMHFHcXZkZzdodzFjWXZqalRWSWtIVGE0eWo1Z2lkQmElMkI5OTFLN2RmM3NzcnZoWFFnbVZvJTJGcEI0eWdDWEQ4VEEwYm00T2I1M2tsUVg1eUY3b0UxdE1qRzdsYzZpRmE1RFJsbktSZTZRdTRDRWRXTWs3aFlvZGlLRCUyRmIwWGpMd01sQ1IybnJvUkJ4c3NPRUJuMDZWOUx3b2UlMkZ2YkdVSEtTSERVZnclM0QlM0Q; _ga_GPY7DV32LQ=GS1.1.1730118360.1.1.1730118369.51.0.0; _gid=GA1.2.600670166.1731297852; _clck=l6ai1e%7C2%7Cfqs%7C0%7C1750; _clsk=1ytz13t%7C1731316338017%7C1%7C1%7Cn.clarity.ms%2Fcollect; _ga=GA1.1.708559775.1729056170; ci_session=fb5a2bd2c56c9dd544750683519c2d2b60c4cb05; user_name=test_finance%40homelane.com; cookie_pass=3bYwtyoWHcgU7iRIE1Ds%2BXhAAzLVWnbGu7YKRp6BQsk%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIxIiwiNCIsIjgiLCIxMiIsIjMxIiwiNTUiLCI5MyIsIjk1IiwiOTciLCI5OCIsIjEwMCIsIjEwMSIsIjEyMiIsIjEyNCIsIjE2NCIsIjE2OSIsIjE3MCIsIjI4OCIsIjI4OSIsIjI5MCIsIjI5NyIsIjMxNSIsIjEwIiwiMTQyIiwiNTkiLCI2MCIsIjM1IiwiNDAiLCI1MiIsIjYxIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzIiLCI3NCIsIjgzIiwiOTkiLCIxMDYiLCIxMDciLCIxMDgiLCIxMDkiLCIxMTAiLCIxMTEiLCIxMTIiLCIxMjEiLCIxMjMiLCIxMjUiLCIxMjYiLCIxMjciLCIxMjgiLCIxNDAiLCIxNDMiLCIxNTciLCIxNTgiLCIxNTkiLCIxNjAiLCIxOTAiLCIyMDciLCIyMTEiLCIyMTgiLCIyMTkiLCIyMjAiLCIyMzEiLCIyMzIiLCIyMzMiLCIyMzQiLCIyMzUiLCIyMzgiLCIzMDEiLCIzMDUiLCI0MSIsIjQyIiwiNDgiLCI5MSIsIjkyIiwiMjg3IiwiMjE3IiwiNzUiLCIyMjYiLCIxNzMiLCIxNzQiLCIxNzciLCIxNzgiLCIxNzkiLCIxODAiLCIxODEiLCIxODIiLCIxODMiLCIxODQiLCIxODUiLCIxODYiLCIxODciLCIxODgiLCIxOTIiLCIxOTQiLCIxOTUiLCIxOTYiLCIxOTciLCIxOTgiLCIyMDAiLCIyMDEiLCIyMDIiLCIyMDMiLCIyMDQiLCIyMDYiLCIyOTEiLCIyOTIiLCIyOTgiLCIzMDAiLCIyOTkiLCIzMjgiLCI0NSIsIjUzIiwiNTQiLCI4MiIsIjI5MyIsIjI5NCIsIjI5NSIsIjI5NiIsIjM0OSIsIjM4NiIsIjM4NCIsIjI2NiIsIjM5MSIsIjE3NiJdLCJyb2xlIjoiZmluYW5jZSIsInVzZXJfbmFtZSI6IkZpbmFuY2UgVGVzdCIsInVzZXJfaWQiOiIxNTU2MDYiLCJ1c2VyX3BpYyI6Imh0dHBzOlwvXC9zMy1hcC1zb3V0aGVhc3QtMS5hbWF6b25hd3MuY29tXC9jYXByaWNvYXN0XC9ob21lbGFuZV91c2VyaW1hZ2VfMTU1NjA2XzE2NTMyOTY1NjAuanBlZyIsIm1vYl9leHAiOjE3MzE0NzI4MTgsImNpdHkiOiIyIiwiZW1haWwiOiJ0ZXN0X2ZpbmFuY2VAaG9tZWxhbmUuY29tIiwiY2l0eV9uYW1lIjoiQ2hlbm5haSIsIm1vYmlsZSI6IjY4NzU4Nzg2ODciLCJvbV9kZWZhdWx0X3RhYiI6ImRpc3BhdGNoIiwiZXhwIjoxNzYyOTIyNDE4fQ.GC3LOuYs3vN1yyMOrXOQN3s6qQcG6pcehZYKCgUTook; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzMxODE4NDE4LCJqdGkiOiIxMjZiZmEyNzJjOTE0ZmQ3ODg1N2VmZjliZDc0ZGY3MyIsImlkIjoyNDA0MCwiZ3JvdXBzIjpbOF19.8KTVBDs6m9Pk65vHjk7pMY8fQfbAcKE_S2g09H9-u6A; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTczMTk5MTIxOCwianRpIjoiY2RhNmQ0MjVkOTVjNGM5MGI5ODk5ZTU4M2U2MDlkZTkiLCJpZCI6MjQwNDAsImdyb3VwcyI6WzhdfQ.T0-kK3JeOmsQRES3yDXYl4gZNXLA2cFtdwkT7jnUWSc; _ga_3V06EYW4GV=GS1.1.1731384778.24.1.1731386444.0.0.0; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24device_id%22%3A%20%22192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%2C%22%24search_engine%22%3A%20%22google%22%7D; ci_session=fb5a2bd2c56c9dd544750683519c2d2b60c4cb05");


        response = invokePostRequest(baseUrl + "/apis/quote/updateCustomerDetails", requestBody, commonHeaders());
        System.out.println(response.asPrettyString());
        Assert.assertEquals(response.getStatusCode(), 200, "Status code mismatch. Expected 200.");
        String project_id = response.jsonPath().getString("SC_project_creation_response.projectId");
        String floor_id = response.jsonPath().getString("SC_project_creation_response.selectedFloorId");
        System.out.println(floor_id);
        result.put("project_id", project_id);
        result.put("floor_id", floor_id);
        System.out.println(response.asPrettyString());
        System.out.println(project_id);
        return result;
    }

    public void convertHLtoLUXE(String userId, String CustomerId) {

        String payload = "{\"user_id\":\"" + userId + "\",\"custType\":\"Luxe\",\"customer_id\":\"" + CustomerId + "\",\"isProCust\":\"1\"}";
        response = invokePostRequest(baseUrl + "/apis/Customer_detail_v2/updateCustomerTypeDetails", payload, commonHeaders());
        Assert.assertEquals(200, response.getStatusCode());
    }

    public String paymentForConvertHLtoLUXE(String user_id) {
        String payload = "{\"user_id\":\"" + user_id + "\",\"type\":\"Cash\",\"update_data\":{\"payment_id\":\"121\",\"bank_name\":\"\",\"amount\":25000,\"gateway_txn_id\":\"\",\"receipt_date\":\"\",\"offline_bank_name\":\"\",\"service_type\":1,\"payment_type\":\"offline\"}}";
        Map<String, String> headers = new HashMap<>();
        headers.put("authorization", "Bearer " + token);

        response = invokePostRequest("https://rosters-v2-preprod-sap-cutover.homelane.com/api/v1/customerPayments/tempDetails/", payload, headers);
        Assert.assertEquals(200, response.getStatusCode());
        return response.jsonPath().getString("data.inserted_id");

    }


    public void markDeposited(String pd_id) {
        String url = baseUrl + "/collections/mark_deposited/" + pd_id;

        // Prepare form data as a Map
        Map<String, Object> formData = new HashMap<>();
        formData.put("deposit_date", Utilities.getTomorrowDate());
        formData.put("ref_number", "123456789");
        formData.put("service_type", "1");

        // File to upload
        File file = new File("CityConfigureData/HomeLane_Luxe_Ack_Slip_773_isLuxe=1.pdf");
        formData.put("file_upload", file);

        // Prepare headers as a Map
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "*/*");
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("source", "spaceCraft");
     //   headers.put("cookie", "traffic_source=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null|landingpage=website-preprod.homelane.com/sc-quotes/f4f1cdc0-fd30-46e9-9489-ea3a57e23d67; first_interaction=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null; session_date=28/10/2024; _vwo_uuid=D1A268D4533A6473771A699F20BA9B8BD; _vwo_ds=3%241730118359%3A29.97085574%3A%3A; _vis_opt_s=1%7C; _gcl_au=1.1.1686710418.1730118360; _tgpc=3a42702c-7149-577f-aaeb-30f67eb88b61; _tglksd=eyJzIjoiY2QxZTBlY2EtZmRkNS01ZjU0LWFkOWUtYzRjY2RjYjM4MTg2Iiwic3QiOjE3MzAxMTgzNjAzMjIsInNvZCI6InNwYWNlY3JhZnQtZGV2LTQuaG9tZWxhbmUuY29tIiwic29kdCI6MTczMDExODM2MDMyMiwic29kcyI6ImMiLCJzb2RzdCI6MTczMDExODM2NjAxNn0=; _uetvid=cae339e0952711efb3152f107db8041e; _ga_G0HBTJ9HSK=GS1.2.1730118362.1.1.1730118366.56.0.0; cto_bundle=hiXJV18lMkJsWk9yWThCRmJNZHhaWW5PJTJGUmxkZWE1ZGFYMjBXOVZXWnJObFVGWCUyQlltc0JreGdvMHFHcXZkZzdodzFjWXZqalRWSWtIVGE0eWo1Z2lkQmElMkI5OTFLN2RmM3NzcnZoWFFnbVZvJTJGcEI0eWdDWEQ4VEEwYm00T2I1M2tsUVg1eUY3b0UxdE1qRzdsYzZpRmE1RFJsbktSZTZRdTRDRWRXTWs3aFlvZGlLRCUyRmIwWGpMd01sQ1IybnJvUkJ4c3NPRUJuMDZWOUx3b2UlMkZ2YkdVSEtTSERVZnclM0QlM0Q; _ga_GPY7DV32LQ=GS1.1.1730118360.1.1.1730118369.51.0.0; _gid=GA1.2.600670166.1731297852; _clck=l6ai1e%7C2%7Cfqs%7C0%7C1750; _ga=GA1.1.708559775.1729056170; _clsk=13vrno0%7C1731301286743%7C1%7C1%7Cq.clarity.ms%2Fcollect; user_name=testdpcutover1%40homelane.com; cookie_pass=SG0xSBsEzi8P0m4ifX0iSwr1YS00YjRcoZrOaNZHcXY%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIzNCIsIjU5IiwiNjAiLCIzNSIsIjUyIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzEiLCI3MiIsIjczIiwiODEiLCI5OSIsIjEwNSIsIjEwNiIsIjEwNyIsIjEwOCIsIjEwOSIsIjExMCIsIjExMSIsIjExMiIsIjE0NCIsIjQxIiwiNDIiLCI0NiIsIjQ3IiwiNDMiLCI0NCIsIjEzNSIsIjEzNiIsIjEzNyIsIjE0NyIsIjE1NCIsIjE1NSIsIjE1NiIsIjIwOSIsIjE3MSIsIjIxNyIsIjEyMyIsIjEyNCIsIjI2MyIsIjExMyIsIjExNCIsIjExNiIsIjExNyIsIjExOCIsIjExOSIsIjEyMCIsIjMwMSIsIjMwNSIsIjE0MiIsIjI0OSIsIjMwNyIsIjMwOCIsIjMxNiIsIjMxNyIsIjM1NSIsIjM1NCIsIjM1NyIsIjM2NCIsIjIzOSIsIjE5MCIsIjM3NSIsIjgiLCIxMjIiXSwicm9sZSI6ImRwIiwidXNlcl9uYW1lIjoidGVzdCBEcCBjdXRvdmVyIHVwZGF0ZSIsInVzZXJfaWQiOiIyMDY0NjY3IiwidXNlcl9waWMiOm51bGwsIm1vYl9leHAiOjE3MzEzODgwNTUsImNpdHkiOiIxIiwiZW1haWwiOiJ0ZXN0ZHBjdXRvdmVyMUBob21lbGFuZS5jb20iLCJjaXR5X25hbWUiOiJCZW5nYWx1cnUiLCJtb2JpbGUiOiI4Nzc3MjE0MzIzIiwib21fZGVmYXVsdF90YWIiOiJkZXNpZ24iLCJleHAiOjE3NjI4Mzc2NTV9.O3RPjCHAAFqAcl9csH2_YHelUp_02BQHfw43D8DkZ0o; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzMxNzMzNjU1LCJqdGkiOiI1YzQwNGM4MDA4NTA0MmUzOGUyN2JiNDUzYzMwOWI3OCIsImlkIjoxOTM2NjAzLCJncm91cHMiOltdfQ.rgC7Fr7Yuvb8CZceU5HRMn1ZkzxA-QP6nfOBffu46v4; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTczMTkwNjQ1NSwianRpIjoiNGE1MDBhOGNhYzgwNDMyYzllYmM1NTJiZjVlMzI3M2MiLCJpZCI6MTkzNjYwMywiZ3JvdXBzIjpbXX0.ItK7V-W64TB5PLUTipM148yZaDzFNlg35Kleod0jr6k; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24device_id%22%3A%20%22192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%2C%22%24search_engine%22%3A%20%22google%22%7D; ci_session=ab193320f9ce26f822926ba13683e7cdf86b4820; _ga_3V06EYW4GV=GS1.1.1731297798.17.1.1731302781.0.0.0");

        response = invokePostRequestWithMultiPart(url, formData, headers);
        System.out.println(response.asPrettyString());
        Assert.assertEquals(200, response.getStatusCode());
    }

    public void approvePayment(String pd_id, String cust_id) {
        System.out.println(pd_id + "    " + cust_id);
        String formData = "card_id=" + pd_id + "&status=true&order_id=&cust_id=" + cust_id + "&sku=&reject_reason=&bank_name=HDFC%20Bank&service_type=1&rejectApprovedPayment=false&amount=25000.00";

        // Send the POST request with headers, cookies, and form data
        Map<String, String> headers = new HashMap<>();
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("content-type", "application/x-www-form-urlencoded; charset=UTF-8");
        headers.put("source", "spaceCraft");
      //  headers.put("cookie", "traffic_source=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null|landingpage=website-preprod.homelane.com/sc-quotes/f4f1cdc0-fd30-46e9-9489-ea3a57e23d67; first_interaction=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null; session_date=28/10/2024; _vwo_uuid=D1A268D4533A6473771A699F20BA9B8BD; _vwo_ds=3%241730118359%3A29.97085574%3A%3A; _vis_opt_s=1%7C; _gcl_au=1.1.1686710418.1730118360; _tgpc=3a42702c-7149-577f-aaeb-30f67eb88b61; _tglksd=eyJzIjoiY2QxZTBlY2EtZmRkNS01ZjU0LWFkOWUtYzRjY2RjYjM4MTg2Iiwic3QiOjE3MzAxMTgzNjAzMjIsInNvZCI6InNwYWNlY3JhZnQtZGV2LTQuaG9tZWxhbmUuY29tIiwic29kdCI6MTczMDExODM2MDMyMiwic29kcyI6ImMiLCJzb2RzdCI6MTczMDExODM2NjAxNn0=; _uetvid=cae339e0952711efb3152f107db8041e; _ga_G0HBTJ9HSK=GS1.2.1730118362.1.1.1730118366.56.0.0; cto_bundle=hiXJV18lMkJsWk9yWThCRmJNZHhaWW5PJTJGUmxkZWE1ZGFYMjBXOVZXWnJObFVGWCUyQlltc0JreGdvMHFHcXZkZzdodzFjWXZqalRWSWtIVGE0eWo1Z2lkQmElMkI5OTFLN2RmM3NzcnZoWFFnbVZvJTJGcEI0eWdDWEQ4VEEwYm00T2I1M2tsUVg1eUY3b0UxdE1qRzdsYzZpRmE1RFJsbktSZTZRdTRDRWRXTWs3aFlvZGlLRCUyRmIwWGpMd01sQ1IybnJvUkJ4c3NPRUJuMDZWOUx3b2UlMkZ2YkdVSEtTSERVZnclM0QlM0Q; _ga_GPY7DV32LQ=GS1.1.1730118360.1.1.1730118369.51.0.0; _gid=GA1.2.600670166.1731297852; _clck=l6ai1e%7C2%7Cfqs%7C0%7C1750; _clsk=1ytz13t%7C1731316338017%7C1%7C1%7Cn.clarity.ms%2Fcollect; _ga=GA1.1.708559775.1729056170; ci_session=fb5a2bd2c56c9dd544750683519c2d2b60c4cb05; user_name=test_finance%40homelane.com; cookie_pass=3bYwtyoWHcgU7iRIE1Ds%2BXhAAzLVWnbGu7YKRp6BQsk%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIxIiwiNCIsIjgiLCIxMiIsIjMxIiwiNTUiLCI5MyIsIjk1IiwiOTciLCI5OCIsIjEwMCIsIjEwMSIsIjEyMiIsIjEyNCIsIjE2NCIsIjE2OSIsIjE3MCIsIjI4OCIsIjI4OSIsIjI5MCIsIjI5NyIsIjMxNSIsIjEwIiwiMTQyIiwiNTkiLCI2MCIsIjM1IiwiNDAiLCI1MiIsIjYxIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzIiLCI3NCIsIjgzIiwiOTkiLCIxMDYiLCIxMDciLCIxMDgiLCIxMDkiLCIxMTAiLCIxMTEiLCIxMTIiLCIxMjEiLCIxMjMiLCIxMjUiLCIxMjYiLCIxMjciLCIxMjgiLCIxNDAiLCIxNDMiLCIxNTciLCIxNTgiLCIxNTkiLCIxNjAiLCIxOTAiLCIyMDciLCIyMTEiLCIyMTgiLCIyMTkiLCIyMjAiLCIyMzEiLCIyMzIiLCIyMzMiLCIyMzQiLCIyMzUiLCIyMzgiLCIzMDEiLCIzMDUiLCI0MSIsIjQyIiwiNDgiLCI5MSIsIjkyIiwiMjg3IiwiMjE3IiwiNzUiLCIyMjYiLCIxNzMiLCIxNzQiLCIxNzciLCIxNzgiLCIxNzkiLCIxODAiLCIxODEiLCIxODIiLCIxODMiLCIxODQiLCIxODUiLCIxODYiLCIxODciLCIxODgiLCIxOTIiLCIxOTQiLCIxOTUiLCIxOTYiLCIxOTciLCIxOTgiLCIyMDAiLCIyMDEiLCIyMDIiLCIyMDMiLCIyMDQiLCIyMDYiLCIyOTEiLCIyOTIiLCIyOTgiLCIzMDAiLCIyOTkiLCIzMjgiLCI0NSIsIjUzIiwiNTQiLCI4MiIsIjI5MyIsIjI5NCIsIjI5NSIsIjI5NiIsIjM0OSIsIjM4NiIsIjM4NCIsIjI2NiIsIjM5MSIsIjE3NiJdLCJyb2xlIjoiZmluYW5jZSIsInVzZXJfbmFtZSI6IkZpbmFuY2UgVGVzdCIsInVzZXJfaWQiOiIxNTU2MDYiLCJ1c2VyX3BpYyI6Imh0dHBzOlwvXC9zMy1hcC1zb3V0aGVhc3QtMS5hbWF6b25hd3MuY29tXC9jYXByaWNvYXN0XC9ob21lbGFuZV91c2VyaW1hZ2VfMTU1NjA2XzE2NTMyOTY1NjAuanBlZyIsIm1vYl9leHAiOjE3MzE0NzI4MTgsImNpdHkiOiIyIiwiZW1haWwiOiJ0ZXN0X2ZpbmFuY2VAaG9tZWxhbmUuY29tIiwiY2l0eV9uYW1lIjoiQ2hlbm5haSIsIm1vYmlsZSI6IjY4NzU4Nzg2ODciLCJvbV9kZWZhdWx0X3RhYiI6ImRpc3BhdGNoIiwiZXhwIjoxNzYyOTIyNDE4fQ.GC3LOuYs3vN1yyMOrXOQN3s6qQcG6pcehZYKCgUTook; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzMxODE4NDE4LCJqdGkiOiIxMjZiZmEyNzJjOTE0ZmQ3ODg1N2VmZjliZDc0ZGY3MyIsImlkIjoyNDA0MCwiZ3JvdXBzIjpbOF19.8KTVBDs6m9Pk65vHjk7pMY8fQfbAcKE_S2g09H9-u6A; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTczMTk5MTIxOCwianRpIjoiY2RhNmQ0MjVkOTVjNGM5MGI5ODk5ZTU4M2U2MDlkZTkiLCJpZCI6MjQwNDAsImdyb3VwcyI6WzhdfQ.T0-kK3JeOmsQRES3yDXYl4gZNXLA2cFtdwkT7jnUWSc; _ga_3V06EYW4GV=GS1.1.1731384778.24.1.1731386444.0.0.0; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24device_id%22%3A%20%22192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%2C%22%24search_engine%22%3A%20%22google%22%7D; ci_session=fb5a2bd2c56c9dd544750683519c2d2b60c4cb05");

        Response res = given().header("accept", "*/*").header("accept-language", "en-US,en;q=0.9").header("content-type", "application/x-www-form-urlencoded; charset=UTF-8").header("cookie", "traffic_source=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null|landingpage=website-preprod.homelane.com/sc-quotes/f4f1cdc0-fd30-46e9-9489-ea3a57e23d67; first_interaction=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null; session_date=28/10/2024; _vwo_uuid=D1A268D4533A6473771A699F20BA9B8BD; _vwo_ds=3%241730118359%3A29.97085574%3A%3A; _vis_opt_s=1%7C; _gcl_au=1.1.1686710418.1730118360; _tgpc=3a42702c-7149-577f-aaeb-30f67eb88b61; _tglksd=eyJzIjoiY2QxZTBlY2EtZmRkNS01ZjU0LWFkOWUtYzRjY2RjYjM4MTg2Iiwic3QiOjE3MzAxMTgzNjAzMjIsInNvZCI6InNwYWNlY3JhZnQtZGV2LTQuaG9tZWxhbmUuY29tIiwic29kdCI6MTczMDExODM2MDMyMiwic29kcyI6ImMiLCJzb2RzdCI6MTczMDExODM2NjAxNn0=; _uetvid=cae339e0952711efb3152f107db8041e; _ga_G0HBTJ9HSK=GS1.2.1730118362.1.1.1730118366.56.0.0; cto_bundle=hiXJV18lMkJsWk9yWThCRmJNZHhaWW5PJTJGUmxkZWE1ZGFYMjBXOVZXWnJObFVGWCUyQlltc0JreGdvMHFHcXZkZzdodzFjWXZqalRWSWtIVGE0eWo1Z2lkQmElMkI5OTFLN2RmM3NzcnZoWFFnbVZvJTJGcEI0eWdDWEQ4VEEwYm00T2I1M2tsUVg1eUY3b0UxdE1qRzdsYzZpRmE1RFJsbktSZTZRdTRDRWRXTWs3aFlvZGlLRCUyRmIwWGpMd01sQ1IybnJvUkJ4c3NPRUJuMDZWOUx3b2UlMkZ2YkdVSEtTSERVZnclM0QlM0Q; _ga_GPY7DV32LQ=GS1.1.1730118360.1.1.1730118369.51.0.0; _gid=GA1.2.600670166.1731297852; _clck=l6ai1e%7C2%7Cfqs%7C0%7C1750; _clsk=1ytz13t%7C1731316338017%7C1%7C1%7Cn.clarity.ms%2Fcollect; _ga=GA1.1.708559775.1729056170; ci_session=fb5a2bd2c56c9dd544750683519c2d2b60c4cb05; user_name=test_finance%40homelane.com; cookie_pass=3bYwtyoWHcgU7iRIE1Ds%2BXhAAzLVWnbGu7YKRp6BQsk%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIxIiwiNCIsIjgiLCIxMiIsIjMxIiwiNTUiLCI5MyIsIjk1IiwiOTciLCI5OCIsIjEwMCIsIjEwMSIsIjEyMiIsIjEyNCIsIjE2NCIsIjE2OSIsIjE3MCIsIjI4OCIsIjI4OSIsIjI5MCIsIjI5NyIsIjMxNSIsIjEwIiwiMTQyIiwiNTkiLCI2MCIsIjM1IiwiNDAiLCI1MiIsIjYxIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzIiLCI3NCIsIjgzIiwiOTkiLCIxMDYiLCIxMDciLCIxMDgiLCIxMDkiLCIxMTAiLCIxMTEiLCIxMTIiLCIxMjEiLCIxMjMiLCIxMjUiLCIxMjYiLCIxMjciLCIxMjgiLCIxNDAiLCIxNDMiLCIxNTciLCIxNTgiLCIxNTkiLCIxNjAiLCIxOTAiLCIyMDciLCIyMTEiLCIyMTgiLCIyMTkiLCIyMjAiLCIyMzEiLCIyMzIiLCIyMzMiLCIyMzQiLCIyMzUiLCIyMzgiLCIzMDEiLCIzMDUiLCI0MSIsIjQyIiwiNDgiLCI5MSIsIjkyIiwiMjg3IiwiMjE3IiwiNzUiLCIyMjYiLCIxNzMiLCIxNzQiLCIxNzciLCIxNzgiLCIxNzkiLCIxODAiLCIxODEiLCIxODIiLCIxODMiLCIxODQiLCIxODUiLCIxODYiLCIxODciLCIxODgiLCIxOTIiLCIxOTQiLCIxOTUiLCIxOTYiLCIxOTciLCIxOTgiLCIyMDAiLCIyMDEiLCIyMDIiLCIyMDMiLCIyMDQiLCIyMDYiLCIyOTEiLCIyOTIiLCIyOTgiLCIzMDAiLCIyOTkiLCIzMjgiLCI0NSIsIjUzIiwiNTQiLCI4MiIsIjI5MyIsIjI5NCIsIjI5NSIsIjI5NiIsIjM0OSIsIjM4NiIsIjM4NCIsIjI2NiIsIjM5MSIsIjE3NiJdLCJyb2xlIjoiZmluYW5jZSIsInVzZXJfbmFtZSI6IkZpbmFuY2UgVGVzdCIsInVzZXJfaWQiOiIxNTU2MDYiLCJ1c2VyX3BpYyI6Imh0dHBzOlwvXC9zMy1hcC1zb3V0aGVhc3QtMS5hbWF6b25hd3MuY29tXC9jYXByaWNvYXN0XC9ob21lbGFuZV91c2VyaW1hZ2VfMTU1NjA2XzE2NTMyOTY1NjAuanBlZyIsIm1vYl9leHAiOjE3MzE0NzI4MTgsImNpdHkiOiIyIiwiZW1haWwiOiJ0ZXN0X2ZpbmFuY2VAaG9tZWxhbmUuY29tIiwiY2l0eV9uYW1lIjoiQ2hlbm5haSIsIm1vYmlsZSI6IjY4NzU4Nzg2ODciLCJvbV9kZWZhdWx0X3RhYiI6ImRpc3BhdGNoIiwiZXhwIjoxNzYyOTIyNDE4fQ.GC3LOuYs3vN1yyMOrXOQN3s6qQcG6pcehZYKCgUTook; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzMxODE4NDE4LCJqdGkiOiIxMjZiZmEyNzJjOTE0ZmQ3ODg1N2VmZjliZDc0ZGY3MyIsImlkIjoyNDA0MCwiZ3JvdXBzIjpbOF19.8KTVBDs6m9Pk65vHjk7pMY8fQfbAcKE_S2g09H9-u6A; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTczMTk5MTIxOCwianRpIjoiY2RhNmQ0MjVkOTVjNGM5MGI5ODk5ZTU4M2U2MDlkZTkiLCJpZCI6MjQwNDAsImdyb3VwcyI6WzhdfQ.T0-kK3JeOmsQRES3yDXYl4gZNXLA2cFtdwkT7jnUWSc; _ga_3V06EYW4GV=GS1.1.1731384778.24.1.1731386444.0.0.0; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24device_id%22%3A%20%22192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%2C%22%24search_engine%22%3A%20%22google%22%7D; ci_session=fb5a2bd2c56c9dd544750683519c2d2b60c4cb05").body(formData).post(baseUrl + "/finance/approve_payment");
//        response  = invokePostRequest(baseUrl+"/finance/approve_payment", formData,headers);

        Assert.assertEquals(200, res.getStatusCode());
        System.out.println(res.asPrettyString());
    }


    public String getUserData(String userId) {
        log.log(Level.INFO, "Executing getUserData method");
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("cust_id", userId);
        response = invokeGetRequestWithQueryParams("https://rosters-preprod-new.homelane.com/apis/Customer_detail_v2/get_customer_details/", payLoad, commonHeaders());
        log.log(Level.DEBUG, response.body().asString());
        Assert.assertEquals(200, response.statusCode());
        System.out.println(response.asPrettyString());
        String userID = response.jsonPath().getString("data.lastMeetingInfo.lastMeetingInfo[0].id");
        return  userID;
    }

    public void createProject(String city) throws InterruptedException {
        String projectId = "";
        String floorId="";
        Map<String, String> ad1 = doCreateProLead("hltestpriceversion" + Utilities.getValidPhoneNumber() + "@mailinator.com", city);
        String userId = ad1.get("userId");
        String customerId = ad1.get("customerId");
//        data = getUserData(userId);
        projectId = ad1.get("projectId");
        floorId = ad1.get("floorId");
        System.out.println(projectId);
        if (testData.get("env").equals("luxe")) {
            System.out.println("luxe");
            convertHLtoLUXE(userId, customerId);
            String pd_id = paymentForConvertHLtoLUXE(userId);
            System.out.println(pd_id);
            markDeposited(pd_id);
            approvePayment(pd_id, userId);
        }
        lauchProject(projectId);
        PropertiesReader.projectID = projectId;
        PropertiesReader.floorID = floorId;

    }

    public void lauchProject(String projectId) {
        String endpoint = "https://sc-backend-dev-4.homelane.com/security/testUrl";
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("projectId", projectId);

        // Define the cookies
        Map<String, String> cookies = new HashMap<>();
        cookies.put("cookies", testData.get("cookie"));

        Response response = invokePostRequestWithCookies(endpoint, payLoad, cookies);
        System.out.println(response.asPrettyString());
    }


    public static String generateToken() {
        String body = "{\n" + "  \"email\": \"C3vLYLpTEEhlR2G2qUG2h1RTBrMJ6MyagfArxDrVLuQ=\",\n" + "  \"password\": \"95WDhzw6gOx205niKuZwQQ==\"\n" + "}";
            Response res = invokePostRequest("http://rosters-v2-preprod-sap-cutover.homelane.com/api/v1/auth/login_token/", body);
        String token = res.jsonPath().getString("data.access");
        return token;
    }
}
