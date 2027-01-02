package me.toidicakhia.patches.wifimap

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import me.toidicakhia.patches.shared.Constants.WIFIMAP_COMPATIBILITY

@Suppress("unused")
val wiFiMapSignatureCheckPatch = bytecodePatch(
    name = "Bypass signature check",
    description = "Skips the Java signing-certificate check in the DexProtector application stub.",
    default = true
) {
    compatibleWith(WIFIMAP_COMPATIBILITY)

    execute {
        // The DexProtector-generated Application stub hashes the signing
        // certificate in attachBaseContext() and throws on mismatch, which is
        // always the case for a repacked APK.
        CertificateCheckFingerprint.match().method.returnEarly()
    }
}
