package test;

import configurator.BaseClass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;
import services.RoasterService;
import utils.Utilities;
import java.util.Map;

import static utils.PropertiesReader.*;
import static utils.Utilities.formatCurrentDate;
import static utils.Utilities.updateProperty;


public class CreateMultipleLeadsFromTheRosterTest extends BaseClass {
    private static final Logger logger = LogManager.getLogger(CreateMultipleLeadsFromTheRosterTest.class);

    @Test
    public void testCreateMultipleLeads() {
        RoasterService roasterService = new RoasterService();
        Utilities utilities = new Utilities();
        int startingCount = lastExecutionCount + 1;

        if (leadCount <= lastExecutionCount) {
            logger.error("Invalid input: 'leadCount' ({}) should be greater than 'lastExecutionCount' ({}).", leadCount, lastExecutionCount);
            return;
        }

        String[] headers = {"S.no", "customer_Id", "projectID"};
        String filePath = "reports/LeadCreationReports/" + environment + "_" + formatCurrentDate("ddMMyy") + "_" + startingCount + "-" + leadCount + ".csv";
        utilities.createCSVReport(headers, filePath);

        logger.info("Starting the creation of {} leads from count {} to {}...", (leadCount - startingCount + 1), startingCount, leadCount);

        for (int i = startingCount; i <= leadCount; i++) {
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
        updateProperty("Configurations/userConfigurations.properties", "lastExecutionCount", String.valueOf(leadCount));
    }

}
