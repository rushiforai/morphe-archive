package app.sjshb57.patches.tieba.image

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.referenceIndex
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11n
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val showOriginalImageButtonPatch = patch(
    name = "Show Original Image Button",
    description = "Shows the original image button when an original image is available.",
    default = false
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Images")

    execute {
        val field = "Lcom/baidu/tbadk/coreExtra/view/ImageUrlData;->mIsShowOrigonButton:Z"
        val method = mutableClassDefBy("Lcom/baidu/tbadk/coreExtra/view/UrlDragImageView;").methods.single {
            it.returnType == "Z" && it.parameterTypes.isEmpty() &&
                it.implementation?.instructions?.any { instruction ->
                    instruction.opcode == Opcode.IGET_BOOLEAN &&
                        instruction.getReference<FieldReference>()?.toString() == field
                } == true
        }
        val index = method.referenceIndex(Opcode.IGET_BOOLEAN, field)
        val register = (method.implementation!!.instructions[index] as TwoRegisterInstruction).registerA
        method.replaceInstruction(index, BuilderInstruction11n(Opcode.CONST_4, register, 1))
    }
}
