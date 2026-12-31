package io.github.fitbit.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstructions
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import io.github.fitbit.patches.shared.Constants.COMPATIBILITY_HEALTH

/**
 * Removes only the local paired-device/account capability gate from Ask Coach
 * and enables the four-tab app capability so the Coach entry point is exposed.
 * Consent, physical-location safety, Premium status, and purchase flows remain
 * unchanged.
 */
@Suppress("unused")
val unlockAskCoachPatch = patch(
    name = "Ask Coach: allow trackerless chat",
    description = "Removes the paired Fitbit/Google-device capability gate from Ask Coach, enables gen_ai_four_tab_app_access, and enables the top-nav/four-tab Coach scaffold.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_HEALTH)

    execute {
        val match = AiEligibilityFingerprint.match()
        val method = match.method

        // Lvgd checks the account, country and app-access capabilities with three
        // `if-eqz v3, :cond_4` branches. :cond_4 emits Lvgb (Ineligible). Turn
        // those three branches into nops so a failed device-eligibility check
        // falls through to the existing consent/location decision instead.
        val branchIndexes = method.implementation!!.instructions.mapIndexedNotNull { index, instruction ->
            if (
                instruction.opcode == Opcode.IF_EQZ &&
                (instruction as? OneRegisterInstruction)?.registerA == 3
            ) {
                index
            } else {
                null
            }
        }
        check(branchIndexes.size == 3) {
            "Expected 3 capability branches in Lvgd, found ${branchIndexes.size}"
        }

        branchIndexes.forEach { index ->
            method.replaceInstructions(index, "nop")
        }

        // Override only the `gen_ai_four_tab_app_access` capability value at its
        // data-class constructor so consent and location capabilities keep their
        // real server values.
        val capabilityMethod = CapabilityValueFingerprint.match().method
        val returnIndex = capabilityMethod.implementation!!.instructions.indexOfLast {
            it.opcode == Opcode.RETURN_VOID
        }
        capabilityMethod.addInstructionsWithLabels(
            returnIndex,
            """
                const-string p2, "gen_ai_four_tab_app_access"
                invoke-virtual {p1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
                move-result p2
                if-eqz p2, :keep_capability_value
                const/4 p2, 0x1
                iput-boolean p2, p0, Lvlf;->b:Z
                :keep_capability_value
            """,
        )

        // The top-nav/four-tab home and Coach popup are only built when the
        // scaffold state has isTopNavBarEnabled=true and isCoachV2Enabled=false.
        // Both are passed as the p6/p7 booleans; force that exact combination.
        val scaffoldMethod = HomeScaffoldStateFingerprint.match().method
        scaffoldMethod.addInstructions(
            0,
            """
                const/4 p6, 0x1
                const/4 p7, 0x0
            """,
        )
    }
}
