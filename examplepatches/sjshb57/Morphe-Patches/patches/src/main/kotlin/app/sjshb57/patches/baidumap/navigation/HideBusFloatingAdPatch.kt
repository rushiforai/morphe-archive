package app.sjshb57.patches.baidumap.navigation

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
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
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

@Suppress("unused")
val hideBusFloatingAdPatch = patch(
    name = "Hide Bus Floating Ad",
    description = "Hides the floating carbon energy and promotional entries on bus route detail maps.",
    default = true
) {
    compatibleWith(AppCompatibilities.BAIDU_MAP)
    category("Navigation")

    execute {
        val owner = "Lcom/baidu/baidumaps/route/bus/widget/maplayout/BusSolutionMapLayout;"
        val ball = "Lcom/baidu/walknavi/widget/CarbonBallView;"
        val entry = "Lcom/baidu/baidumaps/route/footbike/widget/PubtravBannerFloatingEntryView;"
        val from = "Lcom/baidu/baidumaps/route/footbike/widget/PubtravBannerFloatingEntryView\$From;"
        val visibilityCall = "Landroid/view/View;->setVisibility(I)V"
        val methods = classDefBy(owner).methods
        val targets = listOf(
            "showCarbonEnergy" to "$ball->setVisibility(I)V",
            "showCarbonEntry" to visibilityCall
        )

        for ((name, reference) in targets) {
            val method = methods.single {
                it.name == name && it.returnType == "V" && it.parameterTypes.isEmpty()
            }.getMutableMethod()
            val index = method.referenceIndex(Opcode.INVOKE_VIRTUAL, reference)
            val instructions = checkNotNull(method.implementation).instructions
            val (receiver, visibility) = instructions[index].registersUsed
            val literal = instructions[index - 1]
            val branch = instructions[index - 3] as? BuilderOffsetInstruction
            check(literal.opcode == Opcode.CONST_4 &&
                (literal as NarrowLiteralInstruction).narrowLiteral == 0 &&
                literal.registersUsed == listOf(visibility) && receiver != visibility &&
                branch?.opcode == Opcode.IF_NEZ && branch.registersUsed == listOf(receiver) &&
                branch.target.location.index == index - 1 &&
                instructions[index - 2].opcode == Opcode.GOTO &&
                instructions[index + 1].opcode == Opcode.RETURN_VOID) {
                "Unexpected bus floating entry visibility flow: $name"
            }

            method.replaceInstruction(index - 1, "const/16 v$visibility, 0x8")

            if (name == "showCarbonEntry") {
                val initIndex = method.referenceIndex(Opcode.INVOKE_VIRTUAL, "$entry->init($from)V")
                val (initReceiver, sourceRegister) = instructions[initIndex].registersUsed
                val source = instructions[initIndex - 1]
                val guard = instructions[initIndex - 2] as? BuilderOffsetInstruction
                val next = instructions[initIndex + 1]
                check(source.opcode == Opcode.SGET_OBJECT &&
                    source.getReference<FieldReference>()?.toString() == "$from->BUS:$from" &&
                    source.registersUsed == listOf(sourceRegister) && initReceiver != sourceRegister &&
                    guard?.opcode == Opcode.IF_EQZ && guard.registersUsed == listOf(initReceiver) &&
                    guard.target.location.index == initIndex + 1 &&
                    next.opcode == Opcode.IGET_OBJECT &&
                    next.getReference<FieldReference>()?.toString() == "$owner->mFloatingEntryView:$entry" &&
                    !instructions.hasBranchTargetIn(initIndex..initIndex)) {
                    "Unexpected bus promotional entry initialization"
                }

                method.replaceInstruction(initIndex, "invoke-virtual {v$initReceiver, v$sourceRegister}, $visibilityCall")
                method.replaceInstruction(initIndex - 1, "const/16 v$sourceRegister, 0x8")
            }
        }
    }
}
