package io.github.luckylunch6727.twitch.patches.ads.video

import app.morphe.patcher.Fingerprint

/**
 * `HttpClientFactory.create()` of the video player library (Amazon IVS).
 * The player asks it for the client that loads playlists and video segments.
 * The library is not obfuscated, so the names can be used.
 */
internal object HttpClientFactoryCreateFingerprint : Fingerprint(
    definingClass = "Lcom/amazonaws/ivs/net/HttpClientFactory;",
    name = "create",
    returnType = "Lcom/amazonaws/ivs/net/HttpClient;",
    parameters = listOf(),
)
