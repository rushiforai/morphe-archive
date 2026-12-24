package app.spotifybyd.patches

import app.morphe.patcher.patch.patch

// Assistant autoplay, for Spotify and YouTube Music.
// - Spotify: its player accepts the BYD Destroyer Assistant as the Google app (Google Assistant), so the assistant
//   plays songs in the background with no Spotify screen (SpotifyPlayerAccess.kt; the extension's SpotifyAutoplay).
// - YouTube Music: see youTubeMusicAutoplay (YouTubeMusic.kt; the extension's AssistantAutoplay).

// The BYD Destroyer Assistant looks this class up in Spotify to know it has the patch: keep its name.
private const val EXTENSION_CLASS = "Lapp/mapsvoice/extension/assistant/SpotifyAutoplay;"

@Suppress("unused")
val assistantAutoplayPatch = patch(
    name = "Assistant autoplay",
    description = "Lets the BYD Destroyer Assistant play songs in the background, like Google Assistant (no Spotify " +
        "or YouTube Music screen). In YouTube Music it also plays the top result for its (or, optionally, any " +
        "app's) play-from-search requests instead of only showing the search results.",
) {
    compatibleWith(COMPATIBILITY_SPOTIFY, COMPATIBILITY_YOUTUBE_MUSIC)
    extendWith(EXTENSION)
    everyRequestOption()

    execute {
        if (!isSpotify) {
            youTubeMusicAutoplay(everyRequestOption.value == true)
            return@execute
        }
        allowSpotifyCaller(OnGetRootFingerprint.method, EXTENSION_CLASS, "Assistant autoplay")
        renameSpotifyCommandCaller("Assistant autoplay")
        spotifySees("com.gil.byd.destroyer.assistant")
    }
}
