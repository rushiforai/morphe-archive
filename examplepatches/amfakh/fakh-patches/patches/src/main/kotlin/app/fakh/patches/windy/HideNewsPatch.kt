/*
 * Copyright 2026 amfakh
 * SPDX-License-Identifier: GPL-3.0-only
 */

package app.fakh.patches.windy

import app.fakh.patches.windy.shared.Constants.COMPATIBILITY_WINDY
import app.fakh.patches.windy.shared.JsPatch
import app.fakh.patches.windy.shared.patchBundle
import app.morphe.patcher.patch.patch

@Suppress("unused")
val hideNewsPatch = patch(
    name = "Hide news",
    description = "Removes the news article under the weather on the start screen. Weather alerts still show there.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_WINDY)
    category("Layout")

    execute {
        // The start screen shows one card: an alert, else an article, else a promotion. Only the call that opens the
        // article goes, so its step still counts as shown and no promotion takes its place.
        patchBundle(
            listOf(
                JsPatch(
                    label = "start screen article",
                    pattern = """[\w$]+\.emit\(`rqstOpen`,`startup-articles`,\{data:[\w$]+\}\)""",
                ) { "void 0" },
            ),
        )
    }
}
