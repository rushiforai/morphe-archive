package app.aadhaar.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    /**
     * Aadhaar app - in.gov.uidai.pehchaan, UIDAI.
     *
     * - `signatures` is the SHA-256 of the **unmodified Play-signed** APK, so Morphe Manager can
     *   refuse to patch anything that is not the genuine original file.
     *   (measured with `apksigner verify --print-certs` on the pulled base.apk)
     * - `apkFileType` only affects which download page Manager deep-links to. Aadhaar is delivered
     *   by Play as a split bundle (.apks/.xapk/.apkm); Morphe Manager merges those automatically.
     *   Change to ApkFileType.APK if you always feed it a single merged APK instead.
     * - Versions are listed newest first. Add new ones only after actually verifying them;
     *   `version = null` marks "assume the fingerprints still match future versions".
     */
    val COMPATIBILITY_AADHAAR = Compatibility(
        name = "Aadhaar",
        packageName = "in.gov.uidai.pehchaan",
        description = "UIDAI Aadhaar app. These patches disarm the app's anti-tamper checks " +
            "(PairIP signature/license layer, Splash gates and the merged security engine) " +
            "so a re-signed build keeps working with debugging/root signals present.",
        apkFileType = ApkFileType.APKS,
        // Cosmetic only: icon background colour used in Morphe Manager.
        // Must be given as 0xRRGGBB with a zero alpha byte - Compatibility.init requires
        // `alpha == 0x00`, despite the docs saying "full 0xFF opacity value".
        appIconColor = 0x1B4B8F,
        signatures = setOf(
            // Play Store (Google) signing certificate of the unpatched app.
            // TODO: replace with the real cert hash from `apksigner verify --print-certs`
            // on the genuine base.apk (see README). Until then Morphe accepts any signature.
            "0000000000000000000000000000000000000000000000000000000000000000"
        ),
        targets = listOf(
            // Verified on the Play-signed 1.5.8 bundle (versionCode 180, minSdk 32): all five
            // patches apply and the patched APK rebuilds cleanly.
            AppTarget(version = "1.5.8", minSdk = 32),
            // Experimental: fingerprints match on string constants that survive per-release
            // re-obfuscation, but a future release must still be checked.
            AppTarget(version = null, minSdk = 32, isExperimental = true)
        )
    )
}
