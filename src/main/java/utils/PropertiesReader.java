package utils;

import configurator.BaseClass;
import java.util.Map;

public class PropertiesReader extends BaseClass {
    public static String baseURl = null;
    public static String ScProUrl = null;
    public static String synapseUrl = null;
    public static String hdsSynapseUrl = null;
    public static String roasterBaseUrl = null;
    public static String logged_in_user_id = null;
    public static String appointment_venue = null;
    public static String rosterCookies = null;
    public static String dp_email = null;
    public static String dp_password = null;
    public static String finance_dp = null;
    public static String finance_Password = null;
    public static String isCarcass=null;
    public static String isShutter=null;
    public static String isInternals=null;
    public static String isHandleRequired=null;
    public static String isAccessories=null;

    // Test Data Variables
    public static int leadCount = Integer.parseInt((String) testData.getOrDefault("totalLeadsToCreate", "1"));
    public static String customerId = (String) testData.getOrDefault("customerId", "");
    public static String projectID = (String) testData.getOrDefault("projectID", "");
    public static String floorID = (String) testData.getOrDefault("floorID", "");
    public static String token = (String) testData.getOrDefault("token", "");
    public static String browser = (String) testData.getOrDefault("browser", "");
    public static String TwoddRequired = (String) testData.getOrDefault("2DDRequired", "");
    public static int modulesInRoom = Integer.parseInt((String) testData.getOrDefault("modulesInRoom", "0"));
    public static String emailSubject = (String) testData.getOrDefault("emailSubject", "");
    public static String emailContent = (String) testData.getOrDefault("emailContent", "");
    public static String toEmails = (String) testData.getOrDefault("toEmails", "");
    public static String ccEmails = (String) testData.getOrDefault("ccEmails", "");
    public static String senderEmail = (String) testData.getOrDefault("senderEmail", "");
    public static String gmailPassword = (String) testData.getOrDefault("gmail.app.password", "");
    public static String environment = (String) testData.getOrDefault("environment", "");
    public static String mobileNoStarting2digitPrefix = (String) testData.getOrDefault("mobileNoStarting2digitPrefix", "");
    public static String projectName = (String) testData.getOrDefault("projectName", "");
    public static String customerGmailStartingPrefix = (String) testData.getOrDefault("customerGmailStartingPrefix", "");
    public static String gmailDomain = (String) testData.getOrDefault("gmailDomain", "");
    public static int lastProcessedLeadIndex = Integer.parseInt((String) testData.getOrDefault("lastProcessedLeadIndex", ""));
    public static String isSingleInputMode= (String) testData.get("isSingleInputMode");
    public static String filedDate =(String) testData.getOrDefault("leadScriptRunDate", "");
    public static String isInFillDataRequired = (String) testData.getOrDefault("isInFillDataRequired", "");
    public static String isQPModules =(String) testData.getOrDefault("isQPModules","");
    public static String testType = (String) testData.getOrDefault("testType", "");// Environment Data Maps
    public static Map<String, Object> environments = (Map<String, Object>) testData.get("projectEnvironments");
    public static Map<String, Object> login_Credential = (Map<String, Object>) testData.get("login_Credential");
    public static Map<String, String> preprod = getSubMap(environments, "Preprod");


    private static void initializeEnvironment(String env) {
        Map<String, String> envData = getSubMap(environments, env);
        Map<String, String> loginData = getSubMap(login_Credential, env);

        if (envData == null || loginData == null) {
            throw new IllegalStateException("Environment or login credentials not found for: " + env);
        }
        ScProUrl=envData.getOrDefault("ScProUrl","");
        baseURl = envData.getOrDefault("BaseURL", "");
        synapseUrl = envData.getOrDefault("SynapseUrl", "");
        hdsSynapseUrl = envData.getOrDefault("HdsSynapseUrl", "");
        roasterBaseUrl = envData.getOrDefault("RoasterBaseUrl", "");
        rosterCookies = envData.getOrDefault("cookies", "");
        finance_dp=loginData.getOrDefault("finance_email", "");
        finance_Password = loginData.getOrDefault("finance_password", "");
        logged_in_user_id = loginData.getOrDefault("logged_in_user_id", "");
        dp_email = loginData.getOrDefault("dp_email", "");
        dp_password = loginData.getOrDefault("dp_password", "");
        appointment_venue = String.valueOf(testData.getOrDefault(env + "Appointment_venue", ""));
    }

    private static void initializeRequirements(String testType){
        if (testType.equalsIgnoreCase("sanityTest")){
            isCarcass = "true";
            isShutter = "true";
            isAccessories = "true";
            isHandleRequired ="true";
            isInternals="true";
        }else{
              isCarcass = (String) testData.getOrDefault("isCarcassRequired", "");
              isShutter = (String) testData.getOrDefault("isShutterRequired", "");
              isInternals = (String) testData.getOrDefault("isInternalRequired", "");
              isHandleRequired = (String) testData.getOrDefault("isHandleRequired", "");
              isAccessories = (String) testData.getOrDefault("isAccessoriesRequired", "");
        }

    }

    static {

        if (environment != null && !environment.isEmpty()) {
            initializeEnvironment(environment);
            initializeRequirements(testType);
        } else {
            throw new IllegalStateException("Environment variable is not set.");
        }
    }

    private static Map<String, String> getSubMap(Map<String, Object> parentMap, String key) {
        if (parentMap == null || key == null) return null;
        for (String mapKey : parentMap.keySet()) {
            if (mapKey.equalsIgnoreCase(key)) {
                Object value = parentMap.get(mapKey);
                if (value instanceof Map) {
                    return (Map<String, String>) value;
                }
            }
        }
        return null;
    }
}