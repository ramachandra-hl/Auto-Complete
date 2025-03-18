package test;

import configurator.BaseClass;
import org.testng.annotations.Test;
import services.RoasterService;
import utility.PropertiesReader;
import utility.Utilities;

import java.util.Map;

public class CreateMultipleLeadsFromTheRoster extends BaseClass {
    int leadCount;

    public CreateMultipleLeadsFromTheRoster() {
        super(); // Ensure BaseClass runs first
        this.leadCount = PropertiesReader.leadCount; // Assign after BaseClass initialization
    }

    @Test
    public void test() throws InterruptedException {
        RoasterService roasterService = new RoasterService();
        Utilities utilities = new Utilities();
        String[] headers = {"S.no", "customer_Id", "projectID"};
        String filePath = "reports/RosterReports/" + "roasterLeads " + Utilities.getTodayDate() + ".csv";
        utilities.createCSVReport(headers, filePath);

        for (int i = 1; i <= leadCount; i++) {
            Map<String, String> projectDetails = roasterService.createProject(i);
            String[] resultData = {String.valueOf(i), projectDetails.get("customerId"), projectDetails.get("projectId")};
            utilities.appendTestResults(resultData, filePath);
        }
    }
}

