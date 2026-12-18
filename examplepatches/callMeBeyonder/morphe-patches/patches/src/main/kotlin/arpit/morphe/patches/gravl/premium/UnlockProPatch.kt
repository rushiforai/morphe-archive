package arpit.morphe.patches.gravl.premium

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import arpit.morphe.patches.gravl.shared.Constants.COMPATIBILITY_GRAVL
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Unlocks Gravl Pro.
 *
 * Gravl gates Pro on the RevenueCat entitlement `"Pro"` (and a separate
 * `"macros-pro"` entitlement) and mirrors the result into two booleans:
 * a paywall `StateFlow<Boolean>` read by the UI gates, and the
 * SharedPreferences flag `gravl.native.paywall.subscribed` read on cold start.
 *
 * The patch forces every one of those sources to `true`:
 * 1. Subscription refresh (`ne7.a`) reports both entitlements as active, so the
 *    flows, SharedPreferences flag and returned boolean are all true.
 * 2. The Pro gate reader (`ne7.d`) always returns true.
 * 3. The startup SharedPreferences read in `GravlApp.onCreate` returns true, so
 *    the app starts in Pro state before the first RevenueCat refresh.
 *
 * Server-side entitlements, Play Billing and the RevenueCat paywall screens are
 * untouched.
 */
@Suppress("unused")
val gravlUnlockProPatch = bytecodePatch(
    name = "Unlock Gravl Pro",
    description = "Unlocks Gravl Pro (including the macros-pro entitlement) by forcing the " +
        "RevenueCat entitlement checks, the paywall state flows and the cached " +
        "paywall flag to true.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_GRAVL)

    execute {
        // 1. Subscription refresh: force both containsKey results to true.
        val refreshMethod = SubscriptionStateRefreshFingerprint.method
        val matches = SubscriptionStateRefreshFingerprint.instructionMatches

        // instructionMatches[1] = first Map.containsKey("Pro") call
        // instructionMatches[3] = second Map.containsKey("macros-pro") call
        val firstResultIndex = matches[1].index + 1
        val secondResultIndex = matches[3].index + 1

        check(refreshMethod.getInstruction<OneRegisterInstruction>(firstResultIndex).opcode == Opcode.MOVE_RESULT) {
            "Expected move-result after Pro containsKey call (version-pinned 1.55.6 patch)."
        }
        check(refreshMethod.getInstruction<OneRegisterInstruction>(secondResultIndex).opcode == Opcode.MOVE_RESULT) {
            "Expected move-result after macros-pro containsKey call (version-pinned 1.55.6 patch)."
        }

        val secondReg = refreshMethod.getInstruction<OneRegisterInstruction>(secondResultIndex).registerA
        val firstReg = refreshMethod.getInstruction<OneRegisterInstruction>(firstResultIndex).registerA

        // Insert later index first so earlier indices stay valid.
        refreshMethod.addInstructions(secondResultIndex + 1, "const/4 v$secondReg, 0x1")
        refreshMethod.addInstructions(firstResultIndex + 1, "const/4 v$firstReg, 0x1")

        // 2. Pro gate reader always returns true.
        ProGateFingerprint.method.returnEarly(true)

        // 3. Startup SharedPreferences read always reports subscribed.
        val onCreateMethod = StartupPaywallFlagFingerprint.method
        val prefMatches = StartupPaywallFlagFingerprint.instructionMatches
        val moveResultIndex = prefMatches[2].index
        val prefReg = onCreateMethod.getInstruction<OneRegisterInstruction>(moveResultIndex).registerA
        onCreateMethod.addInstructions(moveResultIndex + 1, "const/4 v$prefReg, 0x1")
    }
}
