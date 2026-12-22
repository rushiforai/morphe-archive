/*
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 *
 * Modified for HushPine (PineDrama), 2026.
 */
package app.morphe.patches.pinedrama.feedfilter

import app.morphe.Fixtures
import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.takes
import app.morphe.util.findMutableMethodOf
import app.morphe.util.getReference
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.Opcodes
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.util.MethodUtil
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

/**
 * What Hide the share prompt after a like guards, held to each declared build: the share_guide
 * method names one prompt method on the feed's panel, a like hands that method "like", the
 * detail pager has exactly one twin that checks the video and files the trigger the same way,
 * both have a local register for the guard at their entry and nothing jumping onto it, and the
 * guard assembles in front of each with the trigger's name handed over.
 */
class SharePromptAnchorsTest {
    @get:Rule val temporary = TemporaryFolder()

    @Test
    fun `each declared build has one share prompt in the feed and one in the detail pager, and a like reaches it`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            val container = Fixtures.dexContainer(apk, Opcodes.getDefault())
            val classes = container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }
            val feedPanel = classes.single { it.type == FULL_FEED_PANEL_DESCRIPTOR }
            val guides = feedPanel.methods.filter { ShareGuideFingerprint.takes(it, feedPanel) }
            assertEquals("$version: share_guide methods ${guides.map { it.name }}", 1, guides.size)

            val promptCall = sharePromptCall(guides.single())
            val prompts = feedPanel.methods.filter { MethodUtil.methodSignaturesMatch(it, promptCall) }
            assertEquals("$version: ${promptCall.name} on the feed's panel", 1, prompts.size)
            val prompt = prompts.single()
            val shape = sharePromptShape(prompt)
            assertNotNull("$version: ${prompt.name} doesn't check the video and file its trigger", shape)

            val likeCallers = feedPanel.methods.filter { it.handsToPrompt("like", promptCall) }
            assertEquals(
                "$version: methods handing \"like\" to ${prompt.name}: ${likeCallers.map { it.name }}",
                1,
                likeCallers.size,
            )

            val detailPanel = classes.single { it.type == DETAIL_PANEL_DESCRIPTOR }
            val twin = detailSharePrompt(detailPanel, shape!!)
            for (method in listOf(prompt, twin)) {
                val body = method.implementation!!
                val parameterRegisters = 1 + method.parameterTypes.size
                assertTrue(
                    "$version: ${method.definingClass}->${method.name} has no local for the guard",
                    body.registerCount - parameterRegisters >= 1,
                )
                // The guard reads the trigger's name from p1 at entry, so it has to be the String.
                assertEquals(listOf("Ljava/lang/String;"), method.parameterTypes.map { it.toString() })
                assertFalse(
                    "$version: something in ${method.definingClass}->${method.name} jumps onto its first instruction",
                    branchesToStart(method),
                )
            }
        }
    }

    @Test
    fun `the guard assembles in front of both prompts and hands over the trigger`() {
        Fixtures.forEachDeclared { apk ->
            val version = Fixtures.versionOf(apk)
            var checked = false
            val probe = patch(name = "share prompt probe") {
                execute {
                    fun ops(m: Method) = m.implementation!!.instructions.filter { it.opcode != Opcode.NOP }.toList()
                    val feed = mutableClassDefBy(FULL_FEED_PANEL_DESCRIPTOR)
                        .findMutableMethodOf(sharePromptCall(ShareGuideFingerprint.method))
                    val detail = mutableClassDefBy(DETAIL_PANEL_DESCRIPTOR)
                        .findMutableMethodOf(detailSharePrompt(classDefBy(DETAIL_PANEL_DESCRIPTOR), sharePromptShape(feed)!!))
                    val prompts = listOf(feed, detail)
                    val before = prompts.map { prompt -> ops(prompt).map { it.opcode } }
                    ShareGuideFingerprint.clearMatch()
                    hideSharePrompts()
                    for ((index, prompt) in prompts.withIndex()) {
                        val code = prompt.implementation!!.instructions.toList()
                        val call = code.first().getReference<MethodReference>()!!
                        assertEquals(
                            SHARE_PROMPT_HOOK,
                            "${call.definingClass}->${call.name}(${call.parameterTypes.joinToString("")})${call.returnType}",
                        )
                        // p1 is the last register: the method takes this and the trigger's name.
                        val hook = code.first() as RegisterRangeInstruction
                        assertEquals("$version: ${prompt.name} hands over p1", prompt.implementation!!.registerCount - 1, hook.startRegister)
                        assertEquals(1, hook.registerCount)
                        assertEquals(
                            listOf(Opcode.INVOKE_STATIC_RANGE, Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.RETURN_VOID, Opcode.NOP),
                            code.take(5).map { it.opcode },
                        )
                        // A false answer goes on to PineDrama's own first instruction, past the guard's return.
                        assertEquals(4, (code[2] as BuilderOffsetInstruction).target.location.index)
                        assertEquals(before[index], ops(prompt).drop(4).map { it.opcode })
                    }
                    checked = true
                }
            }
            ShareGuideFingerprint.clearMatch()
            Patcher(PatcherConfig(apk, temporary.newFolder())).use { patcher ->
                patcher += setOf(probe)
                runBlocking { patcher().collect { result -> result.exception?.let { throw it } } }
            }
            ShareGuideFingerprint.clearMatch()
            assertTrue("$version: the probe never ran", checked)
        }
    }

    /** A const-string of [trigger] right before a call of [prompt] that hands it over. */
    private fun Method.handsToPrompt(trigger: String, prompt: MethodReference): Boolean {
        val instructions = implementation?.instructions?.toList() ?: return false
        return instructions.withIndex().any { (index, instruction) ->
            if (index == 0 || instruction.opcode != Opcode.INVOKE_VIRTUAL) return@any false
            if (instruction.getReference<MethodReference>()?.let { MethodUtil.methodSignaturesMatch(it, prompt) } != true) {
                return@any false
            }
            if (instruction.getReference<MethodReference>()?.definingClass != prompt.definingClass) return@any false
            val load = instructions[index - 1]
            load.opcode == Opcode.CONST_STRING &&
                (load as OneRegisterInstruction).registerA == (instruction as FiveRegisterInstruction).registerD &&
                load.getReference<StringReference>()?.string == trigger
        }
    }

    /** Whether a branch in [method] lands on its first instruction, where the guard goes. */
    private fun branchesToStart(method: Method): Boolean {
        var at = 0
        for (instruction in method.implementation!!.instructions) {
            if (instruction is OffsetInstruction && at + instruction.codeOffset == 0) return true
            at += instruction.codeUnits
        }
        return false
    }
}
