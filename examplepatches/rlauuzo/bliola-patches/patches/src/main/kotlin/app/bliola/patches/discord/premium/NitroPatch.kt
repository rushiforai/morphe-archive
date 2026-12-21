// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.premium

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

val unlockNitroPerksPatch = phoenixFeaturePatch(
    name = "Unlock Nitro perks",
    description = "Unlocks Nitro themes, app icons, stream quality, Freemoji, and sticker links locally, " +
            "with switches in the Bliola menu.",
    group = "Nitro",
    features = listOf(
        SwitchedFeature(
            label = "Better stream quality",
            description = "Streams your screen at the resolutions and frame rates of Nitro.",
            feature = "premium/Premium;->betterStreamQuality",
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Freemoji",
            description = "Sends locked custom emoji as image links.",
            feature = "premium/Premium;->freemoji",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Local themes",
            description = "Unlocks the Nitro themes on this phone and turns off Sync across clients.",
            feature = "premium/Premium;->localThemes",
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Premium app icons",
            description = "Unlocks the Nitro app icons.",
            feature = "premium/Premium;->premiumAppIcons",
            applies = Applies.AFTER_RESTART
        ),
        SwitchedFeature(
            label = "Sticker links",
            description = "Sends locked stickers as image links.",
            feature = "premium/Premium;->stickerLinks",
            applies = Applies.AT_ONCE
        )
    )
)
