/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.redgifs

import app.morphe.patcher.Fingerprint






internal object GetDefaultUserAgentFingerprint : Fingerprint(
    definingClass = EXTENSION_CLASS_DESCRIPTOR,
    name = "getDefaultUserAgent",
)


// Match LinkHandler.getGfycatId by its stable signature and suffix-cleanup literals instead of
// its obfuscated class and method names.
internal object LinkHandlerGetGfycatIdFingerprint : Fingerprint(
    returnType = "Ljava/lang/String;",
    parameters = listOf("Ljava/lang/String;"),
    strings = listOf(
        ".gif",
        ".mp4",
        ".webm",
        "-mobile",
        "-size_restricted",
        "-max-1mb-poster",
    ),
    custom = { _, classDef -> classDef.sourceFile == "LinkHandler.java" },
)
