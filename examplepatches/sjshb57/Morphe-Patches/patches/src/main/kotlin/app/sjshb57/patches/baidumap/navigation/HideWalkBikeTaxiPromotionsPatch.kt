package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.p0Register
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideWalkBikeTaxiPromotionsPatch = patch(
    name = "Hide Walk Bike Taxi Promotions",
    description = "Hides the animated taxi shortcut icon and promotional badge on walking and cycling route result pages.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/baidumaps/route/footbike/widget/banner/WalkBikeBottomBarTaxiView;"
        val method = classDefBy(owner).methods.single {
            it.name == "setDataAndUpdate" && it.returnType == "V" &&
                it.parameterTypes.size == 2 && it.parameterTypes[1] == "Ljava/lang/String;"
        }.getMutableMethod()
        val instructions = checkNotNull(method.implementation).instructions
        val receiver = method.p0Register

        fun callIndex(name: String): Int = instructions.indices.single { i ->
            val instruction = instructions[i]
            instruction.opcode == Opcode.INVOKE_DIRECT &&
                instruction.getReference<MethodReference>()?.toString() == "$owner->$name()V" &&
                instruction.registersUsed == listOf(receiver)
        }

        fun branchAt(index: Int, opcode: Opcode): BuilderOffsetInstruction {
            val branch = instructions.getOrNull(index) as? BuilderOffsetInstruction
            check(branch != null && branch.opcode == opcode) { "Unexpected taxi promotion branch at $index" }
            return branch
        }

        val animatedThenStatic = callIndex("setStaticAfterDynamicIcon")
        val animated = callIndex("setDynamicButton")
        val static = callIndex("setStaticButton")
        val buttonName = callIndex("setButtonName")
        val animatedCheck = branchAt(animatedThenStatic - 5, Opcode.IF_EQZ)
        val staticPath = branchAt(animated - 1, Opcode.IF_EQZ)

        check(animatedCheck.target.location.index == animated - 4 &&
            branchAt(animatedThenStatic - 1, Opcode.IF_EQZ).target.location.index == animated - 4 &&
            staticPath.target.location.index == static - 4 &&
            branchAt(static - 1, Opcode.IF_EQZ).target.location.index == buttonName &&
            static + 1 == buttonName &&
            branchAt(animatedThenStatic + 1, Opcode.GOTO).target.location.index == buttonName &&
            branchAt(animated + 1, Opcode.GOTO).target.location.index == buttonName) {
            "Unexpected walk bike taxi icon selection"
        }

        val tipText = callIndex("setTipText")
        val tipByCount = callIndex("showTipByShowCount")
        val tipByClick = callIndex("checkTipIsNeedShowByClick")
        val afterTip = branchAt(tipByClick - 1, Opcode.IF_NEZ)
        check(tipText == buttonName + 1 && tipText < tipByCount && tipByCount < tipByClick &&
            afterTip.target.location.index == tipByClick + 1 &&
            branchAt(tipByCount - 1, Opcode.IF_NEZ).target.location.index == tipByClick + 1 &&
            branchAt(tipByCount + 1, Opcode.GOTO).target.location.index == tipByClick + 1) {
            "Unexpected walk bike taxi badge selection"
        }

        method.replaceInstruction(tipText, BuilderInstruction20t(Opcode.GOTO_16, afterTip.target))
        method.replaceInstruction(animatedThenStatic - 5, BuilderInstruction20t(Opcode.GOTO_16, staticPath.target))
    }
}
