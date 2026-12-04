// Folds both native Settings$Global.getInt verdicts the app's bundled (decoy-named)
// GoogleApiAvailabilityLight Flutter plugin reports to Dart as "developer options enabled"/
// "USB debugging enabled" to always report false, per the "fold invoke+move-result into a
// constant" chokepoint pattern (see research/FOUNDATIONS.md). See
// analysis/yono-sbi/notes/target-hunt.md (Target Hunt 4, Check 1 / Targets 1a+1b) for the full
// smali evidence, the confirmed decoy-class identity (collides with the real GMS
// GoogleApiAvailabilityLight class name but is unrelated app-bundled plugin code), and the
// Dart-boundary limitation (the actual blocking dialog is Flutter/Dart AOT code not traced here;
// folding both native booleans to false is the correct, smallest-possible fix since Dart has no
// other local signal to act on for either MethodChannel call).
//
// Both targets are the same logical check ("is developer mode/USB debugging enabled") dispatched
// from two different Dart MethodChannel calls on the same native class, so they are folded
// together as one patch per this repo's "one app, one check, one patch" rule.

package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sbi.patches.shared.DevModeIsDeveloperModeEnabledFingerprint
import app.sbi.patches.shared.DevModeIsUsbDebuggingEnabledFingerprint
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableDevModeAdbDetectionPatch = patch(
    name = "Disable developer-mode/USB-debugging detection",
    description = "Fixes a false-positive block in YONO SBI caused by the bundled Flutter " +
            "plugin's developer-options and USB-debugging detection, so the app can be used " +
            "normally with Developer Options or ADB enabled.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        // isDeveloperModeEnabled: two getInt+move-result sites (one per DexGuard
        // opaque-predicate branch) must both be folded to 0 ("not enabled") for a
        // self-consistent result regardless of which branch the junk predicate takes.
        val devModeMatches = DevModeIsDeveloperModeEnabledFingerprint.instructionMatches
        // Modify highest index first so earlier indexes stay valid.
        for (filterIndex in intArrayOf(4, 2)) {
            val moveResult = devModeMatches[filterIndex]
            val register = moveResult.getInstruction<OneRegisterInstruction>().registerA
            DevModeIsDeveloperModeEnabledFingerprint.method.addInstructions(
                moveResult.index + 1,
                "const/4 v$register, 0x0"
            )
        }

        // isUSBDebuggingEnabled: single getInt+move-result site.
        val adbMoveResult = DevModeIsUsbDebuggingEnabledFingerprint.instructionMatches[2]
        val adbRegister = adbMoveResult.getInstruction<OneRegisterInstruction>().registerA
        DevModeIsUsbDebuggingEnabledFingerprint.method.addInstructions(
            adbMoveResult.index + 1,
            "const/4 v$adbRegister, 0x0"
        )
    }
}
