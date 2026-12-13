package app.sjshb57.patches.baidumap.taxi

import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getReference
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideTaxiVipAvatarPatch = patch(
    name = "Hide Taxi VIP Avatar Frame",
    description = "Uses the normal avatar layout instead of the VIP avatar decoration on taxi pages.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Taxi")

    execute {
        val owner = "Lmap/android/baidu/rentcaraar/homepage/entry/my/HomePageUserCenterView;"
        val config = "Lmap/android/baidu/rentcaraar/homepage/response/HomeBaseInfoResponse\$HomeBaseConfig;"
        val method = mutableClassDefBy(owner).methods.single {
            it.name == "setBaseInfoData" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf(config)
        }
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        val index = method.referenceIndex(Opcode.INVOKE_DIRECT, "$owner->getSkinHeadUrl()Ljava/lang/String;")
        val branchIndex = index + 5
        val branch = instructions[branchIndex] as BuilderOffsetInstruction
        val target = branch.target.location.index
        val layout = "Landroid/widget/RelativeLayout;"

        check(instructions[index + 1].opcode == Opcode.MOVE_RESULT_OBJECT &&
            instructions[index + 2].getReference<MethodReference>()?.toString() ==
                "Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z" &&
            instructions[index + 3].opcode == Opcode.MOVE_RESULT &&
            instructions[index + 4].opcode == Opcode.CONST_16 &&
            branch.opcode == Opcode.IF_EQZ &&
            instructions.getOrNull(target + 2)?.getReference<FieldReference>()?.toString() ==
                "$owner->vipHeadLayout:$layout" &&
            instructions.getOrNull(target + 4)?.getReference<FieldReference>()?.toString() ==
                "$owner->headLayout:$layout") { "Unexpected taxi avatar layout branch" }

        implementation.replaceInstruction(branchIndex, BuilderInstruction20t(Opcode.GOTO_16, branch.target))
    }
}
