package payloadHelper;

import io.restassured.response.Response;
import services.SynapseService;
import utils.UpdateJsons;

import java.util.*;

public class ModuleServicePayloadHelper {
  public static UpdateJsons updateJsons = new UpdateJsons();
    SynapseService synapseService = new SynapseService();

    public static String carcassMaterialPayload(Map<String, String> payloadData) {
        Map<String, Object> rootMap = new HashMap<>();
        Map<String, Object> moduleMap = new HashMap<>();
        Map<String, Object> carcassMaterialMap = new HashMap<>();
        Map<String, Object> carcassMirrorDataMap = new HashMap<>();
        Map<String, Integer> positionMap = new HashMap<>();
        Map<String, Integer> rotationMap = new HashMap<>();

        positionMap.put("x", 0);
        positionMap.put("y", 0);
        positionMap.put("z", 0);

        rotationMap.put("x", 0);
        rotationMap.put("y", 0);
        rotationMap.put("z", 0);

        carcassMirrorDataMap.put("meshId", null);
        carcassMirrorDataMap.put("position", positionMap);
        carcassMirrorDataMap.put("rotation", rotationMap);

        carcassMaterialMap.put("carcassName", payloadData.get("carcassName"));
        carcassMaterialMap.put("carcassCode", payloadData.get("carcassCode"));
        carcassMaterialMap.put("carcassColourCode", payloadData.get("carcassColourCode"));
        carcassMaterialMap.put("carcassColourImage", payloadData.get("carcassColourImage"));
        carcassMaterialMap.put("carcassColourName", payloadData.get("carcassColourName"));
        carcassMaterialMap.put("carcassMaterialId", payloadData.get("carcassMaterialId"));
        carcassMaterialMap.put("carcassMirrorData", carcassMirrorDataMap);

        moduleMap.put("moduleObjectId", payloadData.get("moduleObjectId"));
        moduleMap.put("carcassMaterial", carcassMaterialMap);

        // Root JSON Structure
        rootMap.put("modules", new Object[]{moduleMap});
        return updateJsons.updatePayloadFromMap("payloads/material/carcass.json",rootMap);

    }
    public String dimensionPayLoad(String width, String length, String height) {
        return "{" +
                "\"width\": " + width + "," +
                "\"length\": " + length + "," +
                "\"height\": " + height + "}";
    }

    public String counterTOpSkirtingPayload(String skirtingType, String skirtingHeight, String skirtingWidth, String skirtingModuleId) {
        return "{"
                + "\"skirtingType\":\"" + skirtingType + "\","
                + "\"leg\":{"
                + "\"height\":" + skirtingHeight
                + "},"
                + "\"skirtingWidths\":[{"
                + "\"moduleId\":\"" + skirtingModuleId + "\","
                + "\"dimension\":\"" + skirtingHeight + " X 18 X " + skirtingWidth + "\","
                + "\"position\":{\"x\":132,\"y\":64,\"z\":132.26000000000022},"
                + "\"orientation\":{\"x\":0,\"y\":0,\"z\":1.5707963267948966}"
                + "}],"
                + "\"countertopDimensions\":[]"
                + "}";
    }

    public String createShutterMaterialPayload(Map<String, Object> payloadData, List<String> shutterObjectIds) {
        List<Map<String, Object>> shutterMaterials = new ArrayList<>();

        Map<String, String> subDesignDetails = getShutterFamilyDetails((String) payloadData.get("shutterFinishCode"));

        for (String shutterId : shutterObjectIds) {
            Map<String, Object> shutterMaterial = new HashMap<>();
            shutterMaterial.put("shutterObjectId", shutterId);
            shutterMaterial.put("coreCode", payloadData.getOrDefault("shutterCoreCode",null));
            shutterMaterial.put("coreName", payloadData.getOrDefault("shutterCoreName", null));
            shutterMaterial.put("finishCode", payloadData.getOrDefault("shutterFinishCode", null));
            shutterMaterial.put("finishName", payloadData.getOrDefault("shutterFinishName", null));
            shutterMaterial.put("colourCode", payloadData.getOrDefault("shutterColourCode", null));
            shutterMaterial.put("colourName", payloadData.getOrDefault("shutterColourName", null));
           shutterMaterial.put("colourImage",payloadData.getOrDefault("shutterColourImage", null));
            shutterMaterial.put("materialId", payloadData.getOrDefault("shutterMaterialId", null));

            shutterMaterial.put("glassAnnotation", payloadData.getOrDefault("glassAnnotation", null));
            shutterMaterial.put("glassColorCode", payloadData.getOrDefault("glassColorCode", null));
            shutterMaterial.put("glassColorName", payloadData.getOrDefault("glassColorName", null));
            shutterMaterial.put("glassColourImage", payloadData.getOrDefault("glassColourImage", null));
            shutterMaterial.put("glassMaterialId", payloadData.getOrDefault("glassMaterialId", null));
            shutterMaterial.put("glassMaterialName", payloadData.getOrDefault("glassMaterialName", null));
            shutterMaterial.put("mirrorData", payloadData.getOrDefault("mirrorData", null));
            shutterMaterial.put("ignoreSubDesignErrorCheck", false);

            shutterMaterial.put("designCode", subDesignDetails.get("designCode"));
            shutterMaterial.put("subDesignName", subDesignDetails.get("subDesignName"));
            shutterMaterial.put("subDesignId", subDesignDetails.get("subDesignId"));

            shutterMaterials.add(shutterMaterial);
        }

        Map<String, Object> module = new HashMap<>();
        module.put("moduleObjectId", payloadData.get("moduleObjectId"));
        module.put("shutterCategory", payloadData.get("shutterCategory"));
        module.put("updateGroupPanels", true);
        module.put("shutterMaterials", shutterMaterials);

        Map<String, Object> finalPayload = new HashMap<>();
        finalPayload.put("modules", Collections.singletonList(module));

        return updateJsons.updatePayloadFromMap("payloads/material/shutterFascia.json",finalPayload);
    }

    public  Map<String, String> getShutterFamilyDetails(String familyVariantId) {
        Response response = synapseService.getShutterFamily() ;
        List<Map<String, Object>> shutterFamilyDetails = response.jsonPath().get();

        for (Map<String, Object> shutterFamily : shutterFamilyDetails) {
            String finishCode = shutterFamily.get("familyVariantId").toString();
            if (finishCode.equals(familyVariantId)) {
                Map<String, String> result = new HashMap<>();
                if (shutterFamily.get("subDesign") != null) {
                    Map<String, Object> subDesignData = (Map<String, Object>) shutterFamily.get("subDesign");
                    result.put("subDesignName", (String) subDesignData.get("designName"));
                    result.put("subDesignId", String.valueOf(subDesignData.get("designID")));
                    result.put("designCode", String.valueOf(shutterFamily.get("designCode")));
                }
                return result;
            }
        }

        return new HashMap<>();
    }


    public String replaceInternalPayload(String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String internalId, String dimension, String section) {
        return "{\n" +
                "    \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                "    \"newModuleId\": " + moduleId + ",\n" +
                "    \"categoryId\": " + categoryId + ",\n" +
                "    \"subCategoryId\": " + subCategoryId + ",\n" +
                "    \"isGola\": true,\n" +
                "    \"internals\": [\n" +
                "        {\n" +
                "            \"internalId\": " + internalId + ",\n" +
                "            \"section\": \"" + dimension + "\",\n" +
                "            \"dimension\": \"" + section + "\"\n" +
                "        }\n" +
                "    ],\n" +
                "    \"profileType\": null\n" +
                "}";
    }

    public String aluminiumShutterPayLoad(String moduleObjectId, StringBuilder shutterIdsJson, String frameCode, String frameColorCode, String frameColorName, String frameColourImage, String frameMaterialId) {
        // Construct the payload
        return "[{" +
                "\"moduleId\":\"" + moduleObjectId + "\"," +
                "\"isSectionEnabled\":{}," +
                "\"shutterIds\":{" + shutterIdsJson + "}," +
                "\"frameData\":{" +
                "\"frameCode\":\"" + frameCode + "\"," +
                "\"frameColorCode\":\"" + frameColorCode + "\"," +
                "\"frameColorName\":\"" + frameColorName + "\"," +
                "\"frameColourImage\":\"" + frameColourImage + "\"," +
                "\"frameMaterialId\":\"" + frameMaterialId + "\"," +
                "\"frameName\":\"Aluminium Profile With Lipping With Handle AlPro\"" +
                "}," +
                "\"selectedShutterDesign\":\"\"" +
                "}]";
    }

    public String getMultiPartShutterPayload(String moduleObjectId, String shutterCategory,
                                             String frameCode, String frameColorName, String frameColorCode,
                                             String frameColourImage, String frameMaterialId,
                                             String shutterObjectIdLeft, String frameNameLeft,
                                             String shutterObjectIdRight, String frameNameRight) {

        StringBuilder json = new StringBuilder("{\n" +
                "    \"modules\": [\n" +
                "        {\n" +
                "            \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                "            \"shutterCategory\": \"" + shutterCategory + "\"");

        if (shutterObjectIdLeft != null || shutterObjectIdRight != null) {
            json.append(",\n            \"multipartShutters\": {");

            boolean hasLeft = false;
            if (shutterObjectIdLeft != null) {
                json.append("\n                \"LEFT\": {\n")
                        .append("\"shutterObjectId\": \"").append(shutterObjectIdLeft).append("\",\n")
                        .append("                    \"frameName\": \"").append(frameNameLeft).append("\",\n")
                        .append("                    \"frameCode\": \"").append(frameCode).append("\",\n")
                        .append("                    \"frameColorName\": \"").append(frameColorName).append("\",\n")
                        .append("                    \"frameColorCode\": \"").append(frameColorCode).append("\",\n")
                        .append("                    \"frameColourImage\": \"").append(frameColourImage).append("\",\n")
                        .append("                    \"frameMaterialId\": \"").append(frameMaterialId).append("\",\n")
                        .append("                    \"panels\": []\n")
                        .append("                }");
                hasLeft = true;
            }

            if (shutterObjectIdRight != null) {
                if (hasLeft) {
                    json.append(",");
                }
                json.append("\n                \"RIGHT\": {\n")
                        .append("                    \"shutterObjectId\": \"").append(shutterObjectIdRight).append("\",\n")
                        .append("                    \"frameName\": \"").append(frameNameRight).append("\",\n")
                        .append("                    \"frameCode\": \"").append(frameCode).append("\",\n")
                        .append("                    \"frameColorName\": \"").append(frameColorName).append("\",\n")
                        .append("                    \"frameColorCode\": \"").append(frameColorCode).append("\",\n")
                        .append("                    \"frameColourImage\": \"").append(frameColourImage).append("\",\n")
                        .append("                    \"frameMaterialId\": \"").append(frameMaterialId).append("\",\n")
                        .append("                    \"panels\": []\n")
                        .append("                }");
            }
            json.append("\n            }"); // Close multipartShutters
        }

        json.append("\n        }\n    ]\n}");

        return json.toString();
    }

    public String getAddAccessoriesPayload(String moduleObjectId, List<String> shutterObjectIds, Map<String, String> accessoryData) {
        StringBuilder requestBody;

        if (accessoryData.get("cabinateCode") != null) {
            requestBody = new StringBuilder("{\n" +
                    "  \"modules\": [\n" +
                    "    {\n" +
                    "      \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                    "      \"shutterAccessories\": [\n" +
                    "        {\n" +
                    "          \"shutterObjectId\": \"" + (shutterObjectIds != null && !shutterObjectIds.isEmpty() ? shutterObjectIds.getFirst() : "") + "\",\n" +
                    "          \"accessory\": {},\n" +
                    "          \"addOnAccessories\": [],\n" +
                    "          \"cutleryAccessories\": []\n" +
                    "        }\n" +
                    "      ],\n" +
                    "      \"cabinetAccessories\": [\n" +
                    "        {\n" +
                    "          \"accessory\": {\n" +
                    "            \"code\": " + Integer.parseInt(accessoryData.get("cabinateCode")) + ",\n" +
                    "            \"name\": \"" + accessoryData.get("cabinateName") + "\",\n" +
                    "            \"quantity\": 1,\n" +
                    "            \"enabled\": " + (accessoryData.get("cabinateIsEnabled") != null ? accessoryData.get("cabinateIsEnabled") : "false") + ",\n" +
                    "            \"image\": \"" + accessoryData.get("cabinateImgUrl") + "\",\n" +
                    "            \"htcMotion\": \"" + accessoryData.get("cabinateHtcMotion") + "\",\n" +
                    "            \"htcMake\": \"" + accessoryData.get("cabinateHtcMake") + "\",\n" +
                    "            \"softClose\": " + (accessoryData.get("cabinateIsEnabled") != null ? accessoryData.get("cabinateIsEnabled") : "false") + "\n" +
                    "          },\n" +
                    "          \"addOnAccessories\": [],\n" +
                    "          \"cutleryAccessories\": []\n" +
                    "        }\n" +
                    "      ]\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}");
        } else {
            requestBody = new StringBuilder("{\n" +
                    "  \"modules\": [\n" +
                    "    {\n" +
                    "      \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                    "      \"shutterAccessories\": [\n");

            boolean isFirstShutter = true;
            for (String shutterObjectId : shutterObjectIds) {
                if (isFirstShutter) {
                    requestBody.append("      {\n" + "        \"shutterObjectId\": \"").append(shutterObjectId).append("\",\n").append("        \"accessory\": {\n").append("          \"code\": \"").append(accessoryData.get("shutterCode")).append("\",\n").append("          \"name\": \"").append(accessoryData.get("shutterName")).append("\",\n").append("          \"quantity\": 1,\n").append("          \"enabled\": ").append(accessoryData.get("shutterIsEnabled")).append(",\n").append("          \"image\": \"").append(accessoryData.get("shutterImgUrl")).append("\",\n").append("          \"htcMotion\": \"").append(accessoryData.get("shutterHtcMotion")).append("\",\n").append("          \"htcMake\": \"").append(accessoryData.get("shutterHtcMake")).append("\",\n").append("          \"softClose\": ").append(accessoryData.get("shutterIsEnabled")).append("\n").append("        },\n").append("        \"addOnAccessories\": [],\n").append("        \"cutleryAccessories\": []\n").append("      },\n");
                    isFirstShutter = false;
                } else {
                    requestBody.append("      {\n" + "        \"shutterObjectId\": \"").append(shutterObjectId).append("\",\n").append("        \"accessory\": {},\n").append("        \"addOnAccessories\": [],\n").append("        \"cutleryAccessories\": []\n").append("      },\n");
                }
            }

            if (!shutterObjectIds.isEmpty()) {
                requestBody = new StringBuilder(requestBody.substring(0, requestBody.length() - 2));
            }

            requestBody.append("""
                    
                          ],
                          "cabinetAccessories": []
                        }
                      ]
                    }
                    """);
        }

        return requestBody.toString();
    }

    public String getAddInternalComponentPayload(String moduleObjectId, String dimension,
                                                 String internalId, String section, String height) {
        return "{\n" +
                "  \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                "  \"internals\": [\n" +
                "    {\n" +
                "      \"dimension\": \"" + dimension + "\",\n" +
                "      \"internalId\": " + internalId + ",\n" +
                "      \"section\": \"" + section + "\",\n" +
                "      \"height\": " + height + ",\n" +
                "      \"internalProperty\": \"fixed\",\n" +
                "      \"position\": { \"x\": 0, \"y\": 334, \"z\": 0 },\n" +
                "      \"rotation\": { \"x\": 0, \"y\": 0, \"z\": 0 }\n" +
                "    }\n" +
                "  ]\n" +
                "}";
    }

}
