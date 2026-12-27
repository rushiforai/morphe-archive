package app.morphe.patches.chmate

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/** The 242 renderer reads the current row separately from the reference NG map. */
internal fun BytecodePatchContext.patchRedIdRendering(version: String) {
    if (version != "0.8.10.242 dev") return
    val renderer = mutableClassDefBy("Lo/WorkSourceUtil;").methods.single {
        it.name == "b" && it.parameterTypes.map(CharSequence::toString) == listOf(
            "I", "Lo/zzadi\$_init_lambda2;", "I", "I", "Lo/zzacq;", "Ljava/util/List;",
            "Ljava/util/Map;", "Lo/IObjectWrapper;"
        )
    }
    val code = renderer.implementation!!.instructions.toList()
    val flags = code.indices.single { i ->
        val ref = (code[i] as? ReferenceInstruction)?.reference as? FieldReference
        code[i].opcode == Opcode.IGET && ref?.definingClass == "Lo/zzadi\$_init_lambda2;" && ref.name == "g" &&
            i > 0 && code[i - 1].opcode == Opcode.IPUT
    }
    val visibility = code.indices.single { i ->
        val ref = (code[i] as? ReferenceInstruction)?.reference as? FieldReference
        code[i].opcode == Opcode.IGET_OBJECT && ref?.definingClass == "Lo/IObjectWrapper;" && ref.name == "d"
    }
    // Insert in reverse order so the original instruction indices remain valid.
    renderer.replaceInstruction(visibility, "move-object/from16 v26, v8")
    renderer.addInstructionsWithLabels(visibility + 1, """
        move/from16 v27, v16
        invoke-static/range {v26 .. v27}, Lapp/morphe/extension/chmate/RedIdAutoNg;->showBody242(Ljava/lang/Object;Z)Z
        move-result v16
        iget-object v0, v10, Lo/IObjectWrapper;->d:Lo/onSpatializerAvailableChanged;
    """.trimIndent())
    renderer.addInstructionsWithLabels(flags + 1, """
        invoke-static {v8, v1}, Lapp/morphe/extension/chmate/RedIdAutoNg;->renderFlags242(Ljava/lang/Object;I)I
        move-result v1
    """.trimIndent())
}
