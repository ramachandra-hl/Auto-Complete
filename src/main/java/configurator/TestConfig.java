package configurator;

import io.restassured.response.Response;
import services.*;
import utils.PropertiesReader;
import utils.Utilities;

import java.util.Map;

public class TestConfig extends BaseClass {
    // Store necessary variables
    public static String projectID;
    public static String floorID;

    public static String userId;
    public static String dpEmail;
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
            userId = response.jsonPath().getString("customer.userId");
            dpEmail = response.jsonPath().getString("dp.email");
            customerId = response.jsonPath().getString("customer.customerId");

        } else {
            log.error("Failed to fetch project details for projectID: {}", projectID);
        }
    }

}
