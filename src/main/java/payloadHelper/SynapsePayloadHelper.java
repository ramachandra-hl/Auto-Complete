package payloadHelper;

import java.util.List;
import java.util.Map;

import static utility.PropertiesReader.*;

    public class SynapsePayloadHelper {

        /**
         * Generates the payload for fetching material color details.
         */
        public static String getMaterialColorPayload(String materialType, String materialId) {
            return "{ \"operationName\": \"getColourData\","
                    + "\"variables\": {"
                    + "\"materialType\": \"" + materialType + "\","
                    + "\"cityId\": " + cityId + ","
                    + "\"materialId\": \"" + materialId + "\","
                    + "\"finishId\": \"\","
                    + "\"orderProfileType\": \"" + orderProfileType + "\","
                    + "\"priceVersion\": \"" + priceVersion + "\","
                    + "\"paymentStage\": 0,"
                    + "\"projectCreationDate\": \"1733715255413\""
                    + "},"
                    + "\"query\": \"query getColourData($materialId: String!, $materialType: String!, $category: String, $subCategory: String, $family: String, $cityId: Int!, $orderProfileType: OrderProfileType!, $priceVersion: Int, $finishId: String, $paymentStage: Int, $projectCreationDate: String) {"
                    + "getColour(materialId: $materialId, cityId: $cityId, materialType: $materialType, category: $category, subCategory: $subCategory, family: $family, orderProfileType: $orderProfileType, priceVersion: $priceVersion, finishId: $finishId, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate) {"
                    + "colourId colourName colourImage assetMaterialId __typename }}\"}";
        }

        /**
         * Generates the payload for fetching internals details.
         */
        public static String getInternalsQueryPayload(String moduleId, String dimension, String applicableSection, String categoryId, String subcategoryId) {
            return "{ \"operationName\": \"getInternalsQuery\","
                    + "\"variables\": {"
                    + "\"moduleId\": " + moduleId + ","
                    + "\"applicableSection\": \"" + applicableSection + "\","
                    + "\"dimension\": \"" + dimension + "\","
                    + "\"categoryId\": " + categoryId + ","
                    + "\"subcategoryId\": " + subcategoryId
                    + "},"
                    + "\"query\": \"query getInternalsQuery($moduleId: Int!, $applicableSection: String!, $dimension: String!, $categoryId: Int!, $subcategoryId: Int!) {"
                    + "getInternals(moduleId: $moduleId, applicableSection: $applicableSection, dimension: $dimension, categoryId: $categoryId, subcategoryId: $subcategoryId) {"
                    + "internalId internalName internalDescription image brand lifestyle height accessories {"
                    + "code name imageUrl minQty maxQty __typename } __typename } }\"}";
        }

        /**
         * Generates the payload for fetching all shutters.
         */
        public static String getAllShuttersPayload(String categoryId, String subCategoryId, String moduleId) {
            return "{ \"operationName\": \"getWardrobeMaterials\","
                    + "\"variables\": {"
                    + "\"cityId\": " + cityId + ","
                    + "\"categoryId\": " + categoryId + ","
                    + "\"subCategoryId\": " + subCategoryId + ","
                    + "\"moduleId\": " + moduleId + ","
                    + "\"finishId\": \"\","
                    + "\"xpDoowupInHL\": true,"
                    + "\"orderProfileType\": \"" + orderProfileType + "\","
                    + "\"priceVersion\": " + priceVersion
                    + "},"
                    + "\"query\": \"query getWardrobeMaterials(...) { ... }\"}";
        }

        /**
         * Generates the payload for fetching zone data.
         */
        public static String getZoneDataPayload(String roomType, String zoneId, String categoryId, String subCategoryId, Map<String, List<String>> params) {
            List<String> moduleIds = params.get("moduleIds");
            List<String> dimensions = params.get("dimensions");

            StringBuilder moduleIdsPayload = new StringBuilder("[");
            for (int i = 0; i < moduleIds.size(); i++) {
                if (i > 0) {
                    moduleIdsPayload.append(", ");
                }
                moduleIdsPayload.append("{\"moduleId\":\"").append(moduleIds.get(i))
                        .append("\",\"dimension\":\"").append(dimensions.get(i))
                        .append("\",\"selectedShutterDesign\":\"\"}");
            }
            moduleIdsPayload.append("]");

            return "{ \"query\": \"query getZoneDataQuery(...) { ... }\","
                    + "\"variables\": {"
                    + "\"cityId\": " + cityId + ","
                    + "\"roomType\": \"" + roomType + "\","
                    + "\"zoneId\": \"" + zoneId + "\","
                    + "\"categoryId\": " + categoryId + ","
                    + "\"subCategoryId\": " + subCategoryId + ","
                    + "\"moduleIds\": " + moduleIdsPayload.toString() + ","
                    + "\"completeData\": true,"
                    + "\"profileType\": \"REGULAR\","
                    + "\"xpDoowupInHL\": true,"
                    + "\"orderProfileType\": \"" + orderProfileType + "\","
                    + "\"priceVersion\": " + priceVersion + ","
                    + "\"paymentStage\": 0,"
                    + "\"projectCreationDate\": \"1733807311996\","
                    + "\"isElemental\": false"
                    + "} }";
        }
    }
