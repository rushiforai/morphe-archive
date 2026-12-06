package app.morphe.patches.pinedrama.interaction.publishdate

import app.morphe.Fixtures
import app.morphe.takes
import app.morphe.util.getReference
import app.morphe.util.namedRegisters
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Where Show the time to the second rewrites the creator's row, held to every declared build.
 *
 * <p>VideoAuthorInfoVM.paramSync2StateAccept turns the item's createTime into milliseconds and
 * hands it to one of the date formatters, and they meet at one empty check. The hook goes past
 * that check's `if-nez` with the text in v0 and the Aweme in the register its createTime was asked
 * of: v11 on 47.4.3, with nine formatter calls (v10 and eight on 47.1.4, v12 on 47.0.3). 48.0.4 has
 * nine formatters feeding v0 (the Following feed's and the inlined relative chain), and the time's
 * wide result lands on the Aweme's v1, so there the hook reads the Aweme off the item params
 * parameter into a free register. The text is read
 * right after the hook, by a small static helper or the row text's append.
 */
class PublishDateAnchorsTest {
    @Test
    fun `the author row post time site resolves on every declared build`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val taken = container.dexEntryNames.asSequence()
                .flatMap { container.getEntry(it)!!.dexFile.classes.asSequence() }
                .filter { it.type == "Lcom/ss/android/ugc/aweme/feed/assem/videoauthorinfo/VideoAuthorInfoVM;" }
                .flatMap { cls -> cls.methods.asSequence().filter { VideoAuthorInfoStateFingerprint.takes(it, cls) } }
                .toList()
            assertEquals("$version: paramSync2StateAccept", 1, taken.size)
            val method = taken.single()

            val site = runCatching { method.postTimeSite() }.getOrElse { throw AssertionError("$version: ${it.message}", it) }
            assertEquals("$version: date formatters and text register", 9 to 0, site.formatters to site.textRegister)

            val instructions = method.implementation!!.instructions.toList()
            assertEquals("$version: the hook follows the empty check", Opcode.IF_NEZ, instructions[site.insertAt - 1].opcode)
            val params = site.paramsRegister
            if (params == null) {
                val read = instructions.indexOfLast { instruction ->
                    instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                        instruction.getReference<MethodReference>()?.name == "getCreateTime" &&
                        (instruction as FiveRegisterInstruction).registerC == site.itemRegister
                }
                assertTrue("$version: the item's createTime isn't read before the hook", read in 0 until site.insertAt)
            } else {
                // The params arrive last, after the state, and nothing in the method writes them.
                assertEquals("$version: the params parameter", method.implementation!!.registerCount - 1, params)
                assertTrue("$version: the free item register", site.itemRegister != site.textRegister && site.itemRegister < 16)
            }
            val next = (site.insertAt until minOf(site.insertAt + 5, instructions.size)).firstOrNull { index ->
                instructions[index].opcode.name.startsWith("invoke") &&
                    site.textRegister in instructions[index].namedRegisters()
            }
            assertNotNull("$version: nothing puts the post time text on the row after the hook", next)
        }
    }
}
