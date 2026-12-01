package app.hamu86.patches.twitch.ads

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Creates the HTTP client the video player (Amazon IVS player) uses for all playlist and video requests.
 * The player classes keep their names because the native player code calls them.
 */
internal object HttpClientFactoryCreateFingerprint : Fingerprint(
    definingClass = "Lcom/amazonaws/ivs/net/HttpClientFactory;",
    name = "create",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Lcom/amazonaws/ivs/net/HttpClient;",
    parameters = listOf(),
)
