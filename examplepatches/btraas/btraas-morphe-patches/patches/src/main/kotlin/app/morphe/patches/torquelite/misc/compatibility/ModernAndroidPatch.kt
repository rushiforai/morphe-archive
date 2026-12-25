package app.morphe.patches.torquelite.misc.compatibility

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.torque.shared.hookDefaultPlacements
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.torque.shared.CallRewrite
import app.morphe.patches.torque.shared.invokeRegisters
import app.morphe.patches.torque.shared.methodReference
import app.morphe.patches.torque.shared.rewriteCalls
import app.morphe.patches.torquelite.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torquelite.misc.extension.MAIN_ACTIVITY
import app.morphe.patches.torquelite.misc.extension.torqueLiteExtensionPatch
import app.morphe.patches.torquelite.shared.Constants.COMPATIBILITY_TORQUE_LITE
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/CompatibilityPatch;"

/**
 * The lowest target that Android 14 and later install. Kept this low on purpose: every higher
 * target takes away more that the app relies on, such as shared storage.
 */
private const val TARGET_SDK = "24"

/** Lowest version the extension is compiled for. */
private const val MIN_SDK = "24"

private const val EXTENSION_JAVA_PACKAGE = "app.morphe.extension.torquelite"

/** Shows the app's messages as toasts. */
private const val MESSAGE_DISPLAY = "Lorg/prowl/torquefree/Torque\$5;"

private val modernAndroidResourcePatch = resourcePatch {
    execute {
        document("AndroidManifest.xml").use { document ->
            val usesSdk = document.getElementsByTagName("uses-sdk").item(0) as Element?
                ?: document.createElement("uses-sdk").also { document.documentElement.appendChild(it) }

            usesSdk.setAttribute("android:minSdkVersion", MIN_SDK)
            // The target SDK patch sets its own.
            if (!usesSdk.hasAttribute("android:targetSdkVersion") ||
                usesSdk.getAttribute("android:targetSdkVersion").toInt() < TARGET_SDK.toInt()
            ) {
                usesSdk.setAttribute("android:targetSdkVersion", TARGET_SDK)
            }

            val application = document.getElementsByTagName("application").item(0) as Element
            // Asks for permissions before the app starts.
            application.appendChild(document.createElement("activity").apply {
                setAttribute("android:name", "$EXTENSION_JAVA_PACKAGE.PermissionActivity")
                setAttribute("android:exported", "false")
                setAttribute("android:theme", "@android:style/Theme.Material.NoActionBar")
                setAttribute("android:configChanges", "keyboard|keyboardHidden|orientation|screenSize")
            })

            // The app shares its logs through its own provider, which gives other apps no file name
            // or size, and the wrong type for most files. Keeps its authority, which the app's links use.
            val providers = document.getElementsByTagName("provider")
            val provider = (0 until providers.length).map { providers.item(it) as Element }
                .single { it.getAttribute("android:name") in listOf(".FileProvider", "org.prowl.torquefree.FileProvider") }
            provider.setAttribute("android:name", "$EXTENSION_JAVA_PACKAGE.ShareProvider")
        }
    }
}

private fun Instruction.isSetLatestEventInfo() = methodReference()?.let {
    it.definingClass == "Landroid/app/Notification;" && it.name == "setLatestEventInfo"
} == true

@Suppress("unused")
val modernAndroidPatch = bytecodePatch(
    name = "Support current Android versions",
    description = "Makes the app install and run on current Android versions. Asks for the permissions " +
            "that older versions granted on install before the app starts, and fixes the status notification, " +
            "GPS and sharing logs.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_LITE)

    dependsOn(modernAndroidResourcePatch, torqueLiteExtensionPatch)

    execute {
        // The default layout is made before the dashboard has a size, which put every dial at 0, 0.
        // Placed from the window's size instead, and in the safe area when edge to edge.
        val placements = hookDefaultPlacements("Lorg/prowl/torquefree/views/MainLayout;", "$EXTENSION_PACKAGE/DefaultLayout;")
        check(placements == 3) { "Default layout changed: $placements" }

        // Notification.setLatestEventInfo() no longer exists.
        val callers = mutableListOf<Method>()
        classDefForEach { classDef ->
            classDef.methods.filterTo(callers) { method ->
                method.implementation?.instructions?.any { it.isSetLatestEventInfo() } == true
            }
        }
        check(callers.isNotEmpty()) { "No legacy notifications" }

        callers.forEach { caller ->
            mutableClassDefBy(caller.definingClass).methods.single {
                it.name == caller.name && it.returnType == caller.returnType &&
                        it.parameterTypes.map(CharSequence::toString) ==
                        caller.parameterTypes.map(CharSequence::toString)
            }.apply {
                val instructions = implementation!!.instructions
                instructions.indices.filter { instructions[it].isSetLatestEventInfo() }.reversed().forEach { index ->
                    val call = instructions[index]
                    replaceInstruction(
                        index,
                        "invoke-static { ${call.invokeRegisters()} }, " +
                                "$EXTENSION_CLASS->setLatestEventInfo(Landroid/app/Notification;" +
                                "Landroid/content/Context;Ljava/lang/CharSequence;Ljava/lang/CharSequence;" +
                                "Landroid/app/PendingIntent;)Landroid/app/Notification;"
                    )
                    // The replacement returns a new notification instead of changing this one.
                    addInstruction(index + 1, "move-result-object v${(call as FiveRegisterInstruction).registerC}")
                }
            }
        }

        // The app sets itself up, and starts GPS, only when the main screen is created.
        // Asks for the permissions first, on a screen of the extension.
        mutableClassDefBy(MAIN_ACTIVITY).methods.apply {
            single { it.name == "onCreate" && it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/os/Bundle;") }
                .apply {
                    val superCall = implementation!!.instructions.indexOfFirst {
                        it.opcode == Opcode.INVOKE_SUPER && it.methodReference()?.name == "onCreate"
                    }
                    check(superCall >= 0) { "No super.onCreate() in the main screen" }
                    addInstructionsWithLabels(
                        superCall + 1,
                        """
                            invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->deferStartup(Landroid/app/Activity;)Z
                            move-result v0
                            if-eqz v0, :set_up
                            return-void
                        """,
                        ExternalLabel("set_up", getInstruction(superCall + 1)),
                    )
                }
            single { it.name == "onDestroy" && it.parameterTypes.isEmpty() }.apply {
                addInstructionsWithLabels(
                    0,
                    """
                        invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->isDeferred(Landroid/app/Activity;)Z
                        move-result v0
                        if-eqz v0, :tear_down
                        invoke-super { p0 }, Landroid/app/Activity;->onDestroy()V
                        return-void
                    """,
                    ExternalLabel("tear_down", getInstruction(0)),
                )
            }
        }

        // The app waits half a second on the main thread before each of its messages, and shows several
        // as it starts. Current Android versions close apps that do not take the focus within seconds.
        mutableClassDefBy(MESSAGE_DISPLAY).methods.single { it.name == "run" }.apply {
            val instructions = implementation!!.instructions
            val sleep = instructions.indexOfFirst {
                it.methodReference()?.let { ref -> ref.definingClass == "Ljava/lang/Thread;" && ref.name == "sleep" } == true
            }
            check(sleep >= 0 && instructions.any { it.methodReference()?.name == "makeText" }) { "Message display changed" }
            replaceInstruction(sleep, "nop")
        }

        val locationManager = "Landroid/location/LocationManager;"
        rewriteCalls(
            listOf(
                // The chosen app must be allowed to read the shared log.
                CallRewrite(
                    "Landroid/content/Intent;", "createChooser", "Landroid/content/Intent;Ljava/lang/CharSequence;",
                    "Landroid/content/Intent;",
                    "$EXTENSION_CLASS->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;",
                    minimumCalls = 3, isStatic = true,
                ),
            ) +
                    // The GPS status listener needs the location permission, and apps that target Android 12
                    // can no longer use it at all. It throws, and the app starts GPS only after it.
                    listOf(
                        listOf("addGpsStatusListener", "Landroid/location/GpsStatus\$Listener;", "Z"),
                        listOf("removeGpsStatusListener", "Landroid/location/GpsStatus\$Listener;", "V"),
                        listOf("getGpsStatus", "Landroid/location/GpsStatus;", "Landroid/location/GpsStatus;"),
                    ).map { (name, parameters, returnType) ->
                        CallRewrite(
                            locationManager, name, parameters, returnType,
                            "$EXTENSION_CLASS->$name($locationManager$parameters)$returnType",
                        )
                    }
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
