// patches/src/main/kotlin/app/zaxor/patches/spotify/system/CustomAppNamePatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Custom launcher display label for Spotify

package app.zaxor.patches.spotify.system

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.document
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_SYSTEM
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied
import org.w3c.dom.Element

private val customSpotifyAppNameOption = stringOption(
    key = "appName",
    default = "Spotify X0R",
    title = "Custom app name",
    description = "Launcher display label shown on your home screen.",
    required = true,
) { !it.isNullOrBlank() && it.length <= 40 }

@Suppress("unused")
val customSpotifyAppNamePatch = patch(
    name = "Custom launcher app name",
    description = "Sets a custom launcher display label for Spotify without changing the package ID (default: Spotify X0R).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_SYSTEM)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)
    customSpotifyAppNameOption()

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.CUSTOM_APP_NAME)
        val label = customSpotifyAppNameOption.value?.trim().orEmpty()
        if (label.isEmpty()) throw PatchException("Spotify: Custom app name must not be blank.")

        document("AndroidManifest.xml").use { manifest ->
            val app = manifest.getElementsByTagName("application").item(0) as? Element
                ?: throw PatchException("Spotify: AndroidManifest.xml missing <application> element.")
            val oldLabel = app.getAttribute("android:label")
            app.setAttribute("android:label", label)
            if (oldLabel.isNotEmpty()) {
                for (tag in listOf("activity", "activity-alias")) {
                    val nodes = app.getElementsByTagName(tag)
                    for (i in 0 until nodes.length) {
                        val comp = nodes.item(i) as? Element ?: continue
                        if (comp.getAttribute("android:label") == oldLabel) {
                            comp.setAttribute("android:label", label)
                        }
                    }
                }
            }
        }
    }
}
