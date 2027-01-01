package app.archivetune.patches.diagnostics

import app.morphe.patcher.Fingerprint

/**
 * BotGuardHttp.outcomeOf(okhttp3.Response): turns each response of ArchiveTune's playback token requests into
 * "body" or "redirect". Checked against the real 16.1.0 APKs (FOSS, GMS and TV): `public static`, one parameter
 * (the response, p0), not inlined because BotGuardHttp keeps its names (-dontobfuscate).
 */
internal object BotGuardOutcomeFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/utils/potoken/BotGuardHttp;",
    name = "outcomeOf",
    parameters = listOf("Lokhttp3/Response;"),
)
