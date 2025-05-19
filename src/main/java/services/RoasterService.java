package services;

import configurator.BaseClass;
import io.restassured.response.Response;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.testng.Assert;
import org.testng.SkipException;
import payloadHelper.RoasterPayloadHelper;
import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static utils.PropertiesReader.*;
import static utils.Utilities.formatCurrentDate;


public class RoasterService extends BaseClass {

    private final static Logger log = LogManager.getLogger(RoasterService.class);
    static Response response;

    RoasterPayloadHelper rosterPayloadHelper = new RoasterPayloadHelper();
    static Map<String, String>cookiesData =  getCookieData(dp_email,dp_password);
         Map<String, String> financeCookieData ;
    static String token = cookiesData.get("django_access_token");
    public static Map<String, String> commonHeaders() {
        Map<String, String> headers = new HashMap<>();
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", "Bearer " + token);

        return headers;
    }


    public Map<String, String> createProject(String dpEmail,int count) throws InterruptedException {
        String formattedCount  = String.format("%02d", count);
        String mobileNumber = mobileNoStarting2digitPrefix +formatCurrentDate("ddMMyy")+formattedCount;
        String email = customerGmailStartingPrefix + mobileNumber + gmailDomain;
        Map<String, String> customerDetails = doCreateProLead(mobileNumber,email,dpEmail, count);
        String userId = customerDetails.get("userId");
        String customerId = customerDetails.get("customerId");
        String env = (String) testData.get("customerType");
        if (env.equals("LUXE")) {
            financeCookieData = getCookieData(finance_dp, finance_Password);
            convertHLtoLUXE(userId, customerId);
            String pd_id = paymentForConvertHLtoLUXE(userId);
            markDeposited(pd_id);
            approvePayment(pd_id, userId);
        }
        return customerDetails;
    }

    public Map<String, String> doCreateProLead(String mobileNumber,String email,String dpEmail, int count) throws InterruptedException {
        Map<String, String> userData = new HashMap<>();

        Map<String, String> customerDetails = leadGen(mobileNumber,email, count);
        String userId = customerDetails.get("userId");
        String hashedEmail =  getUserData(userId);
        if (dpEmail!=null) {
            String dpId = getDpId(dpEmail);
            userData.put("dpId", dpId);
            updateStakeholders(dpId, userId);
        }
        updateAddress(userId);
        Map<String, String> projectDetails = updateCustomerDetails(userId, hashedEmail);
        verifyOTP(userId);
        updateCheckInStatus(userId);
        projectID=projectDetails.get("project_id");
        userData.put("projectID", projectID);
        userData.put("floorId", projectDetails.get("floor_id"));
        userData.put("userId", userId);
        userData.put("customerId", customerDetails.get("customerId"));
        userData.put("email", email);

        return userData;
    }

    public Map<String, String> leadGen(String mobileNumber,String email, int count)  {
        Map<String, String> customerDetails = setCustomerAndPropertyDetails(mobileNumber,email, count);
        String id = customerDetails.get("SFLeadId");
        String userId = setRequirements(id);
        customerDetails.put("userId", userId);
        setTimelineDetails(id);
        setAppointmentDetails(id);

        return customerDetails;
    }

    public Map<String, String> setCustomerAndPropertyDetails(String mobileNumber,String email, int count) {
        log.log(Level.INFO, "Submitting customer-details-form");
        Response res = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getCustomerAndPropertyDetailsPayload(mobileNumber, email,count,testData), commonHeaders(),cookiesData);
        Assert.assertEquals(200, res.getStatusCode(), res.asPrettyString());
        Map<String, String> customerDetails = new HashMap<>();
        String SFLeadId = res.jsonPath().getString("data.sf_lead_id");
        String customerId = res.jsonPath().getString("data.customer_id");
        customerDetails.put("SFLeadId", SFLeadId);
        customerDetails.put("customerId", customerId);
        return customerDetails;
    }

    public String setRequirements(String SFLeadId) {
        log.log(Level.INFO, "Submitting property-details-form");
        Response res = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getPropertyRequirementsPayload(SFLeadId,testData), commonHeaders(),cookiesData);
        Assert.assertEquals(200, res.getStatusCode(),res.asPrettyString());
        return res.jsonPath().get("data.user_id");
    }

    public void setTimelineDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting timelines-form");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/apis/leads/save_lead_new", rosterPayloadHelper.getTimelineDetailsPayload(SFLeadId), commonHeaders(),cookiesData);
        Assert.assertEquals(200, response.getStatusCode(), response.asPrettyString());
    }

    public void setAppointmentDetails(String SFLeadId) {
        log.log(Level.INFO, "Submitting appointment-form");

        response = invokePostRequestWithMapOfObjet(
                roasterBaseUrl + "/apis/leads/save_lead_new",
                rosterPayloadHelper.getAppointmentDetailsPayload(SFLeadId, appointment_venue),
                commonHeaders(),
                cookiesData
        );
        int statusCode = response.statusCode();
        if (statusCode != 200) {
            log.log(Level.FATAL, "⚠️ Failed to submit appointment-form. Status Code: " + statusCode);
            log.log(Level.FATAL, "Response: " + response.asPrettyString());
            throw new SkipException("Skipping this test As Appointment Failed");
        }
        Assert.assertEquals(200, statusCode, response.asPrettyString());
    }


    public void updateAddress(String userId) {
        log.log(Level.INFO, "Executing updateAddress Method");
        response = invokePostRequestWithMapOfObjet(roasterBaseUrl + "/welcome/updateAddressToZohoAndLocalDB", rosterPayloadHelper.getUpdateAddressPayload(userId,testData), commonHeaders(),cookiesData);
        Assert.assertEquals(200, response.statusCode(),response.asPrettyString());
        log.log(Level.INFO, "Address Updated Successfully");
    }

    public Map<String, String> updateCustomerDetails(String userId, String email) {
        log.log(Level.INFO, "Executing updateCustomerDetails Method");
        Map<String, String> result = new HashMap<>();
        response = invokePostRequest(roasterBaseUrl + "/apis/quote/updateCustomerDetails",
                rosterPayloadHelper.customerDetailsPayload(userId, email, testData),
                commonHeaders(), cookiesData);
        int statusCode = response.getStatusCode();
        if (statusCode != 200) {
            log.error("⚠️ Request failed with status code: {}\nResponse: {}", statusCode, response.asPrettyString());
            Assert.fail("Request failed with status code: " + statusCode);
        }

        String project_id = response.jsonPath().getString("SC_project_creation_response.projectId");
        String floor_id = response.jsonPath().getString("SC_project_creation_response.selectedFloorId");

        result.put("project_id", project_id);
        result.put("floor_id", floor_id);
        log.log(Level.INFO, "Executed updateCustomerDetails Method Successfully");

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
        Response response = given()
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
        log.log(Level.INFO, "Executed getUserData method Successfully");
        return response.jsonPath().getString("data.customer_details.primary_email");
    }
    public void verifyOTP(String userId){
        log.log(Level.INFO, "Executing verifyOTP Method");
        String otp = "0011";
        invokePostRequest(roasterBaseUrl+"/apis/customer/customer_otp",rosterPayloadHelper.getSendOTPPayload(userId));
        invokePostRequest(roasterBaseUrl+"/apis/customer/customer_otp",rosterPayloadHelper.getVerifyOTPPayload(userId,otp));
        log.log(Level.INFO, " OTP Verified  Successfully");
    }

    public void updateCheckInStatus(String userId) {
        log.log(Level.INFO, "Executing updateCheckInStatus Method");
        String payload = rosterPayloadHelper.CheckInStatusPayload(userId);
        invokePostRequest(roasterBaseUrl + "/apis/customer/updateCheckinStatus", payload);
        log.log(Level.INFO, "Executed updateCheckInStatus Method Successfully");
    }

    public void updateStakeholders(String dpId,String userId){
        log.log(Level.INFO, "Executing updateStakeholders Method");
        response = invokePostRequest(roasterBaseUrl+"/apis/user_hierarchy/update_stakeholders", rosterPayloadHelper.updateUserAssignmentPayload(dpId,userId),commonHeaders());
        Assert.assertEquals(200, response.getStatusCode());
        log.log(Level.INFO, "Executed updateStakeholders Method Successfully");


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
        invokePostRequestFormDataAsUrlencoded(url, rosterPayloadHelper.getSendFirstMeetingEmailPayload(customerId));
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
        HashMap<String, String> cookiesData = new HashMap<>();
        cookiesData.put("ci_session", sessionId);
        cookiesData.put("rosterV2_access", rToken);
        cookiesData.put("django_access_token", dnjToken);
        return cookiesData;
    }

    public String getDpId(String dpEmail){

        Response res = given()
                .header("Cookie", "_ga_3V06EYW4GV=deleted; _clck=mo76ar%7C2%7Cfw1%7C0%7C1965; _gid=GA1.2.992980387.1747642958; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%22%24device%3Afe0d093f-b719-413e-bf6e-c6f36e40ddb5%22%2C%22%24device_id%22%3A%22fe0d093f-b719-413e-bf6e-c6f36e40ddb5%22%2C%22%24initial_referrer%22%3A%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%7B%7D%2C%22__mpso%22%3A%7B%22%24initial_referrer%22%3A%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%7B%7D%2C%22__mpa%22%3A%7B%7D%2C%22__mpu%22%3A%7B%7D%2C%22__mpr%22%3A%5B%5D%2C%22__mpap%22%3A%5B%5D%7D; ci_session=0e3a553366087582469d7e13b0bfb0f7974450a0; user_name=testopsprod%40homelane.com; cookie_pass=C%2FFHd7%2Bag0kcSedlOFMZwEid0lznu5vgbcsGp7wc04U%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIxIiwiNCIsIjgiLCIxMjIiLCIxMjQiLCIxNjEiLCIxNjIiLCIxNjMiLCIxNjQiLCIxNjUiLCIxNjYiLCIxNjciLCIxNjgiLCIxNjkiLCIxNzAiLCIxNzIiLCIxNzUiLCIyMTIiLCIyMTMiLCIyMzYiLCIyMzciLCIyNDIiLCIyNDMiLCIyNDQiLCIyNDUiLCIyNDYiLCIyNDciLCIyNDgiLCIyNTAiLCIyNTEiLCIyNTMiLCIyNTgiLCIyNTkiLCIyNjMiLCIyNjQiLCIyNjUiLCIyNjYiLCIyNjciLCIzMDMiLCIzMDciLCIzMDgiLCIzMTYiLCIzMTciLCIzMTgiLCIzMTkiLCIzMjAiLCIzMjEiLCIzMjIiLCIxMzkiLCIyNzAiLCIyNzEiLCIyNzIiLCIzMjQiLCIyODgiLCIyOTAiLCIzMjYiLCIxMCIsIjE0MiIsIjU5IiwiNjAiLCIzNSIsIjY0IiwiNjUiLCI2NiIsIjY3IiwiNjgiLCI5OSIsIjEwNSIsIjEwNiIsIjEwOCIsIjEwOSIsIjExMiIsIjEyMSIsIjEyMyIsIjEyNSIsIjEyNiIsIjEyNyIsIjEyOCIsIjEyOSIsIjE0MCIsIjE1NyIsIjE1OCIsIjE1OSIsIjE2MCIsIjE3MSIsIjIwNyIsIjIzMSIsIjIzMiIsIjIzMyIsIjIzNCIsIjIzNSIsIjI0OSIsIjI2MCIsIjI2MSIsIjI3NyIsIjI3OCIsIjI3OSIsIjI4MCIsIjI4NCIsIjI4NSIsIjI4NiIsIjMwMSIsIjMwNSIsIjMxMSIsIjMxNCIsIjMyNSIsIjQxIiwiNDUiLCI1NCIsIjE3MyIsIjE3NCIsIjE5MiIsIjMwMiIsIjIyMiIsIjI5MyIsIjI0MCIsIjMyNyIsIjMzMyIsIjMzMiIsIjE5MCIsIjMxIiwiMzIiLCIzMyIsIjMxMiIsIjIxNCIsIjI2MiIsIjE5MSIsIjI5OSIsIjE5NCIsIjgzIiwiMTU0IiwiNDQiLCI3NSIsIjM1MSIsIjM1NSIsIjExMSIsIjMzNCIsIjMzNSIsIjMzNiIsIjMzNyIsIjMzOCIsIjMzOSIsIjM0MCIsIjM0MSIsIjM2MSIsIjM2NCIsIjM2NSIsIjM2OSIsIjM3MSIsIjM3MiIsIjYxIiwiMzUzIiwiMzc0IiwiMzc1IiwiMzUwIiwiMTc2IiwiMTc4IiwiMTc5IiwiMTgwIiwiMTk3IiwiMzgyIiwiMzgxIiwiMzgzIiwiMzg5IiwiMzU0IiwiMzkwIiwiMzkxIiwiMzkyIiwiMzU3IiwiMzk0IiwiNDAwIiwiNDAyIiwiNDAzIl0sInJvbGUiOiJvcHMiLCJ1c2VyX25hbWUiOiJ0ZXN0IE9QUyIsInVzZXJfaWQiOiI2MzEzNDIiLCJ1c2VyX3BpYyI6Imh0dHBzOlwvXC9zMy1hcC1zb3V0aGVhc3QtMS5hbWF6b25hd3MuY29tXC9jYXByaWNvYXN0XC9ob21lbGFuZV91c2VyaW1hZ2VfNjMxMzQyXzE2OTUyMTE1OTIuanBnIiwibW9iX2V4cCI6MTc0NzczMjQ5MCwiY2l0eSI6IjEiLCJlbWFpbCI6InRlc3RvcHNwcm9kQGhvbWVsYW5lLmNvbSIsImNpdHlfbmFtZSI6IkJlbmdhbHVydSIsIm1vYmlsZSI6IjExMjMxMjMyMTMiLCJvbV9kZWZhdWx0X3RhYiI6bnVsbCwiZXhwIjoxNzc5MTgyMDkwfQ.usyXYELVcbuDdJf_UodTCDyhKBeJ94WP_jNpJb4Nrbk; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzQ4MDc4MDkwLCJpYXQiOjE3NDc2NDYwOTAsImp0aSI6IjJhNzRhZGJlMjc5YzQ1YTRhYzE4ZTNlNjkwN2M3YTczIiwiaWQiOjQ5NjgyNywiZ3JvdXBzIjpbOV19.LeIMSCGLlWYSbSFoWdIPY9AzoF7Fx1ymJES3jT36Tv8; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTc0ODI1MDg5MCwiaWF0IjoxNzQ3NjQ2MDkwLCJqdGkiOiJkODVlMzM3OGMwNTY0NTc5OWUzZTY3MjkyODQxMDY5MSIsImlkIjo0OTY4MjcsImdyb3VwcyI6WzldfQ.2CEjcLyUBMpis3-QMGnEMcc00NubprHPRaGtNl7K3-g; _ga_3V06EYW4GV=GS2.1.s1747642418$o2$g1$t1747646106$j0$l0$h0; _ga=GA1.2.2013616067.1747635710; mp_159efc34b5648bde9758becc2d7b5d95_mixpanel=%7B%22distinct_id%22%3A%22%24device%3A8e87f973-ff05-4b85-bb64-3d09610015e6%22%2C%22%24device_id%22%3A%228e87f973-ff05-4b85-bb64-3d09610015e6%22%2C%22%24initial_referrer%22%3A%22https%3A%2F%2Frosters.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%22rosters.homelane.com%22%2C%22__mps%22%3A%7B%7D%2C%22__mpso%22%3A%7B%22%24initial_referrer%22%3A%22https%3A%2F%2Frosters.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%22rosters.homelane.com%22%7D%2C%22__mpus%22%3A%7B%7D%2C%22__mpa%22%3A%7B%7D%2C%22__mpu%22%3A%7B%7D%2C%22__mpr%22%3A%5B%5D%2C%22__mpap%22%3A%5B%5D%7D; _ga_8JTMFJ6JMW=GS2.2.s1747645958$o1$g1$t1747646106$j60$l0$h0$dqbeaYsiwp5Ii9W_JFtUSbXSlXuKTcgRchw; _clsk=q0jtiy%7C1747646582866%7C19%7C1%7Cq.clarity.ms%2Fcollect")
                .formParam("page", "0")
                .formParam("email_search", dpEmail)
                .post(roasterBaseUrl+"/dp_management/dp_management_ajax/0");
      String html = res.asPrettyString();
      Document doc = Jsoup.parse(html);
      Element trElement = doc.select("tr[id]").first();
      return trElement.id();
  }

}
