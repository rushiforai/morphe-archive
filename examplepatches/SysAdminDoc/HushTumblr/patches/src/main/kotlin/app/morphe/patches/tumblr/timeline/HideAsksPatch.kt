/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch

/**
 * Turns on the extension's ask rule, which acts on the dashboard alone, in the dashboard page hook
 * (`DashboardPosts`). An answered ask is a post whose layout has Tumblr's ask part, the
 * `BlockAskLayout` that names the blocks the question takes. A reblog carries the ask in its trail
 * entry's layout, so a reblog of an ask goes too. Blogs, tags, search and the inbox load other
 * screens and keep their asks.
 */
@Suppress("unused")
val hideAsksPatch = bytecodePatch(
    name = "Hide asks",
    description = "Takes answered asks, and reblogs of them, out of your dashboard as each page loads. Blogs, tags," +
        " search and your inbox still show them. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(settingsPatch, tumblrExtensionPatch, timelineListHookPatch, postBridgePatch, askLayoutBridgePatch, dashboardPagePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideAsks")
        requireStatusMethod("askPosts")
        enableCapability("askPosts")
        enableStatus("hideAsks")
    }
}
