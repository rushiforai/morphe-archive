/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.downloadspeed

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.TypeReference
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test

/** What the download speed limit reads beyond [loads], the build's FileLoadOperation: Telegram's queues and the download's own timer. */
internal fun speedLimitClasses(build: File, loads: ClassDef): Collection<ClassDef> {
    val timers = loads.methods.filter { it.name == "<init>" }.flatMap { init ->
        val body = init.implementation!!.instructions.toList()
        body.indices.filter { body[it].opcode == Opcode.IPUT_OBJECT && body[it].controlRef() == PACED_REQUEST }.map { put ->
            val register = body[put].namedRegisters().first()
            val made = body.take(put).last { it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == register }
            ((made as ReferenceInstruction).reference as TypeReference).type
        }
    }.toSet()
    assertEquals("${build.name}: one kind of timer", 1, timers.size)
    val found = FixtureDex.classes(build, timers + "Lorg/telegram/messenger/Utilities;" + "Lorg/telegram/messenger/DispatchQueue;").values
    assertEquals("${build.name}: Utilities, DispatchQueue and the timer", 3, found.size)
    return found.map(ImmutableClassDef::of)
}

/** The download speed limit on every declared build: one question in FileLoadOperation.startDownloadRequest. */
class SpeedLimitFixtureTest {
    private fun context(build: File): BytecodePatchContext {
        val loads = FixtureDex.classes(build, setOf(LOAD_OPERATION)).values.map(ImmutableClassDef::of).single()
        return PatchContexts.of((ExtensionDex.classes() + loads + speedLimitClasses(build, loads)).distinctBy { it.type })
    }

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), origRef())

    private fun BytecodePatchContext.stub(name: String) =
        tgMutableClassDefBy(SPEED_LIMIT).methods.single { it.origName == name }.controlBody()

    @Test fun `the number of pieces goes through the extension once and the rest of the request stays Telegram's`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveSpeedLimit()
            val stock = plan.method.controlBody().map { it.shape() }
            plan.rehearse(context)
            assertEquals("$name: rehearsing edits nothing", stock, plan.method.controlBody().map { it.shape() })
            plan.apply(context)

            val after = plan.method.controlBody()
            val at = plan.at
            assertEquals("$name: hook", SPEED_LIMIT_PIECES, after[at].controlRef())
            assertEquals("$name: the download and the count go in", listOf(plan.self, plan.count), after[at].namedRegisters())
            assertEquals(Opcode.MOVE_RESULT, after[at + 1].opcode)
            assertEquals("$name: the answer is the count", listOf(plan.count), after[at + 1].namedRegisters())
            assertEquals("$name: then Telegram's own check", REQUESTED_REFERENCE, after[at + 2].controlRef())
            assertEquals("$name: the stock code in order", stock.filter { it[0] != Opcode.NOP }.map(::plainGoto),
                (after.take(at) + after.drop(at + 2)).filter { it.opcode != Opcode.NOP }.map { plainGoto(it.shape()) })

            // Every way to the count's settling asks the extension, the ones that jump there included.
            val flow = ControlFlow.of(plan.method)
            assertEquals("$name: ways past the hook", listOf(at + 1), flow.normal.indices.filter { at + 2 in flow.normal[it] })
            assertTrue("$name: several ways meet at the hook", flow.normal.indices.count { at in flow.normal[it] } >= 2)
        }
    }

    @Test fun `the runtime reads the download and posts its own timer`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            context.resolveSpeedLimit().apply(context)
            assertEquals(name, listOf("$LOAD_OPERATION", "$LOAD_OPERATION->currentDownloadChunkSize:I"), context.stub("pieceSize").mapNotNull { it.controlRef() })
            assertEquals(name, listOf("$LOAD_OPERATION", "$LOAD_OPERATION->totalBytesCount:J"), context.stub("total").mapNotNull { it.controlRef() })
            assertEquals(name, listOf("$LOAD_OPERATION", "$LOAD_OPERATION->requestedBytesCount:J"), context.stub("requested").mapNotNull { it.controlRef() })
            assertEquals(name, listOf("$LOAD_OPERATION", "$LOAD_OPERATION->streamListeners:Ljava/util/ArrayList;"),
                context.stub("readers").mapNotNull { it.controlRef() })
            assertEquals(name, listOf("$LOAD_OPERATION", "Lorg/telegram/messenger/Utilities;->stageQueue:Lorg/telegram/messenger/DispatchQueue;",
                PACED_REQUEST, "Lorg/telegram/messenger/DispatchQueue;->postRunnable(Ljava/lang/Runnable;J)Z"),
                context.stub("later").mapNotNull { it.controlRef() })
        }
    }

    @Test fun `a changed request or timer is refused before anything is edited`() {
        val changes = listOf<Pair<String, (BytecodePatchContext) -> Unit>>(
            "no longer drops the download's timer first" to { context ->
                val method = context.resolveSpeedLimit().method
                val body = method.controlBody()
                method.replaceInstruction(body.indexOfFirst { it.controlRef() == PACED_REQUEST } + 1, "nop")
            },
            "timer no longer checks that the download still runs" to { context ->
                val loads = context.tgMutableClassDefBy(LOAD_OPERATION)
                val body = loads.methods.first { it.name == "<init>" }.controlBody()
                val put = body.indexOfFirst { it.opcode == Opcode.IPUT_OBJECT && it.controlRef() == PACED_REQUEST }
                val register = body[put].namedRegisters().first()
                val made = body.take(put).last { it.opcode == Opcode.NEW_INSTANCE && (it as OneRegisterInstruction).registerA == register }
                val run = context.tgMutableClassDefBy(made.controlRef()!!).methods.single { it.name == "run" }
                val ends = run.controlBody()
                val paused = ends.indices.last { ends[it].controlRef() == LOAD_PAUSED && ends[it + 1].opcode == Opcode.IF_NEZ &&
                    ends[it + 2].controlRef() == START_REQUEST }
                run.replaceInstruction(paused, "const/4 v${ends[paused].namedRegisters().first()}, 0x0")
            },
            "the number of pieces is no longer settled in one place" to { context ->
                val method = context.resolveSpeedLimit().method
                val body = method.controlBody()
                val at = body.indexOfFirst { it.controlRef() == "Ljava/lang/Math;->max(II)I" }
                val (first, second) = body[at].namedRegisters()
                method.replaceInstruction(at, "invoke-static {v$first, v$second}, Ljava/lang/Math;->min(II)I")
            },
            "the piece requests no longer loop up to that number" to { context ->
                val plan = context.resolveSpeedLimit()
                val body = plan.method.controlBody()
                for (at in body.indices) if (at > plan.at && body[at].opcode == Opcode.IF_GE && body[at].namedRegisters()[1] == plan.count) {
                    plan.method.replaceInstruction(at, "nop")
                }
            },
        )
        for (build in Fixtures.declaredBuilds()) for ((why, change) in changes) {
            val context = context(build)
            change(context)
            val before = snapshot(context)
            try {
                context.resolveSpeedLimit()
                fail("${build.name}: $why: the limit went ahead")
            } catch (refused: PatchException) {
                assertTrue("${build.name}: $why: ${refused.message}", refused.message!!.contains(why))
            }
            assertEquals("${build.name}: $why", before, snapshot(context))
        }
    }

    private fun snapshot(context: BytecodePatchContext) = listOf(LOAD_OPERATION, SPEED_LIMIT).flatMap { type ->
        context.tgMutableClassDefBy(type).methods.filter { it.implementation != null }.map { "$type->${it.name}" to it.controlBody().map { i -> i.shape() } }
    }

    /** An insert can push a branch past a plain goto's reach, and dexlib2 widens it. */
    private fun plainGoto(shape: List<Any?>) =
        if (shape[0] == Opcode.GOTO_16 || shape[0] == Opcode.GOTO_32) listOf(Opcode.GOTO) + shape.drop(1) else shape
}
