/*
 * Copyright (C) 2026 hxreborn
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.buzzbox

import app.morphe.patcher.patch.patch
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.ijiami.editIjiamiPayload
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val BOTTOM_TAB_TYPE = "Lcom/transsion/home/enum/BottomTabType;"
private const val COMMUNITY_BOTTOM_TAB_VALUE = "BT_COMMUNITY"
private const val COMMUNITY_BOTTOM_TAB_ENUM_NAME = "ROOM"

private const val HOME_TAB_TYPE = "Lcom/transsion/home/enum/HomeTabType;"
private const val COMMUNITY_HOME_TAB_VALUE = "CommunityTab"
private const val COMMUNITY_HOME_TAB_ENUM_NAME = "SUB_ROOM"

@Suppress("unused")
val hideBuzzBoxPatch = patch(
    name = "Hide BuzzBox",
    description = "Removes the BuzzBox tabs from the bottom navigation bar and the home screen.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        editIjiamiPayload {
            methodWithString(BOTTOM_TAB_TYPE, COMMUNITY_BOTTOM_TAB_VALUE)
                .replaceString(COMMUNITY_BOTTOM_TAB_VALUE, COMMUNITY_BOTTOM_TAB_ENUM_NAME)
            methodWithString(HOME_TAB_TYPE, COMMUNITY_HOME_TAB_VALUE)
                .replaceString(COMMUNITY_HOME_TAB_VALUE, COMMUNITY_HOME_TAB_ENUM_NAME)
        }
    }
}
