package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun BytecodePatchContext.patchSync2chHistory(version: String) {
    val owner = when (version) {
        "0.8.10.191 dev" -> "Lo/o6;"
        "0.8.10.226 dev" -> "Lo/getAlignItems;"
        "0.8.10.242 dev" -> "Lo/BatchResultToken;"
        else -> return
    }
    val methods = mutableClassDefBy(owner).methods
    val sender = methods.single { it.parameterTypes == listOf("J") && it.returnType == "Ljava/io/File;" }
    val sendCode = sender.implementation!!.instructions
    val closing = sendCode.withIndex().single { (_, op) ->
        ((op as? ReferenceInstruction)?.reference as? StringReference)?.string == "</sync2ch_request>"
    }.index
    val write = sendCode[closing + 1] as FiveRegisterInstruction
    check((write as ReferenceInstruction).reference.toString() ==
        "Ljava/io/Writer;->write(Ljava/lang/String;)V")
    sender.addInstruction(closing + 1,
        "invoke-static/range {v${write.registerC} .. v${write.registerC}}, Lapp/morphe/extension/chmate/Sync2chHistory;->write(Ljava/io/Writer;)V")

    val query = sendCode.withIndex().single { (_, op) ->
        ((op as? ReferenceInstruction)?.reference as? StringReference)?.string == "flag DESC"
    }.index
    val resultIndex = (query + 1..query + 4).single { sendCode[it].opcode == Opcode.MOVE_RESULT_OBJECT }
    val list = (sendCode[resultIndex] as OneRegisterInstruction).registerA
    sender.addInstruction(resultIndex + 1,
        "invoke-static/range {v$list .. v$list}, Lapp/morphe/extension/chmate/Sync2chBoards;->filterFavorites(Ljava/util/ArrayList;)V")

    val importer = methods.single {
        it.returnType == "V" && it.parameterTypes.size == 2 &&
            it.parameterTypes.first().startsWith("Lo/") && it.parameterTypes.last() == "I"
    }
    val importCode = importer.implementation!!.instructions
    val urlRead = importCode.withIndex().first { (_, op) ->
        val field = (op as? ReferenceInstruction)?.reference as? FieldReference
        op.opcode == Opcode.IGET_OBJECT && field?.definingClass == importer.parameterTypes.first() &&
            field.name == "h" && field.type == "Ljava/lang/String;"
    }
    val register = (urlRead.value as TwoRegisterInstruction).registerA
    // Re-read the URL on the allowed path so native parsing sees its original register type.
    importer.addInstructionsWithLabels(urlRead.index + 1, """
        invoke-static/range {v$register .. v$register}, Lapp/morphe/extension/chmate/Sync2chBoards;->allowsIncoming(Ljava/lang/String;)Z
        move-result v$register
        if-nez v$register, :restore_url
        return-void
        :restore_url
        iget-object v$register, v${(urlRead.value as TwoRegisterInstruction).registerB}, ${(urlRead.value as ReferenceInstruction).reference}
    """.trimIndent())

    val receiver = methods.single { it.parameterTypes == listOf("[Ljava/lang/Object;") &&
        it.implementation?.instructions?.any { op ->
            ((op as? ReferenceInstruction)?.reference as? StringReference)?.string == "sync2ch_response.xml"
        } == true }
    val fileOpen = receiver.implementation!!.instructions.withIndex().single { (_, op) ->
        (op as? ReferenceInstruction)?.reference.toString() == "Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V"
    }
    val file = (fileOpen.value as FiveRegisterInstruction).registerD
    receiver.addInstruction(fileOpen.index + 1,
        "invoke-static/range {v$file .. v$file}, Lapp/morphe/extension/chmate/Sync2chHistory;->receive(Ljava/io/File;)V")
}
