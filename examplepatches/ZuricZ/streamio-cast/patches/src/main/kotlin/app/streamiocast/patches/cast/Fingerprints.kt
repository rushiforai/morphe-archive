package app.streamiocast.patches.cast

import app.morphe.patcher.Fingerprint

/**
 * Stremio's external player contract: `ActivityResultContract.createIntent(Context, input)`.
 *
 * In 2.7.0 it is `defpackage/e7.createIntent`, a class R8 merged from several contracts, which
 * switches on the contract kind. Case 2 builds the external player intent:
 * `Intent(ACTION_VIEW)` with the extras `return_result`, `startfrom` and `position`, and
 * `setDataAndType(uri, "video/{asterisk}")`. The obfuscated names change between versions, the strings do not.
 */
internal object ExternalPlayerIntentFingerprint : Fingerprint(
    isStatic = false,
    returnType = "Landroid/content/Intent;",
    parameters = listOf("Landroid/content/Context;", "L"),
    // Unordered: the order of the putExtra calls is up to Stremio's source and R8.
    strings = listOf("return_result", "startfrom", "position", "video/*"),
)

internal object CastConfigReceiverIdFingerprint : Fingerprint(
    definingClass = EXTENSION_CAST_CONFIG,
    name = "receiverId",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object LibraryResourcesRClassNamesFingerprint : Fingerprint(
    definingClass = EXTENSION_LIBRARY_RESOURCES,
    name = "rClassNames",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object CastConfigMpvLibClassFingerprint : Fingerprint(
    definingClass = EXTENSION_CAST_CONFIG,
    name = "mpvLibClass",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object CastConfigStremioPlayerFingerprint : Fingerprint(
    definingClass = EXTENSION_CAST_CONFIG,
    name = "stremioPlayer",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)

internal object CastConfigBarButtonFingerprint : Fingerprint(
    definingClass = EXTENSION_CAST_CONFIG,
    name = "barButton",
    returnType = "Ljava/lang/String;",
    parameters = listOf(),
)
