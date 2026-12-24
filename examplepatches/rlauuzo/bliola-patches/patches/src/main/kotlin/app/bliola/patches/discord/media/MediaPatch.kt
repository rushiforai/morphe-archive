// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:Suppress("unused")

package app.bliola.patches.discord.media

import app.bliola.patches.discord.misc.phoenix.Applies
import app.bliola.patches.discord.misc.phoenix.SwitchedFeature
import app.bliola.patches.discord.misc.phoenix.phoenixFeaturePatch

val mediaPatch = phoenixFeaturePatch(
    name = "Media",
    description = "Adds switches in the Bliola menu to upload images and videos as they are or in higher quality, " +
            "to add files attached while editing a message to that message, and to replace a photo or video you sent. " +
            "Upload limits stay the same.",
    group = "Media",
    features = listOf(
        SwitchedFeature(
            label = "Better image quality",
            description = "Uploads images as they are and converts HEIC images in higher quality. Upload limits stay the same.",
            feature = "media/Media;->betterImageQuality",
            default = false,
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Better video quality",
            description = "Uploads videos in up to 1080p if they stay within your upload limit.",
            feature = "media/Media;->betterVideoQuality",
            default = false,
            applies = Applies.AT_ONCE
        ),
        // Must stay after Better video quality, so a video uploadOriginalVideos sends on to Java keeps its preset.
        SwitchedFeature(
            label = "Upload original videos",
            description = "Uploads videos as they are when they fit your upload limit. Others may not be able to " +
                    "play some formats, such as HEVC, in Discord.",
            feature = "media/Media;->uploadOriginalVideos",
            default = false,
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Attach files when editing",
            description = "Files you attach while editing a message are added to it when you save, " +
                    "instead of waiting for your next message.",
            feature = "media/EditAttachments;->addAttachmentsWhenEditing",
            applies = Applies.AT_ONCE
        ),
        SwitchedFeature(
            label = "Replace attachments",
            description = "Adds Replace Attachment to the menu of a photo or video you sent, to swap it for another file.",
            feature = "media/ReplaceAttachment;->replaceAttachment",
            applies = Applies.AT_ONCE
        )
    )
)
