package app.sjshb57.patches.tieba.ads

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.returnEarly
import app.sjshb57.patches.shared.compat.AppCompatibilities
import app.sjshb57.patches.tieba.hasString
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

@Suppress("unused")
val hideNativeAdCardsPatch = patch(
    name = "Hide Native Ad Cards",
    description = "Rejects native ad cards before they are inserted into lists and banners.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_TIEBA)
    category("Ads")

    execute {
        val marker = "is_support_lego_ad_style"
        val validate = mutableClassDefBy("Lcom/baidu/tbadk/core/data/AdvertAppInfo;").methods.single {
            it.name == "isValidate" && it.returnType == "I" && it.parameterTypes.isEmpty() && it.hasString(marker)
        }
        val instructions = checkNotNull(validate.implementation).instructions
        val flag = instructions.indexOfFirst { it.getReference<StringReference>()?.string == marker }
        check(instructions[flag + 1].getReference<MethodReference>()?.name == "findType" &&
            instructions[flag + 2].opcode == Opcode.MOVE_RESULT &&
            instructions[flag + 3].opcode == Opcode.IF_NEZ && instructions[flag + 5].opcode == Opcode.RETURN)
        val unsupported = (instructions[flag + 4] as NarrowLiteralInstruction).narrowLiteral
        check(unsupported != 0)
        validate.returnEarly(unsupported)
    }
}
