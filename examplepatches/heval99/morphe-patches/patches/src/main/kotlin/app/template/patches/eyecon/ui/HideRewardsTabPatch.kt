package app.template.patches.eyecon.ui

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.COMPATIBILITY_EYECON
import app.template.patches.shared.addInstructionChecked
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

private const val REWARDS_TAB_KEY = "rewards_tab_enabled"

@Suppress("unused")
val hideRewardsTabPatch = bytecodePatch(
    name = "Hide Rewards tab",
    description = "Hides the Rewards tab in the bottom bar. The Spam tab then shows again, unless you hide it too.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_EYECON)

    execute {
        // EIB_rewards is GONE in the layout; MainActivity's keypad-position method shows it when the remote
        // "rewards_tab_enabled" flag is on (and then hides the Spam button and moves the keypad above the bar),
        // so a layout change would not stick. The flag reads false right after its lookup: the bar the app
        // builds when the server has Rewards off (Spam back in its slot, no gap).
        val method = RewardsTabFingerprint.method
        val insns = method.implementation?.instructions?.toList()
            ?: throw PatchException("Hide Rewards tab: ${method.name} has no implementation")
        val at = insns.indexOfFirst { ((it as? ReferenceInstruction)?.reference as? StringReference)?.string == REWARDS_TAB_KEY }
        if (at < 0) throw PatchException("Hide Rewards tab: ${method.name} lost \"$REWARDS_TAB_KEY\"")
        val call = insns.getOrNull(at + 1)
        val callRef = (call as? ReferenceInstruction)?.reference as? MethodReference
        val result = insns.getOrNull(at + 2)
        if (call?.opcode != Opcode.INVOKE_STATIC || callRef?.returnType != "Z" ||
            callRef?.parameterTypes?.map(CharSequence::toString) != listOf("Ljava/lang/String;") ||
            result?.opcode != Opcode.MOVE_RESULT
        ) {
            throw PatchException("Hide Rewards tab: \"$REWARDS_TAB_KEY\" is not read through a static (String)Z call in ${method.name}")
        }
        if (insns[at + 2].location.labels.isNotEmpty() || insns.getOrNull(at + 3)?.location?.labels?.isNotEmpty() == true) {
            throw PatchException("Hide Rewards tab: branch target next to the \"$REWARDS_TAB_KEY\" read")
        }
        val register = (result as OneRegisterInstruction).registerA
        method.addInstructionChecked(at + 3, "const/${if (register < 16) "4" else "16"} v$register, 0x0")
    }
}
