package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

internal fun BytecodePatchContext.patchReadingAccessError(version: String) {
    val (owner, response, exception) = when (version) {
        "0.8.10.191 dev" -> Triple(
            "Lo/getLabel;", "Lo/r8lambda4sy1jIZDDj0VvqfE_7RbnJrDAgk;",
            "Lo/getSegments\$setHasDecor;-><init>(Ljava/lang/String;I)V",
        )
        "0.8.10.226 dev" -> Triple(
            "Lo/OpenJSSEPlatformCompanion;", "Lo/zzdY;",
            "Lo/androidLogokhttp;-><init>(Ljava/lang/String;I)V",
        )
        "0.8.10.242 dev" -> Triple(
            "Lo/getBackImage;", "Lo/zzcvx;", "Lo/Ff3;-><init>(Ljava/lang/String;I)V",
        )
        else -> return
    }
    val method = mutableClassDefBy(owner).methods.single {
        it.parameterTypes.map(CharSequence::toString) == listOf(response) && it.returnType == "V" &&
            it.name == if (version == "0.8.10.242 dev") "d" else "c"
    }
    val code = method.implementation!!.instructions.toList()
    val responseLabel = code.indexOfFirst {
        ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == "\n[サーバーからの応答]\n"
    }
    check(responseLabel >= 0) { "Native HTTP error label changed: $version" }
    val creator = code.indices.drop(responseLabel + 1).single {
        ((code[it] as? ReferenceInstruction)?.reference as? MethodReference)?.toString() == exception
    }
    val argument = (code[creator] as FiveRegisterInstruction).registerD
    val message = (responseLabel + 1 until creator).last {
        code[it].opcode == Opcode.MOVE_RESULT_OBJECT && (code[it] as OneRegisterInstruction).registerA == argument
    }
    check(((code[message - 1] as? ReferenceInstruction)?.reference as? MethodReference)?.name == "toString")
    method.addInstructions(message + 1, """
        invoke-static {v$argument}, Lapp/morphe/extension/chmate/ReadingAccessError;->format(Ljava/lang/String;)Ljava/lang/String;
        move-result-object v$argument
    """.trimIndent())
}
