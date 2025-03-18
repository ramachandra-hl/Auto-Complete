package test;

import configurator.BaseClass;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import services.*;
import utility.PropertiesReader;
import utility.Utilities;

import java.util.Map;

public class TestConfig extends BaseClass {
    // Store necessary variables
     public static String  projectID ;
     public static  String floorID ;
     public static String customerId;
    Response response;
   public Map<String, String> token = addingHeader(new UrlService().getSpaceCraftToken());
    public RoomService roomService = new RoomService();
    public ModuleService moduleService = new ModuleService();
    public SynapseService synapseService = new SynapseService();
 public    Utilities utilities = new Utilities();
  public   RoomSummaryService roomSummaryService = new RoomSummaryService();

 public    String isCarcass = PropertiesReader.isCarcass!= null ? PropertiesReader.isCarcass: "FALSE";
   public String isShutter = PropertiesReader.isShutter!= null ? PropertiesReader.isShutter : "FALSE";
    public String isInternals = PropertiesReader.isInternals!= null ? PropertiesReader.isInternals : "FALSE";
 public    String isAccessories = PropertiesReader.isAccessories!= null? PropertiesReader.isAccessories : "FALSE";


  public  TestConfig(){
      super();
      projectID = PropertiesReader.projectID;
        response = roomService.getProjectDetails(projectID,token);
        floorID= response.jsonPath().getString("selectedFloorId");
    }
    @Test
    public void hh(){
        System.out.println("test :"+ testData);
    }
}
