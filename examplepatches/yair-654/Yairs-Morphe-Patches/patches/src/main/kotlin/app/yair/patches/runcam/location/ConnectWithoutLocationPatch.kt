package app.yair.patches.runcam.location

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.returnEarly
import app.morphe.patcher.util.smali.ExternalLabel
import app.yair.patches.runcam.shared.EXTENSION
import app.yair.patches.runcam.shared.sharedExtensionPatch
import app.yair.patches.runcam.shared.Constants.COMPATIBILITY_RUNCAM
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private val LOCATION_PERMISSIONS = setOf(
    "android.permission.ACCESS_FINE_LOCATION",
    "android.permission.ACCESS_COARSE_LOCATION",
    "android.permission.ACCESS_BACKGROUND_LOCATION",
)

private val LOCATION_SERVICES = setOf(
    "com.lyokone.location.FlutterLocationService",
    "com.baseflow.geolocator.GeolocatorLocationService",
)

@Suppress("unused")
val connectWithoutLocationPatch = patch(
    name = "Connect without location",
    description = "Removes the location permission. The camera is found by its address (192.168.1.1) on " +
        "Wi-Fi instead of by the Wi-Fi name, for both the Wi-Fi (Scope Cam 2S) and Bluetooth (Helmetcam2) ways of " +
        "connecting. While connected, the app is locked to the camera's Wi-Fi, which has no internet. " +
        "Adds a connection log to the Privacy patches screen, never sent anywhere.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RUNCAM)

    dependsOn(sharedExtensionPatch)

    execute {
        // 1. Tell the Dart code that location permission is granted, so it never asks for it.
        //    Only ids 3, 4 and 5 (the location permissions) are changed; every other permission
        //    still goes through the original code below.
        DeterminePermissionStatusFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x3
                if-eq p1, t0, :granted
                const/4 t0, 0x4
                if-eq p1, t0, :granted
                const/4 t0, 0x5
                if-ne p1, t0, :original
                :granted
                const/4 t0, 0x1
                return t0
            """,
            ExternalLabel("original", 0),
        )

        // 2. Report the location toggle as on, so the app doesn't block with "turn on location".
        PermissionHandlerLocationServiceFingerprint.method.returnEarly(true)

        GeolocatorLocationServiceFingerprint.method.addInstructions(
            0,
            """
                sget-object t0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
                invoke-interface { p1, t0 }, Lio/flutter/plugin/common/MethodChannel${'$'}Result;->success(Ljava/lang/Object;)V
                return-void
            """,
        )

        // 3. Without location permission Android hides the Wi-Fi name ("<unknown ssid>").
        //    The extension checks the Wi-Fi's gateway address instead, which needs no location: if it is the
        //    camera's address, it reports a name the app accepts as a camera, and locks the app's traffic
        //    to the camera's Wi-Fi (which has no internet). See CameraNetwork.java.
        GetWifiNameFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val nameRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA

            addInstructions(
                returnIndex,
                """
                    iget-object t0, p0, Ldev/fluttercommunity/plus/network_info/NetworkInfo;->wifiManager:Landroid/net/wifi/WifiManager;
                    iget-object t1, p0, Ldev/fluttercommunity/plus/network_info/NetworkInfo;->connectivityManager:Landroid/net/ConnectivityManager;
                    invoke-static { v$nameRegister, t0, t1 }, $EXTENSION/CameraNetwork;->wifiName(Ljava/lang/String;Landroid/net/wifi/WifiManager;Landroid/net/ConnectivityManager;)Ljava/lang/String;
                    move-result-object v$nameRegister
                """,
            )
        }

        // 4. Helmetcam2: the app connects over Bluetooth, gets the camera's Wi-Fi name and password,
        //    and joins that Wi-Fi itself. Some steps of that need location; fix them.
        //    a) Remember which Wi-Fi the app asks to join, so (b) can report its name.
        WifiConnectMethodCallFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION/CameraNetwork;->wifiConnectCall(Ljava/lang/Object;)V",
        )
        //    b) After joining, the app checks the Wi-Fi name, which Android hides: report the joined name
        //       when the phone is on the camera's Wi-Fi.
        WifiConnectGetSsidFingerprint.method.apply {
            val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            val nameRegister = getInstruction<OneRegisterInstruction>(returnIndex).registerA
            addInstructions(
                returnIndex,
                """
                    iget-object t0, p0, Lcom/peakysoftware/plugin_wifi_connect/PluginWifiConnectPlugin;->context:Landroid/content/Context;
                    invoke-static { v$nameRegister, t0 }, $EXTENSION/CameraNetwork;->pluginWifiName(Ljava/lang/String;Landroid/content/Context;)Ljava/lang/String;
                    move-result-object v$nameRegister
                """,
            )
        }
        //    c) Before joining, the app asks for nearby Wi-Fi networks, which needs location, and has no time limit.
        //       It doesn't use the list. CameraJoin joins the camera's Wi-Fi there and then answers.
        LoadWifiListFingerprint.method.addInstructions(
            0,
            """
                invoke-static { p1 }, $EXTENSION/CameraJoin;->start(Ljava/lang/Object;)V
                return-void
            """,
        )
        //       It needs the Wi-Fi name and password, which the camera sends over Bluetooth.
        BluetoothDataFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p3 .. p3 }, $EXTENSION/CameraJoin;->bluetoothData([B)V",
        )
        //       The app's own join request, right after, gets the answer of what happened there.
        WifiConnectMethodCallFingerprint.method.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p2 }, $EXTENSION/CameraJoin;->handled(Ljava/lang/Object;Ljava/lang/Object;)Z
                move-result t0
                if-eqz t0, :original
                return-void
            """,
            ExternalLabel("original", 0),
        )

        //    d) The Bluetooth search asks for location first and stops when it's denied: turn that request off.
        BluetoothMethodCallFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION/BluetoothSearch;->withoutLocation(Ljava/lang/Object;)V",
        )

        // 5. Connection log for the Privacy patches screen, so a failed connection shows where it stopped.
        WifiJoinAvailableFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x1
                invoke-static { t0 }, $EXTENSION/CameraNetwork;->wifiJoinAnswered(Z)V
            """,
        )
        WifiJoinUnavailableFingerprint.method.addInstructions(
            0,
            """
                const/4 t0, 0x0
                invoke-static { t0 }, $EXTENSION/CameraNetwork;->wifiJoinAnswered(Z)V
            """,
        )
        BluetoothMethodCallFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION/ConnectionLog;->bluetoothCall(Ljava/lang/Object;)V",
        )
        BluetoothScanResultFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p2 .. p2 }, $EXTENSION/ConnectionLog;->bluetoothResult(Landroid/bluetooth/le/ScanResult;)V",
        )
        BluetoothScanFailedFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION/ConnectionLog;->bluetoothScanFailed(I)V",
        )
        BluetoothAskPermissionFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION/ConnectionLog;->permissionsAsked(Ljava/util/List;)V",
        )
        BluetoothPermissionResultFingerprint.method.addInstructions(
            0,
            "invoke-static/range { p2 .. p3 }, $EXTENSION/ConnectionLog;->permissionsAnswered([Ljava/lang/String;[I)V",
        )

        // 6. Remove location from the manifest, so Android never shows the location prompt
        //    and the app can't get location even by accident.
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") in LOCATION_PERMISSIONS }
                .toList()
                .forEach { it.remove() }

            // Background services that only the (unused) location tracking plugins would start.
            manifest.elements("service")
                .filter { it.attribute("android:name") in LOCATION_SERVICES }
                .toList()
                .forEach { it.remove() }

            // On Android 12+ a Bluetooth scan also counts as location access unless the app
            // promises not to use it for that. The app only scans for RunCam cameras.
            manifest.elements("uses-permission")
                .filter { it.attribute("android:name") == "android.permission.BLUETOOTH_SCAN" }
                .forEach { it.setAttribute("android:usesPermissionFlags", "neverForLocation") }
        }
    }
}
