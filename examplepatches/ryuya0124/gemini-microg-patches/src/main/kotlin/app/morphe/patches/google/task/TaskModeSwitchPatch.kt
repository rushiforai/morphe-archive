package app.morphe.patches.google.task

import app.morphe.patcher.extensions.InstructionExtensions.instructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.google.common.HookId
import app.morphe.patches.google.common.VersionHookRegistry
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction20t
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OffsetInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.WideLiteralInstruction

val taskModeSwitchPatch = bytecodePatch(
    name = "Show Chat / Task switch",
    description = "Lets Gemini render the native Chat / Task switch when Task mode is available for the account.",
    default = false
) {
    compatibleWith(*VersionHookRegistry.compatibility("com.google.android.googlequicksearchbox", hook = HookId.GEMINI_TASK_SWITCH))
    execute {
        val spec = VersionHookRegistry.target(HookId.GEMINI_TASK_SWITCH, packageMetadata)
        val owner = mutableClassDefBy(classDefBy(requireNotNull(spec.className)))
        val method = owner.methods.single { spec.matches(it) }
        val instructions = method.instructions.toList()
        val field = "${spec.value("controller")}->${spec.fieldName}:Z"

        val branch = instructions.indices.single { index ->
            index >= 8 && index + 1 < instructions.size &&
                instructions[index].opcode == Opcode.IF_NEZ &&
                instructions[index - 1].opcode == Opcode.IGET_BOOLEAN &&
                (instructions[index - 1] as ReferenceInstruction).reference.toString() == field
        }
        val flag = instructions[branch - 1] as TwoRegisterInstruction
        val condition = instructions[branch] as OneRegisterInstruction
        check(condition.registerA == flag.registerA)
        val offsets = instructions.runningFold(0) { address, instruction -> address + instruction.codeUnits }.dropLast(1)
        val destination = offsets.indexOf(offsets[branch] + (instructions[branch] as OffsetInstruction).codeOffset)
        check(destination > branch + 2)
        if (spec.values["layout"] == "legacy") {
            verifyLegacySwitchLayout(instructions, offsets, branch, destination)
        } else {
            verifySwitchLayout(instructions, branch, destination)
        }

        method.replaceInstruction(
            branch,
            BuilderInstruction20t(Opcode.GOTO_16, method.implementation!!.newLabelForIndex(destination))
        )
        VersionHookRegistry.logHook(HookId.GEMINI_TASK_SWITCH, "ui", "native switch rendering enabled")
    }
}

private const val SET_VISIBILITY = "Landroid/view/View;->setVisibility(I)V"
private const val GET_LAYOUT_PARAMS =
    "Landroidx/compose/ui/platform/ComposeView;->getLayoutParams()Landroid/view/ViewGroup\$LayoutParams;"

private fun verifySwitchLayout(instructions: List<Instruction>, branch: Int, destination: Int) {
    val viewNullCheck = instructions[branch - 2]
    check(viewNullCheck.opcode == Opcode.IF_EQZ)
    val hideView = instructions[branch + 1]
    check((hideView as ReferenceInstruction).reference.toString() == SET_VISIBILITY)
    val hideArgs = hideView as FiveRegisterInstruction
    check(hideArgs.registerC == (viewNullCheck as OneRegisterInstruction).registerA)
    check(instructions.subList(branch - 8, branch - 2).any {
        it is WideLiteralInstruction && it is OneRegisterInstruction &&
            it.wideLiteral == 8L && it.registerA == hideArgs.registerD
    }) { "The switch's hidden-state branch changed" }

    val render = instructions[destination]
    check((render as ReferenceInstruction).reference.toString() == GET_LAYOUT_PARAMS)
    check((render as FiveRegisterInstruction).registerC == hideArgs.registerC)
}

private fun verifyLegacySwitchLayout(
    instructions: List<Instruction>,
    offsets: List<Int>,
    branch: Int,
    destination: Int
) {
    // The early renderer jumps over the null path and reads the hide value from a saved register.
    val nullCheck = branch - 5
    check(instructions[nullCheck].opcode == Opcode.IF_NEZ)
    check(offsets[nullCheck] + (instructions[nullCheck] as OffsetInstruction).codeOffset == offsets[branch - 1])
    val viewRegister = (instructions[nullCheck] as OneRegisterInstruction).registerA
    val loadHideValue = instructions[branch + 1]
    check(loadHideValue.opcode == Opcode.MOVE_FROM16)
    val hideValue = loadHideValue as TwoRegisterInstruction
    val hideView = instructions[branch + 2]
    check((hideView as ReferenceInstruction).reference.toString() == SET_VISIBILITY)
    val hideArgs = hideView as FiveRegisterInstruction
    check(hideArgs.registerC == viewRegister && hideArgs.registerD == hideValue.registerA)
    val literal = instructions.take(branch).lastOrNull {
        it is WideLiteralInstruction && it is OneRegisterInstruction && it.registerA == hideValue.registerB
    }
    check((literal as? WideLiteralInstruction)?.wideLiteral == 8L)

    val strategy = instructions[destination]
    check(strategy.opcode == Opcode.SGET_OBJECT && destination + 1 < instructions.size)
    val renderCall = instructions[destination + 1]
    check(renderCall.opcode == Opcode.INVOKE_VIRTUAL)
    val renderArgs = renderCall as FiveRegisterInstruction
    check(renderArgs.registerC == viewRegister && renderArgs.registerD == (strategy as OneRegisterInstruction).registerA)
}
