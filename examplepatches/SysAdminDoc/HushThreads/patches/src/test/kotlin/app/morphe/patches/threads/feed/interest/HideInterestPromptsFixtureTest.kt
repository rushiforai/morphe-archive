/*
 * Copyright 2026 HushThreads contributors
 * https://github.com/SysAdminDoc/HushThreads
 */
package app.morphe.patches.threads.feed.interest

import app.morphe.ExtensionDex
import app.morphe.FixtureDex
import app.morphe.Fixtures
import app.morphe.PatchContexts
import app.morphe.PerBuild
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.morphe.patches.threads.misc.extension.SETTINGS_STATUS
import app.morphe.patches.threads.misc.extension.holdsNote
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/**
 * Hide interest prompts on each declared build: the Compose function that draws the "Interested in
 * this post?" card asks the extension first thing whether to draw, and returns before anything else
 * when it says no. The function the note finds is checked against the card's own button labels, which
 * the note doesn't use, and a second holder of the note is refused before anything changes.
 */
class HideInterestPromptsFixtureTest {
    @Test
    fun `each declared build asks the extension first thing in the interest prompt`() {
        val show = ExtensionDex.classDef(INTEREST_PROMPTS).methods.single { it.name == "show" }
        assertTrue(AccessFlags.STATIC.isSet(show.accessFlags) && AccessFlags.PUBLIC.isSet(show.accessFlags))
        assertTrue(show.parameterTypes.isEmpty())
        assertEquals("Z", show.returnType)

        for (build in Fixtures.declaredBuilds()) {
            val where = build.name
            val context = context(build)
            assertEquals(where, 0, status(context))
            val found = context.interestPromptFunction()
            val stock = fixture(build).classes.flatMap { it.methods }.single { it.same(found) }
            // Read apart from the note: the card's buttons default to Interested and Not interested.
            val labels = LABELS.getValue(where.substringAfterLast('-').substringBefore('.'))
            assertTrue("$where: ${stock.definingClass}->${stock.name}", labels.toList().all { id ->
                stock.body().any { (it as? NarrowLiteralInstruction)?.narrowLiteral == id }
            })
            BY_HAND[where.substringAfterLast('-').substringBefore('.')]?.let { name ->
                assertEquals(where, name, "${stock.definingClass}->${stock.name}")
            }

            hideInterestPromptsPatch.execute(context)
            val patched = context.mutableClassDefBy(stock.definingClass).methods.single { it.same(stock) }.body()
            val original = stock.body()
            assertEquals(where, original.size + 4, patched.size)
            assertEquals(where, Opcode.INVOKE_STATIC, patched[0].opcode)
            assertEquals(where, "$INTEREST_PROMPTS->show()Z", patched[0].getReference<MethodReference>().toString())
            assertEquals(where, Opcode.MOVE_RESULT, patched[1].opcode)
            val answer = (patched[1] as OneRegisterInstruction).registerA
            // A register the function only writes before it reads, so the answer clobbers nothing.
            assertTrue(where, answer < stock.implementation!!.registerCount - stock.parameterWords())
            assertEquals(where, Opcode.IF_NEZ, patched[2].opcode)
            assertEquals(where, answer, (patched[2] as OneRegisterInstruction).registerA)
            assertEquals(where, Opcode.RETURN_VOID, patched[3].opcode)
            // The draw path is Threads' own function from its first instruction on, unchanged: the
            // if-nez jumps over itself (two code units) and the return-void (one).
            assertEquals(where, 3, (patched[2] as OffsetInstruction).codeOffset)
            assertEquals(where, original.map { it.opcode }, patched.drop(4).map { it.opcode })
            assertEquals(where, 1, status(context))
        }
    }

    @Test
    fun `a second function holding the note is refused before anything changes`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val found = context.interestPromptFunction()
            context.mutableClassDefBy(found.definingClass).methods.add(
                ImmutableMethod(
                    found.definingClass, "hushThreadsOther", found.parameters, found.returnType,
                    found.accessFlags, found.annotations, found.hiddenApiRestrictions, found.implementation,
                ).toMutable(),
            )
            val error = assertThrows(build.name, PatchException::class.java) { hideInterestPromptsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("the interest prompt") &&
                error.message.orEmpty().contains("expected exactly one match, found 2"))
            assertEquals(build.name, 0, status(context))
            assertFalse(build.name, context.mutableClassDefBy(found.definingClass).methods.any { method ->
                method.implementation?.instructions?.any { it.getReference<MethodReference>()?.definingClass == INTEREST_PROMPTS } == true
            })
        }
    }

    @Test
    fun `a card function that answers a value is refused`() {
        for (build in Fixtures.declaredBuilds()) {
            val context = context(build)
            val found = context.interestPromptFunction()
            val holder = context.mutableClassDefBy(found.definingClass)
            holder.methods.remove(found)
            holder.methods.add(
                ImmutableMethod(
                    found.definingClass, found.name, found.parameters, "Ljava/lang/Object;",
                    found.accessFlags, found.annotations, found.hiddenApiRestrictions, found.implementation,
                ).toMutable(),
            )
            val error = assertThrows(build.name, PatchException::class.java) { hideInterestPromptsPatch.execute(context) }
            assertTrue(error.message.orEmpty(), error.message.orEmpty().contains("isn't a static void function"))
            assertEquals(build.name, 0, status(context))
        }
    }

    private class Fixture(val classes: List<ClassDef>)

    /** The class holding the card's note, read once per build. */
    private fun fixture(build: File): Fixture = fixtures.getOrPut(build) {
        Fixture(FixtureDex.classesWhere(build, { true }) { method -> method.holdsNote(SEE_MORE_SEE_LESS_ROW) })
    }

    private fun context(build: File) = PatchContexts.of((ExtensionDex.classes() + fixture(build).classes).distinctBy { it.type })

    private fun status(context: BytecodePatchContext) = (context.mutableClassDefBy(SETTINGS_STATUS).methods
        .single { it.name == "hideInterestPrompts" }.implementation!!.instructions.first() as NarrowLiteralInstruction).narrowLiteral

    private fun Method.body(): List<Instruction> = implementation?.instructions?.toList().orEmpty()

    private fun Method.same(other: Method) = definingClass == other.definingClass && name == other.name &&
        returnType == other.returnType && parameterTypes.map { it.toString() } == other.parameterTypes.map { it.toString() }

    private fun Method.parameterWords() = parameterTypes.sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt() +
        if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1

    private companion object {
        /**
         * The card's default button labels on 459, Interested and Not interested, read by hand from each
         * build's assets/strings/de.frsc ("Interessiert", the first "Interessiert mich nicht"). The
         * ARMv7 and x86 builds number them two higher.
         */
        private val LOW = 0x7f130b64 to 0x7f130dbe
        private val HIGH = 0x7f130b66 to 0x7f130dc0
        val LABELS = mapOf(
            "512908289" to LOW, "512908291" to LOW, "512908293" to LOW, "512908314" to LOW, "512908316" to LOW,
            "512908288" to HIGH, "512908290" to HIGH, "512908313" to HIGH, "512908315" to HIGH,
        )

        /** The function on 512908289, read off by hand: the one holding both labels with 458's shape. */
        val BY_HAND = mapOf("512908289" to "LX/3e6;->A00")

        /** One read of each build serves every test; each test patches its own copy. */
        val fixtures = PerBuild<Fixture>()
    }
}
