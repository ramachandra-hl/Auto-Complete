package test;

import configurator.BaseClass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;
import services.RoasterService;
import utils.PropertiesReader;
import utils.Utilities;
import java.util.Map;

public class CreateMultipleLeadsFromTheRosterTest extends BaseClass {
    private static final Logger logger = LogManager.getLogger(CreateMultipleLeadsFromTheRosterTest.class);

    @Test
    public void testCreateMultipleLeads() {
        RoasterService roasterService = new RoasterService();
        Utilities utilities = new Utilities();
        int leadCount = PropertiesReader.leadCount;

        String[] headers = {"S.no", "customer_Id", "projectID"};
        String filePath = "reports/LeadCreationReports/roasterLeads_" + Utilities.getTodayDate() + ".csv";
        utilities.createCSVReport(headers, filePath);

        logger.info("Starting the creation of {} leads...", leadCount);

        for (int i = 1; i <= leadCount; i++) {
            try {
                Map<String, String> projectDetails = roasterService.createProject(i);

                if (projectDetails != null && projectDetails.containsKey("customerId") && projectDetails.containsKey("projectId")) {
                    String[] resultData = {String.valueOf(i), projectDetails.get("customerId"), projectDetails.get("projectId")};
                    utilities.appendTestResults(resultData, filePath);
                    logger.info("Lead {} created successfully: {}", i, projectDetails);
                } else {
                    logger.warn("Lead {} creation failed: Invalid response from createProject()", i);
                }
            } catch (Exception e) {
                logger.error("Error while creating lead {}: {}", i, e.getMessage(), e);
            }
        }
        logger.info("Lead creation process completed. Check report: {}", filePath);
    }
}
