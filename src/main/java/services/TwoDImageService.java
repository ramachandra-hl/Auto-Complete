package services;

import io.restassured.response.Response;
import org.json.simple.parser.ParseException;
import org.testng.Assert;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.Map;

import static configurator.ApiService.*;
import static utility.PropertiesReader.baseURl;

public class TwoDImageService {
    private Response response;
    private static final String filepath3 = "Payloads/Generate2DImagesPayload/";

    public Response generate2D(String projectId, String roomId, Map<String, String> token) {
        Response response = invokePostRequest(baseURl + "/api/v1/drawing/projects/" + projectId + "/rooms/" + roomId + "/generateAnnotation", token);
        System.out.println(response.body().asPrettyString());
        Assert.assertEquals(200, response.statusCode());
        return response;
    }

    private void perspective(String bUrl, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(bUrl + "/roomImage/perspective", filepath3 + fileName + ".json", token);
        Assert.assertEquals(201, response.statusCode());
    }

    private void material(String bUrl, String fileName, String elevationId, Map<String, String> token) {
        response = invokePostRequestWithFile(bUrl + "/roomImage/elevation/" + elevationId + "/material", filepath3 + fileName + ".json", token);
        System.out.println(response.body().asString());
        Assert.assertEquals(201, response.statusCode());
    }

    private void uploadImage(String bUrl, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(bUrl + "/roomImage/upload", filepath3 + fileName + ".json", token);
        Assert.assertEquals(201, response.statusCode());
    }

    private Response elevation(String bUrl, String fileName, Map<String, String> token) {
        response = invokePostRequestWithFile(bUrl + "/roomImage/elevation", filepath3 + fileName + ".json", token);
        Assert.assertEquals(201, response.statusCode());
        return response;
    }

    private void dimension(String bUrl, String fileName, String elevationId, Map<String, String> token) {
        response = invokePostRequestWithFile(bUrl + "/roomImage/elevation/" + elevationId + "/dimension", filepath3 + fileName + ".json", token);
        System.out.println(response.body().asString());
        Assert.assertEquals(201, response.statusCode());
    }

    private void zone(String fileName, String projectId, String roomId, Map<String, String> token) {
        response = invokePostRequestWithFile(baseURl + "/api/v1/drawing/projects/" + projectId + "/rooms/" + roomId + "/zones", filepath3 + fileName + ".json", token);
        System.out.println(response.body().asString());
        Assert.assertEquals(200, response.statusCode());
    }

    private void internal(String bUrl, String fileName, String elevationId, Map<String, String> token) {
        response = invokePostRequestWithFile(bUrl + "/roomImage/elevation/" + elevationId + "/internal", filepath3 + fileName + ".json", token);
        System.out.println(response.body().asString());
        Assert.assertEquals(201, response.statusCode());
    }

    public void generate2DImages(String projectId, String floorId, String roomId, Map<String, String> token) {
        String bUrl = baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId;
        uploadImage(bUrl, "upload1", token);
        Assert.assertEquals(201, response.statusCode());

        response = invokeDeleteRequest(bUrl + "/roomImage/perspective", token);
        Assert.assertEquals(200, response.statusCode());

        uploadImage(bUrl, "upload2", token);
        perspective(bUrl, "perspective2", token);
        uploadImage(bUrl, "upload3", token);
        perspective(bUrl, "perspective3", token);
        uploadImage(bUrl, "upload4", token);
        perspective(bUrl, "perspective4", token);
        uploadImage(bUrl, "upload5", token);
        perspective(bUrl, "perspective5", token);

        response = invokeDeleteRequest(bUrl + "/roomImage/elevation", token);
        Assert.assertEquals(200, response.statusCode());

        elevation(bUrl, "elevation2", token);
        elevation(bUrl, "elevation3", token);
        elevation(bUrl, "elevation4", token);
        elevation(bUrl, "elevation5", token);

        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floor/" + floorId + "/room/" + roomId + "/saveCrossCeilingModules", filepath3 + "savecrossceilingmodule.json", token);
//      /  Assert.assertEquals(200, response.statusCode());

        String elevationId = elevation(bUrl, "elevation6", token).jsonPath().getString("elevationId");
        zone("zone1", projectId, roomId, token);
        uploadImage(bUrl, "upload6", token);
        dimension(bUrl, "dimenssion1", elevationId, token);
        uploadImage(bUrl, "upload7", token);
        material(bUrl, "material1", elevationId, token);
        uploadImage(bUrl, "upload8", token);

        response = invokePutRequest(baseURl + "/api/v1.0/project/" + projectId + "/floors/" + floorId + "/rooms/" + roomId + "/roomImage/elevation/" + elevationId, filepath3 + "shutterMaterial.json", token);
        internal(bUrl, "internal1", elevationId, token);
        elevation(bUrl, "elevation7", token);
        zone("zone1", projectId, roomId, token);
        elevation(bUrl, "elevation8", token);
        zone("zone1", projectId, roomId, token);

        uploadImage(bUrl, "upload9", token);
        dimension(bUrl, "dimenssion2", elevationId, token);
        uploadImage(bUrl, "upload10", token);
        material(bUrl, "material2", elevationId, token);
        uploadImage(bUrl, "upload11", token);
        internal(bUrl, "internal2", elevationId, token);
        elevation(bUrl, "elevation9", token);
        uploadImage(bUrl, "upload12", token);
        uploadImage(bUrl, "upload13", token);

        response = invokePostRequestWithFile(bUrl + "/roomImage/roomTop", filepath3 + "roomtop.json", token);
        Assert.assertEquals(201, response.statusCode());

        uploadImage(bUrl, "upload14", token);
        response = invokePostRequestWithFile(bUrl + "/roomImage/roomTopMeasured", filepath3 + "roomtomsr.json", token);
        Assert.assertEquals(201, response.statusCode());
        Response response1 = invokePostRequest(baseURl+ "/api/v1/drawing/projects/" + projectId+"/rooms/"+roomId + "/generateAnnotation", token);
        System.out.println(response1.asPrettyString());
    }
}
