package utility;

import configurator.BaseClass;
import org.testng.annotations.Test;

public class PropertiesReader extends BaseClass {
    public static String baseURl = null;
    public static String synapseUrl = null;
    public static String projectID = testData.get("projectID");
    public static String floorID = testData.get("floorID");
    public static String token = testData.get("token");
    public static String nucleusUrl = testData.get("nucleusUrl");
    public static String priceVersion = testData.get("priceVersion");
    public static String orderProfileType = testData.get("orderProfileType");
    public static String browser = testData.get("browser");
    public static String cityId = testData.get("cityCode");
    public static String TwoddRequired = testData.get("2DDRequired");
    public static int modulesInRoom = Integer.parseInt(testData.get("modulesInRoom"));
    public static String emailSubject = testData.get("emailSubject");
    public static String emailContent = testData.get("emailContent");
    public static String toEmails = testData.get("toEmails");
    public static String ccEmails = testData.get("ccEmails");
    public static String senderEmail = testData.get("senderEmail");
    public static String gmailPassword = testData.get("gmail.app.password");
    public static String isCarcass = testData.get("isCarcassRequired");
    public static String isShutter = testData.get("isShutterRequired");
    public static String isInternals = testData.get("isInternalRequired");
    public static String isAccessories = testData.get("isAccessoriesRequired");
    public static String environment = testData.get("projectEnvironment");


 static {
        if (environment.equalsIgnoreCase("prod")){
            baseURl = testData.get("prodBaseURL");
            synapseUrl=testData.get("prodSynapseUrl");
        }else {
            baseURl = testData.get("preProdBaseURL");
            synapseUrl=testData.get("preProdSynapseUrl");
        }
    }
}
