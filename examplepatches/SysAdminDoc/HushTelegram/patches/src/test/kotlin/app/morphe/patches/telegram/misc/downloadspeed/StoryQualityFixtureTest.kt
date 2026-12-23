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
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.localcontrols.controlBody
import app.morphe.patches.telegram.misc.localcontrols.controlRef
import app.morphe.patches.telegram.misc.localcontrols.controlString
import app.morphe.util.branchTarget
import app.morphe.util.namedRegisters
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.replaceInstruction
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableClassDef
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private val storyCensus = FixtureDex.ClassCensus()

private fun Instruction.number() = (this as? WideLiteralInstruction)?.wideLiteral

/** The classes the story switches edit: the one that picks a story's copy, StoryEntry and its video settings. */
internal fun storyClasses(build: File): Collection<ClassDef> {
    val found = FixtureDex.classesWhere(build, storyCensus, { true }) { method ->
        when {
            AccessFlags.STATIC.isSet(method.accessFlags) -> method.returnType == STORY_DOCUMENT && method.parameterTypes.map { it.toString() } == listOf("I", STORY_ITEM)
            method.returnType != "V" -> false
            method.parameterTypes.isEmpty() -> method.name == "run" && method.controlBody().any { it.controlString() == STORY_BITRATE_LOG }
            else -> method.parameterTypes.map { it.toString() } == listOf("Ljava/lang/String;") &&
                method.controlBody().let { body -> body.any { it.number() == STORY_WIDE_PHOTO } && body.any { it.number() == 1920L } }
        }
    }
    assertEquals("${build.name}: the story copy's chooser, StoryEntry and its video settings ${found.map { it.type }}", 3, found.size)
    return found.map(ImmutableClassDef::of)
}

/** Watch stories and Post stories in the best quality on every declared build (#179). */
class StoryQualityFixtureTest {
    private fun context(build: File): BytecodePatchContext {
        val queue = "Lorg/telegram/messenger/FileLoaderPriorityQueue;"
        val found = FixtureDex.classes(build, setOf(LOAD_OPERATION, DOWNLOAD_CONTROLLER, UPLOAD_OPERATION, "Lorg/telegram/messenger/FileLoader;", queue))
        assertEquals("${build.name}: the download classes", 5, found.size)
        return PatchContexts.of((ExtensionDex.classes() + found.values.map(ImmutableClassDef::of) +
            queueRunnables(build, found.getValue(queue)) + dataSaverClasses(build) + qualityClasses(build) + storyClasses(build) +
            speedLimitClasses(build, found.getValue(LOAD_OPERATION))).distinctBy { it.type })
    }

    private fun BytecodePatchContext.flag(name: String) =
        (tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == name }.controlBody().first() as WideLiteralInstruction).wideLiteral

    private fun Instruction.shape() = listOf(opcode, namedRegisters(), origRef(), number())

    private fun List<Instruction>.code() = filter { it.opcode != Opcode.NOP }

    /** The patch's warnings about stories, leaving out what other parts of Faster downloads say. */
    private fun storyWarnings(context: BytecodePatchContext) =
        PatchLogCapture.warnings { fasterDownloadsPatch.execute(context) }.filter { "Stories" in it }

    /** The two instructions of [site]'s hook are all that [after] adds to [before]. Returns where the hook is. */
    private fun assertOnlyHooked(name: String, site: StorySite, before: List<List<Any?>>, after: List<Instruction>): Int {
        val where = "$name: ${site.hook.substringAfter("->")}"
        val hook = after.indices.single { after[it].controlRef() == site.hook }
        assertEquals(where, Opcode.INVOKE_STATIC_RANGE, after[hook].opcode)
        assertEquals(where, listOf(site.register), after[hook].namedRegisters())
        assertEquals(where, listOf(site.register), after[hook + 1].namedRegisters())
        assertEquals("$where: stock code kept in order", before, (after.take(hook) + after.drop(hook + 2)).map { it.shape() })
        return hook
    }

    @Test fun `only a story's smaller copies go through the extension, after Telegram has picked the account's own`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.resolveStoryCopies()
            val before = site.method.controlBody().code().map { it.shape() }
            assertEquals(name, emptyList<String>(), storyWarnings(context))
            val after = site.method.controlBody().code()
            val hook = assertOnlyHooked(name, site, before, after)

            assertEquals(name, MEDIA_COPIES, after[hook - 1].controlRef())
            assertEquals(name, Opcode.MOVE_RESULT_OBJECT, after[hook + 1].opcode)
            // getDocument(), with its Premium check, still answers first and nothing stands between it and its caller.
            val own = after.indices.single { after[it].controlRef() == MEDIA_DOCUMENT }
            assertTrue(name, own < hook)
            val best = after[own + 1].namedRegisters()
            // No copies: Telegram's own test sends that first answer back.
            assertEquals(name, Opcode.IF_EQZ, after[hook + 2].opcode)
            assertEquals(name, listOf(site.register), after[hook + 2].namedRegisters())
            val whole = site.method.controlBody()
            val out = whole.branchTarget(whole.indexOfFirst { it.controlRef() == site.hook } + 2) { error("$name: $it") }
            assertEquals(name, Opcode.RETURN_OBJECT, whole[out].opcode)
            assertEquals(name, best, whole[out].namedRegisters())
            assertEquals(name, 1L, context.flag("bestQualityStories"))
            assertEquals(name, 1L, context.flag("fasterDownloads"))
        }
    }

    @Test fun `a posted story's bitrate and width go through the extension ahead of Telegram's own limits`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveStoryPosts()
            val (videoBefore, photoBefore) = listOf(plan.video, plan.photo).map { site -> site.method.controlBody().code().map { it.shape() } }
            assertEquals(name, emptyList<String>(), storyWarnings(context))

            val video = plan.video.method.controlBody().code()
            val rate = assertOnlyHooked(name, plan.video, videoBefore, video)
            assertEquals(name, Opcode.MOVE_RESULT, video[rate + 1].opcode)
            // The answer is stored and compared where the measured one was, with 3 Mbps still ahead of it.
            assertEquals(name, Opcode.IPUT, video[rate + 2].opcode)
            assertEquals(name, plan.video.register, video[rate + 2].namedRegisters().first())
            assertEquals(name, 1_000_000L, video[rate + 3].number())
            val log = video.indexOfFirst { it.controlString() == STORY_BITRATE_LOG }
            assertEquals(name, 1, video.subList(rate, log).count { it.number() == STORY_TOP_BITRATE })
            // A measured bitrate jumps over the fallback, and that jump lands on the hook too.
            val whole = plan.video.method.controlBody()
            val at = whole.indexOfFirst { it.controlRef() == plan.video.hook }
            val jump = (at - 1 downTo 0).first { whole[it].opcode == Opcode.IF_NE }
            assertEquals(name, at, whole.branchTarget(jump) { error("$name: $it") })

            val photo = plan.photo.method.controlBody().code()
            val width = assertOnlyHooked(name, plan.photo, photoBefore, photo)
            assertEquals(name, Opcode.FLOAT_TO_INT, photo[width - 1].opcode)
            assertEquals(name, Opcode.MOVE_RESULT, photo[width + 1].opcode)
            assertEquals(name, STORY_WIDE_PHOTO, photo[width + 2].number())
            assertEquals(name, Opcode.IF_GT, photo[width + 3].opcode)
            assertEquals(name, 1L, context.flag("bestQualityStoryPosts"))
        }
    }

    @Test fun `a changed story copy choice is left to Telegram and the rest of the patch goes on`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val site = context.resolveStoryCopies()
            // The copies are no longer skipped when there are none.
            site.method.replaceInstruction(site.before, "nop")
            val warnings = storyWarnings(context)
            assertTrue("$name: $warnings", warnings.single().contains("a story's copies are no longer tested right after its own one") &&
                warnings.single().endsWith("Stories keep the copy Telegram picks."))
            assertEquals(name, 0L, context.flag("bestQualityStories"))
            assertEquals(name, 0, site.method.controlBody().count { it.controlRef() == site.hook })
            assertEquals(name, 1L, context.flag("bestQualityStoryPosts"))
            assertEquals(name, 1L, context.flag("fasterDownloads"))
        }
    }

    @Test fun `a story video no longer held to 3 Mbps keeps every posted story as Telegram makes it`() {
        for (build in Fixtures.declaredBuilds()) {
            val name = build.name
            val context = context(build)
            val plan = context.resolveStoryPosts()
            val body = plan.video.method.controlBody()
            val top = body.indices.first { it > plan.video.before && body[it].number() == STORY_TOP_BITRATE }
            plan.video.method.replaceInstruction(top, "const v${body[top].namedRegisters().single()}, 0x5b8d80")
            val warnings = storyWarnings(context)
            assertTrue("$name: $warnings", warnings.single().contains("a story video's bitrate is no longer held to 3 Mbps") &&
                warnings.single().endsWith("Stories you post keep Telegram's quality."))
            assertEquals(name, 0L, context.flag("bestQualityStoryPosts"))
            for (site in listOf(plan.video, plan.photo)) {
                assertEquals("$name: ${site.hook}", 0, site.method.controlBody().count { it.controlRef() == site.hook })
            }
            assertEquals(name, 1L, context.flag("bestQualityStories"))
            assertEquals(name, 1L, context.flag("fasterDownloads"))
        }
    }
}
