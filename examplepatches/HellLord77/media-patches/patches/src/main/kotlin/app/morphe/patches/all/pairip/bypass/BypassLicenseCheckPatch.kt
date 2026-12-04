package app.morphe.patches.all.pairip.bypass

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.matchSingle
import app.morphe.patcher.util.returnEarly
import app.morphe.patches.shared.morphe.com.pairip.licensecheck.LicenseClient

val bypassLicenseCheckPatch =
    patch(
        name = "Bypass PairIP license check",
        description = "Bypasses Play Integrity API (pairip) client-side license check.",
        default = false,
    ) {
        execute {
            LicenseClient.CheckLicenseFingerprint
                .matchSingle()
                .method
                .returnEarly()
        }
    }
