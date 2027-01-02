// Modified by lavin33, 2026-12-04.
package app.morphe.patches.youtube.misc.accessibility

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.Constants.PATCHES_PATH
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.HIDE_ACCESSIBILITY_CONTROLS_DIALOG
import app.morphe.patches.youtube.utils.playservice.is_20_46_or_greater
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.findMethodOrThrow
import app.morphe.util.fingerprint.mutableClassOrThrow
import app.morphe.util.indexOfFirstInstruction
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.or
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

private const val EXTENSION_CLASS = "$PATCHES_PATH/misc/AccessibilityControlsDialogPatch;"

// YouTube 20.46 removed the dialog's controller, so newer versions are not offered the patch.
private val COMPATIBILITY_WITH_DIALOG = COMPATIBILITY_YOUTUBE.excluding(
    "21.49.128",
    "21.45.90",
    "21.39.525",
    "21.13.164",
)

@Suppress("unused")
val accessibilityPatch = bytecodePatch(
    HIDE_ACCESSIBILITY_CONTROLS_DIALOG.title,
    HIDE_ACCESSIBILITY_CONTROLS_DIALOG.summary,
) {
    compatibleWith(COMPATIBILITY_WITH_DIALOG)

    dependsOn(sharedExtensionPatch, settingsPatch)

    execute {
        if (!is_20_46_or_greater) {
            playerAccessibilitySettingsEduControllerParentFingerprint
                .mutableClassOrThrow()
                .methods
                .first { method -> method.name == "<init>" }
                .apply {
                    val lifecycleObserverIndex =
                        indexOfFirstInstructionReversedOrThrow(Opcode.NEW_INSTANCE)
                    val lifecycleObserverClass =
                        getInstruction<ReferenceInstruction>(lifecycleObserverIndex).reference.toString()

                    findMethodOrThrow(lifecycleObserverClass) {
                        accessFlags == AccessFlags.PUBLIC or AccessFlags.FINAL &&
                                parameterTypes.size == 1 &&
                                indexOfFirstInstruction(Opcode.INVOKE_DIRECT) >= 0
                    }.apply {
                        // Nothing is set up yet at index 0, so v0 is free.
                        addInstructionsWithLabels(
                            0,
                            """
                                invoke-static {}, $EXTENSION_CLASS->hideDialog()Z
                                move-result v0
                                if-eqz v0, :show
                                return-void
                            """,
                            ExternalLabel("show", getInstruction(0)),
                        )
                    }
                }

            addPreference(
                arrayOf("SETTINGS: HIDE_ACCESSIBILITY_CONTROLS_DIALOG"),
                HIDE_ACCESSIBILITY_CONTROLS_DIALOG,
            )
        } else {
            printWarn("\"${HIDE_ACCESSIBILITY_CONTROLS_DIALOG.title}\" is not supported in this version. Use YouTube 20.45 or earlier.")
        }
    }
}
