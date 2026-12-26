/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.timeline

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.lookup.requireExtensionHook
import app.morphe.patches.tumblr.misc.extension.EXTENSION_PACKAGE
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch
import app.morphe.patches.tumblr.rootmute.dashboardPagePatch

private const val PATCH = "Restore the dashboard position"

internal const val PLACE_ROW_HOOK = "$EXTENSION_PACKAGE/timeline/DashboardPlace;->row(Landroid/view/View;Ljava/lang/Object;)V"

/**
 * Following opens where you were after Android or a force stop ended Tumblr. The dashboard page
 * hook tells `DashboardPlace` which posts came to Following, and the row a post list fills, the
 * same spot Dim seen posts hears from ([resolvePostRow]), tells it which post is at the top. A new
 * Following list scrolls back to that post, three pages at most. Only its id is kept, in a private
 * file on the phone.
 */
@Suppress("unused")
val restoreDashboardPlacePatch = bytecodePatch(
    name = PATCH,
    description = "After Android or a force stop ends Tumblr, Following opens at the post you were reading instead of" +
        " the top. It looks through 3 pages at most, then starts at the top and tells you. Only that post's id is kept," +
        " on your phone. Starts off. Turn it on in Tumblr settings > HushTumblr > Interface.",
    default = true,
) {
    category("Interface")
    dependsOn(settingsPatch, tumblrExtensionPatch, postBridgePatch, postIdBridgePatch, dashboardPagePatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("restoreDashboardPlace")
        requireStatusMethod("dashboardPlace")
        requireExtensionHook(PATCH, PLACE_ROW_HOOK)
        val row = resolvePostRow()
        row.binder.addInstructions(
            row.at,
            """
                iget-object v${row.scratch}, v${row.holder}, ${row.view}
                invoke-static { v${row.scratch}, v${row.card} }, $PLACE_ROW_HOOK
            """,
        )
        enableCapability("dashboardPlace")
        enableStatus("restoreDashboardPlace")
    }
}
