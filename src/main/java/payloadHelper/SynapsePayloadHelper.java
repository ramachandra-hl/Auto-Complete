package payloadHelper;

import static utils.PropertiesReader.*;

import java.util.List;
import java.util.Map;

public class SynapsePayloadHelper {

    public  String getMaterialColorPayload(String materialType, String materialId) {
        return "{\"operationName\":\"getColourData\","
                + "\"variables\": {"
                + "\"materialType\": \"" + materialType + "\","
                + "\"cityId\": " + cityId + ","
                + "\"materialId\": \"" + materialId + "\","
                + "\"finishId\": \"\","
                + "\"orderProfileType\": \"" + orderProfileType + "\","
                + "\"priceVersion\": \"" + priceVersion + "\","
                + "\"paymentStage\": 0,"
                + "\"projectCreationDate\": " + "1733715255413"
                + "},"
                + "\"query\": \"query getColourData($materialId: String!, $materialType: String!, $category: String, $subCategory: String, $family: String, $cityId: Int!, $orderProfileType: OrderProfileType!, $priceVersion: Int, $finishId: String, $paymentStage: Int, $projectCreationDate: String) {"
                + "getColour(materialId: $materialId, cityId: $cityId, materialType: $materialType, category: $category, subCategory: $subCategory, family: $family, orderProfileType: $orderProfileType, priceVersion: $priceVersion, finishId: $finishId, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate) {"
                + "colourId colourName colourImage assetMaterialId __typename }}"
                + "\"}";
    }

    public  String getInternalsQueryPayload(String moduleId, String dimension, String applicableSection, String categoryId, String subcategoryId) {
        return  "{\"operationName\":\"getInternalsQuery\","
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

    public  String getAllShuttersPayload(String categoryId, String subCategoryId, String moduleId) {
        return "{\"operationName\":\"getWardrobeMaterials\","
                + "\"variables\":{\"cityId\":"+cityId+","
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"moduleId\":" + moduleId + ","
                + "\"finishId\":\"\","
                + "\"xpDoowupInHL\":true,"
                + "\"orderProfileType\":\"" + orderProfileType + "\","
                + "\"priceVersion\":" + priceVersion
                + "},"
                + "\"query\":\"query getWardrobeMaterials($categoryId: Int!, $subCategoryId: Int!, $moduleId: Int!, $cityId: Int!, $finishId: String, $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!) {\\n  getWardrobeMaterial(categoryId: $categoryId, subCategoryId: $subCategoryId, moduleId: $moduleId, cityId: $cityId, finishId: $finishId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion) {\\n    woodenMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    frameMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    multiPartShutterMaterials {\\n      shutterFinishCode\\n      shutterFinishName\\n      shutterCoreName\\n      shutterCoreCode\\n      minWidth\\n      maxWidth\\n      minHeight\\n      maxHeight\\n      __typename\\n    }\\n    glassMaterials {\\n      type\\n      materialId\\n      isMirror\\n      __typename\\n    }\\n    __typename\\n  }\\n}\\n\"}";

    }

    public  String getZoneDataPayload(String roomType, String zoneId, String categoryId, String subCategoryId, Map<String, List<String>> params) {
        // Constructing the moduleIds payload dynamically using the passed parameters
        List<String> moduleIds = params.get("moduleIds");
        List<String> dimensions = params.get("dimensions");

        StringBuilder moduleIdsPayload = new StringBuilder("[");
        for (int i = 0; i < moduleIds.size(); i++) {
            if (i > 0) {
                moduleIdsPayload.append(", "); // Add a comma between items
            }
            moduleIdsPayload.append("{\"moduleId\":\"").append(moduleIds.get(i)).append("\",\"dimension\":\"").append(dimensions.get(i)).append("\",\"selectedShutterDesign\":\"\"}");
        }
        moduleIdsPayload.append("]");
        // Constructing the final payload dynamically
        return  "{\"query\":\"query getZoneDataQuery($roomType: String!, $zoneId: String!, $categoryId: String!, $subCategoryId: String!, $completeData: Boolean!, $cityId: Int!, $profileType: ProfileType!, $moduleIds: [ModuleWithDimension], $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!, $paymentStage: Int, $projectCreationDate: String, $isElemental: Boolean) {\\n  getZoneData(roomType: $roomType, zoneId: $zoneId, subCategoryId: $subCategoryId, categoryId: $categoryId, completeData: $completeData, moduleIds: $moduleIds, profileType: $profileType, cityId: $cityId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate, isElemental: $isElemental) {\\n    name\\n    imageUrl\\n    editable\\n    zoneId\\n    categoryId\\n    counterType\\n    graphqlModules {\\n      hingeMotion\\n      tcMotion\\n      hasCounterTop\\n      allowNSWidth\\n      allowNSDepth\\n      allowNSHeight\\n      nsWidthStep\\n      nsDepthStep\\n      nsHeightStep\\n      maxDepth\\n      maxHeight\\n      maxWidth\\n      minDepth\\n      minHeight\\n      minWidth\\n      hasMirror\\n      hasSkirting\\n      shutterOnly\\n      cabinetOnly\\n      nucleusModuleId\\n      wardrobeType\\n      assetModuleId\\n      applicableSections\\n      modelId\\n      moduleImage\\n      moduleName\\n      moduleDimension {\\n        dimensionId\\n        dimensionName\\n        width\\n        depth\\n        height\\n        __typename\\n      }\\n      partType\\n      accessoryCapMin\\n      accessoryCapMax\\n      cabinetAccesoryCap\\n      cabinetAccessories {\\n        minQty\\n        maxQty\\n        addOns {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        code\\n        cutleries {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        isEnabled\\n        name\\n        price\\n        imageUrl\\n        htcMotion\\n        htcMake\\n        __typename\\n      }\\n      shuttersWithAccessories {\\n        shutterId\\n        jaali\\n        shutterType\\n        name\\n        hasGlass\\n        hasAluminium\\n        allowMirror\\n        handlePositions {\\n          positionId\\n          desc\\n          location\\n          xOffset\\n          yOffset\\n          zOffset\\n          rotationFromXY\\n          rotationInXY\\n          forBase\\n          forWall\\n          forTall\\n          __typename\\n        }\\n        accessories {\\n          minQty\\n          maxQty\\n          addOns {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          code\\n          cutleries {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          isEnabled\\n          name\\n          price\\n          imageUrl\\n          htcMotion\\n          htcMake\\n          __typename\\n        }\\n        familyNotApplicable\\n        shutterHeight\\n        shutterWidth\\n        widthFormula\\n        heightFormula\\n        allowTopExt\\n        maxTopExt\\n        allowSideExt\\n        maxSideExt\\n        allow2SideExt\\n        __typename\\n      }\\n      graphqlShutters {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        shutterCategory\\n        orderProfileTypes\\n        __typename\\n      }\\n      graphqlCarcasses {\\n        carcassCode\\n        carcassName\\n        __typename\\n      }\\n      graphqlGlassPanels {\\n        isGlass\\n        epId\\n        panelGroup\\n        panelName\\n        __typename\\n      }\\n      graphqlExposedPanels {\\n        epId\\n        panelName\\n        panelType\\n        meshId\\n        isSkirting\\n        useShutterFinish\\n        hasMirror\\n        allowExposed\\n        panelGroup\\n        __typename\\n      }\\n      jaaliTypes {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        __typename\\n      }\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    group25Materials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupOSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupBSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    __typename\\n  }\\n}\","
                + "\"variables\":{"
                + "\"cityId\":"+cityId+","
                + "\"roomType\":\"" + roomType + "\","
                + "\"zoneId\":\"" + zoneId + "\","
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"moduleIds\":" + moduleIdsPayload + ","
                + "\"completeData\":true,"
                + "\"profileType\":\"REGULAR\","
                + "\"xpDoowupInHL\":true,"
                + "\"orderProfileType\":\""+orderProfileType+"\","
                + "\"priceVersion\":\""+priceVersion+"\","
                + "\"paymentStage\":0,"
                + "\"projectCreationDate\":\"1733807311996\","
                + "\"isElemental\":false"
                + "}}";
    }


    public  String getZoneDataPayload(String roomType, String zoneId, String categoryId, String subCategoryId, String dimension, String moduleId) {
        // Constructing the moduleIds payload dynamically using the passed parameters
        String moduleIdsPayload = "[{\"moduleId\":\"" + moduleId + "\",\"dimension\":\"" + dimension + "\",\"selectedShutterDesign\":\"\"}]";

        // Constructing the final payload dynamically
        return "{\"query\":\"query getZoneDataQuery($roomType: String!, $zoneId: String!, $categoryId: String!, $subCategoryId: String!, $completeData: Boolean!, $cityId: Int!, $profileType: ProfileType!, $moduleIds: [ModuleWithDimension], $xpDoowupInHL: Boolean!, $orderProfileType: OrderProfileType!, $priceVersion: Int!, $paymentStage: Int, $projectCreationDate: String, $isElemental: Boolean) {\\n  getZoneData(roomType: $roomType, zoneId: $zoneId, subCategoryId: $subCategoryId, categoryId: $categoryId, completeData: $completeData, moduleIds: $moduleIds, profileType: $profileType, cityId: $cityId, xpDoowupInHL: $xpDoowupInHL, orderProfileType: $orderProfileType, priceVersion: $priceVersion, paymentStage: $paymentStage, projectCreationDate: $projectCreationDate, isElemental: $isElemental) {\\n    name\\n    imageUrl\\n    editable\\n    zoneId\\n    categoryId\\n    counterType\\n    graphqlModules {\\n      hingeMotion\\n      tcMotion\\n      hasCounterTop\\n      allowNSWidth\\n      allowNSDepth\\n      allowNSHeight\\n      nsWidthStep\\n      nsDepthStep\\n      nsHeightStep\\n      maxDepth\\n      maxHeight\\n      maxWidth\\n      minDepth\\n      minHeight\\n      minWidth\\n      hasMirror\\n      hasSkirting\\n      shutterOnly\\n      cabinetOnly\\n      nucleusModuleId\\n      wardrobeType\\n      assetModuleId\\n      applicableSections\\n      modelId\\n      moduleImage\\n      moduleName\\n      moduleDimension {\\n        dimensionId\\n        dimensionName\\n        width\\n        depth\\n        height\\n        __typename\\n      }\\n      partType\\n      accessoryCapMin\\n      accessoryCapMax\\n      cabinetAccesoryCap\\n      cabinetAccessories {\\n        minQty\\n        maxQty\\n        addOns {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        code\\n        cutleries {\\n          code\\n          isEnabled\\n          name\\n          price\\n          __typename\\n        }\\n        isEnabled\\n        name\\n        price\\n        imageUrl\\n        htcMotion\\n        htcMake\\n        __typename\\n      }\\n      shuttersWithAccessories {\\n        shutterId\\n        jaali\\n        shutterType\\n        name\\n        hasGlass\\n        hasAluminium\\n        allowMirror\\n        handlePositions {\\n          positionId\\n          desc\\n          location\\n          xOffset\\n          yOffset\\n          zOffset\\n          rotationFromXY\\n          rotationInXY\\n          forBase\\n          forWall\\n          forTall\\n          __typename\\n        }\\n        accessories {\\n          minQty\\n          maxQty\\n          addOns {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          code\\n          cutleries {\\n            code\\n            isEnabled\\n            name\\n            price\\n            imageUrl\\n            __typename\\n          }\\n          isEnabled\\n          name\\n          price\\n          imageUrl\\n          htcMotion\\n          htcMake\\n          __typename\\n        }\\n        familyNotApplicable\\n        shutterHeight\\n        shutterWidth\\n        widthFormula\\n        heightFormula\\n        allowTopExt\\n        maxTopExt\\n        allowSideExt\\n        maxSideExt\\n        allow2SideExt\\n        __typename\\n      }\\n      graphqlShutters {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        shutterCategory\\n        orderProfileTypes\\n        __typename\\n      }\\n      graphqlCarcasses {\\n        carcassCode\\n        carcassName\\n        __typename\\n      }\\n      graphqlGlassPanels {\\n        isGlass\\n        epId\\n        panelGroup\\n        panelName\\n        __typename\\n      }\\n      graphqlExposedPanels {\\n        epId\\n        panelName\\n        panelType\\n        meshId\\n        isSkirting\\n        useShutterFinish\\n        hasMirror\\n        allowExposed\\n        panelGroup\\n        __typename\\n      }\\n      jaaliTypes {\\n        shutterCoreCode\\n        shutterCoreName\\n        shutterFinishCode\\n        shutterFinishName\\n        __typename\\n      }\\n      __typename\\n    }\\n    visibleSideMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    group25Materials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupOSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    groupBSLMaterials {\\n      shutterCoreCode\\n      shutterCoreName\\n      shutterFinishCode\\n      shutterFinishName\\n      orderProfileTypes\\n      __typename\\n    }\\n    __typename\\n  }\\n}\","
                + "\"variables\":{"
                + "\"cityId\":" + cityId + ","
                + "\"roomType\":\"" + roomType + "\","
                + "\"zoneId\":\"" + zoneId + "\","
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"moduleIds\":" + moduleIdsPayload + ","
                + "\"completeData\":true,"
                + "\"profileType\":\"REGULAR\","
                + "\"xpDoowupInHL\":true,"
                + "\"orderProfileType\":\"" + orderProfileType + "\","
                + "\"priceVersion\":\"" + priceVersion + "\","
                + "\"paymentStage\":0,"
                + "\"projectCreationDate\":\"1733807311996\","
                + "\"isElemental\":false"
                + "}}";
    }

    public String MultiPartShutterPayload(String moduleId,String dimension, String categoryId,String subCategoryId){
        return  "{\"operationName\":\"getMultiPartShutter\","
                + "\"variables\":{\"moduleId\":\"" + moduleId + "\","
                + "\"applicableSection\":\"\","
                + "\"dimension\":\"" + dimension + "\","
                + "\"cityId\":\"" + cityId + "\","
                + "\"categoryId\":\"" + categoryId + "\","
                + "\"subCategoryId\":\"" + subCategoryId + "\"},"
                + "\"query\":\"query getMultiPartShutter($moduleId: Int!, $applicableSection: String!, $dimension: String, $cityId: Int!, $categoryId: Int, $subCategoryId: Int) {\\n  getMultiPartShutter(moduleId: $moduleId, applicableSection: $applicableSection, dimension: $dimension, cityId: $cityId, categoryId: $categoryId, subCategoryId: $subCategoryId) {\\n    shutterId\\n    name\\n    description\\n    modelId\\n    imageUrl\\n    category\\n    __typename\\n  }\\n}\\n\"}";

    }

    public String woodenSkirtingApplicablePayload(String categoryId, String subCategoryId, String zoneId, String moduleWidth, String skirtingModuleId, String moduleId){
       return "{"
                + "\"categoryId\":" + categoryId + ","
                + "\"subCategoryId\":" + subCategoryId + ","
                + "\"zoneCode\":\"" + zoneId + "\","
                + "\"modulesWithWidth\":[{\"moduleId\":\"" + moduleId + "\",\"width\":\"" + moduleWidth + "\"}],"
                + "\"skirtingModuleId\":\"" + skirtingModuleId + "\""
                + "}";
    }

    public String getZoneCatalogPayload(String roomType, String elementalType) {
        return "{"
                + "\"query\": \"query getZoneCatalog($roomType: String!, $profile: OrderProfileType!, $elementalType: String, $cityId: Int!) {"
                + " getZoneCatalog(roomType: $roomType, profile: $profile, elementalType: $elementalType, cityId: $cityId) {"
                + " categoryId categoryName subCategoryList { subCategoryId subCategoryName zoneTypes { zoneTypeId zoneTypeName __typename } __typename } __typename } }\","
                + "\"variables\": {"
                + "\"roomType\": \"" + roomType + "\","
                + "\"profile\": \"" + orderProfileType + "\","
                + "\"elementalType\": \"" + elementalType + "\","
                + "\"cityId\": " + cityId
                + "}"
                + "}";
    }}
