package dev.androidtv.patches.zoom.unlock

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import dev.androidtv.patches.zoom.shared.Constants

/**
 * Unlock on all devices (crash fix).
 *
 * Runs Zoom for Home TV on Android TV devices that Zoom has not certified, and keeps the re-signed
 * app alive after startup. Two independent changes are required:
 *
 * 1. DEX: The results of the two device gates in `LauncherActivity.onResume()` are forced to true.
 *    Global vendor detection, permission checks, and the rest of `onResume()` are unchanged.
 * 2. Native: `checkSignature()` in `libzLoader.so` is made to return immediately. Without this, its
 *    anti-tamper check sends `SIGKILL` to the process when the APK is signed with any key other than
 *    Zoom's.
 *
 * The patch is intentionally limited to Zoom for Home TV 6.7.0.9021 (version code 269). See
 * `docs/patches/zoom/unlock-on-all-devices.md` for the root cause analysis and verification notes.
 */
@Suppress("unused")
val unlockOnAllDevicesPatch = patch(
    name = "Unlock on all devices (crash fix)",
    description = "Runs Zoom for Home TV on any Android TV device and fixes the silent startup crash after re-signing.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        val method = LauncherOnResumeFingerprint.method
        val matches = LauncherOnResumeFingerprint.instructionMatches

        // Replace the second gate first so the index of the first move-result stays valid.
        listOf(matches[3], matches[1]).forEach { match ->
            val resultRegister = match.getInstruction<OneRegisterInstruction>().registerA
            method.replaceInstruction(match.index, "const/4 v$resultRegister, 0x1")
        }

        NativeSignatureCheck.apply()
    }
}
