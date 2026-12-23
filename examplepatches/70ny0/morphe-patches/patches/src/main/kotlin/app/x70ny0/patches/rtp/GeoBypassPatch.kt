package app.x70ny0.patches.rtp

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode

// RTP's media CDN (Fastly) blocks non-Portugal clients with HTTP 403. Fastly trusts the
// Fastly-Client-IP header for its country check, so adding a Portugal IP to every media request
// makes the DASH manifest, segments, subtitles and DRM license proxy work from outside Portugal
// with no VPN. z6/v is the app's ExoPlayer DefaultHttpDataSource connection builder (obfuscated,
// pinned to 1.0.70). The header is set right after the HttpURLConnection cast, located by the
// iget of z6/v.f (the socket-timeout field read) that immediately follows that cast.
@Suppress("unused")
val geoBypassPatch = patch(
    name = "Bypass geo restriction",
    description = "Adds a Portugal client IP header to media requests so streams that are " +
        "normally blocked outside Portugal play without a VPN.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_TV)

    execute {
        val connectionBuilder = Fingerprint(
            definingClass = "Lz6/v;",
            filters = listOf(
                fieldAccess(
                    definingClass = "Lz6/v;",
                    name = "f",
                    type = "I",
                    opcode = Opcode.IGET,
                ),
            ),
        )

        connectionBuilder.method.addInstructions(
            connectionBuilder.instructionMatches.first().index,
            """
                const-string t0, "Fastly-Client-IP"
                const-string t1, "193.136.2.1"
                invoke-virtual {p1, t0, t1}, Ljava/net/URLConnection;->setRequestProperty(Ljava/lang/String;Ljava/lang/String;)V
            """.trimIndent(),
        )
    }
}
