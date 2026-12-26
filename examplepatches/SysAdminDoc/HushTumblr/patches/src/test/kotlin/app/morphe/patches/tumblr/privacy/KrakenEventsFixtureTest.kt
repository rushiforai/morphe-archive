/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.privacy

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.FixtureTests
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patches.tumblr.lookup.instructionList
import app.morphe.patches.tumblr.lookup.methodRef
import app.morphe.patches.tumblr.lookup.sameAs
import app.morphe.patches.tumblr.lookup.strings
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.experimental.categories.Category
import java.io.File

/**
 * Disable analytics keeps Tumblr's own event log on the phone: in each declared build the place it
 * queues an event and the place it posts a batch ask the extension first and return at once on true.
 */
@Category(FixtureTests::class)
class KrakenEventsFixtureTest {
    private fun classes(build: File): List<ClassDef> = FixtureDex.classesWhere(build, { true }) { method ->
        method.strings().let { KRAKEN_QUEUE in it || KRAKEN_UPLOAD_LOG in it }
    }

    private fun patched(context: BytecodePatchContext, method: Method) =
        context.mutableClassDefBy(method.definingClass).methods.single { it.sameAs(method) }

    private fun opcodes(method: Method) = method.instructionList().map { it.opcode }.filter { it != Opcode.NOP }

    @Test
    fun `each declared build asks the extension first where Tumblr queues an event and where it posts a batch`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = PatchContexts.of(ExtensionDex.classes() + classes(build))
            val sites = context.findKrakenSites()
            assertTrue("${build.name}: both places are found", sites != null)
            val record = patched(context, sites!!.record)
            val upload = patched(context, sites.upload)
            assertTrue("${build.name}: the upload posts through Tumblr's service",
                upload.instructionList().any { it.methodRef()?.toString() == KRAKEN_SEND })
            val recordBefore = opcodes(record)
            val uploadBefore = opcodes(upload)

            assertTrue(build.name, context.hookKrakenEvents())

            for ((method, hook, before) in listOf(Triple(record, KRAKEN_DROP_HOOK, recordBefore), Triple(upload, KRAKEN_HOLD_HOOK, uploadBefore))) {
                val name = "${build.name}: ${method.definingClass}->${method.name}"
                val body = patched(context, method).instructionList()
                assertEquals("$name asks the extension first", hook, body[0].methodRef().toString())
                assertEquals(name, Opcode.MOVE_RESULT, body[1].opcode)
                assertEquals(name, Opcode.IF_EQZ, body[2].opcode)
                assertEquals("$name: the answer is what's tested", (body[1] as OneRegisterInstruction).registerA,
                    (body[2] as OneRegisterInstruction).registerA)
                assertEquals("$name: true returns at once", Opcode.RETURN_VOID, body[3].opcode)
                assertEquals("$name: false goes on to Tumblr's own first step", 4, (body[2] as BuilderOffsetInstruction).target.location.index)
                assertEquals("$name keeps every step of its own", before, opcodes(patched(context, method)).drop(4))
            }
        }
    }
}
