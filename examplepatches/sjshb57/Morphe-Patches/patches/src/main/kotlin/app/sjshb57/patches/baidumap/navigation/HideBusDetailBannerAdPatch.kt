package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

@Suppress("unused")
val hideBusDetailBannerAdPatch = patch(
    name = "Hide Bus Detail Banner Ad",
    description = "Hides rotating banner advertisements on bus route detail pages while retaining route alerts.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/baidumaps/route/bus/detail2/BSDWidget2;"
        val banner = "Lcom/baidu/baidumaps/route/pubtravel/banner/HomeCardRotationBannerView;"
        val clear = "Landroid/view/ViewGroup;->removeAllViews()V"
        val method = classDefBy(owner).methods.single {
            it.name == "initRotateBannerView" && it.returnType == "V" &&
                it.parameterTypes.map(CharSequence::toString) == listOf("Landroid/view/ViewGroup;")
        }.getMutableMethod()
        val implementation = checkNotNull(method.implementation)
        val instructions = implementation.instructions
        val receiverRegister = method.p0Register
        val parent = receiverRegister + 1
        val clearIndex = method.referenceIndex(Opcode.INVOKE_VIRTUAL, clear)
        val index = instructions.indices.single { i ->
            val read = instructions[i]
            val branch = instructions.getOrNull(i + 1) as? BuilderOffsetInstruction
            val create = instructions.getOrNull(i + 2)
            read.opcode == Opcode.IGET_OBJECT &&
                read.getReference<FieldReference>()?.toString() == "$owner->mBannerRotateView:$banner" &&
                read.registersUsed.last() == receiverRegister &&
                branch?.opcode == Opcode.IF_NEZ &&
                branch.registersUsed == listOf(read.registersUsed.first()) &&
                branch.target.location.index > i + 2 &&
                create?.opcode == Opcode.NEW_INSTANCE &&
                create.getReference<TypeReference>()?.type == banner &&
                create.registersUsed == branch.registersUsed
        }

        val parentGuard = instructions.getOrNull(index - 5) as? BuilderOffsetInstruction
        val contextCall = instructions.getOrNull(index - 4)
        val contextResult = instructions.getOrNull(index - 3)
        val contextGuard = instructions.getOrNull(index - 2) as? BuilderOffsetInstruction
        val exit = instructions.getOrNull(index - 1) as? BuilderOffsetInstruction
        check(parentGuard?.opcode == Opcode.IF_EQZ && parentGuard.registersUsed == listOf(parent) &&
            contextCall?.opcode == Opcode.INVOKE_DIRECT &&
            contextCall.getReference<MethodReference>()?.toString() == "$owner->getMyContext()Landroid/content/Context;" &&
            contextCall.registersUsed == listOf(receiverRegister) &&
            contextResult?.opcode == Opcode.MOVE_RESULT_OBJECT &&
            contextGuard?.opcode == Opcode.IF_NEZ && contextGuard.registersUsed == contextResult.registersUsed &&
            contextGuard.target.location.index == index &&
            exit?.opcode == Opcode.GOTO_16 && exit.target.location.index == parentGuard.target.location.index &&
            instructions[exit.target.location.index].opcode == Opcode.RETURN_VOID &&
            clearIndex > index + 2 && instructions[clearIndex].registersUsed == listOf(parent) &&
            implementation.tryBlocks.isEmpty() &&
            !instructions.hasBranchTargetIn(index + 1..index + 1)) {
            "Unexpected bus detail banner initialization flow"
        }

        method.replaceInstruction(index + 1, "return-void")
        method.replaceInstruction(index, "invoke-virtual {v$parent}, $clear")
    }
}
