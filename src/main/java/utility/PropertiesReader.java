package utility;

import configurator.BaseClass;

public class PropertiesReader extends BaseClass {
    public static String baseURl = testData.get("baseURL");
    public static String projectID = testData.get("projectID");
    public static String floorID = testData.get("floorID");
    public static String token = testData.get("token");
   public  static String  synapseUrl= testData.get("synapseUrl");
   public static String nucleusUrl = testData.get("nucleusUrl");
   public static String priceVersion = testData.get("priceVersion");
   public static  String orderProfileType = testData.get("orderProfileType");
   public static String browser = testData.get("browser");
   public static String  cityId = testData.get("cityCode");
   public static String TwoddRequired = testData.get("2DDRequired");
   public static String emailSubject = testData.get("emailContent");
}
