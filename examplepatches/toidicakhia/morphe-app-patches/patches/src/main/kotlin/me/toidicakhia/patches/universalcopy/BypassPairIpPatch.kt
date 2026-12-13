package me.toidicakhia.patches.universalcopy

import me.toidicakhia.patches.shared.Constants.UNIVERSAL_COPY_APKM_COMPATIBILITY
import me.toidicakhia.patches.shared.Constants.UNIVERSAL_COPY_COMPATIBILITY
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.matchSingle

@Suppress("unused")
val bypassPairIpPatch = bytecodePatch(
    name = "Bypass PairIP",
    description = "Bypasses the PairIP license check so the repacked app starts without its signature and installer checks.",
    default = true
) {
    compatibleWith(UNIVERSAL_COPY_COMPATIBILITY, UNIVERSAL_COPY_APKM_COMPATIBILITY)

    execute {
        // ── PairIP: repacked APKs are not recognized as Play installs ─────────
        // The manifest Application and LicenseContentProvider both start the
        // check, so both entry points must be disabled.
        PairIpCheckLicenseFingerprint.matchSingle().method.addInstructions(0, "return-void")
        PairIpInitializeLicenseCheckFingerprint.matchSingle().method.addInstructions(0, "return-void")
    }
}
