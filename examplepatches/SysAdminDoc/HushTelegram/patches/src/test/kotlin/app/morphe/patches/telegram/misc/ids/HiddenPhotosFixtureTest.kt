/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.ids

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.util.ControlFlow
import app.morphe.util.call
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origType
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Hide profile picture's places, on each build's own code. */
class HiddenPhotosFixtureTest {
    @Test fun `every place that draws a person's photo asks first and the stock code runs on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val (plan, missing) = context.resolveHiddenPhotos()
            assertNull("$name: $missing", missing)
            val stock = plan!!.readers.associate { it.method to ImmutableMethod.of(it.method) }
            // Counted off each build's dex: 13.4.3's web and Play builds read alike, Plus adds its own screens.
            val reads = stock.values.sumOf { method -> method.controlBody().count { it.reads(HP_USER_PHOTO_FIELD) } }
            assertEquals("$name: methods and reads", if (reads == 94) 51 to 94 else 42 to 77, plan.readers.count { it.pictures } to reads)
            plan.apply(context)

            for ((method, before) in stock) {
                val case = "$name: ${method.definingClass}->${method.name}"
                assertEquals("$case: register count", before.implementation!!.registerCount, method.implementation!!.registerCount)
                val reader = plan.readers.single { it.method === method }
                assertEquals("$case: only the reads changed", asked(before, reader), shape(method.controlBody()))
                assertEquals("$case: handlers", handlers(before), handlers(method))
                // Every read, its answer and its cast run straight through, inside the same try block.
                val flow = ControlFlow.of(method)
                val body = method.controlBody()
                for (at in body.indices.filter { body[it].controlRef() == HP_PHOTO_HOOK || body[it].controlRef() == HP_FULL_PHOTO_HOOK }) {
                    assertTrue("$case: nothing jumps between the hook at $at and its answer", flow.normal.withIndex().none { (from, to) ->
                        (at + 1 in to && from != at) || (at + 2 in to && from != at + 1) })
                    assertEquals("$case: one handler for all three", flow.exceptional[at], flow.exceptional[at + 1])
                }
            }
            // Nothing that draws a person's photo still reads it by itself, and nothing that writes one was touched.
            for (host in hosts(build)) for (method in context.tgMutableClassDefBy(host.type).methods) {
                val body = method.controlBody()
                if (host.origType != "Lorg/telegram/messenger/FileRefController;" && body.none { it.writesPhoto() }) {
                    assertTrue("$name: ${method.definingClass}->${method.name} still draws a photo it read itself",
                        body.none { it.reads(HP_USER_PHOTO_FIELD) } || !drawsFile(body))
                }
                if (body.any { it.controlRef() == HP_PHOTO_HOOK }) assertTrue("$name: $method writes a photo", body.none { it.writesPhoto() })
            }
        }
    }

    @Test fun `the places a picture is set, sent to a widget or put on a notification are among them`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val plan = context.resolveHiddenPhotos().first!!
            val owners = plan.readers.filter { it.pictures }.map { context.tgMutableClassDefBy(it.method.definingClass).origType }
            for (kept in listOf("ImageReceiver", "NotificationsController", "MediaDataController", "MusicPlayerService", "voip/VoIPService")) {
                assertTrue("${build.name}: $kept", "Lorg/telegram/messenger/$kept;" in owners)
            }
            // Chat bubbles and lists of people read a photo only to see whether it changed: ImageReceiver draws theirs.
            assertTrue("${build.name}: the profile", PROFILE in owners)
            assertEquals("${build.name}: the moving picture", setOf(HP_RECEIVER, PROFILE), plan.readers.filter { it.moving }.map { it.method.definingClass }.toSet())
        }
    }

    @Test fun `a profile's page of pictures is emptied before Telegram fills it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveHiddenPhotos().first!!
            val method = plan.pager.method
            val before = shape(method.controlBody())
            val handlers = handlers(method)
            plan.apply(context)
            val body = method.controlBody()
            val at = body.indices.single { body[it].controlRef() == HP_PAGER_HOOK }
            assertEquals("$name: the full user is asked for right after", HP_GET_FULL, body[at + 1].controlRef())
            assertEquals("$name: the same dialog", body[at + 1].namedRegisters().drop(1), body[at].namedRegisters().drop(1))
            val copied = body.take(at).last { it.call()?.toString() == "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V" }
            assertEquals("$name: the list Telegram is about to read", copied.namedRegisters().first(), body[at].namedRegisters().first())
            val full = body[at + 2].namedRegisters()
            assertEquals("$name: the full user goes through the hook",
                listOf(Opcode.MOVE_RESULT_OBJECT, Opcode.INVOKE_STATIC, Opcode.MOVE_RESULT_OBJECT, Opcode.CHECK_CAST), body.subList(at + 2, at + 6).map { it.opcode })
            assertEquals("$name: the full user goes through the hook", HP_PAGER_FULL_HOOK, body[at + 3].controlRef())
            for (each in at + 3..at + 5) assertEquals("$name: and back where it was", full, body[each].namedRegisters())
            // No picture and no full user is what Telegram has for someone without one, and it checks both.
            assertTrue("$name: a missing full user is checked for", body[at + 6].opcode == Opcode.IF_EQZ && body[at + 6].namedRegisters() == full)
            assertEquals("$name: the rest is Telegram's", before, shape(body.filterIndexed { index, _ -> index != at && index !in at + 3..at + 5 }))
            assertEquals("$name: handlers", handlers, handlers(method))
            val flow = ControlFlow.of(method)
            assertTrue("$name: every way in runs the hook", flow.normal.withIndex().none { (from, to) -> at + 1 in to && from != at })
        }
    }

    @Test fun `a build that draws a picture another way goes without and stays as it was`() {
        for (build in Fixtures.declaredBuilds()) {
            val broken = mapOf<String, (BytecodePatchContext) -> Unit>(
                "no moving picture in the profile" to { c -> for (method in c.tgMutableClassDefBy(PROFILE).methods) {
                    val body = method.controlBody()
                    if (body.any { it.controlRef() == HP_MOVING }) body.indices.filter { body[it].controlRef() == HP_FULL_PHOTO_FIELD }
                        .forEach { method.replaceInstruction(it, "nop") }
                } },
                "no list of loaded pictures" to { c ->
                    val type = pagesType(c)
                    c.tgMutableClassDefBy("Lorg/telegram/messenger/MessagesController;").methods.removeAll {
                        it.returnType == type && it.parameterTypes.map(CharSequence::toString) == listOf("J") }
                },
                "no flag" to { c -> c.tgMutableClassDefBy(app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS).methods.removeAll { it.origName == "hiddenPhotos" } },
            )
            for ((case, change) in broken) {
                val context = context(build)
                change(context)
                val before = state(context, build)
                val (plan, missing) = context.resolveHiddenPhotos()
                assertNull("${build.name}: $case", plan)
                assertNotNull("${build.name}: $case", missing)
                assertEquals("${build.name}: $case changes nothing", before, state(context, build))
            }
        }
    }

    /** The class that holds the pictures Telegram loaded, off the pager's own cast. */
    private fun pagesType(c: BytecodePatchContext): String {
        val body = c.resolveHiddenPhotos().first!!.pager.method.controlBody()
        val copy = body.indexOfFirst { it.call()?.toString() == "Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V" }
        return (body.take(copy).last { it.opcode == Opcode.CHECK_CAST } as com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction).reference.toString()
    }

    private fun Instruction.reads(field: String) = opcode == Opcode.IGET_OBJECT && controlRef() == field
    private fun Instruction.writesPhoto() = opcode in setOf(Opcode.IPUT, Opcode.IPUT_WIDE, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN) &&
        controlRef()!!.let { it == HP_USER_PHOTO_FIELD || it.startsWith("$HP_USER_PHOTO->") }

    /** [before] with each photo its reader asks for read through the hook, its answer and its cast. */
    private fun asked(before: Method, reader: PhotoReader): List<List<Any?>> = before.controlBody().flatMap { each ->
        val hook = when {
            reader.pictures && each.reads(HP_USER_PHOTO_FIELD) -> HP_PHOTO_HOOK to HP_USER_PHOTO
            reader.moving && each.reads(HP_FULL_PHOTO_FIELD) -> HP_FULL_PHOTO_HOOK to "Lorg/telegram/tgnet/TLRPC\$Photo;"
            else -> null
        } ?: return@flatMap shape(listOf(each))
        val (into, owner) = each.namedRegisters()
        listOf(listOf(Opcode.INVOKE_STATIC, listOf(owner), hook.first), listOf(Opcode.MOVE_RESULT_OBJECT, listOf(into), null),
            listOf(Opcode.CHECK_CAST, listOf(into), hook.second))
    }

    private fun shape(body: List<Instruction>): List<List<Any?>> = body.filter { it.opcode != Opcode.NOP }.map { each ->
        val opcode = if (each.opcode == Opcode.GOTO_16 || each.opcode == Opcode.GOTO_32) Opcode.GOTO else each.opcode
        listOf(opcode, each.namedRegisters(), each.controlRef())
    }

    private fun handlers(method: Method) = method.implementation!!.tryBlocks.map { block -> block.exceptionHandlers.map { it.exceptionType } }

    private fun state(c: BytecodePatchContext, build: File) = (hosts(build).map { it.type } + HIDDEN_PHOTOS).associateWith { type ->
        c.tgMutableClassDefBy(type).methods.associate { "$it" to app.morphe.stateDigest(shape(it.controlBody())) }
    }

    private fun context(build: File): BytecodePatchContext = PatchContexts.of(ExtensionDex.classes() + hosts(build))

    companion object {
        private val HOSTS = KeptClasses<String, ClassDef>()

        /** Every class of [build] that draws a person's photo or fills a profile's page of pictures, and the types the stubs name. */
        internal fun hosts(build: File): List<ClassDef> = HOSTS.hostsOf(FixtureDex.inputIdentity(build)) {
            val drawing = FixtureDex.classesWhere(build, { true }) { method ->
                val body = method.controlBody()
                body.any { it.controlRef() == HP_USER_PHOTO_FIELD } && drawsFile(body) || body.any { it.controlRef() == HP_MOVING }
            }
            (drawing + FixtureDex.classes(build, HIDDEN_PHOTO_TYPES).values).distinctBy { it.type }
        }

        private fun drawsFile(body: List<Instruction>) = body.any { each ->
            each.opcode == Opcode.INSTANCE_OF && each.controlRef() == HP_EMPTY_PHOTO || each.opcode == Opcode.IGET_OBJECT &&
                each.controlRef()!!.let { it.startsWith("$HP_USER_PHOTO->photo_") || it.startsWith("$HP_USER_PHOTO->strippedBitmap:") }
        }
    }
}
