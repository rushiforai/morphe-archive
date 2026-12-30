package com.nth.patches.daytracker.premium

import app.morphe.patcher.Fingerprint

/**
 * Matches [com.bitsens.daytracker.App.onCreate] method to seed HomeWidgetPreferences on app launch.
 */
internal object DaytrackerAppOnCreateFingerprint : Fingerprint(
    name = "onCreate",
    returnType = "V",
    parameters = emptyList(),
    custom = { _, classDef ->
        classDef.type == "Lcom/bitsens/daytracker/App;"
    }
)

/**
 * Matches Flutter InAppPurchase plugin's purchase query callback method.
 * This method constructs JSON objects for available purchases and sends them to Flutter over MethodChannel.
 */
internal object DaytrackerFlutterInappPurchaseFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("productId", "transactionId", "purchaseStateAndroid"),
    isStatic = true,
    custom = { method, classDef ->
        classDef.type.contains("AndroidInappPurchasePlugin") &&
            method.parameterTypes.size == 6 &&
            method.parameterTypes[0] == "Ljava/lang/String;" &&
            method.parameterTypes[1] == "Lorg/json/JSONArray;" &&
            method.parameterTypes[2].endsWith("MethodResultWrapper;")
    }
)

/**
 * Matches [WidgetUtilsKt.updateSingleWidget] which checks SharedPreferences key "isPayed" for single widgets.
 */
internal object DaytrackerWidgetUpdateSingleFingerprint : Fingerprint(
    name = "updateSingleWidget",
    returnType = "V",
    strings = listOf("isPayed"),
    isStatic = true
)

/**
 * Matches [WidgetUtilsKt.updateCollectionWidget] which checks SharedPreferences key "isPayed" for collection widgets.
 */
internal object DaytrackerWidgetUpdateCollectionFingerprint : Fingerprint(
    name = "updateCollectionWidget",
    returnType = "V",
    strings = listOf("isPayed"),
    isStatic = true
)
