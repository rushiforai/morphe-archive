package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.getMutableMethod
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.registersUsed
import app.sjshb57.patches.baidumap.hasBranchTargetIn
import app.sjshb57.patches.baidumap.referenceIndex
import app.sjshb57.patches.shared.compat.AppCompatibilities
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.BuilderOffsetInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

@Suppress("unused")
val hideCyclingFloatingAdPatch = patch(
    name = "Hide Cycling Floating Ad",
    description = "Hides the floating promotional entry on cycling route result maps.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/baidumaps/route/footbike/card/BikeResultDetailCard;"
        val view = FOOT_BIKE_FLOATING_VIEW
        val visibilityCall = "Landroid/view/View;->setVisibility(I)V"
        hideFootBikeFloatingEntry(owner, "BIKE")

        val methods = classDefBy(owner).methods
        val method = methods.single {
            it.name == "preferClose" && it.returnType == "V" && it.parameterTypes.isEmpty()
        }.getMutableMethod()
        val index = method.referenceIndex(Opcode.IGET_OBJECT, "$owner->mFloatingEntryView:$view")
        val instructions = checkNotNull(method.implementation).instructions
        val receiver = instructions[index].registersUsed.first()
        val branch = instructions.getOrNull(index + 1) as? BuilderOffsetInstruction
        val call = instructions.getOrNull(index + 2)
        check(branch?.opcode == Opcode.IF_EQZ &&
            branch.registersUsed == listOf(receiver) &&
            branch.target.location.index == index + 3 &&
            call?.opcode == Opcode.INVOKE_VIRTUAL &&
            call.getReference<MethodReference>()?.toString() == visibilityCall &&
            call.registersUsed.size == 2 && call.registersUsed.first() == receiver &&
            call.registersUsed.last() != receiver &&
            instructions.getOrNull(index + 3)?.opcode == Opcode.RETURN_VOID &&
            !instructions.hasBranchTargetIn(index + 2..index + 2)) {
            "Unexpected cycling floating entry restoration"
        }

        val visibility = call.registersUsed.last()
        method.addInstruction(index + 2, "const/16 v$visibility, 0x8")
    }
}
