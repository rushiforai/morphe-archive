/*
 * Copyright (C) 2026 fyfixCOM
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.fyfix.patches.moviebox.misc.offers

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.resourceFile
import app.fyfix.patches.moviebox.misc.playback.playbackPatch
import app.fyfix.patches.moviebox.shared.MOVIEBOX_COMPATIBILITY
import app.fyfix.internal.misc.ijiami.editIjiamiPayload
import app.fyfix.internal.misc.requireArm64StandardInstall

private const val PREMIUM_OFFERS_MARKER_ASSET = "assets/hx_hide_premium_offers"

private const val INVITE_HELPER = "Lcom/transsion/baselib/helper/PlaybackInviteFriendsHelper;"

private val INVITE_SWITCHES = listOf("c", "d", "e")

@Suppress("unused")
val hidePremiumOffersPatch = patch(
    name = "Hide premium offers",
    description = "Removes the \"Invite friends, get premium free\" banner and button in the player, " +
        "together with the remaining premium offer prompts.",
) {
    compatibleWith(MOVIEBOX_COMPATIBILITY)
    dependsOn(playbackPatch)
    availability(requireArm64StandardInstall)

    execute {
        resourceFile(PREMIUM_OFFERS_MARKER_ASSET, copy = false).writeText("hidden")

        editIjiamiPayload {
            INVITE_SWITCHES.forEach { name ->
                methodOrNull(INVITE_HELPER, name)?.returnEarly(false)
            }
        }
    }
}
