/*
 * Original HushPinterest implementation, 2026.
 * Copyright 2026 HushPinterest contributors
 * https://github.com/SysAdminDoc/HushPinterest
 * SPDX-License-Identifier: GPL-3.0-only
 */
package app.morphe.patches.pinterest.privacy

import app.morphe.patcher.patch.patch
import app.morphe.patches.pinterest.misc.extension.enableStatus
import app.morphe.patches.pinterest.misc.extension.pinterestExtensionPatch
import app.morphe.patches.pinterest.misc.extension.requireStatusMethod
import app.morphe.patches.pinterest.misc.settings.settingsPatch
import app.morphe.patches.shared.compat.AppCompatibilities

/**
 * Android 13's recent apps screen keeps a picture of every app's last screen. The extension asks
 * Android to leave Pinterest's out, screen by screen, from the activity watch the settings patch's
 * application hook already starts, so none of Pinterest's own code changes here. Pinterest never
 * makes that call itself, which the fixture test holds for each declared build.
 */
@Suppress("unused")
val hideRecentsPreviewPatch = patch(
    name = "Hide recent apps preview",
    description = "Keeps Pinterest's picture off Android's recent apps screen, so the boards and searches you had " +
        "open don't show there. Screenshots still work. Needs Android 13 or newer. Starts off. Turn it on in " +
        "HushPinterest settings > Privacy.",
) {
    category("Privacy")
    dependsOn(settingsPatch, pinterestExtensionPatch)
    compatibleWith(*AppCompatibilities.pinterest())

    execute {
        requireStatusMethod("hideRecentsPreview")
        enableStatus("hideRecentsPreview")
    }
}
