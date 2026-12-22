/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches/pull/6402
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to this code.
 * Modified by lavin33, 2026-12-04.
 */

package app.morphe.patches.music.layout.viewcount

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patches.music.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE_MUSIC
import app.morphe.patches.music.utils.extension.sharedExtensionPatch
import app.morphe.patches.music.utils.settings.CategoryType
import app.morphe.patches.music.utils.settings.addSwitchPreference
import app.morphe.patches.music.utils.settings.settingsPatch
import app.morphe.patches.music.video.information.videoIdHook
import app.morphe.patches.music.video.information.videoInformationPatch
import app.morphe.util.Utils.printWarn
import app.morphe.util.doRecursively
import org.w3c.dom.Element

private const val EXTENSION_CLASS =
    "Lapp/morphe/extension/music/patches/PlayerViewCountPatch;"

private const val VIEW_COUNT_VIEW_TAG =
    "app.morphe.extension.music.patches.PlayerViewCountView"

private const val ACTION_BAR_ID = "@id/video_action_bar"

/**
 * If a player layout got the view of the count. Older versions have no action bar in the player.
 */
private var playerHasActionBar = false

/**
 * Adds the view of the count beside the action bar of the player. A server flag on 9.39+ can inflate the
 * deferred watch_while_layout_player instead of watch_while_layout, so both get the view.
 */
private val playerViewCountResourcePatch = resourcePatch {
    execute {
        listOf("watch_while_layout.xml", "watch_while_layout_player.xml").forEach { name ->
            val path = "res/layout/$name"
            if (!get(path).exists()) return@forEach

            document(path).use { layout ->
                var actionBar: Element? = null
                layout.doRecursively { node ->
                    if (actionBar == null && node is Element && node.getAttribute("android:id") == ACTION_BAR_ID) {
                        actionBar = node
                    }
                }
                val bar = actionBar ?: return@use

                // The view is never shown itself, and finds the action bar in its parent.
                val view = layout.createElement(VIEW_COUNT_VIEW_TAG).apply {
                    setAttribute("android:layout_width", "0dp")
                    setAttribute("android:layout_height", "0dp")
                    setAttribute("android:visibility", "gone")
                }
                bar.parentNode.insertBefore(view, bar.nextSibling)
                playerHasActionBar = true
            }
        }
    }
}

@Suppress("unused")
val playerViewCountPatch = bytecodePatch(
    name = "Player view count",
    description = "Adds an option to show the view count of the song or video before the like button of the player.",
) {
    compatibleWith(COMPATIBILITY_YOUTUBE_MUSIC)

    dependsOn(
        sharedExtensionPatch,
        settingsPatch,
        videoInformationPatch,
        playerViewCountResourcePatch,
    )

    execute {
        // The app is left unchanged, and gets no setting, without the action bar that shows the count.
        if (!playerHasActionBar) {
            printWarn(
                "Player view count: the player of ${packageMetadata.versionName} has no action bar. Skipping it."
            )
            return@execute
        }

        videoIdHook("$EXTENSION_CLASS->newVideoLoaded(Ljava/lang/String;)V")

        addSwitchPreference(CategoryType.PLAYER, "morphe_music_player_view_count", "false")
    }
}
