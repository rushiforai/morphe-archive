/*
 * Copyright 2026 IMXEren.
 * https://gitlab.com/IMXEren/mix-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.mix.patches.reddit.sync.navigation

import app.morphe.patcher.Fingerprint

internal const val EXIT_PROMPT = "Press BACK again to exit"

internal object WebViewBackFingerprint : Fingerprint(
    name = "onKeyUp",
    returnType = "Z",
    parameters = listOf("I", "Landroid/view/KeyEvent;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/ui/activities/WebViewActivity;"
    },
)

internal object CasualBackFingerprint : Fingerprint(
    name = "onKeyUp",
    returnType = "Z",
    parameters = listOf("I", "Landroid/view/KeyEvent;"),
    custom = { _, classDef ->
        classDef.type == "Lcom/laurencedawson/reddit_sync/ui/activities/CasualActivity;"
    },
)

// The main screen's back handling: drawer, return to the home feed and the exit prompt.
internal object MainBackFingerprint : Fingerprint(
    name = "onKeyUp",
    returnType = "Z",
    parameters = listOf("I", "Landroid/view/KeyEvent;"),
    strings = listOf(EXIT_PROMPT),
)
