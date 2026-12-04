// Folds the WindowManager.LayoutParams.FLAG_SECURE literal (0x2000) feeding Window.addFlags(I)
// to 0x0 at both chokepoints of the app's bundled (decoy-named) implementation of the
// open-source Flutter `no_screenshot` plugin, so addFlags(0) becomes a no-op and the window
// never actually receives FLAG_SECURE. This is a "fold the config literal" change (rewrite one
// instruction's operand before the call), not the "fold invoke+move-result" pattern used
// elsewhere in this package, since there is no verdict/boolean to neutralize here - see
// analysis/yono-sbi/notes/target-hunt.md (Target Hunt 4, Check 2 / Targets 2a+2b) for the full
// smali evidence and uniqueness rationale.
//
// Both targets must be patched together for a complete fix: Target 2a is the direct
// screenshotOff() handler, and Target 2b is a separate ActivityLifecycleCallbacks hook that
// reapplies FLAG_SECURE on every onActivityResumed - patching only one leaves the other able to
// re-impose the block (e.g. on the very next screen navigation after calling screenshotOff()).
//
// Deliberately does NOT touch NPCI's own, separately-scoped FLAG_SECURE call in its PIN-entry
// GetCredential.onCreate - that is flagged in the target-hunt doc as a legitimate
// NPCI-mandated secure-screen precondition, out of scope for this patch.

package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI
import app.sbi.patches.shared.NoScreenshotEnableFlagSecureFingerprint
import app.sbi.patches.shared.NoScreenshotReapplyFlagSecureFingerprint
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

@Suppress("unused")
val disableScreenshotBlockPatch = patch(
    name = "Disable screenshot-blocking (FLAG_SECURE)",
    description = "Fixes a false-positive screenshot/screen-recording block in YONO SBI caused " +
            "by the bundled Flutter no_screenshot plugin applying FLAG_SECURE app-wide, so " +
            "screenshots work normally outside of NPCI's own mandated PIN-entry screen.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        // Target 2a: MediaBrowserCompatMediaItem()Z (screenshotOff() handler), single
        // const/16 v1, 0x2000 feeding addFlags(I).
        val enableMatch = NoScreenshotEnableFlagSecureFingerprint.instructionMatches[1]
        val enableRegister = enableMatch.getInstruction<OneRegisterInstruction>().registerA
        NoScreenshotEnableFlagSecureFingerprint.method.replaceInstruction(
            enableMatch.index,
            "const/16 v$enableRegister, 0x0"
        )

        // Target 2b: onActivityResumed(Activity)V, single const/16 v1, 0x2000 reused by all
        // three addFlags(I) call sites further down the method.
        val reapplyMatch = NoScreenshotReapplyFlagSecureFingerprint.instructionMatches[1]
        val reapplyRegister = reapplyMatch.getInstruction<OneRegisterInstruction>().registerA
        NoScreenshotReapplyFlagSecureFingerprint.method.replaceInstruction(
            reapplyMatch.index,
            "const/16 v$reapplyRegister, 0x0"
        )
    }
}
