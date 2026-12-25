package app.morphe.patches.torque.misc.compatibility

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.torque.shared.methodReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.shared.hookDefaultPlacements
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.misc.extension.torqueExtensionPatch
import app.morphe.patches.torque.shared.CallRewrite
import app.morphe.patches.torque.shared.Constants.COMPATIBILITY_TORQUE_PRO
import app.morphe.patches.torque.shared.rewriteCalls
import app.morphe.util.setExtensionIsPatchIncluded
import org.w3c.dom.Document
import org.w3c.dom.Element
import java.util.logging.Logger

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/TargetSdkPatch;"

/** The latest Android version. Google Play Protect warns about apps that target older ones. */
private const val TARGET_SDK = 37
private const val TARGET_ANDROID = 17

private const val CONNECTION_SERVICE = "Lorg/prowl/torque/comms/TqService;"

/** Permissions that the latest Android versions split off, or added. */
private val ADDED_PERMISSIONS = listOf(
    "android.permission.FOREGROUND_SERVICE",
    "android.permission.FOREGROUND_SERVICE_CONNECTED_DEVICE",
    "android.permission.FOREGROUND_SERVICE_LOCATION",
    "android.permission.FOREGROUND_SERVICE_SPECIAL_USE",
    "android.permission.POST_NOTIFICATIONS",
    "android.permission.BLUETOOTH_CONNECT",
    "android.permission.BLUETOOTH_SCAN",
    // Wi-Fi OBD adapters are on the local network.
    "android.permission.ACCESS_LOCAL_NETWORK",
    "android.permission.CHANGE_NETWORK_STATE",
    // Keeps the .torque folder on shared storage.
    "android.permission.MANAGE_EXTERNAL_STORAGE",
    // Finds plugins.
    "android.permission.QUERY_ALL_PACKAGES",
)

/** Replaced by BLUETOOTH_CONNECT and BLUETOOTH_SCAN in Android 12. */
private val LEGACY_BLUETOOTH_PERMISSIONS = listOf(
    "android.permission.BLUETOOTH",
    "android.permission.BLUETOOTH_ADMIN",
)

/**
 * Attributes newer than Android 6, which the app was built with. The patcher only knows the
 * attributes of that version by name, so these are written by resource id.
 */
private const val ATTR_FOREGROUND_SERVICE_TYPE = "android:r0x01010599"
private const val ATTR_REQUEST_LEGACY_EXTERNAL_STORAGE = "android:r0x01010603"
private const val ATTR_ENABLE_ON_BACK_INVOKED_CALLBACK = "android:r0x0101066c"
private const val ATTR_USES_PERMISSION_FLAGS = "android:r0x01010644"

// PackageInfo.REQUESTED_PERMISSION_NEVER_FOR_LOCATION
private const val NEVER_FOR_LOCATION = 0x10000

// ServiceInfo.FOREGROUND_SERVICE_TYPE_*
private const val TYPE_LOCATION = 0x8
private const val TYPE_CONNECTED_DEVICE = 0x10
private const val TYPE_SPECIAL_USE = 0x40000000

private fun hex(value: Int) = "0x%08x".format(value)

private const val FLOATING_GAUGES = "Shows the floating gauges over other apps"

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
                // Map tiles and web upload to servers without HTTPS.
                setAttribute("android:usesCleartextTraffic", "true")
                setAttribute(ATTR_REQUEST_LEGACY_EXTERNAL_STORAGE, "true")
                // Keeps the back button working the way the app's screens handle it.
                setAttribute(ATTR_ENABLE_ON_BACK_INVOKED_CALLBACK, "false")
                // Web upload uses the Apache HTTP client, which is no longer part of Android.
                appendChild(document.createElement("uses-library").apply {
                    setAttribute("android:name", "org.apache.http.legacy")
                    setAttribute("android:required", "false")
                })
            }

            // Keeps the connection to the adapter, and GPS logging, running in the background.
            document.component("service", ".comms.TqService")
                .setAttribute(ATTR_FOREGROUND_SERVICE_TYPE, hex(TYPE_CONNECTED_DEVICE or TYPE_LOCATION))
            listOf(".views.FloatingDisplay", ".views.FloatingDash").forEach { name ->
                document.component("service", name).apply {
                    setAttribute(ATTR_FOREGROUND_SERVICE_TYPE, hex(TYPE_SPECIAL_USE))
                    appendChild(document.createElement("property").apply {
                        setAttribute("android:name", "android.app.PROPERTY_SPECIAL_USE_FGS_SUBTYPE")
                        setAttribute("android:value", FLOATING_GAUGES)
                    })
                }
            }

            // Components with intent filters must say whether other apps can open them.
            document.component("activity", ".landing.FrontPage").setAttribute("android:exported", "true")
            // Only Twitter, which no longer works, opened the settings from outside the app.
            document.component("activity", ".TorqueSettings").setAttribute("android:exported", "false")
        }
    }
}

@Suppress("unused")
val targetSdkPatch = bytecodePatch(
    name = "Bump target SDK to $TARGET_SDK (Android $TARGET_ANDROID)",
    description = "Edge to edge & taller screen support, reworked permissions (makes Google Play Protect happy). " +
            "Keeps the connection to the adapter running in the background with a notification, and asks for " +
            "permissions as required by newer SDK (full file access, nearby devices).",
) {
    compatibleWith(COMPATIBILITY_TORQUE_PRO)

    dependsOn(modernAndroidPatch, targetSdkResourcePatch, torqueExtensionPatch)

    execute {
        // Edge to edge: the default layout's dials go in the safe area.
        val placements = hookDefaultPlacements("Lo/ᐸ;", "$EXTENSION_PACKAGE/DefaultLayout;")
        check(placements == 5) { "Default layout changed: $placements" }

        val calls = listOf(
            // Services stopped in the background, and foreground services must say what they do.
            CallRewrite(
                null, "startService", "Landroid/content/Intent;", "Landroid/content/ComponentName;",
                "$EXTENSION_CLASS->startService(Landroid/content/Context;Landroid/content/Intent;)" +
                        "Landroid/content/ComponentName;",
                minimumCalls = 5,
            ),
            CallRewrite(
                null, "startForeground", "ILandroid/app/Notification;", "V",
                "$EXTENSION_CLASS->startForeground(Landroid/app/Service;ILandroid/app/Notification;)V",
            ),
            CallRewrite(
                "Ljava/lang/reflect/Method;", "invoke", "Ljava/lang/Object;[Ljava/lang/Object;", "Ljava/lang/Object;",
                "$EXTENSION_CLASS->invoke(Ljava/lang/reflect/Method;Ljava/lang/Object;[Ljava/lang/Object;)" +
                        "Ljava/lang/Object;",
                inClass = CONNECTION_SERVICE,
            ),
            // Notifications need a channel.
            CallRewrite(
                "Landroid/app/NotificationManager;", "notify", "ILandroid/app/Notification;", "V",
                "$EXTENSION_CLASS->notify(Landroid/app/NotificationManager;ILandroid/app/Notification;)V",
                minimumCalls = 3,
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
            // Windows over other apps need the overlay window type.
            *listOf("addView" to 2, "updateViewLayout" to 1).map { (name, minimum) ->
                CallRewrite(
                    "Landroid/view/WindowManager;", name, "Landroid/view/View;Landroid/view/ViewGroup\$LayoutParams;",
                    "V",
                    "$EXTENSION_CLASS->$name(Landroid/view/WindowManager;Landroid/view/View;" +
                            "Landroid/view/ViewGroup\$LayoutParams;)V",
                    minimumCalls = minimum,
                )
            }.toTypedArray(),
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
        val bluetoothCalls = listOf(
            // class, method, parameters, return type, extension method
            listOf(adapter, "getBondedDevices", "", "Ljava/util/Set;", "getBondedDevices"),
            listOf(adapter, "getAddress", "", "Ljava/lang/String;", "getAdapterAddress"),
            listOf(adapter, "isDiscovering", "", "Z", "isDiscovering"),
            listOf(adapter, "cancelDiscovery", "", "Z", "cancelDiscovery"),
            listOf(adapter, "startLeScan", "Landroid/bluetooth/BluetoothAdapter\$LeScanCallback;", "Z", "startLeScan"),
            listOf(adapter, "stopLeScan", "Landroid/bluetooth/BluetoothAdapter\$LeScanCallback;", "V", "stopLeScan"),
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

        // The old GPS status can no longer be read, and GPS starts only after the app asks for it.
        val locationManager = "Landroid/location/LocationManager;"
        val gpsCalls = listOf(
            listOf("addGpsStatusListener", "Landroid/location/GpsStatus\$Listener;", "Z"),
            listOf("removeGpsStatusListener", "Landroid/location/GpsStatus\$Listener;", "V"),
            listOf("getGpsStatus", "Landroid/location/GpsStatus;", "Landroid/location/GpsStatus;"),
        ).map { (name, parameters, returnType) ->
            CallRewrite(
                locationManager, name, parameters, returnType,
                "$EXTENSION_CLASS->$name($locationManager$parameters)$returnType",
            )
        }

        val replaced = rewriteCalls(calls + bluetoothCalls + gpsCalls)

        // A service started with startForegroundService() must start the foreground within seconds.
        mutableClassDefBy(CONNECTION_SERVICE).methods.single { it.name == "onStartCommand" }.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onConnectionServiceStarted(Landroid/app/Service;)V"
        )

        applySafeArea()

        setExtensionIsPatchIncluded(EXTENSION_CLASS)

        Logger.getLogger(this::class.java.name).info(
            "Calls replaced: " + replaced.entries.joinToString { "${it.key.name}=${it.value}" }
        )
    }
}

private const val MAIN_SCREEN = "Lorg/prowl/torque/landing/FrontPage;"
/** The base class of the dashboard's displays. */
private const val DISPLAY = "Lo/ᒐ;"

private const val DASHBOARD_FIT = "$EXTENSION_PACKAGE/DashboardFit;"

/** The dashboards' surface, which handles their touches. */
private const val DASHBOARD_SURFACE = "Lo/ᐸ\$if;"

/** Draws the dashboards. */
private const val DASHBOARD = "Lo/ᐸ;"

private fun MutableMethod.fieldOf(instruction: Instruction) =
    ((instruction as ReferenceInstruction).reference as FieldReference)

/**
 * The main screen and the dashboards draw their background edge to edge, and everything after it
 * in the safe area: clear of the camera cutout, the system bars and the screen edges.
 */
private fun BytecodePatchContext.applySafeArea() {
    // The dashboards: after the background, before the displays, the top bar, the gear and the page dots.
    mutableClassDefBy(DASHBOARD).methods.single {
        it.name == "ˊ" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
    }.apply {
        val instructions = implementation!!.instructions
        // The mirror (head-up display) check that follows the background.
        val afterBackground = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET_BOOLEAN && fieldOf(instruction).let {
                it.definingClass == DASHBOARD && it.name == "ˑ"
            }
        }.map { it.index }
        // The first is before the background, the second right after it.
        check(afterBackground.size >= 2) { "Dashboard drawing changed" }
        addInstructions(
            afterBackground[1] + 1,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->enterDashboardArea(Landroid/graphics/Canvas;)V
                iget v1, p0, $DASHBOARD->ـ:I
                invoke-static { v1 }, $EXTENSION_CLASS->dashboardWidth(I)I
                move-result v1
                iput v1, p0, $DASHBOARD->ـ:I
                iget v1, p0, $DASHBOARD->ᐧ:I
                invoke-static { v1 }, $EXTENSION_CLASS->dashboardHeight(I)I
                move-result v1
                iput v1, p0, $DASHBOARD->ᐧ:I
            """
        )
    }

    mutableClassDefBy(DASHBOARD).methods.single {
        it.name == "ˊ" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
    }.apply {
        val instructions = implementation!!.instructions
        fun isCanvasCall(index: Int, name: String) =
            instructions[index].methodReference()?.let { it.definingClass == "Landroid/graphics/Canvas;" && it.name == name } == true

        // The top bar is drawn rotated or not, each with its own translate() and the paint read last.
        val barPaintReads = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.SGET_OBJECT && (instruction as ReferenceInstruction).reference.let {
                it is FieldReference && it.definingClass == "Lo/є;" && it.name == "ᵕ"
            }
        }.map { it.index }
        check(barPaintReads.size >= 2) { "Dashboard top bar changed" }
        val barEnd = (barPaintReads.last() until instructions.size).first { isCanvasCall(it, "restore") }
        // Each bar's last translate() before it is drawn: turned for landscape, then upright.
        // The turned one lays out across the height field.
        val bars = listOf(
            (0 until barPaintReads.first()).last { isCanvasCall(it, "translate") } to (1 to "ᐧ"),
            (0 until barPaintReads.last()).last { isCanvasCall(it, "translate") } to (0 to "ـ"),
        )

        addInstructions(
            barEnd + 1,
            bars.joinToString("\n") { (_, field) ->
                val (id, name) = field
                """
                    iget v0, p0, $DASHBOARD->$name:I
                    const/4 v1, $id
                    invoke-static { v0, v1 }, $EXTENSION_CLASS->leaveDashboardTopBar(II)I
                    move-result v0
                    iput v0, p0, $DASHBOARD->$name:I
                """
            } + "\ninvoke-static { p1 }, $EXTENSION_CLASS->enterDashboardOverlay(Landroid/graphics/Canvas;)V"
        )
        bars.sortedByDescending { it.first }.forEach { (translate, field) ->
            val (id, name) = field
            addInstructions(
                translate + 1,
                """
                    sget-object v0, Lo/є;->ᵕ:Landroid/graphics/Paint;
                    iget v1, p0, $DASHBOARD->$name:I
                    const/4 v2, $id
                    invoke-static { p1, v0, v1, v2 }, $EXTENSION_CLASS->enterDashboardTopBar(Landroid/graphics/Canvas;Landroid/graphics/Paint;II)I
                    move-result v1
                    iput v1, p0, $DASHBOARD->$name:I
                """
            )
        }

        // The gear, drawn in the nearest bottom corner of the screen.
        val gearDraws = instructions.withIndex().filter { (index, instruction) ->
            instruction.methodReference()?.let { it.definingClass == "Landroid/graphics/Canvas;" && it.name == "drawBitmap" && it.parameterTypes.size == 4 } == true &&
                    (instruction as FiveRegisterInstruction).registerD.let { bitmap ->
                        (index - 30 until index).reversed().map { instructions[it] }.firstOrNull { before ->
                            before is OneRegisterInstruction && before.registerA == bitmap && before.opcode != Opcode.INVOKE_VIRTUAL
                        }?.let { it.opcode == Opcode.IGET_OBJECT && fieldOf(it).name == "ʵ" } == true
                    }
        }.map { it.index }
        check(gearDraws.size == 2) { "Dashboard gear drawing changed" }
        gearDraws.forEach { index ->
            val call = instructions[index] as FiveRegisterInstruction
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD}, v${call.registerE}, v${call.registerF}, v${call.registerG} }, " +
                    "$EXTENSION_CLASS->drawGear(Landroid/graphics/Canvas;Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V"
            )
        }

        // The pages, which scroll in from the sides: the first translate() by the scroll position.
        val pagesStart = instructions.withIndex().first { (index, instruction) ->
            instruction.opcode == Opcode.SGET && fieldOf(instruction).let { it.definingClass == DASHBOARD && it.name == "ᔅ" } &&
                    index > 0 && isCanvasCall(index - 1, "save") &&
                    (index + 1..index + 3).any { isCanvasCall(it, "translate") }
        }.index
        // Pages laid out for another screen or orientation are scaled down to fit.
        val displayDraws = instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.methodReference()?.let {
                it.definingClass == DISPLAY && it.name == "ˊ" &&
                        it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
            } == true
        }.map { it.index }
        check(displayDraws.size == 2) { "Dashboard display drawing changed" }
        displayDraws.forEach { index ->
            val call = instructions[index] as FiveRegisterInstruction
            replaceInstruction(
                index,
                "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                    "$DASHBOARD_FIT->drawDisplay(Ljava/lang/Object;Landroid/graphics/Canvas;)V"
            )
        }

        // v0 and v1 are set right after.
        addInstructions(
            pagesStart,
            """
                invoke-static { p1 }, $EXTENSION_CLASS->clipDashboardPages(Landroid/graphics/Canvas;)V
                iget v0, p0, $DASHBOARD->ـ:I
                iget v1, p0, $DASHBOARD->ᐧ:I
                invoke-static { v0, v1 }, $DASHBOARD_FIT->pageSize(II)V
                iget-object v0, p0, $DASHBOARD->ˁ:[$DISPLAY
                sget v1, $DASHBOARD->ᔅ:F
                invoke-static { p1, v0, v1 }, $DASHBOARD_FIT->fitPages(Landroid/graphics/Canvas;[Ljava/lang/Object;F)V
            """
        )
    }

    // The main screen: after the background, before the logo, the menu and the gear.
    mutableClassDefBy(MAIN_SCREEN).methods.single {
        it.name == "ˊ" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/graphics/Canvas;")
    }.apply {
        val instructions = implementation!!.instructions
        val backgrounds = instructions.withIndex().filter { (index, instruction) ->
            instruction.methodReference()?.let { it.definingClass == "Landroid/graphics/Canvas;" && it.name == "drawBitmap" } == true &&
                    // The bitmap was read from one of the background fields just before.
                    (index - 12 until index).any { before ->
                        instructions[before].opcode == Opcode.IGET_OBJECT &&
                                fieldOf(instructions[before]).let { it.definingClass == MAIN_SCREEN && it.name in listOf("ᖮ", "ᒢ") }
                    }
        }.map { it.index }
        check(backgrounds.size == 2) { "Expected two main screen backgrounds, found ${backgrounds.size}" }
        backgrounds.reversed().forEach { index ->
            addInstructions(
                index + 1,
                """
                    invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->enterSafeArea(Landroid/graphics/Canvas;)V
                    move-object/from16 v0, p0
                    iget v1, v0, $MAIN_SCREEN->ᕀ:F
                    invoke-static { v1 }, $EXTENSION_CLASS->safeWidth(F)F
                    move-result v1
                    iput v1, v0, $MAIN_SCREEN->ᕀ:F
                    iget v1, v0, $MAIN_SCREEN->ᑊ:F
                    invoke-static { v1 }, $EXTENSION_CLASS->safeHeight(F)F
                    move-result v1
                    iput v1, v0, $MAIN_SCREEN->ᑊ:F
                """
            )
        }
    }

    // The dashboard sizes its background from the size it lays out in, which is now smaller.
    mutableClassDefBy(DASHBOARD).methods.single { it.name == "ˉ" && it.parameterTypes.isEmpty() }.apply {
        val sizeReads = implementation!!.instructions.withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.IGET && fieldOf(instruction).let {
                it.definingClass == DASHBOARD && it.name in listOf("І", "і")
            }
        }
        check(sizeReads.size >= 2) { "Dashboard background sizing changed" }
        sizeReads.reversed().forEach { (index, instruction) ->
            val register = (instruction as TwoRegisterInstruction).registerA
            val method = if (fieldOf(instruction).name == "І") "windowWidth" else "windowHeight"
            addInstructions(
                index + 1,
                """
                    invoke-static { v$register }, $EXTENSION_CLASS->$method(F)F
                    move-result v$register
                """
            )
        }
    }

    // Both fill the window, so their touches are in window coordinates.
    mapOf(MAIN_SCREEN to "toSafeArea", DASHBOARD_SURFACE to "toDashboardArea").forEach { (screen, method) ->
        mutableClassDefBy(screen).methods.single {
            it.name == "onTouchEvent" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/MotionEvent;")
        }.addInstructions(
            0,
            """
                invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->$method(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;
                move-result-object p1
            """
        )
    }
}
