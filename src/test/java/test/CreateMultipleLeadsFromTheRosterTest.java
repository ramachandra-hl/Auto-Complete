package test;

import configurator.BaseClass;
import models.ModuleInputData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.SkipException;
import org.testng.annotations.*;

import services.RoasterService;
import utils.DataProviderUtil;
import utils.Utilities;

import java.util.HashMap;
import java.util.Map;

import static utils.PropertiesReader.*;
import static utils.Utilities.*;

public class CreateMultipleLeadsFromTheRosterTest extends BaseClass {
    private static final Logger logger = LogManager.getLogger(CreateMultipleLeadsFromTheRosterTest.class);

    @BeforeClass
    public void checkingValidInput() {
        if (!leadInputValidation()) {
            throw new RuntimeException("Lead input validation failed. Aborting test execution.");
        }
    }

    @Test
    public void testCreateMultipleLeads() {
        runLeadCreation(leadCount, customerType, environment,null,null,null, lastProcessedLeadIndex);
    }


    @Test(dataProvider = "MiscModuleDataProvider",dataProviderClass = DataProviderUtil.class)
    public void testCreateMultipleLeadsWithData(Map<String, String> roomDetailsMap) {
        ModuleInputData inputData = new ModuleInputData(roomDetailsMap);
        runLeadCreation(leadCount, customerType, environment, inputData.getDesignerId(),inputData.getDesignerEmail(),inputData.getDesignerName(),lastProcessedLeadIndex);
    }

    private void runLeadCreation(int leadCount, String customerType, String environment,String dpId,String dpEmail,String dpName, int lastProcessedLeadIndex) {
        RoasterService roasterService = new RoasterService();
        Utilities utilities = new Utilities();
        Map<String, String> updateUserProperty = new HashMap<>();

        int startingLeadIndex = lastProcessedLeadIndex + 1;
        int currentIndex = startingLeadIndex;
        int successfulLeads = 0;

        String[] headers = {"S.no", "customerType", "customer_Id", "projectID","designerName", "designerEmail", "designerId"};
        String subFolder = "reports/LeadCreationReports/" + environment + "/" + formatCurrentDate("📅dd-MM-yyyy↘️");
        String fileName = leadCount + "_" + customerType + "-Leads_LastAt_" + "-x.csv";
        String filePath = subFolder + "/" + fileName;
        utilities.createCSVReport(headers, filePath);

        logger.info("🚀 Starting to create {} leads from index {} onward.", leadCount, startingLeadIndex);

        while (successfulLeads < leadCount) {
            boolean success = false;

            for (int attempt = 1; attempt <= 3 && !success; attempt++) {
                try {
                    Map<String, String> projectDetails = roasterService.createProject(dpId,currentIndex);

                    if (projectDetails != null &&
                            projectDetails.containsKey("customerId") &&
                            projectDetails.containsKey("projectID")) {

                        String[] resultData = {
                                String.valueOf(currentIndex),
                                customerType,
                                projectDetails.get("customerId"),
                                projectDetails.get("projectID"),
                                dpName,
                                dpEmail,
                                dpId

                        };
                        utilities.appendTestResults(resultData, filePath);

                        logger.info(
                                "✅ Lead #{} created successfully on attempt {}:\n📦 Details: {}\n🔗 RosterUrl: {}",
                                currentIndex,
                                attempt,
                                projectDetails,
                                roasterBaseUrl + "/v2/customerDetails/" + projectDetails.get("userId")
                        );

                        successfulLeads++;
                        success = true;
                    } else {
                        logger.warn("⚠️ Lead #{} creation failed on attempt {}: Incomplete project details.", currentIndex, attempt);
                    }
                } catch (Throwable t) {
                    logger.error("🛑 Lead #{} failed on attempt {}: {}", currentIndex, attempt, t.getMessage());
                }
                if (!success && attempt < 3) {
                    logger.info("🔁 Retrying lead #{} (attempt {}/{})", ++currentIndex, attempt + 1, 3);
                }
            }
            if (!success) {
                logger.error("❌ Lead #{} failed after 3 attempts. Skipping to next index. Change Mobile Prefix", currentIndex);
                throw new SkipException("Skipping test due to Errors while Lead Creation");
            }
            currentIndex++;
        }

        logger.info("✅ Finished creating {} leads. Final attempted index: {}", leadCount, currentIndex - 1);
        updateUserProperty.put("lastProcessedLeadIndex", String.valueOf(--currentIndex));
        updateUserProperty.put("leadScriptRunDate", formatCurrentDate("dd-MM-yyyy"));
        updateProperties("Configurations/userConfigurations.properties", updateUserProperty);

        String finalFileName = leadCount + "_" + customerType + "-Leads_LastAt_" + (currentIndex) + formatCurrentDate(" ⏰ hh.mm.a") + ".csv";
        utilities.renamingLeadReportFile(filePath, subFolder, finalFileName);
    }

    private boolean leadInputValidation() {
        boolean isValid = true;

        if (filedDate == null || isBeforeToday(filedDate)) {
            lastProcessedLeadIndex = 0;
        }
        if ((leadCount + lastProcessedLeadIndex) >= 100) {
            logger.error("❌ TotalLeadsToCreate should be less than 100. Please provide different mobileStarting prefix and lastProcessedLeadIndex reset to 0 Found: {}", leadCount + lastProcessedLeadIndex);
            isValid = false;
        }

        try {
            int prefix = Integer.parseInt(mobileNoStarting2digitPrefix);
            if (prefix < 59 || prefix > 99) {
                logger.error("❌ Invalid mobile number prefix. It must between 60-99. Found: {}", mobileNoStarting2digitPrefix);
                isValid = false;
            }
        } catch (NumberFormatException e) {
            logger.error("❌ Mobile number prefix is not a valid number: {}", mobileNoStarting2digitPrefix);
            isValid = false;
        }
        return isValid;
    }
}
