package utility;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;

import java.io.FileReader;
import java.io.IOException;
import java.io.Reader;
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
     * Default constructor.
     */
    public ReadDataFromCSV() {
    }

    /**
     * Retrieves a specific data point from the CSV file given a target row and column.
     *
     * @param targetRow The target row to retrieve the data from (0-based index).
     * @param targetColumn The target column to retrieve the data from (0-based index).
     * @return The data as a string from the specified row and column, or null if an error occurs.
     */
    public String getData(int targetRow, int targetColumn) {
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] row;
            int currentRow = 0;

            while ((row = reader.readNext()) != null) {
                if (currentRow == targetRow) {
                    return row[targetColumn];
                }
                currentRow++;
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return null;
    }

    /**
     * Retrieves a specific row from the CSV file as a map, where the column headers
     * are used as keys and the row values are used as values.
     *
     * @param targetRow The target row to retrieve as a map (0-based index).
     * @return A map representing the row with column headers as keys, or an empty map if an error occurs.
     */
    public Map<String, String> getRowAsMap(int targetRow) {
        Map<String, String> rowMap = new HashMap<>();
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] headers = reader.readNext();
            String[] row;

            int currentRow = 0;
            while ((row = reader.readNext()) != null) {
                if (currentRow == targetRow) {
                    for (int i = 0; i < headers.length; i++) {
                        rowMap.put(headers[i], row[i]);
                    }
                    break;
                }
                currentRow++;
            }
        } catch (Exception e) {
            System.out.println(e);
        }
        return rowMap;
    }

    /**
     * Reads the entire CSV file and returns its content as a 2D Object array, where each row
     * is represented as an array of Strings. The first row is assumed to be a header, which is skipped.
     *
     * @param path The path to the CSV file.
     * @return A 2D Object array where each row corresponds to a row in the CSV file (after the header).
     * @throws IOException If there is an error reading the CSV file.
     */
    public Object[][] readCSV(String path) throws IOException {
        List<String[]> dataList = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] row;
            boolean headerSkipped = false;
            while ((row = reader.readNext()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;  // Skip header row
                }
                dataList.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Object[][] dataArray = new Object[dataList.size()][]; // Create 2D array to store data
        for (int i = 0; i < dataList.size(); i++) {
            dataArray[i] = dataList.get(i); // Populate the array
        }
        return dataArray;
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
