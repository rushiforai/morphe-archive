package app.hagiahaya.patches.pepper.flamedeer

import app.hagiahaya.patches.pepper.api.pepperApiPatch
import app.hagiahaya.patches.pepper.settings.PepperApplicationOnCreateFingerprint
import app.hagiahaya.patches.pepper.settings.addPatchedFeature
import app.hagiahaya.patches.pepper.settings.settingsPatch
import app.hagiahaya.patches.shared.Constants.COMPATIBILITY_PEPPER_SITES
import app.hagiahaya.patches.shared.requireExtensionMethods
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml
import app.morphe.patcher.util.findFreeRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private const val EXTENSION_CLASS = "Lapp/hagiahaya/extension/pepper/CatchFlamedeerPatch;"

private const val ALARM_RECEIVER = "app.hagiahaya.extension.pepper.FlamedeerAlarmReceiver"

/**
 * Adds the receiver of the alarm that wakes the app up to look for a Flamedeer in the background.
 */
private val catchFlamedeerResourcePatch = patch {
    execute {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.root.children("application").single().appendChild("receiver") {
                setAttribute("android:name", ALARM_RECEIVER)
                setAttribute("android:exported", "false")
            }
        }
    }
}

@Suppress("unused")
val catchFlamedeerPatch = patch(
    name = "Catch Flamedeer",
    description = "Adds a setting to get a notification when a Flamedeer (\"Ognisty Renifer\") " +
        "of the Flamedeer hunt shows up, or to catch it at once by opening its prize screen. " +
        "Flamedeers found while the app is in the background get a notification instead of being missed. " +
        "Optionally looks for Flamedeers while the app is idle or in the background, " +
        "and links the collection of Flamedeers in the settings.",
    default = true
) {
    compatibleWith(*COMPATIBILITY_PEPPER_SITES)

    dependsOn(settingsPatch, pepperApiPatch, catchFlamedeerResourcePatch)

    extendWith("extensions/extension.mpe")

    execute {
        requireExtensionMethods(
            EXTENSION_CLASS,
            "initialize",
            "onFlamedeerFound",
            "hideFlamedeer",
            "onPrizeScreenCreated",
        )

        addPatchedFeature("catchFlamedeer")

        // Track the screen in the foreground, which opens the prize screen.
        PepperApplicationOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->initialize(Landroid/app/Application;)V"
        )

        // Hand the prize the server reports over, before the app shows its Flamedeer.
        FlamedeerHeaderInterceptorFingerprint.let {
            val parseLongIndex = it.instructionMatches.last().index
            val moveResult = it.method.getInstruction<OneRegisterInstruction>(parseLongIndex + 1)
            if (moveResult.opcode != Opcode.MOVE_RESULT_WIDE) {
                throw PatchException("Expected the prize ID to be moved after it is parsed")
            }
            val register = moveResult.registerA

            it.method.addInstruction(
                parseLongIndex + 2,
                "invoke-static/range { v$register .. v${register + 1} }, " +
                    "$EXTENSION_CLASS->onFlamedeerFound(J)V"
            )
        }

        // Do not show the Flamedeer of a prize the patch caught already, which could not be claimed again.
        ShowFlamedeerFingerprint.method.let {
            val register = it.findFreeRegister(0)
            it.addInstructionsWithLabels(
                0,
                """
                    invoke-static/range { p0 .. p2 }, $EXTENSION_CLASS->hideFlamedeer(Landroid/app/Activity;J)Z
                    move-result v$register
                    if-eqz v$register, :show
                    return-void
                    :show
                    nop
                """
            )
        }

        // Remove the notification and the Flamedeer of the prize, once its prize screen opens.
        PrizeScreenOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->onPrizeScreenCreated(Landroid/app/Activity;)V"
        )
    }
}
