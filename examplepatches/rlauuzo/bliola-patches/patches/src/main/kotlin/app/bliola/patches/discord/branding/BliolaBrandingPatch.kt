// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.branding

import app.bliola.patches.discord.shared.Constants.COMPATIBILITY_DISCORD
import app.morphe.patcher.patch.patch
import app.morphe.util.ResourceGroup
import app.morphe.util.copyResources

internal const val BRANDING_RESOURCE_DIR = "branding"

internal val BRANDING_RESOURCES = listOf(
    ResourceGroup(
        "drawable",
        "ic_app_icon_default.xml",
        "ic_bliola_launcher_background.xml",
        "ic_bliola_launcher_foreground.xml",
        "ic_bliola_splash_dark.xml",
        "ic_bliola_splash_light.xml",
        "ic_notification_24dp.xml",
        "ic_notification_call_24dp.xml",
        "ic_notification_friends_24dp.xml",
        "ic_notification_message_24dp.xml",
        "splash_dark.xml",
        "splash_light.xml"
    ),
    ResourceGroup(
        "drawable-v31",
        "ic_splash_logo.xml",
        "ic_splash_logo_light.xml",
        "splash_logo.xml",
        "splash_logo_light.xml"
    ),
    ResourceGroup(
        "mipmap-anydpi-v21",
        "ic_launcher_round.xml"
    ),
    ResourceGroup(
        "mipmap-anydpi-v26",
        "ic_launcher_round.xml",
        "ic_logo_round.xml",
        "ic_logo_square.xml"
    ),
    ResourceGroup(
        "mipmap-xhdpi",
        "ic_launcher_foreground.png",
        "ic_logo_foreground.png",
        "ic_logo_round.png",
        "ic_logo_square.png"
    ),
    ResourceGroup(
        "mipmap-xxhdpi",
        "ic_launcher_foreground.png",
        "ic_logo_foreground.png",
        "ic_logo_round.png",
        "ic_logo_square.png",
        "img_logo_dark.png",
        "img_logo_light.png"
    ),
    ResourceGroup(
        "mipmap-xxxhdpi",
        "ic_launcher_foreground.png",
        "ic_logo_foreground.png",
        "ic_logo_round.png",
        "ic_logo_square.png"
    )
)

val useBliolaIconsPatch = patch(
    name = "Use Bliola icons",
    description = "Replaces Discord's default app icon, splash screen, and notification icons with the Bliola dog.",
    default = false
) {
    compatibleWith(COMPATIBILITY_DISCORD)

    // Appearance first keeps a copy of Discord's own notification icons.
    finalize {
        copyResources(BRANDING_RESOURCE_DIR, *BRANDING_RESOURCES.toTypedArray())
    }
}
