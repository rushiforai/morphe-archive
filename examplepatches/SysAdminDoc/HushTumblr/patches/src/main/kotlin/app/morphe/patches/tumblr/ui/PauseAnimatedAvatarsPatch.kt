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
 * Turns on the extension's claim on ANIMATED_AVATARS, the flag Tumblr's avatar loader reads before
 * it asks for a blog's moving picture. With the flag off it asks for the still one, which Tumblr
 * keeps for every blog.
 */
@Suppress("unused")
val pauseAnimatedAvatarsPatch = bytecodePatch(
    name = "Pause animated avatars",
    description = "Shows a still picture for blogs with a moving avatar. Starts off. Turn it on in Tumblr settings >" +
        " HushTumblr > Interface.",
    default = true,
) {
    category("Appearance")
    dependsOn(settingsPatch, tumblrExtensionPatch, featureSwitchHookPatch)
    compatibleWith(*AppCompatibilities.tumblr())

    execute {
        requireStatusMethod("pauseAnimatedAvatars")
        requireStatusMethod("animatedAvatarFlags")
        enableCapability("animatedAvatarFlags")
        enableStatus("pauseAnimatedAvatars")
    }
}
