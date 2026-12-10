/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.feed.looping

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.util.RegisterLiveness
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Disable video looping on each declared build: the video player's one setLooping, found by its
 * trace name the way the patch finds it, hands its boolean to the extension first thing, and
 * everything after reads the answer where it read Threads' own.
 */
class DisableVideoLoopingFixtureTest {
    @Test
    fun `each declared build asks the extension first thing whether a video loops`() {
        val extension = ExtensionDex.classDef(VIDEO_LOOPING).methods.single { it.name == "loop" }
        assertTrue(AccessFlags.STATIC.isSet(extension.accessFlags) && AccessFlags.PUBLIC.isSet(extension.accessFlags))
        assertEquals(LOOP, extension.signature())

        val builds = Fixtures.declaredBuilds()
        assertEquals("one build of each declared version and ABI", AppCompatibilities.THREADS_TARGET_VERSION_CODES.size, builds.size)
        for (build in builds) {
            val where = build.name
            val classes = FixtureDex.classesWhere(build, { true }) { it.loads(SET_LOOPING_TRACE) }
            // Read apart from the patch: one method carries the player's setLooping trace. It's an
            // instance method taking one boolean, and it still reads that boolean after the first
            // instruction, so what the hook writes there is what the player is told.
            val setters = classes.flatMap { it.methods }.filter { it.loads(SET_LOOPING_TRACE) }
            assertEquals("$where: methods holding $SET_LOOPING_TRACE", 1, setters.size)
            val stock = setters.single()
            assertFalse(where, AccessFlags.STATIC.isSet(stock.accessFlags))
            assertEquals(where, "V", stock.returnType)
            assertEquals(where, listOf("Z"), stock.parameterTypes.map { it.toString() })
            assertTrue(where, stock.loads(SET_LOOPING_NOTE))
            val flag = stock.implementation!!.registerCount - 1
            assertTrue(where, flag in RegisterLiveness.of(stock).liveInto(0))
            val stockBody = stock.body()
            // The hook goes in front of the first instruction, so nothing may branch back onto it.
            val addresses = stockBody.runningFold(0) { at, instruction -> at + instruction.codeUnits }
            assertTrue(where, stockBody.indices.none { (stockBody[it] as? OffsetInstruction)?.let { jump -> addresses[it] + jump.codeOffset == 0 } == true })

            val context = PatchContexts.of(ExtensionDex.classes() + classes)
            assertEquals(where, 0, status(context))
            assertEquals(where, stock.signature(), context.heroSetLooping().signature())
            disableVideoLoopingPatch.execute(context)

            val patched = context.mutableClassDefBy(stock.definingClass).methods.single { it.signature() == stock.signature() }
            val body = patched.body()
            assertEquals(where, stock.implementation!!.registerCount, patched.implementation!!.registerCount)
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, body[0].opcode)
            assertEquals(where, LOOP, body[0].getReference<MethodReference>().toString())
            assertEquals(where, flag, (body[0] as RegisterRangeInstruction).startRegister)
            assertEquals(where, 1, (body[0] as RegisterRangeInstruction).registerCount)
            // The answer goes back in the boolean's own register and nowhere else.
            assertEquals(where, Opcode.MOVE_RESULT, body[1].opcode)
            assertEquals(where, flag, (body[1] as OneRegisterInstruction).registerA)
            assertEquals(where, stockBody.kinds(), body.drop(2).kinds())
            assertEquals(where, 1, status(context))
        }
    }

    private fun Method.loads(value: String): Boolean =
        implementation?.instructions?.any { it.getReference<StringReference>()?.string == value } == true

    private fun Method.body(): List<Instruction> = implementation!!.instructions.toList()

    // Alignment nops move with the insert, and a goto pushed out of reach comes back wider.
    private fun List<Instruction>.kinds(): List<Opcode> = map { it.opcode }.filter { it != Opcode.NOP }.map {
        when (it) {
            Opcode.GOTO_16, Opcode.GOTO_32 -> Opcode.GOTO
            else -> it
        }
    }

    private fun MethodReference.signature() = "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "disableVideoLooping" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral
}
