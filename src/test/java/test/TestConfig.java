package test;

import configurator.BaseClass;
import io.restassured.response.Response;
import services.*;
import utility.PropertiesReader;

import java.util.Map;

public class TestConfig extends BaseClass {
    // Store necessary variables
    String projectID = PropertiesReader.projectID;
    String floorID ;
    Response response;
    String wallPayloadPath = "payloads/createWall.json";
    String customZonePayloadPath = "payloads/customZone.json";
    String modulePayloadPath = "payloads/addModule.json";

    Map<String, String> token = addingHeader(new UrlService().getSpaceCraftToken());
    RoomService roomService = new RoomService();
    ModuleService moduleService = new ModuleService();
    SynapseService synapseService = new SynapseService();


    TestConfig(){
        response = roomService.getProjectDetails(projectID,token);
        floorID= response.jsonPath().getString("selectedFloorId");
    }
}
