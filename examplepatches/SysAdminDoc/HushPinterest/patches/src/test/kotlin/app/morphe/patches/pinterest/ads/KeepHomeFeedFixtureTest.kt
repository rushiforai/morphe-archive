/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.ads

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.TestPatchContext
import app.morphe.execute
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.pinterest.misc.extension.SETTINGS_STATUS
import app.morphe.patches.pinterest.ui.instructions
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction11n
import com.android.tools.smali.dexlib2.immutable.instruction.ImmutableInstruction22b
import com.android.tools.smali.dexlib2.writer.io.MemoryDataStore
import com.android.tools.smali.dexlib2.writer.pool.DexPool
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category

/**
 * The Home fragment's return check and the Home presenter's refresh, in each declared APK, plus the
 * mask every caller of that refresh passes.
 */
@Category(FixtureTests::class)
class KeepHomeFeedFixtureTest {
    private class Build(val name: String, val fragment: ClassDef, val presenter: ClassDef, val masks: Map<Int, Int>) {
        val classes get() = listOf(fragment, presenter)
        val resume get() = fragment.methods.single { it.isReturnCheck() }
        val back get() = fragment.methods.single { it.isBackHandler() }
        /** The presenter's check of the time away, or from 14.44.0 the return check it's inlined into. */
        val check: Method get() {
            if (isHomeAwayCheck(resume)) return resume
            val away = homeAwayCalls(resume).single()
            return presenter.methods.single { it.name == away.name && it.parameterTypes == away.parameterTypes }
        }
        val refresh: Method get() {
            val call = homeRefreshCalls(check).single()
            return presenter.methods.single {
                AccessFlags.STATIC.isSet(it.accessFlags) && it.name == call.name &&
                    it.parameterTypes.map(CharSequence::toString) == call.parameterTypes.map(CharSequence::toString)
            }
        }
    }

    @Test
    fun `each declared original APK holds the return check and only the refreshes that pass no pins`() {
        for (build in Fixtures.declaredBuilds().map(::read)) {
            // Mask 1 is the sticky refresh event's subscriber and its replay, 2 the new pins prompt,
            // 3 every other caller. Only mask 1 can reach the refresh without a 0x2 bit.
            assertEquals("${build.name}: the refresh's callers by mask", setOf(1, 2, 3), build.masks.keys)
            assertEquals("${build.name}: the sticky event's two callers", 2, build.masks[1])
            assertTrue("${build.name}: the presenter compares the time away with five minutes", isHomeAwayCheck(build.check))
            requireMaskShape(build.refresh)

            val back = build.back
            val branch = homeBackBranch(back)
            val backBefore = back.implementation!!.instructions.toList()

            val context = PatchContexts.of(ExtensionDex.classes() + build.classes)
            keepHomeFeedPatch.execute(context)
            for (flag in listOf("keepHomeFeed", "homeFeed", "homeBack")) {
                assertEquals("${build.name}: $flag", 1, flag(context, flag))
            }

            // #36: past Pinterest's mark, Back asks before the jump to the top, and a yes takes the
            // path a feed near the top takes, the original false.
            assertEquals("${build.name}: the Back branch", Opcode.IF_LE, backBefore[branch.fallThrough - 1].opcode)
            assertEquals("${build.name}: Back near the top returns", Opcode.RETURN, backBefore.drop(branch.leave).first {
                it.opcode == Opcode.RETURN || it.opcode == Opcode.RETURN_VOID }.opcode)
            val backAfter = patched(context, back)
            val at = branch.fallThrough
            assertEquals("${build.name}: Back asks past the branch", BACK_HOOK, reference(backAfter[at]))
            assertEquals(build.name, Opcode.MOVE_RESULT, backAfter[at + 1].opcode)
            val answer = (backAfter[at + 1] as OneRegisterInstruction).registerA
            assertEquals(build.name, Opcode.IF_NEZ, backAfter[at + 2].opcode)
            assertEquals(build.name, answer, (backAfter[at + 2] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: a yes goes where a feed near the top goes", address(backAfter, branch.leave + 3),
                address(backAfter, at + 2) + (backAfter[at + 2] as OffsetInstruction).codeOffset)
            assertTrue("${build.name}: the answer borrows a local", answer < back.implementation!!.registerCount - 1)
            assertEquals("${build.name}: the Back handler stays", backBefore.map { it.opcode }.filter { it != Opcode.NOP },
                (backAfter.take(at) + backAfter.drop(at + 3)).map { it.opcode }.filter { it != Opcode.NOP })

            val resume = build.resume
            val resumeBefore = resume.implementation!!.instructions.toList()
            val resumeAfter = patched(context, resume)
            assertEquals("${build.name}: the return check asks first", RESUME_HOOK, reference(resumeAfter[0]))
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, resumeAfter[0].opcode)
            val away = resumeAfter[0] as RegisterRangeInstruction
            val resumeRegisters = resume.implementation!!.registerCount
            // An instance (J)V: the time away is the wide pair in its last two registers.
            assertEquals("${build.name}: the hook reads the time away", listOf(resumeRegisters - 2, 2), listOf(away.startRegister, away.registerCount))
            assertEquals("${build.name}: the return answer goes to v0", 0, guarded(build.name, resumeAfter))
            assertTrue("${build.name}: v0 is a local", resumeRegisters > 3)
            assertEquals("${build.name}: the return check stays", resumeBefore.map { it.opcode }.filter { it != Opcode.NOP },
                resumeAfter.drop(4).map { it.opcode }.filter { it != Opcode.NOP })

            val refresh = build.refresh
            val refreshBefore = refresh.implementation!!.instructions.toList()
            val refreshAfter = patched(context, refresh)
            assertEquals("${build.name}: the refresh asks first", REFRESH_HOOK, reference(refreshAfter[0]))
            assertEquals(build.name, Opcode.INVOKE_STATIC_RANGE, refreshAfter[0].opcode)
            val range = refreshAfter[0] as RegisterRangeInstruction
            val registers = refresh.implementation!!.registerCount
            // A static (presenter, HashMap, int): the map and the mask are its last two registers.
            assertEquals("${build.name}: the hook reads the map and the mask", listOf(registers - 2, 2), listOf(range.startRegister, range.registerCount))
            assertEquals("${build.name}: the refresh answer goes to v0", 0, guarded(build.name, refreshAfter))
            assertEquals("${build.name}: the refresh stays", refreshBefore.map { it.opcode }.filter { it != Opcode.NOP },
                refreshAfter.drop(4).map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    /** A build whose Back handler moved still gets both holds, and only Back's switch goes missing. */
    @Test
    fun `without the Back handler the holds go in and Back's capability stays off`() {
        val build = read(Fixtures.declaredBuilds().last())
        val fragment = build.fragment
        val noBack = ImmutableClassDef(fragment.type, fragment.accessFlags, fragment.superclass, fragment.interfaces,
            fragment.sourceFile, fragment.annotations, fragment.fields, fragment.methods.filterNot { it.isBackHandler() })
        val context = PatchContexts.of(ExtensionDex.classes() + noBack + build.presenter)
        keepHomeFeedPatch.execute(context)
        assertEquals(1, flag(context, "keepHomeFeed"))
        assertEquals(1, flag(context, "homeFeed"))
        assertEquals(0, flag(context, "homeBack"))
        assertEquals(RESUME_HOOK, reference(patched(context, build.resume)[0]))
        val asked = context.mutableClassDefBy(HOME_FEED_FRAGMENT).methods.flatMap { it.instructions() }.count { reference(it) == BACK_HOOK }
        assertEquals("nothing asks about Back", 0, asked)
    }

    @Test
    fun `a missing return check, a moved mask bit or a missing status stub refuses before any change`() {
        val build = read(Fixtures.declaredBuilds().last())
        val extension = ExtensionDex.classes()
        val fragment = build.fragment
        val noReturnCheck = ImmutableClassDef(fragment.type, fragment.accessFlags, fragment.superclass, fragment.interfaces,
            fragment.sourceFile, fragment.annotations, fragment.fields, fragment.methods.filterNot { it.isReturnCheck() })
        val refresh = build.refresh
        val presenter = build.presenter
        val movedBit = ImmutableClassDef(presenter.type, presenter.accessFlags, presenter.superclass, presenter.interfaces,
            presenter.sourceFile, presenter.annotations, presenter.fields, presenter.methods.map { method ->
                if (method != refresh) method else ImmutableMethod(method.definingClass, method.name, method.parameters,
                    method.returnType, method.accessFlags, method.annotations, method.hiddenApiRestrictions,
                    ImmutableMethodImplementation(method.implementation!!.registerCount, movedMaskBit(method), method.implementation!!.tryBlocks,
                        method.implementation!!.debugItems))
            })
        val noAwayCheck = ImmutableClassDef(presenter.type, presenter.accessFlags, presenter.superclass, presenter.interfaces,
            presenter.sourceFile, presenter.annotations, presenter.fields, presenter.methods.filterNot { it == build.check })
        // Each case and the refusal it has to give, so none passes on another check's account.
        val cases = linkedMapOf(
            "no return check" to (extension + noReturnCheck + presenter to "Home return check: expected one exact target, found 0"),
            "mask bit moved" to (extension + fragment + movedBit to "no longer drops its map on mask bit 0x2"),
            "missing status stub" to (build.classes + extension.map { owner -> if (owner.type != SETTINGS_STATUS) owner else
                ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                    owner.annotations, owner.fields, owner.methods.filterNot { it.name == "homeFeed" }) }
                to "no boolean method homeFeed()"),
            "missing refresh pill stub" to (build.classes + extension.map { owner -> if (owner.type != SETTINGS_STATUS) owner else
                ImmutableClassDef(owner.type, owner.accessFlags, owner.superclass, owner.interfaces, owner.sourceFile,
                    owner.annotations, owner.fields, owner.methods.filterNot { it.name == "refreshPill" }) }
                to "no boolean method refreshPill()"),
        )
        // A build that inlines the presenter's check into the return check has no presenter check to lose.
        if (build.check != build.resume) {
            cases["no presenter check"] = extension + fragment + noAwayCheck to "presenter check of the time away: expected one exact target, found 0"
        }
        for ((reason, case) in cases) {
            val (input, message) = case
            val context = PatchContexts.of(input)
            val before = snapshot(context, input)
            val refusal = assertThrows(reason, PatchException::class.java) { keepHomeFeedPatch.execute(context) }
            assertTrue("$reason refused for another reason: ${refusal.message}", refusal.message.orEmpty().contains(message))
            assertArrayEquals("$reason left retained edits", before, snapshot(context, input))
            assertEquals("$reason left the family flag set", 0, flag(context, "keepHomeFeed"))
        }
    }

    /**
     * #48: once Home's time-away handler has handed its event to the presenter, which takes it off
     * the bus, it asks before it inflates the pill, and a yes returns before the pill or its timer.
     */
    @Test
    fun `each declared original APK asks before Home shows its refresh pill`() {
        for (file in Fixtures.declaredBuilds()) {
            val build = read(file)
            val handlers = FixtureDex.classesWhere(file, { true }) { method ->
                method.name == "onEventMainThread" && method.instructions().any { it.readsStub() }
            }
            assertEquals("${build.name}: classes holding the pill handler", 1, handlers.size)
            val context = PatchContexts.of(ExtensionDex.classes() + (build.classes + handlers).distinctBy { it.type })
            val handler = context.asCurrent { refreshPillHandler() }
            val at = refreshPillIndex(handler)
            val clean = handler.implementation!!.instructions.toList()
            val taken = clean[at - 1]
            assertEquals("${build.name}: the event goes to the presenter first", Opcode.INVOKE_VIRTUAL, taken.opcode)
            assertTrue("${build.name}: Pinterest takes the event before the pill", clean.take(at).none { it.readsStub() })
            assertTrue("${build.name}: the pill comes after", clean.drop(at).any { it.readsStub() })

            keepHomeFeedPatch.execute(context)
            for (flag in listOf("keepHomeFeed", "homeFeed", "homeBack", "refreshPill")) {
                assertEquals("${build.name}: $flag", 1, flag(context, flag))
            }
            val body = patched(context, handler)
            assertEquals("${build.name}: Pinterest's call stays first", reference(taken), reference(body[at - 1]))
            assertEquals("${build.name}: the pill asks", PILL_HOOK, reference(body[at]))
            assertEquals(build.name, Opcode.MOVE_RESULT, body[at + 1].opcode)
            val answer = (body[at + 1] as OneRegisterInstruction).registerA
            assertEquals(build.name, Opcode.IF_EQZ, body[at + 2].opcode)
            assertEquals(build.name, answer, (body[at + 2] as OneRegisterInstruction).registerA)
            assertEquals("${build.name}: no goes on to the pill", address(body, at + 4),
                address(body, at + 2) + (body[at + 2] as OffsetInstruction).codeOffset)
            assertEquals(build.name, Opcode.RETURN_VOID, body[at + 3].opcode)
            assertTrue("${build.name}: the answer borrows a local", answer < handler.implementation!!.registerCount - handler.parameterTypes.size - 1)
            assertEquals("${build.name}: the handler stays", clean.map { it.opcode }.filter { it != Opcode.NOP },
                (body.take(at) + body.drop(at + 4)).map { it.opcode }.filter { it != Opcode.NOP })
        }
    }

    /** Without the pill handler Keep Home feed goes in whole and only the pill's switch goes missing. */
    @Test
    fun `without the refresh pill handler the holds go in and the pill's capability stays off`() {
        val build = read(Fixtures.declaredBuilds().last())
        val context = PatchContexts.of(ExtensionDex.classes() + build.classes)
        keepHomeFeedPatch.execute(context)
        for (flag in listOf("keepHomeFeed", "homeFeed", "homeBack")) assertEquals(flag, 1, flag(context, flag))
        assertEquals(0, flag(context, "refreshPill"))
    }

    private fun Instruction.readsStub() = opcode == Opcode.SGET &&
        ((this as ReferenceInstruction).reference as? FieldReference)?.let { it.name == REFRESH_PROMPT_STUB && it.type == "I" } == true

    /** Checks the guard the hook at 0 opens and answers the register its answer lands in. */
    private fun guarded(name: String, body: List<Instruction>): Int {
        assertEquals(name, Opcode.MOVE_RESULT, body[1].opcode)
        val answer = (body[1] as OneRegisterInstruction).registerA
        assertEquals(name, Opcode.IF_EQZ, body[2].opcode)
        assertEquals(name, answer, (body[2] as OneRegisterInstruction).registerA)
        assertEquals("$name: off goes on to the original first instruction",
            address(body, 4), address(body, 2) + (body[2] as OffsetInstruction).codeOffset)
        assertEquals(name, Opcode.RETURN_VOID, body[3].opcode)
        return answer
    }

    private fun reference(instruction: Instruction) = (instruction as? ReferenceInstruction)?.reference?.toString()

    /**
     * The refresh with its mask bit moved from 0x2 to 0x4: the literal of an `and-int/lit8` through
     * 14.45.0, the `const/4` loaded just before an `and-int` on 14.46.0. Fails when neither is there,
     * so the case can't pass on an unchanged method.
     */
    private fun movedMaskBit(method: Method): List<Instruction> {
        val code = method.implementation!!.instructions.toList()
        val moved = code.mapIndexed { at, it ->
            when {
                it.opcode == Opcode.AND_INT_LIT8 && (it as NarrowLiteralInstruction).narrowLiteral == 2 ->
                    ImmutableInstruction22b(Opcode.AND_INT_LIT8, (it as TwoRegisterInstruction).registerA, it.registerB, 4)
                it.opcode == Opcode.CONST_4 && (it as NarrowLiteralInstruction).narrowLiteral == 2 &&
                    code.getOrNull(at + 1)?.opcode in listOf(Opcode.AND_INT_2ADDR, Opcode.AND_INT) ->
                    ImmutableInstruction11n(Opcode.CONST_4, (it as OneRegisterInstruction).registerA, 4)
                else -> it
            }
        }
        assertTrue("${method.definingClass}->${method.name} has no mask bit 0x2 to move", moved.zip(code).any { (a, b) -> a !== b })
        return moved
    }

    private fun flag(context: TestPatchContext, name: String) =
        (context.mutableClassDefBy(SETTINGS_STATUS).methods.single { it.name == name }.implementation!!.instructions.first()
            as NarrowLiteralInstruction).narrowLiteral

    private fun snapshot(context: TestPatchContext, classes: List<ClassDef>): ByteArray {
        val pool = DexPool(Opcodes.getDefault())
        classes.forEach { pool.internClass(context.mutableClassDefBy(it.type)) }
        val store = MemoryDataStore()
        try {
            pool.writeTo(store)
            return store.data
        } finally {
            store.close()
        }
    }

    private fun patched(context: TestPatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single {
            it.name == method.name && it.parameterTypes == method.parameterTypes && it.returnType == method.returnType
        }.implementation!!.instructions.toList()

    /** The code unit address of instruction [at]. */
    private fun address(instructions: List<Instruction>, at: Int) = instructions.take(at).sumOf { it.codeUnits }

    /**
     * The Home fragment, the presenter its return check refreshes through, and how many calls of
     * that refresh in the whole build pass each mask, read from the last write to the mask register
     * before the call. A write that isn't a constant counts as -1.
     */
    private fun read(build: File): Build {
        val fragment = FixtureDex.classes(build, setOf(HOME_FEED_FRAGMENT))[HOME_FEED_FRAGMENT]
            ?: error("${build.name}: no $HOME_FEED_FRAGMENT")
        val resume = fragment.methods.filter { it.isReturnCheck() }.singleOrNull()
            ?: error("${build.name}: no single Home return check")
        // 14.44.0 inlines the presenter's check into the return check, which then calls the refresh itself.
        val check = if (isHomeAwayCheck(resume)) resume else {
            val away = homeAwayCalls(resume).singleOrNull() ?: error("${build.name}: the return check calls no single presenter check")
            val owner = FixtureDex.classes(build, setOf(away.definingClass))[away.definingClass]
                ?: error("${build.name}: no ${away.definingClass}")
            owner.methods.singleOrNull { it.name == away.name && it.parameterTypes == away.parameterTypes }
                ?: error("${build.name}: no $away")
        }
        val call = homeRefreshCalls(check).singleOrNull() ?: error("${build.name}: the presenter check calls no single refresh")
        val presenter = FixtureDex.classes(build, setOf(call.definingClass))[call.definingClass]
            ?: error("${build.name}: no ${call.definingClass}")
        if (build.name.startsWith("pinterest-14.44.0-")) assertEquals(build.name, check, resume)
        val target = call.toString()
        val masks = mutableMapOf<Int, Int>()
        FixtureDex.forEach(build) { dex ->
            for (classDef in dex.classes) for (method in classDef.methods) {
                val body = method.implementation?.instructions?.toList() ?: continue
                for ((at, instruction) in body.withIndex()) {
                    if ((instruction.opcode != Opcode.INVOKE_STATIC && instruction.opcode != Opcode.INVOKE_STATIC_RANGE) ||
                        reference(instruction) != target) continue
                    // l9's replay loads its 1 a hundred lines up, so walk back to the last write.
                    val maskRegister = registers(instruction).last()
                    val load = (at - 1 downTo 0).map { body[it] }.firstOrNull { it.writes(maskRegister) }
                    val mask = if (load != null && load.opcode in CONSTANTS) (load as NarrowLiteralInstruction).narrowLiteral else -1
                    masks.merge(mask, 1, Int::plus)
                }
            }
        }
        return Build(build.name, fragment, presenter, masks)
    }

    private fun Instruction.writes(register: Int): Boolean {
        val a = (this as? OneRegisterInstruction)?.registerA ?: return false
        return (opcode.setsRegister() && a == register) || (opcode.setsWideRegister() && a + 1 == register)
    }

    private fun registers(instruction: Instruction): List<Int> = when (instruction) {
        is RegisterRangeInstruction -> (instruction.startRegister until instruction.startRegister + instruction.registerCount).toList()
        is FiveRegisterInstruction -> listOf(instruction.registerC, instruction.registerD, instruction.registerE,
            instruction.registerF, instruction.registerG).take(instruction.registerCount)
        else -> emptyList()
    }

    private companion object {
        const val RESUME_HOOK = "Lapp/hushpinterest/extension/pinterest/ads/HomeFeed;->holdResumeRefresh(J)Z"
        const val REFRESH_HOOK = "Lapp/hushpinterest/extension/pinterest/ads/HomeFeed;->holdHomeRefresh(Ljava/util/Map;I)Z"
        const val BACK_HOOK = "Lapp/hushpinterest/extension/pinterest/ads/HomeFeed;->leave()Z"
        const val PILL_HOOK = "Lapp/hushpinterest/extension/pinterest/ads/HomeFeed;->hideRefreshPill()Z"
        val CONSTANTS = setOf(Opcode.CONST_4, Opcode.CONST_16, Opcode.CONST)
    }
}

/** The Home fragment's `()Z` Back handler: the scroll offset read and the presenter's refresh. */
private fun Method.isBackHandler() = !AccessFlags.STATIC.isSet(accessFlags) && returnType == "Z" && parameterTypes.isEmpty() &&
    instructions().any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "computeVerticalScrollOffset" } &&
    homeRefreshCalls(this).isNotEmpty()

/** The Home fragment's `(J)V` that reads the scroll offset and hands the time away to the presenter, or checks it itself. */
private fun Method.isReturnCheck() = !AccessFlags.STATIC.isSet(accessFlags) && returnType == "V" &&
    parameterTypes.map(CharSequence::toString) == listOf("J") &&
    instructions().any { ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "computeVerticalScrollOffset" } &&
    (homeAwayCalls(this).isNotEmpty() || isHomeAwayCheck(this))
