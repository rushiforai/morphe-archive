package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideBusFeedbackAnimationPatch = patch(
    name = "Hide Bus Feedback Animation",
    description = "Keeps the default feedback icon on bus route detail maps instead of promotional animated icons.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val prefix = "Lcom/baidu/baidumaps/route/bus/"
        val owner = "${prefix}widget/maplayout/BusSolutionToolsAdapter;"
        val tool = "${prefix}widget/maplayout/BusToolType;"
        val material = "${prefix}material/PubtravelCommonMaterialManager;"
        val method = classDefBy(owner).methods.single {
            it.name == "setToolsListData" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }.getMutableMethod()
        val instructions = checkNotNull(method.implementation).instructions
        val index = method.referenceIndex(
            Opcode.INVOKE_VIRTUAL,
            "$material->getBusDetailUgcEntranceIconUrl()Ljava/lang/String;"
        )
        val setter = method.referenceIndex(Opcode.INVOKE_VIRTUAL, "$tool->setIconUrl(Ljava/lang/String;)V")
        val result = instructions[index + 1]
        val guard = instructions[index + 2] as? BuilderOffsetInstruction
        check(result.opcode == Opcode.MOVE_RESULT_OBJECT && guard?.opcode == Opcode.IF_EQZ &&
            guard.registersUsed == result.registersUsed) {
            "Unexpected bus feedback icon URL flow"
        }

        val emptyIndex = guard.target.location.index
        val empty = instructions[emptyIndex]
        val skip = instructions[emptyIndex + 1] as? BuilderOffsetInstruction
        val register = result.registersUsed.single()
        check(index + 2 < emptyIndex && emptyIndex + 1 < setter &&
            empty.opcode == Opcode.CONST_4 && (empty as NarrowLiteralInstruction).narrowLiteral == 1 &&
            skip?.opcode == Opcode.IF_NEZ && skip.registersUsed == empty.registersUsed &&
            skip.target.location.index == setter + 1 &&
            instructions[setter].registersUsed.last() == register &&
            instructions.subList(emptyIndex + 2, setter).any {
                it.getReference<StringReference>()?.string == "report"
            }) { "Unexpected bus feedback icon override branch" }

        method.replaceInstruction(index + 1, "const/4 v$register, 0x0")
    }
}
