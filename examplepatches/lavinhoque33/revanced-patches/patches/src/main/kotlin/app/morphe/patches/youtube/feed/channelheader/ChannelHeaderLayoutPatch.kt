/*
 * Copyright (C) 2026 lavinhoque33
 * Licensed under the GNU General Public License v3.0.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.youtube.feed.channelheader

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.compatibility.Constants.YOUTUBE_PACKAGE_NAME
import app.morphe.patches.youtube.utils.extension.sharedExtensionPatch
import app.morphe.patches.youtube.utils.patch.PatchList.CLASSIC_CHANNEL_HEADER
import app.morphe.patches.youtube.utils.playservice.is_21_49_or_greater
import app.morphe.patches.youtube.utils.playservice.versionCheckPatch
import app.morphe.patches.youtube.utils.proto.elementProtoParserHookPatch
import app.morphe.patches.youtube.utils.proto.hookElement
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.util.Utils.printWarn

private const val EXTENSION_CLASS = "Lapp/morphe/extension/youtube/patches/feed/ChannelHeaderLayoutPatch;"

@Suppress("unused")
val channelHeaderLayoutPatch = bytecodePatch(
    name = CLASSIC_CHANNEL_HEADER.title,
    description = CLASSIC_CHANNEL_HEADER.summary,
) {
    dependsOn(sharedExtensionPatch, versionCheckPatch, settingsPatch, elementProtoParserHookPatch)
    val minimumTarget = AppTarget(version = "21.49.00", minSdk = 29)
    compatibleWith(
        Compatibility(
            name = "YouTube",
            packageName = YOUTUBE_PACKAGE_NAME,
            targets = COMPATIBILITY_YOUTUBE.targets.orEmpty().filter { it >= minimumTarget },
        )
    )

    execute {
        if (!is_21_49_or_greater) {
            printWarn("Classic channel header: YouTube 21.49 or later is required; keeping the stock header.")
            return@execute
        }

        hookElement("$EXTENSION_CLASS->onElementLoaded([B)[B")
        addPreference(arrayOf("PREFERENCE_SCREEN: FEED", "SETTINGS: CLASSIC_CHANNEL_HEADER"), CLASSIC_CHANNEL_HEADER)
    }
}
