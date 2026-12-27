/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ui

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.BuilderSwitchPayload
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** The Save to sheet a pin opens when you save it (#32, #33, #48), in each declared APK. */
@Category(FixtureTests::class)
class BoardPickerFixtureTest {
    @Test
    fun `each declared APK hands the suggested board and the sheet's height to the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = boardPickerClasses(build).values.toList()
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val add = context.asCurrent { suggestedBoardAdd("test") }
            val height = context.asCurrent { boardPickerHeight("test") }
            val addBefore = original(classes, add.method)
            val heightBefore = original(classes, height)
            val createdBefore = original(classes, context.asCurrent { boardPickerViewCreated("test") })
            hideSuggestedBoardsPatch.execute(context)
            expandBoardListPatch.execute(context)
            for (name in listOf("hideSuggestedBoards", "suggestedBoards", "expandBoardList", "boardListHeight", "boardSavePause")) {
                assertEquals("${build.name}: $name", 1, flag(context, name))
            }

            // The add becomes the hook on the same list and cell, and nothing else in the loader moves.
            val loader = patched(context, addBefore)
            val hook = loader[add.index]
            assertEquals(build.name, Opcode.INVOKE_STATIC, hook.opcode)
            assertEquals(build.name, SUGGESTED_BOARD_HOOK, (hook as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the list, then the cell", listOf(add.list, add.board),
                (hook as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
            assertEquals(build.name, 2, hook.registerCount)
            assertEquals("${build.name}: one call swapped for another", addBefore.instructions().map { it.opcode }
                .toMutableList().also { it[add.index] = Opcode.INVOKE_STATIC }, loader.map { it.opcode })
            assertEquals("${build.name}: the cell is built once and added once", 1,
                loader.count { (it as? ReferenceInstruction)?.reference?.toString() == SUGGESTED_BOARD_HOOK })

            // The height goes through the extension right before its only return, and whatever led to
            // the return leads to the hook now.
            val body = patched(context, heightBefore)
            assertEquals(build.name, heightBefore.instructions().size + 2, body.size)
            val returns = body.withIndex().filter { it.value.opcode == Opcode.RETURN }
            assertEquals(build.name, 1, returns.size)
            val at = returns.single().index
            val percent = (body[at] as OneRegisterInstruction).registerA
            val ask = body[at - 2]
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, ask.opcode)
            assertEquals(build.name, SAVE_SHEET_HEIGHT_HOOK, (ask as ReferenceInstruction).reference.toString())
            assertEquals(build.name, percent, (ask as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, ask.registerCount)
            assertEquals(build.name, Opcode.MOVE_RESULT, body[at - 1].opcode)
            assertEquals("${build.name}: the answer goes back where the percentage was", percent, (body[at - 1] as OneRegisterInstruction).registerA)

            // The sheet's view goes over first thing in its onViewCreated, for Fit your boards, and nothing else moves.
            val created = patched(context, createdBefore)
            assertEquals(build.name, createdBefore.instructions().map { it.opcode }, created.drop(1).map { it.opcode })
            val handed = created.first()
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, handed.opcode)
            assertEquals(build.name, SAVE_SHEET_VIEW_HOOK, (handed as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the view onViewCreated gets", createdBefore.implementation!!.registerCount - 2,
                (handed as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, handed.registerCount)
        }
    }

    @Test
    fun `each declared APK hands the list sheet's suggested names, their count and its opening state to the extension`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = boardPickerClasses(build).values.toList()
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            val names = context.asCurrent { legacySuggestions("test") }
            val state = context.asCurrent { legacySheetState("test") }
            val (fragment, _) = context.asCurrent { legacyBoardSheet("test") }
            val pause = context.asCurrent { legacySavePause("test") }
            val namesBefore = original(classes, names.method)
            val stateBefore = original(classes, state.method)
            val pauseBefore = original(classes, pause.method)
            assertTrue("${build.name}: the names go in before their count", names.append < names.store)
            hideSuggestedBoardsPatch.execute(context)
            expandBoardListPatch.execute(context)

            // The names list goes to the extension right before it's added, and the count right before it's kept.
            val loader = patched(context, namesBefore)
            assertEquals(build.name, namesBefore.instructions().count { it.opcode != Opcode.NOP } + 3, loader.count { it.opcode != Opcode.NOP })
            val clear = loader[names.append]
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, clear.opcode)
            assertEquals(build.name, SUGGESTED_BOARD_NAMES_HOOK, (clear as ReferenceInstruction).reference.toString())
            assertEquals(build.name, names.list, (clear as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, 1, clear.registerCount)
            assertEquals("${build.name}: the add itself stays", render(namesBefore.instructions()[names.append]), render(loader[names.append + 1]))
            val count = loader[names.store + 1]
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, count.opcode)
            assertEquals(build.name, SUGGESTED_BOARD_NAME_COUNT_HOOK, (count as ReferenceInstruction).reference.toString())
            assertEquals(build.name, names.count, (count as RegisterRangeInstruction).startRegister)
            assertEquals(build.name, Opcode.MOVE_RESULT, loader[names.store + 2].opcode)
            assertEquals(build.name, names.count, (loader[names.store + 2] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: the count is kept as before", render(namesBefore.instructions()[names.store]), render(loader[names.store + 3]))
            assertEquals("${build.name}: nothing else in the loader moves", namesBefore.instructions().filter { it.opcode != Opcode.NOP }.map { render(it) },
                loader.filterIndexed { at, it -> at != names.append && at !in names.store + 1..names.store + 2 && it.opcode != Opcode.NOP }
                    .map { render(it) })
            assertTrue("${build.name}: nothing lands past the hooks", landings(loader).none { it == names.append + 1 || it == names.store + 3 })

            // The state goes to the extension with the fragment right before the sheet is told it.
            val opener = patched(context, stateBefore)
            assertEquals(build.name, stateBefore.instructions().count { it.opcode != Opcode.NOP } + 2, opener.count { it.opcode != Opcode.NOP })
            val ask = opener[state.index]
            assertEquals(build.name, Opcode.INVOKE_STATIC, ask.opcode)
            assertEquals(build.name, BOARD_SHEET_STATE_HOOK, (ask as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: the fragment, then the state", listOf(state.fragment, state.state),
                (ask as FiveRegisterInstruction).let { listOf(it.registerC, it.registerD) })
            assertEquals(build.name, Opcode.MOVE_RESULT, opener[state.index + 1].opcode)
            assertEquals(build.name, state.state, (opener[state.index + 1] as OneRegisterInstruction).registerA)
            val told = opener[state.index + 2]
            assertEquals("${build.name}: the sheet is told the answer", render(stateBefore.instructions()[state.index]), render(told))
            assertTrue("${build.name}: nothing lands past the hook", landings(opener).none { it == state.index + 2 })
            assertTrue("${build.name}: the fragment register holds the list's fragment",
                stateBefore.instructions().take(state.index).any { (it as? ReferenceInstruction)?.reference?.toString() == fragment })

            // #48: the pause before a board tap's save goes to the extension between the long that
            // sets it and the timer that waits it out.
            val stock = pauseBefore.instructions()
            val wait = stock[pause.index] as WideLiteralInstruction
            assertEquals("${build.name}: the pause is the long the stock body loads", wait.wideLiteral, pause.pause)
            assertTrue("${build.name}: Pinterest waits before it saves", pause.pause > 0)
            assertEquals("${build.name}: the long's low half", (wait as OneRegisterInstruction).registerA, pause.register)
            val saver = patched(context, pauseBefore)
            assertEquals(build.name, stock.count { it.opcode != Opcode.NOP } + 2, saver.count { it.opcode != Opcode.NOP })
            assertEquals("${build.name}: the long stays", render(stock[pause.index]), render(saver[pause.index]))
            val pauseHook = saver[pause.index + 1]
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, pauseHook.opcode)
            assertEquals(build.name, BOARD_SAVE_PAUSE_HOOK, (pauseHook as ReferenceInstruction).reference.toString())
            assertEquals("${build.name}: both halves of the long", listOf(pause.register, 2),
                (pauseHook as RegisterRangeInstruction).let { listOf(it.startRegister, it.registerCount) })
            assertEquals(build.name, Opcode.MOVE_RESULT_WIDE, saver[pause.index + 2].opcode)
            assertEquals("${build.name}: the answer goes back where the pause was", pause.register,
                (saver[pause.index + 2] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: the timer still runs, with the answer", render(stock[pause.index + 1]), render(saver[pause.index + 3]))
            assertEquals("${build.name}: nothing else in the tap moves", stock.filter { it.opcode != Opcode.NOP }.map { render(it) },
                saver.filterIndexed { at, it -> at !in pause.index + 1..pause.index + 2 && it.opcode != Opcode.NOP }.map { render(it) })
            assertTrue("${build.name}: nothing lands past the hook", landings(saver).none { it == pause.index + 3 })
        }
    }

    /**
     * Fit your boards on the grid sheet sets where it rests: the stubs read and set the bottom
     * sheet's peek height, and set the one Pinterest's sheet controller keeps, through the
     * controller's callback among the behavior's. Without that callback the sheet still expands and
     * the stubs stay as they were, which leaves the grid sheet at Pinterest's height.
     */
    @Test
    fun `each declared APK lets Fit your boards set where the grid sheet rests`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = boardPickerClasses(build) + FixtureDex.classesWhere(build, { true }) { method ->
                method.instructions().any { (it as? ReferenceInstruction)?.reference?.toString()?.contains(SHEET_BEHAVIOR) == true }
            }.associateBy { it.type }
            val context = PatchContexts.of(ExtensionDex.classes() + classes.values)
            val peek = context.asCurrent { sheetPeek() }
            expandBoardListPatch.execute(context)
            assertEquals(build.name, 1, flag(context, "boardListHeight"))
            fun refs(context: TestPatchContext, name: String) = context.mutableClassDefBy(BOARD_SHEET).methods.single { it.name == name }
                .implementation!!.instructions.mapNotNull { (it as? ReferenceInstruction)?.reference?.toString() }
            assertEquals(build.name, listOf(SHEET_BEHAVIOR, "$SHEET_BEHAVIOR->${peek.getter.name}()I"), refs(context, "peekOf"))
            val set = refs(context, "peekTo")
            for (part in listOf("$SHEET_BEHAVIOR->${peek.setter.name}(I)V", "$SHEET_BEHAVIOR->${peek.callbacks.name}:Ljava/util/ArrayList;",
                peek.callback, "${peek.callback}->${peek.controller.name}:${peek.controller.type}", "${peek.kept.definingClass}->${peek.kept.name}:I")) {
                assertTrue("${build.name}: $part in $set", part in set)
            }
            println("${build.name}: peek ${peek.getter.name}/${peek.setter.name}, callbacks ${peek.callbacks.name}, " +
                "controller ${peek.kept.definingClass}->${peek.kept.name} through ${peek.callback}")

            val without = PatchContexts.of(ExtensionDex.classes() + classes.values.filter { it.type != peek.callback })
            expandBoardListPatch.execute(without)
            assertEquals(build.name, 1, flag(without, "boardListHeight"))
            assertTrue(build.name, refs(without, "peekOf").none { SHEET_BEHAVIOR in it })
            assertTrue(build.name, refs(without, "peekTo").none { SHEET_BEHAVIOR in it })
        }
    }

    @Test
    fun `without the pause the sheet still expands and Save right away stays off`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = boardPickerClasses(build)
        val pause = PatchContexts.of(ExtensionDex.classes() + classes.values).asCurrent { legacySavePause("test") }
        val input = ExtensionDex.classes() + classes.values.map { owner -> if (owner.type != pause.method.definingClass) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == pause.method.name && it.parameterTypes == pause.method.parameterTypes }) }
        val context = PatchContexts.of(input)
        expandBoardListPatch.execute(context)
        assertEquals(1, flag(context, "expandBoardList"))
        assertEquals(1, flag(context, "boardListHeight"))
        assertEquals("no pause hooked, so its switch stays hidden", 0, flag(context, "boardSavePause"))
    }

    /**
     * Board search box: the list sheet asks one experiment for its search field, so the switch comes
     * with the shared ask in the group lookup. Without the lookup, or once nothing but the list of
     * experiment names holds this one, only that switch is left out.
     */
    @Test
    fun `each declared APK offers the board search box only while Pinterest asks for its experiment`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = boardPickerClasses(build) + FixtureDex.classesWhere(build, { true }) { method ->
                method.strings().let { EXPERIMENT_ACTIVATED in it || BOARD_SEARCH_EXPERIMENT in it }
            }.associateBy { it.type }
            fun patchedWithout(dropped: (Method) -> Boolean): TestPatchContext {
                val input = classes.values.map { owner -> if (owner.methods.none(dropped)) owner else
                    ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                        owner.annotations, owner.fields, owner.methods.filterNot(dropped)) }
                return PatchContexts.of(ExtensionDex.classes() + input).also { expandBoardListPatch.execute(it) }
            }
            val whole = patchedWithout { false }
            assertEquals(build.name, 1, flag(whole, "boardSearch"))
            val first = whole.asCurrent { mutable(experimentGroupLookup()) }.implementation!!.instructions.first()
            assertEquals(build.name, EXPERIMENT_HOOK, (first as ReferenceInstruction).reference.toString())
            for ((reason, context) in listOf(
                "no lookup" to patchedWithout { EXPERIMENT_ACTIVATED in it.strings() },
                "no reader" to patchedWithout { it.name != "<clinit>" && BOARD_SEARCH_EXPERIMENT in it.strings() },
            )) {
                assertEquals("${build.name}, $reason", 0, flag(context, "boardSearch"))
                assertEquals("${build.name}, $reason: the sheet still expands", 1, flag(context, "expandBoardList"))
            }
        }
    }

    @Test
    fun `a missing model, sheet or status stub refuses with the sheet untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = boardPickerClasses(build)
        val extension = ExtensionDex.classes()
        val probe = PatchContexts.of(extension + classes.values)
        val model = probe.asCurrent { suggestedBoardModel("test") }
        val picker = probe.asCurrent { boardPicker("test") }.type
        val loader = probe.asCurrent { suggestedBoardAdd("test") }.method.definingClass
        val rows = probe.asCurrent { legacyBoardRows("test") }.definingClass
        val names = probe.asCurrent { legacySuggestions("test") }.method.definingClass
        val (fragment, _) = probe.asCurrent { legacyBoardSheet("test") }
        val opener = probe.asCurrent { legacySheetState("test") }.method.definingClass
        fun without(stub: String) = classes.values + extension.map { owner -> if (owner.type != SETTINGS_STATUS) owner else
            ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                owner.annotations, owner.fields, owner.methods.filterNot { it.name == stub }) }
        fun dropping(type: String) = extension + classes.values.filter { it.type != type }
        val noModel = Triple("missing suggested board model", dropping(model), "suggested board model: expected one exact target, found 0")
        val patches = listOf(
            Triple(hideSuggestedBoardsPatch, listOf("hideSuggestedBoards", "suggestedBoards"),
                listOf(noModel, Triple("missing cell loader", dropping(loader), "suggested board add: expected one exact target, found 0"),
                    Triple("missing list sheet rows", dropping(rows), "board list row types: expected one exact target, found 0"),
                    Triple("missing list sheet loader", dropping(names), "suggested board name count write: expected one exact target, found 0"))),
            Triple(expandBoardListPatch, listOf("expandBoardList", "boardListHeight", "boardSavePause", "boardSearch"),
                listOf(noModel, Triple("missing Save to sheet", dropping(picker), "Save to sheet: expected one exact target, found 0"),
                    Triple("missing list sheet fragment", dropping(fragment), "board list fragment: expected one exact target, found 0"),
                    Triple("missing list sheet opener", dropping(opener), "board list sheet state: expected one exact target, found 0"))),
        )
        for ((patch, flags, cases) in patches) {
            val stubCases = flags.map { Triple("missing $it stub", without(it), it) }
            for ((reason, input, message) in cases + stubCases) {
                val context = PatchContexts.of(input)
                val thrown = assertThrows(reason, PatchException::class.java) { patch.execute(context) }
                assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
                for (name in flags) {
                    if (context.mutableClassDefBy(SETTINGS_STATUS).methods.any { it.name == name }) {
                        assertEquals("$reason left $name set", 0, flag(context, name))
                    }
                }
                for (owner in classes.values.filter { kept -> input.any { it.type == kept.type } }) {
                    for (method in owner.methods.filter { it.implementation != null }) {
                        assertEquals("$reason changed ${owner.type}->${method.name}", method.instructions().map { it.opcode },
                            patched(context, method).map { it.opcode })
                    }
                }
            }
        }
    }

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun original(classes: List<ClassDef>, method: Method) = classes.single { it.type == method.definingClass }.methods.single {
        it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
    }

    private fun patched(context: TestPatchContext, method: Method) = context.mutable(method).implementation!!.instructions.toList()

    /** An instruction without its branch offsets, a widened goto read as a goto. */
    private fun render(instruction: Instruction): String = buildString {
        append(if (instruction.opcode == Opcode.GOTO_16 || instruction.opcode == Opcode.GOTO_32) Opcode.GOTO else instruction.opcode)
        (instruction as? ReferenceInstruction)?.let { append(' ').append(it.reference) }
        when (instruction) {
            is FiveRegisterInstruction -> append(listOf(instruction.registerC, instruction.registerD, instruction.registerE,
                instruction.registerF, instruction.registerG).take(instruction.registerCount))
            is RegisterRangeInstruction -> append(" v${instruction.startRegister}+${instruction.registerCount}")
            is TwoRegisterInstruction -> append(" v${instruction.registerA} v${instruction.registerB}")
            is OneRegisterInstruction -> append(" v${instruction.registerA}")
        }
    }

    /** Where every branch and switch case in a patched body lands, by index. */
    private fun landings(body: List<Instruction>): List<Int> = body.flatMap { instruction ->
        when (instruction) {
            is BuilderOffsetInstruction -> listOf(instruction.target.location.index)
            is BuilderSwitchPayload -> instruction.switchElements.map { it.target.location.index }
            else -> emptyList()
        }
    }
}

/**
 * The Save to sheet's classes in [build], by type: the suggested board's model and every class that
 * builds one, the heights a sheet opens at, and the lists and the classes those are built on, as far
 * as the APK carries them.
 */
internal fun boardPickerClasses(build: File): Map<String, ClassDef> {
    val found = FixtureDex.classesWhere(build, { true }) { method ->
        method.name == "toString" && method.strings().any { it.startsWith(SUGGESTED_BOARD_STATE) || it.startsWith(SHEET_HEIGHT_STATE) }
    }.associateBy { it.type }.toMutableMap()
    val models = found.values.filter { owner -> owner.methods.any { method -> method.strings().any { it.startsWith(SUGGESTED_BOARD_STATE) } } }
        .map { it.type }.toSet()
    check(models.isNotEmpty()) { "${build.name}: no suggested board model" }
    FixtureDex.classesWhere(build, { true }) { method ->
        method.instructions().any { it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type in models }
    }.forEach { found[it.type] = it }
    val lists = found.values.flatMap { it.methods }.flatMap { method -> method.instructions() }
        .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.takeIf { call -> call.name == "add" }?.definingClass }
        .toSet()
    var wanted = lists - found.keys
    while (wanted.isNotEmpty()) {
        val loaded = FixtureDex.classes(build, wanted)
        found += loaded
        wanted = loaded.values.flatMap { listOfNotNull(it.superclass) + it.interfaces }.toSet() - found.keys
    }
    // The list sheet (#32, #33): every class loading its row ids or its extras or a board tap's
    // already-saved flag (#48), then whatever writes the count of suggested names its row types read.
    val legacy = setOf(COLLAGE_ROW, FULL_SCREEN_EXTRA, OPEN_EXPANDED_EXTRA, ALREADY_SAVED)
    FixtureDex.classesWhere(build, { true }) { method -> method.strings().any { it in legacy } }.forEach { found[it.type] = it }
    val count = legacySuggestedCount(PatchContexts.of(found.values.toList()).asCurrent { legacyBoardRows(build.name) }, build.name).toString()
    FixtureDex.classesWhere(build, { true }) { method ->
        method.instructions().any { it.opcode == Opcode.IPUT && (it as ReferenceInstruction).reference.toString() == count }
    }.forEach { found[it.type] = it }
    return found
}
