package app.morphe.patches.torque.misc.compatibility

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.torque.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.torque.misc.extension.torqueExtensionPatch
import app.morphe.patches.torque.shared.Constants.COMPATIBILITY_TORQUE_PRO
import app.morphe.patches.torque.shared.CallRewrite
import app.morphe.patches.torque.shared.invokeRegisters
import app.morphe.patches.torque.shared.rewriteCalls
import app.morphe.patches.torque.shared.methodReference
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import org.w3c.dom.Element

private const val EXTENSION_CLASS = "$EXTENSION_PACKAGE/CompatibilityPatch;"

/**
 * The lowest target that Android 14 and later install. Kept this low on purpose: every higher
 * target takes away more that the app relies on, such as shared storage and background services.
 */
private const val TARGET_SDK = "24"

private const val MAIN_SCREEN = "Lorg/prowl/torque/landing/FrontPage;"

private const val EXTENSION_JAVA_PACKAGE = "app.morphe.extension.torque"

/** Classes that share a screenshot or log through a file:// link. */
private val SHARING_CLASSES = listOf(
    "Lorg/prowl/torque/Torque;",
    "Lorg/prowl/torque/map/MapTrack;",
    "Lorg/prowl/torque/modefive/ModeFiveActivity;",
)

/** Lowest version the extension is compiled for. */
private const val MIN_SDK = "24"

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
            application.appendChild(document.createElement("provider").apply {
                setAttribute("android:name", "$EXTENSION_JAVA_PACKAGE.ShareProvider")
                setAttribute("android:authorities", "org.prowl.torque.morphe.share")
                setAttribute("android:exported", "false")
                setAttribute("android:grantUriPermissions", "true")
            })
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
            "that older versions granted on install before the app starts, and fixes the notification of the floating display " +
            "and sharing screenshots and logs.",
) {
    compatibleWith(COMPATIBILITY_TORQUE_PRO)

    dependsOn(modernAndroidResourcePatch, torqueExtensionPatch)

    execute {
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

        // The app sets itself up, and creates its folders, only when the main screen is created.
        // Asks for the permissions first, on a screen of the extension.
        mutableClassDefBy(MAIN_SCREEN).methods.apply {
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

        // Android 7 and later stop apps that share file:// links.
        rewriteCalls(
            SHARING_CLASSES.map {
                CallRewrite(
                    "Landroid/net/Uri;", "fromFile", "Ljava/io/File;", "Landroid/net/Uri;",
                    "$EXTENSION_CLASS->shareUri(Ljava/io/File;)Landroid/net/Uri;",
                    inClass = it, isStatic = true,
                )
            } + CallRewrite(
                "Landroid/content/Intent;", "createChooser", "Landroid/content/Intent;Ljava/lang/CharSequence;",
                "Landroid/content/Intent;",
                "$EXTENSION_CLASS->createChooser(Landroid/content/Intent;Ljava/lang/CharSequence;)Landroid/content/Intent;",
                isStatic = true,
            )
        )

        // The dashboard map waits for three GPS fixes (0xff1006 latitude) before it moves, and until then
        // shows 0, 0. Show a spinner until there is a position.
        mutableClassDefBy("Lorg/prowl/torque/widgets/MapWidget;").apply {
            var latitudeReads = 0
            var mapDraws = 0
            methods.forEach { method ->
                val instructions = method.implementation?.instructions ?: return@forEach
                instructions.withIndex().filter { (index, instruction) ->
                    index > 0 && instruction.methodReference()?.let {
                        it.definingClass == "Lo/Ꮁ;" && it.name == "ˊ" && it.returnType == "Ljava/lang/Object;"
                    } == true && instructions[index - 1].let { constant ->
                        constant is NarrowLiteralInstruction && constant.narrowLiteral == 0xff1006
                    }
                }.map { it.index }.reversed().forEach { index ->
                    val result = (instructions[index + 1] as OneRegisterInstruction).registerA
                    method.addInstructions(
                        index + 2,
                        """
                            invoke-static { v$result }, $EXTENSION_CLASS->mapLatitude(Ljava/lang/Object;)Ljava/lang/Object;
                            move-result-object v$result
                        """
                    )
                    latitudeReads++
                }
                method.implementation!!.instructions.withIndex().filter { (_, instruction) ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL && instruction.methodReference()?.let {
                        it.definingClass == "Lo/ﾍ;" && it.name == "ˊ" && it.parameterTypes == listOf("Landroid/graphics/Canvas;")
                    } == true
                }.map { it.index }.forEach { index ->
                    val call = method.implementation!!.instructions[index] as FiveRegisterInstruction
                    method.replaceInstruction(
                        index,
                        "invoke-static { v${call.registerC}, v${call.registerD} }, " +
                            "$EXTENSION_CLASS->drawMap(Ljava/lang/Object;Landroid/graphics/Canvas;)V"
                    )
                    mapDraws++
                }
            }
            check(latitudeReads >= 1 && mapDraws == 1) { "Map widget changed" }
        }

        // Torque exits its process on BOOT_COMPLETED when it is not set to start on boot. Android 15 and later
        // also send BOOT_COMPLETED when an app first starts after a force stop, which killed the app as it opened.
        // Android ends the idle process itself.
        mutableClassDefBy("Lorg/prowl/torque/comms/ServiceBooter;").methods.single { it.name == "onReceive" }.apply {
            val exit = implementation!!.instructions.indexOfFirst {
                it.methodReference()?.let { ref -> ref.definingClass == "Ljava/lang/System;" && ref.name == "exit" } == true
            }
            check(exit >= 0) { "ServiceBooter changed" }
            replaceInstruction(exit, "nop")
        }

        // The Bluetooth device list's rows are white on near black, inside a light dialog.
        rewriteCalls(
            listOf(
                CallRewrite(
                    "Landroid/view/View;", "setBackgroundColor", "I", "V",
                    "$EXTENSION_CLASS->styleDeviceRow(Landroid/view/View;I)V",
                    inClass = "Lo/ٮ;",
                )
            )
        )

        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
