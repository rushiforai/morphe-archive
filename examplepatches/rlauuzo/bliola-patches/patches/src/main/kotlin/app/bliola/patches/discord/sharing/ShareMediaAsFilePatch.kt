// SPDX-License-Identifier: AGPL-3.0-or-later

package app.bliola.patches.discord.sharing

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

private const val DESCRIPTION =
    "Sends the picture or video itself, not its link, when you share from the full-screen viewer. " +
            "Discord is still testing this feature."

@Suppress("unused")
val shareMediaAsFilePatch = phoenixFeaturePatch(
    name = "Share media as file",
    description = DESCRIPTION,
    group = "Sharing",
    // Opt-in at patch time; once included, its menu switch starts on.
    default = false,
    features = listOf(
        SwitchedFeature(
            label = "Share media as file",
            description = DESCRIPTION,
            feature = "sharing/ShareMedia;->shareMediaAsFile",
            applies = Applies.AFTER_RESTART,
            default = true
        )
    )
)
