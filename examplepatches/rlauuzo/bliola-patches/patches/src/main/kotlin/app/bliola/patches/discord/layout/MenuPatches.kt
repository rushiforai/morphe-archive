// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.layout

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

/** A switch that hides [label] at once, off by default, as the function [key] of the extension's `Menus`. */
private fun hide(label: String, description: String, key: String) = SwitchedFeature(
    label = "Hide $label",
    description = description,
    feature = "layout/Menus;->$key",
    applies = Applies.AT_ONCE,
    default = false
)

val hideSettingsItemsPatch = phoenixFeaturePatch(
    name = "Hide settings items",
    description = "Adds switches in the Bliola menu to hide rows of Discord's settings and the activity cards of " +
            "the theme preview.",
    group = "Settings",
    features = listOf(
        hide("Family Center", "Hides the Family Center row in settings.", "hideFamilyCenterRow"),
        hide("Clips", "Hides the Clips row in settings.", "hideClipsRow"),
        hide("Scan QR Code", "Hides the Scan QR Code row in settings.", "hideScanQrCodeRow"),
        hide("Support", "Hides the Support row in settings.", "hideSupportRow"),
        hide("Acknowledgements", "Hides the Acknowledgements row in settings.", "hideAcknowledgementsRow"),
        hide("What's New", "Hides the What's New row in settings.", "hideWhatsNewRow"),
        SwitchedFeature(
            label = "Hide theme activity previews",
            description = "Hides the activity cards in the theme preview of Appearance settings.",
            feature = "layout/Menus;->hideThemeActivityPreviews",
            applies = Applies.AT_ONCE
        )
    )
)

val hideMessageMenuItemsPatch = phoenixFeaturePatch(
    name = "Hide message menu items",
    description = "Adds switches in the Bliola menu to hide actions in the menu of a message.",
    group = "Message menu",
    features = listOf(
        hide("Bookmark", "Hides Bookmark in the menu of a message.", "hideBookmarkAction"),
        hide("Create Reminder", "Hides Create Reminder in the menu of a message.", "hideReminderAction"),
        hide("Create Thread", "Hides Create Thread in the menu of a message.", "hideCreateThreadAction"),
        hide("Forward", "Hides Forward in the menu of a message.", "hideForwardAction"),
        hide("Apps", "Hides Apps in the menu of a message.", "hideAppsAction"),
        hide("Mark Unread", "Hides Mark Unread in the menu of a message.", "hideMarkUnreadAction"),
        hide("Copy Message Link", "Hides Copy Message Link in the menu of a message.", "hideCopyLinkAction"),
        hide("Mention", "Hides Mention in the menu of a message.", "hideMentionAction")
    )
)

val hideUploadMenuItemsPatch = phoenixFeaturePatch(
    name = "Hide upload menu items",
    description = "Adds switches in the Bliola menu to hide items in the upload menus of the message box.",
    group = "Upload menu",
    features = listOf(
        hide("Poll", "Hides Poll in the upload menus of the message box.", "hidePollUpload"),
        hide("Thread", "Hides Thread in the upload menus of the message box.", "hideThreadUpload"),
        hide("Apps", "Hides Apps in the upload menus of the message box.", "hideAppsUpload")
    )
)
