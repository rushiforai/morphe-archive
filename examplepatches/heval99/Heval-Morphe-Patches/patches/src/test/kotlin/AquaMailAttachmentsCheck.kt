import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue

private const val REMINDER = "Lapp/template/extension/aquamail/AttachmentReminder;"
private const val OBJ = "Ljava/lang/Object;"
private const val STATE = "Landroid/os/Bundle;"
private const val PART = "Lorg/kman/AquaMail/data/MailDbHelpers\$PART\$Entity;"

/** Warn about forgotten attachments: the hook in the send method, its three helpers and the extension's accessors. */
internal fun assertAttachmentReminder(classes: List<ClassDef>) {
    val send = classes.theMethod("the send method") { method ->
        method.definingClass.startsWith("Lorg/kman/AquaMail/") && method.returnType == "V" &&
            method.parameterTypes.map(CharSequence::toString) == listOf("Z", "Z") &&
            method.instructions().any { it.fieldRef()?.name == "new_message_no_recepients" }
    }
    val screen = classes.single { it.type == send.definingClass }
    val self = send.implementation!!.registerCount - 3
    val stock = stockOf(send).instructions()

    // 1. The question comes where the send options are made, so after every check of the app. The scratch register is
    //    written there before it is read, and the activity is the one the app's own dialog gets.
    val options = stock.indices.single { stock[it].code().let { code -> code.startsWith("new-instance ") && code.endsWith("/SendOptions;") } }
    val scratch = stock[options + 2].registerOf()
    assertTrue(stock[options + 2].code().startsWith("iget-object v$scratch v$self "), "the scratch register is not loaded next")
    val activity = stock[1].registerOf()
    val dialog = stock.single { it.opcode == Opcode.INVOKE_STATIC && "Lorg/kman/AquaMail/mail/SendOptions;" in it.methodRef()!!.parameterTypes.map(CharSequence::toString) }
    assertEquals(activity, (dialog as FiveRegisterInstruction).registerC, "the activity's register")
    assertInserted(
        "the send method", send,
        mapOf(
            options to listOf(
                "invoke-static[$self, $activity, ${self + 1}] $REMINDER->hold(${OBJ}Landroid/content/Context;Z)Z",
                "move-result v$scratch", "if-eqz v$scratch", "return-void",
            ),
        ),
    )
    val insns = send.instructions()
    assertEquals(options + 4, branchTargetOf(insns, options + 2), "a message that is not held goes on with the stock code")

    // 2. Leaving, saving and restoring the screen.
    for ((name, helper, bundle) in listOf(Triple("onPause", "onPause", ""), Triple("onSaveInstanceState", "save", STATE), Triple("onCreate", "restore", STATE))) {
        val method = screen.method(name, listOf(bundle).filter { it.isNotEmpty() })
        val count = if (bundle.isEmpty()) 1 else 2
        val first = method.implementation!!.registerCount - count
        assertInserted(name, method, mapOf(0 to listOf("invoke-static/range v$first..+$count $REMINDER->$helper($OBJ$bundle)V")))
    }

    // 3. The accessors. They only use the parameter registers.
    val reminder = classes.single { it.type == REMINDER }
    fun accessor(name: String, vararg expected: String) {
        val method = reminder.methods.single { it.name == name }
        val p0 = method.implementation!!.registerCount - method.parameterTypes.size
        val lines = expected.map { it.replace(Regex("p(\\d)")) { m -> "v${p0 + m.groupValues[1].toInt()}" } }
            .map { it.replace(Regex("\\[[^]]*]")) { m -> m.value.replace("v", "") } } // the arguments of a call are plain numbers
        assertEquals(lines, method.code().take(lines.size), "AttachmentReminder.$name")
    }
    fun stockField(type: String): String = screen.fields.single { it.type == type }.let { "${screen.type}->${it.name}:$type" }
    val cast = "check-cast p0 ${screen.type}"
    accessor("send", cast, "invoke-virtual[p0, p1, p2] ${screen.type}->${send.name}(ZZ)V", "return-void")
    accessor("webEditor", cast, "iget-object p0 p0 ${stockField("Lorg/kman/AquaMail/newmessage/MessageEditorWebView;")}", "return-object p0")
    accessor("plainEditor", cast, "iget-object p0 p0 ${stockField("Lcom/commonsware/cwac/richedit/RichEditText;")}", "return-object p0")

    // The loop over the parts in the send method: list, item type, "removed", then type 3 (an image in the text).
    val list = stock.indices.single { stock[it].opcode == Opcode.INVOKE_VIRTUAL && stock[it].methodRef()!!.returnType == "Ljava/util/List;" }
    val item = (list until stock.size).first { stock[it].opcode == Opcode.CHECK_CAST }
    val itemType = stock[item].code().substringAfterLast(' ')
    assertEquals(3, (stock[item + 4] as NarrowLiteralInstruction).narrowLiteral, "the inline part type")
    accessor("parts", cast, "iget-object p0 p0 ${stock[list - 1].fieldRef()}", "invoke-virtual[p0] ${stock[list].methodRef()}", "move-result-object p0", "return-object p0")
    accessor("isRemoved", "check-cast p0 $itemType", "iget-boolean p0 p0 ${stock[item + 1].fieldRef()}", "return p0")
    accessor("typeOf", "check-cast p0 $PART", "iget p0 p0 $PART->type:I", "return p0")

    // The signature: picked by the screen's own method, its text null-safe.
    val signature = reminder.methods.single { it.name == "signature" }
    val p0 = signature.implementation!!.registerCount - 1
    val code = signature.instructions()
    val pick = code[1].methodRef()!!
    val picker: Method = screen.method(pick.name, emptyList())
    assertTrue(picker.instructions().any { it.fieldRef()?.name == "mSignature" }, "AttachmentReminder.signature calls ${picker.name}")
    val text = code[4].fieldRef()!!
    assertEquals(listOf(pick.returnType, "Ljava/lang/String;"), listOf(text.definingClass, text.type), "the signature's text")
    accessor(
        "signature", cast, "invoke-virtual[p0] $pick", "move-result-object p0", "if-eqz p0", "iget-object p0 p0 $text",
        "return-object p0", "const/4 p0 #0", "return-object p0",
    )
    assertEquals(6, branchTargetOf(code, 3), "no signature (v$p0) answers null")
}
