package test;

import com.fasterxml.jackson.databind.*;
import configurator.TestConfig;
import io.restassured.response.Response;
import org.testng.annotations.Test;
import services.ScBackendService;

import java.io.*;
import java.util.*;



public class PanelPriceSumTest extends TestConfig {
    @Test
    public void testGeneratePanelPriceSumReport() throws Exception {
        generatePanelPriceSumReport(projectID, token);
    }

    public static void generatePanelPriceSumReport(String projectId, Map<String, String> token) throws Exception {
        if (projectId == null || projectId.isEmpty()) {
            throw new IllegalArgumentException("projectId must not be null or empty");
        }
        if (token == null || token.isEmpty()) {
            throw new IllegalArgumentException("token must not be null or empty");
        }
        Response response = new ScBackendService().getPanelPriceSum(
                projectId,
                token
        );
        ObjectMapper mapper = new ObjectMapper();
        List<Map<String, Object>> items = mapper.readValue(response.getBody().asInputStream(), List.class);
        if (items == null || items.isEmpty()) {
            return;
        }
        List<Map<String, Object>> groupedItems = new ArrayList<>();
        String lastModuleId = null;
        Integer lastSubId = null;
        double groupInternalPrice = 0.0;
        double groupAccessoryPrice = 0.0;
        String groupModuleName = null;
        String groupInternalId = null;
        String groupInternalName = null;
        for (Map<String, Object> item : items) {
            String moduleId = (String) item.get("Module_ID");
            String moduleName = (String) item.get("Module_Name");
            String internalId = (String) item.get("Internal_ID");
            String internalName = (String) item.get("Internal_Name");
            Integer subId = null;
            Object subIdObj = item.get("subID");
            if (subIdObj != null) {
                try {
                    subId = Integer.valueOf(subIdObj.toString());
                } catch (Exception e) {
                    subId = null;
                }
            }
            boolean isNewGroup = false;
            if (lastModuleId == null || !lastModuleId.equals(moduleId) || (lastSubId != null && (subId == null || subId <= lastSubId))) {
                isNewGroup = true;
            }
            if (isNewGroup && lastModuleId != null) {
                Map<String, Object> group = new HashMap<>();
                group.put("Module_ID", lastModuleId);
                group.put("Module_Name", groupModuleName);
                group.put("Internal_ID", groupInternalId);
                group.put("Internal_Name", groupInternalName);
                group.put("InternalPrice", groupInternalPrice);
                group.put("AccessoryPrice", groupAccessoryPrice);
                groupedItems.add(group);
                groupInternalPrice = 0.0;
                groupAccessoryPrice = 0.0;
            }
            lastModuleId = moduleId;
            lastSubId = subId;
            groupModuleName = moduleName;
            groupInternalId = internalId;
            groupInternalName = internalName;
            double internalPrice = calculateInternalPrice(item);
            double accessoryPrice = calculateAccessoryPrice(item);
            groupInternalPrice += internalPrice;
            groupAccessoryPrice += accessoryPrice;
        }
        // Save last group
        if (lastModuleId != null) {
            Map<String, Object> group = new HashMap<>();
            group.put("Module_ID", lastModuleId);
            group.put("Module_Name", groupModuleName);
            group.put("Internal_ID", groupInternalId);
            group.put("Internal_Name", groupInternalName);
            group.put("InternalPrice", groupInternalPrice);
            group.put("AccessoryPrice", groupAccessoryPrice);
            groupedItems.add(group);
        }
        // Now write groupedItems to CSV
        String dateFolder = new java.text.SimpleDateFormat("\uD83D\uDCC5dd-MM-yyyy").format(new java.util.Date());
        String baseDir = "reports/InternalPrice/" + dateFolder;
        File dir = new File(baseDir);
        if (!dir.exists()) dir.mkdirs();
        String timestamp = new java.text.SimpleDateFormat("HHmmss").format(new java.util.Date());
        String outputPath = baseDir + "/panel_price_sum_" + timestamp + ".csv";
        try (FileWriter writer = new FileWriter(outputPath)) {
            writer.write("Module_ID,Module_Name,Internal_ID,Internal_Name,Internal Price,AccessoryPrice\n");
            for (Map<String, Object> group : groupedItems) {
                // Find the first non-empty Internal_ID and Internal_Name in this group
                String internalId = "";
                String internalName = "";
                for (Map<String, Object> item : items) {
                    String moduleId = (String) item.get("Module_ID");
                    if (moduleId != null && moduleId.equals(group.get("Module_ID"))) {
                        String tempId = (String) item.get("Internal_ID");
                        String tempName = (String) item.get("Internal_Name");
                        if ((tempId != null && !tempId.isEmpty()) || (tempName != null && !tempName.isEmpty())) {
                            internalId = tempId != null ? tempId : "";
                            internalName = tempName != null ? tempName : "";
                            break;
                        }
                    }
                }
                writer.write(group.get("Module_ID") + "," +
                        group.get("Module_Name") + "," +
                        internalId + "," +
                        internalName + "," +
                        group.get("InternalPrice") + "," +
                        group.get("AccessoryPrice") + "\n");
            }
        }
        System.out.println("Panel price sum report generated at: " + outputPath);
    }

    public static double calculateInternalPrice(Map<String, Object> item) {
        String internalId = (String) item.get("Internal_ID");
        Object totalPriceObj = item.get("panelPrice");
        double totalPrice = 0.0;
        if (totalPriceObj instanceof Number) {
            totalPrice = ((Number) totalPriceObj).doubleValue();
        } else if (totalPriceObj != null) {
            try {
                totalPrice = Double.parseDouble(totalPriceObj.toString());
            } catch (NumberFormatException ignored) {}
        }
        if (internalId != null && !internalId.isEmpty()) {
            return totalPrice;
        }
        return 0.0;
    }

    public static double calculateAccessoryPrice(Map<String, Object> item) {
        Object subIdObj = item.get("subID");
        Object totalPriceObj = item.get("totalPrice");
        double totalPrice = 0.0;
        if (totalPriceObj instanceof Number) {
            totalPrice = ((Number) totalPriceObj).doubleValue();
        } else if (totalPriceObj != null) {
            try {
                totalPrice = Double.parseDouble(totalPriceObj.toString());
            } catch (NumberFormatException ignored) {}
        }
        if (subIdObj != null && !String.valueOf(subIdObj).isEmpty()) {
            return totalPrice;
        }
        return 0.0;
    }
}
