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
 * Turns on the extension's suggested communities rule. The timeline hook takes each community card
 * and row, and carousels of them, out of a page before Tumblr shows it, with the heading in front
 * of it. A community's own header card stays. The kinds are in `TimelineFilter`.
 *
 * Its family also holds Hide community posts and Hide posts from communities you haven't joined,
 * which take posts shared to a community off the dashboard alone. A community's own page and the
 * Communities tab load like the dashboard, so those switches act in the dashboard page hook
 * (`DashboardPosts`), reading the post's community and its is_member through the community
 * bridges.
 */
@Suppress("unused")
val hideSuggestedCommunitiesPatch = bytecodePatch(
    name = "Hide suggested communities",
    description = "Takes the communities Tumblr suggests you join out of your dashboard and other feeds, along with" +
        " their headings. Two more switches take community posts off your dashboard, Explore, tag pages and search" +
        " results, all of them or only those from communities you haven't joined. A community's own page keeps its" +
        " posts. Starts off. Turn it on in Tumblr settings > HushTumblr > Feed.",
    default = true,
) {
    category("Feed")
    dependsOn(
        settingsPatch, tumblrExtensionPatch, timelineListHookPatch, timelineCarouselPatch, communityMemberBridgePatch,
        dashboardPagePatch,
    )
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("hideSuggestedCommunities")
        requireStatusMethod("suggestedCommunityCards")
        enableCapability("suggestedCommunityCards")
        enableStatus("hideSuggestedCommunities")
    }
}
