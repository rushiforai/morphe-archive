/*
 * Copyright 2026 HushTelegram contributors
 * https://github.com/SysAdminDoc/HushTelegram
 */
package app.morphe.patches.telegram.misc.analytics

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.KeptClasses
import app.morphe.PatchContexts
import app.morphe.hostsOf
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.telegram.misc.extension.PatchLogCapture
import app.morphe.patches.telegram.misc.extension.SETTINGS_STATUS
import app.morphe.patches.telegram.misc.links.SENT_HELPER
import app.morphe.util.names.origDefiningClass
import app.morphe.util.names.origName
import app.morphe.util.names.origRef
import app.morphe.util.names.origString
import app.morphe.util.names.tgMutableClassDefBy
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

private val SENT_PHOTOS_HOST_CACHE = KeptClasses<String, ClassDef>()

/**
 * The class with [build]'s one file send. A test that runs Disable analytics over a build's classes
 * and expects nothing to warn about adds it, or the patch says it goes on without Clean photos sent
 * as files.
 */
internal fun sentPhotosHosts(build: File): List<ClassDef> = SENT_PHOTOS_HOST_CACHE.hostsOf(build.path) {
    FixtureDex.classes(build, setOf(SENT_HELPER)).values.toList()
}

/**
 * Clean photos sent as files on each declared build: SendMessagesHelper's file send makes one File
 * from the path it was handed, and that path goes through the extension first, so both the check
 * that the file is there and the upload that follows see what the extension answers.
 */
class SentPhotosFixtureTest {
    @Test
    fun `each declared build hands the path to the extension before the file is opened`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = PatchContexts.of(ExtensionDex.classes() + sentPhotosHosts(build))
            val site = context.resolveSentPhotos()
            assertEquals(where, SENT_HELPER, site.method.origDefiningClass)
            val before = site.method.instructions()
            val landings = landings(site.method)
            val opened = before[site.index + 1]
            assertEquals("$where: the path is what the File is made of", site.path, (opened as FiveRegisterInstruction).registerD)
            assertTrue("$where: nothing branches in between the two", site.index + 1 !in landings.values)
            val upload = before.indices.filter { it > site.index && before[it].buildsWithText(site.path) }
            assertTrue("$where: the upload gets that same path", upload.isNotEmpty())

            site.apply()
            val after = site.method.instructions()
            val hook = site.index + 1
            assertEquals(where, Opcode.NEW_INSTANCE, after[site.index].opcode)
            assertEquals(where, Opcode.INVOKE_STATIC_RANGE, after[hook].opcode)
            assertEquals(where, SENT_PHOTOS_HOOK, (after[hook] as ReferenceInstruction).reference.origString())
            assertEquals("$where: the hook gets the path", site.path, (after[hook] as RegisterRangeInstruction).startRegister)
            assertEquals(1, (after[hook] as RegisterRangeInstruction).registerCount)
            assertEquals(where, Opcode.MOVE_RESULT_OBJECT, after[hook + 1].opcode)
            assertEquals("$where: the answer replaces it", site.path, (after[hook + 1] as OneRegisterInstruction).registerA)
            assertEquals("$where: Telegram's code is kept in order", before.map { kind(it) },
                after.filterIndexed { index, _ -> index != hook && index != hook + 1 }.map { kind(it) })
            fun moved(index: Int) = if (index > site.index) index + 2 else index
            assertEquals("$where: every branch lands where it did",
                landings.map { (from, to) -> moved(from) to moved(to) }.toMap(), landings(site.method))
        }
    }

    @Test
    fun `the whole patch claims the switch, and a build without the send goes on without it`() {
        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val metrics = FixtureDex.classesWhere(build, { true }) { method ->
                method.instructions().any { it.opcode == Opcode.NEW_INSTANCE && it.origRef() == REPORT_READ_METRICS }
            }
            val context = PatchContexts.of(ExtensionDex.classes() + (metrics + sentPhotosHosts(build)).distinctBy { it.type })
            val warnings = PatchLogCapture.warnings { disableAnalyticsPatch.execute(context) }
            assertTrue("$where: $warnings", warnings.none { "Clean photos sent as files" in it })
            assertFlag(context, true)

            val without = PatchContexts.of(ExtensionDex.classes() + metrics)
            val missing = PatchLogCapture.warnings { disableAnalyticsPatch.execute(without) }
            assertTrue("$where: $missing", missing.any { "SendMessagesHelper is missing" in it && "without Clean photos sent as files" in it })
            assertFlag(without, false)

            // A build whose file send looks different keeps its own.
            val changed = PatchContexts.of(ExtensionDex.classes() + (metrics + sentPhotosHosts(build)).distinctBy { it.type })
            val send = changed.resolveSentPhotos().method
            changed.tgMutableClassDefBy(SENT_HELPER).methods.remove(send)
            val refused = PatchLogCapture.warnings { disableAnalyticsPatch.execute(changed) }
            assertTrue("$where: $refused", refused.any { "sends files in 0 places" in it && "without Clean photos sent as files" in it })
            assertFlag(changed, false)
        }
    }

    private fun assertFlag(context: BytecodePatchContext, expected: Boolean) {
        val body = context.tgMutableClassDefBy(SETTINGS_STATUS).methods.single { it.origName == "sentPhotoDetails" }.instructions()
        assertEquals(if (expected) 1 else 0, (body[0] as NarrowLiteralInstruction).narrowLiteral)
        assertEquals(Opcode.RETURN, body[1].opcode)
    }

    /** Where each branch in [method] lands, by instruction. A switch's table isn't a branch of its own. */
    private fun landings(method: Method): Map<Int, Int> {
        val body = method.instructions()
        val at = IntArray(body.size + 1)
        body.forEachIndexed { index, instruction -> at[index + 1] = at[index] + instruction.codeUnits }
        val tables = setOf(Opcode.PACKED_SWITCH, Opcode.SPARSE_SWITCH, Opcode.FILL_ARRAY_DATA)
        return body.indices.filter { body[it] is OffsetInstruction && body[it].opcode !in tables }
            .associateWith { at.indexOf(at[it] + (body[it] as OffsetInstruction).codeOffset) }
    }

    /** An added instruction can push a branch past a short jump's reach, which only widens the jump. */
    private fun kind(instruction: Instruction): Opcode =
        if (instruction.opcode == Opcode.GOTO_16 || instruction.opcode == Opcode.GOTO_32) Opcode.GOTO else instruction.opcode

    private fun Method.instructions(): List<Instruction> = implementation?.instructions?.toList().orEmpty()
}
