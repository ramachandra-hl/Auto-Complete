package utility;

import configurator.BaseClass;
import java.util.Map;

public class PropertiesReader extends BaseClass {
    public static String baseURl = null;
    public static String synapseUrl = null;
    public static String roasterBaseUrl= null;
    public static String  logged_in_user_id = null;
    public static String appointment_venue = null;
    public static String rosterCookies = null;
    public static String dp_email = null;
    public static int leadCount =Integer.parseInt ((String) testData.get("leadCount"));
    public static String customerId= (String) testData.get("customerId");
    public static String projectID = (String) testData.get("projectID");
    public static String floorID = (String) testData.get("floorID");
    public static String token = (String) testData.get("token");
    public static String nucleusUrl = (String) testData.get("nucleusUrl");
    public static String priceVersion = (String) testData.get("priceVersion");
    public static String orderProfileType = (String) testData.get("orderProfileType");
    public static String browser = (String) testData.get("browser");
    public static String cityId = (String) testData.get("cityCode");
    public static String TwoddRequired = (String) testData.get("2DDRequired");
    public static int modulesInRoom = Integer.parseInt((String) testData.get("modulesInRoom"));
    public static String emailSubject = (String) testData.get("emailSubject");
    public static String emailContent = (String) testData.get("emailContent");
    public static String toEmails = (String) testData.get("toEmails");
    public static String ccEmails = (String) testData.get("ccEmails");
    public static String senderEmail = (String) testData.get("senderEmail");
    public static String gmailPassword = (String) testData.get("gmail.app.password");
    public static String isCarcass = (String) testData.get("isCarcassRequired");
    public static String isShutter = (String) testData.get("isShutterRequired");
    public static String isInternals = (String) testData.get("isInternalRequired");
    public static String isAccessories = (String) testData.get("isAccessoriesRequired");
    public static String environment = (String) testData.get("projectEnvironment");
    public static Map<String, Object> environments = (Map<String, Object>) testData.get("projectEnvironments");
    public static  Map<String,Object> login_Credential =(Map<String, Object>) testData.get("login_Credential");
    public static   Map<String, String> preprod = (Map<String, String>) environments.get("Preprod");
    public static Map<String, String> prod = (Map<String, String>) environments.get("prod");
    public static Map<String, String>prod_logins = (Map<String, String>) login_Credential.get("prod");
    public static Map<String, String>preProd_logins = (Map<String, String>) login_Credential.get("prod");


    static {
        if (environment.equalsIgnoreCase("prod")){
            baseURl =  prod.get("BaseURL");
            synapseUrl=  prod.get("SynapseUrl");
            roasterBaseUrl= prod.get("RoasterBaseUrl");
            rosterCookies = prod.get("cookies");
            logged_in_user_id = prod_logins.get("logged_in_user_id");
            dp_email = prod_logins.get("dp_email");
            appointment_venue= (String) testData.get("prodAppointment_venue");

        }else if (environment.equalsIgnoreCase("preProd")) {
            baseURl =  preprod.get("BaseURL");
            synapseUrl=  preprod.get("SynapseUrl");
            roasterBaseUrl=preprod.get("RoasterBaseUrl");
            rosterCookies = preprod.get("cookies");
            logged_in_user_id = preProd_logins.get("logged_in_user_id");
            appointment_venue= (String) testData.get("preProdAppointment_venue");
            dp_email = preProd_logins.get("dp_email");
        }
    }
}
