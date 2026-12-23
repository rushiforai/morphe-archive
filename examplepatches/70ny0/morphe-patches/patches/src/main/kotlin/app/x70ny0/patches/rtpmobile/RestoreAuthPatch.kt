package app.x70ny0.patches.rtpmobile

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.patch

// A repackaged, resigned build gets a couple of outgoing request properties wrong, so some content
// and video never load. This restores the correct values on the way out, using a bundled native
// helper (injectNativeLibPatch). One hook adds an OkHttp network interceptor to every client the
// app builds (via OkHttpClient.Builder.build, whose names okhttp3 keeps stable); a second fixes a
// property on the HttpURLConnection data source that ExoPlayer uses. Everything specific lives in
// the native helper, never here.
private const val OK_HTTP_BUILDER = "Lokhttp3/OkHttpClient\$Builder;"
private const val NET = "Lapp/x70ny0/extension/rtpmobile/Net;"

@Suppress("unused")
val restoreAuthPatch = patch(
    name = "Restore content loading",
    description = "A repackaged build otherwise fails to load content and video. This restores " +
        "normal loading and playback.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_RTP_MOBILE)

    dependsOn(injectNativeLibPatch)

    extendWith("extensions/rtpmobile.mpe")

    execute {
        // 1. Add an OkHttp network interceptor to every client the app builds.
        Fingerprint(
            definingClass = OK_HTTP_BUILDER,
            name = "build",
            returnType = "Lokhttp3/OkHttpClient;",
            parameters = listOf(),
        ).method.addInstructions(
            0,
            "invoke-static { p0 }, $NET->a($OK_HTTP_BUILDER)V",
        )

        // 2. Fix one request property on ExoPlayer's HttpURLConnection data source (not okhttp).
        // The data source applies its own request headers in a loop first; the fix is placed just
        // after, anchored on setInstanceFollowRedirects so it is version-independent. At that point
        // p1 holds the open, not-yet-connected HttpURLConnection.
        val drmConnection = Fingerprint(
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
            filters = listOf(methodCall(name = "setInstanceFollowRedirects")),
        )
        drmConnection.method.addInstructions(
            drmConnection.instructionMatches.first().index,
            "invoke-static { p1 }, $NET->b(Ljava/net/HttpURLConnection;)V",
        )
    }
}
