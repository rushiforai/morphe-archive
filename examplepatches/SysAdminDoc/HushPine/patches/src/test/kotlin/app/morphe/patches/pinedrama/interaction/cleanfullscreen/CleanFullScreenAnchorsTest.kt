/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe.patches.pinedrama.interaction.cleanfullscreen

import app.morphe.Fixtures
import app.morphe.patches.pinedrama.interaction.looping.LANDSCAPE_AUTOPLAY_HINT
import app.morphe.takes
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What Clean full screen hooks (#15), held to each declared build with the patch's own
 * fingerprints: the full screen viewer's countdown handler and its title question, and the one
 * place each of clear display's two bottom bars is built.
 */
class CleanFullScreenAnchorsTest {
    private val fieldWrites = setOf(
        Opcode.IPUT, Opcode.IPUT_OBJECT, Opcode.IPUT_BOOLEAN, Opcode.IPUT_BYTE, Opcode.IPUT_CHAR,
        Opcode.IPUT_SHORT, Opcode.IPUT_WIDE, Opcode.SPUT, Opcode.SPUT_OBJECT, Opcode.SPUT_BOOLEAN,
        Opcode.SPUT_BYTE, Opcode.SPUT_CHAR, Opcode.SPUT_SHORT, Opcode.SPUT_WIDE,
    )

    private fun classesOf(apk: File): Map<String, ClassDef> {
        val classes = HashMap<String, ClassDef>()
        val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
        for (entry in container.dexEntryNames) {
            for (classDef in container.getEntry(entry)!!.dexFile.classes) classes.putIfAbsent(classDef.type, classDef)
        }
        return classes
    }

    /** The instruction indexes something in the method jumps to. */
    private fun branchLandings(code: List<Instruction>): Set<Int> {
        val addresses = ArrayList<Int>(code.size)
        var address = 0
        for (instruction in code) {
            addresses += address
            address += instruction.codeUnits
        }
        return code.indices.mapNotNull { index ->
            (code[index] as? OffsetInstruction)?.let { addresses.indexOf(addresses[index] + it.codeOffset) }
        }.toSet()
    }

    @Test
    fun `the countdown is shown from one handler that does nothing else`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val hint = classesOf(apk)[LANDSCAPE_AUTOPLAY_HINT]
            assertNotNull("$version: no $LANDSCAPE_AUTOPLAY_HINT", hint)
            val handlers = hint!!.methods.filter { LandscapeCountdownFingerprint.takes(it, hint) }
            assertEquals("$version: countdown handlers ${handlers.map { it.name }}", 1, handlers.size)
            val handler = handlers.single()
            val body = handler.implementation!!
            // this and the progress event are the parameters; the hook's answer needs a local.
            assertFalse("$version: the handler is static", AccessFlags.STATIC.isSet(handler.accessFlags))
            assertEquals("$version: the handler takes ${handler.parameterTypes}", 1, handler.parameterTypes.size)
            assertTrue("$version: the handler has no local for the hook's answer", body.registerCount - 2 >= 1)

            // Leaving at its start has to lose nothing but the countdown: it keeps no state of its
            // own and moves no pager, and the one text it sets is the countdown's plural.
            val code = body.instructions.toList()
            assertTrue("$version: the handler writes a field", code.none { it.opcode in fieldWrites })
            val calls = code.mapNotNull { it.getReference<MethodReference>() }
            assertTrue(
                "$version: the handler no longer builds the countdown's text",
                calls.any { it.definingClass == "Landroid/content/res/Resources;" && it.name == "getQuantityString" },
            )
            assertTrue(
                "$version: the handler reaches the viewer's pager: ${calls.filter { "ViewPagerAbility" in it.definingClass }}",
                calls.none { "ViewPagerAbility" in it.definingClass },
            )
        }
    }

    @Test
    fun `the title over a new episode hangs on one question`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val cleanMode = classesOf(apk)[LANDSCAPE_CLEAN_MODE]
            assertNotNull("$version: no $LANDSCAPE_CLEAN_MODE", cleanMode)
            val starts = cleanMode!!.methods.filter { LandscapeEpisodeStartFingerprint.takes(it, cleanMode) }
            assertEquals("$version: methods reading $TITLE_CLEAN: ${starts.map { it.name }}", 1, starts.size)
            val code = starts.single().implementation!!.instructions.toList()

            val questions = code.indices.filter {
                code[it].isStaticQuestion() && code.getOrNull(it + 1)?.opcode == Opcode.MOVE_RESULT
            }
            assertEquals("$version: static questions in ${starts.single().name}", 1, questions.size)
            val question = questions.single()
            val answer = (code[question + 1] as OneRegisterInstruction).registerA

            // The hook goes right after the answer is kept. Nothing may jump in behind it, and the
            // answer has to be what the viewer branches on, before the title's value is read.
            assertFalse("$version: something jumps to the hook's place", (question + 2) in branchLandings(code))
            val next = (question + 2 until code.size).first { index ->
                val instruction = code[index]
                instruction is OffsetInstruction || (instruction as? OneRegisterInstruction)?.registerA == answer
            }
            assertTrue(
                "$version: the answer is not branched on: ${code[next].opcode}",
                code[next].opcode == Opcode.IF_EQZ || code[next].opcode == Opcode.IF_NEZ,
            )
            assertEquals(answer, (code[next] as OneRegisterInstruction).registerA)
            val title = code.indexOfFirst {
                it.opcode == Opcode.SGET_OBJECT && it.getReference<FieldReference>()?.name == TITLE_CLEAN
            }
            assertTrue("$version: the title's value is read before the question", title > next)
        }
    }

    @Test
    fun `every clean mode goes through one setter with room for the swap`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val cleanMode = classes.getValue(LANDSCAPE_CLEAN_MODE)
            val start = cleanMode.methods.single { LandscapeEpisodeStartFingerprint.takes(it, cleanMode) }
            val found = cleanModeSetterOf(start)
            val viewModel = classes[found.definingClass]
            assertNotNull("$version: no ${found.definingClass}", viewModel)
            val setter = viewModel!!.methods.single { MethodUtil.methodSignaturesMatch(it, found) }
            val mode = setter.parameterTypes.single().toString()

            // The swap reads the mode's fully clean value, keeps its answer in a local and writes p1.
            assertTrue(
                "$version: $mode has no $FULL_CLEAN",
                classes.getValue(mode).staticFields.any { it.name == FULL_CLEAN && it.type == mode },
            )
            assertFalse("$version: the setter is static", AccessFlags.STATIC.isSet(setter.accessFlags))
            val body = setter.implementation!!
            assertTrue("$version: the setter has no local for the hook's answer", body.registerCount - 2 >= 1)

            // Only the setter hands the view model a new state, so nothing goes around the swap.
            val setsState = viewModel.methods.filter { method ->
                method.implementation?.instructions?.any {
                    it.getReference<MethodReference>()?.name == "setState"
                } == true
            }
            assertEquals("$version: state setters ${setsState.map { it.name }}", listOf(setter.name), setsState.map { it.name })
        }
    }

    @Test
    fun `each clear display bar is built in one place`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val classes = classesOf(apk)
            val found = mapOf(ClearBarFingerprint to CLEAR_BAR, DramaClearBarFingerprint to DRAMA_CLEAR_BAR)
            val constructors = found.keys.associateWith { ArrayList<Method>() }
            for (classDef in classes.values) {
                for (method in classDef.methods) {
                    if (method.name != "<init>") continue
                    for ((fingerprint, hits) in constructors) if (fingerprint.takes(method, classDef)) hits += method
                }
            }
            val controllers = found.map { (fingerprint, tag) ->
                val hits = constructors.getValue(fingerprint)
                assertEquals("$version: $tag is named by ${hits.map { it.definingClass }}", 1, hits.size)
                val controller = classes.getValue(hits.single().definingClass)
                val builds = controller.methods.filter { it.buildsClearBar() }
                assertEquals("$version: $tag builds its bar in ${builds.map { it.name }}", 1, builds.size)
                val body = builds.single().implementation!!
                // The hook sits in front of each return, which ART refuses inside a try range.
                assertTrue("$version: $tag builds its bar inside a try", body.tryBlocks.isEmpty())
                assertTrue(
                    "$version: $tag never hands its bar back",
                    body.instructions.any { it.opcode == Opcode.RETURN_OBJECT },
                )
                controller.type
            }
            assertNotEquals("$version: one class answers for both bars", controllers[0], controllers[1])
        }
    }
}
