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
    static Response response;

    RoasterPayloadHelper rosterPayloadHelper = new RoasterPayloadHelper();
    static Map<String, String>cookiesData =  getCookieData(dp_email,dp_password);
    Map<String, String> financeCookieData = getCookieData(finance_dp, finance_Password);
    static String token = cookiesData.get("django_access_token");
    // Returns the common headers to be used for making requests.
    public static Map<String, String> commonHeaders() {
        // Initialize a map to hold the headers.
        Map<String, String> headers = new HashMap<>();
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", "Bearer " + token);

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
        userData.put("roasterUrl", roasterBaseUrl+"/v2/customerDetails/"+userId);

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
        Response res = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getCustomerAndPropertyDetailsPayload(email,count,testData), commonHeaders(),cookiesData);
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
        Response res = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getPropertyRequirementsPayload(SFLeadId,testData), commonHeaders(),cookiesData);
        Assert.assertEquals(200, res.getStatusCode(),res.asPrettyString());
        return res.jsonPath().get("data.user_id");
    }

    // This method saves the timeline details for a lead.
    public void setTimelineDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting timelines-form");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getTimelineDetailsPayload(SFLeadId), commonHeaders(),cookiesData);
        Assert.assertEquals(200, response.getStatusCode(), response.asPrettyString());
    }

    // This method saves the appointment details for a lead.
    public void setAppointmentDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting appointment-form");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getAppointmentDetailsPayload(SFLeadId,appointment_venue), commonHeaders(),cookiesData);
        Assert.assertEquals(200, response.statusCode(), response.asPrettyString());
    }

    public void updateAddress(String userId) {
        log.log(Level.INFO, "Executing updateAddress Method");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/welcome/updateAddressToZohoAndLocalDB", rosterPayloadHelper.getUpdateAddressPayload(userId,testData), commonHeaders(),cookiesData);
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
        response = invokePostRequest("https://rosters-v2-preprod-sap-cutover.homelane.com/api/v1/customerPayments/tempDetails/", payload, commonHeaders());
        Assert.assertEquals(200, response.getStatusCode());
        return response.jsonPath().getString("data.inserted_id");
    }

    public void markDeposited(String pd_id) {
        String url = roasterBaseUrl + "/collections/mark_deposited/" + pd_id;

        // Prepare headers as a Map
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "*/*");
        headers.put("accept-language", "en-US,en;q=0.9");
        System.out.println(finance_dp+  finance_Password);
        System.out.println(financeCookieData);
        response = invokePostRequestWithMultiPart(url, rosterPayloadHelper.getMarkDepositedPayload(), headers, financeCookieData);
        Assert.assertEquals(200, response.getStatusCode());
        System.out.println(response.asPrettyString());
    }


    public void approvePayment(String cardId, String custId) {
        Response response = RestAssured.given()
                .header("accept", "*/*")
                .cookies(financeCookieData)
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
        Assert.assertEquals(response.getStatusCode(), 200, "Payment approval failed!");
    }


    public String getUserData(String userId) {
        log.log(Level.INFO, "Executing getUserData method");
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("cust_id", userId);
        response = invokeGetRequestWithQueryParams(roasterBaseUrl+"/apis/Customer_detail_v2/get_customer_details/", payLoad, commonHeaders(),cookiesData);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        String hashedEmail = response.jsonPath().getString("data.customer_details.primary_email");
        return  hashedEmail;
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

    public static Map<String, String> getCookieData(String dpEmail, String dpPwd) {
        log.log(Level.INFO, "------Authorizing Api Access------");
        HashMap<Object, Object> formParams = new HashMap<>();
        formParams.put("email", dpEmail);
        formParams.put("password", dpPwd);
        response = invokePostRequestWithMultiPart(roasterBaseUrl + "/welcome/verify_user", formParams);

        Assert.assertEquals(200, response.statusCode());
        String rToken = response.jsonPath().getString("rosterV2_access");
        String dnjToken = response.jsonPath().getString("django_access_token");
        String sessionId = response.getCookie("ci_session");
        HashMap<String, String> cookiesData = new HashMap<String, String>();
        cookiesData.put("ci_session", sessionId);
        cookiesData.put("rosterV2_access", rToken);
        cookiesData.put("django_access_token", dnjToken);
        return cookiesData;
    }

}
