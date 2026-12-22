/*
 * Forked from:
 * https://gitlab.com/ReVanced/revanced-patches/-/blob/main/patches/src/main/kotlin/app/revanced/patches/threads/HideAdsPatch.kt
 */
package app.czyeru.patches.threads

import app.czyeru.patches.shared.Constants.COMPATIBILITY_THREADS
import app.czyeru.util.returnEarly
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val hideAdsPatch = bytecodePatch(
    name = "Hide ads",
    description = "Hides sponsored posts in the feed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_THREADS)

    execute {
        // Returning false tells the feed that no sponsored item was inserted.
        AdInjectorFingerprint.method.returnEarly(false)
    }
}
