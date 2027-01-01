package app.archivetune.patches.cookies

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.string

/**
 * utils/potoken/BotGuardHttp.outcomeOf(Response): turns each response of a playback token request into a body or a
 * redirect. In 16.1.0 (FOSS, GMS and TV) it is public static with the response as p0.
 */
internal object TokenResponseFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/utils/potoken/BotGuardHttp;",
    name = "outcomeOf",
    parameters = listOf("Lokhttp3/Response;"),
)

/**
 * utils/potoken/BotGuardHttp.fetch(url, body, continuation): builds each playback token request. For youtube.com
 * hosts it adds one fixed cookie:
 *
 *   const-string vC, "Cookie"
 *   const-string vV, "SOCS=CAE="
 *   invoke-virtual { vB, vC, vV }, Lokhttp3/Request$Builder;->header(String, String)V
 *
 * instructionMatches: 0 = the "SOCS=CAE=" string.
 */
internal object TokenRequestFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/utils/potoken/BotGuardHttp;",
    name = "fetch",
    filters = listOf(
        string("SOCS=CAE="),
    ),
)
