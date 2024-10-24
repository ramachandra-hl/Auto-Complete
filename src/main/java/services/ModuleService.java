package services;

import io.restassured.response.Response;
import org.json.simple.JSONObject;
import org.json.simple.parser.ParseException;
import org.testng.Assert;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static configurator.ApiService.*;
import static utility.PropertiesReader.baseURl;

import static services.SynapseService.*;

public class ModuleService {
    Response response;

    public Response addUnitEntry(String projectId, String floorId, String roomId, Map<String, String> token, String fileName) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries", fileName, token);
        System.out.println(response.body().asPrettyString());
        Assert.assertEquals(200, response.statusCode());

        return response;
    }

    public Response deleteUnitEntry(String projectId, String floorId, String roomId, String unitEntityId, Map<String, String> token) {
        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + unitEntityId, token);
        System.out.println(response.body().asPrettyString());
        Assert.assertEquals(200, response.statusCode());

        return response;
    }

    public Response addModule(String projectId, String floorId, String roomId, String zoneID, String moduleID, String fileName, Map<String, String> token) {
        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID);
        Response response1 = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/zone/" + zoneID + "/module/" + moduleID, fileName, token);
        Assert.assertEquals(200, response1.statusCode());

        return response1;
    }


    public Response deleteModule(String projectId, String floorId, String roomId, String unitEntryID, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/unitEntry/" + unitEntryID + "/module", fileName, token);
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, String filename, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", filename, token);
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    public Response addCustomZone(String projectId, String floorId, String roomId, JSONObject data, Map<String, String> token) {
        response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone", data, token);
        System.out.println(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/customzone");
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    public Response applyCarcasMaterial(String projectId, String floorId, String roomId, String uId, Map<String, String> payloadData, Map<String, String> token) {

        String payload = "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"carcassMaterial\": {\r\n" + "				\"carcassName\": \"" + payloadData.get("carcassName") + "\",\r\n" + "				\"carcassCode\": \"" + payloadData.get("carcassCode") + "\",\r\n" + "				\"carcassColourCode\": \"" + payloadData.get("carcassColourCode") + "\",\r\n" + "				\"carcassColourImage\": \"" + payloadData.get("carcassColourImage") + "\",\r\n" + "				\"carcassColourName\": \"" + payloadData.get("carcassColourName") + "\",\r\n" + "				\"carcassMaterialId\": \"" + payloadData.get("carcassMaterialId") + "\",\r\n" + "				\"carcassMirrorData\": {\r\n" + "					\"meshId\": null,\r\n" + "					\"position\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					},\r\n" + "					\"rotation\": {\r\n" + "						\"x\": 0,\r\n" + "						\"y\": 0,\r\n" + "						\"z\": 0\r\n" + "					}\r\n" + "				}\r\n" + "			}\r\n" + "		}\r\n" + "	]\r\n" + "}";
        System.out.println(payload);
        return response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/carcass", payload, token);
    }


    public Response applyCarcass(String projectId, String floorId, String roomId, String uid, String carcassCode, String carcassName, String moduleObjectId, String carcassColourName, Map<String, String> token) throws IOException, ParseException {
        String orderProfileType = "HOMELANE";
        Response MaterialColorCarcasResponse = getMaterialColor("cabinet", "10001", carcassCode);
        List<Map<String, Object>> carcasColourDetailsList = MaterialColorCarcasResponse.jsonPath().getList("data.getColour");
        Map<String, String> carcasMap = new HashMap<>();

        Map<String, Map<String, Object>> map2 = new HashMap<>();
        for (Map<String, Object> map : carcasColourDetailsList) {
            map2.put((String) map.get("colourName"), map);
        }
        System.out.println(carcassColourName);
        String carcassColourCode = (String) map2.get(carcassColourName).get("colourId");
        String carcassColourImage = (String) map2.get(carcassColourName).get("colourImage");
        String carcassMaterialId = (String) map2.get(carcassColourName).get("assetMaterialId");

        carcasMap.put("carcassCode", carcassCode);
        carcasMap.put("carcassName", carcassName);
        carcasMap.put("carcassColourCode", carcassColourCode);
        carcasMap.put("carcassColourImage", carcassColourImage);
        carcasMap.put("carcassColourName", carcassColourName);
        carcasMap.put("carcassMaterialId", carcassMaterialId);
        carcasMap.put("moduleObjectId", moduleObjectId);


        Response applyCarcasMaterialResponse = applyCarcasMaterial(projectId, floorId, roomId, uid, carcasMap, token);
        System.out.println(applyCarcasMaterialResponse.asPrettyString());
        return applyCarcasMaterialResponse;
    }


    public Response applyShutterMaterial(String projectId, String floorId, String roomId, String uId, Map<String, Object> payloadData, List<String> shutterObjectId, Map<String, String> token) throws IOException, ParseException {
        String str = "";
        String coreCode = (String) payloadData.get("shutterCoreCode");
        String coreName = (String) payloadData.get("shutterCoreName");
        String finishCode = (String) payloadData.get("shutterFinishCode");
        String finishName = (String) payloadData.get("shutterFinishName");
        String shutterColourCode = (String) payloadData.get("shutterColourCode");
        String colourNam = (String) payloadData.get("shutterColourName");
        String materialId = (String) payloadData.get("shutterMaterialIdMaterialId");
        for (String sI : shutterObjectId) {
            str = str + "				{\r\n" + "					\"shutterObjectId\": \"" + sI + "\",\r\n" + "					\"coreCode\": \"" + coreCode + "\",\r\n"

                    + "					\"coreName\": \"" + coreName + "\",\r\n" + "					\"finishCode\": \"" + finishCode + "\",\r\n" + "					\"finishName\": \"" + finishName + "\",\r\n" + "					\"colourCode\": \"" + shutterColourCode + "\",\r\n" + "					\"colourName\": \"" + colourNam + "\",\r\n" + "					\"materialId\": \"" + materialId + "\",\r\n" + "					\"glassAnnotation\": null,\r\n" + "					\"glassColorCode\": null,\r\n" + "					\"glassColorName\": null,\r\n" + "					\"glassColourImage\": null,\r\n" + "					\"glassMaterialId\": null,\r\n" + "					\"glassMaterialName\": null,\r\n" + "					\"mirrorData\": null\r\n" + "				}\r\n" + ",";
        }

        String subPayload = str.substring(0, str.length() - 1);

        String payload = "{\r\n" + "	\"modules\": [\r\n" + "		{\r\n" + "			\"moduleObjectId\": \"" + payloadData.get("moduleObjectId") + "\",\r\n" + "			\"shutterCategory\": \"" + payloadData.get("shutterCategory") + "\",\r\n" + "			\"updateGroupPanels\": true,\r\n"

                + "			\"shutterMaterials\": [\r\n" + subPayload + "			]\r\n" + "		}\r\n" + "	]\r\n" + "}\r\n" + "";

        response = invokePutRequest(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/shutterFascia", payload, token);
        System.out.println(payload);
        System.out.println(baseURl + "/api/v1.0/projects/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntries/" + uId + "/material/shutterFascia");
        return response;
    }


    public Response applyShutter(String projectId, String floorId, String roomId, String uid, String categoryId, String subCategoryId, String moduleId, String shutterCoreCode, String shutterFinishCode, String shutterCategory, String moduleObjectId, List<String> shutterObjectId, String shutterColourCode, Map<String, String> token) throws IOException, ParseException {
        Response res = getAllShutters(categoryId, subCategoryId, moduleId);
        // Extracting each list of materials
        List<Map<String, String>> woodenMaterials = res.jsonPath().getList("data.getWardrobeMaterial.woodenMaterials");
        List<Map<String, String>> visibleSideMaterials = res.jsonPath().getList("data.getWardrobeMaterial.visibleSideMaterials");
        List<Map<String, String>> multiPartShutterMaterials = res.jsonPath().getList("data.getWardrobeMaterial.multiPartShutterMaterials");
        String shutterCoreName = "";
        String shutterFinishName = "";

        // Combining all materials into one list
        List<Map<String, String>> allShutterDetails = new ArrayList<>();
        allShutterDetails.addAll(woodenMaterials);
        allShutterDetails.addAll(visibleSideMaterials);
        allShutterDetails.addAll(multiPartShutterMaterials);
        for (Map<String, String> shutterDetails : allShutterDetails) {
            if (shutterDetails.get("shutterCoreCode").equals(shutterCoreCode) && shutterDetails.get("shutterFinishCode").equals(shutterFinishCode)) {
                shutterCoreName = shutterDetails.get("shutterCoreName");
                shutterFinishName = shutterDetails.get("shutterFinishName");
                break;
            }
        }
        Map<String, Object> shutterMap = new HashMap<>();
        String orderProfileType = "HOMELANE";

        Response MaterialColorShutterResponse = getMaterialColor("shutter", "10001", shutterFinishCode);

        List<Map<String, Object>> shutterColourDetailsList = MaterialColorShutterResponse.jsonPath().getList("data.getColour");
        for (Map<String, Object> color : shutterColourDetailsList) {
            if (color.get("colourId").equals(shutterColourCode)) {
                shutterMap.put("shutterColourName", color.get("colourName"));
                shutterMap.put("shutterColourImage", color.get("colourImage"));
                shutterMap.put("shutterMaterialIdMaterialId", color.get("assetMaterialId"));
                break;
            }
        }
        shutterMap.put("shutterCoreCode", shutterCoreCode);
        shutterMap.put("shutterCoreName", shutterCoreName);
        shutterMap.put("shutterFinishCode", shutterFinishCode);
        shutterMap.put("shutterFinishName", shutterFinishName);
        shutterMap.put("shutterCategory", shutterCategory);
        shutterMap.put("moduleObjectId", moduleObjectId);

        System.out.println(shutterMap);
        Response applyShutteraterialResponse = applyShutterMaterial(projectId, floorId, roomId, uid, shutterMap, shutterObjectId, token);
        return applyShutteraterialResponse;
    }


    public Response addInternalComponent(String pID, String fId, String rId, String moduleId, String categoryId, String subCategoryId, String moduleObjectId, String unitEtryId, String internalId, String dimension, String section, Map<String, String> token) {
        Response internalDetails = SynapseService.getInternalsQuery(moduleId, section, dimension, categoryId, subCategoryId);
        List<Integer> internalIds = internalDetails.jsonPath().getList("data.getInternals.internalId");
        boolean flag = false;
        for (int intern : internalIds) {
            System.out.println(intern + internalId);
            if (intern == Integer.parseInt(internalId)) {
                flag = true;
            }
        }
        if (flag) {
            String payload = "{\n" + "    \"moduleObjectId\": \"" + moduleObjectId + "\",\n" + "    \"newModuleId\": " + moduleId + ",\n" + "    \"categoryId\": " + categoryId + ",\n" + "    \"subCategoryId\": " + subCategoryId + ",\n" + "    \"isGola\": " + true + ",\n" + "    \"internals\": [\n" + "        {\n" + "            \"internalId\": " + internalId + ",\n" + "            \"section\": \"" + dimension + "\",\n" + "            \"dimension\": \"" + section + "\"\n" + "        }\n" + "    ],\n" + "    \"profileType\": null\n" + "}";
            System.out.println(payload);
            response = invokePutRequest(baseURl + "/api/v1.0/project/" + pID + "/floors/" + fId + "/rooms/" + rId + "/unitEntries/" + unitEtryId + "/replaceModules", payload, token);
            Assert.assertEquals(response.statusCode(), 200, response.asPrettyString());
            return response;
        } else {
            System.out.println("not Applicable");
            return null;
        }
    }

    public Response addInternalAccesories(String projectId, String floorId, String roomId, String categoryId, String subCategoryId, String width, String depth, String height, String moduleObjectId, String internalId, String wardrobeInternalId, String unitentryId, String internalCode, Map<String, String> token) {
        Response accessoriesRes = getAccDetails(internalId, categoryId, subCategoryId, width, depth, height);
        List<Map<String, Object>> accessoriesData = accessoriesRes.jsonPath().getList("data");
        System.out.println(accessoriesData);
        boolean flag = false;
        String internalName = "";
        for (Map<String, Object> item : accessoriesData) {

            String code = (String) item.get("code");
            System.out.println(internalCode + "  " + code);
            if (code.equals(internalCode)) {
                flag = true;
                internalName = (String) item.get("name");
            }
        }
        if (flag) {
            String payload = "{\n" + "	\"code\": \"" + internalCode + "\",\n" + "	\"name\": \"" + internalName + "\",\n" + "	\"distanceFromTop\": 241,\n" + "	\"xoffset\": 18.5,\n" + "	\"yoffset\": 1823,\n" + "	\"zoffset\": 28\n" + "}";
            System.out.println(payload);
            response = invokePostRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/unitEntry/" + unitentryId + "/module/" + moduleObjectId + "/wardrobeInternal/" + wardrobeInternalId + "/wardrobeInternalAccessory", payload, token);
            System.out.println(response.asPrettyString());
            Assert.assertEquals(response.getStatusCode(), 200);
            return response;
        } else {
            System.out.println("not applicable");
            return null;
        }

    }

    public String getWardrobeInternalId(Response response, String internalId) {
        String wardrobeInternalId = "";
        List<Map<String, Object>> miqModules = response.jsonPath().getList("miqModules");
        for (Map<String, Object> miqModule : miqModules) {
            List<Map<String, String>> wardrobeInternals = (List<Map<String, String>>) miqModule.get("wardrobeInternals");
            for (Map<String, String> wardrobeInternal : wardrobeInternals) {
                String internals = String.valueOf(wardrobeInternal.get("internalId"));
                if (internals.equals(internalId)) {
                    wardrobeInternalId = wardrobeInternal.get("objectId");
                    System.out.println(wardrobeInternal.get("objectId"));
                }
            }
        }
        return wardrobeInternalId;
    }
}
