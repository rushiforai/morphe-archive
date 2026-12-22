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
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/** The players Pinterest makes for its save chime, and its helper for a save into a board, in each declared APK. */
@Category(FixtureTests::class)
class SaveSoundFixtureTest {
    @Test
    fun `each declared APK hands every player for the save chime to the extension and no other sound`() {
        for (build in Fixtures.declaredBuilds()) {
            val classes = read(build)
            val clean = players(classes)
            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            customSaveSoundPatch.execute(context)
            for (flag in SAVE_SOUND_FLAGS) assertEquals("${build.name}: $flag", 1, flag(context, flag))

            var hooked = 0
            var tapped = 0
            val hookedIn = mutableListOf<String>()
            for ((method, sounds) in clean) {
                val before = method.implementation!!.instructions.toList()
                val after = patched(context, method)
                assertEquals("${build.name}: ${method.name} keeps its length", before.size, after.size)
                for ((index, sound) in sounds) {
                    val call = after[index] as FiveRegisterInstruction
                    val was = before[index] as FiveRegisterInstruction
                    assertEquals("${build.name}: ${method.name} keeps the context register", was.registerC, call.registerC)
                    assertEquals("${build.name}: ${method.name} keeps the sound register", was.registerD, call.registerD)
                    assertEquals(build.name, Opcode.MOVE_RESULT_OBJECT, after[index + 1].opcode)
                    val target = (call as ReferenceInstruction).reference.toString()
                    val where = "${method.definingClass}->${method.name}"
                    when {
                        sound == "button_click_5" || sound == "success_2" && method.name == "onEventMainThread" -> {
                            assertEquals("${build.name}: the $sound played at the tap in $where", SAVE_TAP_SOUND_HOOK, target)
                            tapped++
                        }
                        sound == "success_2" -> {
                            assertEquals("${build.name}: the save chime in $where", SAVE_SOUND_HOOK, target)
                            hooked++
                            hookedIn += where
                        }
                        else -> assertEquals("${build.name}: $sound in $where stays Pinterest's", CREATE, target)
                    }
                }
                val rest = before.indices.filter { index -> sounds.none { it.first == index } }
                assertEquals("${build.name}: the rest of ${method.name} is unchanged", rest.map { before[it].opcode }, rest.map { after[it].opcode })
            }
            // #63: the 14.46.0 dex makes the chime's player in five places. Both pin pages' save
            // callbacks and the shared sound player play it as a save lands or a board is picked.
            // The two pin page fragments' save events play it as Save is tapped, before the save
            // lands, like the tap sound in the shared player and both fragments' own players.
            assertEquals("${build.name}: save chimes hooked", 3, hooked)
            assertEquals("${build.name}: sounds at the tap hooked", 5, tapped)
            for (presenter in listOf(ORGANIC_PRESENTER, PROMOTED_PRESENTER)) {
                assertEquals("${build.name}: $presenter", 1, hookedIn.count { it == "$presenter->repinToBoard\$lambda\$2" })
            }
            assertEquals("${build.name}: other sounds left alone", 1,
                clean.values.sumOf { sounds -> sounds.count { it.second != "success_2" && it.second != "button_click_5" } })
            val check = assertBoardClickHooked(build.name, classes, context)
            assertOneTapHooked(build.name, classes, context, check)
            assertPickersHooked(build.name, classes, context)
            assertTapsSilenced(build.name, classes, context, soundSetting(classes, check))
        }
    }

    /** Pinterest's sound setting: the first static call its sound [check] makes. */
    private fun soundSetting(classes: List<ClassDef>, check: MethodReference): String =
        classes.flatMap { it.methods }.single { it.toString() == check.toString() }.implementation!!.instructions
            .first { it.opcode == Opcode.INVOKE_STATIC }.let { (it as ReferenceInstruction).reference.toString() }

    /**
     * #67: every Save button on a board tab is handed over right before it gets its tap, a save it
     * starts first asks Pinterest's sound [setting] and hands the answer over, and each sheet a
     * board or its section is picked on hands its view over once it's built. The rest is unchanged.
     */
    private fun assertTapsSilenced(name: String, classes: List<ClassDef>, context: TestPatchContext, setting: String) {
        val stock = PatchContexts.of(ExtensionDex.classes() + classes)
        val buttons = stock.asCurrent { boardTabSaveButtons("test") }
        // 14.47.0: two on the pin cell, one on the carousel and one on the video cell.
        assertEquals("$name: Save buttons on a board tab", 4, buttons.size)
        for ((method, taps) in buttons.groupBy { it.method }) {
            val before = method.instructions()
            val after = patched(context, method)
            val hooks = after.indices.filter { target(after[it]) == SAVE_BUTTON_TAP_HOOK }
            assertEquals("$name: $method", taps.size, hooks.size)
            for ((hook, tap) in hooks.zip(taps.sortedBy { it.index })) {
                assertEquals("$name: the Save button goes over", tap.button, (after[hook] as RegisterRangeInstruction).startRegister)
                assertEquals(name, 1, (after[hook] as RegisterRangeInstruction).registerCount)
                assertEquals("$name: right before its tap listener", before[tap.index].render(), after[hook + 1].render())
            }
            assertEquals("$name: the rest of $method is unchanged", before.plain(), after.filterIndexed { at, _ -> at !in hooks }.plain())
        }

        val save = stock.asCurrent { boardTabSave("test") }
        val before = save.method.instructions()
        val after = patched(context, save.method)
        assertEquals("$name: the save asks Pinterest's sound setting", setting, target(after[save.index]))
        assertEquals(name, Opcode.MOVE_RESULT, after[save.index + 1].opcode)
        assertEquals(name, save.saved, (after[save.index + 1] as OneRegisterInstruction).registerA)
        val hook = after[save.index + 2] as FiveRegisterInstruction
        assertEquals(name, BOARD_TAB_SAVE_HOOK, target(after[save.index + 2]))
        assertEquals("$name: the hook takes the answer", listOf(1, save.saved), listOf(hook.registerCount, hook.registerC))
        val back = after[save.index + 3]
        assertEquals("$name: the register says not saved again", listOf(Opcode.CONST_4, save.saved, 0),
            listOf(back.opcode, (back as OneRegisterInstruction).registerA, (back as NarrowLiteralInstruction).narrowLiteral))
        assertEquals("$name: the rest of the save is unchanged", before.plain(),
            (after.take(save.index) + after.drop(save.index + 4)).plain())
        for ((from, to) in stockLandings(save.method)) {
            if (before[from].opcode == Opcode.FILL_ARRAY_DATA) continue
            val branch = after[if (from >= save.index) from + 4 else from] as BuilderOffsetInstruction
            assertEquals("$name: the branch at $from still lands on its instruction, a save's on the hook",
                if (to > save.index) to + 4 else to, branch.target.location.index)
        }

        val grid = stock.asCurrent { boardPickerViewCreated("test") }
        val views = listOf(stock.asCurrent { legacyBoardSheetView("test") }, stock.asCurrent { sectionPickerView("test") })
        assertEquals("$name: three sheets of their own", 3, (views + grid).map { it.definingClass }.toSet().size)
        views.forEach { assertAnswersSilenced(name, it, context) }
        val created = patched(context, grid)
        assertEquals("$name: $grid", SILENT_SHEET_HOOK, target(created[0]))
        assertEquals("$name: the sheet's view", grid.implementation!!.registerCount - 2, (created[0] as RegisterRangeInstruction).startRegister)
        assertEquals(name, 1, (created[0] as RegisterRangeInstruction).registerCount)
        assertEquals("$name: the rest of $grid is unchanged", grid.instructions().plain(), created.drop(1).plain())
    }

    /** A sheet's onCreateView hands the view it answers over right before each return, and a branch onto a return runs the hook. */
    private fun assertAnswersSilenced(name: String, view: Method, context: TestPatchContext) {
        val before = view.instructions()
        val after = patched(context, view)
        val hooks = after.indices.filter { target(after[it]) == SILENT_SHEET_HOOK }
        assertEquals("$name: $view", before.count { it.opcode == Opcode.RETURN_OBJECT }, hooks.size)
        assertTrue("$name: $view answers its view", hooks.isNotEmpty())
        for (at in hooks) {
            assertEquals("$name: right before a return in $view", Opcode.RETURN_OBJECT, after[at + 1].opcode)
            assertEquals("$name: the view $view answers", (after[at + 1] as OneRegisterInstruction).registerA,
                (after[at] as RegisterRangeInstruction).startRegister)
            assertEquals(name, 1, (after[at] as RegisterRangeInstruction).registerCount)
        }
        for (branch in after.filterIsInstance<BuilderOffsetInstruction>()) {
            assertTrue("$name: a branch in $view skips the hook", branch.target.location.index - 1 !in hooks)
        }
        assertEquals("$name: the rest of $view is unchanged", before.plain(), after.filterIndexed { at, _ -> at !in hooks }.plain())
    }

    /** What a body does, without the nops that only align a payload and with every goto width read as one. */
    private fun List<Instruction>.plain() = filter { it.opcode != Opcode.NOP }.map {
        if (it.opcode in GOTOS) "goto" else it.render()
    }

    private fun target(instruction: Instruction) = (instruction as? ReferenceInstruction)?.reference?.toString()

    @Test
    fun `a build without a board tab save keeps the picked sounds and every tap`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val without = classes.filterNot { classDef -> classDef.methods.any { it.loads(BOARD_TAB_TOGGLE) } }
        assertTrue("the board tab save was left out", without.size < classes.size)
        val stock = PatchContexts.of(ExtensionDex.classes() + without)
        val context = PatchContexts.of(ExtensionDex.classes() + without)
        customSaveSoundPatch.execute(context)
        assertEquals("the picked sounds still go in", listOf(1, 1, 1, 0), SAVE_SOUND_FLAGS.map { flag(context, it) })
        val untouched = stock.asCurrent { boardTabSaveButtons("test") }.map { it.method } +
            listOf(stock.asCurrent { legacyBoardSheetView("test") }, stock.asCurrent { sectionPickerView("test") }, stock.asCurrent { boardPickerViewCreated("test") })
        for (method in untouched) assertEquals("$method", method.instructions().map { it.render() }, patched(context, method).map { it.render() })
    }

    @Test
    fun `a build without the grid Save to sheet still silences the other two`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val without = classes.filterNot { classDef -> classDef.methods.any { it.loads(SUGGESTED_BOARD_STATE) } }
        assertTrue("the grid sheet's model was left out", without.size < classes.size)
        val context = PatchContexts.of(ExtensionDex.classes() + without)
        customSaveSoundPatch.execute(context)
        assertEquals(listOf(1, 1, 1, 1), SAVE_SOUND_FLAGS.map { flag(context, it) })
        val stock = PatchContexts.of(ExtensionDex.classes() + without)
        for (sheet in listOf(stock.asCurrent { legacyBoardSheetView("test") }, stock.asCurrent { sectionPickerView("test") })) {
            assertAnswersSilenced(build.name, sheet, context)
        }
    }

    private fun Method.loads(text: String) = instructions().any { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == text }

    /** #63: every Save to sheet's onCreate starts by telling the extension it's opening, and the rest is unchanged. */
    private fun assertPickersHooked(name: String, classes: List<ClassDef>, context: TestPatchContext) {
        val starts = pickerStarts(classes)
        // The board list, a new section and a new board made while saving.
        assertEquals("$name: Save to sheets", 3, starts.size)
        for (start in starts) {
            val before = start.implementation!!.instructions.toList()
            assertTrue("$name: nothing jumps to the start of $start", 0 !in stockLandings(start).values)
            val after = patched(context, start)
            assertEquals("$name: $start", SAVE_PICKER_HOOK, (after[0] as ReferenceInstruction).reference.toString())
            assertEquals("$name: the rest of $start is unchanged", before.map { it.render() }, after.drop(1).map { it.render() })
        }
    }

    private fun pickerStarts(classes: List<ClassDef>): List<Method> = classes
        .filter { classDef -> classDef.methods.any { it.readsCloseupSourceInto(classDef.type) } }
        .mapNotNull { classDef -> classDef.methods.singleOrNull { it.isFragmentStart() } }

    /**
     * #48: the click helper's answer from Pinterest's sound check goes through boardSaveSound right
     * after its move-result, with the registers the stock check used, and every branch lands where
     * it did.
     */
    private fun assertBoardClickHooked(name: String, classes: List<ClassDef>, context: TestPatchContext): MethodReference {
        val runnable = players(classes).filter { (method, sounds) -> method.name == "run" && sounds.any { it.second == "success_2" } }
            .keys.map { it.definingClass }.distinct().single()
        fun Instruction.makesRunnable() = opcode == Opcode.NEW_INSTANCE && (this as ReferenceInstruction).reference.toString() == runnable
        val helper = clickHelpers(classes).filter { method -> method.implementation!!.instructions.any { it.makesRunnable() } }
            .also { assertEquals("$name: click helpers that post the chime's runnable", 1, it.size) }.single()
        val before = helper.implementation!!.instructions.toList()
        val made = before.indexOfFirst { it.makesRunnable() }
        val gate = (made - 1 downTo 0).first { index ->
            val call = (before[index] as? ReferenceInstruction)?.reference as? MethodReference
            before[index].opcode == Opcode.INVOKE_STATIC && call?.returnType == "Z" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Landroid/content/Context;")
        }
        val allowed = (before[gate + 1] as OneRegisterInstruction).registerA
        val asked = (before[gate] as FiveRegisterInstruction).registerC
        assertEquals("$name: the stock check goes straight to a test", Opcode.IF_EQZ, before[gate + 2].opcode)
        val landings = stockLandings(helper)
        assertTrue("$name: nothing jumps between the check and its test", gate + 2 !in landings.values)
        assertTrue("$name: nothing jumps to the helper's start", 0 !in landings.values)
        val check = (before[gate] as ReferenceInstruction).reference as MethodReference
        val checkBody = classes.flatMap { it.methods }.single { it.toString() == check.toString() }.implementation!!.instructions.toList()
        val setting = checkBody.first { it.opcode == Opcode.INVOKE_STATIC }.let { (it as ReferenceInstruction).reference.toString() }

        val after = patched(context, helper)
        assertEquals("$name: three instructions at the start and two at the check", before.size + 5, after.size)
        // #63: the start reads Pinterest's sound setting into v0 and hands it, with the context in
        // the helper's last register, to the board pick hook.
        assertEquals("$name: the start asks Pinterest's sound setting", setting, (after[0] as ReferenceInstruction).reference.toString())
        assertEquals(name, Opcode.MOVE_RESULT, after[1].opcode)
        assertEquals(name, 0, (after[1] as OneRegisterInstruction).registerA)
        val pick = after[2] as FiveRegisterInstruction
        assertEquals(name, BOARD_PICK_SOUND_HOOK, (pick as ReferenceInstruction).reference.toString())
        assertEquals("$name: the pick hook takes the setting and the context", listOf(2, 0, helper.implementation!!.registerCount - 1),
            listOf(pick.registerCount, pick.registerC, pick.registerD))
        val hook = after[gate + 5] as FiveRegisterInstruction
        assertEquals(name, BOARD_SAVE_SOUND_HOOK, (hook as ReferenceInstruction).reference.toString())
        assertEquals("$name: the hook takes the check's answer and context", listOf(allowed, asked),
            listOf(hook.registerC, hook.registerD))
        assertEquals(name, Opcode.MOVE_RESULT, after[gate + 6].opcode)
        assertEquals("$name: and answers into the register the test reads", allowed, (after[gate + 6] as OneRegisterInstruction).registerA)
        val kept = after.drop(3).filterIndexed { index, _ -> index != gate + 2 && index != gate + 3 }
        assertEquals("$name: the rest of the click is unchanged", before.map { it.render() }, kept.map { it.render() })
        fun moved(index: Int) = 3 + if (index >= gate + 2) index + 2 else index
        for ((from, to) in landings) {
            val branch = after[moved(from)] as BuilderOffsetInstruction
            assertEquals("$name: the branch at $from still lands on its instruction", moved(to), branch.target.location.index)
        }
        return check
    }

    /**
     * #48: a pin's one-tap save, which plays no sound of Pinterest's, first asks Pinterest's sound
     * setting, the call its sound [check] starts with, and hands the answer to quickSaveSound, in a
     * register of the method's own that nothing has written yet. The rest of the save is unchanged.
     */
    private fun assertOneTapHooked(name: String, classes: List<ClassDef>, context: TestPatchContext, check: MethodReference) {
        val checkBody = classes.flatMap { it.methods }.single { it.toString() == check.toString() }.implementation!!.instructions.toList()
        val setting = checkBody.first { it.opcode == Opcode.INVOKE_STATIC }.let { (it as ReferenceInstruction).reference as MethodReference }
        assertEquals("$name: the check starts with a setting that takes nothing", listOf<String>() to "Z",
            setting.parameterTypes.map(CharSequence::toString) to setting.returnType)

        val save = oneTapSaves(classes).also { assertEquals("$name: one-tap saves", 1, it.size) }.single()
        val before = save.implementation!!.instructions.toList()
        val parameters = 1 + save.parameterTypes.size
        assertTrue("$name: v0 is the save's own register, not a parameter", save.implementation!!.registerCount > parameters)
        val landings = stockLandings(save)

        val after = patched(context, save)
        assertEquals("$name: three instructions added to the save", before.count { it.opcode != Opcode.NOP } + 3, after.count { it.opcode != Opcode.NOP })
        assertEquals(name, Opcode.INVOKE_STATIC, after[0].opcode)
        assertEquals("$name: it asks Pinterest's sound setting", setting.toString(), (after[0] as ReferenceInstruction).reference.toString())
        assertEquals(name, Opcode.MOVE_RESULT, after[1].opcode)
        assertEquals(name, 0, (after[1] as OneRegisterInstruction).registerA)
        val hook = after[2] as FiveRegisterInstruction
        assertEquals(name, QUICK_SAVE_SOUND_HOOK, (hook as ReferenceInstruction).reference.toString())
        assertEquals("$name: the hook takes the answer", listOf(1, 0), listOf(hook.registerCount, hook.registerC))
        assertEquals("$name: the rest of the save is unchanged", before.filter { it.opcode != Opcode.NOP }.map { it.render() },
            after.drop(3).filter { it.opcode != Opcode.NOP }.map { it.render() })
        for ((from, to) in landings) {
            val branch = after[from + 3] as BuilderOffsetInstruction
            assertEquals("$name: the branch at $from still lands on its instruction", to + 3, branch.target.location.index)
        }
    }

    @Test
    fun `without the click helper the chimes are still hooked and the board sound stays off`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val helperClasses = clickHelpers(classes).map { it.definingClass }.toSet()
        assertTrue("the click helper's class was left out", helperClasses.isNotEmpty())
        val context = PatchContexts.of(ExtensionDex.classes() + classes.filterNot { it.type in helperClasses })
        customSaveSoundPatch.execute(context)
        assertEquals(1, flag(context, "customSaveSound"))
        assertEquals(1, flag(context, "saveSound"))
        assertEquals("no click hooked, so its settings row stays hidden", 0, flag(context, "boardSaveSound"))
        assertEquals("nor any tap silenced, without the sound setting that click asks", 0, flag(context, "silentSaveTaps"))
        for (save in oneTapSaves(classes) + pickerStarts(classes)) {
            assertEquals("without the sound setting $save is left alone",
                save.implementation!!.instructions.map { it.render() }, patched(context, save).map { it.render() })
        }
    }

    @Test
    fun `a missing hook, status stub or chime refuses with every player untouched`() {
        val build = Fixtures.declaredBuilds().last()
        val classes = read(build)
        val extension = ExtensionDex.classes()
        fun without(owner: String, name: String) = extension.map { classDef -> if (classDef.type != owner) classDef else
            ImmutableClassDef(classDef.type, classDef.accessFlags, classDef.superclass, classDef.interfaces, classDef.sourceFile,
                classDef.annotations, classDef.fields, classDef.methods.filterNot { it.name == name }) }
        val noChime = classes.filter { classDef -> players(listOf(classDef)).values.flatten().none { it.second == "success_2" } }
        assertTrue("the chime's classes were left out", noChime.size < classes.size)
        val cases = linkedMapOf(
            "missing customSaveSound stub" to (without(SETTINGS_STATUS, "customSaveSound") + classes to "customSaveSound"),
            "missing saveSound stub" to (without(SETTINGS_STATUS, "saveSound") + classes to "saveSound"),
            "missing saveSound hook" to (without(UI_HOOKS, "saveSound") + classes to "no saveSound(Landroid/content/Context;I)"),
            "missing boardSaveSound stub" to (without(SETTINGS_STATUS, "boardSaveSound") + classes to "boardSaveSound"),
            "missing boardSaveSound hook" to (without(UI_HOOKS, "boardSaveSound") + classes to
                "no boardSaveSound(ILandroid/content/Context;)I"),
            "missing quickSaveSound hook" to (without(UI_HOOKS, "quickSaveSound") + classes to "no quickSaveSound(I)V"),
            "missing saveTapSound hook" to (without(UI_HOOKS, "saveTapSound") + classes to "no saveTapSound(Landroid/content/Context;I)"),
            "missing boardPickSound hook" to (without(UI_HOOKS, "boardPickSound") + classes to
                "no boardPickSound(ILandroid/content/Context;)V"),
            "missing savePickerOpening hook" to (without(UI_HOOKS, "savePickerOpening") + classes to "no savePickerOpening()V"),
            "missing silentSaveTaps stub" to (without(SETTINGS_STATUS, "silentSaveTaps") + classes to "silentSaveTaps"),
            "missing boardTabSaveSound hook" to (without(UI_HOOKS, "boardTabSaveSound") + classes to "no boardTabSaveSound(I)V"),
            "missing saveButton hook" to (without(SILENT_SAVES, "saveButton") + classes to "no saveButton(Landroid/view/View;)V"),
            "missing sheet hook" to (without(SILENT_SAVES, "sheet") + classes to "no sheet(Landroid/view/View;)V"),
            "no save chime" to (extension + noChime to "makes no player for its save chime"),
        )
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val thrown = assertThrows(reason, PatchException::class.java) { customSaveSoundPatch.execute(context) }
            assertTrue("$reason: ${thrown.message}", thrown.message.orEmpty().contains(message))
            for (name in SAVE_SOUND_FLAGS) {
                if (context.mutableClassDefBy(SETTINGS_STATUS).methods.any { it.name == name }) {
                    assertEquals("$reason left $name set", 0, flag(context, name))
                }
            }
            val present = input.map { it.type }.toSet()
            for (method in (players(classes).keys + clickHelpers(classes) + oneTapSaves(classes) + pickerStarts(classes))
                .filter { it.definingClass in present }) {
                assertEquals("$reason changed ${method.definingClass}->${method.name}",
                    method.implementation!!.instructions.map { it.render() }, patched(context, method).map { it.render() })
            }
        }
    }

    /**
     * Each method that calls MediaPlayer.create on a raw resource, with each call's index and the
     * R field read into its sound register by the instruction before it, read off the clean dex.
     */
    private fun players(classes: List<ClassDef>): Map<Method, List<Pair<Int, String>>> =
        classes.flatMap { it.methods }.mapNotNull { method ->
            val body = method.implementation?.instructions?.toList() ?: return@mapNotNull null
            val calls = body.indices.filter { body[it].isCreate() }.map { index ->
                val register = (body[index] as FiveRegisterInstruction).registerD
                val read = body.getOrNull(index - 1)
                val field = (read as? ReferenceInstruction)?.reference as? FieldReference
                val name = if (read?.opcode == Opcode.SGET && field != null &&
                    (read as OneRegisterInstruction).registerA == register) field.name else "?"
                index to name
            }
            if (calls.isEmpty()) null else method to calls
        }.toMap()

    /** Static void methods shaped like Pinterest's click helper that make something: whether to play, a view, a context. */
    private fun clickHelpers(classes: List<ClassDef>): List<Method> = classes.flatMap { it.methods }.filter { it.isClickHelperShape() }

    private fun Method.isClickHelperShape(): Boolean =
        AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
            parameterTypes.map(CharSequence::toString) == CLICK_HELPER_SHAPE &&
            implementation?.instructions?.any { it.opcode == Opcode.NEW_INSTANCE } == true

    /** Methods shaped like a pin's one-tap save: something about the pin, its RepinAnimationData, what to do after. */
    private fun oneTapSaves(classes: List<ClassDef>): List<Method> = classes.flatMap { it.methods }.filter { it.isOneTapSave() }

    /** Each branch in the clean [method] by index, with the index it lands on (switch payloads aside). */
    private fun stockLandings(method: Method): Map<Int, Int> {
        val body = method.implementation!!.instructions.toList()
        val starts = body.runningFold(0) { at, instruction -> at + instruction.codeUnits }
        val indexAt = starts.withIndex().associate { (index, at) -> at to index }
        return body.indices.filter { body[it] is OffsetInstruction && body[it].opcode !in SWITCHES }
            .associateWith { index -> indexAt.getValue(starts[index] + (body[index] as OffsetInstruction).codeOffset) }
    }

    /** An instruction by what it does: opcode, registers, literal and reference. */
    private fun Instruction.render(): String = buildString {
        append(opcode).append(namedRegisters())
        (this@render as? NarrowLiteralInstruction)?.let { append(" #").append(it.narrowLiteral) }
        (this@render as? ReferenceInstruction)?.let { append(" ").append(it.reference) }
    }

    private fun Instruction.loadsCloseupSource(): Boolean =
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string == CLOSEUP_SOURCE

    private fun Instruction.isCreate(): Boolean =
        opcode == Opcode.INVOKE_STATIC && ((this as ReferenceInstruction).reference as? MethodReference)?.toString() == CREATE

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }.implementation!!.instructions.toList()

    /**
     * Every class in the APK that makes a player from a raw resource or holds a method shaped like
     * the click helper or the one-tap save, and what a silent save touches (#67): the pins on a
     * board tab with the views their Save buttons are built on, the save they start, and the sheets
     * a board or its section is picked on.
     */
    private fun read(build: java.io.File): List<ClassDef> {
        val found = FixtureDex.classesWhere(build, { true }) { method ->
            method.implementation?.instructions?.any { it.isCreate() || it.loadsCloseupSource() || it.loadsAnyOf(SILENT_SAVE_TEXTS) } == true ||
                method.isClickHelperShape() || method.isOneTapSave() || method.name == SAVE_BUTTON_LISTENER
        }.associateByTo(linkedMapOf()) { it.type }
        check(found.isNotEmpty()) { "${build.name}: nothing makes a MediaPlayer from a raw resource" }
        val model = found.values.single { owner -> owner.methods.any { it.name == "toString" && it.loads(SUGGESTED_BOARD_STATE) } }.type
        FixtureDex.classesWhere(build, { true }) { method ->
            method.implementation?.instructions?.any {
                it.opcode == Opcode.NEW_INSTANCE && ((it as ReferenceInstruction).reference as TypeReference).type == model
            } == true
        }.forEach { found.putIfAbsent(it.type, it) }
        var wanted = found.values.flatMap { it.methods }.filter { it.name == SAVE_BUTTON_LISTENER }.flatMap { it.instructions() }
            .mapNotNull { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.definingClass }.toSet()
        while (wanted.isNotEmpty()) {
            val parents = FixtureDex.classes(build, wanted).values
            parents.forEach { found.putIfAbsent(it.type, it) }
            wanted = parents.mapNotNull { it.superclass }.filterNot { it in found || it.startsWith("Landroid/") || it.startsWith("Ljava/") }.toSet()
        }
        return found.values.toList()
    }

    /** Loads a text that starts with one of [texts]. */
    private fun Instruction.loadsAnyOf(texts: List<String>): Boolean =
        ((this as? ReferenceInstruction)?.reference as? StringReference)?.string?.let { text -> texts.any(text::startsWith) } == true
}

private const val CREATE = "Landroid/media/MediaPlayer;->create(Landroid/content/Context;I)Landroid/media/MediaPlayer;"
private const val ORGANIC_PRESENTER = "Lcom/pinterest/feature/pin/closeup/presenter/OrganicPinCloseupPresenter;"
private const val PROMOTED_PRESENTER = "Lcom/pinterest/feature/pin/closeup/presenter/PromotedPinCloseupPresenter;"
private val SWITCHES = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH)
private val GOTOS = setOf(Opcode.GOTO, Opcode.GOTO_16, Opcode.GOTO_32)
private val SAVE_SOUND_FLAGS = listOf("customSaveSound", "saveSound", "boardSaveSound", "silentSaveTaps")
private val SILENT_SAVE_TEXTS = listOf(BOARD_TAB_TOGGLE, FULL_SCREEN_EXTRA, SECTION_PICKER_STATE, SUGGESTED_BOARD_STATE)
