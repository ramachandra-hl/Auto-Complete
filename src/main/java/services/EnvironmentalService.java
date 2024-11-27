package services;

import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.testng.Assert;
import org.apache.commons.io.FileUtils;
import utility.PropertiesReader;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.invokeGetRequestWithHeaders;
import static configurator.ApiService.invokePostRequest;
import static utility.PropertiesReader.baseURl;

public class EnvironmentalService {

    private static final Logger logger = LogManager.getLogger(EnvironmentalService.class);
    static String folderName;

    // Constructor creates the folder for saving files
    public EnvironmentalService() {
        deleteCreatedFolder();
        createFolder();
    }

    Response response;

    // Download methods for different file types
    public Response downloadCutlist(String projectId, Map<String, String> token) {
        response = invokeGetRequestWithHeaders(baseURl + "/d2m/validation/cutlist/" + projectId, token);
        Assert.assertEquals(200, response.statusCode());
        byte[] fileContent = response.asByteArray();
        saveFile("cutlist", "csv", fileContent);
        logger.info("Cutlist successfully downloaded");
        return response;
    }

    public Response downloadPricePayLoad(String projectId, Map<String, String> token) {
        response = invokeGetRequestWithHeaders(baseURl + "/scripts/d2m/payload/" + projectId, token);
        Assert.assertEquals(200, response.statusCode());
        byte[] fileContent = response.asByteArray();
        saveFile("price_load", "json", fileContent);
        logger.info("Price Payload successfully downloaded");
        return response;
    }

    public Response downloadBOQ(String projectId, Map<String, String> token) {
        response = invokePostRequest(baseURl + "/api/v1.0/customer/customerId/order/orderId/quote/" + projectId + "/d2m/bom/sap", token);
        Assert.assertEquals(200, response.statusCode());
        Map<String, Object> data = response.jsonPath().getMap("data");

        // Process and save files for each part of the BOM
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            String key = entry.getKey();
            Object value = entry.getValue();
            if (value instanceof Object) {
                byte[] byteArray = convertJsonObjectToBytes(new JSONObject((Map) value));
                saveFile(key, "csv", byteArray);
            }
        }
        logger.info("BOQ successfully downloaded");
        return response;
    }

    public Response downloadDetailedPrice(String projectId, Map<String, String> token) {
        response = invokeGetRequestWithHeaders(baseURl + "/d2m/validation/detailed-price/" + projectId, token);
        Assert.assertEquals(200, response.statusCode());
        byte[] fileContent = response.asByteArray();
        saveFile("detailed_price", "csv", fileContent);
        logger.info("Detailed Price successfully downloaded");
        return response;
    }

    public Response downloadBasicPrice(String projectId, Map<String, String> token) {
        response = invokeGetRequestWithHeaders(baseURl + "/d2m/validation/price/" + projectId, token);
        Assert.assertEquals(200, response.statusCode());
        byte[] fileContent = response.asByteArray();
        saveFile("Basic_price", "csv", fileContent);
        logger.info("Basic Price successfully downloaded");
        return response;
    }

    public Response downloadPackageList(String projectId, Map<String, String> token) {
        response = invokeGetRequestWithHeaders(baseURl + "/d2m/validation/packing-list/" + projectId, token);
        Assert.assertEquals(200, response.statusCode());
        byte[] fileContent = response.asByteArray();
        saveFile("package_list", "csv", fileContent);
        logger.info("Package List successfully downloaded");
        return response;
    }

    public Response downloadEdgeBandReport(String projectId, Map<String, String> token) {
        response = invokeGetRequestWithHeaders(baseURl + "/d2m/validation/edge-band/" + projectId, token);
        Assert.assertEquals(200, response.statusCode());
        byte[] fileContent = response.asByteArray();
        saveFile("edge_band", "csv", fileContent);
        logger.info("Edge Band Report successfully downloaded");
        return response;
    }

    // A method that decides which file to download based on the type passed
    public Response downloadByType(String type, String projectId, Map<String, String> token) {
        switch (type.toLowerCase()) {
            case "cutlist":
                return downloadCutlist(projectId, token);
            case "pricepayload":
                return downloadPricePayLoad(projectId, token);
            case "boq":
                return downloadBOQ(projectId, token);
            case "detailedprice":
                return downloadDetailedPrice(projectId, token);
            case "basicprice":
                return downloadBasicPrice(projectId, token);
            case "packagelist":
                return downloadPackageList(projectId, token);
            case "edgebandreport":
                return downloadEdgeBandReport(projectId, token);
            default:
                logger.error("Invalid download type: " + type);
                throw new IllegalArgumentException("Invalid download type: " + type);
        }
    }

    // Batch download of multiple types of files
    public List<Response> downloadByType(List<String> types, String projectId, Map<String, String> token) {
        List<Response> responses = new ArrayList<>();
        for (String type : types) {
            try {
                Response response = downloadByType(type, projectId, token);
                responses.add(response);
                logger.info("Downloaded type: " + type);
            } catch (IllegalArgumentException e) {
                logger.error("Error: Invalid download type - " + type);
            }
        }
        return responses;
    }

    // Helper method to save the file to disk
    public void saveFile(String fileName, String extension, byte[] fileContent) {
        File downloadFile = new File(folderName + "/" + fileName + "." + extension);
        try {
            FileUtils.writeByteArrayToFile(downloadFile, fileContent);
            logger.info(extension.toUpperCase() + " file saved at: " + downloadFile.getAbsolutePath());
        } catch (IOException e) {
            logger.error("Error saving " + extension + " file: " + e.getMessage());
        }
    }

    // Helper method to extract byte arrays from the response
    private List<byte[]> extractMultipleFiles(Response response) {
        List<byte[]> files = new ArrayList<>();
        files.add(response.asByteArray());
        return files;
    }

    // Static method to delete all files in a given directory
    public static void deleteAllFiles(String directoryPath) {
        Path directory = Paths.get(directoryPath);

        if (!Files.exists(directory)) {
            logger.warn("Directory does not exist: " + directoryPath);
            return;
        }

        try {
            DirectoryStream<Path> directoryStream = Files.newDirectoryStream(directory);
            for (Path path : directoryStream) {
                if (Files.isRegularFile(path)) {
                    Files.delete(path);
                    logger.info("Deleted file: " + path.getFileName());
                }
            }
        } catch (IOException e) {
            logger.error("Error deleting files: " + e.getMessage());
        }
    }

    // Converts a JSONObject into a byte array for saving
    public static byte[] convertJsonObjectToBytes(JSONObject jsonObject) {
        return jsonObject.toString().getBytes(StandardCharsets.UTF_8);
    }

    // Creates a folder for saving downloaded files, named based on the project ID and current date-time
    public static void createFolder() {
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("dd-MM-yyyy HH-mm-ss");
        Date date = new Date();
        String todayTime = simpleDateFormat.format(date);
        folderName = "environmentalFiles/" + PropertiesReader.projectID + todayTime;
        File folder = new File(folderName);

        // Create the folder if it doesn't exist
        if (!folder.exists()) {
            if (folder.mkdir()) {
                logger.info("Folder '" + folderName + "' created successfully.");
            } else {
                logger.error("Failed to create folder '" + folderName + "'.");
            }
        } else {
            logger.warn("Folder '" + folderName + "' already exists.");
        }
    }

    public static void deleteCreatedFolder() {
        File folder = new File("environmentalFiles");

        // Check if the folder exists
        if (folder.exists() && folder.isDirectory()) {
            try {
                deleteFolderRecursively(folder.toPath());
                logger.info("Folder '" + folderName + "' deleted successfully.");
            } catch (IOException e) {
                logger.error("Failed to delete folder '" + folderName + "'. Error: " + e.getMessage());
            }
        } else {
            logger.warn("Folder '" + folderName + "' does not exist or is not a directory.");
        }
    }

    // Recursively deletes a folder and its contents
    private static void deleteFolderRecursively(Path folderPath) throws IOException {
        Files.walk(folderPath)
                .sorted((path1, path2) -> path2.compareTo(path1)) // Reverse order to delete files first
                .forEach(path -> {
                    try {
                        Files.delete(path);
                    } catch (IOException e) {
                        logger.error("Error deleting path: " + path + " - " + e.getMessage());
                    }
                });
    }

}
