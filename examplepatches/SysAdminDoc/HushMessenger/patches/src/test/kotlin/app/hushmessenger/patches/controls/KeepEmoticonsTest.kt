package app.hushmessenger.patches.controls

import app.hushmessenger.tools.recordableHooks
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

/** 591's emoticon table, cut down: the word's hash first, the face number from its own class's lookup, then the face. */
internal const val EMOTICON_TABLE_ID = "LX/2kG;->A02(Ljava/lang/String;)Ljava/lang/String;"
internal const val EMOTICON_INDEX_ID = "LX/2kG;->A01(Ljava/lang/String;I)S"

internal fun emoticonIndex(faces: List<String> = listOf(":trans:", "(:")) = fixtureMethod(EMOTICON_INDEX_ID,
    faces.joinToString("\n") { "const-string v0, \"$it\"" } + "\nconst/4 v1, -0x1\nreturn v1",
    registers = 4, flags = AccessFlags.PUBLIC.value or AccessFlags.STATIC.value)

internal fun emoticonTable(firstUse: String = "move-result v0") = fixtureMethod(EMOTICON_TABLE_ID, """
    move-object v1, p1
    invoke-virtual {v1}, Ljava/lang/String;->hashCode()I
    $firstUse
    invoke-static {v1, v0}, $EMOTICON_INDEX_ID
    move-result v0
    if-nez v0, :face
    const/4 v0, 0x0
    return-object v0
    :face
    const-string v0, "face"
    return-object v0
""".trimIndent(), registers = 8)

class KeepEmoticonsTest {
    private fun found(classes: List<MutableClass>) = findControls(classes).getValue(EMOTICON_TABLE).map { it.hookId() }

    // #306: the table asks the extension first and answers null, the "no face" answer, while the switch is on.
    @Test fun theTableAsksTheExtensionFirstAndKeepsItsOwnCode() {
        val table = emoticonTable()
        val stock = table.implementation!!.instructions.toList()
        assertEquals(listOf(EMOTICON_TABLE_ID), found(listOf(fixtureClass("LX/2kG;", listOf(table, emoticonIndex())))))
        table.injectKeepEmoticons()
        val code = table.implementation!!.instructions.toList()
        assertEquals("Lapp/hushmessenger/extension/Emoticons;->keepAsText()Z", (code[0] as ReferenceInstruction).reference.toString())
        assertEquals(listOf(Opcode.MOVE_RESULT, Opcode.IF_EQZ, Opcode.CONST_4, Opcode.RETURN_OBJECT), code.subList(1, 5).map { it.opcode })
        assertEquals(listOf(0, 0, 0, 0), code.subList(1, 5).map { (it as OneRegisterInstruction).registerA })
        assertEquals(5, code.branchTarget(2), "Off runs Messenger's own first instruction")
        assertStockKept(stock, code.drop(5), "emoticon table")
    }

    // 591's 478, 480 and 485 builds compare the word with the faces in the table itself (LX/2kg;->A01 on 478), no lookup.
    @Test fun aTableHoldingTheFacesItselfIsFoundToo() {
        val id = "LX/2kg;->A01(Ljava/lang/String;)Ljava/lang/String;"
        fun table(faces: List<String>) = fixtureMethod(id, """
            move-object v1, p1
            invoke-virtual {v1}, Ljava/lang/String;->hashCode()I
            move-result v0
        """.trimIndent() + "\n" + faces.joinToString("\n") { "const-string v0, \"$it\"" } + "\nconst/4 v0, 0x0\nreturn-object v0",
            registers = 8)
        val whole = table(listOf(":trans:", "(:"))
        assertEquals(listOf(id), found(listOf(fixtureClass("LX/2kg;", listOf(whole)))))
        whole.injectKeepEmoticons()
        assertEquals("Lapp/hushmessenger/extension/Emoticons;->keepAsText()Z",
            (whole.implementation!!.instructions.first() as ReferenceInstruction).reference.toString())
        assertTrue(found(listOf(fixtureClass("LX/2kg;", listOf(table(listOf("(:")))))).isEmpty())
    }

    // A String lookup asking a table without the faces, or with only one, isn't the emoticon table.
    @Test fun otherStringLookupsAreLeftAlone() {
        for (faces in listOf(listOf("(:"), listOf(":trans:"), listOf("other"))) {
            assertTrue(found(listOf(fixtureClass("LX/2kG;", listOf(emoticonTable(), emoticonIndex(faces))))).isEmpty(), faces.toString())
        }
        assertTrue(found(listOf(fixtureClass("LX/2kG;", listOf(emoticonTable())), fixtureClass("LX/Zz1;", listOf(emoticonIndex())))).isEmpty())
    }

    // A table that reads v0 before writing it leaves nothing for the hook, so the patch stops before changing it, and
    // CompatTool doesn't record a table the patch would refuse.
    @Test fun aTableReadingV0FirstIsRefused() {
        val changed: MutableMethod = emoticonTable(firstUse = "add-int/lit8 v0, v0, 0x1")
        assertTrue(recordableHooks(listOf(fixtureClass("LX/2kG;", listOf(changed, emoticonIndex()))), EMOTICON_TABLE).isEmpty())
        val before = changed.implementation!!.instructions.toList()
        assertFailsWith<PatchException> { changed.injectKeepEmoticons() }
        assertEquals(before, changed.implementation!!.instructions.toList())
    }
}
