/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefByOrNull
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.patch
import app.morphe.patches.pinterest.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.pinterest.misc.extension.enableCapability
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.extension.writeStub
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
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

private const val PATCH = "Expand board list"

internal const val BOARD_SHEET = "$EXTENSION_PACKAGE/ui/BoardSheet;"

/** The material library's bottom sheet behavior, which keeps its name. */
internal const val SHEET_BEHAVIOR = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;"

private const val ARRAY_LIST = "Ljava/util/ArrayList;"

internal const val SAVE_SHEET_HEIGHT_HOOK = "$UI_HOOKS->saveSheetHeight(I)I"
internal const val SAVE_SHEET_VIEW_HOOK = "$UI_HOOKS->saveSheetView(Landroid/view/View;)V"
internal const val BOARD_SHEET_STATE_HOOK = "$UI_HOOKS->boardSheetState(Ljava/lang/Object;I)I"
internal const val BOARD_SAVE_PAUSE_HOOK = "$UI_HOOKS->boardSavePause(J)J"

/**
 * The grid Save to sheet's height answers its percentage through the extension, right before its
 * only return and on every way into it. The extension answers 100 for Full screen, which opens the
 * sheet all the way, and the height it was given otherwise. The sheet's view goes to the extension
 * first thing in its onViewCreated too, where Fit your boards has the sheet rest at its boards'
 * height, through stubs that set the bottom sheet's peek height and the one Pinterest's sheet
 * controller keeps.
 *
 * The list Save to sheet (#33), the one people with more than three boards get, is a bottom sheet
 * Pinterest opens half way up once the fragment shows. The state it's about to get goes through
 * the extension with the fragment, which opens it all the way: as tall as your boards and Profile
 * need, up to the screen, or stretched to the whole screen for Full screen.
 *
 * Save right away (#48): the list sheet opened from a pin waits a fixed pause after a board tap
 * before it sends the save. The pause goes through the extension, which answers none while the
 * switch is on.
 *
 * Board search box: the list sheet has a search field Pinterest shows only to accounts in one
 * experiment, so the switch answers that experiment and hooks nothing in the sheet itself.
 */
@Suppress("unused")
val expandBoardListPatch = patch(
    name = PATCH,
    description = "Opens the Save to sheet all the way up when you save a pin, so more of your boards show " +
        "without dragging it. Board list height picks full screen, just tall enough for your boards or Pinterest's " +
        "own height. The Save " +
        "right away switch skips the short pause Pinterest takes after you tap a board. Board search box brings out " +
        "Pinterest's own search box once you have more than 10 boards. All three switches start off. " +
        "Turn them on in HushPinterest settings > Interface.",
) {
    category("Interface")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("expandBoardList")
        requireStatusMethod("boardListHeight")
        requireStatusMethod("boardSavePause")
        requireStatusMethod("boardSearch")
        val height = mutable(boardPickerHeight(PATCH))
        val (index, answer) = height.instructions().withIndex().filter { (_, instruction) ->
            instruction.opcode == Opcode.RETURN
        }.one("$PATCH: Save to sheet height return")
        val state = legacySheetState(PATCH)
        val created = mutable(boardPickerViewCreated(PATCH))
        val percent = (answer as OneRegisterInstruction).registerA
        height.addInstructionsAtControlFlowLabel(index, """
            invoke-static/range { v$percent .. v$percent }, $SAVE_SHEET_HEIGHT_HOOK
            move-result v$percent
        """)
        // Other patches hand the same view over here too, each a range call on it ahead of Pinterest's code.
        created.addInstructions(0, "invoke-static/range { p1 .. p1 }, $SAVE_SHEET_VIEW_HOOK")
        mutable(state.method).addInstructionsAtControlFlowLabel(state.index, """
            invoke-static { v${state.fragment}, v${state.state} }, $BOARD_SHEET_STATE_HOOK
            move-result v${state.state}
        """)
        enableCapability("boardListHeight")
        optionalTarget(PATCH, "Save right away") {
            val pause = legacySavePause(PATCH)
            val low = pause.register
            mutable(pause.method).addInstructionsAtControlFlowLabel(pause.index + 1, """
                invoke-static/range { v$low .. v${low + 1} }, $BOARD_SAVE_PAUSE_HOOK
                move-result-wide v$low
            """)
            enableCapability("boardSavePause")
        }
        optionalTarget(PATCH, "Board search box") {
            requireExperiment(PATCH, BOARD_SEARCH_EXPERIMENT)
            askExtensionFirstForExperiments()
            enableCapability("boardSearch")
        }
        // Fit your boards moves where the grid sheet rests rather than cutting its height: a sheet
        // cut to its boards had no room to go up when dragged, which Pinterest's sheet takes as a
        // drag down and closes on. A build without these stubs leaves the grid sheet at Pinterest's height.
        optionalTarget(PATCH, "Fit your boards on the grid sheet") {
            val peek = sheetPeek()
            writeStub(BOARD_SHEET, "peekOf", 2, """
                check-cast p0, $SHEET_BEHAVIOR
                invoke-virtual { p0 }, ${peek.getter.smali()}
                move-result v0
                return v0
            """)
            // The controller's own peek follows, as Pinterest's own clamp does, since the controller
            // hands it back to the behavior once the sheet is dragged all the way up.
            writeStub(BOARD_SHEET, "peekTo", 7, """
                check-cast p0, $SHEET_BEHAVIOR
                invoke-virtual { p0, p1 }, ${peek.setter.smali()}
                iget-object v0, p0, ${peek.callbacks.smali()}
                if-eqz v0, :hush_peek_kept
                invoke-virtual { v0 }, $ARRAY_LIST->size()I
                move-result v1
                const/4 v2, 0x0
                :hush_peek_next
                if-ge v2, v1, :hush_peek_kept
                invoke-virtual { v0, v2 }, $ARRAY_LIST->get(I)Ljava/lang/Object;
                move-result-object v3
                instance-of v4, v3, ${peek.callback}
                if-eqz v4, :hush_peek_skip
                check-cast v3, ${peek.callback}
                iget-object v3, v3, ${peek.controller.smali()}
                if-eqz v3, :hush_peek_skip
                iput p1, v3, ${peek.kept.smali()}
                :hush_peek_skip
                add-int/lit8 v2, v2, 0x1
                goto :hush_peek_next
                :hush_peek_kept
                return-void
            """)
        }
        enableStatus("expandBoardList")
    }
}

private fun FieldReference.smali() = "$definingClass->$name:$type"
private fun MethodReference.smali() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"
private val com.android.tools.smali.dexlib2.iface.instruction.Instruction.fieldRef
    get() = (this as? ReferenceInstruction)?.reference as? FieldReference

/**
 * What Fit your boards moves the grid Save to sheet's resting height with, found by shape.
 *
 * @property getter the bottom sheet behavior's peek height getter, and [setter] its setter
 * @property callbacks the behavior's list of callbacks, where the sheet controller's own sits
 * @property callback that callback's class, and [controller] its field holding the controller
 * @property kept the controller's own peek height, which it hands the setter again when the sheet
 *   is dragged all the way up
 */
internal class SheetPeek(
    val getter: MethodReference,
    val setter: MethodReference,
    val callbacks: FieldReference,
    val callback: String,
    val controller: FieldReference,
    val kept: FieldReference,
)

/** Finds and checks every part of [SheetPeek]. Throws naming the part that isn't there exactly once. */
internal fun sheetPeek(): SheetPeek {
    val behavior = classDefByOrNull(SHEET_BEHAVIOR) ?: throw PatchException("$PATCH: no $SHEET_BEHAVIOR")
    fun Method.setsPeek() = calls().any { it.definingClass == SHEET_BEHAVIOR && it.parameters() == listOf("I") && it.returnType == "V" }
    // Pinterest's sheet controller puts its peek height back with a static helper taking only itself:
    // it reads its own int and hands it to the behavior's setter.
    val restores = mutableListOf<Method>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT) || owner.type == SHEET_BEHAVIOR) return@classDefForEach
        owner.methods.filterTo(restores) { method ->
            AccessFlags.STATIC.isSet(method.accessFlags) && method.returnType == "V" && method.parameters() == listOf(owner.type) &&
                method.setsPeek() && method.fields().any { it.definingClass == owner.type && it.type == "I" }
        }
    }
    val restore = restores.one("$PATCH: sheet controller's peek restore")
    val holder = classDefByOrNull(restore.definingClass) ?: throw PatchException("$PATCH: no sheet controller ${restore.definingClass}")
    val setter = restore.calls().filter { it.definingClass == SHEET_BEHAVIOR && it.parameters() == listOf("I") && it.returnType == "V" }
        .distinctBy { it.name }.one("$PATCH: bottom sheet peek setter")
    val kept = restore.instructions().filter { it.opcode == Opcode.IGET }.mapNotNull { it.fieldRef }
        .filter { it.definingClass == holder.type && it.type == "I" }.distinctBy { it.name }.one("$PATCH: sheet controller's peek")
    // The getter the controller asks: the behavior's int getter reading what the setter writes.
    val written = behavior.methods.filter { it.name == setter.name && it.parameters() == listOf("I") && it.returnType == "V" }
        .one("$PATCH: bottom sheet peek setter body").instructions().filter { it.opcode == Opcode.IPUT }
        .mapNotNull { it.fieldRef }.filter { it.definingClass == SHEET_BEHAVIOR }.map { it.name }.toSet()
    val getter = holder.methods.flatMap { it.calls() }
        .filter { it.definingClass == SHEET_BEHAVIOR && it.parameterTypes.isEmpty() && it.returnType == "I" }.distinctBy { it.name }
        .filter { call ->
            behavior.methods.any { own ->
                own.name == call.name && own.parameterTypes.isEmpty() && own.returnType == "I" &&
                    own.instructions().any { it.opcode == Opcode.IGET && it.fieldRef?.let { read -> read.definingClass == SHEET_BEHAVIOR && read.name in written } == true }
            }
        }.one("$PATCH: bottom sheet peek getter")
    val callbacks = holder.methods.flatMap { it.fields() }.filter { it.definingClass == SHEET_BEHAVIOR && it.type == ARRAY_LIST }
        .distinctBy { it.name }.one("$PATCH: bottom sheet callbacks")
    // The controller's callback: the class of one of its fields that holds the controller back, of a
    // type the behavior takes callbacks as.
    val callback = holder.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) }.mapNotNull { classDefByOrNull(it.type) }
        .filter { type -> type.fields.any { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == holder.type } }
        .filter { type -> behavior.methods.any { it.parameters() == listOf(type.superclass) } }
        .distinctBy { it.type }.one("$PATCH: sheet controller's callback")
    val controller = callback.fields.filter { !AccessFlags.STATIC.isSet(it.accessFlags) && it.type == holder.type }
        .one("$PATCH: the callback's sheet controller")

    val public = { flags: Int -> AccessFlags.PUBLIC.isSet(flags) }
    for (owner in listOf(behavior, holder, callback)) {
        if (!public(owner.accessFlags)) throw PatchException("$PATCH: ${owner.type} isn't public")
    }
    for (call in listOf(setter, getter)) {
        val own = behavior.methods.single { it.name == call.name && it.parameters() == call.parameters() && it.returnType == call.returnType }
        if (!public(own.accessFlags) || AccessFlags.STATIC.isSet(own.accessFlags)) throw PatchException("$PATCH: $SHEET_BEHAVIOR->${call.name} isn't public")
    }
    for ((owner, field) in listOf(behavior to callbacks, holder to kept, callback to controller)) {
        val own = owner.fields.singleOrNull { it.name == field.name && it.type == field.type }
        if (own == null || !public(own.accessFlags)) throw PatchException("$PATCH: ${owner.type}->${field.name} isn't public")
    }
    return SheetPeek(getter, setter, callbacks, callback.type, controller, kept)
}
