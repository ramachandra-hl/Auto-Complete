package utils;

import org.testng.annotations.DataProvider;

import java.io.IOException;
import java.util.*;

public class DataProviderUtil {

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
        String csvPath = System.getProperty("inputFilePath", "CSVinputs/testData.csv");

        ReadDataFromCSV csvReader = new ReadDataFromCSV(csvPath);
        List<Map<String, String>> details = csvReader.readCSVAsListOfMaps();

        return details.stream()
                .map(map -> new Object[]{map})
                .toArray(Object[][]::new);
    }


    @DataProvider(name = "LeadDataProvider")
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
