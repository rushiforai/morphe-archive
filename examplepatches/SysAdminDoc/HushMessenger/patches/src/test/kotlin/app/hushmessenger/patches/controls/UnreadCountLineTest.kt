package app.hushmessenger.patches.controls

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** Smali bodies are trimmed flush left, so a pattern that carries indentation would quietly leave the body stock. */
private fun String.lineBodyWith(target: String, replacement: String): String {
    assertTrue(contains(target), "the fixture body no longer contains: $target")
    return replace(target, replacement)
}

/** #395: the "n new messages" line counts from the read on this phone. */
class UnreadCountLineTest {
    private fun snippetOf(classes: List<MutableClass>): MutableMethod = classes.single { it.type == UNREAD_SNIPPET }.methods.single()

    /**
     * Right after the answer the count and the chat's key go to the extension with the answer, from registers nothing
     * reads again, and right after the count is read the extension's count takes its pair. Nothing else moves, and a
     * second pass changes nothing.
     */
    @Test fun theCountGoesThroughTheExtensionRightAfterTheSnippetReadsIt() {
        val classes = localReadFixture()
        val found = findControls(classes)
        assertEquals(listOf(SYNTHETIC_UNREAD_COUNT_LINE), found.getValue(UNREAD_COUNT_LINE).map { it.hookId() })
        validateControls(found, setOf(UNREAD_COUNT_LINE))
        assertEquals(setOf(SYNTHETIC_UNREAD_COUNT_LINE), SYNTHETIC_PROFILE.hooks.getValue(UNREAD_COUNT_LINE))
        assertEquals(1, BASE_PROFILE.hooks.getValue(UNREAD_COUNT_LINE).size)
        val method = snippetOf(classes)
        val before = method.implementation!!.instructions.toList()
        val answerAt = before.indexOfFirst { it.opcode == Opcode.MOVE_RESULT }
        val countAt = before.indexOfFirst { it.opcode == Opcode.IGET_WIDE }
        injectControl(UNREAD_COUNT_LINE, mapOf(UNREAD_COUNT_LINE to listOf(method)))
        val code = method.implementation!!.instructions.toList()
        assertEquals(before.size + 6, code.size)
        assertEquals(before.take(answerAt + 1).map { it.opcode }, code.take(answerAt + 1).map { it.opcode })
        // After the answer in v0: the count into v2/v3 and the key into v1, both off the summary in p1 (v13).
        val askedCount = code[answerAt + 1] as TwoRegisterInstruction
        assertEquals(Opcode.IGET_WIDE, askedCount.opcode)
        assertEquals(2, askedCount.registerA)
        assertEquals(13, askedCount.registerB)
        assertEquals("$THREAD_SUMMARY->A0N:J", (askedCount as ReferenceInstruction).reference.toString())
        val askedKey = code[answerAt + 2] as TwoRegisterInstruction
        assertEquals(Opcode.IGET_OBJECT, askedKey.opcode)
        assertEquals(1, askedKey.registerA)
        assertEquals("$THREAD_SUMMARY->A0f:$THREAD_KEY_TYPE", (askedKey as ReferenceInstruction).reference.toString())
        val asked = code[answerAt + 3] as FiveRegisterInstruction
        assertEquals(UNREAD_LINE_ASKED, (asked as ReferenceInstruction).reference.toString())
        assertEquals(listOf(1, 2, 3, 0), listOf(asked.registerC, asked.registerD, asked.registerE, asked.registerF))
        // The stock branch on the answer and the count read follow, then the count's own call.
        assertEquals(before.subList(answerAt + 1, countAt + 1).map { it.opcode }, code.subList(answerAt + 4, countAt + 4).map { it.opcode })
        val countKey = code[countAt + 4] as TwoRegisterInstruction
        assertEquals(Opcode.IGET_OBJECT, countKey.opcode)
        assertEquals(0, countKey.registerA)
        assertEquals(13, countKey.registerB)
        val count = code[countAt + 5] as FiveRegisterInstruction
        assertEquals(UNREAD_LINE_COUNT, (count as ReferenceInstruction).reference.toString())
        assertEquals(listOf(0, 3, 4), listOf(count.registerC, count.registerD, count.registerE))
        assertEquals(Opcode.MOVE_RESULT_WIDE, code[countAt + 6].opcode)
        assertEquals(3, (code[countAt + 6] as OneRegisterInstruction).registerA)
        assertEquals(before.drop(countAt + 1).map { it.opcode }, code.drop(countAt + 7).map { it.opcode })
        injectControl(UNREAD_COUNT_LINE, mapOf(UNREAD_COUNT_LINE to listOf(method)))
        assertEquals(code, method.implementation!!.instructions.toList())
    }

    @Test fun aSnippetThatDoesntReadTheCountTheSameWayIsRefusedBeforeAnyEdit() {
        val shapes = mapOf(
            "compared with 2" to UNREAD_SNIPPET_BODY.lineBodyWith("const-wide/16 v1, 0x1", "const-wide/16 v1, 0x2"),
            "no branch on the comparison" to UNREAD_SNIPPET_BODY.lineBodyWith("if-lez v0, :none", "if-gez v0, :none"),
            "no chat key" to UNREAD_SNIPPET_BODY.lineBodyWith("iget-object v1, p1, $THREAD_SUMMARY->A0f:$THREAD_KEY_TYPE\n", ""),
        )
        for ((case, body) in shapes) {
            val classes = localReadFixture(snippets = listOf(unreadSnippet(body)))
            assertTrue(findControls(classes).getValue(UNREAD_COUNT_LINE).isEmpty(), case)
            assertFailsWith<PatchException>(case) { validateControls(findControls(classes), setOf(UNREAD_COUNT_LINE)) }
        }
        // The shape holds, but something jumps onto the count's hook point: the patch stops before its first edit.
        val jumped = UNREAD_SNIPPET_BODY.lineBodyWith("const-wide/16 v1, 0x1", ":count\nconst-wide/16 v1, 0x1")
            .lineBodyWith("const/4 v1, 0x0\nreturn-object v1", "const/4 v1, 0x0\nif-nez v13, :count\nreturn-object v1")
        val method = snippetOf(localReadFixture(snippets = listOf(unreadSnippet(jumped))))
        val stock = method.implementation!!.instructions.toList()
        assertFailsWith<PatchException> { injectControl(UNREAD_COUNT_LINE, mapOf(UNREAD_COUNT_LINE to listOf(method))) }
        assertEquals(stock, method.implementation!!.instructions.toList())
    }
}
