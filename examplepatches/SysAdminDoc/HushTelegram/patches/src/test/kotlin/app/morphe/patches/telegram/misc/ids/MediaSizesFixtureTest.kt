/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlField
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgClassDefByOrNull
import app.morphe.util.names.tgMutableClassDefBy
import app.morphe.util.refusedByVerifier
import app.morphe.util.writesReaching
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private const val MEASURE = "Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F"

/** The classes that load the label's paint, the message cell and Telegram's theme among them, and what a size is read from. */
internal fun mediaSizesHosts(build: File): Map<String, ClassDef> =
    FixtureDex.classesWhere(build, { true }) { m -> m.controlBody().any { it.controlString() == MS_LABEL_PAINT } }.associateBy { it.type } +
        FixtureDex.classes(build, MS_TYPES)

/** File sizes on media (#169): the label's place, the finished picture and the lengths reach the extension, on each build's own code. */
class MediaSizesFixtureTest {
    private fun context(build: File) = PatchContexts.of(ExtensionDex.classes() + mediaSizesHosts(build).values)

    private fun BytecodePatchContext.stub(name: String) = tgMutableClassDefBy(MEDIA_SIZES).methods.single { it.origName == name }.controlBody()

    private fun Instruction.shape() = listOf(if (opcode == Opcode.GOTO_16 || opcode == Opcode.GOTO_32) Opcode.GOTO else opcode, namedRegisters(), controlRef(),
        (this as? NarrowLiteralInstruction)?.narrowLiteral)

    private fun into(flow: ControlFlow, at: Int) = flow.normal.indices.filter { at in flow.normal[it] }

    /** [changed] is [stock] with only the instructions at [added] put in. */
    private fun assertStockKept(case: String, stock: Method, changed: Method, added: Set<Int>) {
        assertEquals("$case: register count", stock.implementation!!.registerCount, changed.implementation!!.registerCount)
        val before = stock.controlBody().filter { it.opcode != Opcode.NOP }.map { it.shape() }
        val after = changed.controlBody().filterIndexed { i, it -> i !in added && it.opcode != Opcode.NOP }.map { it.shape() }
        assertEquals("$case: nothing gone", before.size, after.size)
        for (i in before.indices) assertEquals("$case: stock $i", before[i], after[i])
        assertEquals("$case: handlers", stock.implementation!!.tryBlocks.size, changed.implementation!!.tryBlocks.size)
    }

    private fun BytecodePatchContext.refusals(method: Method) = refusedByVerifier(method, { tgClassDefByOrNull(it)?.superclass },
        { type -> tgClassDefByOrNull(type)?.let { AccessFlags.INTERFACE.isSet(it.accessFlags) } }).size

    @Test fun `a picture's label and its finished drawing reach the extension on every path`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val (found, missing) = context.resolveMediaSizes()
            assertNull("$name: $missing", missing)
            val plan = found!!
            val stock = ImmutableMethod.of(plan.overlays)
            val refused = context.refusals(stock)
            plan.applyTo(context)
            val after = plan.overlays.controlBody()
            val flow = ControlFlow.of(plan.overlays)

            // Telegram's own label: the rectangle, right after its four sides are set and before its corners are.
            val label = after.indices.single { after[it].controlRef() == MS_LABEL_AT }
            assertEquals("$name: the sides are set first", MS_RECT_SET, after[label - 1].controlRef())
            assertEquals("$name: the same rectangle", after[label - 1].namedRegisters().take(1), after[label].namedRegisters())
            assertTrue("$name: the picture's corners come next", (1..2).any { after[label + it].controlRef() == "$MS_IMAGE->roundRadius:[I" })
            assertEquals("$name: only from there", listOf(label - 1), into(flow, label))

            // The finished picture: this and the canvas, once the label is drawn, and also when there's none.
            val draw = after.indices.single { after[it].controlRef() == MS_DRAW }
            val self = plan.overlays.implementation!!.registerCount - 2
            assertEquals("$name: the cell and its canvas", listOf(self, self + 1), after[draw].namedRegisters())
            for (register in listOf(self, self + 1)) assertEquals("$name: v$register still holds what the method was given", setOf(-1), flow.writesReaching(draw, register))
            assertTrue("$name: after the label's back and text", after.subList(label, draw).let { body ->
                body.any { it.call()?.name == "drawRoundRect" } && body.any { it.controlRef() == "Landroid/text/Layout;->draw(Landroid/graphics/Canvas;)V" } })
            assertTrue("$name: a picture without a label gets there from further up", into(flow, draw).any { it < label })
            assertEquals("$name: nothing goes past it", listOf(draw), into(flow, draw + 1))
            assertStockKept(name, stock, plan.overlays, setOf(label, draw))
            assertEquals("$name: the verifier's answer", refused, context.refusals(plan.overlays))
        }
    }

    @Test fun `each length but a video's goes through the extension before it's measured`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val (found, missing) = context.resolveMediaSizes()
            assertNull("${build.name}: $missing", missing)
            val plan = found!!
            assertEquals("${build.name}: written by one method and measured by another", 2, plan.lengths.size)
            val stock = plan.lengths.keys.associateWith { ImmutableMethod.of(it) }
            val refused = stock.mapValues { context.refusals(it.value) }
            plan.applyTo(context)
            val labelInk = context.stub("labelInk").first().controlRef()
            val paints = mutableSetOf<String?>()
            for ((method, old) in stock) {
                val case = "${build.name}: ${method.name}"
                val after = method.controlBody()
                val flow = ControlFlow.of(method)
                val hook = if (method.returnType == "I") MS_MEASURED else MS_LENGTH
                val hooks = after.indices.filter { after[it].controlRef() == hook }
                assertTrue("$case: only its own hook", after.none { it.controlRef() in setOf(MS_MEASURED, MS_LENGTH) - hook })
                assertTrue("$case: a length", hooks.isNotEmpty())
                for (at in hooks) {
                    val (cell, text) = after[at].namedRegisters()
                    assertTrue("$case: Telegram writes the time", after[at - 2].let { it.opcode == Opcode.INVOKE_STATIC &&
                        it.controlRef()!!.startsWith("Lorg/telegram/messenger/AndroidUtilities;->") && it.call()!!.returnType == "Ljava/lang/String;" })
                    assertEquals("$case: the text it wrote", listOf(text), after[at - 1].namedRegisters())
                    assertEquals("$case: the answer takes its place", Opcode.MOVE_RESULT_OBJECT to listOf(text), after[at + 1].let { it.opcode to it.namedRegisters() })
                    // The cell: the method's own this, or a copy it made of it.
                    val self = old.implementation!!.registerCount - 1 - old.parameterTypes.size
                    val held = flow.writesReaching(at, cell)
                    assertTrue("$case: the cell at $at", if (cell == self) held == setOf(-1) else held.all { it >= 0 &&
                        after[it].opcode in setOf(Opcode.MOVE_OBJECT, Opcode.MOVE_OBJECT_FROM16) && after[it].namedRegisters() == listOf(cell, self) })
                    // And the longer text is what gets measured, so the bubble fits it.
                    val measured = (at + 2..at + 4).first { after[it].controlRef() == MEASURE }
                    assertEquals("$case: measured with the size in it", text, after[measured].namedRegisters()[1])
                    val loaded = flow.writesReaching(measured, after[measured].namedRegisters()[0])
                    assertTrue("$case: one of Telegram's paints at $at", loaded.isNotEmpty() && loaded.all { it >= 0 && after[it].opcode == Opcode.SGET_OBJECT })
                    paints += loaded.map { after[it].controlRef() }
                }
                assertStockKept(case, old, method, hooks.flatMap { listOf(it, it + 1) }.toSet())
                assertEquals("$case: the verifier's answer", refused.getValue(method), context.refusals(method))
            }
            assertTrue("${build.name}: a voice message's time and a round video's", paints.size >= 2)
            assertTrue("${build.name}: never a video's, whose size is on its picture", labelInk !in paints)
        }
    }

    @Test fun `every stub reads the message, its media and Telegram's own label and calls nothing that loads or sends`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveMediaSizes().first!!
            val cell = plan.overlays.definingClass
            plan.applyTo(context)
            val stubs = listOf("cellMessage", "messageType", "livePhoto", "documentSize", "messagePhotoSizes", "photoSize", "sizeWords", "pictureBounds",
                "labelAlpha", "labelBack", "labelInk", "labelColor").associateWith { context.stub(it) }
            fun refs(stub: String) = stubs.getValue(stub).mapNotNull { it.controlRef() }.filter { "->" in it }

            val shown = stubs.getValue("cellMessage").mapNotNull { it.controlField() }.single()
            assertEquals("$name: the cell's message", listOf(cell, FD_MESSAGE), listOf(shown.definingClass, shown.origType))
            assertEquals(listOf("$FD_MESSAGE->type:I"), refs("messageType"))
            assertEquals(listOf("$FD_MESSAGE->isLivePhoto()Z"), refs("livePhoto"))
            // A size is a field of what the message already carries.
            val document = "Lorg/telegram/tgnet/TLRPC\$Document;"
            val media = "Lorg/telegram/tgnet/TLRPC\$MessageMedia;"
            val photo = "Lorg/telegram/tgnet/TLRPC\$Photo;"
            assertEquals(listOf("$FD_MESSAGE->getDocument()$document", "$document->size:J"), refs("documentSize"))
            assertEquals(listOf("$FD_MESSAGE->messageOwner:$FD_TL_MESSAGE", "$FD_TL_MESSAGE->media:$media", "$media->photo:$photo",
                "$photo->sizes:Ljava/util/ArrayList;"), refs("messagePhotoSizes"))
            assertEquals(listOf("Lorg/telegram/tgnet/TLRPC\$PhotoSize;->size:I"), refs("photoSize"))
            assertEquals(listOf("Lorg/telegram/messenger/AndroidUtilities;->formatFileSize(JZZ)Ljava/lang/String;"), refs("sizeWords"))

            // The place and the paints are the ones Telegram's own label is drawn with, a little further up in the same method.
            val drawing = plan.overlays.controlBody()
            val label = drawing.indexOfFirst { it.controlRef() == MS_LABEL_AT }
            val above = drawing.take(label).mapNotNull { it.controlRef() }
            assertEquals("$name: the picture", refs("pictureBounds").drop(1), listOf("$MS_IMAGE->isVisible:Z", "$MS_IMAGE->imageX:F", "$MS_IMAGE->imageY:F",
                "$MS_IMAGE->imageW:F", "$MS_IMAGE->imageH:F", MS_RECT_SET))
            for (stub in listOf("pictureBounds", "labelAlpha", "labelBack", "labelInk", "labelColor")) for (ref in refs(stub).filter { "ImageReceiver;->" !in it && it != MS_RECT_SET })
                assertTrue("$name: $stub reads $ref, which the label doesn't", ref in above)
            assertEquals("$name: the back's paint by name", MS_LABEL_PAINT, stubs.getValue("labelBack").mapNotNull { it.controlString() }.single())
            assertNotEquals("$name: the text's paint isn't the back's", refs("labelInk"), refs("labelBack"))
        }
    }

    @Test fun `a cell whose label or lengths changed says so and is left alone`() {
        val changes = listOf<Triple<String, String, BytecodePatchContext.(MediaSizesPlan) -> Unit>>(
            Triple("no label rectangle", "the label on a message's picture") { it.overlays.replaceInstruction(it.labelled - 1, "nop") },
            // Plus writes another time in the method that measures, so it says the length is gone and not the method.
            Triple("nothing measures a length", "a message's length") { plan ->
                val method = plan.lengths.keys.last()
                for (site in plan.lengths.getValue(method)) (site.at..site.at + 1).first { method.controlBody()[it].controlRef() == MEASURE }
                    .let { method.replaceInstruction(it, "nop") }
            },
            Triple("a length written twice over", "the method that writes a message's length") { plan ->
                val method = plan.lengths.keys.first()
                val owner = tgMutableClassDefBy(method.definingClass)
                owner.methods.add(app.morphe.patcher.util.proxy.mutableTypes.MutableMethod(ImmutableMethod(method.definingClass, method.name + "Twice", method.parameters,
                    method.returnType, method.accessFlags, null, null, method.implementation)))
            },
        )
        for (build in Fixtures.declaredBuilds()) for ((case, why, change) in changes) {
            val name = "${build.name}, $case"
            val context = context(build)
            val plan = context.resolveMediaSizes().first!!
            context.change(plan)
            val before = plan.methods.associate { it.toString() to it.controlBody().map { i -> i.shape() } }
            val (none, missing) = context.resolveMediaSizes()
            assertNull(name, none)
            assertTrue("$name: $missing", why in missing.orEmpty())
            assertEquals("$name: looking changes nothing", before, plan.methods.associate { it.toString() to it.controlBody().map { i -> i.shape() } })
            assertEquals("$name: the stub stays empty", listOf(Opcode.CONST_4, Opcode.RETURN_OBJECT), context.stub("cellMessage").map { it.opcode })
        }
    }
}
