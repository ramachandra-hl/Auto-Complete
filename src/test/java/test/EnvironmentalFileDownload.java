package test;


import configurator.TestConfig;
import org.testng.annotations.Test;
import services.EnvironmentalService;

import java.util.ArrayList;
import java.util.List;

public class EnvironmentalFileDownload extends TestConfig {

    @Test
    public void downloadEnvironmentalFiles() {

        // List of valid environmental file types
        List<String> validNames = new ArrayList<>();
        validNames.add("cutlist");
        validNames.add("pricepayload");
        validNames.add("boq");
        validNames.add("detailedprice");
        validNames.add("basicprice");
        validNames.add("packagelist");

        // Initialize EnvironmentalService
        EnvironmentalService environmentalService = new EnvironmentalService();

        try {
            // Log information about the download request
            ReporterInfo("Downloading files for types: " + validNames);

            // Call the environmental service to download the files for the given names
            environmentalService.downloadByType(validNames, projectID, token);
            // Log success if the download is successful
            ReporterPass("Files downloaded successfully");

        } catch (AssertionError e) {
            // Log failure if there is an assertion error
            ReporterFail("Test failed due to assertion error: " + e.getMessage());

            throw new AssertionError("Test failed due to unexpected error", e);
        }
    }
}
