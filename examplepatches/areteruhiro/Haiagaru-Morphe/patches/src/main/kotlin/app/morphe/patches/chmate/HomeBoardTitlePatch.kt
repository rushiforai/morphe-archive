package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun BytecodePatchContext.patchBoardTitleFromSubject() {
    val owner = mutableClassDefBy("Lo/BatchResult;")
    val signature = listOf("Lo/getBackImage;", "Ljp/syoboi/a2chMate/client/BBSUrlInfo;", "Lo/KeJmc;")
    val original = owner.methods.single { it.name == "a" && it.parameterTypes == signature && it.returnType == "V" }
    val base = original.implementation!!
    check(base.registerCount == 15)
    val body = base.instructions.toList()
    val validate = "Lapp/morphe/extension/chmate/HomeBoardTitle;->isThreadTitle(Ljava/lang/String;Ljava/util/List;)Z"
    val readSettings = body.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.toString() ==
            "Lo/BatchResult;->c(Lo/getBackImage;Ljp/syoboi/a2chMate/client/BBSUrlInfo;)Ljava/lang/String;"
    }
    val htmlTitle = body.indexOfFirst {
        (it as? ReferenceInstruction)?.reference.toString() ==
            "Ljp/syoboi/utils/NativeUtils;->htmlToText(Ljava/lang/String;Z)Ljava/lang/String;"
    }
    check(readSettings > 0 && body[readSettings - 1].opcode == Opcode.RETURN_VOID)
    check(htmlTitle > readSettings && body[htmlTitle + 1].opcode == Opcode.MOVE_RESULT_OBJECT)
    val guarded = MutableMethod(ImmutableMethod(owner.type, "haiagaruDiscoverBoardTitle",
        original.parameters + ImmutableMethodParameter("Lo/showCloseButton;", emptySet(), null),
        original.returnType, original.accessFlags, original.annotations, original.hiddenApiRestrictions,
        ImmutableMethodImplementation(16, body, base.tryBlocks, base.debugItems)))
    // HTML is a fallback. A matching subject entry identifies a thread title.
    guarded.addInstructionsWithLabels(htmlTitle + 2, """
        invoke-static {v1, p4}, $validate
        move-result v3
        if-eqz v3, :valid_html_title
        if-nez v14, :keep_existing_title
        iget-object v1, p2, Ljp/syoboi/a2chMate/client/BBSUrlInfo;->c:Lo/zzbvt;
        invoke-interface {v1}, Lo/zzbvt;->getValue()Ljava/lang/Object;
        move-result-object v1
        check-cast v1, Ljp/syoboi/a2chMate/client/BoardID;
        iget-object v1, v1, Ljp/syoboi/a2chMate/client/BoardID;->d:Ljava/lang/String;
        goto :valid_html_title
        :keep_existing_title
        return-void
        :valid_html_title
        nop
    """.trimIndent())
    // The native fast return keeps already named boards. Reopen only a name
    // that exactly matches one of the threads freshly downloaded for this board.
    guarded.replaceInstruction(readSettings - 1, "iget-object v1, v14, Lo/KeJGNk;->h:Ljava/lang/String;")
    guarded.addInstructionsWithLabels(readSettings, """
        invoke-static {v1, p4}, $validate
        move-result v3
        if-nez v3, :refresh_board_title
        return-void
        :refresh_board_title
        nop
    """.trimIndent())
    owner.methods.add(guarded)

    val call = owner.methods.flatMap { method ->
        method.implementation?.instructions?.withIndex()?.filter {
            (it.value as? ReferenceInstruction)?.reference.toString() == original.toString()
        }?.map { method to it.index }.orEmpty()
    }.single()
    val caller = call.first.implementation!!.instructions.toList()
    check(caller[call.second].opcode == Opcode.INVOKE_DIRECT)
    check(caller.subList(call.second - 6, call.second).any {
        (it as? ReferenceInstruction)?.reference.toString() == "Lo/getBackImage\$write;->b:Lo/showCloseButton;"
    })
    call.first.replaceInstruction(call.second, "invoke-direct {v11, v12, v4, v10, v1}, $guarded")
    call.first.addInstructionsWithLabels(call.second, "iget-object v1, v13, Lo/getBackImage\$write;->b:Lo/showCloseButton;")
}
