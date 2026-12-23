package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch

// RTP's media CDN (Fastly) blocks non-Portugal clients with HTTP 403. Fastly trusts the
// Fastly-Client-IP header for its country check, so adding a Portugal IP to every media request
// makes the DASH and HLS manifests, segments, subtitles and DRM license requests work from
// outside Portugal with no VPN.
//
// The app's ExoPlayer DefaultHttpDataSource is obfuscated (b7/w on 2.0.75, a7/w on 2.0.76), so the
// method is matched by its distinctive connection signature rather than the class name. Its
// z(...) opens the connection through B(url), whose result moves into p1 as the first two
// instructions, identically in both versions. The header is set on that connection right after,
// at instruction index 2. The API and catalog OkHttp calls are not routed through here and are
// not the geo target, so they are left alone.
@Suppress("unused")
val geoBypassPatch = patch(
    name = "Bypass geo restriction",
    description = "Adds a Portugal client IP header to media requests so streams that are " +
        "normally blocked outside Portugal play without a VPN.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    execute {
        // name + signature uniquely identify the data source's connection opener in both builds.
        // The GMS ads copy of this signature is named d, not z, so it is not matched.
        Fingerprint(
            name = "z",
            returnType = "Ljava/net/HttpURLConnection;",
            parameters = listOf(
                "Ljava/net/URL;",
                "I",
                "[B",
                "J",
                "J",
                "Z",
                "Z",
                "Ljava/util/Map;",
            ),
        ).method.addInstructions(
            2,
            """
                const-string v0, "Fastly-Client-IP"
                const-string v1, "193.136.2.1"
                invoke-virtual {p1, v0, v1}, Ljava/net/URLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
