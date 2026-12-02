package io.github.kubkain.patches.rutube.download

import app.morphe.patcher.Fingerprint

/**
 * Package that holds the client-side download eligibility checks.
 *
 * The classes in here are minified, but the package is not and each check has its own
 * distinct signature, so package plus signature identifies them without relying on
 * names that shift from build to build.
 */
private const val DOWNLOAD_CHECKS = "ru/rutube/player/downloadmanager/domain/downloadchecks/"

/**
 * The check for the uploader's download permission.
 *
 * In 31.14.2 this is `downloadchecks/n;->a(ZZLru/rutube/player/downloadmanager/j;Ljava/lang/String;)`.
 * It hands back its own first argument, and on the refused path it pops a message and
 * logs a `pop_up_upload_restriction` analytics event. None of that involves the
 * server, so the flag is purely a client-side hint.
 */
object DownloadAllowedByAuthorFingerprint : Fingerprint(
    definingClass = DOWNLOAD_CHECKS,
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(
        "Z",
        "Z",
        "Lru/rutube/player/downloadmanager/j;",
        "Ljava/lang/String;",
    ),
)

/**
 * The check on video length.
 *
 * In 31.14.2 this is `downloadchecks/o;->a(Ljava/lang/Integer;Z)`. It measures the
 * duration against a baked-in 21600 seconds (six hours) and turns down anything over
 * that. The ceiling is a literal inside the method, not something the API returns.
 */
object DownloadAllowedByDurationFingerprint : Fingerprint(
    definingClass = DOWNLOAD_CHECKS,
    returnType = "Ljava/lang/Boolean;",
    parameters = listOf(
        "Ljava/lang/Integer;",
        "Z",
    ),
)
