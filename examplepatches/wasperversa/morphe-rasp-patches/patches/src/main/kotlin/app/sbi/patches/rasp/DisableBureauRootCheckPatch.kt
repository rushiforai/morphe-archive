// Folds the native-root-check verdict in the third-party Bureau (bureau.id) device-fingerprinting
// SDK bundled with YONO SBI to always report "not rooted", per the "fold invoke+move-result into a
// constant" chokepoint pattern (see research/FOUNDATIONS.md). See
// analysis/yono-sbi/notes/target-hunt.md (Target 1) for the full smali evidence and uniqueness
// rationale behind BureauCheckForRootNativeInvokeFingerprint.
//
// Deliberately scoped to only the native JNI check (`checkForRootNative()Z`), not the full
// `VerifyRoot.isRooted()Z` OR-aggregate, which also bundles plain-Java/filesystem RootBeer-style
// checks that are out of scope for this patch.

package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.sbi.patches.shared.BureauCheckForRootNativeInvokeFingerprint
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableBureauRootCheckPatch = patch(
    name = "Disable Bureau SDK native root check",
    description = "Fixes a false-positive root-detection block in YONO SBI caused by the bundled " +
            "Bureau device-fingerprinting SDK's native root check, so the app can be used " +
            "normally on a rooted device.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        // Fold the result of VerifyRootNative.checkForRoot(...) to always-false, right after the
        // move-result that reads it, instead of hardcoding the register the compiler happened to
        // allocate (p0 in the pinned 2.30.01 build).
        val moveResult = BureauCheckForRootNativeInvokeFingerprint.instructionMatches[1]
        val register = moveResult.getInstruction<OneRegisterInstruction>().registerA

        BureauCheckForRootNativeInvokeFingerprint.method.addInstructions(
            moveResult.index + 1,
            "const/4 v$register, 0x0"
        )
    }
}
