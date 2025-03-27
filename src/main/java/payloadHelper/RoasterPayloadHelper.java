package payloadHelper;
import utils.Utilities;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

import static utils.PropertiesReader.*;
import static utils.Utilities.*;

public class RoasterPayloadHelper {

    public  Map<String, Object> getCustomerAndPropertyDetailsPayload(String email, int count, Map<String, Object> testData) {

        Map<String, Object> body = new HashMap<>();
        body.put("from_name", "customer-details-form");
        body.put("name", "TestHl_"+convertDateToStringFormat() +count);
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
        body.put("property_type", "Apartment");
        body.put("property_conf", "1 BHK");
        body.put("possession_month", Utilities.getTomorrowDate());
        body.put("property_status", "New");
        body.put("iron_man_id", testData.get("iron_man_id"));
        body.put("email_id", email);
        return body;
    }

    public  Map<String, Object> getPropertyRequirementsPayload(String SFLeadId, Map<String, Object> testData) {
        Map<String, Object> body = new HashMap<>();
        body.put("from_name", "requirements-form");
        body.put("lead_id", SFLeadId);
        body.put("kitchen", "Yes");
        body.put("wardrobes", "0");
        body.put("modular_storage", "No");
        body.put("lose_furniture", "No");
        body.put("hds", "0");
        body.put("budget_range", "1.5L - 4L");
        body.put("postal_code", testData.get("pincode"));
        return body;
    }

    public static Map<String, Object> getTimelineDetailsPayload(String SFLeadId) {
        Map<String, Object> formData = new HashMap<>();
        formData.put("from_name", "timelines-form");
        formData.put("lead_id", SFLeadId);
        formData.put("move_in_date", Utilities.getDateTwoMonthsInTheFuture());
        return formData;
    }

    public  Map<String, Object> getAppointmentDetailsPayload(String SFLeadId, String appointmentVenue) {
        Map<String, Object> formData = new HashMap<>();
        formData.put("from_name", "appointments-form");
        formData.put("appointment_venue", appointmentVenue);
        formData.put("lead_id", SFLeadId);
        formData.put("appointment_type", "Virtual Meeting");
        formData.put("appointment_date_and_time", Utilities.getTomorrowDate());

        return formData;
    }

    public static Map<String, Object> getUpdateAddressPayload(String userId, Map<String, Object> testData) {
        Map<String, Object> dataMap = new HashMap<>();
        dataMap.put("userID", userId);
        dataMap.put("logged_in_user_id", logged_in_user_id);
        dataMap.put("customer_address", testData.get("customer_address"));
        dataMap.put("google_address", testData.get("customer_address"));
        dataMap.put("latitude", testData.get("latitude"));
        dataMap.put("longitude", testData.get("longitude"));
        dataMap.put("address", testData.get("customer_address"));
        dataMap.put("name", testData.get("project_name"));
        dataMap.put("project_unique_id", Utilities.generateRandomString(15));
        dataMap.put("location_type", "Site Visit");
        dataMap.put("city_id", testData.get("city"));
        dataMap.put("ins_city_id", testData.get("city"));
        dataMap.put("ins_city", testData.get("property_city"));
        dataMap.put("user_ins_city", testData.get("property_city"));
        dataMap.put("pincode2", testData.get("pincode"));
        dataMap.put("insShowroom", testData.get("appointment_venue"));
        dataMap.put("project_name", testData.get("project_name"));
        dataMap.put("flat_house_no", 11);
        dataMap.put("property_type", "Apartment");
        return dataMap;
    }


    public  String customerDetailsPayload(String userId, String email, Map<String, Object> testData) {
        return "{\n" +
                "\"user_id\": \""+userId+"\",\n" +
                "\"email\": \""+email+"\",\n" +
                "\"dp_email\": \""+dp_email+"\",\n" +
                "\"property_type\": \"Apartment\",\n" +
                "\"property_config\": \"2 BHK\",\n" +
                "\"built_up\": \"3\",\n" +
                "\"move_in_date\": \"2025-03-20T18:30:00.000Z\",\n" +
                "\"city\": \""+testData.get("property_city")+"\",\n" +
                "\"address\": \""+testData.get("address")+"\",\n" +
                "\"checkInFlag\": false,\n" +
                "\"isPro\": \"1\",\n" +
                "\"autoCreateProject\": false,\n" +
                "\"possession\": 1\n" +
                "}";
    }

    public  String convertHLtoLUXEPayload(String userId, String customerId) {
        return "{\n" +
                "\"user_id\":\"" + userId + "\",\n" +
                "\"custType\":\"Luxe\",\n" +
                "\"customer_id\":\"" + customerId + "\",\n" +
                "\"isProCust\":\"1\"\n" +
                "}";
    }

    public  String paymentForConvertHLtoLUXEPayload(String userId) {
        return "{\n" +
                "\"user_id\":\"" + userId + "\",\n" +
                "\"type\":\"Cash\",\n" +
                "\"update_data\": {\n" +
                "  \"payment_id\":\"121\",\n" +
                "  \"bank_name\":\"\",\n" +
                "  \"amount\":25000,\n" +
                "  \"gateway_txn_id\":\"\",\n" +
                "  \"receipt_date\":\"\",\n" +
                "  \"offline_bank_name\":\"\",\n" +
                "  \"service_type\":1,\n" +
                "  \"payment_type\":\"offline\"\n" +
                "}\n" +
                "}";
    }

    public  String getVerifyOTPPayload(String userId,String otp) {
        return "{\n" +
                "\"cust_id\":\"" + userId + "\",\n" +
                "\"action\":\"verify\",\n" +
                "\"otp\":\"" + otp + "\"\n" +
                "}";
    }

    public  Map<String, Object> getMarkDepositedPayload(){
        Map<String, Object> formData = new HashMap<>();
        formData.put("deposit_date", Utilities.getTodayDate());
        formData.put("ref_number", "123456789");
        formData.put("service_type", "1");
        File file = new File("Configurations/PaymentSlips/HomeLane_Luxe_Ack_Slip_773_isLuxe=1.pdf");
        formData.put("file_upload", file);
        return formData;
    }

    public  String getSendOTPPayload(String userId) {
        return "{\n" +
                "\"cust_id\":\"" + userId + "\",\n" +
                "\"action\":\"send\"\n" +
                "}";
    }

    public  String CheckInStatusPayload(String userId) {
        return "{\n" +
                "  \"time\": \"2025-03-11T10:49:00.525Z\",\n" +
                "  \"user_id\": \"" + userId + "\",\n" +
                "  \"type\": \"auto\",\n" +
                "  \"meeting_type\": \"showroom\",\n" +
                "  \"logged_in_id\": \"" + logged_in_user_id + "\"\n" +
                "}";
    }

    public String getGenerateTokenPayload(){
        return  "{\n" + "  \"email\": \"C3vLYLpTEEhlR2G2qUG2h1RTBrMJ6MyagfArxDrVLuQ=\",\n" + "  \"password\": \"95WDhzw6gOx205niKuZwQQ==\"\n" + "}";
    }

    public Map<String, Object> getSendFirstMeetingEmailPayload(String customerId){
        Map<String, Object> formParams = new HashMap<>();
        formParams.put("customerID", customerId);
        formParams.put("additional_note", "NA");
        formParams.put("template_name", "first-meeting-nps_rebrand");
        return formParams;
    }
}

