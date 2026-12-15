package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.extensions.InstructionExtensions.removeInstructions
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTaxiPullDownPromotionPatch = patch(
    name = "Hide Taxi Pull-down Promotion",
    description = "Hides promotional pull-down banners on taxi home and route result pages while retaining order notices.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/homepage/scene/card/NewHomeFullScreenCard;"
        val helper = "Lmap/android/baidu/rentcaraar/homepage/helper/PushHelper;"
        val method = classDefBy(owner).methods.single {
            it.name == "requestPullDownNotice" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("I")
        }.getMutableMethod()
        val index = method.referenceIndex(Opcode.INVOKE_VIRTUAL, "$helper->requestPullDownNoticeData(I)V")
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        val getter = instructions.getOrNull(index - 2)
        val result = instructions.getOrNull(index - 1)
        val (receiver, page) = instructions[index].registersUsed
        val receiverRegister = method.p0Register
        check(getter?.opcode == Opcode.INVOKE_STATIC &&
            getter.getReference<MethodReference>()?.toString() == "$helper->getInstance()$helper" &&
            result?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            result.registersUsed == listOf(receiver) && receiver < receiverRegister &&
            page == receiverRegister + 1 &&
            instructions.getOrNull(index + 1)?.opcode == Opcode.RETURN_VOID &&
            implementation.tryBlocks.isEmpty() &&
            !instructions.hasBranchTargetIn(index - 1..index)) {
            "Unexpected taxi pull-down promotion request flow"
        }

        method.removeInstructions(index - 2, 3)
    }
}
