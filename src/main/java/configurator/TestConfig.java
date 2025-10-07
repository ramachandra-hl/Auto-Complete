package configurator;

import io.restassured.response.Response;
import services.*;
import utils.PropertiesReader;
import utils.Utilities;

import java.util.Map;

public class TestConfig extends BaseClass {

    public static String projectID;
    public static String floorID;
    public static String user_id;
    public static String dp_id;
    public static String customerId;
    Response response;

    public RoomService roomService = new RoomService();
    public ModuleService moduleService = new ModuleService();
    public SynapseService synapseService = new SynapseService();
    public ScBackendService scBackendService = new ScBackendService();
    public Utilities utilities = new Utilities();

    public Map<String, String> token = buildAuthorizationHeader(new UrlService().getSpaceCraftToken());

    public String isCarcass = PropertiesReader.isCarcass != null ? PropertiesReader.isCarcass : "FALSE";
    public String isShutter = PropertiesReader.isShutter != null ? PropertiesReader.isShutter : "FALSE";
    public String isInternals = PropertiesReader.isInternals != null ? PropertiesReader.isInternals : "FALSE";
    public String isAccessories = PropertiesReader.isAccessories != null ? PropertiesReader.isAccessories : "FALSE";


    public TestConfig() {
        initializeProjectDetails();
    }

    private void initializeProjectDetails() {
        projectID = PropertiesReader.projectID;
        response = roomService.getProjectDetails(projectID, token);

        if (response != null && response.getStatusCode() == 200) {
            floorID = response.jsonPath().getString("selectedFloorId");
            // Extract user details from API response
            orderProfileType = response.jsonPath().getString("customer.orderProfile").toUpperCase();
            projectCreationDate=response.jsonPath().getString("createdTimeStampMillis");
            priceVersion = response.jsonPath().getString("priceVersion");
            hdsPriceVersion = response.jsonPath().getString("hdsPriceVersion");
            cityCode = response.jsonPath().getString("cityId");
            user_id = response.jsonPath().getString("customer.userId");
            dp_id = response.jsonPath().getString("dp.email");
            customerId = response.jsonPath().getString("customer.customerId");
            catalogCity = response.jsonPath().getString("property.catalogCity");
            System.out.println("🔍 [Current Project Info] 🔽"+
                    "\n   🏷️ orderProfileType ️️️➡️ " + orderProfileType +
                    "\n   💰 priceVersion ➡️ " + priceVersion +
                    "\n   💰 hdsPriceVersion ➡️ " + hdsPriceVersion +
                    "\n   🌆 cityCode ➡️ " + cityCode);
        } else {
            log.error("Failed to fetch project details for projectID: {}", projectID);
        }
    }

}
