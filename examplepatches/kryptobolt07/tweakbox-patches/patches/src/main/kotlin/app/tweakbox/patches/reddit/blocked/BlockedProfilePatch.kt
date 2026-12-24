package app.tweakbox.patches.reddit.blocked

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.readXml
import app.morphe.patcher.patch.resourceXml
import app.tweakbox.patches.reddit.settings.tweakboxSettingsPatch
import app.tweakbox.patches.shared.Constants.COMPATIBILITY_REDDIT
import app.tweakbox.patches.shared.body
import app.tweakbox.patches.shared.executeNamed
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.instruction.TwoRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val BLOCKED = "Lapp/tweakbox/extension/reddit/BlockedProfiles;"
private const val SLOT = "Lkotlin/jvm/functions/Function2;"

/** Position of the button slot among the container's four content slots: it is the last one. */
private const val BUTTON_SLOT = 3

/** Registers the parameters before [index] take in a static call: wide types (long, double) take two. */
private fun registerOffset(parameters: List<CharSequence>, index: Int) =
    parameters.take(index).sumOf { if (it == "J" || it == "D") 2 else 1 }

private object BlockedResources

@Suppress("unused")
val blockedProfilePatch = patch(
    name = "Open blocked profiles directly",
    description = "Lets you open profiles you blocked directly without Reddit's warning screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_REDDIT)
    extendWith("extensions/reddit.mpe")
    dependsOn(tweakboxSettingsPatch)

    executeNamed("Open blocked profiles directly") {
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
    val instructions = method.body.instructions.toList()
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
    val match = BlockedInterstitialFingerprint.match()
    val method = match.method
    val instructions = method.body.instructions.toList()
    val container = match.instructionMatches[0].index
    val call = instructions[container]
    check(call is RegisterRangeInstruction && call is ReferenceInstruction)
    val slots = (call.reference as MethodReference).parameterTypes
    check(slots.count { it == SLOT } == BUTTON_SLOT + 1) { "Blocked screen container no longer has four content slots" }
    val buttons = call.startRegister + registerOffset(slots, slots.indexOfLast { it == SLOT })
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
