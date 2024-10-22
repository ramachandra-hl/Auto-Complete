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

public class ReadDataFromCSV {
    String path;

    public ReadDataFromCSV(String path) {
        this.path = path;
    }
    public ReadDataFromCSV(){

    }

    public String getData(int targetRow, int targetColumn) {
        try {
            CSVReader reader = new CSVReader(new FileReader(path));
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

    public Map<String, String> getRowAsMap(int targetRow) {
        Map<String, String> rowMap = new HashMap<>();
        try  {
            CSVReader reader = new CSVReader(new FileReader(path));
            String[] headers = reader.readNext();
            String[] row;

            int currentRow = 0;
            while ((row = reader.readNext()) != null) {
                if (currentRow == targetRow) {
                    for (int i = 1; i < headers.length; i++) {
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


    public Object[][] readCSV(String path) throws IOException {
        List<String[]> dataList = new ArrayList<>();
        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] row;
            boolean headerSkipped = false;
            while ((row = reader.readNext()) != null) {
                if (!headerSkipped) {
                    headerSkipped = true;
                    continue;
                }
                dataList.add(row);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        Object[][] dataArray = new Object[dataList.size()][];
        for (int i = 0; i < dataList.size(); i++) {
            dataArray[i] = dataList.get(i);
        }
        return dataArray;
    }

    public List<Map<String, String>> readCSVAsListOfMaps(String path) throws IOException {
        List<Map<String, String>> dataList = new ArrayList<>();

        try (CSVReader reader = new CSVReader(new FileReader(path))) {
            String[] header = reader.readNext();
            String[] row;

            while ((row = reader.readNext()) != null) {
                Map<String, String> rowMap = new HashMap<>();
                for (int i = 0; i < header.length; i++) {
                    rowMap.put(header[i].trim(), row[i]);
                }
                dataList.add(rowMap);
            }
        } catch (IOException | CsvValidationException e) {
            throw new IOException("Error reading CSV file: " + e.getMessage(), e);
        }

        return dataList;
    }
}

