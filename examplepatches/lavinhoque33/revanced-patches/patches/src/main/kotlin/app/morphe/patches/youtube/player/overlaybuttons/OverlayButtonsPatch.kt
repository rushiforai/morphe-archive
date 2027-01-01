/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * Original hard forked code:
 * https://github.com/ReVanced/revanced-patches/commit/724e6d61b2ecd868c1a9a37d465a688e83a74799
 *
 * See the included NOTICE file for GPLv3 Section 7 terms that apply to Morphe contributions.
 *
 * Modified by lavinhoque33, 2026-10-21.
 * Modified by lavinhoque33, 2026-12-04.
 * Modified by lavinhoque33, 2026-12-11.
 * Modified by lavin33, 2026-12-04
 */

/*
 * Copyright (C) 2022-2026 anddea
 *
 * This file is part of the revanced-patches project:
 * https://github.com/anddea/revanced-patches
 *
 * Original author(s):
 * - anddea (https://github.com/anddea)
 * - Francesco Marastoni (https://github.com/Francesco146)
 * - Hoàng Gia Bảo (https://github.com/YT-Advanced)
 * - inotia00 (https://github.com/inotia00)
 * - lavinhoque33 (https://github.com/lavinhoque33)
 * - MondayNitro (https://github.com/MondayNitro)
 * - rufusin (https://github.com/rufusin)
 *
 * Licensed under the GNU General Public License v3.0.
 *
 * Modified by lavinhoque33, 2026-11-30.
 *
 * ------------------------------------------------------------------------
 * GPLv3 Section 7 – Additional Terms & Attribution Requirements
 * ------------------------------------------------------------------------
 *
 * This file contains substantial original work by the author(s) listed above.
 *
 * In accordance with Section 7 of the GNU General Public License v3.0,
 * the following additional terms apply to this file:
 *
 * 1. Source Credit Preservation (Section 7(b)): This specific copyright notice
 *    and the list of original authors above must be preserved in any copy
 *    or derivative work. You may add your own copyright notice below it,
 *    but you may not remove the original one.
 *
 * 2. Origin & Modification Marking (Section 7(c)): Modified versions must be
 *    clearly marked as such (e.g., by adding a "Modified by" line or a new
 *    copyright notice) and must not be misrepresented as the original work.
 *
 * 3. Version Control Attribution (Section 7(b)): Any ports or substantial
 *    modifications must retain historical authorship credit in version control
 *    systems (e.g., Git), listing original author(s) appropriately and
 *    modifiers as committers or co-authors.
 *
 * 4. User Interface Attribution (Section 7(b)): Any works containing or
 *    derived from this material must maintain a visible credit or
 *    acknowledgment to the original author(s) within the application's
 *    user interface (e.g., in an "About" or "Credits" section).
 */

package app.morphe.patches.youtube.player.overlaybuttons

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ResourcePatchContext
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import app.morphe.patcher.util.findFreeRegister
import app.morphe.patcher.util.getReference
import app.morphe.patcher.util.smali.ExternalLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patches.shared.mapping.ResourceType
import app.morphe.patches.shared.mapping.hasResourceId
import app.morphe.patches.youtube.player.icons.PLAYER_ICONS_RESOURCE_DIRECTORY
import app.morphe.patches.youtube.player.icons.copyPlayerIconStyles
import app.morphe.patches.youtube.player.icons.shortsClearScreenIconResourcePatch
import app.morphe.patches.youtube.utils.compatibility.Constants.COMPATIBILITY_YOUTUBE
import app.morphe.patches.youtube.utils.dismiss.dismissPlayerHookPatch
import app.morphe.patches.youtube.utils.dismiss.hookDismissObserver
import app.morphe.patches.youtube.utils.extension.Constants.OVERLAY_BUTTONS_PATH
import app.morphe.patches.youtube.utils.extension.Constants.UTILS_PATH
import app.morphe.patches.youtube.utils.fix.bottomui.cfBottomUIPatch
import app.morphe.patches.youtube.utils.patch.PatchList.OVERLAY_BUTTONS
import app.morphe.patches.youtube.utils.pip.pipStateHookPatch
import app.morphe.patches.youtube.utils.playercontrols.injectControl
import app.morphe.patches.youtube.utils.playercontrols.onTopControlsInflated
import app.morphe.patches.youtube.utils.playercontrols.playerControlsPatch
import app.morphe.patches.youtube.utils.playlist.playlistPatch
import app.morphe.patches.youtube.utils.playservice.is_21_13_or_greater
import app.morphe.patches.youtube.utils.resource.ORIGINAL_ICON_PREFIX
import app.morphe.patches.youtube.utils.resource.copyBundledFileAs
import app.morphe.patches.youtube.utils.resource.hasAppIcon
import app.morphe.patches.youtube.utils.resource.replaceAppIcon
import app.morphe.patches.youtube.utils.resourceid.sharedResourceIdPatch
import app.morphe.patches.youtube.utils.seekbarFingerprint
import app.morphe.patches.youtube.utils.seekbarOnDrawFingerprint
import app.morphe.patches.youtube.utils.settings.ResourceUtils.addPreference
import app.morphe.patches.youtube.utils.settings.settingsPatch
import app.morphe.patches.youtube.utils.sponsorblock.rectangleFieldInvalidatorFingerprint
import app.morphe.patches.youtube.general.startpage.IntentActionFingerprint
import app.morphe.patches.youtube.general.startpage.IntentResolverFingerprint
import app.morphe.patches.youtube.video.information.playerStatusOverrideHook
import app.morphe.patches.youtube.video.information.videoEndMethod
import app.morphe.patches.youtube.video.information.hookVideoInformation
import app.morphe.patches.youtube.video.information.videoInformationPatch
import app.morphe.patches.youtube.video.information.videoTimeHook
import app.morphe.util.ResourceGroup
import app.morphe.util.Utils.printWarn
import app.morphe.util.copyResources
import app.morphe.util.doRecursively
import app.morphe.util.findElementByAttributeValue
import app.morphe.util.fingerprint.methodOrThrow
import app.morphe.util.indexOfFirstInstructionOrThrow
import app.morphe.util.indexOfFirstInstructionReversed
import app.morphe.util.indexOfFirstInstructionReversedOrThrow
import app.morphe.util.inputStreamFromBundledResourceOrThrow
import app.morphe.util.setExtensionIsPatchIncluded
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import org.w3c.dom.Element

private const val EXTENSION_ALWAYS_REPEAT_CLASS_DESCRIPTOR =
    "$UTILS_PATH/AlwaysRepeatPatch;"
private const val EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR =
    "$OVERLAY_BUTTONS_PATH/LoopSegmentButton;"

private val overlayButtonsBytecodePatch = bytecodePatch(
    description = "overlayButtonsBytecodePatch"
) {
    dependsOn(
        dismissPlayerHookPatch,
        videoInformationPatch,
    )

    execute {

        // region patch for always repeat

        // The launcher of the hold gesture offers always repeat only when these hooks are in the app.
        setExtensionIsPatchIncluded(EXTENSION_ALWAYS_REPEAT_CLASS_DESCRIPTOR)

        if (!is_21_13_or_greater) videoEndMethod.apply {
            addInstructionsWithLabels(
                0, """
                    invoke-static {}, $EXTENSION_ALWAYS_REPEAT_CLASS_DESCRIPTOR->alwaysRepeat()Z
                    move-result v0
                    if-eqz v0, :end
                    return-void
                    """, ExternalLabel("end", getInstruction(0))
            )
        }

        // endregion

        // region patch for loop segment button

        hookVideoInformation("$EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->newVideoStarted(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;JZ)V")
        hookDismissObserver("$EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->onPlayerDismissed(I)V")
        videoTimeHook(EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR, "videoTimeChanged")

        if (is_21_13_or_greater) {
            // Preserve the legacy priority: an active segment loops before whole-video repeat.
            playerStatusOverrideHook(EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR, "videoEnded")
            playerStatusOverrideHook(EXTENSION_ALWAYS_REPEAT_CLASS_DESCRIPTOR, "alwaysRepeat")
        } else videoEndMethod.apply {
            addInstructionsWithLabels(
                0, """
                    invoke-static {}, $EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->videoEnded()Z
                    move-result v0
                    if-eqz v0, :end
                    return-void
                    """, ExternalLabel("end", getInstruction(0))
            )
        }

        IntentActionFingerprint.method.addHandleIntentHook()
        IntentResolverFingerprint.method.addHandleIntentHook()

        // Mark the active loop segment on the seekbar.
        val seekbarOnDrawMethod = seekbarOnDrawFingerprint.methodOrThrow(seekbarFingerprint)
        val rectangleFieldMethod = rectangleFieldInvalidatorFingerprint.match(seekbarFingerprint.second.classDef).method
        val invalidateIndex = rectangleFieldMethod.indexOfFirstInstructionReversed {
            getReference<MethodReference>()?.name == "invalidate"
        }
        val rectangleIndex = rectangleFieldMethod.indexOfFirstInstructionReversedOrThrow(invalidateIndex + 1) {
            getReference<FieldReference>()?.type == "Landroid/graphics/Rect;"
        }
        val rectangleFieldReference = rectangleFieldMethod
            .getInstruction<ReferenceInstruction>(rectangleIndex)
            .reference

        seekbarOnDrawMethod.addInstructions(
            0,
            """
                move-object/from16 v0, p0
                iget-object v1, v0, $rectangleFieldReference
                invoke-static { v1 }, $EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->setLoopBarRect(Landroid/graphics/Rect;)V
            """
        )

        val roundIndex = seekbarOnDrawMethod.indexOfFirstInstructionOrThrow {
            getReference<MethodReference>()?.name == "round"
        } + 1
        val roundRegister = seekbarOnDrawMethod
            .getInstruction<OneRegisterInstruction>(roundIndex)
            .registerA
        seekbarOnDrawMethod.addInstruction(
            roundIndex + 1,
            "invoke-static {v$roundRegister}, $EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->setLoopBarThickness(I)V"
        )

        val drawCircleIndex = seekbarOnDrawMethod.indexOfFirstInstructionReversedOrThrow {
            getReference<MethodReference>()?.name == "drawCircle"
        }
        val drawCircleInstruction = seekbarOnDrawMethod
            .getInstruction<FiveRegisterInstruction>(drawCircleIndex)
        seekbarOnDrawMethod.addInstruction(
            drawCircleIndex,
            "invoke-static {v${drawCircleInstruction.registerC}, v${drawCircleInstruction.registerE}}, " +
                    "$EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->drawLoopTimeBars(Landroid/graphics/Canvas;F)V"
        )

        // endregion

    }
}

private fun MutableMethod.addHandleIntentHook() {
    val freeRegister = findFreeRegister(0)
    addInstructions(
        0, """
            move-object/from16 v$freeRegister, p1
            invoke-static { v$freeRegister }, $EXTENSION_LOOP_SEGMENT_CLASS_DESCRIPTOR->handleIntent(Landroid/content/Intent;)V
            """
    )
}

// The layouts have the default size of the buttons and the default space below them,
// which the settings of the overlay buttons change when the player controls are inflated.
private const val DEFAULT_BOTTOM_MARGIN = "2.5dip"
private const val DEFAULT_BUTTON_SIZE = "48.0dip"

private const val ICON_WRAPPER_CLASS = "app.morphe.extension.youtube.patches.overlaybutton.OverlayIconDrawable"
private const val TOP_BUTTON_WRAPPER_CLASS = "$ICON_WRAPPER_CLASS\$TopButton"

private const val BUNDLED_ICONS_DIRECTORY = "youtube/overlaybuttons"

// The icon types, by the name of their folder. The drawables of a type end with this name, like ic_vr_thin.
private val iconTypes = listOf("bold", "rounded", "thin")

private val iconDensities = listOf("xxxhdpi", "xxhdpi", "xhdpi", "hdpi", "mdpi")

// Icons of the app that the icon type replaces, which the app's own icon stands in for when a type has no such icon.
private val appIcons = listOf(
    "ic_vr",
    "quantum_ic_fullscreen_exit_white_24",
    "quantum_ic_fullscreen_white_24",
    "yt_fill_arrow_repeat_white_24",
    "yt_outline_arrow_shuffle_black_24",
    "yt_outline_list_play_arrow_black_24",
    "yt_outline_list_play_arrow_white_24",
    "yt_outline_screen_full_exit_white_24",
    "yt_outline_screen_full_vd_theme_24",
    "yt_outline_screen_full_white_24",
    "yt_outline_screen_vertical_vd_theme_24",
)

// The icons above the player, which the icon type only replaces when the setting for it is on.
private val topButtonIcons = listOf(
    "quantum_ic_closed_caption_off_grey600_24",
    "quantum_ic_closed_caption_off_white_24",
    "quantum_ic_closed_caption_white_24",
    "yt_outline_chevron_down_white_24",
    "yt_outline_gear_white_24",
)

// Icons that only the buttons of this patch have, where the rounded icon stands in for a type without it.
private val buttonIcons = listOf(
    "revanced_copy_button",
    "revanced_copy_timestamp_button",
    "revanced_external_download_button",
    "revanced_fullscreen_video_alignment_bottom",
    "revanced_fullscreen_video_alignment_center",
    "revanced_fullscreen_video_alignment_top",
    "revanced_fullscreen_video_scale_custom",
    "revanced_fullscreen_video_scale_fit",
    "revanced_fullscreen_video_scale_stretch",
    "revanced_fullscreen_video_scale_zoom",
    "revanced_google_vot_button_activated_icon",
    "revanced_google_vot_button_icon",
    "revanced_loop_segment_button_active_icon",
    "revanced_loop_segment_button_icon",
    "revanced_loop_segment_button_start_icon",
    "revanced_play_all_button",
    "revanced_playback_speed_dialog_button",
    "revanced_volume_muted_button",
    "revanced_volume_unmuted_button",
    "revanced_vot_button_activated_icon",
    "revanced_vot_button_icon",
    "revanced_whitelist_button",
    "yt_outline_arrow_repeat_1_white_24",
    "yt_outline_arrow_shuffle_1_white_24",
)

@Suppress("unused")
val overlayButtonsPatch = resourcePatch(
    OVERLAY_BUTTONS.title,
    OVERLAY_BUTTONS.summary,
) {
    compatibleWith(COMPATIBILITY_YOUTUBE)

    dependsOn(
        overlayButtonsBytecodePatch,
        cfBottomUIPatch,
        dismissPlayerHookPatch,
        geminiButton,
        legacyOverlayButtonsPatch,
        pipStateHookPatch,
        playerControlsPatch,
        playlistPatch,
        sharedResourceIdPatch,
        settingsPatch,
        shortsClearScreenIconResourcePatch,
    )

    // The icon type, the space below and between the buttons, and the top buttons are settings of the app.
    // Only the default layout and the icons of every type are added here.
    execute {

        // Inject hooks for overlay buttons.
        setOf(
            "AlwaysRepeatButton",
            "CopyVideoUrlButton",
            "CopyVideoUrlTimestampButton",
            "ExternalDownloadButton",
            "GeminiButton",
            "GoogleVoiceOverTranslationButton",
            "LoopSegmentButton",
            "MuteVolumeButton",
            "PlayAllButton",
            "PlaybackSpeedDialogButton",
            "VoiceOverTranslationButton",
            "WhitelistButton",
        ).forEach { className ->
            injectControl("$OVERLAY_BUTTONS_PATH/${className};", false)
        }

        // Sizes the buttons and the space below them once the bottom controls are inflated.
        injectControl("$OVERLAY_BUTTONS_PATH/OverlayButtonsLayout;", false)
        onTopControlsInflated("$OVERLAY_BUTTONS_PATH/OverlayButtonsLayout;->initializeTop")

        // Copy necessary resources for the overlay buttons.
        copyResources(
            "youtube/overlaybuttons/shared",
            ResourceGroup(
                "drawable",
                "revanced_overlay_button_background.xml",
                "playlist_repeat_button.xml",
                "playlist_shuffle_button.xml",
                "revanced_gemini_copy.xml",
                "revanced_gemini_send.xml",
                "revanced_google_vot_button.xml",
                "revanced_mute_volume_button.xml",
                "revanced_loop_segment_button.xml",
                "revanced_repeat_button.xml",
                "revanced_vot_button.xml",
            )
        )

        val bottomControlsLayoutFileNames = arrayOf(
            "youtube_controls_bottom_ui_container.xml",
            "youtube_video_exploder_controls_bottom_ui_container.xml",
        )
        val hasQualityButton = bottomControlsLayoutFileNames.any { get("res/layout/$it").exists() } &&
            hasResourceId(ResourceType.ID, "fullscreen_button") &&
            hasResourceId(ResourceType.STRING, "video_quality_quick_menu_auto_toast")

        if (hasQualityButton) {
            injectControl("$OVERLAY_BUTTONS_PATH/VideoQualityDialogButton;", topControl = false)
        } else {
            printWarn("Video quality button: bottom overlay or stock quality resources are missing; keeping it hidden.")
        }

        // Only the style variants are added when the player icon style patch is included.
        // The Automatic, Thin and Bold styles keep the icons of the selected icon type.
        copyPlayerIconStyles(
            PLAYER_ICONS_RESOURCE_DIRECTORY,
            "morphe_player_speed",
            "morphe_player_volume_unmuted",
            "morphe_player_volume_muted",
            "morphe_player_download",
            // The two states of the always repeat button.
            "morphe_loop_video_button_off",
            "morphe_loop_video_button_on",
        )

        // The icons of every type, which the app picks from when it loads an icon.
        copyIconTypes()

        // Subtitle overlay layout for Gemini and Yandex transcription
        copyResources(
            "youtube/overlaybuttons/shared/host",
            ResourceGroup(
                "layout",
                "revanced_subtitle_overlay_layout.xml"
            )
        )

        // Merge XML nodes from the host to their respective XML files.
        val overlayButtonsHostLayoutFileName = "layout/youtube_controls_bottom_ui_container.xml"

        bottomControlsLayoutFileNames.forEach { xmlFile ->
            val targetXml = get("res/layout/$xmlFile")
            if (targetXml.exists()) {
                // YouTube 21.39 migrated these layouts to androidx.constraintlayout.widget.ConstraintLayout,
                // so merge into the target's root element whatever its tag is.
                document(
                    inputStreamFromBundledResourceOrThrow(
                        "youtube/overlaybuttons/shared/host",
                        overlayButtonsHostLayoutFileName,
                    )
                ).use { hostDocument ->
                    document("res/layout/$xmlFile").use { targetDocument ->
                        val hostNodes = hostDocument.documentElement.childNodes
                        for (index in 0 until hostNodes.length) {
                            val node = hostNodes.item(index).cloneNode(true)
                            if (xmlFile == "youtube_controls_bottom_ui_container.xml" && node.nodeName == "Space") {
                                continue
                            }
                            targetDocument.adoptNode(node)
                            targetDocument.documentElement.appendChild(node)
                        }
                    }
                }
            }
        }

        // Fullscreen layouts are shared by both player styles. Give the old container its
        // own copies so its button can follow patch options without changing modern controls.
        val legacyFullscreenLayouts = listOf(
            "youtube_controls_fullscreen_button.xml",
            "youtube_controls_cf_fullscreen_button.xml",
        ).filter { get("res/layout/$it").exists() }.associateWith { "revanced_legacy_$it" }
        legacyFullscreenLayouts.forEach { (source, target) ->
            get("res/layout/$source").copyTo(get("res/layout/$target"), overwrite = true)
        }

        (bottomControlsLayoutFileNames.toList() + legacyFullscreenLayouts.values).forEach { xmlFile ->
            val targetXml = get("res/layout/$xmlFile")
            if (targetXml.exists()) {
                document("res/layout/$xmlFile").use { document ->
                    document.doRecursively loop@{ node ->
                        if (node !is Element) return@loop

                        val isLegacyLayout = xmlFile == "youtube_controls_bottom_ui_container.xml" ||
                            xmlFile in legacyFullscreenLayouts.values
                        if (xmlFile == "youtube_controls_bottom_ui_container.xml") {
                            val layout = node.getAttribute("android:layout")
                            legacyFullscreenLayouts["${layout.removePrefix("@layout/")}.xml"]?.let {
                                node.setAttribute("android:layout", "@layout/${it.removeSuffix(".xml")}")
                            }
                        }

                        val id = node.getAttribute("android:id")
                        // Only the modern fullscreen control retains YouTube's native dimensions.
                        val isNativeFullscreenButton = id == "@id/fullscreen_button" ||
                            id == "@+id/fullscreen_button" ||
                            id == "@id/youtube_controls_fullscreen_button_stub" ||
                            id == "@+id/youtube_controls_fullscreen_button_stub"

                        // Change the relationship between buttons
                        node.getAttributeNode("yt:layout_constraintRight_toLeftOf")
                            ?.let { attribute ->
                                if (attribute.textContent == "@id/fullscreen_button" &&
                                    !isNativeFullscreenButton) {
                                    // The modern row can move above the timestamps. Keep native controls
                                    // tied to its inline reservation rather than the scroll view itself.
                                    attribute.textContent = if (isLegacyLayout) {
                                        "@+id/revanced_overlay_buttons_scroll_view"
                                    } else {
                                        "@+id/revanced_overlay_buttons_anchor"
                                    }
                                }
                            }

                        // YouTube 21.x re-anchors the bottom controls (time bar reference, timestamps,
                        // fullscreen button) to the top of metapanel_container_holder at runtime.
                        // Moving the holder onto the bottom margin view, which itself sits on the time
                        // bar reference, forms a constraint cycle and the whole row floats above the seekbar.
                        val isMetapanelHolder = id == "@id/metapanel_container_holder" ||
                            id == "@+id/metapanel_container_holder"
                        node.getAttributeNode("yt:layout_constraintBottom_toTopOf")
                            ?.let { attribute ->
                                if (attribute.textContent == "@id/quick_actions_container" &&
                                    (!isNativeFullscreenButton || isLegacyLayout) &&
                                    !isMetapanelHolder) {
                                    attribute.textContent =
                                        "@+id/revanced_overlay_buttons_bottom_margin"
                                }
                            }

                        val (height, width) = Pair(
                            node.getAttribute("android:layout_height"),
                            node.getAttribute("android:layout_width")
                        )
                        val (heightIsNotZero, widthIsNotZero) = Pair(
                            height != "0.0dip",
                            width != "0.0dip",
                        )

                        val isButton = if (isNativeFullscreenButton) {
                            isLegacyLayout
                        } else {
                            id.endsWith("_button") && id != "@id/multiview_button"
                        }
                        val isExploderLayout =
                            xmlFile == "youtube_video_exploder_controls_bottom_ui_container.xml"

                        // Background circles belong only to the modern player layout.
                        if (!isExploderLayout && node.getAttribute("android:background") ==
                            "@drawable/revanced_overlay_button_background") {
                            node.setAttribute("android:background", "@null")
                        }

                        // The old layout uses its own row of buttons. Sharing the scroll container
                        // also preserves portrait/landscape button limits.
                        if (!isExploderLayout && id == "@+id/revanced_overlay_buttons_scroll_view") {
                            node.setAttribute("android:layout_height", DEFAULT_BUTTON_SIZE)
                            node.setAttribute("android:tag", "morphe_legacy_overlay")
                        }

                        if (isButton) {
                            node.setAttribute("android:paddingBottom", "12.0dip")
                            node.setAttribute("android:paddingTop", "12.0dip")
                            if (heightIsNotZero && widthIsNotZero) {
                                node.setAttribute("android:layout_height", DEFAULT_BUTTON_SIZE)
                                node.setAttribute("android:layout_width", DEFAULT_BUTTON_SIZE)
                            }
                        }

                        if (isExploderLayout && (id == "@+id/revanced_overlay_buttons_scroll_view" ||
                                    id == "@id/timestamps_container" ||
                                    id == "@id/time_bar_chapter_title_container")) {
                            node.removeAttribute("yt:layout_constraintBottom_toTopOf")
                            node.setAttribute("yt:layout_constraintTop_toTopOf", "@id/fullscreen_button")
                            node.setAttribute("yt:layout_constraintBottom_toBottomOf", "@id/fullscreen_button")
                            node.setAttribute("android:layout_height", "0.0dip")
                            node.setAttribute("android:paddingTop", "0.0dip")
                            node.setAttribute("android:paddingBottom", "0.0dip")
                            node.setAttribute("android:tag", "morphe_modern_overlay")
                        }

                        if (isExploderLayout) {
                            when (id) {
                                "@id/time_bar_entry_point_tap_container" ->
                                    node.setAttribute("android:paddingTop", "0.0dip")
                                "@id/time_bar_chapter_title", "@id/time_bar_timeline_title" -> {
                                    node.setAttribute("android:layout_marginBottom", "0.0dip")
                                    node.setAttribute("android:layout_gravity", "center_vertical")
                                }
                            }
                        }

                        if (id.equals("@+id/revanced_overlay_buttons_bottom_margin")) {
                            node.setAttribute("android:layout_height", DEFAULT_BOTTOM_MARGIN)
                        } else if (id.equals("@id/time_bar_reference_view")) {
                            node.setAttribute(
                                "yt:layout_constraintBottom_toTopOf",
                                "@id/quick_actions_container"
                            )
                        }
                    }

                    if (xmlFile in bottomControlsLayoutFileNames) {
                        // Keep the native fullscreen control last in bottom-controls containers.
                        val fullscreenButton = document.childNodes.findElementByAttributeValue(
                            "android:id",
                            "@id/fullscreen_button",
                        ) ?: document.childNodes.findElementByAttributeValue(
                            "android:id",
                            "@+id/fullscreen_button",
                        )
                        fullscreenButton?.let(document.documentElement::appendChild)
                    }
                }
            }
        }

        // region add settings

        addPreference(
            arrayOf(
                "PREFERENCE_SCREEN: PLAYER",
                "PREFERENCE_SCREENS: PLAYER_BUTTONS",
                "SETTINGS: OVERLAY_BUTTONS"
            ),
            OVERLAY_BUTTONS
        )

        if (hasQualityButton) {
            addPreference(arrayOf("SETTINGS: OVERLAY_VIDEO_QUALITY_BUTTON"))
        }

        // endregion

    }

    // The wrappers go in last, in place of every icon that another patch copied meanwhile.
    finalize {
        wrapIcons()
    }
}

/**
 * Copies the icons of every icon type, as drawables with the name of the type at the end.
 */
private fun ResourcePatchContext.copyIconTypes() {
    val topIcons = topButtonIcons.filter { hasAppIcon(it) }

    (appIcons + topIcons + buttonIcons).forEach { iconName ->
        iconTypes.forEach { type ->
            val directory = "$BUNDLED_ICONS_DIRECTORY/$type"

            copyBundledFileAs(directory, "drawable/$iconName.xml", "res/drawable/${iconName}_$type.xml")
            iconDensities.forEach { density ->
                copyBundledFileAs(
                    directory,
                    "drawable-$density/$iconName.png",
                    "res/drawable-$density/${iconName}_$type.png",
                )
            }
        }
    }
}

/**
 * Replaces the icons of the app and of the buttons with wrappers that load the icon of the selected icon type.
 * An icon of the app is kept for the types that do not have it, and so is the rounded icon of a button.
 */
private fun ResourcePatchContext.wrapIcons() {
    appIcons.forEach { replaceAppIcon(it, iconWrapper(it, "$ORIGINAL_ICON_PREFIX$it", ICON_WRAPPER_CLASS)) }
    topButtonIcons.forEach {
        replaceAppIcon(it, iconWrapper(it, "$ORIGINAL_ICON_PREFIX$it", TOP_BUTTON_WRAPPER_CLASS))
    }

    buttonIcons.forEach { get("res/drawable/$it.xml").writeText(iconWrapper(it, "${it}_rounded", ICON_WRAPPER_CLASS)) }
}

private fun iconWrapper(iconName: String, fallbackName: String, wrapperClass: String) = """
    <?xml version="1.0" encoding="utf-8"?>
    <drawable xmlns:android="http://schemas.android.com/apk/res/android"
        class="$wrapperClass"
        android:name="$iconName"
        android:drawable="@drawable/$fallbackName" />
""".trimIndent()
