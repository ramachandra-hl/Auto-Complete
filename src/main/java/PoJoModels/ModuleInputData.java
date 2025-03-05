package PoJoModels;

import java.util.*;

public class ModuleInputData {
    private String roomType;
    private String roomName;
    private String moduleId;
    private String moduleName;
    private String width;
    private String depth;
    private String height;
    private String carcassCode;
    private String carcassName;
    private String carcassColour;
    private String shutterCategory;
    private String internalWidth;
    private String internalDepth;
    private String internalHeight;
    private String internalId;
    private String section;
    private String accessoryCode;
    private String wardrobeInternalId;
    private String skirtingType;
    private String skirtingHeight;
    private String skirtingModuleId;
    private List<Map<String, String>> shutterDetailsList;
    private String fillerId;

    // Utility method to safely retrieve values
    private static String getValue(Map<String, String> map, String key) {
        return map.containsKey(key) && !map.get(key).isEmpty() ? map.get(key) : null;
    }

    // Constructor
    public ModuleInputData(Map<String, String> roomDetails) {
        this.roomType = getValue(roomDetails, "Room Type");
        this.roomName = getValue(roomDetails, "Room Name");
        this.moduleId = getValue(roomDetails, "ModuleId");
        this.moduleName = getValue(roomDetails, "Modulename");
        this.width = getValue(roomDetails, "width");
        this.depth = getValue(roomDetails, "depth");
        this.height = getValue(roomDetails, "height");
        this.carcassCode = getValue(roomDetails, "CarcassCode");
        this.carcassName = getValue(roomDetails, "CarcassName");
        this.carcassColour = getValue(roomDetails, "CarcassColourCode");
        this.shutterCategory = getValue(roomDetails, "ShutterCategory");
        this.internalWidth = getValue(roomDetails, "internalWidth");
        this.internalDepth = getValue(roomDetails, "internalDepth");
        this.internalHeight = getValue(roomDetails, "internalHeight");
        this.internalId = getValue(roomDetails, "internalId");
        this.section = getValue(roomDetails, "section");
        this.accessoryCode = getValue(roomDetails, "accessoryCode");
        this.wardrobeInternalId = getValue(roomDetails, "wardrobeInternalId");
        this.skirtingType = getValue(roomDetails, "skirtingType");
        this.skirtingHeight = getValue(roomDetails, "skirtingHeight");
        this.skirtingModuleId = getValue(roomDetails, "skirtingModuleId");
        this.fillerId=getValue(roomDetails, "fillerId");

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
        public String getRoomType() { return roomType; }
        public String getRoomName() { return roomName; }
        public String getModuleId() { return moduleId; }
        public String getModuleName() { return moduleName; }
        public String getWidth() { return width; }
        public String getDepth() { return depth; }
        public String getHeight() { return height; }
        public String getCarcassCode() { return carcassCode; }
        public String getCarcassName() { return carcassName; }
        public String getCarcassColour() { return carcassColour; }
        public String getShutterCategory() { return shutterCategory; }
        public String getInternalWidth() { return internalWidth; }
        public String getInternalDepth() { return internalDepth; }
        public String getInternalHeight() { return internalHeight; }
        public String getInternalId() { return internalId; }
        public String getSection() { return section; }
        public String getAccessoryCode() { return accessoryCode; }
        public String getWardrobeInternalId() { return wardrobeInternalId; }
        public String getSkirtingType() { return skirtingType; }
        public String getSkirtingHeight() { return skirtingHeight; }
        public String getSkirtingModuleId() { return skirtingModuleId; }
        public List<Map<String, String>> getShutterDetailsList() { return shutterDetailsList; }
        public String getFillerId(){ return fillerId;}
}

