package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.instructionsOrNull
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTaxiCornerBadgesPatch = patch(
    name = "Hide Taxi Corner Badges",
    description = "Hides dynamic text badges on taxi home function shortcuts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val prefix = "Lmap/android/baidu/rentcaraar/newhome/functiontab/"
        val model = "${prefix}FunctionTabModel;"
        val holder = "Lmap/android/baidu/rentcaraar/lbs/library/adapter/base/BaseViewHolder;"
        val adapter = classDefBy("${prefix}HomeFunctionTabCard;").methods
            .asSequence()
            .flatMap { it.instructionsOrNull?.asSequence() ?: emptySequence() }
            .filter { it.opcode == Opcode.INVOKE_DIRECT }
            .mapNotNull { it.getReference<MethodReference>() }
            .filter {
                it.name == "<init>" && it.definingClass.startsWith(prefix) &&
                    it.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;", "I")
            }.map { it.definingClass }.distinct().single()

        val method = mutableClassDefBy(adapter).methods.single {
            it.returnType == "V" && it.parameterTypes.map(CharSequence::toString) == listOf(model, holder)
        }
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            val field = instructions[i].getReference<FieldReference>()
            val call = instructions.getOrNull(i + 1)?.getReference<MethodReference>()
            instructions[i].opcode == Opcode.IGET_OBJECT && field?.definingClass == model &&
                field.type == "Ljava/util/List;" &&
                instructions.getOrNull(i + 1)?.opcode == Opcode.INVOKE_STATIC &&
                call?.returnType == "Z" &&
                call.parameterTypes.map(CharSequence::toString) == listOf("Ljava/util/List;") &&
                instructions.getOrNull(i + 2)?.opcode == Opcode.MOVE_RESULT &&
                instructions.getOrNull(i + 3)?.opcode == Opcode.CONST &&
                instructions.getOrNull(i + 4)?.opcode == Opcode.IF_NEZ
        }
        val result = instructions[index + 2].registersUsed.single()
        val branch = instructions[index + 4] as BuilderOffsetInstruction
        val target = branch.target.location.index
        check(branch.registersUsed.singleOrNull() == result &&
            (instructions.getOrNull(target) as? NarrowLiteralInstruction)?.narrowLiteral == 0 &&
            instructions.getOrNull(target + 1)?.getReference<MethodReference>()?.toString() ==
                "$holder->setVisible(IZ)$holder") { "Unexpected taxi badge visibility branch" }

        method.addInstruction(index + 3, "const/16 v$result, 0x1")
    }
}
