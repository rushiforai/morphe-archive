package app.jellyfinsta.patches.instagram.direct.preview

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableFieldReference
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class PreviewChatsPatchTest {
    private fun compileMethod(
        definingClass: String,
        name: String,
        params: List<String>,
        returnType: String,
        isStatic: Boolean,
        registers: Int,
        body: String,
    ): MutableMethod {
        val access = if (isStatic) AccessFlags.PUBLIC.value or AccessFlags.STATIC.value else AccessFlags.PUBLIC.value
        val immutable = ImmutableMethod(
            definingClass,
            name,
            params.map { ImmutableMethodParameter(it, emptySet(), null) },
            returnType,
            access,
            emptySet(),
            emptySet(),
            ImmutableMethodImplementation(registers, emptyList(), emptyList(), emptyList()),
        )
        return MutableMethod(immutable).apply { addInstructions(0, body.trimIndent()) }
    }

    @Test
    fun `findEnumFieldName locates enum constant stored after MARK_AS_UNREAD`() {
        val clinit = compileMethod(
            definingClass = "Lfixture/MenuEnum;",
            name = "<clinit>",
            params = emptyList(),
            returnType = "V",
            isStatic = true,
            registers = 2,
            body = """
                const-string v0, "MARK_AS_UNREAD"
                new-instance v1, Lfixture/MenuEnum;
                sput-object v1, Lfixture/MenuEnum;->UNREAD_ROW:Lfixture/MenuEnum;
                return-void
            """,
        )
        assertEquals("UNREAD_ROW", findEnumFieldName(clinit, "Lfixture/MenuEnum;", "MARK_AS_UNREAD"))
    }

    @Test
    fun `offer label and action hooks wire ChatPreview methods cleanly`() {
        val builder = compileMethod(
            definingClass = "Lfixture/Builder;",
            name = "build",
            params = listOf("Ljava/util/List;"),
            returnType = "V",
            isStatic = true,
            registers = 3,
            body = "return-void",
        )
        installMenuOfferHook(builder, 0, "Lfixture/MenuEnum;")
        assertTrue(
            builder.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "offer"
            },
        )

        val labels = compileMethod(
            definingClass = "Lfixture/Labels;",
            name = "labels",
            params = listOf("Ljava/util/List;"),
            returnType = "[Ljava/lang/String;",
            isStatic = true,
            registers = 3,
            body = """
                const/4 v0, 0x0
                return-object v0
            """,
        )
        installMenuLabelHook(labels, 0, 1, 0)
        assertTrue(
            labels.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "label"
            },
        )

        val action = compileMethod(
            definingClass = "Lfixture/Action;",
            name = "onRow",
            params = listOf("Lfixture/MenuEnum;", "Lcom/instagram/model/direct/DirectThreadKey;"),
            returnType = "V",
            isStatic = false,
            registers = 5,
            body = "return-void",
        )
        val sessionField: FieldReference = ImmutableFieldReference(
            "Lfixture/Action;",
            "session",
            "Lcom/instagram/common/session/UserSession;",
        )
        installMenuActionHook(action, 0, 1, sessionField)
        assertTrue(
            action.implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "open"
            },
        )
    }

    @Test
    fun `writeMessageBridges populates all PreviewMessages field readers`() {
        val stubs = mutableMapOf<String, MutableMethod>()
        stubs["isMessage"] = compileMethod("Lfixture/Bridge;", "isMessage", listOf("Ljava/lang/Object;"), "Z", true, 2, "const/4 v0, 0x0\nreturn v0")
        for (n in listOf("id", "sender", "text", "time", "kind")) {
            stubs[n] = compileMethod("Lfixture/Bridge;", n, listOf("Ljava/lang/Object;"), "Ljava/lang/String;", true, 2, "const/4 v0, 0x0\nreturn-object v0")
        }
        stubs["sentByViewer"] = compileMethod("Lfixture/Bridge;", "sentByViewer", listOf("Ljava/lang/Object;"), "Z", true, 2, "const/4 v0, 0x0\nreturn v0")

        val owner = "Lfixture/Message;"
        val fields = MessageFields(
            owner = owner,
            id = ImmutableFieldReference(owner, "fId", "Ljava/lang/String;"),
            time = ImmutableFieldReference(owner, "fTime", "Ljava/lang/String;"),
            sender = ImmutableFieldReference(owner, "fSender", "Ljava/lang/String;"),
            sent = ImmutableFieldReference(owner, "fSent", "Z"),
            text = ImmutableFieldReference(owner, "fText", "Ljava/lang/String;"),
            kind = ImmutableFieldReference(owner, "fKind", "Lfixture/MsgType;"),
        )

        writeMessageBridges(fields) { name, _, _ -> stubs.getValue(name) }

        assertTrue(stubs.getValue("isMessage").implementation!!.instructions.any { it.opcode == Opcode.INSTANCE_OF })
        assertTrue(stubs.getValue("sentByViewer").implementation!!.instructions.any { it.opcode == Opcode.IGET_BOOLEAN })
        assertTrue(
            stubs.getValue("kind").implementation!!.instructions.any {
                ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "name"
            },
        )
    }

    @Test
    fun `isChatMenuShowAt detects popup sequence preceded by setHeight and menu measure`() {
        val method = compileMethod(
            definingClass = "Lfixture/Host;",
            name = "showMenu",
            params = listOf("Lfixture/MenuPopup;", "Landroid/view/View;"),
            returnType = "V",
            isStatic = true,
            registers = 6,
            body = """
                invoke-virtual {v4}, Lfixture/MenuPopup;->measure()V
                const/16 v0, 0x64
                invoke-virtual {v4, v0}, Landroid/widget/PopupWindow;->setHeight(I)V
                const/4 v1, 0x0
                invoke-virtual {v4, v5, v1, v1}, Landroid/widget/PopupWindow;->showAsDropDown(Landroid/view/View;II)V
                return-void
            """,
        )
        val insns = method.implementation!!.instructions.toList()
        val showIndex = insns.indexOfFirst {
            ((it as? ReferenceInstruction)?.reference as? MethodReference)?.name == "showAsDropDown"
        }
        assertTrue(isChatMenuShowAt(insns, showIndex) { it == "Lfixture/MenuPopup;" })
        assertFalse(isChatMenuShowAt(insns, showIndex) { false })
    }
}
