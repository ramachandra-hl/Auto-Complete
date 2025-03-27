package utils;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Utility class for reading data from CSV files using the OpenCSV library.
 * Provides methods to retrieve specific data from a CSV file, including reading a
 * cell value, reading a row as a map, and converting CSV data into lists or arrays.
 */
public class ReadDataFromCSV {

    private static final Logger log = LoggerFactory.getLogger(ReadDataFromCSV.class);
    private String path;

    /**
     * Constructor to initialize the file path for the CSV file.
     *
     * @param path The path to the CSV file.
     */
    public ReadDataFromCSV(String path) {
        this.path = path;
    }

    /**
     * Reads the entire CSV file and returns its content as a list of maps. Each map represents
     * a row in the CSV file, where the keys are the column headers and the values are the data from that row.
     *
     * @return A list of maps representing the rows in the CSV file, or an empty list if an error occurs.
     * @throws IOException If there is an error reading the CSV file.
     */
    public List<Map<String, String>> readCSVAsListOfMaps() throws IOException {
        List<Map<String, String>> dataList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] header = reader.readNext(); // Read header row
            String[] row;

            // Read each subsequent row
            while ((row = reader.readNext()) != null) {
                Map<String, String> rowMap = new HashMap<>();
                for (int i = 0; i < header.length; i++) {
                    rowMap.put(header[i].trim(), row[i]); // Map column header to data value
                }
                dataList.add(rowMap);
            }
        } catch (IOException | CsvValidationException e) {
            throw new IOException("Error reading CSV file: " + e.getMessage(), e);
        }
        return dataList;
    }
}
