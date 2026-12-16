/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6239
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.feed.glassbadges

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.feedcards.feedVideoCardsHookPatch
import app.morphe.patches.youtube.utils.patch.PatchList.GLASS_THUMBNAIL_BADGES
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.setExtensionIsPatchIncluded

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/GlassThumbnailBadgesPatch;"

@Suppress("unused")
val glassThumbnailBadgesPatch = bytecodePatch(
    name = GLASS_THUMBNAIL_BADGES.title,
    description = GLASS_THUMBNAIL_BADGES.summary,
) {
    dependsOn(sharedExtensionPatch, settingsPatch, feedVideoCardsHookPatch)

    compatibleWith(COMPATIBILITY_YOUTUBE)

    execute {
        addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: GLASS_THUMBNAIL_BADGES"), GLASS_THUMBNAIL_BADGES)
        setExtensionIsPatchIncluded(EXTENSION_CLASS)
    }
}
