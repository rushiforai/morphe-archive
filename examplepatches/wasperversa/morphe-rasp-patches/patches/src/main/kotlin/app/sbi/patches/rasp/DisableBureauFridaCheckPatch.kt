// Folds the native Frida/hooking-detection verdict in the third-party Bureau (bureau.id)
// device-fingerprinting SDK bundled with YONO SBI to always report "not hooked", per the
// "fold invoke+move-result into a constant" chokepoint pattern (see research/FOUNDATIONS.md). See
// analysis/yono-sbi/notes/target-hunt.md (Target 2) for the full smali evidence, the confirmed
// decoy-class collision this fingerprint avoids, and why `run()Z` (not the private
// `isFridaPresentInMaps()Z` it calls) is the chosen chokepoint.
//
// Independently triggerable from the root check (a hooked-but-not-rooted device), so this is a
// separate patch rather than folded into DisableBureauRootCheckPatch, per this repo's
// "one app, one check, one patch" rule.

package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sbi.patches.shared.BureauHookingDetectionProviderRunFingerprint
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableBureauFridaCheckPatch = patch(
    name = "Disable Bureau SDK native Frida check",
    description = "Fixes a false-positive Frida/hooking-detection block in YONO SBI caused by the " +
            "bundled Bureau device-fingerprinting SDK's native hooking check, so the app can be " +
            "used normally with instrumentation/debugging tools attached.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        // Fold the result of isFridaPresentInMaps() (itself backed by NDKMappers.checkFrida())
        // to always-false, right after the move-result that reads it in the public run() chokepoint.
        val moveResult = BureauHookingDetectionProviderRunFingerprint.instructionMatches[1]
        val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

        BureauHookingDetectionProviderRunFingerprint.method.addInstructions(
            moveResult.index + 1,
            "const/4 v$register, 0x0"
        )
    }
}
