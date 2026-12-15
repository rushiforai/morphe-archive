package app.ghostknow.patches.appcloner

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.ghostknow.patches.shared.Constants.COMPATIBILITY_APPCLONER

/**
 * Bypass the DexProtector certificate self-check so the app survives Morphe's re-sign.
 *
 * App Cloner Premium & Add-ons is packed with DexProtector 17.0.2. During
 * `Application.attachBaseContext()` the host class runs `ProtectedMainApplication.b()V`,
 * which computes the SHA-256 of the APK's signing certificate and compares it against the
 * hard-coded AppListo certificate digest `f76b40a5…f5827d`. On a mismatch it throws
 * `RuntimeException("Certificate mismatch …")`, aborting the app before any Activity starts.
 *
 * Morphe re-signs the patched APK with its own key, so the certificate no longer matches
 * AppListo's and the app would crash on launch. Prepending `return-void` to `b()` makes the
 * entire check a no-op (the original comparison and throw become unreachable), so the app
 * starts normally under any signature.
 *
 * Note on the paid/premium state:
 *   The actual premium logic (purchase, store, billing, feature gates) lives in the
 *   encrypted `assets/assets.dat` payload and is decrypted at runtime by
 *   `libdexprotector.so`, so it is not visible in the DEX and cannot be patched
 *   statically here. This patch therefore focuses on the one statically reachable
 *   DexProtector gate (the certificate check), which is what makes the app runnable
 *   after Morphe re-signs it. The companion app's own purchases are read through Google
 *   Play Billing at runtime and are unaffected by this patch.
 */
@Suppress("unused")
val bypassSignatureCheckPatch = patch(
    name = "Bypass signature check",
    description = "Skips the DexProtector certificate self-check so the app runs after Morphe re-signs it.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APPCLONER)
    execute {
        // b()V either returns normally (cert matches) or throws (mismatch). Prepending an
        // unconditional `return-void` makes the check a no-op regardless of the signing
        // certificate; the original comparison and throw become dead code.
        CertificateCheckFingerprint.method.addInstructions(
            0,
            "return-void",
        )
    }
}