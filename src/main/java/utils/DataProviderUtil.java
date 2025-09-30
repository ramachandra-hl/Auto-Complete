package utils;

import org.testng.annotations.DataProvider;
import java.io.IOException;
import java.util.*;

import static utils.PropertiesReader.testType;

public class DataProviderUtil {
    public static String isUserCsvPassed = System.getProperty("userCsvPassed", "false");
    @DataProvider(name = "KitchenModuleDataProvider")
    public Object[][] kitchenModuleInputData() throws IOException {
        String csvPath = "CSVinputs/kitchenInputData.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        return details.stream()
                .map(map -> new Object[]{map})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = "MiscModuleDataProvider")
    public Object[][] miscModuleInputData() throws IOException {
        String filePath = System.getProperty("inputFilePath");

        if (!Boolean.parseBoolean(isUserCsvPassed)) {
            if (testType.equalsIgnoreCase("sanityTest")) {
                filePath = "CSVinputs/sanityInputs/skuInput.csv";
        } else {
            filePath = "CSVinputs/testData.csv";
        }
       }
        ReadDataFromCSV csvReader = new ReadDataFromCSV(filePath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        return details.stream()
                .map(map -> new Object[]{map})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = "HdsAndTdsDataProvider")
    public Object[][] HdsAndTdsInputData() throws IOException {
        String filePath = System.getProperty("inputFilePath");

        if (!Boolean.parseBoolean(isUserCsvPassed)) {
            if (testType.equalsIgnoreCase("sanityTest")) {
                filePath = "CSVinputs/sanityInputs/hdsInput.csv";
            } else {
                filePath = "CSVinputs/sanityData - HDSInputData.csv";
            }
        }
        ReadDataFromCSV csvReader = new ReadDataFromCSV(filePath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        return details.stream()
                .map(map -> new Object[]{map})
                .toArray(Object[][]::new);
    }


    @DataProvider(name = "LeadDataProvider",parallel = false)
    public static Object[][] getMiscModuleData() throws IOException {
        if ("false".equalsIgnoreCase(PropertiesReader.isSingleInputMode)) {
            return new Object[0][];
        }
        String csvPath = "CSVinputs/LeadInputData.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        return details.stream()
                .map(map -> new Object[]{map})
                .toArray(Object[][]::new);
    }

    @DataProvider(name = "customerIdProvider")
    public static Object[][] getCustomerData() throws IOException {
        String csvPath = "CSVinputs/customerIdData.csv";
        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();
        return details.stream()
                .map(map -> new Object[]{map})
                .toArray(Object[][]::new);
    }
}
