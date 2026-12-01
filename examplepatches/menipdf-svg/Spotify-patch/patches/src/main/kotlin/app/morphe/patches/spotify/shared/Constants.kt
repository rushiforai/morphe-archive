package app.morphe.patches.spotify.shared

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_SPOTIFY = Compatibility(
        name = "Spotify",
        packageName = "com.spotify.music",
        appIconColor = 0x1ED760,
        targets = listOf(
            // The patch does not depend on Spotify's own code, only on Android image decoding calls,
            // so it is expected to work with every Spotify version.
            AppTarget(version = null),
        ),
    )
}
