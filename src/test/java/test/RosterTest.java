package test;

import configurator.BaseClass;
import configurator.TestConfig;
import org.testng.annotations.Test;
import services.RoasterService;
import utility.PropertiesReader;
import utility.Utilities;

import java.util.Map;

public class RosterTest extends BaseClass {
    @Test
    public void createProjectTest() throws InterruptedException {
        RoasterService roasterService = new RoasterService();
        // Create a new project and fetch its details
        Map<String, String> projectDetails = roasterService.createProject(1);
        System.out.println("Project Details: " + projectDetails);

        TestConfig.projectID = projectDetails.get("projectId");
    }
}
