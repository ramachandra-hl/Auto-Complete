package services;

import configurator.BaseClass;
import io.restassured.response.Response;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.json.simple.parser.ParseException;
import org.testng.Assert;
import org.testng.annotations.Test;
import utility.PropertiesReader;
import utility.UpdateJsons;
import utility.Utilities;

import java.io.IOException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class RoasterService extends BaseClass {

    private final static Logger log = LogManager.getLogger(RoasterService.class);
    Map<String, Object> payloadData, formParams;
    Response response;
    static String payloadPath = "Payloads/Roster/";
    Map<String, String> data;
   static String token = generateToken();
    public static Map<String, String> commonHeaders(){
        // Set the request headers
        Map<String, String> headers = new HashMap<>();
        headers.put("accept", "application/json, text/plain, */*");
        headers.put("accept-language", "en-US,en;q=0.9");
        headers.put("authorization", "Bearer "+ token);
        headers.put("cookie", "traffic_source=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null|landingpage=website-preprod.homelane.com/sc-quotes/f4f1cdc0-fd30-46e9-9489-ea3a57e23d67; first_interaction=utmcsr=direct|device=null|keyword=null|position=null|adgroup_id=null; session_date=28/10/2024; _vwo_uuid=D1A268D4533A6473771A699F20BA9B8BD; _vwo_ds=3%241730118359%3A29.97085574%3A%3A; _vis_opt_s=1%7C; _gcl_au=1.1.1686710418.1730118360; _tgpc=3a42702c-7149-577f-aaeb-30f67eb88b61; _tglksd=eyJzIjoiY2QxZTBlY2EtZmRkNS01ZjU0LWFkOWUtYzRjY2RjYjM4MTg2Iiwic3QiOjE3MzAxMTgzNjAzMjIsInNvZCI6InNwYWNlY3JhZnQtZGV2LTQuaG9tZWxhbmUuY29tIiwic29kdCI6MTczMDExODM2MDMyMiwic29kcyI6ImMiLCJzb2RzdCI6MTczMDExODM2NjAxNn0=; _uetvid=cae339e0952711efb3152f107db8041e; _ga_G0HBTJ9HSK=GS1.2.1730118362.1.1.1730118366.56.0.0; cto_bundle=hiXJV18lMkJsWk9yWThCRmJNZHhaWW5PJTJGUmxkZWE1ZGFYMjBXOVZXWnJObFVGWCUyQlltc0JreGdvMHFHcXZkZzdodzFjWXZqalRWSWtIVGE0eWo1Z2lkQmElMkI5OTFLN2RmM3NzcnZoWFFnbVZvJTJGcEI0eWdDWEQ4VEEwYm00T2I1M2tsUVg1eUY3b0UxdE1qRzdsYzZpRmE1RFJsbktSZTZRdTRDRWRXTWs3aFlvZGlLRCUyRmIwWGpMd01sQ1IybnJvUkJ4c3NPRUJuMDZWOUx3b2UlMkZ2YkdVSEtTSERVZnclM0QlM0Q; _ga_GPY7DV32LQ=GS1.1.1730118360.1.1.1730118369.51.0.0; _gid=GA1.2.1565813823.1730784043; user_name=testdpcutover1%40homelane.com; cookie_pass=SG0xSBsEzi8P0m4ifX0iSwr1YS00YjRcoZrOaNZHcXY%3D; user_details=eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJtYXBwZWRfbWVudSI6WyIzNCIsIjU5IiwiNjAiLCIzNSIsIjUyIiwiNjIiLCI2NCIsIjY1IiwiNjYiLCI2NyIsIjY4IiwiNzEiLCI3MiIsIjczIiwiODEiLCI5OSIsIjEwNSIsIjEwNiIsIjEwNyIsIjEwOCIsIjEwOSIsIjExMCIsIjExMSIsIjExMiIsIjE0NCIsIjQxIiwiNDIiLCI0NiIsIjQ3IiwiNDMiLCI0NCIsIjEzNSIsIjEzNiIsIjEzNyIsIjE0NyIsIjE1NCIsIjE1NSIsIjE1NiIsIjIwOSIsIjE3MSIsIjIxNyIsIjEyMyIsIjEyNCIsIjI2MyIsIjExMyIsIjExNCIsIjExNiIsIjExNyIsIjExOCIsIjExOSIsIjEyMCIsIjMwMSIsIjMwNSIsIjE0MiIsIjI0OSIsIjMwNyIsIjMwOCIsIjMxNiIsIjMxNyIsIjM1NSIsIjM1NCIsIjM1NyIsIjM2NCIsIjIzOSIsIjE5MCIsIjM3NSIsIjgiLCIxMjIiXSwicm9sZSI6ImRwIiwidXNlcl9uYW1lIjoidGVzdCBEcCBjdXRvdmVyIHVwZGF0ZSIsInVzZXJfaWQiOiIyMDY0NjY3IiwidXNlcl9waWMiOm51bGwsIm1vYl9leHAiOjE3MzExMjQ5MzYsImNpdHkiOiIxIiwiZW1haWwiOiJ0ZXN0ZHBjdXRvdmVyMUBob21lbGFuZS5jb20iLCJjaXR5X25hbWUiOiJCZW5nYWx1cnUiLCJtb2JpbGUiOiI4Nzc3MjE0MzIzIiwib21fZGVmYXVsdF90YWIiOiJkZXNpZ24iLCJleHAiOjE3NjI1NzQ1MzZ9.ikBCMHUm3g22TrANQbSxZSkZ89oLpS_tuF51aO9JDCQ; rosterV2_access=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoiYWNjZXNzIiwiZXhwIjoxNzMxNDcwNTM2LCJqdGkiOiJjNjY2NzBiNzg3M2I0ZDFiODBiNGMxOGZkZDhjYzI1YiIsImlkIjoxOTM2NjAzLCJncm91cHMiOltdfQ.peh_woY7PwWHbWARZznQVGIgdiIuYKPKu2Tiqp4XDIk; rosterV2_refresh=eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJ0b2tlbl90eXBlIjoicmVmcmVzaCIsImV4cCI6MTczMTY0MzMzNiwianRpIjoiMmJhZjg4NzVjN2RiNDVhYWI1ZTBiNWJkOTljYjRiMjYiLCJpZCI6MTkzNjYwMywiZ3JvdXBzIjpbXX0.MDdPDX8SPlpmgJaMK9EOtNq3vnvWCHL_NqjPmRWavFs; _clck=l6ai1e%7C2%7Cfqp%7C0%7C1750; _clsk=1xj42p8%7C1731038545115%7C1%7C1%7Cn.clarity.ms%2Fcollect; _ga=GA1.1.708559775.1729056170; mp_930ff1d63438a667a2a39beaaf781ea4_mixpanel=%7B%22distinct_id%22%3A%20%22%24device%3A192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24device_id%22%3A%20%22192ae312934424-014162277ddfe9-26011951-e1000-192ae312934424%22%2C%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%2C%22__mps%22%3A%20%7B%7D%2C%22__mpso%22%3A%20%7B%22%24initial_referrer%22%3A%20%22https%3A%2F%2Frosters-preprod-new.homelane.com%2Fv2%2Flogin%22%2C%22%24initial_referring_domain%22%3A%20%22rosters-preprod-new.homelane.com%22%7D%2C%22__mpus%22%3A%20%7B%7D%2C%22__mpa%22%3A%20%7B%7D%2C%22__mpu%22%3A%20%7B%7D%2C%22__mpr%22%3A%20%5B%5D%2C%22__mpap%22%3A%20%5B%5D%7D; ci_session=ec51f8abbb4f5006f5e96d8ca4fd767ca7f77fed; _ga_3V06EYW4GV=GS1.1.1731038494.13.1.1731040601.0.0.0; ci_session=b0199a8aaa8866a42c465bf395537db1a1e796dc");
        return headers;
    }

    public Map<String, String> doCreateProLead(String email, String installationCity)
            throws IOException, ParseException, InterruptedException {
        Map<String, String> userData = new HashMap<String, String>();
        String userId = leadGen(email);
        updateAdress(userId);

        String projectId =  updateCustmDetails(userId, email, installationCity);
        userData.put("projectId", projectId);
        userData.put("userId", userId);
        userData.put("email", email);
        System.out.println(userData);
        return userData;
    }

    private String leadGen(String email) throws InterruptedException, IOException, ParseException {
        String id = save_lead1(email);
        Thread.sleep(5000);

        String userId =  save_lead_property(id, email);
        Thread.sleep(5000);

        save_lead3(id);
        Thread.sleep(5000);

        save_lead4(id);
        return userId;
    }

    public String save_lead1(String email) throws IOException, ParseException {
        log.log(Level.INFO, "Submitting customer-details-form");

        // Set the request body
        Map<String, Object> body = new HashMap<>();
        body.put("from_name", "customer-details-form");
        body.put("name", testData.get("name"));
        body.put("email", email);
        body.put("mobile", Utilities.getValidPhoneNumber());
        body.put("city", testData.get("city"));
        body.put("primary_language", testData.get("primary_language"));
        body.put("secondary_language", testData.get("secondary_language"));
        body.put("whatsapp_opt_in", testData.get("whatsapp_opt_in"));
        body.put("channel_partner_id", testData.get("channel_partner_id"));
        body.put("is_showroom_order", testData.get("is_showroom_order"));
        body.put("lead_type", testData.get("lead_type"));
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

        System.out.println(commonHeaders());
        Response res = invokePostRequestWithMapOfObjet("https://rosters-preprod-new.homelane.com/apis/leads/save_lead_new", body, commonHeaders());
        System.out.println(res.asPrettyString());
        Assert.assertEquals(200, res.getStatusCode());
        String SFLeadId = res.jsonPath().getString("data.sf_lead_id");
        System.out.println(SFLeadId);
        return SFLeadId;
    }

    public String save_lead_property(String SFLeadId, String email) throws IOException, ParseException {
        log.log(Level.INFO, "Submitting property-details-form");

        // Define the body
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

        System.out.println(body);

        Response res = invokePostRequestWithMapOfObjet("https://rosters-preprod-new.homelane.com/apis/leads/save_lead_new", body,commonHeaders());
        System.out.println(res.asPrettyString());
        Assert.assertEquals(200, res.getStatusCode());
        String user_id = res.jsonPath().get("data.user_id");
        System.out.println(user_id);
        return user_id;
    }

    public void save_lead3(String SFLeadId) throws IOException, ParseException {


        log.log(Level.INFO, "Submitting timelines-form");
        Map<String, Object> formData = new HashMap<>();
        formData.put("from_name", "timelines-form");
        formData.put("lead_id", SFLeadId);
        formData.put("move_in_date", Utilities.getDateTwoMonthsInTheFuture());
        System.out.println(formData);
        response = invokePostRequestWithMapOfObjet(
                "https://rosters-preprod-new.homelane.com/apis/leads/save_lead_new", formData, commonHeaders());

        log.log(Level.DEBUG, response.body().asString());
         Assert.assertEquals(200, response.statusCode());

    }

    public void save_lead4(String SFLeadId) throws IOException, ParseException {

        log.log(Level.INFO, "Submitting apointment-form");
        Map<String, Object> formData = new HashMap<>();
        formData.put("from_name", "appointments-form");
        formData.put("appointment_venue", testData.get("appointment_venue"));
        formData.put("lead_id", SFLeadId);
        formData.put("appointment_type", "Virtual Meeting");
        formData.put("appointment_date_and_time", Utilities.getTomorrowDate());

        response = invokePostRequestWithMapOfObjet(
                "https://rosters-preprod-new.homelane.com/apis/leads/save_lead_new", formData, commonHeaders());

        log.log(Level.DEBUG, response.body().asString());
         Assert.assertEquals(200, response.statusCode());
    }


    public void assignNearst_Pv_City(String cityName){

        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("lat_lng", "12.9715987,77.5945627");
        Response res = invokeGetRequestWithQueryParams("https://rosters-preprod-new.homelane.com/apis/user/assign_nearest_pv_city/",payLoad,commonHeaders());
        System.out.println(res.asPrettyString());
        Assert.assertEquals(200, res.getStatusCode());
        System.out.println(res.jsonPath().getString("data.nearest_city_id"));
        System.out.println(res.jsonPath().getString("data.nearest_city_name"));

    }
    public void getShowRoomList(String city, String userId){
        String url = "https://rosters-preprod-new.homelane.com/apis/Customer_detail_v2/getShowroomsList/";
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("city_name", city);
        payLoad.put("user_id", userId);

        Response res = invokeGetRequestWithQueryParams(url,payLoad,commonHeaders());
        System.out.println(res.asPrettyString());
        Assert.assertEquals(200, res.getStatusCode());

    }

    public void updateAdress(String userId) throws IOException, ParseException {
        log.log(Level.INFO, "Executing updateAdress Method");

        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("userID", userId);
        dataMap.put("logged_in_user_id", 2064667);
        dataMap.put("customer_address", testData.get("customer_address"));
        dataMap.put("google_address",testData.get("google_address"));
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
        dataMap.put("insShowroom", "a09C2000000A649IAC");
        dataMap.put("project_name", testData.get("project_name"));
        dataMap.put("flat_house_no", 11);
        dataMap.put("property_type", "Apartment");


        response = invokePostRequestWithMapOfObjet("https://rosters-preprod-new.homelane.com/welcome/updateAddressToZohoAndLocalDB", dataMap, commonHeaders());
        log.log(Level.INFO, response.body().asString());
        Assert.assertEquals(200, response.statusCode());
        log.log(Level.INFO, "Address Updated Sucessfully");
    }

    public String updateCustmDetails(String userId, String email, String installationCity) {
        // Construct the request body dynamically using the userId and email parameters
        String requestBody = "{\"user_id\":\"" + userId + "\","
                + "\"email\":\"" + email + "\","
                + "\"dp_email\":\"testdpcutover1@homelane.com\","
                + "\"property_type\":\"Apartment\","
                + "\"property_config\":\"1 BHK\","
                + "\"built_up\":\"999\","
                + "\"move_in_date\":\"2024-11-12T18:30:00.000Z\","
                + "\"city\":\""+installationCity+"\","
                + "\"address\":\"273831111, 11\","
                + "\"checkInFlag\":false,"
                + "\"isPro\":\"1\","
                + "\"autoCreateProject\":false,"
                + "\"possession\":1}";
        System.out.println(requestBody);
        // Call the API method
        Response res = invokePostRequest("https://rosters-preprod-new.homelane.com/apis/quote/updateCustomerDetails", requestBody, commonHeaders());

        Assert.assertEquals(res.getStatusCode(), 200, "Status code mismatch. Expected 200.");
            String project_id = res.jsonPath().getString("SC_project_creation_response.projectId");
        System.out.println(res.asPrettyString());
        System.out.println(project_id);
            return project_id;
    }


    public LinkedHashMap<String, String> getUserData(String userId) {
        log.log(Level.INFO, "Executing getUserData method");
        Map<String, String> payLoad = new HashMap<>();
        payLoad.put("cust_id", userId);
        response = invokeGetRequestWithQueryParams("https://rosters-preprod-new.homelane.com/apis/Customer_detail_v2/get_customer_details/", payLoad, commonHeaders());
        log.log(Level.DEBUG, response.body().asString());
        Assert.assertEquals(200, response.statusCode());
        Assert.assertEquals("Success", response.jsonPath().get("msg"));
        Map<String, String> userDetails = new LinkedHashMap<String, String>();
        userDetails = response.jsonPath().getMap("response");
        return (LinkedHashMap<String, String>) userDetails;
    }

    public void createProject(String city) throws IOException, ParseException, InterruptedException {
        String projectId = "";
        Map<String, String> ad1 = doCreateProLead("hltestpriceversion" + Utilities.getValidPhoneNumber() + "@mailinator.com", city);
        String userId = ad1.get("userId");
        data = getUserData(userId);
        projectId = ad1.get("projectId");
        System.out.println(projectId);
    }

    public static String generateToken(){
        String body = "{\n" +
                "  \"email\": \"C3vLYLpTEEhlR2G2qUG2h1RTBrMJ6MyagfArxDrVLuQ=\",\n" +
                "  \"password\": \"95WDhzw6gOx205niKuZwQQ==\"\n" +
                "}";
        Response res = invokePostRequest( "http://rosters-v2-preprod-sap-cutover.homelane.com/api/v1/auth/login_token/", body);
        String token = res.jsonPath().getString("data.access");
        return token;
    }
}
