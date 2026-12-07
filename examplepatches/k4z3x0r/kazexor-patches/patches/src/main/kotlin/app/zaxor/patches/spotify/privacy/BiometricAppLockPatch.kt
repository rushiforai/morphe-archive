// patches/src/main/kotlin/app/zaxor/patches/spotify/privacy/BiometricAppLockPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Biometric / PIN Lock & Recents Privacy Shield (FLAG_SECURE)

package app.zaxor.patches.spotify.privacy

import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PRIVACY
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import app.zaxor.patches.spotify.shared.spEl
import org.w3c.dom.Element

@Suppress("unused")
val biometricAppLockPatch = patch(
    name = "Biometric / PIN lock & Recents shield",
    description = "Protects opening Spotify and Spotify X0R Settings with Android BiometricPrompt / custom PIN and optional FLAG_SECURE recents privacy blanking (live toggleable).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PRIVACY)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.BIOMETRIC_APP_LOCK)
        document("AndroidManifest.xml").use { manifest ->
            val root = manifest.documentElement
            val usesPerms = root.getElementsByTagName("uses-permission")
            val hasBiometric = (0 until usesPerms.length).any {
                (usesPerms.item(it) as? Element)?.getAttribute("android:name") == "android.permission.USE_BIOMETRIC"
            }
            if (!hasBiometric) {
                root.appendChild(
                    manifest.spEl("uses-permission", "android:name" to "android.permission.USE_BIOMETRIC"),
                )
            }
        }
    }
}
