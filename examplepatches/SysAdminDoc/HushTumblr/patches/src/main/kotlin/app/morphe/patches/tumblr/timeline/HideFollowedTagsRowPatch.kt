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

/**
 * Turns on the extension's followed tags row rule (#31). The timeline hook takes the carousel of
 * followed tag cards (Changes on Tumblr, Staff Picks, Trending) a feed shows under a heading the
 * server words several ways ("Have you seen these lately?", "Need more? Try these" and more) out of
 * a page before Tumblr shows it, with the heading
 * in front of it, and only on a page it knows for a feed. Hide suggested tags leaves that row, and
 * this leaves the suggested tags and the row of the tags you follow. The kinds are in `TimelineFilter`.
 */
@Suppress("unused")
val hideFollowedTagsRowPatch = bytecodePatch(
    name = "Hide the followed tags row",
    description = "Takes the row of tag cards like Staff Picks and Trending, and its heading, out of your dashboard." +
        " Tumblr gives that row different headings, like Have you seen these lately?" +
        " Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch, timelineListHookPatch, timelineCarouselPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideFollowedTagsRow")
        requireStatusMethod("followedTagsRow")
        enableCapability("followedTagsRow")
        enableStatus("hideFollowedTagsRow")
    }
}
