package app.yair.patches.runcam.google

import app.morphe.patcher.Fingerprint

/**
 * Flutter's list of the Java plugins to start. It starts the "location" plugin, which is built on
 * Google Play Services but never used by the app.
 */
object RegisterPluginsFingerprint : Fingerprint(
    definingClass = "Lio/flutter/plugins/GeneratedPluginRegistrant;",
    name = "registerWith",
    returnType = "V",
    parameters = listOf("Lio/flutter/embedding/engine/FlutterEngine;"),
)

/**
 * geolocator plugin: picks Google's location service when Google Play Services is installed,
 * otherwise Android's own LocationManager.
 */
object CreateLocationClientFingerprint : Fingerprint(
    definingClass = "Lcom/baseflow/geolocator/location/GeolocationManager;",
    name = "createLocationClient",
    returnType = "Lcom/baseflow/geolocator/location/LocationClient;",
    parameters = listOf(
        "Landroid/content/Context;",
        "Z",
        "Lcom/baseflow/geolocator/location/LocationOptions;",
    ),
)
