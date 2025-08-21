package services;

import com.opencsv.CSVWriter;
import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.Assert;
import payloadHelper.SynapsePayloadHelper;

import java.io.*;
import java.util.*;

import static configurator.ApiService.*;
import static utils.PropertiesReader.*;

public class SynapseService {
    private static final Logger log = LoggerFactory.getLogger(SynapseService.class);
    SynapsePayloadHelper synapsePayloadHelper = new SynapsePayloadHelper();

    public Response getMaterialColor(String materialType, String materialId) {
        log.info("Fetching material color for materialType: {}, materialId: {}", materialType, materialId);
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getMaterialColorPayload(materialType, materialId));
        if (response.getStatusCode() != 200) {
            log.info("Received response for material color: Status code {}", response.getStatusCode());
        }
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }

    public Response getInternalsQuery(String moduleId, String dimension, String applicableSection, String categoryId, String subcategoryId) {
        log.info("Fetching internals query for moduleId: {}, dimension: {}, applicableSection: {}, categoryId: {}, subcategoryId: {}",
                moduleId, dimension, applicableSection, categoryId, subcategoryId);

        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getInternalsQueryPayload(moduleId, dimension, applicableSection, categoryId, subcategoryId));
        log.info("Received response for internals query: Status code {}", response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }


    public Response getAccDetails(String internalId, String categoryId, String subcategoryId, String width, String depth, String height) {
        log.info("Fetching accessory details for internalId: {}, categoryId: {}, subcategoryId: {}, dimensions: {}/{}/{}",
                internalId, categoryId, subcategoryId, width, depth, height);

        String url = synapseUrl + "/wardrobe/internal/" + internalId +
                "/category/" + categoryId +
                "/subcategory/" + subcategoryId +
                "/accessories/" + width +
                "/" + depth +
                "/" + height +
                "?orderProfileType=" + orderProfileType;

        Response response = invokeGetRequest(url);
        log.info("Received response for accessory details: Status code {}", response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }

    public boolean checkModuleDimension(String moduleId, String width, String depth, String height) {
        log.info("Checking module dimensions for moduleId: {}", moduleId);
        Response res = invokeGetRequest(synapseUrl + "/modules/" + moduleId + "/dimensions");
        List<Map<String, Object>> dimensions = res.jsonPath().getList("data");

        for (Map<String, Object> dimension : dimensions) {
            String dimWidth = dimension.get("width").toString();
            String dimDepth = dimension.get("depth").toString();
            String dimHeight = dimension.get("height").toString();

            if (dimWidth.equals(width) && dimDepth.equals(depth) && dimHeight.equals(height)) {
                return true;
            }
        }
        log.warn("No matching dimensions found for moduleId: {}", moduleId);
        return false;
    }

    public Response multiPartShutterData(String moduleId, String categoryId, String subCategoryId, String dimension, String side) {
        Response res = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.MultiPartShutterPayload(moduleId, dimension, categoryId, subCategoryId, side));
        Assert.assertEquals(res.getStatusCode(), 200, res.asPrettyString());
        return res;
    }

    public Response getWardrobeShutterDesigns(String moduleId, String dimension) {
        Response res = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getWardrobeShutterDesignsPayload(moduleId, dimension));
        Assert.assertEquals(res.getStatusCode(), 200, res.asPrettyString());
        return res;
    }

    public Map<String, String> getModuleDimension(String moduleId) {
        log.info("Fetching module dimensions From Synapse for moduleId: {}", moduleId);
        Response res = invokeGetRequest(synapseUrl + "/modules/" + moduleId);
        String midWidth;
        int minWidth = Integer.parseInt(res.jsonPath().getString("minWidth"));
        String maxDepth = res.jsonPath().getString("maxDepth");
        String maxHeight = res.jsonPath().getString("maxHeight");
        int maxWidth = Integer.parseInt(res.jsonPath().getString("maxWidth"));
        int nsWidthStep = Integer.parseInt(res.jsonPath().getString("nsWidthStep"));
        if (nsWidthStep != 0) {
            midWidth = String.valueOf((maxWidth + minWidth) / 2);
        } else {
            int reminder = ((maxWidth + minWidth) % 2);
            if (reminder == 0) {
                midWidth = String.valueOf((maxWidth + minWidth) / 2);
            } else {
                midWidth = String.valueOf(((maxWidth + minWidth) / 2) - reminder);
            }
        }

        Map<String, String> dimension = new HashMap<>();
        dimension.put("width", String.valueOf(maxWidth));
        dimension.put("depth", maxDepth);
        dimension.put("height", maxHeight);
        log.info("Retrieved dimensions for moduleId {}: {}/{}/{}", moduleId, midWidth, maxDepth, maxHeight);
        return dimension;
    }

    public Response getZoneData(String roomType, String currentZoneId, String categoryId, String subCategoryId, String dimension, String moduleIdFromInput) {
        log.info("Fetching zone data for roomType: {}, currentZoneId: {}, categoryId: {}, subCategoryId: {}", roomType, currentZoneId, categoryId, subCategoryId);
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getZoneDataPayload(roomType, currentZoneId, categoryId, subCategoryId, dimension, moduleIdFromInput));
        log.info("Received response for zone data: Status code {}", response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }

    public Response getWardrobeMaterialData(String moduleId, String categoryId, String subCategoryId) {

        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getWardrobeMaterialPayload(moduleId, categoryId, subCategoryId));
        log.info("Received response for wardrobeMaterial data: Status code {}", response.getStatusCode());
        Assert.assertEquals(response.getStatusCode(), 200);
        return response;
    }

    public Response getShutterFamily() {
        return invokeGetRequest(synapseUrl + "/materials/shutter/families/design");
    }

    public Response checkWoodenSkirtingApplicable(String categoryId, String subCategoryId, String zoneId, String moduleWidth, String skirtingModuleId, String moduleId) {
        String payload = synapsePayloadHelper.woodenSkirtingApplicablePayload(categoryId, subCategoryId, zoneId, moduleWidth, skirtingModuleId, moduleId);
        return invokePostRequest(synapseUrl + "/unitEntry/checkWoodenSkirtingApplicable?orderProfileType=" + orderProfileType, payload);
    }

    public Map<String, String> getCategoryDetails(String moduleId) {
        Response response = invokeGetRequest(synapseUrl + "/category/module/" + moduleId);
        Map<String, String> categoryDetails = new HashMap<>();
        Assert.assertEquals(response.getStatusCode(), 200);

        List<Map<String, Object>> categories = response.jsonPath().getList("");
        Map<String, Object> selectedCategory = null;
        for (Map<String, Object> cat : categories) {
            String catName = String.valueOf(cat.get("categoryName"));
            if (catName != null && catName.contains("-QP")) {
                continue;
            }
            selectedCategory = cat;
            break;
        }

        if (selectedCategory == null) {
            throw new RuntimeException("No valid category found (all had -QP in categoryName)");
        }
        String categoryId = String.valueOf(selectedCategory.get("categoryId"));
//        if ("10016".equals(categoryId)) {
//            writeCategoryToCSV(moduleId);
//            return categoryDetails;
//        }
        String categoryName = String.valueOf(selectedCategory.get("categoryName"));
        String subCategoryId = String.valueOf(selectedCategory.get("subCategoryId"));
        String subCategoryName = String.valueOf(selectedCategory.get("subCategoryName"));

        categoryDetails.put("categoryId", categoryId);
        categoryDetails.put("categoryName", categoryName);
        categoryDetails.put("subCategoryId", subCategoryId);
        categoryDetails.put("subCategoryName", subCategoryName);

        List<String> roomTypes = (List<String>) selectedCategory.get("roomTypes");
        String selectedRoom = null;

        if (roomTypes != null && roomTypes.size() == 2 && roomTypes.contains("KITCHEN") && roomTypes.contains("KITCHEN_ELEMENTAL")) {
            selectedRoom = "KITCHEN_ELEMENTAL";
        } else if (roomTypes != null) {
            List<String> filteredRoomTypes = new ArrayList<>(roomTypes);
            List<String> roomPriority = Arrays.asList("KITCHEN", "BEDROOM", "BATHROOM", "LIVINGROOM");
            for (String baseRoom : roomPriority) {
                String elemental = baseRoom + "_ELEMENTAL";
                if (filteredRoomTypes.contains(elemental)) {
                    selectedRoom = elemental;
                    break;
                } else if (filteredRoomTypes.contains(baseRoom)) {
                    selectedRoom = baseRoom;
                    break;
                }
            }
        }
        if (selectedRoom != null) {
            categoryDetails.put("roomType", ROOM_TYPE_MAPPING.get(selectedRoom));
        }

        return categoryDetails;
    }

    // Add this method to SynapseService.java
    private void writeCategoryToCSV(String moduleId) {
        String fileName = "module_ids.csv";
        boolean fileExists = new java.io.File(fileName).exists();

        try (FileWriter writer = new FileWriter(fileName, true)) {
            // If file doesn't exist, write header
            if (!fileExists) {
                writer.append("moduleId\n");
            }
            writer.append(moduleId).append("\n");
        } catch (IOException e) {
            throw new RuntimeException("Failed to write moduleId to CSV", e);
        }
    }


    public List<Map<String, String>> getInternalSetList(String moduleId) {
        String url = synapseUrl + "/wardrobe/module/" + moduleId + "/internal";
        Response response = invokeGetRequest(url);
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());

        List<Map<String, Object>> internals = response.jsonPath().getList("moduleInternalList");
        List<Map<String, String>> result = new ArrayList<>();

        for (Map<String, Object> internal : internals) {
            Map<String, String> entry = new HashMap<>();
            entry.put("internalId", String.valueOf(internal.get("internalSetID")));
            entry.put("internalName", String.valueOf(internal.get("internalSetName")));
            result.add(entry);
        }
        return result;
    }
    // Room type mapping stored statically for better performance
    private static final Map<String, String> ROOM_TYPE_MAPPING = new HashMap<>();

    static {
        ROOM_TYPE_MAPPING.put("BEDROOM", "Bedroom");
        ROOM_TYPE_MAPPING.put("BEDROOM_ELEMENTAL", "Deckobedroom");
        ROOM_TYPE_MAPPING.put("LIVINGROOM", "Livingroom");
        ROOM_TYPE_MAPPING.put("LIVINGROOM_ELEMENTAL", "Deckolivingroom");
        ROOM_TYPE_MAPPING.put("KITCHEN", "Kitchen");
        ROOM_TYPE_MAPPING.put("KITCHEN_ELEMENTAL", "Deckokitchen");
        ROOM_TYPE_MAPPING.put("BATHROOM", "Bathroom");
        ROOM_TYPE_MAPPING.put("BATHROOM_ELEMENTAL", "Deckobathroom");
    }


    public Map<String, String> getInternalDetails(String internalModuleId) {
        Map<String, String> internalDetails = new HashMap<>();
        Response response = invokeGetRequest(synapseUrl + "/wardrobe/internal/" + internalModuleId);

        Assert.assertEquals(response.getStatusCode(), 200);
        String width = response.jsonPath().getString("width.min");
        String depth = response.jsonPath().getString("depth.min");
        String height = response.jsonPath().getString("height.min");
        String applicableSections = response.jsonPath().getString("applicableSections");

        double widthValue = Double.parseDouble(width);
        double depthValue = Double.parseDouble(depth);
        double heightValue = Double.parseDouble(height);

        String sectionDimension = String.format("%.0f X %.0f X %.0f", widthValue, depthValue, heightValue);

        internalDetails.put("sectionDimension", sectionDimension);
        internalDetails.put("applicableSections", applicableSections);
        return internalDetails;
    }

    public Response getZoneCatalog(String roomType, String elementalType) {
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getZoneCatalogPayload(roomType, elementalType));
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
        return response;
    }

    public String getModuleProfileById(String moduleId) {
        Response res = invokeGetRequest(synapseUrl + "/modules/" + moduleId);
        String type = null;
        if (res.jsonPath().getBoolean("isGola")) {
            type = "Gola";
        } else if (res.jsonPath().getBoolean("isGProfile")) {
            type = "GP";
        }
        return type;
    }

    public Map<String, String> getModuleByInternalId(String internalId) {
        Response response = invokeGetRequest(synapseUrl + "/wardrobe/internal/" + internalId);
        Map<String, Object> modules = (Map<String, Object>) response.jsonPath().getList("modules").get(0);
        Map<String, String> returnData = new HashMap<>();
        String maxWidth = String.valueOf((int)response.jsonPath().getDouble("width.max"));
        String maxDepth = String.valueOf((int)response.jsonPath().getDouble("depth.max"));
        String maxHeight = String.valueOf((int)response.jsonPath().getDouble("height.max"));

        returnData.put("moduleID", String.valueOf((modules.get("moduleID"))));
        returnData.put("moduleName", (String) modules.get("moduleName"));
        returnData.put("moduleWidth", maxWidth);
        returnData.put("moduleDepth", maxDepth);
        returnData.put("moduleHeight", maxHeight);
        return returnData;
    }

    public Response getHandles(String categoryId, String subCategoryId) {
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getHandlesPayload(categoryId, subCategoryId));
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
        return response;
    }
    public Response getHandlePosition(String moduleId) {
        Response response = invokePostRequest(synapseUrl + "/graphql", synapsePayloadHelper.getHandlePositionPayload(moduleId));
        Assert.assertEquals(response.getStatusCode(), 200, response.asPrettyString());
        return response;
    }
}

