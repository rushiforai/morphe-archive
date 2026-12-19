package app.tweakbox.patches.reddit.blocked

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.NarrowLiteralInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BLOCKED = "Lapp/tweakbox/extension/reddit/BlockedProfiles;"
private const val SLOT = "Lkotlin/jvm/functions/Function2;"

private object BlockedResources

@Suppress("unused")
val blockedProfilePatch = patch(
    name = "Open blocked profiles directly",
    description = "Adds a checkbox and a setting to open profiles you blocked without Reddit's warning screen.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)

    execute {
        checkNotNull(BlockedResources::class.java.getResourceAsStream("/reddit/blocked/values/strings.xml")).use { source ->
            readXml(source).use { strings ->
                resourceXml("res/values/strings.xml").use { destination ->
                    strings.elements("string").forEach { destination.root.appendCopy(it) }
                }
            }
        }
        hookDecision()
        hookCheckbox()
    }
}

/** Pass Reddit's decision, and whether the viewer already continued, through the extension. */
private fun hookDecision() {
    val method = BlockedInterstitialFlowFingerprint.match().method
    val instructions = method.implementation!!.instructions.toList()
    val continued = instructions.first {
        it.opcode == Opcode.IGET_BOOLEAN && ((it as ReferenceInstruction).reference as FieldReference).let { field ->
            field.definingClass == INTERSTITIAL_FLOW && field.type == "Z"
        }
    } as TwoRegisterInstruction
    val box = instructions.indexOfFirst {
        it.opcode == Opcode.INVOKE_STATIC && ((it as ReferenceInstruction).reference as MethodReference).let { call ->
            call.definingClass == "Ljava/lang/Boolean;" && call.name == "valueOf"
        }
    }
    check(box >= 0) { "Missing Boolean.valueOf in $method" }
    val show = (instructions[box] as FiveRegisterInstruction).registerC
    check(continued.registerA < 16 && show < 16) { "Unexpected high registers in $method" }
    // Reddit's "blocked" path jumps straight to this instruction, so take it over and put Reddit's call after.
    val reddit = (instructions[box] as ReferenceInstruction).reference as MethodReference
    method.replaceInstruction(box, "invoke-static {v${continued.registerA}, v$show}, $BLOCKED->showsScreen(ZZ)Z")
    method.addInstructions(
        box + 1,
        """
            move-result v$show
            invoke-static {v$show}, $reddit
        """,
    )
}

/** Wrap the screen's button slot, the last content slot after the three keyed lambdas, with the checkbox. */
private fun hookCheckbox() {
    val method = BlockedInterstitialFingerprint.match().method
    val instructions = method.implementation!!.instructions.toList()
    val key = instructions.indexOfFirst { (it as? NarrowLiteralInstruction)?.narrowLiteral == 0x1504f5e2 }
    val container = (key until instructions.size).first { index ->
        val instruction = instructions[index]
        instruction.opcode == Opcode.INVOKE_STATIC_RANGE &&
            ((instruction as ReferenceInstruction).reference as MethodReference).parameterTypes.count { it == SLOT } == 4
    }
    val call = instructions[container]
    check(call is RegisterRangeInstruction && call is ReferenceInstruction)
    val slots = (call.reference as MethodReference).parameterTypes
    // Registers before the first slot, then the fourth slot.
    val buttons = call.startRegister + slots.indexOfFirst { it == SLOT } + 3
    // Take over the container call too, so a branch to it cannot skip the wrapping.
    val reddit = call.reference as MethodReference
    val range = "v${call.startRegister} .. v${call.startRegister + call.registerCount - 1}"
    method.replaceInstruction(container, "invoke-static/range {v$buttons .. v$buttons}, $BLOCKED->buttons($SLOT)$SLOT")
    method.addInstructions(
        container + 1,
        """
            move-result-object v$buttons
            invoke-static/range {$range}, $reddit
        """,
    )
}
