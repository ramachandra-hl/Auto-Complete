package test;

import configurator.BaseClass;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.annotations.Test;
import services.RoasterService;
import utils.PropertiesReader;
import utils.Utilities;

import java.util.HashMap;
import java.util.Map;

import static utils.PropertiesReader.*;
import static utils.Utilities.*;


public class CreateMultipleLeadsFromTheRosterTest extends BaseClass {
    private static final Logger logger = LogManager.getLogger(CreateMultipleLeadsFromTheRosterTest.class);

    @Test
    public void testCreateMultipleLeads() {
        RoasterService roasterService = new RoasterService();
        Utilities utilities = new Utilities();
        int startingLeadCount;
        int endingLeadCount;
        String filedDate = PropertiesReader.filedDate;
        if (filedDate == null || isBeforeToday(filedDate)) {
            lastProcessedLeadIndex = 0;
        }
        startingLeadCount = lastProcessedLeadIndex + 1;
        endingLeadCount = lastProcessedLeadIndex + leadCount;


        String[] headers = {"S.no", "customer_Id", "projectID"};
        String subFolder = "reports/LeadCreationReports/" + environment + "/" + formatCurrentDate("dd-MM-yyyy");
        String fileName = "Leads__" + startingLeadCount + "-" + endingLeadCount + ".csv";
        String filePath = subFolder + "/" + fileName;
        utilities.createCSVReport(headers, filePath);

        logger.info("Starting the creation of {} leads from count {} to {}.", leadCount, startingLeadCount, endingLeadCount);

        for (int i = startingLeadCount; i <= endingLeadCount; i++) {
            try {
                Map<String, String> projectDetails = roasterService.createProject(i);

                if (projectDetails != null && projectDetails.containsKey("customerId") && projectDetails.containsKey("projectId")) {
                    String[] resultData = {String.valueOf(i), projectDetails.get("customerId"), projectDetails.get("projectId")};
                    utilities.appendTestResults(resultData, filePath);
                    logger.info("Lead {} created successfully✅: {}", i, projectDetails);
                } else {
                    logger.warn("Lead {} creation failed❌: Invalid response from createProject()", i);
                }
            } catch (Exception e) {
                logger.error("Error while creating lead 🛑 {} : {}", i, e.getMessage(), e);
            }
        }

        logger.info("Lead creation process completed. Check report: {}", filePath);
        Map<String, String> updates = new HashMap<>();
        updates.put("lastProcessedLeadIndex", String.valueOf(endingLeadCount));
        updates.put("leadScriptRunDate", formatCurrentDate("dd-MM-yyyy"));
        updateProperties("Configurations/userConfigurations.properties", updates);

    }

}
