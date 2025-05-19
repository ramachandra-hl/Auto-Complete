package test;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import configurator.RoomModuleHandler;
import io.restassured.response.Response;
import models.ModuleInputData;

import org.testng.annotations.BeforeClass;
import org.testng.annotations.Test;
import utils.DataProviderUtil;


import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static utils.PropertiesReader.environment;
import static utils.Utilities.formatCurrentDate;

public class DefaultModulePriceReporter extends RoomModuleHandler {
    //    String filePath = System.getProperty("dataFile");
    int noOfModule = 1;
    String filePath = "";
    String[] headers = {"S.no", "categoryName", "subCategoryName", "moduleId", "ModuleName", "DefaultModulePrice", "ErrorType", "ErrorMessage"};

    @BeforeClass
    public void setupCSVReport() {
        String subFolder = "reports/PriceReports/" + environment + "/" + formatCurrentDate("📅dd-MM-yyyy↘️");
        String fileName = projectID + "_" + formatCurrentDate(" ⏰ hh.mm.a ") + customerType + ".csv";
        filePath = subFolder + "/" + fileName;
        utilities.createCSVReport(headers, filePath);
    }

    @Test(dataProvider = "MiscModuleDataProvider", dataProviderClass = DataProviderUtil.class)
    void processMultipleRoomTypes(Map<String, String> roomDetailsMap) throws Exception {

        ModuleInputData moduleInputData = new ModuleInputData(roomDetailsMap);
        String roomTypeFromInput = moduleInputData.getRoomType();
        String roomType = (roomTypeFromInput != null)
                ? roomTypeFromInput.substring(0, 1).toUpperCase() + roomTypeFromInput.substring(1).toLowerCase()
                : null;

        roomConfigurationParams.put("roomType", roomType);
        roomConfigurationParams.put("name", moduleInputData.getRoomName());

        Map<String, String> categoryInfo = synapseService.getCategoryDetails(moduleInputData.getModuleId());
        String categoryId = categoryInfo.get("categoryId");
        String subCategoryId = categoryInfo.get("subCategoryId");

        if (roomType == null) {
            roomType = categoryInfo.get("roomType");
        }

        Map<String, String> zoneInfo = new HashMap<>();
        zoneInfo.put("categoryId", categoryId);
        zoneInfo.put("subCategoryId", subCategoryId);
        zoneInfo.put("categoryName", categoryInfo.get("categoryName"));
        zoneInfo.put("subCategoryName", categoryInfo.get("subCategoryName"));
        zoneInfo.put("moduleName", moduleInputData.getModuleName());

        handleRoomAndModule(roomType, zoneInfo, moduleInputData.getModuleId(), moduleInputData.getWidth(), moduleInputData.getDepth(), moduleInputData.getHeight());
        String modulePrice = null;
        Thread.sleep(5000);
        Response getItemsSummary = scBackendService.getItems(projectID, token);

        List<Map<String, Object>> projectSummary = getItemsSummary.jsonPath().getList("projectSummary.rooms");

        for (Map<String, Object> room : projectSummary) {
            if (room.get("roomId").toString().equalsIgnoreCase(currentRoomId)) {
                List<Map<String, Object>> data = (List<Map<String, Object>>) ((Map<String, Object>) room.get("fittedFurniture")).get("data");

                for (Map<String, Object> furnitureItem : data) {
                    if (furnitureItem.get("name").toString().equalsIgnoreCase(zoneInfo.get("subCategoryName"))) {
                        List<Map<String, Object>> subCategoriesData = (List<Map<String, Object>>) furnitureItem.get("subCategories");

                        for (Map<String, Object> subCat : subCategoriesData) {
                            List<Map<String, Object>> zones = (List<Map<String, Object>>) subCat.get("zones");

                            for (Map<String, Object> zone : zones) {
                                if (zone.get("objectId").toString().equalsIgnoreCase(currentZoneId)) {
                                    System.out.println("📍 Current Zone ID: " + currentZoneId);
                                    List<Map<String, Object>> modules = (List<Map<String, Object>>) zone.get("modules");
                                    if (modules != null && !modules.isEmpty()) {
                                        Object addedModulePriceInCurrentZone = modules.get(0).get("price");
                                        modulePrice = addedModulePriceInCurrentZone.toString();
                                        System.out.println("addedModulePriceInCurrentZone -> " + addedModulePriceInCurrentZone);
                                    } else {
                                        System.out.println("No modules found in this zone.");
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        Response getPricingError = scBackendService.getPricingError(projectID, token);
        List<Map<String, String>> ErrorDetails = extractErrorDetails(getPricingError.getBody().asString(), currentRoomId, currentZoneId, moduleInputData.getModuleId());

        String[] resultData = {Integer.toString(noOfModule++), zoneInfo.get("categoryName"), zoneInfo.get("subCategoryName"), moduleInputData.getModuleId(), moduleInputData.getModuleName(), modulePrice, extractValuesByKeyAsString(ErrorDetails, "errorType"), extractValuesByKeyAsString(ErrorDetails, "errorMessage")};
        utilities.appendTestResults(resultData, filePath);

    }

    public static List<Map<String, String>> extractErrorDetails(String jsonResponse, String targetRoomId, String targetZoneId, String targetModuleId) throws Exception {
        ObjectMapper mapper = new ObjectMapper();
        Map<String, Object> data = mapper.readValue(jsonResponse, new TypeReference<Map<String, Object>>() {
        });
        List<Map<String, String>> results = new ArrayList<>();

        List<Map<String, Object>> rooms = (List<Map<String, Object>>) data.get("rooms");
        if (rooms == null) return results;


        for (Map<String, Object> room : rooms) {
            if (!targetRoomId.equals(room.get("id"))) continue;

            Map<String, Object> errors = (Map<String, Object>) room.get("errors");
            if (errors == null) continue;

            Map<String, Object> pricing = (Map<String, Object>) errors.get("pricing");
            if (pricing == null) continue;

            for (Map.Entry<String, Object> entrySet : pricing.entrySet()) {
                Object value = entrySet.getValue();
                if (!(value instanceof List)) continue;

                List<Map<String, Object>> entries = (List<Map<String, Object>>) value;
                for (Map<String, Object> errorItem : entries) {
                    if (!targetModuleId.equals(String.valueOf(errorItem.get("moduleId"))) && !targetZoneId.equalsIgnoreCase(String.valueOf("zoneObjectId")))
                        continue;

                    Map<String, String> result = new HashMap<>();
                    result.put("category", entrySet.getKey()); // e.g., woodwork, hds, etc.
                    result.put("zoneName", String.valueOf(errorItem.get("zoneName")));
                    result.put("moduleName", String.valueOf(errorItem.get("moduleName")));
                    result.put("errorMessage", String.valueOf(errorItem.get("errorMessage")));
                    result.put("errorType", String.valueOf(errorItem.get("errorType")));
                    results.add(result);
                }
            }
        }

        return results;
    }

    public static String extractValuesByKeyAsString(List<Map<String, String>> list, String key) {
        return list.stream()
                .filter(map -> map.containsKey(key))
                .map(map -> map.get(key))
                .collect(Collectors.joining(", "));
    }

}