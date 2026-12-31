/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

import app.morphe.ExtensionDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.extension.localRegisterCount
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.SwitchPayload
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Stop a video's download when you close it: four calls to the extension, and the rest of Telegram's code as it was. */
class VideoDownloadsFixtureTest {
    @Test fun `a stream, a download asked for and the viewer leaving a video reach the extension, and Telegram's code stays`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + KeepVideosMutedFixtureTest().hosts(build))
            val plan = context.resolveVideoDownloads()
            assertEquals(name, null, plan.missing)
            assertEquals("$name: the stream's open, the download call, the viewer's close and its move",
                listOf(VIDEO_STREAM_OPENED, VIDEO_DOWNLOAD_ASKED, VIDEO_VIEWER_LEFT, VIDEO_VIEWER_LEFT), plan.edits.map { it.hook })
            val stock = plan.edits.map { ImmutableMethod.of(it.method) }
            assertEquals(emptyList<String>(), PatchLogCapture.warnings { keepVideosMutedPatch.execute(context) })
            assertEquals("$name: stopVideoDownloads", 1L, (context.tgMutableClassDefBy(SETTINGS_STATUS).methods
                .single { it.origName == "stopVideoDownloads" }.controlBody().first() as WideLiteralInstruction).wideLiteral)

            for ((edit, old) in plan.edits.zip(stock)) {
                val case = "$name ${old.definingClass}->${old.name}"
                val added = edit.index until edit.index + edit.size
                assertStockKept(case, old, edit.method, added)
                val hook = edit.method.controlBody().slice(added)
                val before = old.controlBody()
                when (edit.hook) {
                    VIDEO_STREAM_OPENED -> {
                        // Right after the stream puts itself, by its own register, on the list of open streams.
                        val put = before[edit.index - 1].takeIf { it.opcode == Opcode.INVOKE_VIRTUAL } ?: before[edit.index - 2]
                        assertTrue(case, put.origRef()!!.endsWith("->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"))
                        val self = put.namedRegisters()[2]
                        assertEquals("$case: the stream", listOf(self), hook.single().namedRegisters())
                        val own = old.localRegisterCount()
                        assertTrue("$case: the stream's own this", self == own || before.first().namedRegisters() == listOf(self, own))
                        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.single().opcode)
                    }
                    VIDEO_DOWNLOAD_ASKED -> {
                        assertEquals("$case: first thing", 0, edit.index)
                        assertEquals(Opcode.INVOKE_STATIC_RANGE, hook.single().opcode)
                        assertEquals("$case: the document", listOf(old.localRegisterCount() + 1), hook.single().namedRegisters())
                    }
                    else -> {
                        assertEquals("$case: first thing", 0, edit.index)
                        assertEquals(listOf(Opcode.MOVE_OBJECT_FROM16, Opcode.IGET_OBJECT, Opcode.INVOKE_STATIC), hook.map { it.opcode })
                        assertEquals("$case: this", listOf(0, old.localRegisterCount()), hook[0].namedRegisters())
                        assertEquals(listOf(0, 0), hook[1].namedRegisters())
                        assertEquals(listOf(0), hook[2].namedRegisters())
                        // The message whose own file Telegram cancels there.
                        val field = hook[1].controlField().toString()
                        assertTrue("$case: Telegram cancels that message's download", before.indices.any { i ->
                            before[i].controlField()?.toString() == field && before.getOrNull(i + 1)?.controlRef() == "$EXTERNAL_MESSAGE->getDocument()$EXTERNAL_DOCUMENT" &&
                                before.getOrNull(i + 3)?.controlRef() == "$EXTERNAL_LOADER->cancelLoadFile($EXTERNAL_DOCUMENT)V"
                        })
                    }
                }
                assertEquals("$case: ${edit.hook}", edit.hook, hook.last().controlRef())
            }
            val close = plan.edits[2].method
            assertTrue("$name: the close asks about the Downloads list", close.controlBody().any { it.controlRef() == EXTERNAL_MARK })
            assertEquals("$name: the move", listOf("I", "Z"), plan.edits[3].method.parameterTypes.map(CharSequence::toString))

            val stubs = context.tgMutableClassDefBy(VIDEO_DOWNLOADS)
            fun refs(called: String) = stubs.methods.single { it.origName == called }.controlBody().mapNotNull { it.controlRef() }
            val loader = EXTERNAL_LOADER
            assertEquals("$name: cancel", listOf("$loader->getInstance(I)$loader", EXTERNAL_DOCUMENT, "$loader->cancelLoadFile($EXTERNAL_DOCUMENT)V"), refs("cancel"))
            assertEquals("$name: loading", listOf("$loader->getInstance(I)$loader", "$loader->isLoadingFile(Ljava/lang/String;)Z"), refs("loading"))
            assertEquals("$name: fileName", listOf(EXTERNAL_TL_OBJECT, "$loader->getAttachFileName($EXTERNAL_TL_OBJECT)Ljava/lang/String;"), refs("fileName"))
            assertEquals("$name: streamParent", listOf(EXTERNAL_STREAM, "$EXTERNAL_STREAM->parentObject:Ljava/lang/Object;"), refs("streamParent"))
            assertEquals("$name: streamAccount", listOf(EXTERNAL_STREAM, "$EXTERNAL_STREAM->currentAccount:I"), refs("streamAccount"))
            assertTrue("$name: streamDocument", refs("streamDocument").last().startsWith("$EXTERNAL_STREAM->"))
            val streaming = refs("streaming")
            assertTrue("$name: streaming $streaming", streaming.any { it.startsWith("$EXTERNAL_STREAM->allStreams:") } &&
                streaming.last().endsWith("->containsKey(Ljava/lang/Object;)Z"))
        }
    }

    /**
     * The stock body with the hook at [added] left out of the changed one, NOPs left out of both:
     * operands, branches and handlers, with GOTO_16 and GOTO_32 read as GOTO. A branch onto a NOP
     * reads as the kept instruction that NOP runs into, and the step into the hook as the step past it.
     */
    private fun assertStockKept(case: String, stock: Method, changed: Method, added: IntRange) {
        val before = shape(stock, IntRange.EMPTY)
        val after = shape(changed, added)
        assertEquals("$case: stock instructions", before.size, after.size)
        for (i in before.indices) assertEquals("$case: stock instruction $i", before[i], after[i])
        assertEquals("$case: handlers", handlers(stock), handlers(changed))
        val flow = ControlFlow.of(changed)
        assertTrue("$case: nothing else jumps onto the hook", flow.normal.withIndex().none { (at, to) -> at != added.first - 1 && added.first in to } &&
            flow.exceptional.none { added.first in it })
        for (at in added) assertEquals("$case: the hook runs straight on", listOf(at + 1), flow.normal[at])
    }

    private fun shape(method: Method, skip: IntRange): List<List<Any?>> {
        val body = method.controlBody()
        val flow = ControlFlow.of(method)
        val kept = body.indices.filter { it !in skip && body[it].opcode != Opcode.NOP }
        val place = kept.withIndex().associate { (at, index) -> index to at }
        fun at(target: Int): Any = if (target in skip) at(skip.last + 1) else place[target]
            ?: "a nop before ${kept.firstOrNull { it > target }?.let { place[it] } ?: "the end"}"
        fun places(targets: List<Int>) = targets.map { at(it) }
        return kept.map { i ->
            val instruction = body[i]
            listOf(kind(instruction.opcode), instruction.namedRegisters(), instruction.origRef(), (instruction as? WideLiteralInstruction)?.wideLiteral,
                (instruction as? SwitchPayload)?.switchElements?.map { it.key }, places(flow.normal[i]), places(flow.exceptional[i]))
        }
    }

    private fun handlers(method: Method) = method.implementation!!.tryBlocks.map { block -> block.exceptionHandlers.map { it.exceptionType } }

    private fun kind(opcode: Opcode) = if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode
}
