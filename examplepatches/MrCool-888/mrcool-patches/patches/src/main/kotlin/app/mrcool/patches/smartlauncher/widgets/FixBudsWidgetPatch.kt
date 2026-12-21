package app.mrcool.patches.smartlauncher.widgets

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel
import app.mrcool.patches.smartlauncher.shared.references
import app.mrcool.patches.smartlauncher.smartLauncher032UiPatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction3rc
import com.android.tools.smali.dexlib2.iface.instruction.formats.Instruction35c

@Suppress("unused")
val fixBudsWidgetPatch = smartLauncher032UiPatch(
    name = "Fix Galaxy Buds3 Pro widget",
    description = "Fixes widget configuration on Samsung One UI 8.5, keeps the layout in sync, and fits the Disconnected status on one line."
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
                        "Smart Launcher 6.6 build 032 APK, not an already-patched one"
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
        val stackSizing = "Lapp/mrcool/extension/smartlauncher/BudsStackSizing;"
        val stackSize = "$stackSizing->updateBudsStackSize(Landroid/view/View;I)Z"
        val hostSize = "$stackSizing->updateBudsHostSize(Landroid/appwidget/AppWidgetHostView;)Z"
        StackSizeDispatchFingerprint.apply {
            val code = method.instructions
            if (code.any { it.references(stackSize) }) return@apply
            val match = instructionMatches.single()
            val call = match.getInstruction<Instruction3rc>()
            // Build 032 keeps the stack in v4 and the member id in v6. v3 holds the
            // repository null check and is overwritten by hasNext on the next iteration.
            if (call.startRegister != 5 || call.registerCount != 6 ||
                !code[match.index - 7].references("Lginlemon/flower/widgets/stack/StackWidget;->L:Lq2d;") ||
                code[match.index + 1].opcode != Opcode.GOTO
            ) {
                throw PatchException("Unexpected widget stack size dispatch")
            }
            method.addInstructionsWithLabels(
                match.index,
                """
                    invoke-static {v4, v6}, $stackSize
                    move-result v3
                    if-nez v3, :next_member
                """.trimIndent(),
                ExternalLabel("next_member", code[match.index + 1])
            )
        }

        HostSizeDispatchFingerprint.apply {
            val code = method.instructions
            if (code.any { it.references(hostSize) }) return@apply
            if (instructionMatches.single().index != 0 || method.implementation!!.registerCount != 5) {
                throw PatchException("Unexpected widget host size dispatch")
            }
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {p0}, $hostSize
                    move-result v0
                    if-eqz v0, :stock_host
                    return-void
                """.trimIndent(),
                ExternalLabel("stock_host", code.first())
            )
        }

        // A refreshed page can become visible without a new onSizeChanged callback.
        HostRefreshFingerprint.apply {
            val watchLabel = "Lapp/mrcool/extension/smartlauncher/BudsStatusLabel;" +
                "->watch(Landroid/appwidget/AppWidgetHostView;)V"
            val match = instructionMatches.single()
            val host = match.getInstruction<Instruction35c>().registerC
            // Older patched launchers already have the sizing hook but still need the label fix.
            for (hook in listOf(hostSize, watchLabel)) {
                if (method.instructions.none { it.references(hook) }) {
                    method.addInstructions(match.index + 1, "invoke-static {v$host}, $hook")
                }
            }
        }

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
                        "Smart Launcher 6.6 build 032 APK, not an already-patched one"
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
