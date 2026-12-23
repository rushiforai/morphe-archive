/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.spotistats

import app.fakh.patches.shared.spotify.redirectSpotifyLoginToWeb
import app.fakh.patches.spotistats.shared.Constants.COMPATIBILITY_SPOTISTATS
import app.morphe.patcher.patch.patch

@Suppress("unused")
val spotistatsFixSpotifyLoginPatch = patch(
    name = "Fix Spotify login",
    description = "Makes Spotify login work in the patched app by signing in on Spotify's web page instead of the Spotify app.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SPOTISTATS)
    category("Feature")
    extendWith("extensions/extension.mpe")

    execute {
        redirectSpotifyLoginToWeb()
    }
}
