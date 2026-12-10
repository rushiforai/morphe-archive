/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/HbcMutations.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Declarative Hermes HBC v96 mutations & single-pass batch orchestrator

package app.zaxor.patches.locket.shared.hermes

/** Describes an HBC v96 bytecode mutation applied atomically within a single [HermesPatcher] pass. */
sealed interface HermesMutation {
    val label: String

    data class RemoteConfigReturnConst(
        val functionName: String,
        val getterMethodName: String,
        val configKey: String,
        val returnOpcode: Byte,
    ) : HermesMutation {
        override val label: String
            get() = "RemoteConfigReturnConst($functionName:$configKey)"
    }

    data class FunctionEarlyReturn(
        val functionName: String,
        val replacement: ByteArray,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation {
        override val label: String
            get() = "FunctionEarlyReturn($functionName)"

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is FunctionEarlyReturn) return false
            return functionName == other.functionName &&
                replacement.contentEquals(other.replacement) &&
                requiredStrings == other.requiredStrings
        }

        override fun hashCode(): Int {
            var result = functionName.hashCode()
            result = 31 * result + replacement.contentHashCode()
            result = 31 * result + requiredStrings.hashCode()
            return result
        }
    }

    data class GeneratorEarlyReturn(
        val functionName: String,
        val requiredStrings: List<String>,
        val returnOpcode: Byte,
    ) : HermesMutation {
        override val label: String
            get() = "GeneratorEarlyReturn($functionName:${requiredStrings.firstOrNull().orEmpty()})"
    }

    data class ReplaceCallStringConst(
        val functionName: String,
        val calleeName: String,
        val fromValue: String,
        val toValue: String,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation {
        override val label: String
            get() = "ReplaceCallStringConst($functionName:$calleeName:$fromValue->$toValue)"
    }

    data class ForceEntryJumpTrue(
        val functionName: String,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation {
        override val label: String
            get() = "ForceEntryJumpTrue($functionName)"
    }

    data class EnableCameraRollVideoUpload(
        val maxFileSizeBytes: Int = DEFAULT_VIDEO_PICKER_MAX_FILE_BYTES,
        val maxSizeValueKey: String? = null,
    ) : HermesMutation {
        init {
            require(maxFileSizeBytes > 0) {
                "maxFileSizeBytes must be positive, got $maxFileSizeBytes."
            }
        }

        override val label: String
            get() = "EnableCameraRollVideoUpload(maxBytes=$maxFileSizeBytes)"
    }

    data class GuardWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val stubReturnOpcode: Byte,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation {
        override val label: String
            get() = "GuardWithRNFBConfig($functionName:$configKey)"
    }

    data class GuardIntWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val intValue: Int,
        val requiredStrings: List<String> = emptyList(),
        val valueKey: String? = null,
    ) : HermesMutation {
        override val label: String
            get() = "GuardIntWithRNFBConfig($functionName:$configKey=$intValue)"
    }

    data class GuardDoubleWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val doubleValue: Double,
        val requiredStrings: List<String> = emptyList(),
        val valueKey: String? = null,
    ) : HermesMutation {
        override val label: String
            get() = "GuardDoubleWithRNFBConfig($functionName:$configKey=$doubleValue)"
    }

    data class UpgradeCameraQualityAndVideoConfig(
        val configKey: String = "android_use_thumbnails_in_timeline",
        val videoResolutionPx: Int = 1080,
        val maxDurationMs: Int = 15_000,
        val videoResolutionValueKey: String = "android_camera_video_recording",
        val maxDurationValueKey: String = "maximumDuration",
    ) : HermesMutation {
        override val label: String
            get() = "UpgradeCameraQualityAndVideoConfig(${videoResolutionPx}p,${maxDurationMs}ms)"
    }

    data class UnlockAllCaptionOverlays(
        val configKey: String = "android_overlay_items_enabled",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockAllCaptionOverlays($configKey)"
    }

    data class UnlockMomentSavingAndSharing(
        val configKey: String = "android_history_share_config",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockMomentSavingAndSharing($configKey)"
    }

    data class GuardChatReadReceipts(
        val configKey: String = "read_receipts",
    ) : HermesMutation {
        override val label: String
            get() = "GuardChatReadReceipts($configKey)"
    }

    data class GhostMomentManualView(
        val configKey: String = "android_mark_moment_as_viewed",
    ) : HermesMutation {
        override val label: String
            get() = "GhostMomentManualView($configKey)"
    }

    data class UnlockUnsendAndDelete(
        val configKey: String = "android_unsend_message_enabled",
        val skipConfirmation: Boolean = false,
        val skipConfirmKey: String = "unsend_message_confirmation_title",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockUnsendAndDelete($configKey,skipConfirm=$skipConfirmation)"
    }

    data class UnlockUnlimitedCaptions(
        val configKey: String = "MULTILINE_MAX_CHARS",
        val maxLines: Int = 12,
        val maxMultilineChars: Int = 1000,
        val maxSingleLineChars: Int = 240,
        val uncapHistoryLines: Boolean = true,
        val maxLinesValueKey: String = "MULTILINE_MAX_LINES",
        val maxMultilineCharsValueKey: String = "maxLength",
        val maxSingleLineCharsValueKey: String = "MAX_CHARS",
        val uncapHistoryValueKey: String = "max_lines",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockUnlimitedCaptions(lines=$maxLines,multi=$maxMultilineChars,single=$maxSingleLineChars,uncapHistory=$uncapHistoryLines)"
    }

    data class UnlockQrCode(
        val configKey: String = "android_qr_code_config",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockQrCode($configKey)"
    }

    data class CustomQuickReactions(
        val configKey: String = "quick_reaction_params",
        val emojiCodePoints: List<IntArray>,
        val pinOrder: Boolean = true,
        val emojisValueKey: String = "default_reactions",
        val suggestionsValueKey: String = "suggestions_enabled",
    ) : HermesMutation {
        override val label: String
            get() = "CustomQuickReactions($configKey,count=${emojiCodePoints.size},pinOrder=$pinOrder)"
    }

    data class UnlockCatchUpPreview(
        val configKey: String = "android_catch_up_enabled",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockCatchUpPreview($configKey)"
    }

    data class UnmirrorFrontCameraSelfie(
        val configKey: String = "is_mirrored",
    ) : HermesMutation {
        override val label: String
            get() = "UnmirrorFrontCameraSelfie($configKey)"
    }

    data class FixHistoryReactionPayload(
        val propertyName: String = "from_memory",
    ) : HermesMutation {
        override val label: String
            get() = "FixHistoryReactionPayload($propertyName)"
    }

    data class InjectSettingsRowInAccountManagementSheet(
        val rowTitle: String = "Locket Patches",
        val deepLinkUrl: String = "com.locket.locket://x/extras",
    ) : HermesMutation {
        override val label: String
            get() = "InjectSettingsRowInAccountManagementSheet($rowTitle)"
    }

    data class ForceGoldAvatarRing(
        val configKey: String = "withBorderInGold",
    ) : HermesMutation {
        override val label: String
            get() = "ForceGoldAvatarRing($configKey)"
    }

    data class ForceSelfGoldBadge(
        val configKey: String = "gold_badge_enabled",
        val badgeValue: String = "locket_gold",
    ) : HermesMutation {
        override val label: String
            get() = "ForceSelfGoldBadge($configKey:$badgeValue)"
    }

    data class BypassCaptureMethodTakePhoto(
        val configKey: String = "take_photo_api_levels",
    ) : HermesMutation {
        override val label: String
            get() = "BypassCaptureMethodTakePhoto($configKey)"
    }

    data class GuardInitialCameraFacing(
        val configKey: String = "cameraPosition",
    ) : HermesMutation {
        override val label: String
            get() = "GuardInitialCameraFacing($configKey)"
    }

    data object ReturnTrueFromAsyncCaptureOverrides : HermesMutation {
        override val label: String
            get() = "ReturnTrueFromAsyncCaptureOverrides"
    }

    data class FilterSnapshotFallbackCatch(
        val configKey: String = "Camera is not ready for a snapshot",
    ) : HermesMutation {
        override val label: String
            get() = "FilterSnapshotFallbackCatch($configKey)"
    }

    data class ZoomTapStops(
        val configKey: String = "neutralZoom",
        val defaultStops: List<Double> = listOf(0.5, 1.0, 2.0, 3.0),
        val stopsValueKey: String = "maxZoom",
    ) : HermesMutation {
        override val label: String
            get() = "ZoomTapStops($configKey,stops=${defaultStops.joinToString(",")})"
    }

    data class ExactTimestamps(
        val configKey: String = "createdAtString",
        val use24Hour: Boolean = false,
        val alwaysShowInChat: Boolean = false,
        val hour12ValueKey: String = "hour12",
        val alwaysShowInChatValueKey: String = "showsTimestamp",
    ) : HermesMutation {
        override val label: String
            get() = "ExactTimestamps($configKey,24h=$use24Hour,chat=$alwaysShowInChat)"
    }

    data class AntiUnsend(
        val configKey: String = "deletedMessageUids",
        val showBadge: Boolean = true,
        val badgeValueKey: String = "deletedAt",
        val defaultModeCode: Int = 2,
        val modeValueKey: String = "pendingDeletions",
        val defaultRetentionHours: Int = 168,
        val retentionValueKey: String = "ttl",
        val vaultDataKey: String = "deletedMoment",
    ) : HermesMutation {
        override val label: String
            get() = "AntiUnsend($configKey,mode=$defaultModeCode,ttl=${defaultRetentionHours}h,badge=$showBadge)"
    }

    data class CopyText(
        val configKey: String = "getBodyText",
    ) : HermesMutation {
        override val label: String
            get() = "CopyText($configKey)"
    }

    data object FullResAvatarSave : HermesMutation {
        override val label: String
            get() = "FullResAvatarSave"
    }

    data class VolumeZoomAndTimer(
        val defaultStops: List<Double> = listOf(0.5, 1.0, 2.0, 3.0),
    ) : HermesMutation {
        override val label: String
            get() = "VolumeZoomAndTimer(stops=${defaultStops.joinToString(",")})"
    }

    data class StreakNudgeSilencer(
        val configKey: String = "streak_count",
        val hideStreakCountersDefault: Boolean = false,
        val hideStreakCountersValueKey: String = "enableStreakRecord",
    ) : HermesMutation {
        override val label: String
            get() = "StreakNudgeSilencer($configKey,hideUi=$hideStreakCountersDefault)"
    }

    data object ShowUsernamesInFriendLists : HermesMutation {
        override val label: String
            get() = "ShowUsernamesInFriendLists"
    }

    data object InjectExtraCaptionPresets : HermesMutation {
        override val label: String
            get() = "InjectExtraCaptionPresets"
    }

    data object KeepReactionAnimations : HermesMutation {
        override val label: String
            get() = "KeepReactionAnimations"
    }

    data class InjectVietnameseCaptionPresets(
        val configKey: String = "overlay_items",
        val payloadValueKey: String = "Invalid JSON in overlay_items",
    ) : HermesMutation {
        override val label: String
            get() = "InjectVietnameseCaptionPresets($configKey)"
    }

    data class UnlockMonthlyRewind247(
        val configKey: String = "widget_rewind_monthly_schedule",
        val scheduleValueKey: String = "RewindScheduleJsonCodec",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockMonthlyRewind247($configKey)"
    }

    data object CapCameraPhotoResolution : HermesMutation {
        override val label: String
            get() = "CapCameraPhotoResolution"
    }

    data object FasterPhotoFallback : HermesMutation {
        override val label: String
            get() = "FasterPhotoFallback"
    }

    data object CommandChannel : HermesMutation {
        override val label: String
            get() = "CommandChannel"
    }

    data object AppChatLock : HermesMutation {
        override val label: String
            get() = "AppChatLock"
    }

    data class DefaultStartTab(
        val configKey: String = "initialRoute",
        val coldStartKey: String = "coldStart",
        val targetValueKey: String = "initialPage",
    ) : HermesMutation {
        override val label: String
            get() = "DefaultStartTab($configKey,$targetValueKey)"
    }

    data class SelfieScreenFlash(
        val configKey: String = "HomeFauxFlash",
        val toneValueKey: String = "fauxFlash",
        val settleDelayValueKey: String = "brightness",
    ) : HermesMutation {
        override val label: String
            get() = "SelfieScreenFlash($configKey,$toneValueKey,$settleDelayValueKey)"
    }

    data class AlwaysOnTorch(
        val configKey: String = "torchMode",
        val holdDelayValueKey: String = "delayLongPress",
        val autoOffValueKey: String = "enableTorch",
        override val label: String = "AlwaysOnTorch($configKey)",
    ) : HermesMutation

    data object FriendDirectorySync : HermesMutation {
        override val label: String
            get() = "FriendDirectorySync"
    }

    data class LocalFriendMute(
        val configKey: String = "toggleFriendHidden",
        val mutedUidsValueKey: String = "friendsMinusHidden",
    ) : HermesMutation {
        override val label: String
            get() = "LocalFriendMute($configKey)"
    }

    data object BulkSaveMoments : HermesMutation {
        override val label: String
            get() = "BulkSaveMoments"
    }

    data object ChatExport : HermesMutation {
        override val label: String
            get() = "ChatExport"
    }

    data class VideoPlaybackControl(
        val configKey: String = "videoPlaybackEnabled",
        val autoplayModeValueKey: String = "autoPlay",
        val startMutedValueKey: String = "VOLUME_MUTED",
        val cellularValueKey: String = "cellular",
    ) : HermesMutation {
        override val label: String
            get() = "VideoPlaybackControl($configKey,$autoplayModeValueKey)"
    }

    data class KeepDeletedMoments(
        val configKey: String = "deletedMoments",
    ) : HermesMutation {
        override val label: String
            get() = "KeepDeletedMoments($configKey)"
    }

    data class ShowEmailLogin(
        val configKey: String = "android_auth_config",
    ) : HermesMutation {
        override val label: String
            get() = "ShowEmailLogin($configKey)"
    }

    data class CustomGoldColor(
        val replacementHex: String,
    ) : HermesMutation {
        override val label: String
            get() = "CustomGoldColor($replacementHex)"
    }

    data class AlwaysShowZoomButton(
        val configKey: String = "minZoom",
    ) : HermesMutation {
        override val label: String
            get() = "AlwaysShowZoomButton($configKey)"
    }

    data class UnlockCameraDebugOverlay(
        val configKey: String = "camera_debug_overlay_enabled",
    ) : HermesMutation {
        override val label: String
            get() = "UnlockCameraDebugOverlay($configKey)"
    }

    data class UnlockGroupsAndRollcall(
        val configKey: String = "android_rollcall_enabled",
        val groupsLimitValueKey: String = "groups_user_limit",
        val defaultGroupsUserLimit: Int = 30,
    ) : HermesMutation {
        override val label: String
            get() = "UnlockGroupsAndRollcall($configKey,limit=$defaultGroupsUserLimit)"
    }

    data class SpoofMusicCaption(
        val configKey: String = "musicCaptionData",
        val payloadKey: String = "song_title",
    ) : HermesMutation {
        override val label: String
            get() = "SpoofMusicCaption($configKey,$payloadKey)"
    }

    data class SpoofStarSignSeason(
        val configKey: String = "star_sign",
        val valueKey: String = "star_sign_caption_image_url",
    ) : HermesMutation {
        override val label: String
            get() = "SpoofStarSignSeason($configKey,$valueKey)"
    }

    data class ForceSelfCelebrityBadge(
        val configKey: String = "showCelebrityBadge",
    ) : HermesMutation {
        override val label: String
            get() = "ForceSelfCelebrityBadge($configKey)"
    }

    data class UnlockHistoryCacheAndEvents(
        val configKey: String = "birthday_feature_config",
        val cachedMonthsValueKey: String = "android_journaling_cached_months",
        val defaultCachedMonths: Int = 36,
        val maxFriendsValueKey: String = "max_friends_count",
        val defaultMaxFriendsCap: Int = 50,
    ) : HermesMutation {
        override val label: String
            get() = "UnlockHistoryCacheAndEvents($configKey,months=$defaultCachedMonths,friends=$defaultMaxFriendsCap)"
    }

    companion object {
        const val DEFAULT_VIDEO_PICKER_MAX_FILE_BYTES: Int = 536_870_912 // 512 MiB
    }
}

/** Pairs a [HermesMutation] with its owning Morphe patch name for pinpoint error reporting. */
data class TaggedMutation(
    val ownerPatch: String,
    val mutation: HermesMutation,
)

data class AppliedSite(
    val label: String,
    val functionIndex: Int,
    val patchOffset: Int,
    val byteCount: Int,
    val register: Int,
)

data class BatchPatchResult(
    val bytes: ByteArray,
    val appliedSites: List<AppliedSite>,
)

/**
 * Single-pass Hermes HBC v96 bundle patcher.
 *
 * Parses the bundle once into a mutable [HbcDocument], repurposes any required exclusive ASCII
 * string slots, indexes target functions once, dispatches every mutation against the growable tail
 * buffer with full VM-invariant validation, and emits the finalized bundle + SHA-1 footer once.
 */
object HermesPatcher {

    fun patch(bundle: ByteArray, mutations: List<HermesMutation>): BatchPatchResult =
        patchTagged(bundle, mutations.map { TaggedMutation("HermesPatcher", it) })

    fun patch(bundle: ByteArray, mutation: HermesMutation): BatchPatchResult =
        patch(bundle, listOf(mutation))

    fun patchTagged(bundle: ByteArray, entries: List<TaggedMutation>): BatchPatchResult {
        require(entries.isNotEmpty()) { "At least one Hermes mutation is required." }

        val dedupEntries = deduplicateSingletonEntries(entries)
        val doc = HbcDocument.parse(bundle)
        val mutations = dedupEntries.map { it.mutation }
        val failures = ArrayList<MutationFailure>()

        // 1. Pre-pass: repurpose exclusive non-overlapping string slots before resolving string IDs.
        for (entry in dedupEntries) {
            try {
                when (val m = entry.mutation) {
                    is HermesMutation.FixHistoryReactionPayload -> doc.repurposeExclusiveStringInPlace(
                        candidates = HistoryReactionRewriter.FROM_MEMORY_CANDIDATES,
                        targetValue = m.propertyName,
                        requireIdentifier = true,
                    )
                    is HermesMutation.InjectSettingsRowInAccountManagementSheet -> {
                        doc.repurposeExclusiveStringInPlace(
                            candidates = SettingsMenuRewriter.SETTINGS_TITLE_CANDIDATES,
                            targetValue = m.rowTitle,
                            requireIdentifier = false,
                        )
                        doc.repurposeExclusiveStringInPlace(
                            candidates = SettingsMenuRewriter.SETTINGS_URL_CANDIDATES,
                            targetValue = m.deepLinkUrl,
                            requireIdentifier = false,
                        )
                    }
                    else -> Unit
                }
            } catch (ex: RuntimeException) {
                failures.add(MutationFailure(entry, ex))
            }
        }
        throwIfFailed(failures)

        // 2. Resolve all required string IDs in one pass, attributing any missing strings to their owning patch.
        val requiredByEntry = dedupEntries.map { collectRequiredStrings(listOf(it.mutation)) }
        val requiredStrings = requiredByEntry.flatMapTo(LinkedHashSet()) { it }
        val stringIds = doc.resolveStringIds(requiredStrings)
        for ((i, entry) in dedupEntries.withIndex()) {
            val missing = requiredByEntry[i].filter { it !in stringIds && it !in OPTIONAL_STRINGS }
            if (missing.isNotEmpty()) {
                failures.add(
                    MutationFailure(
                        entry,
                        IllegalArgumentException(
                            "Target Hermes bundle is missing required string(s): ${missing.joinToString(", ")}.",
                        ),
                    ),
                )
            }
        }
        throwIfFailed(failures)

        // 3. Index target function headers once.
        val wantedNameIds = buildSet {
            for (m in mutations) {
                when (m) {
                    is HermesMutation.RemoteConfigReturnConst -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.FunctionEarlyReturn -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.GeneratorEarlyReturn -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.ReplaceCallStringConst -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.ForceEntryJumpTrue -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.EnableCameraRollVideoUpload -> {
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue("Home"))
                    }
                    is HermesMutation.GuardWithRNFBConfig -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.GuardIntWithRNFBConfig -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.GuardDoubleWithRNFBConfig -> add(stringIds.getValue(m.functionName))
                    is HermesMutation.UpgradeCameraQualityAndVideoConfig -> {
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue("getAndroidCameraVideoRecordingConfig"))
                    }
                    is HermesMutation.UnlockAllCaptionOverlays -> add(stringIds.getValue("isItemEnabled"))
                    is HermesMutation.UnlockMomentSavingAndSharing -> {
                        add(stringIds.getValue("useCurrentHistoryMoment"))
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("?anon_0_"))
                    }
                    is HermesMutation.GuardChatReadReceipts -> {
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("t7"))
                        add(stringIds.getValue("t24"))
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue("ConversationHeader"))
                        add(stringIds.getValue("ConversationBaseHeader"))
                        add(stringIds.getValue("ExistingGroupHeader"))
                    }
                    is HermesMutation.GhostMomentManualView -> {
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("androidMarkMomentAsViewed"))
                        add(stringIds.getValue("HistoryProvider"))
                        add(stringIds.getValue("HistoryCellMetadata"))
                        add(stringIds.getValue("ConversationBaseHeader"))
                    }
                    is HermesMutation.UnlockUnsendAndDelete -> {
                        add(stringIds.getValue("t25"))
                        add(stringIds.getValue("GroupConversation"))
                        add(stringIds.getValue("t18"))
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue("useCurrentHistoryMoment"))
                        add(stringIds.getValue("t16"))
                        add(stringIds.getValue(""))
                    }
                    is HermesMutation.UnlockUnlimitedCaptions -> {
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("BasicCaptionOverlayWrapperForSentOverlayItem"))
                    }
                    is HermesMutation.UnlockQrCode -> add(stringIds.getValue("androidQrCodeConfig"))
                    is HermesMutation.CustomQuickReactions -> add(stringIds.getValue("quickReactionParams"))
                    is HermesMutation.UnlockCatchUpPreview -> {
                        add(stringIds.getValue("AccountManagementSheet"))
                        add(stringIds.getValue("t2"))
                    }
                    is HermesMutation.UnmirrorFrontCameraSelfie -> {
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue(""))
                    }
                    is HermesMutation.FixHistoryReactionPayload -> {
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue(""))
                    }
                    is HermesMutation.InjectSettingsRowInAccountManagementSheet -> {
                        add(stringIds.getValue("AccountManagementSheet"))
                    }
                    is HermesMutation.ForceGoldAvatarRing -> add(stringIds.getValue("getDynamicStyles"))
                    is HermesMutation.ForceSelfGoldBadge -> add(stringIds.getValue(""))
                    is HermesMutation.BypassCaptureMethodTakePhoto -> add(stringIds.getValue("?anon_0_"))
                    is HermesMutation.GuardInitialCameraFacing -> add(stringIds.getValue("Home"))
                    is HermesMutation.ReturnTrueFromAsyncCaptureOverrides -> add(stringIds.getValue("applyCaptureOverrides"))
                    is HermesMutation.FilterSnapshotFallbackCatch -> add(stringIds.getValue("?anon_0_"))
                    is HermesMutation.ZoomTapStops -> add(stringIds.getValue("getNextZoomValue"))
                    is HermesMutation.ExactTimestamps -> {
                        add(stringIds.getValue("shortDateString"))
                        add(stringIds.getValue("createdAtString"))
                        add(stringIds.getValue("getShortDateString"))
                        add(stringIds.getValue("conversationsStateReducer"))
                    }
                    is HermesMutation.AntiUnsend -> {
                        add(stringIds.getValue("ConversationsProvider"))
                        add(stringIds.getValue("conversationsStateReducer"))
                        add(stringIds.getValue("?anon_0_"))
                    }
                    is HermesMutation.CopyText -> {
                        add(stringIds.getValue("BasicCaptionOverlayWrapperForSentOverlayItem"))
                        add(stringIds.getValue("getBodyText"))
                    }
                    is HermesMutation.FullResAvatarSave -> {
                        add(stringIds.getValue("AvatarV2InnerCircle"))
                    }
                    is HermesMutation.VolumeZoomAndTimer -> {
                        add(stringIds.getValue("useVolumeKeys"))
                        add(stringIds.getValue("Home"))
                        add(stringIds.getValue(""))
                    }
                    is HermesMutation.StreakNudgeSilencer -> {
                        add(stringIds.getValue("getAvailableNotificationSettings"))
                        add(stringIds.getValue("getStreakConfig"))
                    }
                    is HermesMutation.ShowUsernamesInFriendLists -> Unit
                    is HermesMutation.InjectExtraCaptionPresets -> Unit
                    is HermesMutation.KeepReactionAnimations -> Unit
                    is HermesMutation.InjectVietnameseCaptionPresets -> add(stringIds.getValue("overlayItems"))
                    is HermesMutation.UnlockMonthlyRewind247 ->
                        add(stringIds.getValue("androidWidgetRewindMonthlySchedule"))
                    is HermesMutation.CapCameraPhotoResolution ->
                        add(stringIds.getValue("usePhotoOutput"))
                    is HermesMutation.FasterPhotoFallback ->
                        add(stringIds.getValue("usePhotoOutput"))
                    is HermesMutation.CommandChannel -> {
                        add(stringIds.getValue("MainNavigator"))
                    }
                    is HermesMutation.AppChatLock -> {
                        add(stringIds.getValue("HomeTabs"))
                    }
                    is HermesMutation.DefaultStartTab -> {
                        add(stringIds.getValue("HomeTabs"))
                        add(stringIds.getValue("Home"))
                    }
                    is HermesMutation.SelfieScreenFlash -> {
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("?anon_0_"))
                    }
                    is HermesMutation.AlwaysOnTorch -> {
                        add(stringIds.getValue("Home"))
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("CameraOverlayButton"))
                    }
                    is HermesMutation.FriendDirectorySync -> {
                        add(stringIds.getValue("MainNavigator"))
                        add(stringIds.getValue("FriendsProvider"))
                    }
                    is HermesMutation.LocalFriendMute -> {
                        add(stringIds.getValue("isVisibleInHistory"))
                        add(stringIds.getValue("resolveCatchUpStack"))
                    }
                    is HermesMutation.BulkSaveMoments -> {
                        add(stringIds.getValue("HistoryProvider"))
                    }
                    is HermesMutation.ChatExport -> {
                        add(stringIds.getValue("ConversationsProvider"))
                    }
                    is HermesMutation.VideoPlaybackControl -> {
                        add(stringIds.getValue("useCatchUpPrefetch"))
                        add(stringIds.getValue(""))
                        add(stringIds.getValue("PagerPage"))
                    }
                    is HermesMutation.KeepDeletedMoments -> add(stringIds.getValue(""))
                    is HermesMutation.ShowEmailLogin -> add(stringIds.getValue("androidAuthConfig"))
                    is HermesMutation.CustomGoldColor -> Unit
                    is HermesMutation.AlwaysShowZoomButton -> add(stringIds.getValue("Home"))
                    is HermesMutation.UnlockCameraDebugOverlay ->
                        add(stringIds.getValue("useCameraDebugOverlayEnabled"))
                    is HermesMutation.UnlockGroupsAndRollcall -> {
                        add(stringIds.getValue("groupsFeatureMode"))
                        add(stringIds.getValue("groupsUserLimit"))
                        add(stringIds.getValue("androidRollcallEnabled"))
                        add(stringIds.getValue("androidRollcallNotificationsV2Enabled"))
                        add(stringIds.getValue("androidPrivacyChoicesSettingEnabled"))
                        add(stringIds.getValue("androidUploadFailureNotificationEnabled"))
                    }
                    is HermesMutation.SpoofMusicCaption -> {
                        add(stringIds.getValue("MusicCaptionOverlayWritePath"))
                        add(stringIds.getValue("isValidMusicUrl"))
                    }
                    is HermesMutation.SpoofStarSignSeason -> {
                        add(stringIds.getValue("getStarSignSeason"))
                    }
                    is HermesMutation.ForceSelfCelebrityBadge -> {
                        add(stringIds.getValue("RegularHistoryCellMetadata"))
                    }
                    is HermesMutation.UnlockHistoryCacheAndEvents -> {
                        add(stringIds.getValue("androidJournalingCachedMonths"))
                        add(stringIds.getValue("androidHistoryCacheIgnoreReachedEnd"))
                        add(stringIds.getValue("maxFriendsCount"))
                        add(stringIds.getValue("getBirthdayFeatureConfig"))
                    }
                }
            }
        }
        doc.indexWantedFunctions(wantedNameIds)

        // 4. Apply every mutation in deterministic order with owning-patch error context.
        // Run in-place InjectExtraCaptionPresets before relocating InjectVietnameseCaptionPresets
        // on overlayItems() so both patches cooperate seamlessly regardless of selection order.
        val orderedEntries = dedupEntries.sortedBy {
            when (it.mutation) {
                is HermesMutation.InjectExtraCaptionPresets -> 0
                is HermesMutation.InjectVietnameseCaptionPresets -> 2
                else -> 1
            }
        }
        val appliedSites = ArrayList<AppliedSite>(orderedEntries.size)
        val guardedFunctionOwners = HashMap<Int, String>()
        fun claimGuardedSites(sites: List<AppliedSite>, entry: TaggedMutation): List<AppliedSite> {
            for (site in sites) {
                val prevOwner = guardedFunctionOwners.putIfAbsent(
                    site.functionIndex,
                    "${entry.ownerPatch} (${entry.mutation.label})",
                )
                require(prevOwner == null) {
                    "Hermes Guard collision on fn#${site.functionIndex}: already guarded by '$prevOwner', " +
                        "cannot also guard via '${entry.ownerPatch} (${entry.mutation.label})'."
                }
            }
            return sites
        }
        for (entry in orderedEntries) {
            try {
                when (val m = entry.mutation) {
                    is HermesMutation.RemoteConfigReturnConst ->
                        appliedSites.add(SimpleMutationsRewriter.applyRemoteConfigReturnConst(doc, stringIds, m))
                    is HermesMutation.FunctionEarlyReturn ->
                        appliedSites.add(SimpleMutationsRewriter.applyFunctionEarlyReturn(doc, stringIds, m))
                    is HermesMutation.GeneratorEarlyReturn ->
                        appliedSites.add(SimpleMutationsRewriter.applyGeneratorEarlyReturn(doc, stringIds, m))
                    is HermesMutation.ReplaceCallStringConst ->
                        appliedSites.add(SimpleMutationsRewriter.applyReplaceCallStringConst(doc, stringIds, m))
                    is HermesMutation.ForceEntryJumpTrue ->
                        appliedSites.add(SimpleMutationsRewriter.applyForceEntryJumpTrue(doc, stringIds, m))
                    is HermesMutation.EnableCameraRollVideoUpload ->
                        appliedSites.addAll(VideoUploadRewriter.applyEnableCameraRollVideoUpload(doc, stringIds, m).sites)
                    is HermesMutation.GuardWithRNFBConfig ->
                        appliedSites.addAll(
                            claimGuardedSites(RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(doc, stringIds, m).sites, entry),
                        )
                    is HermesMutation.GuardIntWithRNFBConfig ->
                        appliedSites.addAll(
                            claimGuardedSites(RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(doc, stringIds, m).sites, entry),
                        )
                    is HermesMutation.GuardDoubleWithRNFBConfig ->
                        appliedSites.addAll(
                            claimGuardedSites(RNFBConfigGuardRewriter.applyGuardDoubleWithRNFBConfig(doc, stringIds, m).sites, entry),
                        )
                    is HermesMutation.UpgradeCameraQualityAndVideoConfig ->
                        appliedSites.addAll(MediaQualityRewriter.applyUpgradeCameraQualityAndVideoConfig(doc, stringIds, m).sites)
                    is HermesMutation.UnlockAllCaptionOverlays ->
                        appliedSites.addAll(OverlaysRewriter.applyUnlockAllCaptionOverlays(doc, stringIds, m).sites)
                    is HermesMutation.UnlockMomentSavingAndSharing ->
                        appliedSites.addAll(MomentSaveShareRewriter.applyUnlockMomentSavingAndSharing(doc, stringIds, m).sites)
                    is HermesMutation.GuardChatReadReceipts ->
                        appliedSites.addAll(ChatGhostRewriter.applyGuardChatReadReceipts(doc, stringIds, m).sites)
                    is HermesMutation.GhostMomentManualView ->
                        appliedSites.addAll(ChatGhostRewriter.applyGhostMomentManualView(doc, stringIds, m).sites)
                    is HermesMutation.UnlockUnsendAndDelete ->
                        appliedSites.addAll(UnsendDeleteRewriter.applyUnlockUnsendAndDelete(doc, stringIds, m).sites)
                    is HermesMutation.UnlockUnlimitedCaptions ->
                        appliedSites.addAll(CaptionAndMirrorRewriter.applyUnlockUnlimitedCaptions(doc, stringIds, m).sites)
                    is HermesMutation.UnlockQrCode ->
                        appliedSites.addAll(Wave2FeaturesRewriter.applyUnlockQrCode(doc, stringIds, m).sites)
                    is HermesMutation.CustomQuickReactions ->
                        appliedSites.addAll(Wave2FeaturesRewriter.applyCustomQuickReactions(doc, stringIds, m).sites)
                    is HermesMutation.UnlockCatchUpPreview ->
                        appliedSites.addAll(Wave2FeaturesRewriter.applyUnlockCatchUpPreview(doc, stringIds, m).sites)
                    is HermesMutation.UnmirrorFrontCameraSelfie ->
                        appliedSites.addAll(CaptionAndMirrorRewriter.applyUnmirrorFrontCameraSelfie(doc, stringIds, m).sites)
                    is HermesMutation.FixHistoryReactionPayload ->
                        appliedSites.add(HistoryReactionRewriter.applyFixHistoryReactionPayload(doc, stringIds, m))
                    is HermesMutation.InjectSettingsRowInAccountManagementSheet ->
                        appliedSites.addAll(SettingsMenuRewriter.applyInjectSettingsRow(doc, stringIds, m).sites)
                    is HermesMutation.ForceGoldAvatarRing ->
                        appliedSites.addAll(GoldCosmeticsRewriter.applyForceGoldAvatarRing(doc, stringIds, m).sites)
                    is HermesMutation.ForceSelfGoldBadge ->
                        appliedSites.addAll(GoldCosmeticsRewriter.applyForceSelfGoldBadge(doc, stringIds, m).sites)
                    is HermesMutation.BypassCaptureMethodTakePhoto ->
                        appliedSites.addAll(CameraEnhancementsRewriter.applyBypassCaptureMethodTakePhoto(doc, stringIds, m).sites)
                    is HermesMutation.GuardInitialCameraFacing ->
                        appliedSites.addAll(CameraEnhancementsRewriter.applyGuardInitialCameraFacing(doc, stringIds, m).sites)
                    is HermesMutation.ReturnTrueFromAsyncCaptureOverrides ->
                        appliedSites.addAll(CameraEnhancementsRewriter.applyReturnTrueFromAsyncCaptureOverrides(doc, stringIds, m).sites)
                    is HermesMutation.FilterSnapshotFallbackCatch ->
                        appliedSites.addAll(CameraEnhancementsRewriter.applyFilterSnapshotFallbackCatch(doc, stringIds, m).sites)
                    is HermesMutation.ZoomTapStops ->
                        appliedSites.addAll(Wave4HermesRewriter.applyZoomTapStops(doc, stringIds, m).sites)
                    is HermesMutation.ExactTimestamps ->
                        appliedSites.addAll(Wave4HermesRewriter.applyExactTimestamps(doc, stringIds, m).sites)
                    is HermesMutation.AntiUnsend ->
                        appliedSites.addAll(Wave4Phase2Rewriter.applyAntiUnsend(doc, stringIds, m).sites)
                    is HermesMutation.CopyText ->
                        appliedSites.addAll(Wave4Phase2Rewriter.applyCopyText(doc, stringIds, m).sites)
                    is HermesMutation.FullResAvatarSave ->
                        appliedSites.addAll(Wave4Phase2Rewriter.applyAvatarSave(doc, stringIds, m).sites)
                    is HermesMutation.VolumeZoomAndTimer ->
                        appliedSites.addAll(Wave4Phase2Rewriter.applyVolumeZoomAndTimer(doc, stringIds, m).sites)
                    is HermesMutation.StreakNudgeSilencer ->
                        appliedSites.addAll(Wave4Phase3Rewriter.applyStreakNudgeSilencer(doc, stringIds, m).sites)
                    is HermesMutation.ShowUsernamesInFriendLists ->
                        appliedSites.add(CommunityEnhancementsRewriter.applyShowUsernamesInFriendLists(doc, m))
                    is HermesMutation.InjectExtraCaptionPresets ->
                        appliedSites.add(CommunityEnhancementsRewriter.applyInjectExtraCaptionPresets(doc, m))
                    is HermesMutation.KeepReactionAnimations ->
                        appliedSites.add(CommunityEnhancementsRewriter.applyKeepReactionAnimations(doc, stringIds, m))
                    is HermesMutation.InjectVietnameseCaptionPresets ->
                        appliedSites.addAll(
                            CommunityEnhancementsRewriter.applyInjectVietnameseCaptionPresets(doc, stringIds, m).sites,
                        )
                    is HermesMutation.UnlockMonthlyRewind247 ->
                        appliedSites.addAll(
                            CommunityEnhancementsRewriter.applyUnlockMonthlyRewind247(doc, stringIds, m).sites,
                        )
                    is HermesMutation.CapCameraPhotoResolution ->
                        appliedSites.add(
                            CommunityEnhancementsRewriter.applyCapCameraPhotoResolution(doc, stringIds, m),
                        )
                    is HermesMutation.FasterPhotoFallback ->
                        appliedSites.add(
                            CommunityEnhancementsRewriter.applyFasterPhotoFallback(doc, stringIds, m),
                        )
                    is HermesMutation.CommandChannel ->
                        appliedSites.addAll(Wave5Stage1Rewriter.applyCommandChannel(doc, stringIds, m).sites)
                    is HermesMutation.AppChatLock ->
                        appliedSites.addAll(Wave5Stage1Rewriter.applyAppChatLock(doc, stringIds, m).sites)
                    is HermesMutation.DefaultStartTab ->
                        appliedSites.addAll(Wave5Stage1Rewriter.applyDefaultStartTab(doc, stringIds, m).sites)
                    is HermesMutation.SelfieScreenFlash ->
                        appliedSites.addAll(Wave5Stage1Rewriter.applySelfieScreenFlash(doc, stringIds, m).sites)
                    is HermesMutation.AlwaysOnTorch ->
                        appliedSites.addAll(AlwaysOnTorchRewriter.applyAlwaysOnTorch(doc, stringIds, m).sites)
                    is HermesMutation.FriendDirectorySync ->
                        appliedSites.addAll(Wave5Stage2Rewriter.applyFriendDirectorySync(doc, stringIds, m).sites)
                    is HermesMutation.LocalFriendMute ->
                        appliedSites.addAll(Wave5Stage2Rewriter.applyLocalFriendMute(doc, stringIds, m).sites)
                    is HermesMutation.BulkSaveMoments ->
                        appliedSites.addAll(Wave5Stage2Rewriter.applyBulkSaveMoments(doc, stringIds, m).sites)
                    is HermesMutation.ChatExport ->
                        appliedSites.addAll(Wave5Stage2Rewriter.applyChatExport(doc, stringIds, m).sites)
                    is HermesMutation.VideoPlaybackControl ->
                        appliedSites.addAll(Wave5Stage2Rewriter.applyVideoPlaybackControl(doc, stringIds, m).sites)
                    is HermesMutation.KeepDeletedMoments ->
                        appliedSites.addAll(Wave9HermesRewriter.applyKeepDeletedMoments(doc, stringIds, m).sites)
                    is HermesMutation.ShowEmailLogin ->
                        appliedSites.addAll(Wave9HermesRewriter.applyShowEmailLogin(doc, stringIds, m).sites)
                    is HermesMutation.CustomGoldColor ->
                        appliedSites.addAll(Wave9HermesRewriter.applyCustomGoldColor(doc, stringIds, m).sites)
                    is HermesMutation.AlwaysShowZoomButton ->
                        appliedSites.addAll(Wave9HermesRewriter.applyAlwaysShowZoomButton(doc, stringIds, m).sites)
                    is HermesMutation.UnlockCameraDebugOverlay ->
                        appliedSites.addAll(Wave10HermesRewriter.applyUnlockCameraDebugOverlay(doc, stringIds, m).sites)
                    is HermesMutation.UnlockGroupsAndRollcall ->
                        appliedSites.addAll(
                            claimGuardedSites(Wave10HermesRewriter.applyUnlockGroupsAndRollcall(doc, stringIds, m).sites, entry),
                        )
                    is HermesMutation.SpoofMusicCaption ->
                        appliedSites.addAll(Wave11HermesRewriter.applySpoofMusicCaption(doc, stringIds, m).sites)
                    is HermesMutation.SpoofStarSignSeason ->
                        appliedSites.addAll(Wave11HermesRewriter.applySpoofStarSignSeason(doc, stringIds, m).sites)
                    is HermesMutation.ForceSelfCelebrityBadge ->
                        appliedSites.addAll(Wave11HermesRewriter.applyForceSelfCelebrityBadge(doc, stringIds, m).sites)
                    is HermesMutation.UnlockHistoryCacheAndEvents ->
                        appliedSites.addAll(
                            claimGuardedSites(Wave11HermesRewriter.applyUnlockHistoryCacheAndEvents(doc, stringIds, m).sites, entry),
                        )
                }
            } catch (ex: RuntimeException) {
                // Keep going so one patch run reports every incompatible patch at once; the partially
                // mutated document is discarded because throwIfFailed aborts before toFinalBytes().
                failures.add(MutationFailure(entry, ex))
            }
        }
        throwIfFailed(failures)

        return BatchPatchResult(bytes = doc.toFinalBytes(), appliedSites = appliedSites)
    }

    internal fun hermesIdentifierHash(value: String): Int = HbcDocument.hermesIdentifierHash(value)

    /** Strings resolved opportunistically by the RNFBConfigModule guard (absent on some RN architectures). */
    private val OPTIONAL_STRINGS = setOf("__turboModuleProxy", "nativeModuleProxy", "getConstants")

    private fun deduplicateSingletonEntries(entries: List<TaggedMutation>): List<TaggedMutation> {
        val seenSingletons = HashSet<HermesMutation>()
        val out = ArrayList<TaggedMutation>(entries.size)
        for (entry in entries) {
            val m = entry.mutation
            val isSingleton = m is HermesMutation.CommandChannel ||
                m is HermesMutation.AppChatLock ||
                m is HermesMutation.FriendDirectorySync ||
                m is HermesMutation.BulkSaveMoments ||
                m is HermesMutation.ChatExport ||
                m is HermesMutation.InjectVietnameseCaptionPresets
            if (isSingleton && !seenSingletons.add(m)) continue
            out.add(entry)
        }
        return out
    }

    private class MutationFailure(val entry: TaggedMutation, val cause: RuntimeException) {
        val line: String
            get() = "[${entry.ownerPatch}] ${entry.mutation.label}: ${cause.message ?: cause.javaClass.simpleName}"
    }

    /**
     * Throws one [IllegalArgumentException] describing every recorded failure, tagged by owning patch.
     * A single failure keeps the legacy `[Patch] label: reason` message; multiple failures list each
     * line plus the distinct patch names to deselect, with remaining causes attached as suppressed.
     */
    private fun throwIfFailed(failures: List<MutationFailure>) {
        if (failures.isEmpty()) return
        if (failures.size == 1) {
            val only = failures.single()
            throw IllegalArgumentException(only.line, only.cause)
        }
        val owners = failures.map { it.entry.ownerPatch }.distinct()
        val message = buildString {
            append(failures.size).append(" Hermes bundle mutations failed across ")
            append(owners.size).append(" patch(es): ").append(owners.joinToString(", "))
            append(". Deselect these patches or use a supported Locket version.")
            for (f in failures) append("\n- ").append(f.line)
        }
        val error = IllegalArgumentException(message, failures.first().cause)
        for (f in failures.drop(1)) error.addSuppressed(f.cause)
        throw error
    }

    private fun collectRequiredStrings(mutations: List<HermesMutation>): Set<String> = buildSet {
        for (m in mutations) {
            when (m) {
                is HermesMutation.RemoteConfigReturnConst -> {
                    add(m.functionName); add(m.getterMethodName); add(m.configKey)
                }
                is HermesMutation.FunctionEarlyReturn -> {
                    add(m.functionName); addAll(m.requiredStrings)
                }
                is HermesMutation.GeneratorEarlyReturn -> {
                    add(m.functionName); addAll(m.requiredStrings)
                }
                is HermesMutation.ReplaceCallStringConst -> {
                    add(m.functionName); add(m.calleeName); add(m.fromValue); add(m.toValue)
                    addAll(m.requiredStrings)
                }
                is HermesMutation.ForceEntryJumpTrue -> {
                    add(m.functionName); addAll(m.requiredStrings)
                }
                is HermesMutation.EnableCameraRollVideoUpload -> {
                    addAll(VideoUploadRewriter.REQUIRED_STRINGS)
                    m.maxSizeValueKey?.let { key ->
                        add(key)
                        add("__turboModuleProxy"); add("nativeModuleProxy")
                        add("RNFBConfigModule"); add("getConstants")
                    }
                }
                is HermesMutation.GuardWithRNFBConfig -> {
                    add(m.functionName); add(m.configKey); addAll(m.requiredStrings)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule"); add("getConstants")
                }
                is HermesMutation.GuardIntWithRNFBConfig -> {
                    add(m.functionName); add(m.configKey); addAll(m.requiredStrings)
                    m.valueKey?.let(::add)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule"); add("getConstants")
                }
                is HermesMutation.GuardDoubleWithRNFBConfig -> {
                    add(m.functionName); add(m.configKey); addAll(m.requiredStrings)
                    m.valueKey?.let(::add)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule"); add("getConstants")
                }
                is HermesMutation.UpgradeCameraQualityAndVideoConfig -> {
                    add("?anon_0_"); add("takeSnapshot"); add("saveToTemporaryFileAsync")
                    add("Camera is not ready for a snapshot"); add("jpg")
                    add("getAndroidCameraVideoRecordingConfig"); add("android_camera_video_recording")
                    add("default"); add("gold"); add("maximumDuration"); add("size"); add("fileType"); add("mp4")
                    add(m.videoResolutionValueKey); add(m.maxDurationValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockAllCaptionOverlays -> {
                    add("isItemEnabled"); add("parseAndroidOverlayItemsEnabled"); add("dailyStartHour")
                    add("source"); add("local"); add("caption"); add("type"); add("has")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockMomentSavingAndSharing -> {
                    add("useCurrentHistoryMoment"); add("celebrity"); add("canShare"); add("isOwnMoment")
                    add(""); add("tiktok_watermark"); add("tikTokWatermark"); add("moment_uids")
                    add("?anon_0_"); add("Error watermarking memory image"); add("useShareMoment")
                    add("getCdnDownloadUrl"); add("thumbnail_url"); add("video_url"); add("jpg"); add("mp4")
                    add("markImage"); add("open")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.GuardChatReadReceipts -> {
                    add(""); add("t7"); add("t24"); add("?anon_0_")
                    add("active"); add("markAsRead"); add("conversation_uid")
                    add("groupChatOp"); add("group_id"); add("setLastRead"); add("lastReadAt"); add("unread")
                    add("ConversationHeader"); add("useConversations"); add("conversations")
                    add("useAuthState"); add("authUserId"); add("uid"); add("isRead"); add("latestMessage"); add("data")
                    add("ConversationBaseHeader"); add("Header"); add("headerRight"); add("ic_vertical_ellipsis")
                    add("avatarTitleSpacer"); add("titleSpinner"); add("useFriends"); add("useContacts"); add("HEADER_HEIGHT")
                    add("navigation"); add("setParams"); add("route"); add("params")
                    add("ExistingGroupHeader"); add("useGroupById"); add("isGroupMember"); add("useState")
                    add("groupId"); add("userId"); add("createdAt")
                    add("View"); add("TouchableOpacity"); add("LocketVectorDrawable"); add("resourceName"); add("tintColor")
                    add("style"); add("onPress"); add("disabled"); add("opacity"); add("activeOpacity")
                    add("hitSlop"); add("top"); add("bottom"); add("left"); add("right")
                    add("width"); add("height"); add("padding"); add("WHITE"); add("default")
                    add("jsx"); add("children"); add("bind"); add("ic_eye"); add("ic_eye_slash")
                    add("type"); add("id"); add("set"); add("timestamp"); add("actions"); add("Date"); add("now")
                    add("markMomentAsViewed"); add("addViewedMoment"); add("momentUid"); add("android_mark_moment_as_viewed")
                    add("locket"); add(":"); add("VolumeKeyModule"); add("addListener")
                    add("JSON"); add("parse"); add("string"); add("0")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.GhostMomentManualView -> {
                    add(""); add("androidMarkMomentAsViewed"); add("markMomentAsViewed")
                    add("addViewedMoment"); add("momentUid"); add("HistoryProvider"); add("viewedMomentUids")
                    add("historyDispatchV2"); add("includes"); add("HistoryCellMetadata"); add("itsMe"); add("canonical_uid")
                    add("groupId"); add("firstName"); add("senderFirstName"); add("senderUserId"); add("groupName")
                    add("createdAt"); add("showGoldBadge"); add("showCelebrityBadge")
                    add("profilePictureUrl"); add("captionOverlay"); add("group_id"); add("user")
                    add("ConversationBaseHeader"); add("headerRight"); add("ic_vertical_ellipsis")
                    add("avatarTitleSpacer"); add("titleSpinner"); add("useFriends"); add("useContacts"); add("HEADER_HEIGHT")
                    add("markAsRead"); add("read_receipts"); add("conversation_uid"); add("conversations"); add("data")
                    add("group_id"); add("lastReadAt"); add("unread"); add("navigation"); add("setParams")
                    add("actions"); add("timestamp"); add("Date"); add("now")
                    add("useState"); add("TouchableOpacity"); add("LocketVectorDrawable")
                    add("resourceName"); add("tintColor"); add("style"); add("onPress"); add("disabled")
                    add("opacity"); add("activeOpacity"); add("hitSlop"); add("top"); add("bottom"); add("left"); add("right")
                    add("width"); add("height"); add("padding"); add("marginLeft")
                    add("WHITE"); add("WHITE40"); add("default")
                    add("jsx"); add("jsxs"); add("View"); add("flexDirection"); add("row")
                    add("alignItems"); add("center"); add("justifyContent"); add("children")
                    add("bind"); add("ic_eye"); add("ic_eye_slash"); add("type"); add("id"); add("set")
                    add("locket"); add(":"); add("VolumeKeyModule"); add("addListener"); add("0")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockUnsendAndDelete -> {
                    add("t25"); add("androidUnsendMessageEnabled"); add("unsend"); add("report_message")
                    add("createdAt"); add("GroupConversation"); add("useGroupsActions"); add("authUserId")
                    add("draftId"); add("report_message_in_process"); add("t18"); add("group_leave_title")
                    add("deleteMessages"); add("t"); add("id"); add("senderId"); add("deleteMessage")
                    add("bind"); add("title"); add("message"); add("text"); add("type"); add("buttons")
                    add("onPress"); add("unsend_message_confirmation_title"); add("unsend_message_confirmation_body")
                    add("cancel"); add("destructive"); add("?anon_0_"); add("groupChatOp"); add("group_id")
                    add("message_id"); add("validateFunctionResponseWithNestedData")
                    add("applyOptimisticReactionAdded"); add("Failed to add group reaction")
                    add("useCurrentHistoryMoment"); add("celebrity"); add("canShare"); add("isOwnMoment")
                    add("canDelete")
                    add("t16"); add(""); add("hasDeletedFirstPhoto"); add("user")
                    add("delete_first_photo_alert_title"); add("delete_photo_globally_confirmation")
                    add(m.skipConfirmKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockUnlimitedCaptions -> {
                    add(""); add("MULTILINE_MAX_LINES"); add("MULTILINE_MAX_CHARS"); add("MAX_CHARS")
                    add("BasicCaptionOverlayWrapperForSentOverlayItem"); add("max_lines")
                    add("numberOfLines"); add("Caption")
                    add(m.maxLinesValueKey); add(m.maxMultilineCharsValueKey)
                    add(m.maxSingleLineCharsValueKey); add(m.uncapHistoryValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockQrCode -> {
                    add("androidQrCodeConfig"); add("android_qr_code_config"); add("QrCodeConfigJsonCodec")
                    add("profileEnabled"); add("scanningEnabled")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.CustomQuickReactions -> {
                    add("quickReactionParams"); add("quick_reaction_params")
                    add("Invalid JSON in quick_reaction_params"); add("String"); add("fromCodePoint")
                    add("concat"); add("suggestions_enabled"); add("default_reactions")
                    add("default_bonus_count"); add("frequency_weight"); add("time_weight")
                    add("split"); add("|"); add(m.emojisValueKey); add(m.suggestionsValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockCatchUpPreview -> {
                    add("AccountManagementSheet"); add("debugMenuEnabled"); add("Debug")
                    add("androidCatchUpEnabled"); add("Catch-Up Preview"); add("jsx")
                    add("Section"); add("Cell"); add("LocketVectorDrawable"); add("ic_photo_library")
                    add("catchUpPreviewIcon"); add("resourceName"); add("style"); add("icon")
                    add("title"); add("onPress"); add("children")
                    add("t2"); add("expoConfig"); add("extra"); add("isBeta"); add("flatMap")
                    add("momentTimestampMillis"); add("lastSeenMs"); add("latestMomentTimestampMs")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnmirrorFrontCameraSelfie -> {
                    add("?anon_0_"); add(""); add("Camera ref is null in captureButtonOnPress")
                    add("capturedImage"); add("back"); add("front"); add("type"); add("isMirrored")
                    add("HomeImageCrop"); add("HomeCapturedVideo"); add("style"); add("uri")
                    add("transform"); add("scaleX")
                    add("isPortrait"); add("originX"); add("originY"); add("Invalid image dimensions: ")
                    add("format"); add("size"); add("quality")
                    add("ImageManipulator"); add("renderAsync"); add("saveAsync"); add("crop")
                    add("flip"); add("horizontal")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.FixHistoryReactionPayload -> {
                    add("?anon_0_"); add(""); add("owner_uid"); add("reaction"); add("intensity")
                    add("reactToMoment"); add(m.propertyName)
                }
                is HermesMutation.InjectSettingsRowInAccountManagementSheet -> {
                    add("AccountManagementSheet"); add("ActivityIndicator"); add("betaFeaturesEnabled")
                    add("jsx"); add("Cell"); add("LocketVectorDrawable"); add("giftIcon"); add("ic_settings")
                    add("resourceName"); add("style"); add("icon"); add("title"); add("onPress")
                    add("Linking"); add("openURL"); add("bind"); add(m.rowTitle); add(m.deepLinkUrl)
                }
                is HermesMutation.ForceGoldAvatarRing -> {
                    add("getDynamicStyles"); add("OUTER_CIRCLE_SIZE_VARIANTS"); add("withBorderInGold")
                    add("DEFAULT_BORDER_COLOR"); add("YELLOW"); add("__turboModuleProxy"); add("nativeModuleProxy")
                    add("RNFBConfigModule"); add("getConstants"); add(m.configKey)
                }
                is HermesMutation.ForceSelfGoldBadge -> {
                    add(""); add("currentUser"); add("mutateUser"); add("updateCurrentUser")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey); add("Object"); add("assign")
                    add("badge"); add(m.badgeValue)
                }
                is HermesMutation.BypassCaptureMethodTakePhoto -> {
                    add("?anon_0_"); add("Camera ref is null in captureButtonOnPress")
                    add("isApiLevelInRange"); add("captureMethod"); add("takePhoto")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.GuardInitialCameraFacing -> {
                    add("Home"); add("useCameraDevice"); add("cameraPosition")
                    add("useState"); add("front"); add("back")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.ReturnTrueFromAsyncCaptureOverrides -> {
                    add("applyCaptureOverrides"); add("CameraConfig"); add("setCaptureOverrides")
                }
                is HermesMutation.FilterSnapshotFallbackCatch -> {
                    add("?anon_0_"); add("Camera ref is null in captureButtonOnPress")
                    add("takeSnapshotFallback"); add("message"); add("Camera is not ready for a snapshot")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.ZoomTapStops -> {
                    add("getNextZoomValue")
                    add(m.stopsValueKey)
                    add("string"); add("JSON"); add("parse")
                    add("Array"); add("isArray"); add("length")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.ExactTimestamps -> {
                    add("shortDateString"); add("createdAtString"); add("getShortDateString")
                    add("conversationsStateReducer")
                    add("isValid"); add("DateTime"); add("now"); add("then"); add("diff")
                    add("a few seconds"); add("minus"); add("minutes"); add("weeks"); add("just_now")
                    add("hasSame"); add("day"); add("year"); add("as"); add("days")
                    add("toLocaleString"); add("hour"); add("minute"); add("hour12")
                    add("weekday"); add("month"); add("2-digit"); add("short"); add("numeric")
                    add("showsTimestamp"); add("createdAt"); add("conversations"); add("deletedMessageUids")
                    add(m.hour12ValueKey); add(m.alwaysShowInChatValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.AntiUnsend -> {
                    add("ConversationsProvider"); add("useAuthState"); add("authUserId")
                    add("conversationsStateReducer"); add("?anon_0_")
                    add("deletedMessageUids"); add("showsTimestamp"); add("pendingDeletions")
                    add("conversations"); add("messages"); add("latestMessage"); add("isRead"); add("changedConversations")
                    add("fromSnapshot"); add("snapshotWindowOldestTimestamp")
                    add("uid"); add("messageUid"); add("sender"); add("createdAt"); add("reactions")
                    add("findIndex"); add("splice"); add("push"); add("sort"); add("slice"); add("length")
                    add("body"); add("string"); add("startsWith"); add("number")
                    add("Object"); add("assign"); add("Date"); add("now")
                    add("locket"); add(":"); add("unsend"); add("VolumeKeyModule"); add("addListener")
                    add("op"); add("c"); add("m"); add("u"); add("t"); add("d"); add("s"); add("id"); add("list"); add("data")
                    add("select"); add("from"); add("where"); add("and"); add("eq"); add("or"); add("gte"); add("ne")
                    add("groupId"); add("senderId"); add("isNull"); add("deletedAt"); add("orderBy"); add("desc")
                    add("sentAt"); add("limit"); add("reachedBeginning"); add("bodyJson")
                    add("JSON"); add("parse"); add("stringify"); add("type"); add("text"); add("content")
                    add("["); add("removed"); add("]"); add(" "); add("")
                    add(m.badgeValueKey); add(m.modeValueKey); add(m.retentionValueKey); add(m.vaultDataKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.CopyText -> {
                    add("BasicCaptionOverlayWrapperForSentOverlayItem"); add("getBodyText")
                    add("Caption"); add("View"); add("style"); add("children"); add("props")
                    add("type"); add("text"); add("content"); add("moment"); add("caption"); add("")
                    add("string"); add("onTouchStart"); add("onTouchEnd"); add("onTouchCancel")
                    add("locket"); add(":"); add("copy")
                    add("VolumeKeyModule"); add("addListener"); add("apply"); add("bind")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.FullResAvatarSave -> {
                    add("AvatarV2InnerCircle")
                    add("contactOrUser"); add("profile_picture_url"); add("LocketVectorDrawable")
                    add("Image"); add("uri"); add("source"); add("jsx"); add("View")
                    add("onTouchStart"); add("onTouchEnd"); add("onTouchCancel")
                    add("children"); add("string"); add("locket"); add(":"); add("avatar")
                    add("VolumeKeyModule"); add("addListener"); add("apply"); add("bind")
                    add("__turboModuleProxy"); add("nativeModuleProxy")
                }
                is HermesMutation.VolumeZoomAndTimer -> {
                    add(""); add("useVolumeKeys"); add("Home")
                    add("onPress"); add("onLongPressStart"); add("onLongPressEnd"); add("useEffect")
                    add("VolumeKeyEvent"); add("press"); add("longPressStart"); add("longPressEnd")
                    add("type"); add("key"); add("value"); add("timer"); add("zoom"); add("countdown")
                    add("fire"); add("end")
                    add("useZoom"); add("useCameraDevice"); add("useSharedValue"); add("CameraZoomOverlay")
                    add("onCameraTypeChange")
                    add("onStartRecording"); add("onStopRecording")
                    add("putCenterCircleInRecordingMode"); add("handleStartVideoRecording")
                    add("useImperativeHandle"); add("reset"); add("startLongPress")
                    add("releaseLongPressFromTimeout"); add("CAPTURE_BUTTON_SHOULD_RESET")
                    add("HomeCameraType"); add("VIDEO"); add("isRecording")
                    add("hardware-tap"); add("software-long-press"); add("hardware-long-press")
                    add("current"); add("tap")
                    add("up"); add("down"); add("minZoom"); add("maxZoom"); add("set"); add("withTiming")
                    add("duration"); add("string"); add("JSON"); add("parse"); add("Array"); add("isArray")
                    add("length")
                    add("locket"); add(":"); add("VolumeKeyModule"); add("addListener")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.StreakNudgeSilencer -> {
                    add("getAvailableNotificationSettings"); add("androidNotificationPreferences")
                    add("new_moments"); add("memory_moments"); add("rollcall_prompt")
                    add("new_rollcall_posts"); add("daily_reminder"); add("live_activities")
                    add("getStreakConfig"); add("streak_config"); add("enabled")
                    add("enableStreakRecord"); add("minimumDisplayCount")
                    add("widgetStreakVisibilitySettingEnabled"); add("calendarMinimumStreakVisualizationCount")
                    add(m.configKey); add(m.hideStreakCountersValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.ShowUsernamesInFriendLists -> Unit
                is HermesMutation.InjectExtraCaptionPresets -> Unit
                is HermesMutation.KeepReactionAnimations -> {
                    add("Easing"); add("quad"); add("easing"); add("reduceMotion")
                }
                is HermesMutation.InjectVietnameseCaptionPresets -> {
                    add("overlayItems"); add(m.configKey); add(m.payloadValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.UnlockMonthlyRewind247 -> {
                    add("androidWidgetRewindMonthlySchedule")
                    add("widget_rewind_monthly_schedule"); add("RewindScheduleJsonCodec")
                    add(m.configKey); add(m.scheduleValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.CapCameraPhotoResolution -> {
                    add("usePhotoOutput"); add("CommonResolutions"); add("UHD_4_3"); add("FHD_4_3")
                }
                is HermesMutation.FasterPhotoFallback -> {
                    add("usePhotoOutput"); add("qualityPrioritization"); add("balanced"); add("speed")
                }
                is HermesMutation.CommandChannel -> {
                    add("MainNavigator"); add("useNavigationContainerRef"); add("useAuthState")
                    add("useNavigationMode"); add("main_navigation"); add("active")
                    add("incrementSessionCount"); add("AppState"); add("addEventListener")
                    add("VolumeKeyEvent"); add("remove"); add("DeviceEventEmitter"); add("addListener")
                    add("object"); add("string"); add("type"); add("key"); add("navigate"); add("isReady")
                    add("NativeModules"); add("VolumeKeyModule")
                    add("__turboModuleProxy"); add("nativeModuleProxy")
                    add("value"); add("cellular"); add("friends"); add("moments"); add("conversations")
                    add("chat"); add("commands"); add("function")
                    add("locket"); add(":"); add("[]"); add("")
                    add("JSON"); add("parse"); add("stringify")
                    add("Object"); add("values"); add("slice"); add("length")
                    add("authUserId"); add("hiddenFriendUids")
                    add("index"); add("total"); add("uid"); add("items")
                }
                is HermesMutation.AppChatLock -> {
                    add("HomeTabs"); add("HomeTabsProvider"); add("ConversationStack")
                    add("Conversation"); add("GroupConversation"); add("Home"); add("focus")
                    add("logNavigationTabFocused"); add("name")
                    add("locket"); add(":"); add("lock"); add("chat"); add("0"); add("1")
                    add("VolumeKeyModule"); add("addListener")
                    add("__turboModuleProxy"); add("nativeModuleProxy")
                }
                is HermesMutation.DefaultStartTab -> {
                    add("HomeTabs"); add("HomeTabsProvider"); add("ConversationStack")
                    add("Conversation"); add("GroupConversation"); add("tabBar")
                    add("initialRouteName"); add("chat")
                    add("Home"); add("scrollToHistory"); add("HomeFauxFlash"); add("useCameraDevice")
                    add("useEffect"); add("history"); add("setTimeout")
                    add(m.configKey); add(m.coldStartKey); add(m.targetValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.SelfieScreenFlash -> {
                    add(""); add("?anon_0_"); add("HomeFauxFlash"); add("fauxFlash")
                    add("WHITE"); add("backgroundColor"); add("StyleSheet"); add("string"); add("number")
                    add("setBrightnessAsync"); add("set")
                    add("capture_with_flash"); add("CAPTURE_BUTTON_SHOULD_RESET"); add("setTimeout")
                    add("withDelay"); add("withTiming"); add("duration"); add("capture-preview"); add("value")
                    add("locket"); add(":"); add("flash"); add("1"); add("0")
                    add("VolumeKeyModule"); add("addListener")
                    add(m.configKey); add(m.toneValueKey); add(m.settleDelayValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.AlwaysOnTorch -> {
                    add("Home"); add(""); add("CameraOverlayButton")
                    add("useCameraDevice"); add("HomeCaptureStage"); add("VIDEO_RECORDING")
                    add("torchMode"); add("torch"); add("useState"); add("off"); add("on")
                    add("back"); add("front"); add("hasTorch")
                    add("POSTCAPTURE"); add("SENDING"); add("MEDIA_LOADING"); add("PRECAPTURE"); add("runOnUI")
                    add("useCameraDebugOverlayEnabled"); add("onPreviewStarted"); add("onPreviewStopped"); add("isActive")
                    add("HapticPressable"); add("withHapticFeedback"); add("isDisabled"); add("animatedStyle")
                    add("onPress"); add("onPressIn"); add("hitSlop"); add("disabled"); add("children"); add("style")
                    add("jsx"); add("c"); add("onLongPress"); add("delayLongPress"); add("bind"); add("number")
                    add("onToggleFlash"); add("flashMode"); add("ic_flash_small"); add("WHITE"); add("YELLOW")
                    add("default"); add("backgroundColor"); add("#000000")
                    add("isCameraRollEnabled"); add("onCameraRollPress"); add("flashAvailable")
                    add("GOLD_PRIMARY"); add("ic_flash_big_off"); add("ic_flash_big_on")
                    add("IconButton"); add("iconContainer"); add("borderRadius")
                    add(m.configKey); add(m.holdDelayValueKey); add(m.autoOffValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.FriendDirectorySync -> {
                    add("MainNavigator"); add("useNavigationContainerRef"); add("useAuthState")
                    add("useNavigationMode"); add("main_navigation"); add("AppState")
                    add("addEventListener"); add("NativeModules")
                    add("FriendsProvider"); add("authUserId"); add("friends")
                    add("friendsMinusHidden"); add("hiddenFriendUids")
                    add("setFriendsCount"); add("MMKVStorage"); add("WIDGET_SHARED_STORAGE_KEYS")
                    add("FRIENDS_OBJECTS"); add("stringify")
                    add("locket"); add(":"); add("VolumeKeyModule"); add("addListener")
                    add("__turboModuleProxy"); add("nativeModuleProxy")
                }
                is HermesMutation.LocalFriendMute -> {
                    add("isVisibleInHistory"); add("user"); add("group_id")
                    add("friendsUids"); add("hiddenFriendUids"); add("authUserId")
                    add("resolveCatchUpStack"); add("enabled"); add("lastSeenMs")
                    add("cachedMoment"); add("historyMoments"); add("currentUserUid")
                    add("Array"); add("isArray"); add("includes"); add("length")
                    add("string"); add("JSON"); add("parse")
                    add(m.configKey); add(m.mutedUidsValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.BulkSaveMoments -> {
                    add("HistoryProvider"); add("useAuthState"); add("authUserId")
                    add("moments"); add("filteredAndSorted")
                }
                is HermesMutation.ChatExport -> {
                    add("ConversationsProvider"); add("useAuthState"); add("authUserId")
                    add("conversations")
                }
                is HermesMutation.VideoPlaybackControl -> {
                    add("useCatchUpPrefetch"); add("getCatchUpPrefetchMedia")
                    add("PixelRatio"); add("getPixelSizeForLayoutSize"); add("")
                    add("videosBeingCachedAtom"); add("VideoMoment"); add("cacheVideoAsync")
                    add("purgeVideoCache"); add("memo"); add("cacheSizeMB")
                    add("videoUrl"); add("thumbnailUrl"); add("shouldVideoPlay")
                    add("isLocalMoment"); add("onPlaybackStateChanged"); add("disableFocus"); add("size")
                    add("useState"); add("useEffect"); add("useMemo"); add("View"); add("Video")
                    add("uri"); add("muted"); add("Video loading error")
                    add("onTouchStart"); add("onTouchEnd"); add("nativeEvent")
                    add("pageX"); add("pageY"); add("timestamp"); add("number")
                    add("Math"); add("abs"); add("always"); add("off")
                    add("PagerPage"); add("setActiveReactionsToPlay"); add("currentMomentIndex")
                    add("currentScreen"); add("capture"); add("history"); add("isFocused")
                    add(m.configKey); add(m.autoplayModeValueKey)
                    add(m.startMutedValueKey); add(m.cellularValueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.KeepDeletedMoments -> {
                    add(""); add("deletedMoments"); add("moments"); add("splice")
                    add("user"); add("authUserId"); add("deletedMessageUids")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.ShowEmailLogin -> {
                    add("androidAuthConfig"); add("android_auth_config")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.CustomGoldColor -> {
                    add("#FFD871"); add("#FFFFFF"); add(m.replacementHex.trim().uppercase())
                }
                is HermesMutation.AlwaysShowZoomButton -> {
                    add("Home"); add("useCameraDevice"); add("HomeCaptureStage")
                    add("minZoom"); add("neutralZoom")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockCameraDebugOverlay -> {
                    add("useCameraDebugOverlayEnabled")
                    add("CAMERA_DEBUG_OVERLAY_ENABLED_KEY"); add("expoConfig"); add("extra"); add("isBeta")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockGroupsAndRollcall -> {
                    add("groupsFeatureMode"); add("groups_feature_mode"); add("enabled")
                    add("groupsUserLimit"); add("groups_user_limit"); add(m.groupsLimitValueKey)
                    add("androidRollcallEnabled"); add("android_rollcall_enabled")
                    add("androidRollcallNotificationsV2Enabled"); add("android_rollcall_notifications_v2_enabled")
                    add("androidPrivacyChoicesSettingEnabled"); add("android_privacy_choices_setting_enabled")
                    add("androidUploadFailureNotificationEnabled"); add("android_upload_failure_notification_enabled")
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.SpoofMusicCaption -> {
                    add("MusicCaptionOverlayWritePath"); add("setMusicCaptionData")
                    add("currentMusicProvider"); add("setIsChooseMusicProviderSheetOpen")
                    add("logMusicCaptionPickSongTapped"); add("apple"); add("apple_music")
                    add("RNFBFunctionsModule"); add("httpsCallable"); add("apply"); add("bind"); add("then")
                    add("request_type"); add("music"); add("provider"); add("source"); add("tap"); add("auto"); add("Object"); add("data")
                    add("DEFAULT"); add("us-central1"); add("getMomentOverlayData")
                    add("isValidMusicUrl"); add("URL"); add("protocol"); add("hostname"); add("https:")
                    add("spotify.com"); add(".spotify.com"); add("music.apple.com"); add(".music.apple.com")
                    add("endsWith"); add("slice"); add("."); add("youtube"); add("soundcloud")
                    add("__turboModuleProxy"); add("nativeModuleProxy")
                }
                is HermesMutation.SpoofStarSignSeason -> {
                    add("getStarSignSeason"); add("getMonth"); add("getDate"); add("starSignCaptionImageUrl")
                    add(m.configKey); add(m.valueKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.ForceSelfCelebrityBadge -> {
                    add("RegularHistoryCellMetadata"); add("itsMe"); add("showCelebrityBadge")
                    add("CelebBadge"); add("captionOverlay")
                    add(m.configKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
                is HermesMutation.UnlockHistoryCacheAndEvents -> {
                    add("androidJournalingCachedMonths"); add("android_journaling_cached_months")
                    add(m.cachedMonthsValueKey)
                    add("androidHistoryCacheIgnoreReachedEnd"); add("android_history_cache_ignore_reached_end")
                    add("maxFriendsCount"); add("max_friends_count"); add(m.maxFriendsValueKey)
                    add("getBirthdayFeatureConfig"); add("birthday_feature_config")
                    add("profile_menu"); add("prompt_interval"); add("show_frame")
                    add(m.configKey)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants")
                }
            }
        }
    }
}
