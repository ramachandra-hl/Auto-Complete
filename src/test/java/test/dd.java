package test;

import configurator.BaseClass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.codehaus.groovy.util.ListHashMap;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import services.RoasterService;
import utility.PropertiesReader;
import utility.Utilities;

import java.util.HashMap;
import java.util.Map;

public class dd extends BaseClass {
    private static final Logger logger = LogManager.getLogger(CreateMultipleLeadsFromTheRoster.class);

    // ✅ Corrected DataProvider: Returns an Object[][] for TestNG
    @DataProvider(name = "showroomData")
    public Object[][] provideShowroomData() {
        Map<String, String> showroomMap = new ListHashMap<>();

        // Storing showroom data in the map
        showroomMap.put("a09C2000000QqW1IAK", "Gachibowli Showroom");
        showroomMap.put("a09C2000000A5RRIA0", "Banjara Hills Showroom Hyderabad");
        showroomMap.put("a090I00001LTvvYQAT", "Sarath City Mall Showroom");
        showroomMap.put("a092x000003gYltAAE", "Dilsukhnagar Showroom");
        showroomMap.put("a09C5000001ePXwIAM", "Kompally Showroom");
        showroomMap.put("a09C2000000cyZRIAY", "Madinaguda Showroom");
        showroomMap.put("a09C2000002CbXOIA0", "HomeLane Decko Gachibowli");
        showroomMap.put("a09C2000000A5eMIAS", "Kirti Nagar Showroom");
        showroomMap.put("a090I00001LUNIhQAP", "Coimbatore Showroom");
        showroomMap.put("a090I00001DphGnQAJ", "Goregaon Showroom");
        showroomMap.put("a09C2000000A60vIAC", "Navi Mumbai Showroom");
        showroomMap.put("a09C2000000A5PpIAK", "Baner Showroom");
        showroomMap.put("a092x0000003t6MAAQ", "Viman Nagar Showroom");
        showroomMap.put("a09C2000000A5jBIAS", "Gurgaon Showroom");
        showroomMap.put("a09C2000000A5o1IAC", "Joy Street Showroom");
        showroomMap.put("a09C2000000A5XuIAK", "Kolkata Mangalam Showroom");
        showroomMap.put("a092x0000003nWAAAY", "Chinar Park Showroom");
        showroomMap.put("a092x000003i3nmAAA", "Kasba Showroom");
        showroomMap.put("a09C2000000A5uWIAS", "Thane Showroom");
        showroomMap.put("a09C5000000fNLsIAM", "Faridabad Showroom");
        showroomMap.put("a09S3000001xGGHIA2", "HomeLane Chandigarh");
        showroomMap.put("a09C2000000A5ODIA0", "Ahmedabad Showroom");
        showroomMap.put("a09C2000002Q7XnIAK", "HomeLane Chandkheda");
        showroomMap.put("a09C5000000vDLWIA2", "Bhubaneswar Showroom");
        showroomMap.put("a092x000003gNdHAAU", "Ghaziabad Showroom");
        showroomMap.put("a092x0000003oz1AAA", "Indore Showroom");
        showroomMap.put("a09C5000002I9peIAC", "Jaipur Showroom");
        showroomMap.put("a09C2000000A5koIAC", "Lucknow Showroom");
        showroomMap.put("a09C5000000vWOBIA2", "Madurai Showroom");
        showroomMap.put("a09C2000000A5uTIAS", "Mangalore Showroom");
        showroomMap.put("a09C2000000A5xhIAC", "Mysore Showroom");
        showroomMap.put("Testing", "Testing");
        showroomMap.put("a09C2000001xJ9JIAU", "Nashik Showroom");
        showroomMap.put("a090I00001FyRj2QAF", "Noida Showroom");
        showroomMap.put("a09C2000001w08jIAA", "Patna Showroom");
        showroomMap.put("a09C2000000A5XvIAK", "Ranchi Showroom");
        showroomMap.put("a092x0000004FRuAAM", "HomeLane Piplod");
        showroomMap.put("a09C20000012wlhIAA", "Visakhapatnam Showroom");


        // Convert Map to Object[][]
        Object[][] data = new Object[showroomMap.size()][2];
        int index = 0;
        for (Map.Entry<String, String> entry : showroomMap.entrySet()) {
            data[index][0] = entry.getKey();  // Showroom ID
            data[index][1] = entry.getValue(); // Showroom Name
            index++;
        }

        return data;
    }

    // ✅ Use @Test with DataProvider
    @Test(dataProvider = "showroomData")
    public void testCreateMultipleLeads(String showRoomID, String showRoomName) {
        RoasterService roasterService = new RoasterService();
        Utilities utilities = new Utilities();
        int leadCount = PropertiesReader.leadCount; // Fetch lead count at runtime

        String[] headers = {"S.no", "Showroom Name", "Customer ID", "Project ID", "Roaster URL"};
        String filePath = "reports/RosterReports/roasterLeads_" + Utilities.getTodayDate() + ".csv";
        utilities.createCSVReport(headers, filePath);

        logger.info("Starting the creation of leads for showroom: {}", showRoomName);

        try {
            PropertiesReader.appointment_venue = showRoomID; // Setting showroom ID dynamically
            Map<String, String> projectDetails = roasterService.createProject(1);

            if (projectDetails != null && projectDetails.containsKey("customerId") && projectDetails.containsKey("projectId")) {
                String[] resultData = {showRoomName, projectDetails.get("customerId"), projectDetails.get("projectId"), projectDetails.get("roasterUrl")};
                utilities.appendTestResults(resultData, filePath);
                logger.info("Lead created successfully for showroom {}: {}", showRoomName, projectDetails);
            } else {
                logger.warn("Lead creation failed for showroom {}: Invalid response from createProject()", showRoomName);
            }
        } catch (Exception e) {
            logger.error("Error while creating lead for showroom {}: {}", showRoomName, e.getMessage(), e);
        }

        logger.info("Lead creation process completed for showroom: {}", showRoomName);
    }
}

