package app.yair.patches.runcam.location

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/*
 * The app is written in Flutter (Dart). Its Dart code can't read the Wi-Fi name or check permissions
 * by itself, so it asks small Java "plugins" bundled in the APK to do it. Those plugins are normal
 * Android code, which is what these fingerprints find and the patch changes.
 */

/**
 * permission_handler plugin: answers "is permission X granted?" for the Dart code.
 * The int parameter is the plugin's permission id: 3 = location, 4 = locationAlways, 5 = locationWhenInUse.
 */
object DeterminePermissionStatusFingerprint : Fingerprint(
    definingClass = "Lcom/baseflow/permissionhandler/PermissionManager;",
    name = "determinePermissionStatus",
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "I",
    parameters = listOf("I"),
)

/**
 * permission_handler plugin: answers "is the location toggle in quick settings on?".
 */
object PermissionHandlerLocationServiceFingerprint : Fingerprint(
    definingClass = "Lcom/baseflow/permissionhandler/ServiceManager;",
    name = "isLocationServiceEnabled",
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * geolocator plugin: the app calls Geolocator.isLocationServiceEnabled() before it lets you
 * connect to the camera, and shows a "turn on location" dialog when it returns false.
 */
object GeolocatorLocationServiceFingerprint : Fingerprint(
    definingClass = "Lcom/baseflow/geolocator/MethodCallHandlerImpl;",
    name = "onIsLocationServiceEnabled",
    returnType = "V",
    parameters = listOf("Lio/flutter/plugin/common/MethodChannel\$Result;"),
)

/**
 * network_info_plus plugin: returns the name (SSID) of the connected Wi-Fi network.
 * The app only enables the camera screens when this name contains "SC2S".
 */
object GetWifiNameFingerprint : Fingerprint(
    definingClass = "Ldev/fluttercommunity/plus/network_info/NetworkInfo;",
    name = "getWifiName",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

// region Helmetcam2 connection (Bluetooth, then joining the camera's Wi-Fi)

private const val WIFI_CONNECT = "Lcom/peakysoftware/plugin_wifi_connect/PluginWifiConnectPlugin;"
private const val BLUETOOTH = "Lcom/lib/flutter_blue_plus/FlutterBluePlusPlugin;"
private const val METHOD_CALL_PARAMETERS = "Lio/flutter/plugin/common/MethodCall;"
private const val RESULT = "Lio/flutter/plugin/common/MethodChannel\$Result;"

/** plugin_wifi_connect: every request from the app (join a Wi-Fi, leave it, get its name). */
object WifiConnectMethodCallFingerprint : Fingerprint(
    definingClass = WIFI_CONNECT,
    name = "onMethodCall",
    returnType = "V",
    parameters = listOf(METHOD_CALL_PARAMETERS, RESULT),
)

/** plugin_wifi_connect: name of the joined Wi-Fi, which Android hides without location. */
object WifiConnectGetSsidFingerprint : Fingerprint(
    definingClass = WIFI_CONNECT,
    name = "getSSID",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

/** plugin_wifi_connect: Android's answer to "join this Wi-Fi" (joined). */
object WifiJoinAvailableFingerprint : Fingerprint(
    definingClass = "Lcom/peakysoftware/plugin_wifi_connect/PluginWifiConnectPlugin\$connect\$1;",
    name = "onAvailable",
    returnType = "V",
    parameters = listOf("Landroid/net/Network;"),
)

/** plugin_wifi_connect: Android's answer to "join this Wi-Fi" (failed). */
object WifiJoinUnavailableFingerprint : Fingerprint(
    definingClass = "Lcom/peakysoftware/plugin_wifi_connect/PluginWifiConnectPlugin\$connect\$1;",
    name = "onUnavailable",
    returnType = "V",
    parameters = listOf(),
)

/** wifi_iot: list of nearby Wi-Fi networks. Needs location; the app doesn't need the list. */
object LoadWifiListFingerprint : Fingerprint(
    definingClass = "Lcom/alternadom/wifiiot/WifiIotPlugin;",
    name = "loadWifiList",
    returnType = "V",
    parameters = listOf(RESULT),
)

/** flutter_blue_plus: every Bluetooth request from the app. */
object BluetoothMethodCallFingerprint : Fingerprint(
    definingClass = BLUETOOTH,
    name = "onMethodCall",
    returnType = "V",
    parameters = listOf(METHOD_CALL_PARAMETERS, RESULT),
)

/** flutter_blue_plus: a device found by the Bluetooth search. */
object BluetoothScanResultFingerprint : Fingerprint(
    definingClass = "Lcom/lib/flutter_blue_plus/FlutterBluePlusPlugin\$4;",
    name = "onScanResult",
    returnType = "V",
    parameters = listOf("I", "Landroid/bluetooth/le/ScanResult;"),
)

/** flutter_blue_plus: data the camera sent. */
object BluetoothDataFingerprint : Fingerprint(
    definingClass = "Lcom/lib/flutter_blue_plus/FlutterBluePlusPlugin\$5;",
    name = "onCharacteristicReceived",
    returnType = "V",
    parameters = listOf(
        "Landroid/bluetooth/BluetoothGatt;",
        "Landroid/bluetooth/BluetoothGattCharacteristic;",
        "[B",
        "I",
    ),
)

/** flutter_blue_plus: the Bluetooth search failed. */
object BluetoothScanFailedFingerprint : Fingerprint(
    definingClass = "Lcom/lib/flutter_blue_plus/FlutterBluePlusPlugin\$4;",
    name = "onScanFailed",
    returnType = "V",
    parameters = listOf("I"),
)

/** flutter_blue_plus: asks Android for missing permissions. */
object BluetoothAskPermissionFingerprint : Fingerprint(
    definingClass = BLUETOOTH,
    name = "askPermission",
    returnType = "V",
    parameters = listOf("Ljava/util/List;", "L"),
)

/** flutter_blue_plus: Android's answer to the permission request. */
object BluetoothPermissionResultFingerprint : Fingerprint(
    definingClass = BLUETOOTH,
    name = "onRequestPermissionsResult",
    returnType = "Z",
    parameters = listOf("I", "[Ljava/lang/String;", "[I"),
)

// endregion
