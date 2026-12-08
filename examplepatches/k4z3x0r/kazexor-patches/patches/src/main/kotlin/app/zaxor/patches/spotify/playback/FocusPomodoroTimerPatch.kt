// patches/src/main/kotlin/app/zaxor/patches/spotify/playback/FocusPomodoroTimerPatch.kt
// Kotlin / Morphe Patcher 2.7 (JVM 11, Android API 26) / Offline Focus Pomodoro listening timer via Esperanto ContextPlayer

package app.zaxor.patches.spotify.playback

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.shared.SpotifyConstants.CATEGORY_PLAYBACK
import app.zaxor.patches.spotify.shared.SpotifyConstants.COMPATIBILITY_SPOTIFY
import app.zaxor.patches.spotify.shared.SpotifyConstants.EXTENSION_FILE
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.ensureCosmosBridgeHooked
import app.zaxor.patches.spotify.shared.markSpotifyFeatureApplied

@Suppress("unused")
val focusPomodoroTimerPatch = bytecodePatch(
    name = "Focus Pomodoro listening timer",
    description = "Adds an offline study/work Pomodoro timer (25/5, 50/10, 15/3) inside Spotify X0R that cycles focus and break blocks, pauses playback cleanly on break via Esperanto, and tracks completed sessions (live toggleable).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTIFY)
    category(CATEGORY_PLAYBACK)
    dependsOn(spotifySettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markSpotifyFeatureApplied(SpotifyFeatureId.FOCUS_POMODORO_TIMER)
        ensureCosmosBridgeHooked()
    }
}
