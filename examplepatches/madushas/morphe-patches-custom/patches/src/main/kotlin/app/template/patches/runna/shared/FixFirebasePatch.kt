package app.template.patches.runna.shared

import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.runna.shared.Constants.COMPATIBILITY_RUNNA
import app.template.patches.shared.firebase.spoofFirebaseCertHashPatch

/**
 * Turns the shared "Fix Firebase after re-signing" patch on for Runna.
 *
 * Morphe re-signs the app, so the SHA-1 that Firebase Installations sends in the
 * `X-Android-Cert` header no longer matches the SHA-1 registered for Runna's
 * Firebase API key — the Installations API answers 403, the FID never registers
 * and FCM push (via `react-native-firebase` messaging) never gets a token.
 * Verified on 8.63.0 (emulator, Android 14): `FirebaseInstallations` failed with
 * 403 for every registration attempt.
 *
 * The dependency overwrites the hash with the original app certificate's SHA-1,
 * read automatically from the input .apks signing block. Runna 9.0.0 ships the
 * Installations SDK R8-minified (`FirebaseInstallationServiceClient` → `Re/c`),
 * which the shared patch's behaviour fingerprints handle.
 *
 * If the input APK was already re-signed (e.g. patching a patched build), the
 * automatic extraction cannot see the original cert: point `originalApkPath` at
 * the untouched APK or fill `manualCertSha1` on the "Provide Original app
 * certificate" patch, otherwise the bundle fails loudly at patch time.
 */
@Suppress("unused")
val fixRunnaFirebasePatch = bytecodePatch(
    name = "Fix Firebase (push after re-signing)",
    description = "Makes Firebase Installations (and therefore FCM push registration) " +
        "work again by sending the original app certificate hash to Firebase instead " +
        "of the re-signing certificate. Fixes the 403 on FirebaseInstallations " +
        "registration.",
    default = true,
) {
    category("Misc")
    compatibleWith(COMPATIBILITY_RUNNA)

    dependsOn(spoofFirebaseCertHashPatch)

    execute {
        // All work happens in the shared dependency; this patch only enables it
        // for Runna so it ships in the default selection.
    }
}
