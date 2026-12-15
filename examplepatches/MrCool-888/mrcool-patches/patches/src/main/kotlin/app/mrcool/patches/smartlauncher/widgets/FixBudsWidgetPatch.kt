package app.mrcool.patches.smartlauncher.widgets

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.smartlauncher.smartLauncherUiPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

@Suppress("unused")
val fixBudsWidgetPatch = smartLauncherUiPatch(
    name = "Fix Galaxy Buds3 Pro widget",
    description = "Fixes widget configuration on Samsung One UI 8.5 and keeps the widget layout in sync with its size."
) {
    execute {
        // Patching an already-patched APK: the stock call is gone but ours is there, so skip the site.
        listOf(
            WidgetConfigurationFingerprint to WidgetConfigurationPatchedFingerprint,
            WidgetReconfigurationFingerprint to WidgetReconfigurationPatchedFingerprint
        ).forEach { (fingerprint, patchedFingerprint) ->
            if (fingerprint.matchOrNull() == null) {
                if (patchedFingerprint.matchOrNull() != null) return@forEach
                throw PatchException(
                    "Widget configuration call not found; patch the stock (unpatched) " +
                        "Smart Launcher 6.6 build 031 APK, not an already-patched one"
                )
            }
            val match = fingerprint.instructionMatches.single()
            val instruction = match.getInstruction<Instruction3rc>()
            if (instruction.registerCount != 6) {
                throw PatchException("Unexpected widget configuration arguments")
            }
            val first = instruction.startRegister
            val last = first + instruction.registerCount - 1
            fingerprint.method.replaceInstruction(
                match.index,
                "invoke-static/range {v$first .. v$last}, " +
                    "Lapp/mrcool/extension/smartlauncher/WidgetConfiguration;" +
                    "->startConfiguration(Landroid/appwidget/AppWidgetHost;" +
                    "Landroid/app/Activity;IIILandroid/os/Bundle;)V"
            )
        }

        val sizing = "Lapp/mrcool/extension/smartlauncher/WidgetSizing;"
        WidgetSizeUpdateFingerprint.apply {
            val match = instructionMatches.single()
            // Re-patching an already-patched APK: the stock call below is still the anchor,
            // but our injection already sits in front of it (shifting the indices checked
            // below), so skip instead of injecting a second copy.
            val alreadyPatched = method.instructions.any {
                (it as? ReferenceInstruction)?.reference.toString()
                    .contains("WidgetSizing;->updateBudsSize")
            }
            if (alreadyPatched) return@apply
            val call = match.getInstruction<Instruction35c>()
            val scratch = method.instructions[match.index + 2]
            val width = method.implementation!!.registerCount - 3
            val height = width + 1
            if (call.registerCount != 2 || height > 15
                || scratch.opcode != Opcode.NEW_INSTANCE || (scratch as OneRegisterInstruction).registerA != 1
            ) {
                throw PatchException("Unexpected widget size update instructions")
            }
            method.addInstructionsWithLabels(
                match.index,
                """
                    invoke-static {v${call.registerC}, v${call.registerD}, v$width, v$height}, $sizing->updateBudsSize(Landroid/appwidget/AppWidgetManager;IFF)Z
                    move-result v1
                    if-eqz v1, :stock_size
                    return-void
                """.trimIndent(),
                ExternalLabel("stock_size", method.instructions[match.index])
            )
        }

        WidgetSizeInvalidationFingerprint.apply {
            if (matchOrNull() == null) {
                if (WidgetSizeInvalidationPatchedFingerprint.matchOrNull() != null) return@apply
                throw PatchException(
                    "Widget size invalidation call not found; patch the stock (unpatched) " +
                        "Smart Launcher 6.6 build 031 APK, not an already-patched one"
                )
            }
            val match = instructionMatches.single()
            val call = match.getInstruction<Instruction35c>()
            if (call.registerCount != 3) {
                throw PatchException("Unexpected widget size invalidation arguments")
            }
            method.replaceInstruction(
                match.index,
                "invoke-static {v${call.registerC}, v${call.registerD}, v${call.registerE}}, " +
                    "$sizing->invalidateWidgetSize(Landroid/appwidget/AppWidgetManager;ILandroid/os/Bundle;)V"
            )
        }
    }
}
