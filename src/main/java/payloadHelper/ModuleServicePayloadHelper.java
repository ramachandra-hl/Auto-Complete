package payloadHelper;

import io.restassured.response.Response;
import services.ModuleService;
import services.SynapseService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleServicePayloadHelper {

    SynapseService synapseService = new SynapseService();

    public String carcassMaterialPayload(Map<String, String> payloadData) {
        return "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"carcassMaterial\": {\r\n" + "				\"carcassName\": \"" + payloadData.get("carcassName") + "\",\r\n" + "				\"carcassCode\": \"" + payloadData.get("carcassCode") + "\",\r\n" + "				\"carcassColourCode\": \"" + payloadData.get("carcassColourCode") + "\",\r\n" + "				\"carcassColourImage\": \"" + payloadData.get("carcassColourImage") + "\",\r\n" + "				\"carcassColourName\": \"" + payloadData.get("carcassColourName") + "\",\r\n" + "				\"carcassMaterialId\": \"" + payloadData.get("carcassMaterialId") + "\",\r\n" + "				\"carcassMirrorData\": {\r\n" + "					\"meshId\": null,\r\n" + "					\"position\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					},\r\n" + "					\"rotation\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					}\r\n" + "				}\r\n" + "			}\r\n" + "		}\r\n" + "	]\r\n" + "}";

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

    public String shutterMaterialPayload(Map<String, Object> payloadData, List<String> shutterObjectId) {
        String str = "";
        String coreCode = (String) payloadData.get("shutterCoreCode");
        String coreName = (String) payloadData.get("shutterCoreName");
        String finishCode = (String) payloadData.get("shutterFinishCode");
        String finishName = (String) payloadData.get("shutterFinishName");
        String shutterColourCode = (String) payloadData.get("shutterColourCode");
        String colourNam = (String) payloadData.get("shutterColourName");
        String materialId = (String) payloadData.get("shutterMaterialIdMaterialId");
        Map<String, String> subDesignDetails =getShutterFamilyDetails(finishCode);
        String designCode = subDesignDetails.get("designCode");
        String subDesignId = subDesignDetails.get("subDesignId");
        String subDesignName = subDesignDetails.get("subDesignName");
        int count = 0;
        int total = shutterObjectId.size();
        for (String sI : shutterObjectId) {
            count++;
            str += "                {\r\n"
                    + "                    \"shutterObjectId\": \"" + sI + "\",\r\n"
                    + "                    \"coreCode\": \"" + coreCode + "\",\r\n"
                    + "                    \"coreName\": \"" + coreName + "\",\r\n"
                    + "                    \"finishCode\": \"" + finishCode + "\",\r\n"
                    + "                    \"finishName\": \"" + finishName + "\",\r\n"
                    + "                    \"colourCode\": \"" + shutterColourCode + "\",\r\n"
                    + "                    \"colourName\": \"" + colourNam + "\",\r\n"
                    + "                    \"materialId\": \"" + materialId + "\",\r\n"
                    + "                    \"glassAnnotation\": null,\r\n"
                    + "                    \"glassColorCode\": null,\r\n"
                    + "                    \"glassColorName\": null,\r\n"
                    + "                    \"glassColourImage\": null,\r\n"
                    + "                    \"glassMaterialId\": null,\r\n"
                    + "                    \"glassMaterialName\": null,\r\n"
                    + "                    \"mirrorData\": null,\r\n"
                    + "                    \"designCode\": \"" + designCode + "\",\r\n"
                    + "                    \"subDesignName\": \"" + subDesignName + "\",\r\n"
                    + "                    \"subDesignId\": \"" + subDesignId + "\"\r\n"
                    + "                }\r\n";
            if (count < total) {
                str += ",\r\n";
            } else {
                str += "\r\n";
            }
        }
        String subPayload = str.substring(0, str.length() - 1);
        return "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"shutterCategory\": \"" + payloadData.get("shutterCategory") + "\",\r\n" + "			\"updateGroupPanels\": true,\r\n"
                + "			\"shutterMaterials\": [\r\n" + subPayload + "			]\r\n" + "		}\r\n" + "	]\r\n" + "}\r\n";

    }

    public Map<String, String> getShutterFamilyDetails(String familyVariantId) {
        Response response = synapseService.getShutterFamily();
        List<Map<String, Object>> shutterFamilyDetails = response.jsonPath().get();

        for (Map<String, Object> shutterFamily : shutterFamilyDetails) {
            String finishCode = shutterFamily.get("familyVariantId").toString();
            if (finishCode.equals(familyVariantId)) {
                Map<String, String> result = new HashMap<>();
                if (shutterFamily.get("subDesign") != null) {
                    Map<String, String> subDesignData = (Map<String, String>) shutterFamily.get("subDesign");
                    result.put("subDesignName", subDesignData.get("designName"));
                    result.put("subDesignId", String.valueOf(subDesignData.get("designID")));
                    result.put("designCode", String.valueOf(shutterFamily.get("designCode")));
                }
                return result;
            }
        }

        return null;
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

    public String aluminiumShutterPayLoad(String moduleObjectId, StringBuilder shutterIdsJson,String frameCode, String frameColorCode,String frameColorName,String frameColourImage, String frameMaterialId){
        // Construct the payload
       return  "[{" +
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

    public  String getMultiPartShutterPayload(String moduleObjectId, String shutterCategory,
                                                    String frameCode, String frameColorName, String frameColorCode,
                                                    String frameColourImage, String frameMaterialId,
                                                    String shutterObjectIdLeft, String frameNameLeft,
                                                    String shutterObjectIdRight, String frameNameRight) {

        StringBuilder json = new StringBuilder("{\n" +
                "    \"modules\": [\n" +
                "        {\n" +
                "            \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                "            \"shutterCategory\": \"" + shutterCategory + "\"");

        // Only add multipartShutters if at least one shutter exists
        if (shutterObjectIdLeft != null || shutterObjectIdRight != null) {
            json.append(",\n            \"multipartShutters\": {");

            boolean hasLeft = false; // To track if LEFT section exists
            if (shutterObjectIdLeft != null) {
                json.append("\n                \"LEFT\": {\n")
                        .append("                    \"shutterObjectId\": \"").append(shutterObjectIdLeft).append("\",\n")
                        .append("                    \"frameName\": \"").append(frameNameLeft).append("\",\n")
                        .append("                    \"frameCode\": \"").append(frameCode).append("\",\n")
                        .append("                    \"frameColorName\": \"").append(frameColorName).append("\",\n")
                        .append("                    \"frameColorCode\": \"").append(frameColorCode).append("\",\n")
                        .append("                    \"frameColourImage\": \"").append(frameColourImage).append("\",\n")
                        .append("                    \"frameMaterialId\": \"").append(frameMaterialId).append("\",\n")
                        .append("                    \"panels\": []\n")
                        .append("                }");
                hasLeft = true; // Mark LEFT as added
            }

            if (shutterObjectIdRight != null) {
                if (hasLeft) {
                    json.append(","); // Add comma only if LEFT exists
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
    public  String getAddAccessoriesPayload(String moduleObjectId, List<String> shutterObjectIds, Map<String, String> accessoryData) {
        String requestBody = "";

        if (accessoryData.get("cabinateCode") != null) {
            requestBody = "{\n" +
                    "  \"modules\": [\n" +
                    "    {\n" +
                    "      \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                    "      \"shutterAccessories\": [\n" +
                    "        {\n" +
                    "          \"shutterObjectId\": \"" + (shutterObjectIds != null && !shutterObjectIds.isEmpty() ? shutterObjectIds.get(0) : "") + "\",\n" +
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
                    "}";
        } else {
            requestBody = "{\n" +
                    "  \"modules\": [\n" +
                    "    {\n" +
                    "      \"moduleObjectId\": \"" + moduleObjectId + "\",\n" +
                    "      \"shutterAccessories\": [\n";

            boolean isFirstShutter = true;
            for (String shutterObjectId : shutterObjectIds) {
                if (isFirstShutter) {
                    requestBody += "      {\n" +
                            "        \"shutterObjectId\": \"" + shutterObjectId + "\",\n" +
                            "        \"accessory\": {\n" +
                            "          \"code\": \"" + accessoryData.get("shutterCode") + "\",\n" +
                            "          \"name\": \"" + accessoryData.get("shutterName") + "\",\n" +
                            "          \"quantity\": 1,\n" +
                            "          \"enabled\": " + accessoryData.get("shutterIsEnabled") + ",\n" +
                            "          \"image\": \"" + accessoryData.get("shutterImgUrl") + "\",\n" +
                            "          \"htcMotion\": \"" + accessoryData.get("shutterHtcMotion") + "\",\n" +
                            "          \"htcMake\": \"" + accessoryData.get("shutterHtcMake") + "\",\n" +
                            "          \"softClose\": " + accessoryData.get("shutterIsEnabled") + "\n" +
                            "        },\n" +
                            "        \"addOnAccessories\": [],\n" +
                            "        \"cutleryAccessories\": []\n" +
                            "      },\n";
                    isFirstShutter = false;
                } else {
                    requestBody += "      {\n" +
                            "        \"shutterObjectId\": \"" + shutterObjectId + "\",\n" +
                            "        \"accessory\": {},\n" +
                            "        \"addOnAccessories\": [],\n" +
                            "        \"cutleryAccessories\": []\n" +
                            "      },\n";
                }
            }

            if (shutterObjectIds.size() > 0) {
                requestBody = requestBody.substring(0, requestBody.length() - 2);
            }

            requestBody += "\n      ],\n" +
                    "      \"cabinetAccessories\": []\n" +
                    "    }\n" +
                    "  ]\n" +
                    "}\n";
        }

        return requestBody;
    }

    public  String getAddInternalComponentPayload(String moduleObjectId, String dimension,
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
