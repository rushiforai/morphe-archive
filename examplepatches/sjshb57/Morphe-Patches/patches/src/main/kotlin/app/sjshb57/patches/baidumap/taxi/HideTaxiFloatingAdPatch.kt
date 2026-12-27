package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceAt
import app.sjshb57.patches.baidumap.references
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTaxiFloatingAdPatch = patch(
    name = "Hide Taxi Floating Ad",
    description = "Hides the floating promotion on the phone taxi map page.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val component = "Lmap/android/baidu/rentcaraar/newhome/mid/MidMapUICoponent;"
        val controller = classDefBy(component).fields.single { it.name == "dragViewController" }.type
        val info = "Lmap/android/baidu/rentcaraar/detail/model/OperationDraggingInfo;"
        val view = "Lmap/android/baidu/rentcaraar/common/view/widget/OperationDraggingView;"
        val icon = "$info->icon:Ljava/lang/String;"
        val display = mutableClassDefBy(controller).methods.single {
            it.returnType == "V" && it.parameterTypes.isEmpty() && it.references(icon) &&
                it.references("$view->getDraggingImageView()Landroid/widget/ImageView;")
        }

        val instructions = checkNotNull(display.implementation).instructions
        val index = instructions.indices.single { i ->
            val field = instructions[i].getReference<FieldReference>() ?: return@single false
            instructions[i].opcode == Opcode.IGET_OBJECT && field.definingClass == controller &&
                field.type == info && instructions.getOrNull(i + 1)?.opcode == Opcode.IF_EQZ &&
                instructions.referenceAt(i + 2).toString() == icon
        }
        val (data, receiver) = instructions[index].registersUsed
        val branch = instructions[index + 1] as BuilderOffsetInstruction
        val target = branch.target.location.index
        val hide = instructions.referenceAt(target) as? MethodReference
        check(data != receiver && branch.registersUsed.single() == data &&
            instructions[index + 2].registersUsed.last() == data &&
            instructions[target].opcode == Opcode.INVOKE_VIRTUAL &&
            hide != null && hide.definingClass == controller &&
            hide.parameterTypes.isEmpty() && hide.returnType == "V" &&
            instructions[target].registersUsed.single() == receiver &&
            instructions[target + 1].opcode == Opcode.RETURN_VOID) { "Unexpected taxi floating promotion flow" }

        display.replaceInstruction(index, "const/4 v$data, 0x0")
    }
}
