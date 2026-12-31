/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/main/kotlin/app/zaxor/patches/instagram/power/InstagramAtomicDmAndMediaPatches.kt
// Kotlin / Morphe Patcher / 29 Atomic Instagram DM, Downloader, Zoom & Creator patches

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

