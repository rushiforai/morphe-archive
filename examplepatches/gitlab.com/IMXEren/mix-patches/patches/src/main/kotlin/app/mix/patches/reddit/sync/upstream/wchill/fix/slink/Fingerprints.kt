/*
 * Copyright 2026 wchill, IMXEren.
 * https://github.com/wchill/patcheddit
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */

package app.mix.patches.reddit.sync.upstream.wchill.fix.slink

import app.morphe.patcher.Fingerprint

internal object LinkHelperOpenLinkFingerprint : Fingerprint(
    strings = listOf("Link title: ")
)

internal object SetAuthorizationHeaderFingerprint : Fingerprint(
    returnType = "Ljava/util/HashMap;",
    strings = listOf("Authorization", "bearer "),
    custom = { _, classDef -> classDef.sourceFile == "AccountSingleton.java" },
)
