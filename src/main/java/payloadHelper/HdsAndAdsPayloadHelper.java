package payloadHelper;

import utils.UpdateJsons;

import java.util.HashMap;
import java.util.Map;


public class HdsAndAdsPayloadHelper {
    UpdateJsons updateJsons = new UpdateJsons();
    Map<String, Object> updateData = new HashMap<>();
    Map<String, Object> variables = new HashMap<>();
    String filePath;

    public String servicePayload(
            Map<String, Object> quoteData,
            String projectId,
            String floorId,
            String roomId
    ) {
        // Build hdsServiceData
        Map<String, Object> hdsServiceData = new HashMap<>();
        hdsServiceData.put("objectId", null);
        hdsServiceData.put("projectId", projectId);
        hdsServiceData.put("floorId", floorId);
        hdsServiceData.put("roomId", roomId);
        hdsServiceData.put("unitEntryId", "");
        hdsServiceData.put("wallId", "");
        hdsServiceData.put("visualEntity", new HashMap<>());
        hdsServiceData.put("hasScVisuals", false);
        hdsServiceData.put("visibility", false);
        hdsServiceData.put("serviceType", "BESPOKE");

        Map<String, Object> payload = new HashMap<>();
        String quoteKey = quoteData.getOrDefault("categoryId", "").toString().contains("COUNTER_TOP")
                ? "countertopQuoteData"
                : "remainingServicesQuoteData";

        payload.put(quoteKey, quoteData);
        payload.put("hdsServiceData", hdsServiceData);
        filePath = "payloads/HDS&ADS/Service.json";
        return updateJsons.updatePayloadFromMap(filePath, updateData);
    }
}
