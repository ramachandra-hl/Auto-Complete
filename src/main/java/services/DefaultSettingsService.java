package services;

import io.restassured.response.Response;
import org.testng.Assert;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.invokeGetRequestWithHeaders;
import static configurator.ApiService.invokePutRequest;
import static services.SynapseService.getMaterialColor;
import static utility.PropertiesReader.baseURl;

public class DefaultSettingsService {
Response response;
    public Response getDefaultMaterials(String projectId, String floorId, String roomId, Map<String, String> token){
        String url =baseURl+ "/api/v1.0/project/"+projectId+"/floors/"+floorId+"/rooms/"+roomId+"/defaultMaterials";
        response = invokeGetRequestWithHeaders(url, token);
        Assert.assertEquals(200, response.getStatusCode());
        return  response;

    }

    public void getCarcassDetails(String category, String subCategory, String carcassCode, String colourCode) {
        // Fetch cabinet details by categories
        Response cabinetResponse = NucleusServices.getCabinetByCategories(category, subCategory);
        List<Map<String, Object>> cabinetDataList = cabinetResponse.jsonPath().getList("data");

        String carcassName = null;
        Map<String, String> carcassDetails = new HashMap<>();

        // Find the carcass name with the given material ID
        for (Map<String, Object> cabinetData : cabinetDataList) {
            if (carcassCode.equals(cabinetData.get("materialID").toString())) {
                carcassName = cabinetData.get("materialName").toString();
                break;
            }
        }

        // Fetch material color details for the carcass
        Response materialColorResponse = getMaterialColor("cabinet", carcassCode);

        if (carcassName != null && materialColorResponse.getStatusCode() == 200) {
            carcassDetails.put("materialID", carcassCode);

            // Extract color data
            List<Map<String, Object>> colorDataList = materialColorResponse.jsonPath().getList("data.getColour");
            for (Map<String, Object> colorData : colorDataList) {
                if (colourCode.equals(colorData.get("colourId").toString())) {
                    carcassDetails.put("carcassColourCode", colorData.get("colourId").toString());
                    carcassDetails.put("carcassColourName", colorData.get("colourName").toString());
                    carcassDetails.put("carcassColourImage", colorData.get("colourImage").toString());
                    carcassDetails.put("carcassMaterialId", colorData.get("assetMaterialId").toString());
                    break;
                }
            }
        }

        // Print the carcass details
        System.out.println(carcassDetails);
    }


    public void updateDefaultMaterials(String projectId, String floorId, String roomId, Map<String, String> token) {
        // General details
        String materialQualityPreset = "AUTO";
        String materialProductType = null;
        String materialCategoryId = null;
        String materialSubCategoryId = null;

        // Carcass details
        String carcassMaterialCode = null;
        String carcassMaterialName = null;
        String carcassMaterialId = null;
        String carcassColorCode = null;
        String carcassColorName = null;
        String carcassColorImage = null;
        String carcassMaterialType = null;

        // Shutter details
        String shutterMaterialCode = null;
        String shutterMaterialName = null;
        String shutterMaterialId = null;
        String shutterColorCode = null;
        String shutterColorName = null;
        String shutterColorImage = null;
        String shutterFinishCode = null;
        String shutterFinishName = null;

        // Glass details
        String glassMaterialCode = null;
        String glassMaterialName = null;
        String glassMaterialId = null;
        String glassColorCode = null;
        String glassColorName = null;
        String glassColorImage = null;
        String glassMaterialType = null;
        boolean isGlassMirror = false;
        String[] glassMaterialFamilies = null;

        // Fetch default materials
        Response response = getDefaultMaterials(projectId, floorId, roomId, token);
        List<Map<String, Object>> materialsData = response.jsonPath().getList("materialData");

        for (Map<String, Object> materialData : materialsData) {
            Map<String, String> carcassData = (Map<String, String>) materialData.get("carcass");
            Map<String, String> shutterData = (Map<String, String>) materialData.get("shutter");
            Map<String, String> glassData = (Map<String, String>) materialData.get("glassMaterial");

            materialCategoryId = materialData.get("categoryId").toString();
            materialSubCategoryId = materialData.get("subCategoryId").toString();

            if (materialCategoryId.equals("10003") && materialSubCategoryId.equals("10001")) {
                carcassMaterialCode = carcassData.get("code");
                carcassColorCode = carcassData.get("colourCode");

                shutterFinishCode = shutterData.get("finishCode");
                shutterColorCode = shutterData.get("colourCode");

                glassMaterialCode = glassData.get("code");
                glassColorCode = glassData.get("colourCode");

                if (carcassMaterialCode.equals("10002") && carcassColorCode.equals("10002")
                        && shutterFinishCode.equals("10004-10144") && shutterColorCode.equals("12362")
                        && glassMaterialCode.equals("10073") && glassColorCode.equals("10073")) {

                    carcassMaterialName = carcassData.get("name");
                    carcassMaterialId = carcassData.get("materialId");
                    carcassColorName = carcassData.get("colourName");
                    carcassColorImage = carcassData.get("colourImage");

                    shutterMaterialCode = shutterData.get("code");
                    shutterMaterialName = shutterData.get("name");
                    shutterMaterialId = shutterData.get("materialId");
                    shutterColorName = shutterData.get("colourName");
                    shutterColorImage = shutterData.get("colourImage");
                    shutterFinishName = shutterData.get("finishName");

                    glassMaterialName = glassData.get("name");
                    glassColorName = glassData.get("colourName");
                    glassMaterialId = glassData.get("materialId");
                    glassColorImage = glassData.get("colourImage");
                    glassMaterialType = glassData.get("type");
                   // glassMaterialFamilies = new String[]{glassData.get("families").toString()};
                }
            }
        }

        // Construct payload
        String payload = "{\n" +
                "    \"qualityPreset\": \"" + materialQualityPreset + "\",\n" +
                "    \"materialData\": [\n" +
                "        {\n" +
                "            \"productType\": \"" + materialProductType + "\",\n" +
                "            \"categoryId\": \"" + materialCategoryId + "\",\n" +
                "            \"subCategoryId\": \"" + materialSubCategoryId + "\",\n" +
                "            \"carcass\": {\n" +
                "                \"code\": \"" + carcassMaterialCode + "\",\n" +
                "                \"name\": \"" + carcassMaterialName + "\",\n" +
                "                \"materialId\": \"" + carcassMaterialId + "\",\n" +
                "                \"colourCode\": \"" + carcassColorCode + "\",\n" +
                "                \"colourName\": \"" + carcassColorName + "\",\n" +
                "                \"colourImage\": \"" + carcassColorImage + "\",\n" +
                "                \"type\": \"" + carcassMaterialType + "\"\n" +
                "            },\n" +
                "            \"shutter\": {\n" +
                "                \"code\": \"" + shutterMaterialCode + "\",\n" +
                "                \"name\": \"" + shutterMaterialName + "\",\n" +
                "                \"materialId\": \"" + shutterMaterialId + "\",\n" +
                "                \"colourCode\": \"" + shutterColorCode + "\",\n" +
                "                \"colourName\": \"" + shutterColorName + "\",\n" +
                "                \"colourImage\": \"" + shutterColorImage + "\",\n" +
                "                \"finishCode\": \"" + shutterFinishCode + "\",\n" +
                "                \"finishName\": \"" + shutterFinishName + "\"\n" +
                "            },\n" +
                "            \"glassMaterial\": {\n" +
                "                \"code\": \"" + glassMaterialCode + "\",\n" +
                "                \"name\": \"" + glassMaterialName + "\",\n" +
                "                \"materialId\": \"" + glassMaterialId + "\",\n" +
                "                \"colourCode\": \"" + glassColorCode + "\",\n" +
                "                \"colourName\": \"" + glassColorName + "\",\n" +
                "                \"colourImage\": \"" + glassColorImage + "\",\n" +
                "                \"type\": \"" + glassMaterialType + "\",\n" +
                "                \"isMirror\": " + isGlassMirror + ",\n" +
                "                \"families\": [" + glassMaterialFamilies + "]\n" +
                "            }\n" +
                "        }\n" +
                "    ]\n" +
                "}";

        // Invoke PUT request
        String url = baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/defaultMaterials";
        Response res = invokePutRequest(url, payload, token);

        System.out.println("Payload: " + payload);
        System.out.println(res.asPrettyString());
        Assert.assertEquals(200, res.getStatusCode());
    }


//    @Test
//    public void rr(){
//        DefaultSettingsService defaultSettingsService = new DefaultSettingsService();
//        RoomService roomser = new RoomService();
//        roomser.createWall(projectID, floorID,token, "payloads/livingRoomWall.json");
//      Response roomres =   roomser.createRoom(projectID, floorID,token, "payloads/livingRoom.json");
//        String roomID = roomres.jsonPath().getString("rooms.id");
//        System.out.println(roomID + "room ID ");
//        roomID = roomID.substring(1,roomID.length()-1);
//        System.out.println(roomID);
//       defaultSettingsService.updateDefaultMaterials(projectID,floorID,roomID,token);
//    }

}
