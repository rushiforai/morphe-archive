/*
 * Copyright 2026 HushTumblr contributors
 * https://github.com/SysAdminDoc/HushTumblr
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.tumblr.ui

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.shared.compat.AppCompatibilities
import app.morphe.patches.tumblr.flags.featureSwitchHookPatch
import app.morphe.patches.tumblr.misc.extension.enableCapability
import app.morphe.patches.tumblr.misc.extension.enableStatus
import app.morphe.patches.tumblr.misc.extension.requireStatusMethod
import app.morphe.patches.tumblr.misc.extension.tumblrExtensionPatch
import app.morphe.patches.tumblr.misc.settings.settingsPatch

/**
 * Turns on the extension's claim on NON_STICKY_COMMENT_SORT. Tumblr's replies sort reads it before
 * anything else: on, every post's replies open on Tumblr's default (Best first), and off they open
 * on the pick Tumblr already saves each time the sort is changed. The feature switch hook answers
 * off while the switch is on.
 */
@Suppress("unused")
val rememberCommentSortPatch = bytecodePatch(
    name = "Remember the comment sort",
    description = "Opens every post's replies sorted the way you picked last, instead of Best first each time." +
        " Starts off. Turn it on in Tumblr settings > HushTumblr > Posts.",
    default = true,
) {
    category("Navigation")
    dependsOn(settingsPatch, tumblrExtensionPatch, featureSwitchHookPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("rememberCommentSort")
        requireStatusMethod("commentSortFlags")
        enableCapability("commentSortFlags")
        enableStatus("rememberCommentSort")
    }
}
