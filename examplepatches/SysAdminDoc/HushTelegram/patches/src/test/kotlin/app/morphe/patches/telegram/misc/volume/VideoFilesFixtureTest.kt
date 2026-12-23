/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.volume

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
import app.morphe.util.namedRegisters
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Video files playing in Telegram's player (#121): the two questions it answers, and every place that keeps Telegram's answer. */
class VideoFilesFixtureTest {
    private fun contextFor(hosts: List<ClassDef>) = PatchContexts.of((ExtensionDex.classes() + hosts).distinctBy { it.type })

    @Test fun `both questions ask the extension first and every folder and send keeps Telegram's answer`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = contextFor(videoFilesHosts(build))
            val plan = context.resolveVideoFiles()
            assertNull("$name: ${plan.missing}", plan.missing)
            assertEquals("$name: the two questions", listOf("isVideoDocument", "canStreamVideo"), plan.entries.map { it.method.origName })
            assertEquals(listOf(VIDEO_FILES_PLAYS, VIDEO_FILES_STREAMS), plan.entries.map { it.hook })

            // Every question FileLoader and SendMessagesHelper ask, plus ImageLoader's preview task and
            // PhotoViewer's bot results, in the whole app.
            fun asked(type: String, refs: Set<String>) = context.tgMutableClassDefBy(type).methods.sumOf { m -> m.controlBody().count { it.controlRef() in refs } }
            val byOwner = plan.swaps.groupBy { it.method.origDefiningClass }
            assertEquals("$name: FileLoader's folders", asked(EXTERNAL_LOADER, setOf(IS_VIDEO_DOCUMENT)), byOwner.getValue(EXTERNAL_LOADER).size)
            assertTrue("$name: FileLoader asks", byOwner.getValue(EXTERNAL_LOADER).isNotEmpty())
            assertEquals("$name: SendMessagesHelper's questions", asked(VF_SEND_HELPER, setOf(IS_VIDEO_DOCUMENT, IS_VIDEO_MESSAGE)),
                byOwner.getValue(VF_SEND_HELPER).size)
            assertTrue("$name: both kinds of question are sent stock", byOwner.getValue(VF_SEND_HELPER).map { it.asks }.toSet().containsAll(
                listOf(IS_VIDEO_DOCUMENT)))
            val previews = byOwner.filterKeys { it != EXTERNAL_LOADER && it != VF_SEND_HELPER }.values.flatten()
            assertEquals("$name: two folder picks outside FileLoader", 2, previews.size)
            assertEquals("$name: one is PhotoViewer's", 1, previews.count { it.method.origDefiningClass == VF_PHOTO_VIEWER })
            val task = previews.single { it.method.origDefiningClass != VF_PHOTO_VIEWER }.method
            assertEquals("$name: the other is a preview task's run", listOf("run", "Ljava/lang/Runnable;"),
                listOf(task.origName, context.tgMutableClassDefBy(task.definingClass).interfaces.singleOrNull()))
            for (pick in previews) {
                val body = pick.method.controlBody()
                assertTrue("$name: ${pick.method.origName} picks a folder after asking",
                    body.subList(pick.index + 2, pick.index + 10).any { it.controlRef() == LOADER_DIRECTORY })
            }

            val stock = (plan.entries.map { it.method } + plan.swaps.map { it.method }).distinct().associate { it.toString() to ImmutableMethod.of(it) }
            context.writeVideoFilesStubs()
            plan.apply()

            // A swap changes only the call it names: same opcode, same register, Telegram's answer.
            for ((method, sites) in plan.swaps.groupBy { it.method }) {
                val before = stock.getValue(method.toString()).controlBody()
                val after = method.controlBody()
                assertEquals("$name: ${method.name} keeps its length", before.size, after.size)
                val swapped = sites.map { it.index }.toSet()
                for (i in before.indices) {
                    if (i in swapped) {
                        val site = sites.single { it.index == i }
                        assertEquals("$name: ${method.name} $i asked", site.asks, before[i].controlRef())
                        assertEquals("$name: ${method.name} $i", listOf(before[i].opcode, site.hook, before[i].namedRegisters()),
                            listOf(after[i].opcode, after[i].controlRef(), after[i].namedRegisters()))
                    } else {
                        assertEquals("$name: ${method.name} $i", listOf(before[i].opcode, before[i].controlRef(), before[i].namedRegisters()),
                            listOf(after[i].opcode, after[i].controlRef(), after[i].namedRegisters()))
                    }
                }
            }

            // Each question asks the extension first, a yes answers true, and a no goes on to Telegram's own code.
            for (entry in plan.entries) {
                val method = entry.method
                val stockMethod = stock.getValue(method.toString())
                val before = stockMethod.controlBody()
                val after = method.controlBody()
                val self = method.implementation!!.registerCount - method.parameterTypes.size - if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1
                assertEquals("$name: ${method.origName} asks", listOf(Opcode.INVOKE_STATIC_RANGE, entry.hook, listOf(self)),
                    listOf(after[0].opcode, after[0].controlRef(), after[0].namedRegisters()))
                assertEquals(listOf(Opcode.MOVE_RESULT, listOf(0)), listOf(after[1].opcode, after[1].namedRegisters()))
                assertEquals(Opcode.IF_EQZ, after[2].opcode)
                assertEquals(listOf(Opcode.CONST_4, 1), listOf(after[3].opcode, (after[3] as NarrowLiteralInstruction).narrowLiteral))
                assertEquals(listOf(Opcode.RETURN, listOf(0)), listOf(after[4].opcode, after[4].namedRegisters()))
                val flow = ControlFlow.of(method)
                assertEquals("$name: ${method.origName}'s no goes to Telegram's first instruction", setOf(3, VIDEO_FILES_ENTRY_SIZE), flow.normal[2].toSet())
                assertTrue("$name: nothing else reaches the hook", (1 until flow.normal.size).none { 0 in flow.normal[it] })
                assertEquals("$name: ${method.origName} keeps its code", before.map { listOf(it.opcode, it.controlRef(), it.namedRegisters()) },
                    after.drop(VIDEO_FILES_ENTRY_SIZE).map { listOf(it.opcode, it.controlRef(), it.namedRegisters()) })
                val stockFlow = ControlFlow.of(stockMethod)
                for (i in before.indices) {
                    assertEquals("$name: ${method.origName} $i branches", stockFlow.normal[i].map { it + VIDEO_FILES_ENTRY_SIZE }.toSet(),
                        flow.normal[i + VIDEO_FILES_ENTRY_SIZE].toSet())
                }
            }

            // The stubs read what their names say.
            fun stub(stub: String) = context.tgMutableClassDefBy(VIDEO_FILES).methods.single { it.origName == stub && AccessFlags.STATIC.isSet(it.accessFlags) }
                .controlBody().map { it.controlRef() }
            assertTrue(name, IS_VIDEO_DOCUMENT in stub("stockIsVideoDocument"))
            assertTrue(name, IS_VIDEO_MESSAGE in stub("stockIsVideoMessage"))
            assertTrue(name, "$EXTERNAL_MESSAGE->getDocument()$EXTERNAL_DOCUMENT" in stub("messageDocument"))
            assertTrue(name, "$EXTERNAL_DOCUMENT->attributes:Ljava/util/ArrayList;" in stub("documentAttributes"))
            assertTrue(name, "$EXTERNAL_DOCUMENT->mime_type:Ljava/lang/String;" in stub("documentMime"))
            assertTrue(name, "$EXTERNAL_DOCUMENT->dc_id:I" in stub("documentDc"))
            assertTrue(name, "$VF_ATTRIBUTE->file_name:Ljava/lang/String;" in stub("attributeName"))
            assertTrue(name, VF_NAME in stub("attributeIsName"))
            assertTrue(name, VF_ENCRYPTED in stub("documentEncrypted"))
        }
    }

    @Test fun `a build without a folder pick or SendMessagesHelper goes without and changes nothing`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val hosts = videoFilesHosts(build)
            val full = contextFor(hosts).resolveVideoFiles()
            assertNull("$name: ${full.missing}", full.missing)
            val owners = setOf(EXTERNAL_LOADER, VF_SEND_HELPER, VF_PHOTO_VIEWER)
            val previewTask = full.swaps.single { it.method.origDefiningClass !in owners }.method.definingClass
            val viewer = full.swaps.single { it.method.origDefiningClass == VF_PHOTO_VIEWER }.method.definingClass
            val sender = full.swaps.first { it.method.origDefiningClass == VF_SEND_HELPER }.method.definingClass
            for ((case, gone) in listOf("Telegram no longer picks a video's folder in two places outside FileLoader (1)" to previewTask,
                    "Telegram no longer picks a video's folder in two places outside FileLoader (1)" to viewer,
                    "SendMessagesHelper is missing" to sender)) {
                val context = contextFor(hosts.filter { it.type != gone })
                val before = state(context)
                val plan = context.resolveVideoFiles()
                assertEquals("$name: $case", case, plan.missing)
                assertTrue(name, plan.entries.isEmpty() && plan.swaps.isEmpty())
                assertEquals("$name: $case changes nothing", before, state(context))
            }
        }
    }

    @Test fun `a build without the switch's flag refuses`() {
        val build = Fixtures.declaredBuilds().first()
        val context = contextFor(videoFilesHosts(build))
        context.tgMutableClassDefBy(SETTINGS_STATUS_TYPE).methods.removeAll { it.origName == "videoFiles" }
        val refused = runCatching { context.resolveVideoFiles() }.exceptionOrNull()
        assertNotNull("${build.name}: a missing flag refuses", refused)
    }

    private fun state(context: BytecodePatchContext) = listOf(EXTERNAL_MESSAGE, EXTERNAL_LOADER, VIDEO_FILES).associateWith { type ->
        context.tgMutableClassDefBy(type).methods.map { m -> m.toString() to m.controlBody().map { listOf(it.opcode, it.controlRef(), it.namedRegisters()) } }
    }

    private companion object {
        const val SETTINGS_STATUS_TYPE = "Lapp/hushtelegram/extension/telegram/settings/SettingsStatus;"
    }
}

private val VIDEO_FILES_HOSTS = KeptClasses<String, ClassDef>()

private val VIDEO_FILES_FIXED = setOf(
    EXTERNAL_MESSAGE, EXTERNAL_DOCUMENT, EXTERNAL_LOADER, VF_SEND_HELPER, "Lorg/telegram/messenger/ImageLoader;",
    "Lorg/telegram/tgnet/TLRPC\$Message;", VF_ATTRIBUTE, VF_NAME, VF_ENCRYPTED, "Lorg/telegram/tgnet/TLObject;",
)

/**
 * Every class that asks whether a document or a message is a video, read off the whole build so the
 * patch's one-of-a-kind checks see what they'd see in the app, with the classes its stubs read.
 */
internal fun videoFilesHosts(build: File): List<ClassDef> = VIDEO_FILES_HOSTS.hostsOf(build.path) {
    FixtureDex.namedBy(build) {
        val asking = FixtureDex.classesWhere(build, { true }) { m: Method ->
            m.controlBody().any { it.controlRef().let { ref -> ref == IS_VIDEO_DOCUMENT || ref == IS_VIDEO_MESSAGE || ref == LOADER_DIRECTORY } }
        }
        (asking + FixtureDex.classes(build, VIDEO_FILES_FIXED).values).distinctBy { it.type }.map(ImmutableClassDef::of)
    }
}
