/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patches.pinterest.misc.settings.EXTENSION_ROOT
import app.morphe.util.addInstructionsAtControlFlowLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/*
 * Pinterest's other Save to sheet (#32, #33). The grid in BoardPicker.kt only opens when an
 * experiment is on and you have three boards or fewer. Everyone else gets this one: a search bar,
 * your boards in a list, Profile, then board names Pinterest suggests making, and a Create board
 * button pinned under it all. It's a bottom sheet that opens half way up.
 */

/** The id of Profile's row, which only that list's row types load, next to [COLLAGE_ROW]. */
internal const val PROFILE_ROW = "PROFILE_PINS"

/** The id of the collage drafts' row, the other id the list's row types load. */
internal const val COLLAGE_ROW = "COLLAGE_DRAFTS"

/** The extra the list's fragment reads to open full screen, in its onCreateView only. */
internal const val FULL_SCREEN_EXTRA = "com.pinterest.EXTRA_FULL_SCREEN"

/** The extra the list's fragment reads to open all the way up, where it picks the sheet's state. */
internal const val OPEN_EXPANDED_EXTRA = "com.pinterest.EXTRA_OPEN_EXPANDED"

internal const val BOTTOM_SHEET = "Lcom/google/android/material/bottomsheet/BottomSheetBehavior;"

/** The suggested names' rows going into the list: the [method], the add's [append] index and its [list] register, then the count's [store] and its [count] register. */
internal data class LegacySuggestions(val method: Method, val append: Int, val list: Int, val store: Int, val count: Int)

/** Where the list's sheet gets the state it opens in: the [method], the call's [index], and its [fragment] and [state] registers. */
internal data class LegacySheetState(val method: Method, val index: Int, val fragment: Int, val state: Int)

/** The list's row types: the one getItemViewType(I)I that loads both [PROFILE_ROW] and [COLLAGE_ROW]. */
internal fun legacyBoardRows(what: String): Method =
    methodsWithString(COLLAGE_ROW).filter {
        it.name == "getItemViewType" && it.returnType == "I" && it.parameters() == listOf("I") && PROFILE_ROW in it.strings()
    }.one("$what: board list row types")

/**
 * How many suggested names the list holds: the presenter's own int the row types read and test
 * with if-lez, the one gate in front of the suggested name's row type.
 */
internal fun legacySuggestedCount(rows: Method, what: String): FieldReference {
    val body = rows.instructions()
    return body.indices.mapNotNull { index ->
        val read = body[index]
        val field = (read as? ReferenceInstruction)?.reference as? FieldReference ?: return@mapNotNull null
        val test = body.getOrNull(index + 1) ?: return@mapNotNull null
        if (read.opcode != Opcode.IGET || field.definingClass != rows.definingClass || field.type != "I") return@mapNotNull null
        if (test.opcode != Opcode.IF_LEZ || (test as OneRegisterInstruction).registerA != (read as TwoRegisterInstruction).registerA) {
            return@mapNotNull null
        }
        field
    }.distinctBy { it.toString() }.one("$what: suggested board name count")
}

/**
 * The one place the list's count of suggested names is written, right after those rows go in: the
 * add is the nearest call before the write on the same presenter that hands it a List and answers
 * nothing.
 */
internal fun legacySuggestions(what: String): LegacySuggestions {
    val count = legacySuggestedCount(legacyBoardRows(what), what)
    val writes = mutableListOf<Pair<Method, Int>>()
    classDefForEach { owner ->
        if (owner.type.startsWith(EXTENSION_ROOT)) return@classDefForEach
        for (method in owner.methods) {
            method.instructions().forEachIndexed { index, instruction ->
                if (instruction.opcode == Opcode.IPUT && sameField(instruction, count)) writes += method to index
            }
        }
    }
    val (method, store) = writes.one("$what: suggested board name count write")
    val body = method.instructions()
    val written = body[store] as TwoRegisterInstruction
    val append = (store - 1 downTo 0).firstOrNull { index ->
        val call = body[index]
        val target = (call as? ReferenceInstruction)?.reference as? MethodReference
        call.opcode in VIRTUAL_CALLS && target != null && target.parameters() == listOf("Ljava/util/List;") &&
            target.returnType == "V" && registers(call).firstOrNull() == written.registerB
    } ?: throw PatchException("$what: no list of suggested board names goes into the list before its count")
    val list = registers(body[append])[1]
    return LegacySuggestions(method, append, list, store, written.registerA)
}

/**
 * The list's fragment: the one class whose onCreateView loads [FULL_SCREEN_EXTRA] and makes a
 * [BOTTOM_SHEET] from a view, with the field it keeps that behavior in.
 */
internal fun legacyBoardSheet(what: String): Pair<String, FieldReference> {
    val created = legacyBoardSheetView(what)
    val kept = created.fields().filter { it.definingClass == created.definingClass && it.type == BOTTOM_SHEET }
        .distinctBy { it.toString() }.one("$what: board list sheet")
    return created.definingClass to kept
}

/** The list's fragment's onCreateView, the one that loads [FULL_SCREEN_EXTRA] and makes a [BOTTOM_SHEET] from a view. */
internal fun legacyBoardSheetView(what: String): Method =
    methodsWithString(FULL_SCREEN_EXTRA).filter { method ->
        method.name == "onCreateView" && method.calls().any {
            it.definingClass == BOTTOM_SHEET && it.returnType == BOTTOM_SHEET && it.parameters() == listOf("Landroid/view/View;")
        }
    }.one("$what: board list fragment")

/** The extra the sheet for picking a board's section reads for the state it opens in, in its onCreateView only (14.46.0). */
internal const val SECTION_PICKER_STATE = "com.pinterest.EXTRA_SECTION_PICKER_BOTTOM_SHEET_STATE"

/**
 * The onCreateView of the sheet for picking a board's section, the list Save to sheet's sibling: the
 * one onCreateView answering a View that loads [SECTION_PICKER_STATE].
 */
internal fun sectionPickerView(what: String): Method =
    methodsWithString(SECTION_PICKER_STATE).filter { method ->
        method.name == "onCreateView" && method.returnType == "Landroid/view/View;"
    }.one("$what: board section picker")

/**
 * Hands the view each of [views], a sheet's onCreateView, answers to [hook], in front of every one of
 * its returns. Every one is checked before any changes, and another patch's hook there stays.
 */
internal fun handOverAnswers(what: String, views: List<Method>, hook: String) {
    val answers = views.map { view ->
        val body = view.instructions()
        val returns = body.indices.filter { body[it].opcode == Opcode.RETURN_OBJECT }
        if (returns.isEmpty()) throw PatchException("$what: ${view.definingClass} never answers its view")
        returns.sortedDescending().map { at -> at to (body[at] as OneRegisterInstruction).registerA }
    }
    views.zip(answers).forEach { (view, returns) ->
        val method = mutable(view)
        for ((at, answer) in returns) {
            method.addInstructionsAtControlFlowLabel(at, "invoke-static/range { v$answer .. v$answer }, $hook")
        }
    }
}

/**
 * Where the list's sheet is told which state to open in, once the fragment shows: the one call of
 * a [BOTTOM_SHEET] method taking an int, after [OPEN_EXPANDED_EXTRA] loads, on the behavior the
 * fragment keeps, read from the fragment right before with nothing in between but a null check.
 */
internal fun legacySheetState(what: String): LegacySheetState {
    val (_, kept) = legacyBoardSheet(what)
    val sites = methodsWithString(OPEN_EXPANDED_EXTRA).filter { !it.definingClass.startsWith(EXTENSION_ROOT) }.flatMap { method ->
        val body = method.instructions()
        val after = body.indexOfFirst { it.string() == OPEN_EXPANDED_EXTRA }
        body.indices.filter { index -> index > after }.mapNotNull { index ->
            val call = body[index]
            val target = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            if (call.opcode != Opcode.INVOKE_VIRTUAL || target.definingClass != BOTTOM_SHEET || target.parameters() != listOf("I") ||
                target.returnType != "V") return@mapNotNull null
            val (behavior, state) = registers(call)
            val read = (index - 1 downTo maxOf(0, index - 3)).firstOrNull { at -> sameField(body[at], kept) } ?: return@mapNotNull null
            val got = body[read] as TwoRegisterInstruction
            if (body[read].opcode != Opcode.IGET_OBJECT || got.registerA != behavior) return@mapNotNull null
            val between = (read + 1 until index).map { body[it] }
            if (between.any { it.opcode !in NULL_CHECKS || (it as OneRegisterInstruction).registerA != behavior }) return@mapNotNull null
            LegacySheetState(method, index, got.registerB, state)
        }
    }
    val site = sites.one("$what: board list sheet state")
    if (site.fragment > 15 || site.state > 15) throw PatchException("$what: the sheet state's registers don't fit a short call")
    return site
}

/** A string only a board tap on either Save to sheet loads, beside "is_profile_save". */
internal const val ALREADY_SAVED = "is_already_saved"

internal const val TIME_UNIT = "Ljava/util/concurrent/TimeUnit;"

/** The pause before a board tap's save: the [method], the [index] of the long that sets it, its [register] pair's low half and the [pause] in it. */
internal data class LegacySavePause(val method: Method, val index: Int, val register: Int, val pause: Long)

/**
 * The pause between a board tap on the list Save to sheet opened from a pin and its save (#48): the
 * one long loaded right before a static call that takes it with a TimeUnit, a timer, in the one
 * method that loads both "is_profile_save" and [ALREADY_SAVED] and has one. The grid sheet's board
 * tap loads both strings too and waits for nothing.
 */
internal fun legacySavePause(what: String): LegacySavePause =
    methodsWithString(ALREADY_SAVED).filter { method ->
        !method.definingClass.startsWith(EXTENSION_ROOT) && "is_profile_save" in method.strings()
    }.flatMap { method ->
        val body = method.instructions()
        body.indices.mapNotNull { index ->
            val load = body[index] as? WideLiteralInstruction ?: return@mapNotNull null
            if (body[index].opcode !in WIDE_CONSTANTS) return@mapNotNull null
            val call = body.getOrNull(index + 1) ?: return@mapNotNull null
            val timer = (call as? ReferenceInstruction)?.reference as? MethodReference ?: return@mapNotNull null
            val register = (load as OneRegisterInstruction).registerA
            if (call.opcode !in STATIC_CALLS || timer.parameters().take(2) != listOf("J", TIME_UNIT) ||
                registers(call).take(2) != listOf(register, register + 1)
            ) return@mapNotNull null
            LegacySavePause(method, index, register, load.wideLiteral)
        }
    }.one("$what: pause before a board tap's save")

private val WIDE_CONSTANTS = setOf(Opcode.CONST_WIDE_16, Opcode.CONST_WIDE_32, Opcode.CONST_WIDE)
private val STATIC_CALLS = setOf(Opcode.INVOKE_STATIC, Opcode.INVOKE_STATIC_RANGE)

private val VIRTUAL_CALLS = setOf(Opcode.INVOKE_VIRTUAL, Opcode.INVOKE_VIRTUAL_RANGE, Opcode.INVOKE_INTERFACE, Opcode.INVOKE_INTERFACE_RANGE)
private val NULL_CHECKS = setOf(Opcode.IF_EQZ, Opcode.IF_NEZ)

private fun sameField(instruction: Instruction, field: FieldReference): Boolean =
    ((instruction as? ReferenceInstruction)?.reference as? FieldReference)?.toString() == field.toString()

private fun Instruction.string(): String? =
    ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

private fun registers(instruction: Instruction): List<Int> = when (instruction) {
    is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE,
        instruction.registerF, instruction.registerG).take(instruction.registerCount)
    is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
    else -> emptyList()
}
