package app.dka.patches.bridge

import app.dka.patches.shared.Constants.COMPATIBILITY_YOUTUBE
import app.dka.patches.shared.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceXml

/** The ContentProvider of the extension: Android creates it when the app process starts. */
private const val PROVIDER_CLASS = "app.dka.extension.bridge.DkaBridgeProvider"

/** The app that receives the video ids. Declared in <queries> so it is visible on Android 11+. */
private const val DKA_KIZZY_PACKAGE = "com.dka.kizzy"

/**
 * Adds the bridge to the patched app's manifest: a ContentProvider whose onCreate() runs at process
 * start and registers for the "video changed" callback that the Morphe patches already provide
 * (no bytecode hook of our own is needed), plus a <queries> entry for DKA-Kizzy.
 */
private fun addBridgeToManifest(authoritySuffix: String, fallbackPackage: String) {
    resourceXml("AndroidManifest.xml").use { manifest ->
        val appPackage = manifest.root.attribute("package") ?: fallbackPackage
        val application = manifest.elements("application").first()

        if (application.elements("provider").none { it.attribute("android:name") == PROVIDER_CLASS }) {
            application.appendChild("provider") {
                setAttribute("android:name", PROVIDER_CLASS)
                setAttribute("android:authorities", "$appPackage.$authoritySuffix")
                setAttribute("android:exported", "false")
            }
        }

        val queries = manifest.elements("queries").firstOrNull() ?: manifest.root.appendChild("queries")
        if (queries.elements("package").none { it.attribute("android:name") == DKA_KIZZY_PACKAGE }) {
            queries.appendChild("package") {
                setAttribute("android:name", DKA_KIZZY_PACKAGE)
            }
        }
    }
}

@Suppress("unused")
val dkaBridgeYouTubePatch = patch(
    name = "DKA-Kizzy bridge for YouTube",
    description = "Tells the DKA-Kizzy app which video is playing, so its Rich Presence can show the " +
        "original thumbnail and the video link. Needs the Morphe YouTube patches that use video " +
        "information (for example SponsorBlock or Return YouTube Dislike) to be applied too.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    extendWith("extensions/extension.mpe")

    execute {
        addBridgeToManifest("dkabridge", "com.google.android.youtube")
    }
}

@Suppress("unused")
val dkaBridgeYouTubeMusicPatch = patch(
    name = "DKA-Kizzy bridge for YouTube Music",
    description = "Tells the DKA-Kizzy app which song is playing, so its Rich Presence can show the " +
        "original thumbnail and the link. Needs the Morphe YouTube Music patches that use video " +
        "information (for example SponsorBlock or Scrobbling) to be applied too.",
    default = true
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    extendWith("extensions/extension.mpe")

    execute {
        addBridgeToManifest("dkabridgemusic", "com.google.android.apps.youtube.music")
    }
}
