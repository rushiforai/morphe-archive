/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt
// Kotlin / Morphe Patcher / 29 Atomic Clean-Room Instagram DM, Downloader, Zoom & Creator patches

package app.zaxor.patches.instagram.power

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.instagram.settings.instagramSettingsHubPatch
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_APPEARANCE
import app.zaxor.patches.instagram.shared.InstagramConstants.CATEGORY_STUDIOS
import app.zaxor.patches.instagram.shared.InstagramConstants.COMPATIBILITY_INSTAGRAM
import app.zaxor.patches.instagram.shared.InstagramConstants.EXTENSION_FILE
import app.zaxor.patches.instagram.shared.InstagramFeatureId
import app.zaxor.patches.instagram.shared.markInstagramFeatureApplied

@Suppress("unused")
val instagramSaveDmVoiceNotesPatch = bytecodePatch(
    name = "Instagram Save DM Voice Notes",
    description = "Saves Direct Message voice messages locally into scoped audio storage. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_DM_VOICE_NOTES)
    }
}

@Suppress("unused")
val instagramBoostDmVoiceSpeedPatch = bytecodePatch(
    name = "Instagram Boost DM Voice Playback Speed",
    description = "Adds 1.25x, 1.5x, and 2.0x playback speed controls for DM voice notes. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BOOST_DM_VOICE_SPEED)
    }
}

@Suppress("unused")
val instagramSaveDmPhotosVideosPatch = bytecodePatch(
    name = "Instagram Save DM Photos & Videos",
    description = "Saves standard photos and videos shared in Direct Message conversations. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_DM_PHOTOS_VIDEOS)
    }
}

@Suppress("unused")
val instagramSaveCommentPhotosGifsPatch = bytecodePatch(
    name = "Instagram Save Comment Photos & GIFs",
    description = "Downloads photos and GIFs attached to post and Reel comments. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_COMMENT_PHOTOS_GIFS)
    }
}

@Suppress("unused")
val instagramZoomCommentPhotosFullPatch = bytecodePatch(
    name = "Instagram Zoom Comment Photos Fullscreen",
    description = "Enables pinch-to-zoom inspection on photos posted inside comments. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.ZOOM_COMMENT_PHOTOS_FULL)
    }
}

@Suppress("unused")
val instagramOpenCommentGifsFullPatch = bytecodePatch(
    name = "Instagram Open Comment GIFs Fullscreen",
    description = "Expands comment GIF attachments into a full-screen viewer. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OPEN_COMMENT_GIFS_FULL)
    }
}

@Suppress("unused")
val instagramBackClosesCommentMediaPatch = bytecodePatch(
    name = "Instagram Back Closes Comment Media",
    description = "Uses the system Back gesture to cleanly dismiss full-screen comment media. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BACK_CLOSES_COMMENT_MEDIA)
    }
}

@Suppress("unused")
val instagramLongPressMediaZoomPatch = bytecodePatch(
    name = "Instagram Long-Press Media Zoom Viewer",
    description = "Enables long-press zoom inspection on feed photos and carousels. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LONG_PRESS_MEDIA_ZOOM)
    }
}

@Suppress("unused")
val instagramFullscreenAvatarViewerPatch = bytecodePatch(
    name = "Instagram Full-Screen Profile Avatar Viewer",
    description = "Opens high-resolution profile avatars in a full-screen viewer with 1-tap save. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FULLSCREEN_AVATAR_VIEWER)
    }
}

@Suppress("unused")
val instagramHighestResPhotoLoaderPatch = bytecodePatch(
    name = "Instagram Highest-Resolution Photo Loader",
    description = "Requests maximum available photo resolution across feed and profile grids. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.HIGHEST_RES_PHOTO_LOADER)
    }
}

@Suppress("unused")
val instagramExternalDownloaderHandoffPatch = bytecodePatch(
    name = "Instagram External Media Downloader Handoff",
    description = "Forwards clean media URLs directly to external downloaders such as Seal or yt-dlp. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXTERNAL_DOWNLOADER_HANDOFF)
    }
}

@Suppress("unused")
val instagramPreserveExifOnDownloadPatch = bytecodePatch(
    name = "Instagram Preserve EXIF GPS on Downloads",
    description = "Retains original EXIF metadata when archiving downloaded photos locally. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.PRESERVE_EXIF_ON_DOWNLOAD)
    }
}

@Suppress("unused")
val instagramBatchCarouselMediaSaverPatch = bytecodePatch(
    name = "Instagram Batch Carousel Media Saver",
    description = "Downloads every photo and video in a multi-slide Carousel post in one batch. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.BATCH_CAROUSEL_MEDIA_SAVER)
    }
}

@Suppress("unused")
val instagramFullHighlightArchiverPatch = bytecodePatch(
    name = "Instagram Full Story Highlight Archiver",
    description = "Archives an entire profile Story Highlight collection into a dedicated folder. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.FULL_HIGHLIGHT_ARCHIVER)
    }
}

@Suppress("unused")
val instagramSaveInstantsToGalleryPatch = bytecodePatch(
    name = "Instagram Save Instants to Device Gallery",
    description = "Exports incoming Instants photos and clips directly to Pictures/InstagramX0R. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.SAVE_INSTANTS_TO_GALLERY)
    }
}

@Suppress("unused")
val instagramUploadInstantsFromGalleryPatch = bytecodePatch(
    name = "Instagram Upload Instants From Gallery",
    description = "Allows selecting existing gallery photos and videos when posting Instants. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.UPLOAD_INSTANTS_FROM_GALLERY)
    }
}

@Suppress("unused")
val instagramKeepHdrPhotoUploadsPatch = bytecodePatch(
    name = "Instagram Keep HDR on Photo Uploads",
    description = "Preserves HDR gain maps and wide color gamut when uploading photos. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_HDR_PHOTO_UPLOADS)
    }
}

@Suppress("unused")
val instagramKeepHdrVideoUploadsPatch = bytecodePatch(
    name = "Instagram Keep HDR on Video Uploads",
    description = "Preserves 10-bit HDR color metadata when uploading Reels and Stories. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.KEEP_HDR_VIDEO_UPLOADS)
    }
}

@Suppress("unused")
val instagramOfflineGridPlanner3x3Patch = bytecodePatch(
    name = "Instagram Offline 3x3 Profile Grid Planner",
    description = "Previews up to 9 local photos on an offline 3-column profile grid before publishing. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.OFFLINE_GRID_PLANNER_3X3)
    }
}

@Suppress("unused")
val instagramExtractReelsAudioM4aPatch = bytecodePatch(
    name = "Instagram Extract Reels Audio to M4A",
    description = "Extracts standalone audio tracks from Reels into Music/InstagramX0R. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXTRACT_REELS_AUDIO_M4A)
    }
}

@Suppress("unused")
val instagramCopyReelsClosedCaptionsPatch = bytecodePatch(
    name = "Instagram Copy Reels Closed Captions",
    description = "Copies live Closed Captions text from Reels to the clipboard in 1 tap. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.COPY_REELS_CLOSED_CAPTIONS)
    }
}

@Suppress("unused")
val instagramUnlimitedLocalDmPinningPatch = bytecodePatch(
    name = "Instagram Unlimited Local DM Chat Pinning",
    description = "Maintains an unlimited local pinned-threads list inside Aurora Hub. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.UNLIMITED_LOCAL_DM_PINNING)
    }
}

@Suppress("unused")
val instagramDmMessageBookmarkVaultPatch = bytecodePatch(
    name = "Instagram DM Message Bookmark Vault",
    description = "Bookmarks important DM snippets locally for instant offline lookup. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.DM_MESSAGE_BOOKMARK_VAULT)
    }
}

@Suppress("unused")
val instagramLocalDmRemindersSchedulerPatch = bytecodePatch(
    name = "Instagram Local DM Reminders Scheduler",
    description = "Schedules local Android reminder notifications for follow-up DMs and posts. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.LOCAL_DM_REMINDERS_SCHEDULER)
    }
}

@Suppress("unused")
val instagramExportSavedPostsMdPatch = bytecodePatch(
    name = "Instagram Export Saved Posts to Markdown",
    description = "Exports saved post links and captions to clean offline JSON/Markdown backups. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.EXPORT_SAVED_POSTS_MD)
    }
}

@Suppress("unused")
val instagramCenterChatHeaderNamesPatch = bytecodePatch(
    name = "Instagram Center Contact Names in Chats",
    description = "Centers conversation titles cleanly inside Direct Message headers. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.CENTER_CHAT_HEADER_NAMES)
    }
}

@Suppress("unused")
val instagramCompactActiveNowStripPatch = bytecodePatch(
    name = "Instagram Compact Active Now Strip",
    description = "Compacts the Active Now avatar row in Direct Messages for cleaner vertical space. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.COMPACT_ACTIVE_NOW_STRIP)
    }
}

@Suppress("unused")
val instagramMarkViewOnceBadgesPatch = bytecodePatch(
    name = "Instagram Mark View-Once Media Badges",
    description = "Highlights one-time photos and videos clearly inside Direct Message threads. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_APPEARANCE)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.MARK_VIEW_ONCE_BADGES)
    }
}

@Suppress("unused")
val instagramCopyLinksFromChatButtonsPatch = bytecodePatch(
    name = "Instagram Copy Direct Links From Chat Buttons",
    description = "Adds quick clean-link copying directly from shared chat card buttons. [Off by default, toggle live in Aurora Hub]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_INSTAGRAM)
    category(CATEGORY_STUDIOS)
    dependsOn(instagramSettingsHubPatch)
    extendWith(EXTENSION_FILE)
    execute {
        markInstagramFeatureApplied(InstagramFeatureId.COPY_LINKS_FROM_CHAT_BUTTONS)
    }
}
