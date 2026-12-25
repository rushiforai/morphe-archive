package app.morphe.patches.torquelite.misc.compatibility

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.torque.shared.CallRewrite
import app.morphe.patches.torque.shared.rewriteCalls
import app.morphe.patches.torquelite.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torquelite.misc.extension.torqueLiteExtensionPatch
import app.morphe.patches.torquelite.shared.Constants.COMPATIBILITY_TORQUE_LITE
import app.morphe.util.setExtensionIsPatchIncluded
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.logging.Logger

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/TargetSdkPatch;"

/** The latest Android version. Google Play Protect warns about apps that target older ones. */
private const val TARGET_SDK = 37
private const val TARGET_ANDROID = 17

/** Permissions that the latest Android versions split off, or added. */
private val ADDED_PERMISSIONS = listOf(
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.BLUETOOTH_CONNECT",
    "android.permission.BLUETOOTH_SCAN",
    // Wi-Fi OBD adapters are on the local network.
    "android.permission.ACCESS_LOCAL_NETWORK",
    // Keeps the .torque folder on shared storage.
    "android.permission.MANAGE_EXTERNAL_STORAGE",
)

/** Replaced by BLUETOOTH_CONNECT and BLUETOOTH_SCAN in Android 12. */
private val LEGACY_BLUETOOTH_PERMISSIONS = listOf(
    "android.permission.BLUETOOTH",
    "android.permission.BLUETOOTH_ADMIN",
)

/**
 * Attributes newer than Android 5, which the app was built with. The patcher only knows the
 * attributes of that version by name, so these are written by resource id.
 */
private const val ATTR_REQUEST_LEGACY_EXTERNAL_STORAGE = "android:r0x01010603"
private const val ATTR_ENABLE_ON_BACK_INVOKED_CALLBACK = "android:r0x0101066c"
private const val ATTR_USES_PERMISSION_FLAGS = "android:r0x01010644"
private const val ATTR_USES_CLEARTEXT_TRAFFIC = "android:r0x010104ec"

// PackageInfo.REQUESTED_PERMISSION_NEVER_FOR_LOCATION
private const val NEVER_FOR_LOCATION = 0x10000

private fun hex(value: Int) = "0x%08x".format(value)

private val Document.application get() = getElementsByTagName("application").item(0) as Element

private fun Document.component(tag: String, name: String): Element {
    val components = getElementsByTagName(tag)
    for (i in 0 until components.length) {
        val component = components.item(i) as Element
        if (component.getAttribute("android:name") == name) return component
    }
    throw IllegalStateException("No $tag $name in the manifest")
}

private val targetSdkResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            (document.getElementsByTagName("uses-sdk").item(0) as Element)
                .setAttribute("android:targetSdkVersion", "$TARGET_SDK")

            val permissions = document.getElementsByTagName("uses-permission")
            val declared = (0 until permissions.length).map { permissions.item(it) as Element }
            declared.filter { it.getAttribute("android:name") in LEGACY_BLUETOOTH_PERMISSIONS }
                .forEach { it.setAttribute("android:maxSdkVersion", "30") }
            ADDED_PERMISSIONS.filter { name -> declared.none { it.getAttribute("android:name") == name } }
                .forEach { name ->
                    manifest.appendChild(document.createElement("uses-permission").apply {
                        setAttribute("android:name", name)
                        // Bluetooth LE adapters are found by scanning, which otherwise needs precise
                        // location granted and Location turned on, or the scan finds nothing.
                        if (name == "android.permission.BLUETOOTH_SCAN") {
                            setAttribute(ATTR_USES_PERMISSION_FLAGS, hex(NEVER_FOR_LOCATION))
                        }
                    })
                }

            document.application.apply {
                // Ads and the app's own requests to servers without HTTPS.
                setAttribute(ATTR_USES_CLEARTEXT_TRAFFIC, "true")
                setAttribute(ATTR_REQUEST_LEGACY_EXTERNAL_STORAGE, "true")
                // Keeps the back button working the way the app's screens handle it.
                setAttribute(ATTR_ENABLE_ON_BACK_INVOKED_CALLBACK, "false")
                // The app and its ad library use the Apache HTTP client, which is no longer part of Android.
                appendChild(document.createElement("uses-library").apply {
                    setAttribute("android:name", "org.apache.http.legacy")
                    setAttribute("android:required", "false")
                })
            }

            // Components with intent filters must say whether other apps can open them.
            document.component("activity", ".Torque").setAttribute("android:exported", "true")
        }
    }
}

@Suppress("unused")
val targetSdkPatch = bytecodePatch(
    name = "Bump target SDK to $TARGET_SDK (Android $TARGET_ANDROID)",
    description = "Edge to edge & taller screen support, reworked permissions (makes Google Play Protect happy). " +
            "Asks for permissions as required by newer SDK (full file access, nearby devices).",
) {
    compatibleWith(COMPATIBILITY_TORQUE_LITE)

    dependsOn(modernAndroidPatch, targetSdkResourcePatch, torqueLiteExtensionPatch, liteSafeAreaPatch)

    execute {
        val calls = listOf(
            // Services can no longer be started in the background. Only the app's libraries start them.
            CallRewrite(
                null, "startService", "Landroid/content/Intent;", "Landroid/content/ComponentName;",
                "$EXTENSION_CLASS->startService(Landroid/content/Context;Landroid/content/Intent;)" +
                        "Landroid/content/ComponentName;",
            ),
            // Notifications need a channel.
            CallRewrite(
                "Landroid/app/NotificationManager;", "notify", "ILandroid/app/Notification;", "V",
                "$EXTENSION_CLASS->notify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
                minimumCalls = 2,
            ),
            // PendingIntents must say whether they can be changed.
            *listOf("getActivity" to 2, "getService" to 1, "getBroadcast" to 1).map { (name, minimum) ->
                CallRewrite(
                    "Landroid/app/PendingIntent;", name, "Landroid/content/Context;ILandroid/content/Intent;I",
                    "Landroid/app/PendingIntent;",
                    "$EXTENSION_CLASS->$name(Landroid/content/Context;ILandroid/content/Intent;I)" +
                            "Landroid/app/PendingIntent;",
                    minimumCalls = minimum, isStatic = true,
                )
            }.toTypedArray(),
            // Receivers must say whether other apps can send to them.
            CallRewrite(
                null, "registerReceiver", "Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;",
                "Landroid/content/Intent;",
                "$EXTENSION_CLASS->registerReceiver(Landroid/content/Context;Landroid/content/BroadcastReceiver;" +
                        "Landroid/content/IntentFilter;)Landroid/content/Intent;",
                minimumCalls = 5,
            ),
            // The IMEI can no longer be read.
            CallRewrite(
                "Landroid/telephony/TelephonyManager;", "getDeviceId", "", "Ljava/lang/String;",
                "$EXTENSION_CLASS->getDeviceId(Landroid/telephony/TelephonyManager;)Ljava/lang/String;",
            ),
            // Apps can no longer turn Bluetooth on or off.
            CallRewrite(
                "Landroid/bluetooth/BluetoothAdapter;", "enable", "", "Z",
                "$EXTENSION_CLASS->enableBluetooth(Landroid/bluetooth/BluetoothAdapter;)Z",
                minimumCalls = 3,
            ),
            CallRewrite(
                "Landroid/bluetooth/BluetoothAdapter;", "disable", "", "Z",
                "$EXTENSION_CLASS->disableBluetooth(Landroid/bluetooth/BluetoothAdapter;)Z",
                minimumCalls = 3,
            ),
        )
        // Bluetooth calls that need permissions the user may not have granted yet.
        val adapter = "Landroid/bluetooth/BluetoothAdapter;"
        val device = "Landroid/bluetooth/BluetoothDevice;"
        val socket = "Landroid/bluetooth/BluetoothSocket;"
        val scanner = "Landroid/bluetooth/le/BluetoothLeScanner;"
        val bluetoothCalls = listOf(
            // class, method, parameters, return type, extension method
            listOf(adapter, "getBondedDevices", "", "Ljava/util/Set;", "getBondedDevices"),
            listOf(adapter, "getAddress", "", "Ljava/lang/String;", "getAdapterAddress"),
            listOf(adapter, "isDiscovering", "", "Z", "isDiscovering"),
            listOf(adapter, "cancelDiscovery", "", "Z", "cancelDiscovery"),
            listOf(adapter, "startLeScan", "Landroid/bluetooth/BluetoothAdapter\$LeScanCallback;", "Z", "startLeScan"),
            listOf(adapter, "stopLeScan", "Landroid/bluetooth/BluetoothAdapter\$LeScanCallback;", "V", "stopLeScan"),
            listOf(scanner, "startScan", "Landroid/bluetooth/le/ScanCallback;", "V", "startScan"),
            listOf(scanner, "stopScan", "Landroid/bluetooth/le/ScanCallback;", "V", "stopScan"),
            listOf(device, "getName", "", "Ljava/lang/String;", "getName"),
            listOf(
                device, "createRfcommSocketToServiceRecord", "Ljava/util/UUID;", socket,
                "createRfcommSocketToServiceRecord"
            ),
            listOf(
                device, "createInsecureRfcommSocketToServiceRecord", "Ljava/util/UUID;", socket,
                "createInsecureRfcommSocketToServiceRecord"
            ),
            listOf(socket, "connect", "", "V", "connect"),
            listOf(
                device, "connectGatt", "Landroid/content/Context;ZLandroid/bluetooth/BluetoothGattCallback;",
                "Landroid/bluetooth/BluetoothGatt;", "connectGatt"
            ),
        ).map { (owner, name, parameters, returnType, replacement) ->
            CallRewrite(
                owner, name, parameters, returnType,
                "$EXTENSION_CLASS->$replacement($owner$parameters)$returnType",
            )
        }

        val replaced = rewriteCalls(calls + bluetoothCalls)

        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        Logger.getLogger(this::class.java.name).info(
            "Calls replaced: " + replaced.entries.joinToString { "${it.key.name}=${it.value}" }
        )
    }
}
