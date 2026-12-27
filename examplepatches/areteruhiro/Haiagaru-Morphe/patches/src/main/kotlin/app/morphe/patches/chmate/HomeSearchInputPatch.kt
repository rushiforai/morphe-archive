package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction

internal fun BytecodePatchContext.patchHomeSearchInput242() {
    val watcher = mutableClassDefBy("Lo/zak\$IconCompatParcelizer;").methods.single {
        it.name == "onTextChanged" && it.parameterTypes == listOf("Ljava/lang/CharSequence;", "I", "I", "I")
    }
    val code = watcher.implementation!!.instructions.toList()
    val call = code.indices.single {
        (code[it] as? ReferenceInstruction)?.reference?.toString() ==
            "Lo/getPackageResourcePath;->invoke(Ljava/lang/Object;)Ljava/lang/Object;"
    }
    check(watcher.implementation!!.registerCount == 5 && code[call + 1].opcode == Opcode.RETURN_VOID)
    // After normalizing text, before comparing it to the last native query,
    // also cancel a pending query if the user edited back to the original.
    check(code[5].opcode == Opcode.IGET_OBJECT && code[4].opcode == Opcode.CONST_STRING)
    watcher.addInstructionsWithLabels(5, """
        invoke-static {p0, v1}, Lapp/morphe/extension/chmate/HomeSearchInput;->defer(Ljava/lang/Object;Ljava/lang/String;)Z
        move-result v3
        if-nez v3, :done
    """.trimIndent(), ExternalLabel("done", code[call + 1]))
    val echo = mutableClassDefBy("Lo/zak;").methods.single {
        it.name == "e" && it.parameterTypes == listOf("Lo/zak;", "Ljava/lang/String;") && it.returnType == "V"
    }
    val first = echo.implementation!!.instructions.first()
    echo.addInstructionsWithLabels(0, """
        invoke-static {p0, p1}, Lapp/morphe/extension/chmate/HomeSearchInput;->staleEcho(Ljava/lang/Object;Ljava/lang/String;)Z
        move-result v0
        if-eqz v0, :native_echo
        return-void
    """.trimIndent(), ExternalLabel("native_echo", first))
}
