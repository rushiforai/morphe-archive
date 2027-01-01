package com.rov3r.patches.vsco

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private const val EXTENSION_CLASS =
    "Lcom/rov3r/extension/vsco/DownloadPostsPatch;"
private const val SETTINGS_EXTENSION_CLASS =
    "Lcom/rov3r/extension/vsco/PatchSettings;"
private const val PROFILE_EXTENSION_CLASS =
    "Lcom/rov3r/extension/vsco/ProfilePhotoPatch;"

private const val DOWNLOAD_VIEW =
    "com.rov3r.extension.vsco.MorpheDownloadButton"
private const val INITIALIZER_VIEW =
    "com.rov3r.extension.vsco.PatchInitializerView"

private fun insertBeforeViewWithId(xml: String, id: String, view: String): String {
    val idMatch = Regex("android:id\\s*=\\s*\"@\\+?id/$id\"").find(xml)
        ?: error("Could not find @$id in VSCO layout")
    val viewStart = xml.lastIndexOf('<', idMatch.range.first)
    check(viewStart >= 0) { "Could not locate the start of @$id" }
    return xml.substring(0, viewStart) + view + "\n    " + xml.substring(viewStart)
}

private fun insertAfterViewWithId(xml: String, id: String, view: String): String {
    val idMatch = Regex("android:id\\s*=\\s*\"@\\+?id/$id\"").find(xml)
        ?: error("Could not find @$id in VSCO layout")
    val viewEnd = xml.indexOf("/>", idMatch.range.last) + 2
    check(viewEnd > 1) { "Could not locate the end of @$id" }
    return xml.substring(0, viewEnd) + "\n" + view + xml.substring(viewEnd)
}

private fun addFeedDownloadButton(
    xml: String,
    favoriteId: String,
    buttonId: String
): String {
    if (xml.contains("@+id/$buttonId")) return xml
    val spacerConstraint = Regex(
        "(app:layout_constraint(?:Right_toLeftOf|End_toStartOf))" +
            "\\s*=\\s*\"@\\+?id/$favoriteId\""
    )
    val constraintName = spacerConstraint.find(xml)?.groupValues?.get(1)
        ?: error("Could not find the feed spacer before @$favoriteId")
    val rewired = spacerConstraint.replaceFirst(
        xml,
        "$constraintName=\"@id/$buttonId\""
    )
    val button = """
        <$DOWNLOAD_VIEW
            android:id="@+id/$buttonId"
            android:layout_width="@dimen/media_inline_icon_wrapper"
            android:layout_height="@dimen/media_inline_icon_wrapper"
            android:layout_marginRight="@dimen/ds_dimen_xs"
            android:background="@android:color/transparent"
            android:contentDescription="Download post"
            android:padding="10dp"
            android:scaleType="centerInside"
            android:src="@drawable/morphe_vsco_download"
            app:layout_constraintBottom_toBottomOf="@id/$favoriteId"
            $constraintName="@id/$favoriteId"
            app:layout_constraintTop_toTopOf="@id/$favoriteId"/>
    """.trimIndent()
    return insertBeforeViewWithId(rewired, favoriteId, button)
}

private fun addDetailDownloadButton(xml: String): String {
    val buttonId = "morphe_vsco_detail_download_button"
    if (xml.contains("@+id/$buttonId")) return xml
    val button = """
                <$DOWNLOAD_VIEW
                    android:id="@+id/$buttonId"
                    android:layout_width="@dimen/header_icon_wrapper"
                    android:layout_height="@dimen/header_icon_wrapper"
                    android:background="@android:color/transparent"
                    android:contentDescription="Download post"
                    android:padding="18dp"
                    android:scaleType="centerInside"
                    android:src="@drawable/morphe_vsco_download"/>
    """.trimIndent()
    return insertAfterViewWithId(xml, "detail_view_forward_button", button)
}

private fun addPreferenceInitializer(xml: String, targetId: String): String {
    val tag = "rov3r_vsco_initializer_$targetId"
    if (xml.contains("android:tag=\"$tag\"")) return xml
    val marker = """
        <$INITIALIZER_VIEW
            android:tag="$tag"
            android:layout_width="0dp"
            android:layout_height="0dp"/>
    """.trimIndent()
    return insertBeforeViewWithId(xml, targetId, marker)
}

/** Installs the media-action icons consumed by the injected extension. */
private val mediaIconResourcePatch = resourcePatch {
    execute {
        get("res/drawable/morphe_vsco_download.xml", copy = false).writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
                <path
                    android:fillColor="@color/ds_color_primary"
                    android:fillType="evenOdd"
                    android:pathData="M5,18L5,21L19,21L19,18L21,18L21,23L3,23L3,18L5,18ZM13,1L13,14.168L17.293,9.876L18.707,11.29L12,17.997L5.293,11.29L6.707,9.876L11,14.168L11,1L13,1Z" />
            </vector>
            """.trimIndent()
        )
        get("res/drawable/morphe_vsco_copy.xml", copy = false).writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
                <path
                    android:fillColor="@color/ds_color_primary"
                    android:pathData="M16,1L4,1C2.9,1 2,1.9 2,3L2,17L4,17L4,3L16,3L16,1ZM19,5L8,5C6.9,5 6,5.9 6,7L6,21C6,22.1 6.9,23 8,23L19,23C20.1,23 21,22.1 21,21L21,7C21,5.9 20.1,5 19,5ZM19,21L8,21L8,7L19,7L19,21Z" />
            </vector>
            """.trimIndent()
        )
        get("res/drawable/morphe_vsco_share.xml", copy = false).writeText(
            """
            <?xml version="1.0" encoding="utf-8"?>
            <vector xmlns:android="http://schemas.android.com/apk/res/android"
                android:width="24dp"
                android:height="24dp"
                android:viewportWidth="24"
                android:viewportHeight="24">
                <path
                    android:fillColor="@color/ds_color_primary"
                    android:pathData="M18,16.08C17.24,16.08 16.56,16.38 16.04,16.85L8.91,12.7C8.96,12.47 9,12.24 9,12C9,11.76 8.96,11.53 8.91,11.3L15.96,7.19C16.5,7.69 17.21,8 18,8C19.66,8 21,6.66 21,5C21,3.34 19.66,2 18,2C16.34,2 15,3.34 15,5C15,5.24 15.04,5.47 15.09,5.7L8.04,9.81C7.5,9.31 6.79,9 6,9C4.34,9 3,10.34 3,12C3,13.66 4.34,15 6,15C6.79,15 7.5,14.69 8.04,14.19L15.16,18.35C15.11,18.56 15.08,18.78 15.08,19C15.08,20.61 16.39,21.92 18,21.92C19.61,21.92 20.92,20.61 20.92,19C20.92,17.39 19.61,16.08 18,16.08Z" />
            </vector>
            """.trimIndent()
        )
    }
}

/** Download controls are injected only when Download posts is selected. */
private val downloadLayoutPatch = resourcePatch {
    dependsOn(mediaIconResourcePatch)

    execute {
        fun patchRequiredLayout(path: String, transform: (String) -> String) {
            val layout = get(path, copy = false)
            val original = layout.readText()
            val updated = transform(original)
            check(updated != original || original.contains(DOWNLOAD_VIEW)) {
                "No pre-render changes were applied to $path"
            }
            layout.writeText(updated)
        }

        patchRequiredLayout("res/layout/image_model_item_with_interactions.xml") {
            addFeedDownloadButton(
                it,
                "image_item_favorite_button",
                "morphe_vsco_feed_image_download_button"
            )
        }
        patchRequiredLayout("res/layout/video_model_item_with_interactions.xml") {
            addFeedDownloadButton(
                it,
                "video_item_favorite_button",
                "morphe_vsco_feed_video_download_button"
            )
        }
        patchRequiredLayout("res/layout/media_detail_view.xml", ::addDetailDownloadButton)
        patchRequiredLayout("res/layout/video_detail_view.xml", ::addDetailDownloadButton)
    }
}

/** One shared settings entry and pre-draw initialization, irrespective of selection. */
private val settingsResourcePatch = resourcePatch {
    execute {
        fun patchOptionalLayout(
            path: String,
            targetId: String
        ) {
            val layout = get(path, copy = false)
            if (!layout.isFile) return
            val original = layout.readText()
            if (!original.contains("@+id/$targetId")
                && !original.contains("@id/$targetId")) {
                return
            }
            layout.writeText(addPreferenceInitializer(original, targetId))
        }

        // The detail action row still needs pre-draw settings when the
        // Download posts patch (and its custom view) is not selected.
        patchOptionalLayout("res/layout/media_detail_view.xml", "detail_view_forward_button")
        patchOptionalLayout("res/layout/video_detail_view.xml", "detail_view_forward_button")
        mapOf(
            "res/layout/user_profile_info_header_card.xml" to "user_profile_follow_button",
            "res/layout/personal_profile_info_header_card.xml" to "member_badge",
            "res/layout/search.xml" to "suggested_users",
            "res/layout/suggested_users_carousel_feed_view.xml" to "suggested_users_carousel",
            "res/layout/suggestions_from_follow.xml" to "suggestions_from_follow_list",
            "res/layout/edit_image.xml" to "edit_upsell_banner",
            "res/layout/edit_video.xml" to "edit_upsell_banner",
            "res/layout/edit_upsell_banner.xml" to "upsell_banner_cta_button",
            "res/layout/preset_promo_feed_item.xml" to "preset_promo_button",
            "res/layout/recipes_carousel_view.xml" to "recipes",
            "res/layout/recipes_manager_layout.xml" to "recipes_manager_upsell_layout",
            "res/layout/studio_upsell_first_publish.xml" to "studio_upsell_background",
            "res/layout/free_trial_ending_dialog.xml" to "btn_start_membership",
            "res/layout/video_detail_view.xml" to "video_view",
            "res/layout/global_menu.xml" to "member_hub"
        ).forEach { (path, targetId) -> patchOptionalLayout(path, targetId) }

        val globalMenu = get("res/layout/global_menu.xml", copy = false)
        var globalMenuXml = globalMenu.readText()
        if (!globalMenuXml.contains("@+id/morphe_patch_settings")) {
            val settingsId = Regex(
                "android:id\\s*=\\s*\"@\\+?id/settings\""
            )
            val settingsText = Regex(
                "android:text\\s*=\\s*\"@string/global_menu_settings\""
            )
            val topConstraint = Regex(
                "app:layout_constraintTop_toBottomOf\\s*=\\s*\"[^\"]+\""
            )
            val settingsIdMatch = settingsId.find(globalMenuXml)
            val settingsIdIndex = settingsIdMatch?.range?.first ?: -1
            val settingsStartIndex = globalMenuXml.lastIndexOf('<', settingsIdIndex)
            val settingsEndIndex = globalMenuXml.indexOf("/>", settingsIdIndex)
            check(
                settingsIdIndex >= 0 &&
                    settingsStartIndex >= 0 &&
                    settingsEndIndex >= 0
            ) {
                "Could not find VSCO's Settings menu entry"
            }
            val settingsEntry = globalMenuXml.substring(
                settingsStartIndex,
                settingsEndIndex + 2
            )
            check(settingsText.containsMatchIn(settingsEntry)) {
                "Could not find VSCO's Settings menu text"
            }
            check(topConstraint.containsMatchIn(settingsEntry)) {
                "Could not find VSCO's Settings menu constraint"
            }

            val patchSettingsEntry = settingsEntry
                .replaceFirst(
                    settingsId,
                    "android:id=\"@+id/morphe_patch_settings\""
                )
                .replaceFirst(settingsText, "android:text=\"Patch Settings\"")
                .replace(Regex("\\s+android:tag\\s*=\\s*\"[^\"]*\""), "")
            val rewiredSettingsEntry = settingsEntry.replaceFirst(
                topConstraint,
                "app:layout_constraintTop_toBottomOf=\"@id/morphe_patch_settings\""
            )
            globalMenuXml = globalMenuXml.substring(0, settingsStartIndex) +
                patchSettingsEntry + "\n" +
                rewiredSettingsEntry +
                globalMenuXml.substring(settingsEndIndex + 2)
            globalMenu.writeText(globalMenuXml)
        }
    }
}

/** Shared infrastructure is unnamed: the installer only lists public features. */
private val settingsPatch = bytecodePatch {
    dependsOn(settingsResourcePatch)
    extendWith("extensions/vsco.mpe")

    execute {
        LithiumActivityOnCreateFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $SETTINGS_EXTENSION_CLASS->install(Landroid/app/Activity;)V"
        )
    }
}

private const val PHOTO_CACHE_CLASS = "Lcom/rov3r/extension/vsco/NativePhotoCache;"
private const val VSCO_IMAGE_VIEW = "Lcom/vsco/cam/utility/views/imageviews/VscoImageView;"
private const val BASE_MEDIA_MODEL = "Lco/vsco/vsn/response/models/media/BaseMediaModel;"

/** Select only the primary source on detail and large feed cards; never the grid or preview. */
private val nativePhotoLoadingPatch = bytecodePatch {
    dependsOn(settingsPatch)

    execute {
        val detail = SetUpImageFingerprint.method
        val detailInstructions = detail.implementation!!.instructions
        val detailMatch = detailInstructions.withIndex().single { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL_RANGE &&
                reference != null && reference.definingClass == VSCO_IMAGE_VIEW && reference.name == "f" &&
                reference.parameterTypes.map { it.toString() } ==
                    listOf("I", "I", "Ljava/lang/String;", "Ljava/lang/String;", BASE_MEDIA_MODEL) &&
                reference.returnType == "V"
        }
        val range = detailMatch.value as RegisterRangeInstruction
        check(range.registerCount == 6 && range.startRegister + 5 <= 15) {
            "Unexpected VSCO 508 detail image registers"
        }
        val detailView = range.startRegister
        val detailUrl = detailView + 3
        val detailModel = detailView + 5
        detail.addInstruction(
            detailMatch.index,
            "invoke-static { v$detailView, v$detailUrl, v$detailModel }, $PHOTO_CACHE_CLASS->selectDetailUrl(Landroid/view/View;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;"
        )
        detail.addInstruction(detailMatch.index + 1, "move-result-object v$detailUrl")

        val feed = FeedImageBindFingerprint.method
        val feedMatch = feed.implementation!!.instructions.withIndex().single { (_, instruction) ->
            val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
            instruction.opcode == Opcode.INVOKE_VIRTUAL &&
                reference != null && reference.definingClass == VSCO_IMAGE_VIEW && reference.name == "d" &&
                reference.parameterTypes.map { it.toString() } ==
                    listOf("I", "I", "Ljava/lang/String;", BASE_MEDIA_MODEL) &&
                reference.returnType == "V"
        }
        val registers = feedMatch.value as FiveRegisterInstruction
        check(registers.registerCount == 5) { "Unexpected VSCO 508 feed image registers" }
        val feedView = registers.registerC
        val feedUrl = registers.registerF
        val feedModel = registers.registerG
        feed.addInstruction(
            feedMatch.index,
            "invoke-static { v$feedView, v$feedUrl, v$feedModel }, $PHOTO_CACHE_CLASS->selectFeedUrl(Landroid/view/View;Ljava/lang/String;Ljava/lang/Object;)Ljava/lang/String;"
        )
        feed.addInstruction(feedMatch.index + 1, "move-result-object v$feedUrl")
    }
}

private val mediaActionsPatch = bytecodePatch {
    dependsOn(settingsPatch, mediaIconResourcePatch)

    execute {
        // Preserve the existing verified hook order and /range registers.
        SetUpImageFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->attachDownloadButton(Landroid/view/View;)V"
        )
        SetUpImageFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $EXTENSION_CLASS->setCurrentModel(Ljava/lang/Object;)V"
        )

        VideoDetailViewModelBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $EXTENSION_CLASS->setVideoDetailModel(Ljava/lang/Object;)V"
        )
    }
}

private val overflowActionsPatch = bytecodePatch {
    dependsOn(mediaActionsPatch)

    execute {
        ShowImageMenuFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $EXTENSION_CLASS->attachOverflowActions(Landroid/view/View;Ljava/lang/Object;)V"
        )
    }
}

private val profileHooksPatch = bytecodePatch {
    dependsOn(settingsPatch)

    execute {
        ProfileHeaderBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p1 }, $PROFILE_EXTENSION_CLASS->bindHeaderDelegate(Ljava/lang/Object;Ljava/lang/Object;)V"
        )
        ProfileSpacesHeaderBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p0 .. p0 }, $PROFILE_EXTENSION_CLASS->bindSpacesCard(Ljava/lang/Object;)V"
        )
        PersonalProfileHeaderBindFingerprint.method.addInstruction(
            0,
            "invoke-static/range { p1 .. p1 }, $PROFILE_EXTENSION_CLASS->bindPersonalHeader(Ljava/lang/Object;)V"
        )
    }
}

/** Each selected feature adds one bool to the decoded bool resource table. */
private fun featureMarker(key: String) = resourcePatch {
    execute {
        // The patcher's ARSCLib encoder derives the resource type from the
        // decoded values filename, so use bools.xml rather than aapt-style
        // arbitrary filenames. All marker patches merge into the same file.
        val file = get("res/values/bools.xml", copy = false)
        val name = "rov3r_vsco_feature_$key"
        val original = if (file.exists()) file.readText() else "<resources>\n</resources>"
        if (!original.contains("name=\"$name\"")) {
            val closing = original.lastIndexOf("</resources>")
            check(closing >= 0) { "Could not locate the VSCO boolean resource table" }
            file.parentFile.mkdirs()
            file.writeText(
                original.substring(0, closing) +
                    "    <bool name=\"$name\">true</bool>\n" +
                    original.substring(closing)
            )
        }
    }
}

@Suppress("unused")
val downloadPostsPatch = bytecodePatch(
    name = "Download posts",
    description = "Saves cached post photos when available, with direct photo and video download fallback and configurable filenames.",
    default = true
) {
    compatibleWith(VSCO_COMPATIBILITY)
    dependsOn(mediaActionsPatch, downloadLayoutPatch, nativePhotoLoadingPatch, featureMarker("download_tools"))
}

@Suppress("unused")
val copyMediaLinkPatch = bytecodePatch(
    name = "Copy media link",
    description = "Adds a tracking-clean direct-media link to the post menu and optionally the action row.",
    default = true
) {
    compatibleWith(VSCO_COMPATIBILITY)
    dependsOn(overflowActionsPatch, featureMarker("copy_link_button"))
}

@Suppress("unused")
val shareMediaLinkPatch = bytecodePatch(
    name = "Share media link",
    description = "Adds original-media sharing to the post menu and optionally the action row.",
    default = true
) {
    compatibleWith(VSCO_COMPATIBILITY)
    dependsOn(overflowActionsPatch, featureMarker("share_link_button"))
}

@Suppress("unused")
val profilePhotoViewerPatch = bytecodePatch(
    name = "Profile photo viewer",
    description = "Long-press a profile photo to view it at full quality and optionally save it.",
    default = true
) {
    compatibleWith(VSCO_COMPATIBILITY)
    dependsOn(profileHooksPatch, featureMarker("profile_photo_viewer"))
}

private fun preferencePatch(name: String, description: String, key: String) = bytecodePatch(
    name = name,
    description = description,
    default = false
) {
    compatibleWith(VSCO_COMPATIBILITY)
    dependsOn(settingsPatch, featureMarker(key))
}

@Suppress("unused")
val hideFavoriteActionPatch = preferencePatch(
    "Hide Favorite action",
    "Hides the native Favorite action on post detail screens.",
    "hide_action_favorite"
)

@Suppress("unused")
val hideRepostActionPatch = preferencePatch(
    "Hide Repost action",
    "Hides the native Repost action on post detail screens.",
    "hide_action_repost"
)

@Suppress("unused")
val hideMessageActionPatch = preferencePatch(
    "Hide Message action",
    "Hides the native Message action on post detail screens.",
    "hide_action_message"
)

@Suppress("unused")
val hideProfileFollowPatch = preferencePatch(
    "Hide profile Follow button",
    "Hides the Follow/Following button on profiles.",
    "hide_profile_follow"
)

@Suppress("unused")
val hideProfileMessagePatch = preferencePatch(
    "Hide profile Message button",
    "Hides the Message button and its divider on profiles.",
    "hide_profile_message"
)

@Suppress("unused")
val hideMemberBadgePatch = preferencePatch(
    "Hide membership badge",
    "Hides membership badges on profiles.",
    "hide_member_badge"
)

@Suppress("unused")
val hideSuggestedUsersPatch = preferencePatch(
    "Hide suggested users",
    "Hides suggested-user carousels and follow suggestions.",
    "hide_suggested_users"
)

@Suppress("unused")
val hideMembershipPromotionsPatch = preferencePatch(
    "Hide membership promotions",
    "Hides membership prompts and upgrade cards.",
    "hide_membership_promotions"
)

@Suppress("unused")
val hidePromotionalCardsPatch = preferencePatch(
    "Hide promotional cards",
    "Hides editor, preset, recipe and studio promotional cards.",
    "hide_promotional_cards"
)

@Suppress("unused")
val forceFullResolutionPatch = bytecodePatch(
    name = "Force full-resolution photos",
    description = "Requests the original photo URL in the home feed and opened posts, without changing profile thumbnails.",
    default = false
) {
    compatibleWith(VSCO_COMPATIBILITY)
    dependsOn(nativePhotoLoadingPatch, featureMarker("force_full_resolution"))
}

@Suppress("unused")
val disableVideoAutoplayPatch = preferencePatch(
    "Disable video autoplay",
    "Disables automatic video playback.",
    "disable_video_autoplay"
)

@Suppress("unused")
val alwaysUnmuteVideoPatch = preferencePatch(
    "Always unmute videos",
    "Keeps video playback unmuted.",
    "always_unmute_video"
)

@Suppress("unused")
val blockUsageAnalyticsPatch = preferencePatch(
    "Block usage analytics",
    "Disables selected usage analytics integrations.",
    "block_usage_analytics"
)

@Suppress("unused")
val blockMarketingAttributionPatch = preferencePatch(
    "Block marketing attribution",
    "Disables selected marketing attribution integrations.",
    "block_marketing_attribution"
)
