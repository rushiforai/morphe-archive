/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.freeLocalsAt
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val DESCRIPTION_PATCH = "Hide pin title and description"

internal const val PIN_DESCRIPTION_HOOK = "$EXTENSION_PACKAGE/ui/PinPageSections;->description(Landroid/view/View;I)I"
internal const val GRID_TITLES_HOOK = "${UI_HOOKS}->hideGridTitles()Z"
internal const val GRID_MENU_BUTTON_HOOK = "${UI_HOOKS}->gridMenuButton(I)I"

/** An experiment the grid cell checks right after it asks for the pin's title. */
private const val SHORT_TITLES = "enabled_suppress_short_titles"

/** The grid footer's actions step reads both; it is the one that picks the button beside the title. */
private const val OVERFLOW_PADDING = "overflow_top_padding"

/**
 * The static step that answers a grid pin's title. The grid cell calls it with its own two
 * parameters just before it reads [SHORT_TITLES], and a blank answer leaves the title line out.
 */
private fun BytecodePatchContext.gridTitleSource(): Method {
    val cell = methodsWithString(SHORT_TITLES).filter { it.returnType == "V" && it.parameterTypes.isNotEmpty() }
        .one("$DESCRIPTION_PATCH: the grid cell that reads $SHORT_TITLES")
    val own = cell.parameters()
    val body = cell.instructions()
    val flag = body.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == SHORT_TITLES }
    val call = body.take(flag)
        .filter { it.opcode == Opcode.INVOKE_STATIC || it.opcode == Opcode.INVOKE_STATIC_RANGE }
        .map { (it as ReferenceInstruction).reference as MethodReference }
        .lastOrNull { it.returnType == "Ljava/lang/String;" && it.parameters() == own }
        ?: throw PatchException("$DESCRIPTION_PATCH: the grid cell asks for no title before $SHORT_TITLES")
    val owner = classDefByOrNull(call.definingClass)
        ?: throw PatchException("$DESCRIPTION_PATCH: ${call.definingClass} isn't in this build")
    return owner.methods.filter {
        it.name == call.name && it.returnType == call.returnType && it.parameters() == own &&
            AccessFlags.STATIC.isSet(it.accessFlags) && it.implementation != null
    }.one("$DESCRIPTION_PATCH: the grid title step")
}

/** Where the grid footer's actions step asks whether the pin gets its "..." button. */
private class MenuButtonCheck(val method: Method, val index: Int, val register: Int)

/**
 * The actions step picks one button for the footer: Organize, then "...", then Favorite. The
 * "..." branch is the `if-eqz` right in front of the first read of the Overflow constant, on the
 * answer Pinterest itself clears for a hidden pin. Zero there takes Pinterest's own path without it.
 * The step is the one method naming both the "..." button's top padding and [SHORT_TITLES]
 * (14.45.0's `e30/j.n`, 14.46.0's `nl0.C`); 14.46.0 dropped the overflow tooltip experiment that
 * marked it before.
 */
private fun BytecodePatchContext.gridMenuButtonCheck(): MenuButtonCheck {
    val step = methodsWithString(OVERFLOW_PADDING).filter { SHORT_TITLES in it.strings() }
        .one("$DESCRIPTION_PATCH: the grid footer's actions step")
    val body = step.instructions()
    val overflow = body.indexOfFirst {
        it.opcode == Opcode.SGET_OBJECT && ((it as ReferenceInstruction).reference as FieldReference).name == "Overflow"
    }
    if (overflow < 1 || body[overflow - 1].opcode != Opcode.IF_EQZ) {
        throw PatchException("$DESCRIPTION_PATCH: no check in front of the grid footer's Overflow button")
    }
    return MenuButtonCheck(step, overflow - 1, (body[overflow - 1] as OneRegisterInstruction).registerA)
}

@Suppress("unused")
val hidePinDescriptionPatch = bytecodePatch(
    name = DESCRIPTION_PATCH,
    description = "Removes the title and description under a pin you open. The likes and comments bar stays, and so " +
        "do the posted date and image size when they're on. Two more switches take the title and the \"...\" " +
        "button off the pins in Home, search, boards and related pins. Long-pressing a pin still opens its menu. " +
        "They all start off. Turn them on in HushPinterest settings > Interface.",
) {
    category("Pin page")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())
    execute {
        requireStatusMethod("hidePinDescription")
        requireStatusMethod("pinDescription")
        requireStatusMethod("gridTitles")
        requireStatusMethod("gridMenuButton")
        addCloseupGate(DESCRIPTION_PATCH, PIN_DESCRIPTION_HOOK)
        enableCapability("pinDescription")
        optionalTarget(DESCRIPTION_PATCH, "the titles under grid pins") {
            val source = mutable(gridTitleSource())
            val answer = source.freeLocalsAt("$DESCRIPTION_PATCH: a grid pin's title", 0, 1, listOf(0)).single()
            source.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $GRID_TITLES_HOOK
                    move-result v$answer
                    if-eqz v$answer, :hush_title
                    const-string v$answer, ""
                    return-object v$answer
                """,
                ExternalLabel("hush_title", source.getInstruction(0)),
            )
            enableCapability("gridTitles")
        }
        optionalTarget(DESCRIPTION_PATCH, "the \"...\" button under grid pins") {
            val check = gridMenuButtonCheck()
            val call = if (check.register > 15) {
                "invoke-static/range { v${check.register} .. v${check.register} }, $GRID_MENU_BUTTON_HOOK"
            } else {
                "invoke-static { v${check.register} }, $GRID_MENU_BUTTON_HOOK"
            }
            mutable(check.method).addInstructionsAtControlFlowLabel(check.index, """
                $call
                move-result v${check.register}
            """)
            enableCapability("gridMenuButton")
        }
        enableStatus("hidePinDescription")
    }
}
