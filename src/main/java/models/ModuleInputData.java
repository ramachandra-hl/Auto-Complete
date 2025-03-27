package models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ModuleInputData {
    private final String roomType;
    private final String roomName;
    private final String moduleId;
    private final String moduleName;
    private final String width;
    private final String depth;
    private final String height;
    private final String carcassCode;
    private final String carcassColour;
    private final String shutterCategory;
    private final String internalWidth;
    private final String internalDepth;
    private final String internalHeight;
    private final String internalId;
    private final String section;
    private final String accessoryCode;
    private final String skirtingType;
    private final String skirtingModuleId;
    private final List<Map<String, String>> shutterDetailsList;
    private final String fillerId;

    // Utility method to safely retrieve values
    private static String getValue(Map<String, String> map, String key) {
        return map.containsKey(key) && !map.get(key).isEmpty() ? map.get(key) : null;
    }

    public ModuleInputData(Map<String, String> roomDetails) {
        this.roomType = getValue(roomDetails, "Room Type");
        this.roomName = getValue(roomDetails, "Room Name");
        this.moduleId = getValue(roomDetails, "ModuleId");
        this.moduleName = getValue(roomDetails, "Modulename");
        this.width = getValue(roomDetails, "width");
        this.depth = getValue(roomDetails, "depth");
        this.height = getValue(roomDetails, "height");
        this.carcassCode = getValue(roomDetails, "CarcassCode");
        this.carcassColour = getValue(roomDetails, "CarcassColourCode");
        this.shutterCategory = getValue(roomDetails, "ShutterCategory");
        this.internalWidth = getValue(roomDetails, "internalWidth");
        this.internalDepth = getValue(roomDetails, "internalDepth");
        this.internalHeight = getValue(roomDetails, "internalHeight");
        this.internalId = getValue(roomDetails, "internalId");
        this.section = getValue(roomDetails, "section");
        this.accessoryCode = getValue(roomDetails, "accessoryCode");
        this.skirtingType = getValue(roomDetails, "skirtingType");
        this.skirtingModuleId = getValue(roomDetails, "skirtingModuleId");
        this.fillerId = getValue(roomDetails, "fillerId");

        // Extract shutter details dynamically
        this.shutterDetailsList = new ArrayList<>();
        for (int i = 0; i < 2; i++) {
            String suffix = (i == 0) ? "" : "1";
            if (roomDetails.containsKey("ShutterCoreCode" + suffix)) {
                Map<String, String> shutter = new HashMap<>();
                shutter.put("ShutterFinishCode", getValue(roomDetails, "ShutterFinishCode" + suffix));
                shutter.put("ShutterCoreCode", getValue(roomDetails, "ShutterCoreCode" + suffix));
                shutter.put("ShutterColourCode", getValue(roomDetails, "ShutterColourCode" + suffix));
                shutter.put("ShutterSide", getValue(roomDetails, "ShutterSide" + suffix));
                shutter.put("ShutterCategory", getValue(roomDetails, "ShutterCategory" + suffix));
                this.shutterDetailsList.add(shutter);
            }
        }
    }


    // Getters
    public String getRoomType() {
        return roomType;
    }

    public String getRoomName() {
        return roomName;
    }

    public String getModuleId() {
        return moduleId;
    }

    public String getModuleName() {
        return moduleName;
    }

    public String getWidth() {
        return width;
    }

    public String getDepth() {
        return depth;
    }

    public String getHeight() {
        return height;
    }

    public String getCarcassCode() {
        return carcassCode;
    }

    public String getCarcassColour() {
        return carcassColour;
    }

    public String getShutterCategory() {
        return shutterCategory;
    }

    public String getInternalWidth() {
        return internalWidth;
    }

    public String getInternalDepth() {
        return internalDepth;
    }

    public String getInternalHeight() {
        return internalHeight;
    }

    public String getInternalId() {
        return internalId;
    }

    public String getSection() {
        return section;
    }

    public String getAccessoryCode() {
        return accessoryCode;
    }

    public String getSkirtingType() {
        return skirtingType;
    }

    public String getSkirtingModuleId() {
        return skirtingModuleId;
    }

    public List<Map<String, String>> getShutterDetailsList() {
        return shutterDetailsList;
    }

    public String getFillerId() {
        return fillerId;
    }
}

