package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTaxiSecurityCenterIconPatch = patch(
    name = "Hide Taxi Security Center Icon",
    description = "Hides the security center shortcut on the taxi home map without disabling other safety features.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/newhome/mid/MidMapUICoponent;"
        val method = mutableClassDefBy(owner).methods.single {
            it.name == "initSecurityCenter" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }
        val instructions = checkNotNull(method.implementation).instructions
        val index = instructions.indices.single { i ->
            val field = instructions[i]
            val literal = instructions.getOrNull(i + 1)
            val call = instructions.getOrNull(i + 2)
            field.opcode == Opcode.IGET_OBJECT &&
                field.getReference<FieldReference>()?.toString() ==
                "$owner->securityCenterImg:Landroid/widget/ImageView;" &&
                literal?.opcode == Opcode.CONST_4 &&
                (literal as NarrowLiteralInstruction).narrowLiteral == 0 &&
                call?.opcode == Opcode.INVOKE_VIRTUAL &&
                call.getReference<MethodReference>()?.toString() ==
                "Landroid/widget/ImageView;->setVisibility(I)V" &&
                call.registersUsed == listOf(
                    field.registersUsed.first(),
                    literal.registersUsed.single()
                )
        }
        val register = instructions[index + 1].registersUsed.single()
        method.replaceInstruction(index + 1, "const/16 v$register, 0x8")
    }
}
