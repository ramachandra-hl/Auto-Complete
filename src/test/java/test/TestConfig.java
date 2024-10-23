package test;

import configurator.BaseClass;
import services.*;
import utility.PropertiesReader;

import java.util.Map;

public class TestConfig extends BaseClass {
    // Store necessary variables
    String projectID = PropertiesReader.projectID;
    String floorID = PropertiesReader.floorID;
    String wallPayloadPath = "payloads/createWall.json";
    String roomPayloadPath = "payloads/createRoom.json";
    String unitEntityPath = "payloads/addUnitEntry.json";
    String customZonePayloadPath = "payloads/customZone.json";
    String modulePayloadPath = "payloads/addModule.json";
    Map<String, String> token = addingHeader(PropertiesReader.token);

    RoomService roomService = new RoomService();
    ModuleService moduleService = new ModuleService();
    TwoDImageService twoDImageService = new TwoDImageService();
    SynapseService synapseService = new SynapseService();
}
