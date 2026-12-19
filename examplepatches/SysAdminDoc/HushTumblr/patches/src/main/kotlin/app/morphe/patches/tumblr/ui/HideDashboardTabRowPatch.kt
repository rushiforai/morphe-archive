/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.fieldRef
import app.morphe.patches.tumblr.lookup.hasShape
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.isStatic
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.mutableOf
import app.morphe.patches.tumblr.lookup.only
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.lookup.requireShape
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireLocals
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.rootmute.DASHBOARD_HOST
import app.morphe.util.namedRegisters
import app.morphe.util.writesRegister
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

private const val PATCH = "Hide the dashboard tab row"
internal const val DASHBOARD_TAB_ROW = "$EXTENSION_PACKAGE/ui/DashboardTabRow;"
internal const val HIDE_TAB_ROW_HOOK = "$DASHBOARD_TAB_ROW->hideRow(Landroid/view/View;)V"
internal const val SKIP_EDIT_TABS_HOOK = "$DASHBOARD_TAB_ROW->skipEditButton()Z"

/** The Material row of tabs a tab host draws its tabs in. A library class, kept by name. */
internal const val TAB_LAYOUT = "Lcom/google/android/material/tabs/TabLayout;"

/** The view ID of the button at the end of the dashboard's row of tabs that opens Tumblr's tab settings. */
internal const val EDIT_TABS_ID = "configure_dashboard_tabs"

private const val VIEW = "Landroid/view/View;"
private const val BUNDLE = "Landroid/os/Bundle;"

/**
 * Where the hooks go: in [made], the dashboard's `onViewCreated`, at [row], right after the row of
 * tabs it asks for lands in [tabs]; and first thing in [shower], the method that shows the button
 * that edits the tabs.
 */
internal class TabRowSites(val made: Method, val row: Int, val tabs: Int, val shower: Method)

/**
 * Hides the dashboard's row of tabs (Following, For you and the rest) while the switch is on,
 * whatever tabs it holds, and the button at its end that edits them.
 *
 * The dashboard's host fragment ([DASHBOARD_HOST]) asks its tab host for the [TAB_LAYOUT] once in
 * its `onViewCreated`, the one call there that takes nothing and answers a [TAB_LAYOUT], and ties it
 * to the pages. `DashboardTabRow.hideRow` gets the row right after it lands and hides it. Nothing in
 * Tumblr sets the row's visibility after that, and the pages behind it keep their own swipe.
 *
 * The button: `onViewCreated` looks up the [EDIT_TABS_ID] view and keeps it in a field of the host,
 * and one other method of the host reads that field, an instance method that takes nothing. It
 * shows the button when Tumblr's own flag says so, sets its tap and may anchor a tip to it, and it
 * runs the first time the dashboard comes up. `DashboardTabRow.skipEditButton` is asked first
 * thing in it: true returns at once, so the button stays hidden as the layout starts it, without a
 * tip pointing at nothing. With the row and the button gone the header closes up round the top bar
 * (or the logo, in the classic header).
 *
 * In Tumblr 47.6.0.109 the row arrives from `TabHostFragment.a5` in `onViewCreated`, kept in v8,
 * and the button's method is `q6`, reading field `y` (2026-12-18). A build where either doesn't fit
 * refuses the patch before any edit.
 */
@Suppress("unused")
val hideDashboardTabRowPatch = bytecodePatch(
    name = "Hide the dashboard tab row",
    description = "Takes the row of tabs off the top of your dashboard. You can still swipe sideways from tab to tab." +
        " Starts off. Turn it on in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideDashboardTabRow")
        requireStatusMethod("dashboardTabRow")
        // Found and checked before any edit, so a refusal leaves the APK as it was.
        hookTabRow(resolveTabRow())
        enableCapability("dashboardTabRow")
        enableStatus("hideDashboardTabRow")
    }
}

/** A call that takes nothing and answers the row of tabs. */
private fun Instruction.getsTabLayout(): Boolean =
    (opcode == Opcode.INVOKE_VIRTUAL || opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
        methodRef()?.let { it.returnType == TAB_LAYOUT && it.parameterTypes.isEmpty() } == true

/** An `sget` of the edit tabs button's view ID. */
private fun Instruction.isEditTabsId(): Boolean =
    opcode == Opcode.SGET && fieldRef()?.let { it.definingClass == VIEW_IDS && it.name == EDIT_TABS_ID } == true

private fun FieldReference.sameField(other: FieldReference): Boolean =
    definingClass == other.definingClass && name == other.name && type == other.type

/**
 * The field of [host] that [made] keeps the edit tabs button in: the view [EDIT_TABS_ID] names,
 * looked up with `findViewById` right after, cast or not, and stored in a field of the host before
 * its register is used for anything else.
 */
internal fun editTabsField(host: ClassDef, made: Method): FieldReference? {
    val body = made.instructionList()
    val id = body.indices.singleOrNull { body[it].isEditTabsId() } ?: return null
    if (body.getOrNull(id + 1)?.methodRef()?.name != "findViewById") return null
    val found = body.getOrNull(id + 2)?.takeIf { it.opcode == Opcode.MOVE_RESULT_OBJECT } as? OneRegisterInstruction ?: return null
    val button = found.registerA
    for (at in id + 3 until body.size) {
        val step = body[at]
        if (step.opcode == Opcode.IPUT_OBJECT && (step as TwoRegisterInstruction).registerA == button) {
            return step.fieldRef()?.takeIf { it.definingClass == host.type }
        }
        if (writesRegister(step, button) && step.opcode != Opcode.CHECK_CAST) return null
    }
    return null
}

internal fun BytecodePatchContext.resolveTabRow(): TabRowSites {
    requireExtensionHook(PATCH, HIDE_TAB_ROW_HOOK)
    requireExtensionHook(PATCH, SKIP_EDIT_TABS_HOOK)
    val host = classDefByOrNull(DASHBOARD_HOST)
    requireShape(PATCH, host != null, "there's no $DASHBOARD_HOST")
    val made = host!!.methods.filter { !it.isStatic() && it.name == "onViewCreated" && it.hasShape(listOf(VIEW, BUNDLE), "V") }
        .only(PATCH, "the dashboard's onViewCreated")
    val body = made.instructionList()
    val asked = body.indices.filter { body[it].getsTabLayout() }.only(PATCH, "the dashboard's call for its row of tabs")
    val landed = body.getOrNull(asked + 1)
    requireShape(PATCH, landed?.opcode == Opcode.MOVE_RESULT_OBJECT, "the dashboard doesn't keep the row of tabs it asks for")
    val tabs = (landed as OneRegisterInstruction).registerA
    val row = asked + 2
    requireShape(PATCH, row < body.size && !made.isJumpTarget(row), "something in the dashboard's onViewCreated jumps past its row of tabs")

    val field = editTabsField(host, made)
    requireShape(PATCH, field != null, "the dashboard doesn't keep its edit tabs button in a field")
    val shower = host.methods.filter { method ->
        method != made && method.instructionList().any { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.sameField(field!!) == true }
    }.only(PATCH, "the dashboard's method that shows its edit tabs button")
    requireShape(PATCH, !shower.isStatic() && shower.hasShape(emptyList(), "V"),
        "the method that shows the edit tabs button takes something or answers something")
    // Kotlin's lateinit check sits between the read and the call, so the call is looked for further on.
    val steps = shower.instructionList()
    val shows = steps.indices.any { at ->
        val held = (steps[at].takeIf { it.opcode == Opcode.IGET_OBJECT && it.fieldRef()?.sameField(field!!) == true } as? TwoRegisterInstruction)
            ?.registerA ?: return@any false
        (at + 1 until steps.size).any { later ->
            steps[later].namedRegisters().firstOrNull() == held && steps[later].methodRef()?.let {
                it.name == "setVisibility" && it.parameterTypes.map(CharSequence::toString) == listOf("I")
            } == true
        }
    }
    requireShape(PATCH, shows, "the method that reads the edit tabs button doesn't set its visibility")
    mutableOf(shower).requireLocals(PATCH, 1)
    return TabRowSites(made, row, tabs, shower)
}

/**
 * Hands the row of tabs to [HIDE_TAB_ROW_HOOK] where it lands, and puts [SKIP_EDIT_TABS_HOOK] in
 * front of the button's method: on true it returns at once, on false it runs as it always did.
 * Borrows v0 there, which holds nothing before the method's own first instruction.
 */
internal fun BytecodePatchContext.hookTabRow(sites: TabRowSites) {
    val tabs = "v${sites.tabs}"
    mutableOf(sites.made).addInstructions(sites.row, "invoke-static/range {$tabs .. $tabs}, $HIDE_TAB_ROW_HOOK")
    val shower = mutableOf(sites.shower)
    val first = shower.getInstruction(0)
    shower.addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $SKIP_EDIT_TABS_HOOK
            move-result v0
            if-eqz v0, :hush_keep
            return-void
        """,
        ExternalLabel("hush_keep", first),
    )
}
