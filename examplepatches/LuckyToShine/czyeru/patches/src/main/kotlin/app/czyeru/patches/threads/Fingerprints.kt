/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/meta/ads/Fingerprints.kt
 */
package app.czyeru.patches.threads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * [sin verificar] Meta's ad injector, shared by Instagram and Threads: the private method that inserts a
 * sponsored item into a feed logs "SponsoredContentController.insertItem". ReVanced matches it this way on
 * Threads 382.0.0.51.85; not checked here against the APK.
 */
object AdInjectorFingerprint : Fingerprint(
    accessFlags = listOf(AccessFlags.PRIVATE),
    returnType = "Z",
    parameters = listOf("L", "L"),
    strings = listOf("SponsoredContentController.insertItem"),
)
