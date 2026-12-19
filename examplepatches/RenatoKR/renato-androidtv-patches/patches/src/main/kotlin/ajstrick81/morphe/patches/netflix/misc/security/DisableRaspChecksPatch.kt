package ajstrick81.morphe.patches.netflix.misc.security

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import ajstrick81.morphe.patches.netflix.shared.Constants

// ─────────────────────────────────────────────────────────────────────────────
// Disable Netflix's RASP (Runtime Application Self-Protection) checks (OPT-IN).
//
// Netflix spawns a daemon thread named "RaspChecks" that runs root / emulator /
// virtual-environment probes (native code) and reports verdicts as "raspThreats"
// telemetry. On real TV hardware the probes run fine, so stock patches never
// needed to touch RASP. Under ARM binary translation (Android emulator on x86
// hosts) the probes fault deterministically — SIGSEGV inside libndk_translation
// ~1s after launch, verified on both API30 google_apis x86_64 and API34
// android-tv x86 emulator images — killing the app before any recon can happen.
//
// This patch neutralizes the RASP thread starter (see
// RaspChecksStarterFingerprint) so the probes never run. TWO consequences to
// weigh before enabling on a real device: (1) no raspThreats telemetry is
// reported (the collector then sees an empty threat list), and (2) it removes
// a layer of client-side tamper signaling. It is therefore default-OFF and
// intended primarily for emulator recon builds; enable it on hardware only
// with that telemetry trade-off in mind.
// ─────────────────────────────────────────────────────────────────────────────
@Suppress("unused")
val disableRaspChecksPatch = bytecodePatch(
    name = "Disable Netflix RASP Checks",
    description = "Neutralizes Netflix's RASP thread starter (root/emulator/virtual-environment " +
        "probes + raspThreats telemetry). Opt-in: required for emulator recon under ARM translation, " +
        "where the native RASP probes crash the app; on real hardware it suppresses RASP telemetry.",
    default = false,
) {
    compatibleWith(Constants.COMPATIBILITY)

    execute {
        // String anchor resolves where the thread name is plaintext (13.2.5,
        // verified); structural fallback covers other starter shapes. Both are
        // soft (methodOrNull): on builds where neither anchor lands (e.g.
        // 13.2.2, whose starter shape differs and whose strings are encrypted)
        // this opt-in patch simply no-ops instead of aborting the patch run —
        // on real hardware RASP runs fine there; the crash this patch prevents
        // is specific to ARM-translated emulators.
        val starter = RaspChecksStarterFingerprint.methodOrNull
            ?: RaspChecksStarterStructuralFingerprint.methodOrNull
        starter?.addInstructions(0, "return-void")
    }
}
