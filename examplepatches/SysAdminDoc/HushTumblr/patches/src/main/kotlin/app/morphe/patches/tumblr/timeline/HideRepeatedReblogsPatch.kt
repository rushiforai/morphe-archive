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
 * Turns on the extension's rule for a post several blogs reblogged. Every reblog names the post it
 * goes back to, so the dashboard page hook keeps the first one a tab shows and takes the later ones
 * out of the pages after it, before Tumblr shows them. A blog's page, a post you open and the rest
 * of Tumblr stay as they are. The rule is in `RepeatedReblogs`.
 */
@Suppress("unused")
val hideRepeatedReblogsPatch = bytecodePatch(
    name = "Hide repeated reblogs",
    description = "Shows a post once on your dashboard when several blogs you follow reblogged it. Reblogs with" +
        " something added stay unless you hide those too. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Filtering")
    dependsOn(settingsPatch, tumblrExtensionPatch, timelineListHookPatch, postBridgePatch, postIdBridgePatch, dashboardPagePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideRepeatedReblogs")
        requireStatusMethod("repeatedReblogs")
        enableCapability("repeatedReblogs")
        enableStatus("hideRepeatedReblogs")
    }
}
