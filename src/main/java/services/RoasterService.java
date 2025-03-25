package services;

import configurator.BaseClass;
import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import payloadHelper.RoasterPayloadHelper;
import utility.Utilities;
import java.util.HashMap;
import java.util.Map;
import static utility.PropertiesReader.*;

public class RoasterService extends BaseClass {

    private final static Logger log = LogManager.getLogger(RoasterService.class);
    Response response;
    static String token = generateToken();
    RoasterPayloadHelper rosterPayloadHelper = new RoasterPayloadHelper();

    // Returns the common headers to be used for making requests.
    public static Map<String, String> commonHeaders() {
        // Initialize a map to hold the headers.
        Map<String, String> headers = new HashMap<>();
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", "Bearer " + token);
        headers.put("Cookie", rosterCookies);

        // Return the constructed headers.
        return headers;
    }


    public Map<String, String> createProject(int count) throws InterruptedException {
        String projectId = "";
        Map<String, String> customerDetails = doCreateProLead("TestHl" + Utilities.getValidPhoneNumber() + "@yopmail.com", count);
        String userId = customerDetails.get("userId");
        String customerId = customerDetails.get("customerId");
        String env = (String) testData.get("customerType");
        if (env.equals("LUXE")) {
            convertHLtoLUXE(userId, customerId);
            String pd_id = paymentForConvertHLtoLUXE(userId);
            markDeposited(pd_id);
            approvePayment(pd_id, userId);
        }
        return customerDetails;
    }

    // This method creates a new lead by calling several helper methods.
    public Map<String, String> doCreateProLead(String email, int count) throws InterruptedException {
        // Initialize a map to store user data.
        Map<String, String> userData = new HashMap<>();

        // Generate customer details and store them in a map.
        Map<String, String> customerDetails = leadGen(email, count);

        // Extract userId from customer details.
        String userId = customerDetails.get("userId");

        String hashedEmail =  getUserData(userId);
        updateAddress(userId);
      //   Generate project details and store them in the userData map.
        Map<String, String> projectDetails = updateCustomerDetails(userId, hashedEmail);
        verifyOTP(userId);
        updateCheckInStatus(userId);
      String ScUrl =   lauchProject(projectDetails.get("project_id"));
        // Populate userData with project and customer details.
        userData.put("projectId", projectDetails.get("project_id"));
        userData.put("floorId", projectDetails.get("floor_id"));
        userData.put("userId", userId);
        userData.put("customerId", customerDetails.get("customerId"));
        userData.put("email", email);
        userData.put("ScUrl", ScUrl);

        // Return the user data.
        return userData;
    }

    public Map<String, String> leadGen(String email, int count)  {
        // Save the initial lead data and retrieve the SFLeadId.
        Map<String, String> customerDetails = setCustomerAndPropertyDetails(email, count);
        String id = customerDetails.get("SFLeadId");
        String userId = setRequirements(id);
        customerDetails.put("userId", userId);
        setTimelineDetails(id);
        setAppointmentDetails(id);

        return customerDetails;
    }

    // This method saves the first set of lead details.
    public Map<String, String> setCustomerAndPropertyDetails(String email, int count) {
        log.log(Level.INFO, "Submitting customer-details-form");
        // Invoke the POST request to save the lead and check the response.
        Response res = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getCustomerAndPropertyDetailsPayload(email,count,testData), commonHeaders());
        Assert.assertEquals(200, res.getStatusCode(), res.asPrettyString());

        // Extract the SFLeadId and customerId from the response and return as a map.
        Map<String, String> customerDetails = new HashMap<>();
        String SFLeadId = res.jsonPath().getString("data.sf_lead_id");
        String customerId = res.jsonPath().getString("data.customer_id");
        customerDetails.put("SFLeadId", SFLeadId);
        customerDetails.put("customerId", customerId);

        // Return the customer details.
        return customerDetails;
    }

    // This method saves the property details for a lead.
    public String setRequirements(String SFLeadId) {
        log.log(Level.INFO, "Submitting property-details-form");
        Response res = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getPropertyRequirementsPayload(SFLeadId,testData), commonHeaders());
        Assert.assertEquals(200, res.getStatusCode(),res.asPrettyString());
        return res.jsonPath().get("data.user_id");
    }

    // This method saves the timeline details for a lead.
    public void setTimelineDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting timelines-form");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getTimelineDetailsPayload(SFLeadId), commonHeaders());
        Assert.assertEquals(200, response.getStatusCode(), response.asPrettyString());
    }

    // This method saves the appointment details for a lead.
    public void setAppointmentDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting appointment-form");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getAppointmentDetailsPayload(SFLeadId,appointment_venue), commonHeaders());
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
    }

    public void updateAddress(String userId) {
        log.log(Level.INFO, "Executing updateAddress Method");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/welcome/updateAddressToZohoAndLocalDB", rosterPayloadHelper.getUpdateAddressPayload(userId,testData), commonHeaders());
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        log.log(Level.INFO, "Address Updated Sucessfully");
    }

    public Map<String, String> updateCustomerDetails(String userId, String email) {

        Map<String, String> result = new HashMap<>();
        response = invokePostRequest(roasterBaseUrl + "/apis/quote/updateCustomerDetails",rosterPayloadHelper.customerDetailsPayload(userId,email,testData) , commonHeaders());
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
        String project_id = response.jsonPath().getString("SC_project_creation_response.projectId");
        String floor_id = response.jsonPath().getString("SC_project_creation_response.selectedFloorId");
        result.put("project_id", project_id);
        result.put("floor_id", floor_id);
        return result;
    }

    public void convertHLtoLUXE(String userId, String customerId) {
        String payload = rosterPayloadHelper.convertHLtoLUXEPayload(userId,customerId);
        response = invokePostRequest(roasterBaseUrl + "/apis/Customer_detail_v2/updateCustomerTypeDetails", payload, commonHeaders());
        Assert.assertEquals(200, response.getStatusCode());
    }

    public String paymentForConvertHLtoLUXE(String user_id) {
        String payload = rosterPayloadHelper.paymentForConvertHLtoLUXEPayload(user_id);
        Map<String, String> headers = new HashMap<>();
        headers.put("authorization", "Bearer " + token);
        response = invokePostRequest("https://rosters-v2-preprod-sap-cutover.homelane.com/api/v1/customerPayments/tempDetails/", payload, headers);
        Assert.assertEquals(200, response.getStatusCode());
        return response.jsonPath().getString("data.inserted_id");
    }

    public void markDeposited(String pd_id) {
        String url = roasterBaseUrl + "/collections/mark_deposited/" + pd_id;

        // Prepare headers as a Map
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "*/*");
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("source", "spaceCraft");
        headers.put("cookie", "_gid=GA1.2.711855270.1741757726; _clck=otylbj%7C2%7Cfu5%7C0%7C1871; mp_159efc34b5648bde9758becc2d7b5d95_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A1951c71ab1a1e9-08d6dcd6fd9e04-26011a51-e1000-1951c71ab1a1e9%22%2C%22%24device_id%22%3A%20%221951c71ab1a1e9-08d6dcd6fd9e04-26011a51-e1000-1951c71ab1a1e9%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%7D; _ga_8JTMFJ6JMW=GS1.2.1741760836.3.1.1741763082.60.0.0; _clsk=gcndlc%7C1741767315296%7C2%7C1%7Co.clarity.ms%2Fcollect; _ga=GA1.1.1781437616.1739524490; ci_session=6bc0d231cde1511ea89b56989165151023e47f51; user_name=test_finance%40homelane.com; cookie_pass=3bYwtyoWHcgU7iRIE1Ds%2BXhAAzLVWnbGu7YKRp6BQsk%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIxIiwiNCIsIjgiLCIxMiIsIjMxIiwiNTUiLCI5MyIsIjk1IiwiOTciLCI5OCIsIjEwMCIsIjEwMSIsIjEyMiIsIjEyNCIsIjE2NCIsIjE2OSIsIjE3MCIsIjI4OCIsIjI4OSIsIjI5MCIsIjI5NyIsIjMxNSIsIjEwIiwiMTQyIiwiNTkiLCI2MCIsIjM1IiwiNDAiLCI1MiIsIjYxIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzIiLCI3NCIsIjgzIiwiOTkiLCIxMDYiLCIxMDciLCIxMDgiLCIxMDkiLCIxMTAiLCIxMTEiLCIxMTIiLCIxMjEiLCIxMjMiLCIxMjUiLCIxMjYiLCIxMjciLCIxMjgiLCIxNDAiLCIxNDMiLCIxNTciLCIxNTgiLCIxNTkiLCIxNjAiLCIxOTAiLCIyMDciLCIyMTEiLCIyMTgiLCIyMTkiLCIyMjAiLCIyMzEiLCIyMzIiLCIyMzMiLCIyMzQiLCIyMzUiLCIyMzgiLCIzMDEiLCIzMDUiLCI0MSIsIjQyIiwiNDgiLCI5MSIsIjkyIiwiMjg3IiwiMjE3IiwiNzUiLCIyMjYiLCIxNzMiLCIxNzQiLCIxNzciLCIxNzgiLCIxNzkiLCIxODAiLCIxODEiLCIxODIiLCIxODMiLCIxODQiLCIxODUiLCIxODYiLCIxODciLCIxODgiLCIxOTIiLCIxOTQiLCIxOTUiLCIxOTYiLCIxOTciLCIxOTgiLCIyMDAiLCIyMDEiLCIyMDIiLCIyMDMiLCIyMDQiLCIyMDYiLCIyOTEiLCIyOTIiLCIyOTgiLCIzMDAiLCIyOTkiLCIzMjgiLCI0NSIsIjUzIiwiNTQiLCI4MiIsIjI5MyIsIjI5NCIsIjI5NSIsIjI5NiIsIjM0OSIsIjM4NiIsIjM4NCIsIjI2NiIsIjM5MSIsIjE3NiIsIjM5NCJdLCJyb2xlIjoiZmluYW5jZSIsInVzZXJfbmFtZSI6IkZpbmFuY2UgVGVzdCIsInVzZXJfaWQiOiIxNTU2MDYiLCJ1c2VyX3BpYyI6Imh0dHBzOlwvXC9zMy1hcC1zb3V0aGVhc3QtMS5hbWF6b25hd3MuY29tXC9jYXByaWNvYXN0XC9ob21lbGFuZV91c2VyaW1hZ2VfMTU1NjA2XzE2NTMyOTY1NjAuanBlZyIsIm1vYl9leHAiOjE3NDE4NTM5NjYsImNpdHkiOiIyIiwiZW1haWwiOiJ0ZXN0X2ZpbmFuY2VAaG9tZWxhbmUuY29tIiwiY2l0eV9uYW1lIjoiQ2hlbm5haSIsIm1vYmlsZSI6IjY4NzU4Nzg2ODciLCJvbV9kZWZhdWx0X3RhYiI6ImRpc3BhdGNoIiwiZXhwIjoxNzczMzAzNTY2fQ.GkRQ8yIHXotN8i8lehWqiMeiLOw9Z18VPxUQ4OMNgGg; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzQyMTk5NTY2LCJpYXQiOjE3NDE3Njc1NjYsImp0aSI6IjJhYzMyY2NkMTQ3MjQ3ZTliMGI2MjllYzAwNzY3MTU3IiwiaWQiOjI0MDQwLCJncm91cHMiOls4XX0.91kTbXujo6lrM6R9UfgcwnhFdGmxCLt4eNS-ez-7ay0; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTc0MjM3MjM2NiwiaWF0IjoxNzQxNzY3NTY2LCJqdGkiOiJkMjliNmYxOTU4YTk0YTUxOWE3OGIwYjdlZjg1ZWJjNiIsImlkIjoyNDA0MCwiZ3JvdXBzIjpbOF19.ZGQb09yNeaBOWWwg8WhkS8zkUIb6d03yCdxrbXUO40g; _ga_3V06EYW4GV=GS1.1.1741760840.12.1.1741767605.0.0.0; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A19503bd87db3f7-0ded071087d11-26011a51-e1000-19503bd87dc3f8%22%2C%22%24device_id%22%3A%20%2219503bd87db3f7-0ded071087d11-26011a51-e1000-19503bd87dc3f8%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flead_create%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flead_create%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%7D");

        response = invokePostRequestWithMultiPart(url, rosterPayloadHelper.getMarkDepositedPayload(), headers);
        Assert.assertEquals(200, response.getStatusCode());
    }


    public void approvePayment(String cardId, String custId) {
        Response response = RestAssured.given()
                .header("accept", "*/*")
                .header("Cookie", "_gid=GA1.2.711855270.1741757726; _clck=otylbj%7C2%7Cfu5%7C0%7C1871; mp_159efc34b5648bde9758becc2d7b5d95_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A1951c71ab1a1e9-08d6dcd6fd9e04-26011a51-e1000-1951c71ab1a1e9%22%2C%22%24device_id%22%3A%20%221951c71ab1a1e9-08d6dcd6fd9e04-26011a51-e1000-1951c71ab1a1e9%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%7D; _ga_8JTMFJ6JMW=GS1.2.1741760836.3.1.1741763082.60.0.0; _clsk=gcndlc%7C1741767315296%7C2%7C1%7Co.clarity.ms%2Fcollect; _ga=GA1.1.1781437616.1739524490; ci_session=6bc0d231cde1511ea89b56989165151023e47f51; user_name=test_finance%40homelane.com; cookie_pass=3bYwtyoWHcgU7iRIE1Ds%2BXhAAzLVWnbGu7YKRp6BQsk%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIxIiwiNCIsIjgiLCIxMiIsIjMxIiwiNTUiLCI5MyIsIjk1IiwiOTciLCI5OCIsIjEwMCIsIjEwMSIsIjEyMiIsIjEyNCIsIjE2NCIsIjE2OSIsIjE3MCIsIjI4OCIsIjI4OSIsIjI5MCIsIjI5NyIsIjMxNSIsIjEwIiwiMTQyIiwiNTkiLCI2MCIsIjM1IiwiNDAiLCI1MiIsIjYxIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzIiLCI3NCIsIjgzIiwiOTkiLCIxMDYiLCIxMDciLCIxMDgiLCIxMDkiLCIxMTAiLCIxMTEiLCIxMTIiLCIxMjEiLCIxMjMiLCIxMjUiLCIxMjYiLCIxMjciLCIxMjgiLCIxNDAiLCIxNDMiLCIxNTciLCIxNTgiLCIxNTkiLCIxNjAiLCIxOTAiLCIyMDciLCIyMTEiLCIyMTgiLCIyMTkiLCIyMjAiLCIyMzEiLCIyMzIiLCIyMzMiLCIyMzQiLCIyMzUiLCIyMzgiLCIzMDEiLCIzMDUiLCI0MSIsIjQyIiwiNDgiLCI5MSIsIjkyIiwiMjg3IiwiMjE3IiwiNzUiLCIyMjYiLCIxNzMiLCIxNzQiLCIxNzciLCIxNzgiLCIxNzkiLCIxODAiLCIxODEiLCIxODIiLCIxODMiLCIxODQiLCIxODUiLCIxODYiLCIxODciLCIxODgiLCIxOTIiLCIxOTQiLCIxOTUiLCIxOTYiLCIxOTciLCIxOTgiLCIyMDAiLCIyMDEiLCIyMDIiLCIyMDMiLCIyMDQiLCIyMDYiLCIyOTEiLCIyOTIiLCIyOTgiLCIzMDAiLCIyOTkiLCIzMjgiLCI0NSIsIjUzIiwiNTQiLCI4MiIsIjI5MyIsIjI5NCIsIjI5NSIsIjI5NiIsIjM0OSIsIjM4NiIsIjM4NCIsIjI2NiIsIjM5MSIsIjE3NiIsIjM5NCJdLCJyb2xlIjoiZmluYW5jZSIsInVzZXJfbmFtZSI6IkZpbmFuY2UgVGVzdCIsInVzZXJfaWQiOiIxNTU2MDYiLCJ1c2VyX3BpYyI6Imh0dHBzOlwvXC9zMy1hcC1zb3V0aGVhc3QtMS5hbWF6b25hd3MuY29tXC9jYXByaWNvYXN0XC9ob21lbGFuZV91c2VyaW1hZ2VfMTU1NjA2XzE2NTMyOTY1NjAuanBlZyIsIm1vYl9leHAiOjE3NDE4NTM5NjYsImNpdHkiOiIyIiwiZW1haWwiOiJ0ZXN0X2ZpbmFuY2VAaG9tZWxhbmUuY29tIiwiY2l0eV9uYW1lIjoiQ2hlbm5haSIsIm1vYmlsZSI6IjY4NzU4Nzg2ODciLCJvbV9kZWZhdWx0X3RhYiI6ImRpc3BhdGNoIiwiZXhwIjoxNzczMzAzNTY2fQ.GkRQ8yIHXotN8i8lehWqiMeiLOw9Z18VPxUQ4OMNgGg; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzQyMTk5NTY2LCJpYXQiOjE3NDE3Njc1NjYsImp0aSI6IjJhYzMyY2NkMTQ3MjQ3ZTliMGI2MjllYzAwNzY3MTU3IiwiaWQiOjI0MDQwLCJncm91cHMiOls4XX0.91kTbXujo6lrM6R9UfgcwnhFdGmxCLt4eNS-ez-7ay0; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTc0MjM3MjM2NiwiaWF0IjoxNzQxNzY3NTY2LCJqdGkiOiJkMjliNmYxOTU4YTk0YTUxOWE3OGIwYjdlZjg1ZWJjNiIsImlkIjoyNDA0MCwiZ3JvdXBzIjpbOF19.ZGQb09yNeaBOWWwg8WhkS8zkUIb6d03yCdxrbXUO40g; _ga_3V06EYW4GV=GS1.1.1741760840.12.1.1741767605.0.0.0; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A19503bd87db3f7-0ded071087d11-26011a51-e1000-19503bd87dc3f8%22%2C%22%24device_id%22%3A%20%2219503bd87db3f7-0ded071087d11-26011a51-e1000-19503bd87dc3f8%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flead_create%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flead_create%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%7D")
                .formParam("card_id", cardId)
                .formParam("status", "true")
                .formParam("order_id", "")
                .formParam("cust_id", custId)
                .formParam("sku", "")
                .formParam("reject_reason", "")
                .formParam("bank_name", "HDFC Bank")
                .formParam("service_type", "1")
                .formParam("rejectApprovedPayment", "false")
                .formParam("amount", "25000.00")
                .when()
                .post(roasterBaseUrl+"/finance/approve_payment");
        Assert.assertEquals(200, response.getStatusCode());
    }


    public String getUserData(String userId) {
        log.log(Level.INFO, "Executing getUserData method");
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("cust_id", userId);
        response = invokeGetRequestWithQueryParams(roasterBaseUrl+"/apis/Customer_detail_v2/get_customer_details/", payLoad, commonHeaders());
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        String hashedEmail = response.jsonPath().getString("data.customer_details.primary_email");
        return  hashedEmail;
    }

    public static String generateToken() {
        String body = "{\n" + "  \"email\": \"C3vLYLpTEEhlR2G2qUG2h1RTBrMJ6MyagfArxDrVLuQ=\",\n" + "  \"password\": \"95WDhzw6gOx205niKuZwQQ==\"\n" + "}";
            Response res = invokePostRequest("http://rosters-v2-preprod-sap-cutover.homelane.com/api/v1/auth/login_token/",body );
        return res.jsonPath().getString("data.access");
    }

    public void verifyOTP(String userId){
        String otp = "0011";
       invokePostRequest(roasterBaseUrl+"/apis/customer/customer_otp",rosterPayloadHelper.getSendOTPPayload(userId));
       invokePostRequest(roasterBaseUrl+"/apis/customer/customer_otp",rosterPayloadHelper.getVerifyOTPPayload(userId,otp));
    }

    public void updateCheckInStatus(String userId) {
        String payload = rosterPayloadHelper.CheckInStatusPayload(userId);
        invokePostRequest(roasterBaseUrl + "/apis/customer/updateCheckinStatus", payload);
    }

    public String lauchProject(String projectId) {
        String endpoint = baseURl+"/security/testUrl";
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("projectId", projectId);
        // Define the cookies
        Map<String, String> cookies = new HashMap<>();
        cookies.put("cookies", (String) testData.get("cookie"));
        Response response = invokePostRequestWithCookies(endpoint, payLoad, cookies);
        return response.asPrettyString();
    }

    public void sendCreateVersionRequest(String projectId, Map<String,String>token){
        String requestBody = "{\"name\":\"TestHl_One's Home ver_-Infinity\",\"scope\":\"2BHK\"}";
        Response res = invokePostRequest(baseURl+"/api/v1.0/project/"+projectId+"/version",requestBody,token);
        Assert.assertEquals(200,res.getStatusCode(), res.getBody().asPrettyString());
        log.info("Quote Published SuccessFully");
    }

    public void sendFirstMeetingEmail(String customerId) {
        String url = roasterBaseUrl + "/apis/iq/send_first_meeting_email";
        Response res = invokePostRequestFormDataAsUrlencoded(url, rosterPayloadHelper.getSendFirstMeetingEmailPayload(customerId));
    }

}