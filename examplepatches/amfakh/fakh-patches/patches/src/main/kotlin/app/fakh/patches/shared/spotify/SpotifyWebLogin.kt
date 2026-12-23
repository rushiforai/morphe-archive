/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.shared.spotify

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions

private object SpotifyAuthStartFingerprint : Fingerprint(
    definingClass = "Lcom/spotify/sdk/android/auth/app/SpotifyAuthHandler;",
    name = "start",
    returnType = "Z",
    parameters = listOf("Landroid/app/Activity;", "Lcom/spotify/sdk/android/auth/AuthorizationRequest;"),
)

/**
 * Replaces the Spotify app switch of the Spotify auth SDK with Spotify's authorize page in a WebView dialog. The Spotify
 * app only answers apps whose package and signing certificate are registered for the client id, which a patched app
 * is not. The redirect is handed back to `LoginActivity`, which completes the login as it does for a browser.
 */
fun redirectSpotifyLoginToWeb() {
    SpotifyAuthStartFingerprint.method.addInstructions(
        0,
        """
            invoke-virtual { p2 }, Lcom/spotify/sdk/android/auth/AuthorizationRequest;->toUri()Landroid/net/Uri;
            move-result-object v0
            invoke-virtual { v0 }, Landroid/net/Uri;->toString()Ljava/lang/String;
            move-result-object v0
            invoke-virtual { p2 }, Lcom/spotify/sdk/android/auth/AuthorizationRequest;->getRedirectUri()Ljava/lang/String;
            move-result-object v1
            invoke-static { p1, v0, v1 }, Lapp/fakh/extension/shared/SpotifyWebLogin;->open(Landroid/app/Activity;Ljava/lang/String;Ljava/lang/String;)V
            const/4 v0, 0x1
            return v0
        """,
    )
}
