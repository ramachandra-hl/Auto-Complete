package test;

import configurator.BaseClass;
import io.restassured.response.Response;
import org.json.simple.JSONObject;
import services.*;
import utility.PropertiesReader;
import utility.Utilities;

import java.util.HashMap;
import java.util.Map;

public class TestConfig extends BaseClass {
    // Store necessary variables
    String projectID = PropertiesReader.projectID;
    String floorID ;
    Response response;
    Map<String, String> token = addingHeader(new UrlService().getSpaceCraftToken());
    RoomService roomService = new RoomService();
    ModuleService moduleService = new ModuleService();
    SynapseService synapseService = new SynapseService();
    Utilities utilities = new Utilities();

    String isCarcass = PropertiesReader.isCarcass!= null ? PropertiesReader.isCarcass: "FALSE";
    String isShutter = PropertiesReader.isShutter!= null ? PropertiesReader.isShutter : "FALSE";
    String isInternals = PropertiesReader.isInternals!= null ? PropertiesReader.isInternals : "FALSE";
    String isAccessories = PropertiesReader.isAccessories!= null? PropertiesReader.isAccessories : "FALSE";


    TestConfig(){
        response = roomService.getProjectDetails(projectID,token);
        floorID= response.jsonPath().getString("selectedFloorId");
    }
}
