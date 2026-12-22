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
 * Turns on the extension's text post rule. A post with blocks but no image or video block in its
 * own content or its reblog trail is a text post, and the timeline hook takes it out of a page
 * before Tumblr shows it. The rule is in `PostRules`.
 *
 * Its family also holds Text posts only from blogs you follow and Hide text posts in communities,
 * which act on the dashboard alone, in the dashboard page hook (`DashboardPosts`), with the same
 * text post test. They read the post's followed flag through the paid post bridge, and its
 * community and that community's is_member through the community bridges.
 */
@Suppress("unused")
val hideTextPostsPatch = bytecodePatch(
    name = "Hide text posts",
    description = "Takes text posts out of your dashboard and other feeds as each page loads. A post with no" +
        " pictures or video, its reblog trail included, counts as a text post. Two more switches keep text posts" +
        " on your dashboard only from blogs you follow and communities you're in, or take text posts in" +
        " communities off it. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(
        settingsPatch, tumblrExtensionPatch, timelineListHookPatch, postBridgePatch, postStateBridgePatch,
        paidPostBridgePatch, communityMemberBridgePatch, dashboardPagePatch,
    )
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideTextPosts")
        requireStatusMethod("textPosts")
        enableCapability("textPosts")
        enableStatus("hideTextPosts")
    }
}
