package app.aninetmod.patches

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/**
 * Manifest hardening for AniNet.
 *
 * - Removes `usesCleartextTraffic` and the `networkSecurityConfig` reference, so the app
 *   falls back to the platform default. With targetSdk 36 that means cleartext HTTP is
 *   blocked, and the bundled config (which whitelists `video.animetop.info`) is ignored.
 * - Removes advertisement-only permissions.
 *
 * The config file itself is left untouched on purpose: it lives in the resource table and
 * Android resolves its nodes by resource ID, so rewriting it crashed on startup.
 */
@Suppress("unused")
val hardenManifestPatch = patch(
    name = "Harden manifest",
    description = "Blocks cleartext traffic and removes advertisement-only permissions.",
    default = true,
) {
    compatibleWith(app.aninetmod.patches.shared.Constants.COMPATIBILITY_ANINET)

    finalize {
        resourceXml("AndroidManifest.xml").use { manifest ->
            manifest.elements("application").forEach { application ->
                application.removeAttribute("android:usesCleartextTraffic")
                application.removeAttribute("android:networkSecurityConfig")
            }

            val adPermissions = setOf(
                "com.google.android.gms.permission.AD_ID",
                "android.permission.ACCESS_ADSERVICES_AD_ID",
                "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
                "android.permission.ACCESS_ADSERVICES_TOPICS",
                "com.android.vending.CHECK_LICENSE",
            )
            manifest.elements("uses-permission").toList().forEach { permission ->
                if (permission.attribute("android:name") in adPermissions) {
                    permission.remove()
                }
            }
        }
    }
}
