package app.morphe.patches.chmate

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.BytecodePatchContext
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

internal fun BytecodePatchContext.patchEdgeBoardMenu(version: String) {
    val bridge = "Lapp/morphe/extension/chmate/EdgeBoardMenu;"
    if (version == "0.8.10.191 dev") {
        val method = mutableClassDefBy("Lo/ooExternalSyntheticLambda0;").methods.single {
            it.name == "onViewCreated" && it.parameterTypes.map(CharSequence::toString) ==
                listOf("Landroid/view/View;", "Landroid/os/Bundle;")
        }
        check(method.implementation!!.instructions.first().opcode == Opcode.INVOKE_SUPER)
        method.addInstructions(1, "invoke-static {p0, p1}, $bridge->appendLegacy(Ljava/lang/Object;Landroid/view/View;)V")
        return
    }
    val middle = version == "0.8.10.226 dev"
    if (!middle && version != "0.8.10.242 dev") return
    val owner = if (middle) "Lo/removeAllViews;" else "Lo/getClientKey;"
    val methods = mutableClassDefBy(owner).methods
    val method = methods.singleOrNull { candidate ->
        if (middle) candidate.name == "c" && candidate.parameterTypes.size == 10 &&
            candidate.parameterTypes.firstOrNull()?.toString() == "Lo/jni_YGNodeInsertChildJNI;"
        else candidate.name == "d" && candidate.parameterTypes.firstOrNull()?.toString() ==
            "Ljp/syoboi/a2chMate/ui/boardproperty/BoardPropertyDialogViewModel;"
    } ?: error("Missing board menu method for $version")
    val code = method.implementation!!.instructions.toList()
    fun reference(index: Int) = (code[index] as? ReferenceInstruction)?.reference as? MethodReference
    var listRegister = 8
    var modelRegister = 1
    val target = if (middle) {
        val menuGroup = code.indices.singleOrNull {
            val constructor = reference(it)
            constructor?.name == "<init>" && constructor.parameterTypes.size == 3 &&
                constructor.parameterTypes[0].toString() == "Lo/jni_YGNodeInsertChildJNI;" &&
                constructor.parameterTypes.last().toString() == "Ljava/util/List;" &&
                code[it] is FiveRegisterInstruction
        } ?: error("Missing board menu list consumer in $version")
        val call = code[menuGroup] as FiveRegisterInstruction
        modelRegister = call.registerD
        listRegister = call.registerF
        (0 until menuGroup).last {
            code[it].opcode == Opcode.MOVE_RESULT_OBJECT &&
                (code[it] as OneRegisterInstruction).registerA == listRegister
        } + 1
    } else code.indices.first {
        reference(it)?.toString() == "Lo/zzbyy;->b()V"
    }
    val callback = "$bridge->appendRows(Ljava/util/List;Ljava/lang/Object;)Ljava/util/List;"
    method.addInstructions(target, """
        invoke-static {v$listRegister, v$modelRegister}, $callback
        move-result-object v$listRegister
        ${if (middle) "" else "check-cast v$listRegister, Lo/zzbyy;"}
    """.trimIndent())
}
