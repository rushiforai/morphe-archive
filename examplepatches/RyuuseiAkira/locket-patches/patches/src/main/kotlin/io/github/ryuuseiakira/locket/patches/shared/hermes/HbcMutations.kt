// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcMutations.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Declarative Hermes HBC v96 mutations & single-pass batch orchestrator

package io.github.ryuuseiakira.locket.patches.shared.hermes

import java.io.OutputStream
import kotlin.reflect.KClass

private fun MutableSet<String>.addAllOf(vararg items: String) {
    for (item in items) add(item)
}

private fun MutableSet<String>.addRNFBConfigStrings() {
    add("__turboModuleProxy")
    add("nativeModuleProxy")
    add("RNFBConfigModule")
    add("getConstants")
}

/** Describes an HBC v96 bytecode mutation applied atomically within a single [HermesPatcher] pass. */
sealed class HermesMutation {
    abstract val label: String

    /**
     * Deduplication key for singleton mutations. Defaults to the concrete subtype class so
     * feature-level mutations are safely deduplicated by default; repeatable generic mutations
     * override this to `null`.
     */
    internal open val singletonKey: KClass<out HermesMutation>?
        get() = this::class

    /** Strings resolved opportunistically without failing the batch when absent from the bundle. */
    internal open val optionalStrings: Set<String>
        get() = DEFAULT_OPTIONAL_STRINGS

    /** Optional pre-pass to repurpose exclusive non-overlapping string slots before string ID resolution. */
    internal open fun prepareDocument(doc: HbcDocument) = Unit

    /** Collects every HBC string required (or opportunistically queried) by this mutation. */
    internal abstract fun collectRequiredStrings(out: MutableSet<String>)

    /** Collects function name string IDs that must be indexed before [apply] runs. */
    internal open fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) = Unit

    /** Applies this mutation against [doc] and returns every applied site. */
    internal abstract fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite>

    data class RemoteConfigReturnConst(
        val functionName: String,
        val getterMethodName: String,
        val configKey: String,
        val returnOpcode: Byte,
    ) : HermesMutation() {
        override val label: String
            get() = "RemoteConfigReturnConst($functionName:$configKey)"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(functionName, getterMethodName, configKey)
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(SimpleMutationsRewriter.applyRemoteConfigReturnConst(doc, stringIds, this))
    }

    data class FunctionEarlyReturn(
        val functionName: String,
        val replacement: ByteArray,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation() {
        override val label: String
            get() = "FunctionEarlyReturn($functionName)"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.add(functionName)
            out.addAll(requiredStrings)
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(SimpleMutationsRewriter.applyFunctionEarlyReturn(doc, stringIds, this))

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
    ) : HermesMutation() {
        override val label: String
            get() = "GeneratorEarlyReturn($functionName:${requiredStrings.firstOrNull().orEmpty()})"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.add(functionName)
            out.addAll(requiredStrings)
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(SimpleMutationsRewriter.applyGeneratorEarlyReturn(doc, stringIds, this))
    }

    data class ForceEntryJumpTrue(
        val functionName: String,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation() {
        override val label: String
            get() = "ForceEntryJumpTrue($functionName)"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.add(functionName)
            out.addAll(requiredStrings)
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(SimpleMutationsRewriter.applyForceEntryJumpTrue(doc, stringIds, this))
    }

    data class EnableCameraRollVideoUpload(
        val maxFileSizeBytes: Int = DEFAULT_VIDEO_PICKER_MAX_FILE_BYTES,
        val maxSizeValueKey: String? = null,
    ) : HermesMutation() {
        init {
            require(maxFileSizeBytes > 0) {
                "maxFileSizeBytes must be positive, got $maxFileSizeBytes."
            }
        }

        override val label: String
            get() = "EnableCameraRollVideoUpload(maxBytes=$maxFileSizeBytes)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAll(VideoUploadRewriter.REQUIRED_STRINGS)
            maxSizeValueKey?.let { key ->
                out.add(key)
                out.addRNFBConfigStrings()
            }
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("?anon_0_"))
            out.add(stringIds.getValue("Home"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            VideoUploadRewriter.applyEnableCameraRollVideoUpload(doc, stringIds, this).sites
    }

    data class GuardWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val stubReturnOpcode: Byte,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation() {
        override val label: String
            get() = "GuardWithRNFBConfig($functionName:$configKey)"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(functionName, configKey)
            out.addAll(requiredStrings)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(doc, stringIds, this).sites
    }

    data class GuardIntWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val intValue: Int,
        val requiredStrings: List<String> = emptyList(),
        val valueKey: String? = null,
    ) : HermesMutation() {
        override val label: String
            get() = "GuardIntWithRNFBConfig($functionName:$configKey=$intValue)"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(functionName, configKey)
            out.addAll(requiredStrings)
            valueKey?.let(out::add)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(doc, stringIds, this).sites
    }

    data class GuardDoubleWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val doubleValue: Double,
        val requiredStrings: List<String> = emptyList(),
        val valueKey: String? = null,
    ) : HermesMutation() {
        override val label: String
            get() = "GuardDoubleWithRNFBConfig($functionName:$configKey=$doubleValue)"

        override val singletonKey: KClass<out HermesMutation>?
            get() = null

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(functionName, configKey)
            out.addAll(requiredStrings)
            valueKey?.let(out::add)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(functionName))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            RNFBConfigGuardRewriter.applyGuardDoubleWithRNFBConfig(doc, stringIds, this).sites
    }

    data class UpgradeCameraQualityAndVideoConfig(
        val configKey: String = "android_use_thumbnails_in_timeline",
        val videoResolutionPx: Int = 1080,
        val maxDurationMs: Int = 15_000,
        val videoResolutionValueKey: String = "android_camera_video_recording",
        val maxDurationValueKey: String = "maximumDuration",
    ) : HermesMutation() {
        override val label: String
            get() = "UpgradeCameraQualityAndVideoConfig(${videoResolutionPx}p,${maxDurationMs}ms)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "?anon_0_", "takeSnapshot", "saveToTemporaryFileAsync",
                "Camera is not ready for a snapshot", "jpg",
                "getAndroidCameraVideoRecordingConfig", "android_camera_video_recording",
                "default", "gold", "maximumDuration", "size", "fileType", "mp4",
                videoResolutionValueKey, maxDurationValueKey, configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("?anon_0_"))
            out.add(stringIds.getValue("getAndroidCameraVideoRecordingConfig"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            MediaQualityRewriter.applyUpgradeCameraQualityAndVideoConfig(doc, stringIds, this).sites
    }

    data class UnlockAllCaptionOverlays(
        val configKey: String = "android_overlay_items_enabled",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockAllCaptionOverlays($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "isItemEnabled", "parseAndroidOverlayItemsEnabled", "dailyStartHour",
                "startDate", "endDate",
                "source", "local", "caption", "type", "has",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("isItemEnabled"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            OverlaysRewriter.applyUnlockAllCaptionOverlays(doc, stringIds, this).sites
    }

    data class UnlockMomentSavingAndSharing(
        val configKey: String = "android_history_share_config",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockMomentSavingAndSharing($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "useCurrentHistoryMoment", "celebrity", "canShare", "isOwnMoment",
                "", "tiktok_watermark", "tikTokWatermark", "moment_uids",
                "?anon_0_", "Error watermarking memory image", "useShareMoment",
                "getCdnDownloadUrl", "thumbnail_url", "video_url", "jpg", "mp4",
                "video/mp4", "type", "markImage", "open",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("useCurrentHistoryMoment"))
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("?anon_0_"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            MomentSaveShareRewriter.applyUnlockMomentSavingAndSharing(doc, stringIds, this).sites
    }

    data class GuardChatReadReceipts(
        val configKey: String = "read_receipts",
    ) : HermesMutation() {
        override val label: String
            get() = "GuardChatReadReceipts($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "t7", "t24", "?anon_0_",
                "active", "markAsRead", "conversation_uid",
                "groupChatOp", "group_id", "setLastRead", "lastReadAt", "unread",
                "ConversationHeader", "useConversations", "conversations",
                "useAuthState", "authUserId", "uid", "isRead", "latestMessage", "data",
                "ConversationBaseHeader", "Header", "headerRight", "ic_vertical_ellipsis",
                "avatarTitleSpacer", "titleSpinner", "useFriends", "useContacts", "HEADER_HEIGHT",
                "navigation", "setParams", "route", "params",
                "ExistingGroupHeader", "useGroupById", "isGroupMember", "useState",
                "groupId", "userId", "createdAt",
                "View", "TouchableOpacity", "LocketVectorDrawable", "resourceName", "tintColor",
                "style", "onPress", "disabled", "opacity", "activeOpacity",
                "hitSlop", "top", "bottom", "left", "right",
                "width", "height", "padding", "WHITE", "default",
                "jsx", "children", "bind", "ic_eye", "ic_eye_slash",
                "type", "id", "set", "timestamp", "actions", "Date", "now",
                "markMomentAsViewed", "addViewedMoment", "momentUid", "android_mark_moment_as_viewed",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("t7"))
            out.add(stringIds.getValue("t24"))
            out.add(stringIds.getValue("?anon_0_"))
            out.add(stringIds.getValue("ConversationHeader"))
            out.add(stringIds.getValue("ConversationBaseHeader"))
            out.add(stringIds.getValue("ExistingGroupHeader"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            ChatGhostRewriter.applyGuardChatReadReceipts(doc, stringIds, this).sites
    }

    data class GhostMomentManualView(
        val configKey: String = "android_mark_moment_as_viewed",
    ) : HermesMutation() {
        override val label: String
            get() = "GhostMomentManualView($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "androidMarkMomentAsViewed", "markMomentAsViewed",
                "addViewedMoment", "momentUid", "HistoryProvider", "viewedMomentUids",
                "historyDispatchV2", "includes", "HistoryCellMetadata", "itsMe", "canonical_uid",
                "groupId", "firstName", "senderFirstName", "senderUserId", "groupName",
                "createdAt", "showGoldBadge", "showCelebrityBadge",
                "profilePictureUrl", "captionOverlay", "group_id", "user",
                "ConversationBaseHeader", "headerRight", "ic_vertical_ellipsis",
                "avatarTitleSpacer", "titleSpinner", "useFriends", "useContacts", "HEADER_HEIGHT",
                "markAsRead", "read_receipts", "conversation_uid", "conversations", "data",
                "lastReadAt", "unread", "navigation", "setParams",
                "actions", "timestamp", "Date", "now",
                "useState", "TouchableOpacity", "LocketVectorDrawable",
                "resourceName", "tintColor", "style", "onPress", "disabled",
                "opacity", "activeOpacity", "hitSlop", "top", "bottom", "left", "right",
                "width", "height", "padding", "marginLeft",
                "WHITE", "WHITE40", "default",
                "jsx", "jsxs", "View", "flexDirection", "row",
                "alignItems", "center", "justifyContent", "children",
                "bind", "ic_eye", "ic_eye_slash", "type", "id", "set",
                "Object", "keys", "length",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("androidMarkMomentAsViewed"))
            out.add(stringIds.getValue("HistoryProvider"))
            out.add(stringIds.getValue("HistoryCellMetadata"))
            out.add(stringIds.getValue("ConversationBaseHeader"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            ChatGhostRewriter.applyGhostMomentManualView(doc, stringIds, this).sites
    }

    data class GhostReactWithoutViewing(
        val ghostMomentsConfigKey: String = "android_mark_moment_as_viewed",
        val reactUnseenConfigKey: String = "reactToMoment",
    ) : HermesMutation() {
        override val label: String
            get() = "GhostReactWithoutViewing($ghostMomentsConfigKey,$reactUnseenConfigKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "t3", "t0",
                "canonical_uid", "user", "currentUser", "uid",
                "getCatchUpViewedReceipt", "logSentReaction", "catch_up", "poll_caption",
                "ConversationBaseHeader", "headerRight",
                "avatarTitleSpacer", "titleSpinner", "useFriends", "useContacts", "HEADER_HEIGHT",
                "markAsRead", "read_receipts", "conversations", "conversation_uid",
                "group_id", "lastReadAt", "unread", "navigation", "setParams",
                "createdAt", "actions", "timestamp", "id", "data", "set",
                "Date", "now", "markMomentAsViewed", "android_mark_moment_as_viewed",
                "addViewedMoment", "type", "momentUid",
                ghostMomentsConfigKey, reactUnseenConfigKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("t3"))
            out.add(stringIds.getValue("t0"))
            out.add(stringIds.getValue("ConversationBaseHeader"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            ChatGhostRewriter.applyGhostReactWithoutViewing(doc, stringIds, this).sites
    }

    data class UnlockUnsendAndDelete(
        val configKey: String = "android_unsend_message_enabled",
        val skipConfirmation: Boolean = false,
        val skipConfirmKey: String = "unsend_message_confirmation_title",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockUnsendAndDelete($configKey,skipConfirm=$skipConfirmation)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "t25", "androidUnsendMessageEnabled", "unsend", "report_message",
                "createdAt", "GroupConversation", "useGroupsActions", "authUserId",
                "draftId", "report_message_in_process", "t18", "group_leave_title",
                "deleteMessages", "t", "id", "senderId", "deleteMessage",
                "bind", "title", "message", "text", "type", "buttons",
                "onPress", "unsend_message_confirmation_title", "unsend_message_confirmation_body",
                "cancel", "destructive", "?anon_0_", "groupChatOp", "group_id",
                "message_id", "validateFunctionResponseWithNestedData",
                "applyOptimisticReactionAdded", "Failed to add group reaction",
                "useCurrentHistoryMoment", "celebrity", "canShare", "isOwnMoment",
                "canDelete",
                "t16", "", "hasDeletedFirstPhoto", "user",
                "delete_first_photo_alert_title", "delete_photo_globally_confirmation",
                skipConfirmKey, configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("t25"))
            out.add(stringIds.getValue("GroupConversation"))
            out.add(stringIds.getValue("t18"))
            out.add(stringIds.getValue("?anon_0_"))
            out.add(stringIds.getValue("useCurrentHistoryMoment"))
            out.add(stringIds.getValue("t16"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            UnsendDeleteRewriter.applyUnlockUnsendAndDelete(doc, stringIds, this).sites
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
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockUnlimitedCaptions(lines=$maxLines,multi=$maxMultilineChars,single=$maxSingleLineChars,uncapHistory=$uncapHistoryLines)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "MULTILINE_MAX_LINES", "MULTILINE_MAX_CHARS", "MAX_CHARS",
                "BasicCaptionOverlayWrapperForSentOverlayItem", "max_lines",
                "numberOfLines", "Caption",
                maxLinesValueKey, maxMultilineCharsValueKey,
                maxSingleLineCharsValueKey, uncapHistoryValueKey,
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("BasicCaptionOverlayWrapperForSentOverlayItem"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CaptionAndMirrorRewriter.applyUnlockUnlimitedCaptions(doc, stringIds, this).sites
    }

    data class UnlockQrCode(
        val configKey: String = "android_qr_code_config",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockQrCode($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "androidQrCodeConfig", "android_qr_code_config", "QrCodeConfigJsonCodec",
                "profileEnabled", "scanningEnabled",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("androidQrCodeConfig"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyUnlockQrCode(doc, stringIds, this).sites
    }

    data class CustomQuickReactions(
        val configKey: String = "quick_reaction_params",
        val emojiCodePoints: List<IntArray>,
        val pinOrder: Boolean = true,
        val emojisValueKey: String = "default_reactions",
        val suggestionsValueKey: String = "suggestions_enabled",
    ) : HermesMutation() {
        override val label: String
            get() = "CustomQuickReactions($configKey,count=${emojiCodePoints.size},pinOrder=$pinOrder)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "quickReactionParams", "quick_reaction_params",
                "Invalid JSON in quick_reaction_params", "String", "fromCodePoint",
                "concat", "suggestions_enabled", "default_reactions",
                "default_bonus_count", "frequency_weight", "time_weight",
                "string", "split", "|", emojisValueKey, suggestionsValueKey,
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("quickReactionParams"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyCustomQuickReactions(doc, stringIds, this).sites

        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is CustomQuickReactions) return false
            if (configKey != other.configKey ||
                pinOrder != other.pinOrder ||
                emojisValueKey != other.emojisValueKey ||
                suggestionsValueKey != other.suggestionsValueKey ||
                emojiCodePoints.size != other.emojiCodePoints.size
            ) {
                return false
            }
            for (i in emojiCodePoints.indices) {
                if (!emojiCodePoints[i].contentEquals(other.emojiCodePoints[i])) return false
            }
            return true
        }

        override fun hashCode(): Int {
            var result = configKey.hashCode()
            for (arr in emojiCodePoints) {
                result = 31 * result + arr.contentHashCode()
            }
            result = 31 * result + pinOrder.hashCode()
            result = 31 * result + emojisValueKey.hashCode()
            result = 31 * result + suggestionsValueKey.hashCode()
            return result
        }
    }

    data class UnlockCatchUpPreview(
        val configKey: String = "android_catch_up_enabled",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockCatchUpPreview($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "AccountManagementSheet", "debugMenuEnabled", "Debug",
                "androidCatchUpEnabled", "Catch-Up Preview", "jsx",
                "Section", "Cell", "LocketVectorDrawable", "ic_photo_library",
                "catchUpPreviewIcon", "resourceName", "style", "icon",
                "title", "onPress", "children",
                "t2", "expoConfig", "extra", "isBeta", "flatMap",
                "momentTimestampMillis", "lastSeenMs", "latestMomentTimestampMs",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("AccountManagementSheet"))
            out.add(stringIds.getValue("t2"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyUnlockCatchUpPreview(doc, stringIds, this).sites
    }

    data class UnmirrorFrontCameraSelfie(
        val configKey: String = "is_mirrored",
    ) : HermesMutation() {
        override val label: String
            get() = "UnmirrorFrontCameraSelfie($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "?anon_0_", "", "Camera ref is null in captureButtonOnPress",
                "capturedImage", "back", "front", "type", "isMirrored",
                "HomeImageCrop", "HomeCapturedVideo", "style", "uri",
                "transform", "scaleX",
                "isPortrait", "originX", "originY", "Invalid image dimensions: ",
                "format", "size", "quality",
                "ImageManipulator", "renderAsync", "saveAsync", "crop",
                "flip", "horizontal",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("?anon_0_"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CaptionAndMirrorRewriter.applyUnmirrorFrontCameraSelfie(doc, stringIds, this).sites
    }

    data class FixHistoryReactionPayload(
        val propertyName: String = "from_memory",
    ) : HermesMutation() {
        override val label: String
            get() = "FixHistoryReactionPayload($propertyName)"

        override fun prepareDocument(doc: HbcDocument) {
            doc.repurposeExclusiveStringInPlace(
                candidates = HistoryReactionRewriter.FROM_MEMORY_CANDIDATES,
                targetValue = propertyName,
                requireIdentifier = true,
                maxStringId = 0xffff,
            )
        }

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "?anon_0_", "", "owner_uid", "reaction", "intensity",
                "reactToMoment", propertyName,
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("?anon_0_"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(HistoryReactionRewriter.applyFixHistoryReactionPayload(doc, stringIds, this))
    }

    data class InjectSettingsRowInAccountManagementSheet(
        val rowTitle: String = "Akira Patches",
        val deepLinkUrl: String = "com.locket.locket://x/extras",
    ) : HermesMutation() {
        override val label: String
            get() = "InjectSettingsRowInAccountManagementSheet($rowTitle)"

        override fun prepareDocument(doc: HbcDocument) {
            doc.repurposeExclusiveStringInPlace(
                candidates = SettingsMenuRewriter.SETTINGS_TITLE_CANDIDATES,
                targetValue = rowTitle,
                requireIdentifier = false,
            )
            doc.repurposeExclusiveStringInPlace(
                candidates = SettingsMenuRewriter.SETTINGS_URL_CANDIDATES,
                targetValue = deepLinkUrl,
                requireIdentifier = false,
            )
        }

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "AccountManagementSheet", "ActivityIndicator", "betaFeaturesEnabled",
                "jsx", "Cell", "LocketVectorDrawable", "giftIcon", "ic_settings",
                "resourceName", "style", "icon", "title", "onPress",
                "Linking", "openURL", "bind", rowTitle, deepLinkUrl,
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("AccountManagementSheet"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            SettingsMenuRewriter.applyInjectSettingsRow(doc, stringIds, this).sites
    }

    data class ForceGoldAvatarRing(
        val configKey: String = "withBorderInGold",
    ) : HermesMutation() {
        override val label: String
            get() = "ForceGoldAvatarRing($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "getDynamicStyles", "OUTER_CIRCLE_SIZE_VARIANTS", "withBorderInGold",
                "DEFAULT_BORDER_COLOR", "YELLOW", configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("getDynamicStyles"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            GoldCosmeticsRewriter.applyForceGoldAvatarRing(doc, stringIds, this).sites
    }

    data class ForceSelfGoldBadge(
        val configKey: String = "gold_badge_enabled",
        val badgeValue: String = "locket_gold",
    ) : HermesMutation() {
        override val label: String
            get() = "ForceSelfGoldBadge($configKey:$badgeValue)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "currentUser", "mutateUser", "updateCurrentUser",
                configKey, "Object", "assign", "badge", badgeValue,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            GoldCosmeticsRewriter.applyForceSelfGoldBadge(doc, stringIds, this).sites
    }

    data class BypassCaptureMethodTakePhoto(
        val configKey: String = "take_photo_api_levels",
    ) : HermesMutation() {
        override val label: String
            get() = "BypassCaptureMethodTakePhoto($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "?anon_0_", "Camera ref is null in captureButtonOnPress",
                "isApiLevelInRange", "captureMethod", "takePhoto",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("?anon_0_"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraEnhancementsRewriter.applyBypassCaptureMethodTakePhoto(doc, stringIds, this).sites
    }

    data class GuardInitialCameraFacing(
        val configKey: String = "cameraPosition",
    ) : HermesMutation() {
        override val label: String
            get() = "GuardInitialCameraFacing($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "Home", "useCameraDevice", "cameraPosition",
                "useState", "front", "back",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("Home"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraEnhancementsRewriter.applyGuardInitialCameraFacing(doc, stringIds, this).sites
    }

    data object ReturnTrueFromAsyncCaptureOverrides : HermesMutation() {
        override val label: String
            get() = "ReturnTrueFromAsyncCaptureOverrides"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("applyCaptureOverrides", "CameraConfig", "setCaptureOverrides")
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("applyCaptureOverrides"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraEnhancementsRewriter.applyReturnTrueFromAsyncCaptureOverrides(doc, stringIds, this).sites
    }

    data class FilterSnapshotFallbackCatch(
        val configKey: String = "Camera is not ready for a snapshot",
    ) : HermesMutation() {
        override val label: String
            get() = "FilterSnapshotFallbackCatch($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "?anon_0_", "Camera ref is null in captureButtonOnPress",
                "takeSnapshotFallback", "message", "Camera is not ready for a snapshot",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("?anon_0_"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraEnhancementsRewriter.applyFilterSnapshotFallbackCatch(doc, stringIds, this).sites
    }

    data class ZoomTapStops(
        val configKey: String = "neutralZoom",
        val defaultStops: List<Double> = listOf(0.5, 1.0, 2.0, 3.0),
        val stopsValueKey: String = "maxZoom",
    ) : HermesMutation() {
        override val label: String
            get() = "ZoomTapStops($configKey,stops=${defaultStops.joinToString(",")})"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "getNextZoomValue", "useZoom",
                "minZoom", "maxZoom", "neutralZoom",
                stopsValueKey,
                "string", "number", "JSON", "parse",
                "Array", "isArray", "length",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("getNextZoomValue"))
            stringIds["useZoom"]?.let(out::add)
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraControlsRewriter.applyZoomTapStops(doc, stringIds, this).sites
    }

    data class ExactTimestamps(
        val configKey: String = "createdAtString",
        val use24Hour: Boolean = false,
        val alwaysShowInChat: Boolean = false,
        val hour12ValueKey: String = "hour12",
        val alwaysShowInChatValueKey: String = "showsTimestamp",
    ) : HermesMutation() {
        override val label: String
            get() = "ExactTimestamps($configKey,24h=$use24Hour,chat=$alwaysShowInChat)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "shortDateString", "createdAtString", "getShortDateString",
                "conversationsStateReducer",
                "isValid", "DateTime", "now", "then", "diff",
                "a few seconds", "minus", "minutes", "weeks", "just_now",
                "hasSame", "day", "year", "as", "days",
                "toLocaleString", "hour", "minute", "hour12",
                "weekday", "month", "2-digit", "short", "numeric",
                "showsTimestamp", "createdAt", "conversations", "deletedMessageUids",
                hour12ValueKey, alwaysShowInChatValueKey, configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("shortDateString"))
            out.add(stringIds.getValue("createdAtString"))
            out.add(stringIds.getValue("getShortDateString"))
            out.add(stringIds.getValue("conversationsStateReducer"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyExactTimestamps(doc, stringIds, this).sites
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
    ) : HermesMutation() {
        override val label: String
            get() = "AntiUnsend($configKey,mode=$defaultModeCode,ttl=${defaultRetentionHours}h,badge=$showBadge)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "ConversationsProvider", "useAuthState", "authUserId",
                "conversationsStateReducer", "?anon_0_",
                "deletedMessageUids", "showsTimestamp", "pendingDeletions",
                "conversations", "messages", "latestMessage", "isRead", "changedConversations",
                "fromSnapshot", "snapshotWindowOldestTimestamp",
                "uid", "messageUid", "sender", "createdAt", "reactions",
                "findIndex", "splice", "push", "sort", "slice", "length",
                "body", "string", "startsWith", "number",
                "Object", "assign", "Date", "now",
                "locket", ":", "unsend", "VolumeKeyModule", "addListener",
                "op", "c", "m", "u", "t", "d", "s", "id", "list", "data",
                "select", "from", "where", "and", "eq", "or", "gte",
                "groupId", "isNull", "deletedAt", "orderBy", "desc",
                "sentAt", "limit", "reachedBeginning", "bodyJson",
                "JSON", "parse", "stringify", "type", "text", "content",
                "[", "removed", "]", " ", "",
                badgeValueKey, modeValueKey, retentionValueKey, vaultDataKey,
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("ConversationsProvider"))
            out.add(stringIds.getValue("conversationsStateReducer"))
            out.add(stringIds.getValue("?anon_0_"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            AntiUnsendRewriter.applyAntiUnsend(doc, stringIds, this).sites
    }

    data class CopyText(
        val configKey: String = "getBodyText",
    ) : HermesMutation() {
        override val label: String
            get() = "CopyText($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "DynamicAnimatedText", "getBodyText",
                "ReplyMomentMessage", "replyMomentLegacyCaption", "replyMomentCaptionPositioning",
                "toBeShowedOnCaptionsSheet", "CAPTIONS_SHEET", "CAPTION_PADDING_VERTICAL",
                "textColorOverride", "Caption", "captionContainer",
                "captionInnerContent", "EmojiChecker",
                "isAnimated", "children", "Text", "FadeIn", "FadeOut",
                "type", "text", "content", "moment", "caption", "",
                "string", "onLongPress", "locket", ":", "copy",
                "VolumeKeyModule", "addListener", "apply", "bind",
                configKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("Caption"))
            out.add(stringIds.getValue("DynamicAnimatedText"))
            out.add(stringIds.getValue("getBodyText"))
            out.add(stringIds.getValue("ReplyMomentMessage"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CopyTextAndAvatarRewriter.applyCopyText(doc, stringIds, this).sites
    }

    data class CleanDmCopy(
        val antiUnsendConfigKey: String = "deletedMessageUids",
        val badgeTextKey: String = "deletedAt",
    ) : HermesMutation() {
        override val label: String
            get() = "CleanDmCopy($antiUnsendConfigKey,$badgeTextKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "t24", "setStringAsync", "body", "ToastAndroid", "show", "message_copied", "SHORT",
                "string", "startsWith", "slice", "length",
                antiUnsendConfigKey, badgeTextKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("t24"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CopyTextAndAvatarRewriter.applyCleanDmCopy(doc, stringIds, this).sites
    }

    data class HideSettingsInviteBanner(
        val configKey: String = "android_subscribe_gold_button_enabled",
    ) : HermesMutation() {
        override val label: String
            get() = "HideSettingsInviteBanner($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("BannerGroup", "hideInviteFriends", "getVisibleBannerKeys", configKey)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("BannerGroup"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyHideSettingsInviteBanner(doc, stringIds, this).sites
    }

    data object FullResAvatarSave : HermesMutation() {
        override val label: String
            get() = "FullResAvatarSave"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "AvatarV2InnerCircle",
                "contactOrUser", "profile_picture_url", "LocketVectorDrawable",
                "Image", "uri", "source", "jsx", "View",
                "onTouchStart", "children", "string", "locket", ":", "avatar",
                "VolumeKeyModule", "addListener", "apply", "bind",
                "__turboModuleProxy", "nativeModuleProxy",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("AvatarV2InnerCircle"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CopyTextAndAvatarRewriter.applyAvatarSave(doc, stringIds, this).sites
    }

    data class VolumeZoomAndTimer(
        val defaultStops: List<Double> = listOf(0.5, 1.0, 2.0, 3.0),
    ) : HermesMutation() {
        override val label: String
            get() = "VolumeZoomAndTimer(stops=${defaultStops.joinToString(",")})"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "useVolumeKeys", "Home",
                "onPress", "onLongPressStart", "onLongPressEnd", "useEffect",
                "VolumeKeyEvent", "press", "longPressStart", "longPressEnd",
                "type", "key", "value", "timer", "zoom", "countdown",
                "fire", "end",
                "useZoom", "useCameraDevice", "useSharedValue", "CameraZoomOverlay",
                "onCameraTypeChange",
                "onStartRecording", "onStopRecording",
                "putCenterCircleInRecordingMode", "handleStartVideoRecording",
                "useImperativeHandle", "reset", "startLongPress",
                "releaseLongPressFromTimeout", "CAPTURE_BUTTON_SHOULD_RESET",
                "HomeCameraType", "VIDEO", "isRecording",
                "hardware-tap", "software-long-press", "hardware-long-press",
                "current", "tap",
                "up", "down", "minZoom", "maxZoom", "set", "withTiming",
                "duration", "string", "JSON", "parse", "Array", "isArray",
                "length",
                "locket", ":", "VolumeKeyModule", "addListener",
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("useVolumeKeys"))
            out.add(stringIds.getValue("Home"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraControlsRewriter.applyVolumeZoomAndTimer(doc, stringIds, this).sites
    }

    data class StreakNudgeSilencer(
        val configKey: String = "streak_count",
        val hideStreakCountersDefault: Boolean = false,
        val hideStreakCountersValueKey: String = "enableStreakRecord",
    ) : HermesMutation() {
        override val label: String
            get() = "StreakNudgeSilencer($configKey,hideUi=$hideStreakCountersDefault)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "getAvailableNotificationSettings", "androidNotificationPreferences",
                "new_moments", "memory_moments", "rollcall_prompt",
                "new_rollcall_posts", "daily_reminder", "live_activities",
                "getStreakConfig", "streak_config", "enabled",
                "enableStreakRecord", "minimumDisplayCount",
                "widgetStreakVisibilitySettingEnabled", "calendarMinimumStreakVisualizationCount",
                configKey, hideStreakCountersValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("getAvailableNotificationSettings"))
            out.add(stringIds.getValue("getStreakConfig"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyStreakNudgeSilencer(doc, stringIds, this).sites
    }

    data object CommandChannel : HermesMutation() {
        override val label: String
            get() = "CommandChannel"

        override val optionalStrings: Set<String>
            get() = COMMAND_CHANNEL_OPTIONAL_STRINGS

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "MainNavigator", "useNavigationContainerRef", "useAuthState",
                "useNavigationMode", "main_navigation", "active",
                "incrementSessionCount", "AppState", "addEventListener",
                "VolumeKeyEvent", "remove", "DeviceEventEmitter", "addListener",
                "object", "string", "type", "key", "navigate", "isReady",
                "NativeModules", "VolumeKeyModule",
                "config",
                "value", "cellular", "friends", "moments", "conversations",
                "chat", "commands", "function",
                "locket", ":", "[]", "",
                "JSON", "parse", "stringify",
                "Object", "values", "slice", "length",
                "authUserId", "hiddenFriendUids",
                "index", "total", "uid", "items",
                "draft", "drafts", "POSTCAPTURE", "caption",
                "draftId", "id", "setTextCaption", "setMediaToUpload",
                "goToCaptureStage", "reset",
                "overlays", "overlay_items", "overlayItems",
                "header", "layoutState",
                "recipients", "preset",
                "reactionEmoji",
                "history", "Filter", "filter", "filteredHistory", "bookmarks", "rev",
                "pill", "snapshots", "saved", "mode",
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("MainNavigator"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CommandChannelRewriter.applyCommandChannel(doc, stringIds, this).sites
    }

    data object AppChatLock : HermesMutation() {
        override val label: String
            get() = "AppChatLock"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "HomeTabs", "HomeTabsProvider", "ConversationStack",
                "Conversation", "GroupConversation", "Home", "focus",
                "logNavigationTabFocused", "name",
                "locket", ":", "lock", "chat", "0", "1",
                "VolumeKeyModule", "addListener",
                "__turboModuleProxy", "nativeModuleProxy",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("HomeTabs"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            NavigationAndAuthRewriter.applyAppChatLock(doc, stringIds, this).sites
    }

    data class DefaultStartTab(
        val configKey: String = "initialRoute",
        val coldStartKey: String = "coldStart",
        val targetValueKey: String = "initialPage",
    ) : HermesMutation() {
        override val label: String
            get() = "DefaultStartTab($configKey,$targetValueKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "HomeTabs", "HomeTabsProvider", "ConversationStack",
                "Conversation", "GroupConversation", "tabBar",
                "initialRouteName", "chat",
                "Home", "scrollToHistory", "HomeFauxFlash", "useCameraDevice",
                "useEffect", "history", "setTimeout",
                configKey, coldStartKey, targetValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("HomeTabs"))
            out.add(stringIds.getValue("Home"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            NavigationAndAuthRewriter.applyDefaultStartTab(doc, stringIds, this).sites
    }

    data class SelfieScreenFlash(
        val configKey: String = "HomeFauxFlash",
        val toneValueKey: String = "fauxFlash",
        val settleDelayValueKey: String = "brightness",
    ) : HermesMutation() {
        override val label: String
            get() = "SelfieScreenFlash($configKey,$toneValueKey,$settleDelayValueKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "?anon_0_", "HomeFauxFlash", "fauxFlash",
                "WHITE", "backgroundColor", "StyleSheet", "string", "number",
                "setBrightnessAsync", "set",
                "capture_with_flash", "CAPTURE_BUTTON_SHOULD_RESET", "setTimeout",
                "withDelay", "withTiming", "duration", "capture-preview", "value",
                "locket", ":", "flash", "1", "0",
                "VolumeKeyModule", "addListener",
                configKey, toneValueKey, settleDelayValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("?anon_0_"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraControlsRewriter.applySelfieScreenFlash(doc, stringIds, this).sites
    }

    data class AlwaysOnTorch(
        val configKey: String = "torchMode",
        val holdDelayValueKey: String = "delayLongPress",
        val autoOffValueKey: String = "enableTorch",
        val frontBoostValueKey: String = "useBrightness",
    ) : HermesMutation() {
        override val label: String
            get() = "AlwaysOnTorch($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "Home", "", "CameraOverlayButton",
                "useCameraDevice", "HomeCaptureStage", "VIDEO_RECORDING",
                "torchMode", "torch", "useState", "off", "on",
                "back", "front", "hasTorch",
                "POSTCAPTURE", "SENDING", "MEDIA_LOADING", "PRECAPTURE", "runOnUI",
                "useCameraDebugOverlayEnabled", "onPreviewStarted", "onPreviewStopped", "isActive",
                "HapticPressable", "withHapticFeedback", "isDisabled", "animatedStyle",
                "onPress", "onPressIn", "hitSlop", "disabled", "children", "style",
                "jsx", "c", "onLongPress", "delayLongPress", "bind", "number",
                "onToggleFlash", "flashMode", "ic_flash_small", "WHITE", "YELLOW",
                "default", "backgroundColor", "#000000",
                "isCameraRollEnabled", "onCameraRollPress", "flashAvailable",
                "GOLD_PRIMARY", "ic_flash_big_off", "ic_flash_big_on",
                "IconButton", "iconContainer", "borderRadius",
                "cameraPosition", "useBrightness",
                "locket", ":", "brightness", "0", "1",
                "VolumeKeyModule", "NativeModules", "addListener",
                configKey, holdDelayValueKey, autoOffValueKey, frontBoostValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("Home"))
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("CameraOverlayButton"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            AlwaysOnTorchRewriter.applyAlwaysOnTorch(doc, stringIds, this).sites
    }

    data object FriendDirectorySync : HermesMutation() {
        override val label: String
            get() = "FriendDirectorySync"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "MainNavigator", "useNavigationContainerRef", "useAuthState",
                "useNavigationMode", "main_navigation", "AppState",
                "addEventListener", "NativeModules",
                "FriendsProvider", "authUserId", "friends",
                "friendsMinusHidden", "hiddenFriendUids",
                "setFriendsCount", "MMKVStorage", "WIDGET_SHARED_STORAGE_KEYS",
                "FRIENDS_OBJECTS", "stringify",
                "locket", ":", "VolumeKeyModule", "addListener",
                "__turboModuleProxy", "nativeModuleProxy",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("MainNavigator"))
            out.add(stringIds.getValue("FriendsProvider"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyFriendDirectorySync(doc, stringIds, this).sites
    }

    data class LocalFriendMute(
        val configKey: String = "toggleFriendHidden",
        val mutedUidsValueKey: String = "friendsMinusHidden",
    ) : HermesMutation() {
        override val label: String
            get() = "LocalFriendMute($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "isVisibleInHistory", "user", "group_id",
                "friendsUids", "hiddenFriendUids", "authUserId",
                "resolveCatchUpStack", "enabled", "lastSeenMs",
                "cachedMoment", "historyMoments", "currentUserUid",
                "Array", "isArray", "includes", "length",
                "string", "JSON", "parse",
                configKey, mutedUidsValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("isVisibleInHistory"))
            out.add(stringIds.getValue("resolveCatchUpStack"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyLocalFriendMute(doc, stringIds, this).sites
    }

    data object BulkSaveMoments : HermesMutation() {
        override val label: String
            get() = "BulkSaveMoments"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "HistoryProvider", "useAuthState", "authUserId",
                "moments", "filteredAndSorted",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("HistoryProvider"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyBulkSaveMoments(doc, stringIds, this).sites
    }

    data object ChatExport : HermesMutation() {
        override val label: String
            get() = "ChatExport"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("ConversationsProvider", "useAuthState", "authUserId", "conversations")
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("ConversationsProvider"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyChatExport(doc, stringIds, this).sites
    }

    data class VideoPlaybackControl(
        val configKey: String = "videoPlaybackEnabled",
        val autoplayModeValueKey: String = "autoPlay",
        val startMutedValueKey: String = "VOLUME_MUTED",
        val cellularValueKey: String = "cellular",
        val doubleTapConfigKey: String = "doubleTap",
    ) : HermesMutation() {
        override val label: String
            get() = "VideoPlaybackControl($configKey,$autoplayModeValueKey)"

        override fun prepareDocument(doc: HbcDocument) {
            doc.repurposeExclusiveStringInPlace(
                candidates = VideoPlaybackRewriter.AUDIO_TRACKS_CANDIDATES,
                targetValue = "audioTracks",
                requireIdentifier = false,
            )
        }

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "useCatchUpPrefetch", "getCatchUpPrefetchMedia",
                "PixelRatio", "getPixelSizeForLayoutSize", "",
                "videosBeingCachedAtom", "VideoMoment", "cacheVideoAsync",
                "purgeVideoCache", "memo", "cacheSizeMB",
                "videoUrl", "thumbnailUrl", "shouldVideoPlay",
                "isLocalMoment", "onPlaybackStateChanged", "disableFocus", "size",
                "useState", "useEffect", "useMemo", "useCallback", "View", "Video",
                "TouchableOpacity", "activeOpacity", "hitSlop", "onPress", "collapsable",
                "onLoad", "audioTracks", "length",
                "currentMomentIndex", "FadeInFastImage", "androidVideoPlayerEnabled",
                "capture", "history",
                "jsx", "jsxs", "style", "children",
                "uri", "paused", "muted", "Video loading error",
                "RewindVideoCard", "videoPath", "lastMoment",
                "shrunkProgress", "hideShutterView",
                "onTouchStart", "onTouchEnd", "nativeEvent",
                "pageX", "pageY", "locationX", "locationY",
                "timestamp", "touches", "number",
                "tap", "timeoutId", "mute", "ts",
                "setTimeout", "clearTimeout", "bind", "Date", "now",
                "Math", "abs", "round", "appWidth", "cameraWidth",
                "always", "off",
                "position", "absolute", "right", "bottom", "left", "top",
                "width", "height", "borderRadius", "backgroundColor",
                "borderWidth", "borderColor", "alignItems", "justifyContent",
                "flexDirection", "row",
                "center", "pointerEvents", "none", "marginLeft", "marginRight",
                "borderStyle", "solid", "borderLeftWidth", "borderRightWidth",
                "borderTopWidth", "borderBottomWidth",
                "borderLeftColor", "borderRightColor",
                "borderTopColor", "borderBottomColor", "transparent",
                "transform", "rotate", "45deg", "-45deg",
                "rgba(0, 0, 0, 0.25)", "rgba(255, 255, 255, 0.2)", "#FFFFFF",
                configKey, autoplayModeValueKey,
                startMutedValueKey, cellularValueKey, doubleTapConfigKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("useCatchUpPrefetch"))
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("RewindVideoCard"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            VideoPlaybackRewriter.applyVideoPlaybackControl(doc, stringIds, this).sites
    }

    data object ViewfinderDrawerStageSync : HermesMutation() {
        override val label: String
            get() = "ViewfinderDrawerStageSync"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "Home", "", "useCameraDevice",
                "HomeCaptureStage", "PRECAPTURE", "VIDEO_RECORDING",
                "torchMode", "runOnUI",
                "locket", ":", "camera", "0", "1", "2",
                "VolumeKeyModule", "addListener",
                "NativeModules", "__turboModuleProxy", "nativeModuleProxy",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("Home"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraControlsRewriter.applyViewfinderDrawerStageSync(doc, stringIds, this).sites
    }

    data class UnlockMonthlyRewind247(
        val configKey: String = "widget_rewind_monthly_schedule",
        val scheduleValueKey: String = "RewindScheduleJsonCodec",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockMonthlyRewind247($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "androidWidgetRewindMonthlySchedule",
                "widget_rewind_monthly_schedule", "RewindScheduleJsonCodec", "safeParse",
                configKey, scheduleValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("androidWidgetRewindMonthlySchedule"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CommunityEnhancementsRewriter.applyUnlockMonthlyRewind247(doc, stringIds, this).sites
    }

    data object ShowUsernamesInFriendLists : HermesMutation() {
        override val label: String
            get() = "ShowUsernamesInFriendLists"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "AddFriendFromContact",
                "username", "mutualFriendCount", "LocketText", "children",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("AddFriendFromContact"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(CommunityEnhancementsRewriter.applyShowUsernamesInFriendLists(doc, stringIds, this))
    }

    data object CapCameraPhotoResolution : HermesMutation() {
        override val label: String
            get() = "CapCameraPhotoResolution"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("usePhotoOutput", "CommonResolutions", "UHD_4_3", "FHD_4_3")
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("usePhotoOutput"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOf(CommunityEnhancementsRewriter.applyCapCameraPhotoResolution(doc, stringIds, this))
    }

    data class FasterPhotoFallback(
        val configKey: String = "qualityPrioritization",
    ) : HermesMutation() {
        override val label: String
            get() = "FasterPhotoFallback($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("usePhotoOutput", "qualityPrioritization", "balanced", "speed", configKey)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("usePhotoOutput"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CommunityEnhancementsRewriter.applyFasterPhotoFallback(doc, stringIds, this).sites
    }

    data class KeepDeletedLockets(
        val configKey: String = "deletedMoments",
        val badgeValueKey: String = "deleted_moment",
        val uidsDataKey: String = "deletedMomentUids",
    ) : HermesMutation() {
        override val label: String
            get() = "KeepDeletedLockets($configKey)"

        override fun prepareDocument(doc: HbcDocument) {
            doc.repurposeExclusiveStringInPlace(
                candidates = DELETED_BADGE_CANDIDATES,
                targetValue = "Deleted",
                requireIdentifier = false,
            )
        }

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "addDeletedMoments", "setDeletedMoments", "deletedMomentsInitTimestamp",
                "deletedMoments", "deleted_moment", "deletedMomentUids",
                "deleteMoment", "deleteMomentV2", "Deleted",
                "unsortedMoments", "filteredAndSorted",
                "momentsByFriend", "splice",
                "currentMomentIndex", "shouldVideoPlay", "VideoMoment",
                "FadeInFastImage", "AbusiveContentPreview", "HistoryCellBottomData", "item",
                "locket", ":", "VolumeKeyModule", "NativeModules", "addListener",
                "JSON", "parse", "Object", "keys", "length",
                "string", "object",
                "canonical_uid", "moments", "default",
                "View", "Text", "jsx", "jsxs", "children", "style",
                "pointerEvents", "none", "position", "absolute", "top", "left",
                "flexDirection", "row", "alignItems", "center",
                "backgroundColor", "#d32f2f", "opacity", "borderRadius",
                "paddingHorizontal", "paddingVertical",
                "color", "#FFFFFF", "fontSize", "fontWeight", "700",
                configKey, badgeValueKey, uidsDataKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            stringIds[""]?.let(out::add)
            stringIds["?anon_0_"]?.let(out::add)
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CommunityEnhancementsRewriter.applyKeepDeletedLockets(doc, stringIds, this).sites
    }

    data object InjectCaptionsPickerShortcuts : HermesMutation() {
        override val label: String
            get() = "InjectCaptionsPickerShortcuts"

        override fun prepareDocument(doc: HbcDocument) {
            doc.repurposeExclusiveStringInPlace(
                candidates = SettingsMenuRewriter.SETTINGS_TITLE_CANDIDATES,
                targetValue = "Akira Patches",
                requireIdentifier = false,
            )
        }

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "Akira Patches",
                "overlays_sheet_title", "contentContainerStyle",
                "sectionTitle", "sectionItemsContainer", "children",
                "View", "Text", "HapticPressable", "jsx", "jsxs",
                "style", "onPress",
                "overlayItemsConfig", "weatherCaptionData",
                "VolumeKeyModule", "NativeModules",
                "addListener", "apply", "bind",
                "locket", ":", "open", "caption", "weather",
                "\u2728", " ", "Custom", "Captions",
                "\uD83D\uDCCD", "Weather", "&", "Location",
                "backgroundColor", "#2C2C2E", "borderRadius",
                "borderWidth", "borderColor", "#FFB800",
                "paddingHorizontal", "paddingVertical",
                "color", "#FFFFFF", "fontSize", "fontWeight", "700",
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            OverlaysRewriter.applyInjectCaptionsPickerShortcuts(doc, stringIds, label).sites
    }

    data object LiveReloadCaptionOverlays : HermesMutation() {
        override val label: String
            get() = "LiveReloadCaptionOverlays"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "useOverlays", "parseOverlayItemsConfig",
                "overlay_items", "overlayItems", "overlayItemsConfig",
                "overlays", "setInterval", "clearInterval",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("useOverlays"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            OverlaysRewriter.applyLiveReloadCaptionOverlays(doc, stringIds, label).sites
    }

    data class KeepHolidayCaptions(
        val configKey: String = "isItemEnabled",
    ) : HermesMutation() {
        override val label: String
            get() = "KeepHolidayCaptions($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("isItemEnabled", "startDate", "endDate", "local", "source", configKey)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("isItemEnabled"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CommunityEnhancementsRewriter.applyKeepHolidayCaptions(doc, stringIds, this).sites
    }

    data class ReplaceGoldAccentColor(
        val targetHex: String,
    ) : HermesMutation() {
        override val label: String
            get() = "ReplaceGoldAccentColor($targetHex)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(STOCK_GOLD_HEX, targetHex)
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            listOfNotNull(CommunityEnhancementsRewriter.applyReplaceGoldAccentColor(doc, stringIds, this))
    }

    data class ShowEmailLogin(
        val configKey: String = "android_auth_config",
    ) : HermesMutation() {
        override val label: String
            get() = "ShowEmailLogin($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("androidAuthConfig", "android_auth_config", configKey)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("androidAuthConfig"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            NavigationAndAuthRewriter.applyShowEmailLogin(doc, stringIds, this).sites
    }

    data class AlwaysShowZoomButton(
        val configKey: String = "minZoom",
    ) : HermesMutation() {
        override val label: String
            get() = "AlwaysShowZoomButton($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf("Home", "CameraZoomOverlay", "minZoom", "neutralZoom", configKey)
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("Home"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CameraControlsRewriter.applyAlwaysShowZoomButton(doc, stringIds, this).sites
    }

    data class SpoofMusicCaption(
        val labelSuffix: String = "live",
    ) : HermesMutation() {
        override val label: String
            get() = "SpoofMusicCaption($labelSuffix)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "MusicCaptionOverlayWritePath", "NowPlayingButton", "MusicInfo",
                "setMusicCaptionData", "currentMusicProvider",
                "setIsChooseMusicProviderSheetOpen", "musicCaptionData", "onPress",
                "RNFBFunctionsModule", "httpsCallable", "apply",
                "DEFAULT", "us-central1", "getMomentOverlayData",
                "data", "request_type", "music", "provider",
                "source", "tap", "refresh", "then", "Object",
                "__turboModuleProxy", "nativeModuleProxy",
                "isValidMusicUrl", "https:", "hostname",
                "spotify.com", "slice", "youtube", "soundcloud",
                ".", "endsWith",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("MusicCaptionOverlayWritePath"))
            out.add(stringIds.getValue("isValidMusicUrl"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CaptionSpooferRewriter.applySpoofMusicCaption(doc, stringIds, this).sites
    }

    data class SpoofZodiacSeason(
        val configKey: String = "star_sign",
        val mmddValueKey: String = "starSignCaptionImageUrl",
    ) : HermesMutation() {
        override val label: String
            get() = "SpoofZodiacSeason($configKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "getStarSignSeason", "getMonth", "getDate",
                "starSignCaptionImageUrl", "iconUrl",
                configKey, mmddValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("getStarSignSeason"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CaptionSpooferRewriter.applySpoofZodiacSeason(doc, stringIds, this).sites
    }

    data object HomeDraftsBridge : HermesMutation() {
        override val label: String
            get() = "HomeDraftsBridge"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "Home",
                "HomeCaptureStage", "PRECAPTURE", "runOnUI",
                "mediaToUpload", "setMediaToUpload",
                "textCaption", "setTextCaption",
                "goToCaptureStage", "reset", "duration", "caption",
                "drafts",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("Home"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            MomentDraftsRewriter.applyHomeDraftsBridge(doc, stringIds, label).sites
    }

    data class MomentDrafts(
        val configKey: String = "createDraft",
        val returnToCameraValueKey: String = "finishDraft",
    ) : HermesMutation() {
        override val label: String
            get() = "MomentDrafts($configKey,$returnToCameraValueKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "Home", "HomeHeader", "",
                configKey, returnToCameraValueKey,
                "DRAFT", "draft", "drafts", "draftId",
                "action", "delete", "save",
                "POSTCAPTURE", "PRECAPTURE", "SENT", "runOnUI",
                "mediaToUpload", "setMediaToUpload",
                "textCaption", "setTextCaption",
                "goToCaptureStage", "HomeCaptureStage",
                "MediaTypes", "capturedImage", "capturedVideo", "cameraRollImage",
                "uri", "croppedUri", "type", "width", "height",
                "duration", "fileSize", "isMirrored", "caption", "id",
                "reset", "bind", "JSON", "stringify", "parse",
                "VolumeKeyModule", "NativeModules",
                "addListener", "locket", ":",
                "TouchableOpacity", "View", "Text", "jsx", "jsxs",
                "style", "children", "disabled", "onPress",
                "pointerEvents", "none", "position", "absolute",
                "left", "top", "paddingHorizontal", "paddingVertical",
                "borderRadius", "borderWidth", "borderColor",
                "backgroundColor", "rgba(0, 0, 0, 0.5)", "#FFB800",
                "color", "fontSize", "fontWeight", "bold",
                "enableDownload", "DownloadButton", "friendSelectionTitle",
                "collapsable", "ref",
                "CaptureOverlaysSection", "OverlayFlatList", "useCaptureStage",
                "captureOverlaysOpacity", "containerCapture", "default",
                "auto", "layoutState", "active", "zIndex",
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("Home"))
            out.add(stringIds.getValue("HomeHeader"))
            out.add(stringIds.getValue("CaptureOverlaysSection"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            MomentDraftsRewriter.applyMomentDrafts(doc, stringIds, this, label).sites
    }

    data class CoverScreenLayout(
        val configKey: String = "screenLayout",
        val modeValueKey: String = "displayMode",
        val layoutValueKey: String = "containerLayout",
        val navBarValueKey: String = "barStyle",
    ) : HermesMutation() {
        override val label: String
            get() = "CoverScreenLayout($configKey,$modeValueKey,$layoutValueKey,$navBarValueKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", ":", "Home", "FloatingNavBar",
                configKey, modeValueKey, layoutValueKey, navBarValueKey,
                "auto", "always", "off",
                "split", "vertical",
                "hidden", "compact", "stock",
                "layoutState",
                "active", "cameraWidth", "width", "headerHeight", "height",
                "borderRadius", "borderWidth", "scale", "size", "appWidth", "appHeight",
                "aspectRatio", "isVerticallyShort", "insets",
                "top", "bottom", "left", "right",
                "HEADER_HEIGHT", "IMAGE_BORDER_RADIUS_DIVISOR",
                "useDimensions", "Dimensions", "useWindowDimensions", "useSafeAreaInsets",
                "c", "Math", "round", "floor",
                "Object", "defineProperty", "get", "enumerable", "configurable", "bind",
                "StyleSheet", "create",
                "HomeCaptureStage", "mediaToUpload", "setMediaToUpload", "goToCaptureStage",
                "container", "image", "dotsContainer",
                "mainButtons", "mainButton", "cameraOverlay",
                "flexDirection", "row", "column",
                "flex-start",
                "alignItems", "alignSelf", "stretch", "justifyContent", "center", "space-between",
                "position", "absolute", "relative", "flex", "flexGrow", "flexShrink", "flexBasis", "100%",
                "marginTop", "marginBottom", "marginLeft",
                "paddingHorizontal", "paddingVertical", "paddingBottom",
                "CAPTURE_BUTTON_WIDTH_RATIO", "CAPTURE_BUTTON_BORDER_RATIO", "CAPTURE_BUTTON_SHOULD_RESET",
                "NAV_BAR_RESERVED_HEIGHT", "NAV_BAR_HEIGHT", "NAV_BAR_VERTICAL_MARGIN",
                "REACTION_BAR_NAV_GAP", "REACTION_BAR_HEIGHT",
                "useNavBarOpacity", "pill",
                "FloatingNavBarAccessories", "SideButton", "HistoryOverflowMenu",
                "HomeBottomSection", "HistoryButton", "historyButtonWrapper",
                "QrCodeDiscoveryTooltip", "qr_code_discovery_tooltip_home", "ic_qr_code",
                "FloatingHeader", "avatarLayer", "tabHeaderLayer", "HomeTabHeader", "innerCircleExactSize",
                "header", "headerRow", "useState", "useEffect",
                "backgroundColor", "rgba(0, 0, 0, 0.7)", "borderBottomLeftRadius", "borderBottomRightRadius",
                "zIndex", "elevation",
                "HomeHeader", "enableDownload", "DownloadButton", "send_to",
                "fontSize", "lineHeight", "minHeight", "gap", "paddingLeft", "paddingRight",
                "textAlign", "overflow", "visible", "display", "none",
                "0", "1",
                "SendReaction", "ACTIVITY_PILL_MIN_HEIGHT", "sendMessageText", "hideTextReply",
                "History", "reactionBar", "reactionBarInner", "reactionBarWrapper",
                "HistoryCell", "captionPositioning", "caption",
                "HistoryCellBottomData", "BOTTOM_DATA_HEIGHT", "toggleViewContainer", "metadata", "uploadingContainer",
                "historyCell", "ZoomRotateSnapView", "bottomReserve",
                "imageContainer", "metadataContainer", "paddingTop",
                "ReactionSelectorWithEmojiPicker", "reactionButtonText",
                "sharedStyles", "pillContent", "activityText", "activityTextContainer",
                "ActivityPill", "activitiesContainer", "loadingContent", "sparkles",
                "StackedAvatars", "stacked", "masked", "maskField",
                "View", "jsx", "jsxs", "style", "pointerEvents", "box-none", "children",
                "transform",
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("Home"))
            out.add(stringIds.getValue("FloatingNavBar"))
            out.add(stringIds.getValue("FloatingNavBarAccessories"))
            out.add(stringIds.getValue("HomeBottomSection"))
            out.add(stringIds.getValue("QrCodeDiscoveryTooltip"))
            out.add(stringIds.getValue("FloatingHeader"))
            out.add(stringIds.getValue("HomeTabHeader"))
            out.add(stringIds.getValue("HomeHeader"))
            out.add(stringIds.getValue("SendReaction"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            CoverScreenRewriter.applyCoverScreenLayout(doc, stringIds, this, label).sites
    }

    data object KeepReactionAnimations : HermesMutation() {
        override val label: String
            get() = "KeepReactionAnimations"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "",
                "Easing", "in", "quad", "easing",
                "withDelay", "intensity", "onFinished",
                "reduceMotion", "never",
            )
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            HistoryReactionRewriter.applyKeepReactionAnimations(doc, stringIds, this).sites
    }

    data class UnlockGroupsAndRollcall(
        val configKey: String = "android_rollcall_enabled",
        val groupsLimitValueKey: String = "groups_user_limit",
        val defaultGroupsUserLimit: Int = 30,
        val maxFriendsValueKey: String = "max_friends_count",
        val defaultMaxFriendsCap: Int = 50,
        val birthdayConfigValueKey: String = "birthday_feature_config",
    ) : HermesMutation() {
        override val label: String
            get() = "UnlockGroupsAndRollcall($configKey,groups=$defaultGroupsUserLimit,friends=$defaultMaxFriendsCap)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "groupsFeatureMode", "groups_feature_mode", "enabled",
                "groupsUserLimit", "groups_user_limit",
                "androidRollcallEnabled", "android_rollcall_enabled",
                "androidRollcallNotificationsV2Enabled", "android_rollcall_notifications_v2_enabled",
                "androidPrivacyChoicesSettingEnabled", "android_privacy_choices_setting_enabled",
                "androidUploadFailureNotificationEnabled", "android_upload_failure_notification_enabled",
                "maxFriendsCount", "max_friends_count",
                "getBirthdayFeatureConfig", "birthday_feature_config",
                "profile_menu", "prompt_interval", "show_frame",
                configKey, groupsLimitValueKey, maxFriendsValueKey, birthdayConfigValueKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("groupsFeatureMode"))
            out.add(stringIds.getValue("groupsUserLimit"))
            out.add(stringIds.getValue("androidRollcallEnabled"))
            out.add(stringIds.getValue("androidRollcallNotificationsV2Enabled"))
            out.add(stringIds.getValue("androidPrivacyChoicesSettingEnabled"))
            out.add(stringIds.getValue("androidUploadFailureNotificationEnabled"))
            out.add(stringIds.getValue("maxFriendsCount"))
            out.add(stringIds.getValue("getBirthdayFeatureConfig"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            GroupsAndRollcallRewriter.applyUnlockGroupsAndRollcall(doc, stringIds, this).sites
    }

    data class RememberRecipients(
        val configKey: String = "selectedUsers",
        val payloadKey: String = "recipient",
    ) : HermesMutation() {
        override val label: String
            get() = "RememberRecipients($configKey,$payloadKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "HomeFriendsList", "t2", "t6", "useCaptureStage",
                "HomeCaptureStage", "PRECAPTURE", "POSTCAPTURE", "SENDING",
                "scrollToOffset", "scrollToIndex", "viewPosition", "has",
                "selectedFriends", "setSelectedFriends",
                "selectedGroupId", "setSelectedGroupId",
                "recipients", "preset", "confirm", "friends", "groupId",
                "JSON", "parse", "stringify", "Array", "isArray",
                "string", "object", "length",
                "locket", ":", "VolumeKeyModule", "addListener",
                configKey, payloadKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("HomeFriendsList"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            ComposerSafetyRewriter.applyRememberRecipients(doc, stringIds, this).sites
    }

    data class ConfirmBeforeSend(
        val configKey: String = "confirmation",
        val everyoneOnlyKey: String = "everyone",
    ) : HermesMutation() {
        override val label: String
            get() = "ConfirmBeforeSend($configKey,$everyoneOnlyKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "?anon_0_", "send_intended", "HomeCaptureStage", "SENDING",
                "error_sending_photo", "ToastAndroid", "show",
                "length", "includes", "__ALL_FRIENDS__",
                "Date", "now", "confirm", "all", "custom",
                "locket", ":", "VolumeKeyModule", "addListener",
                configKey, everyoneOnlyKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("?anon_0_"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            ComposerSafetyRewriter.applyConfirmBeforeSend(doc, stringIds, this).sites
    }

    data class DoubleTapQuickReact(
        val configKey: String = "doubleTap",
        val emojiKey: String = "reactionEmoji",
    ) : HermesMutation() {
        override val label: String
            get() = "DoubleTapQuickReact($configKey,$emojiKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "ReactionSelectorWithEmojiPicker", "moment", "playReactions",
                "useReactions", "useEmojiFrequency", "LocketEmojiPicker",
                "canonical_uid", "user", "reactions", "bottom", "intensity",
                "reactToMoment",
                "ActivityPill", "targetMomentUid", "activeReactionsToPlay", "activitySheetVisible", "disabled",
                "ZoomRotateSnapView", "useAnimatedStyle", "isActive", "scale", "rotation", "View",
                "c", "children",
                "onTouchStart", "onTouchEnd", "nativeEvent", "pageX", "pageY",
                "touches", "changedTouches", "length",
                "tap", "startX", "startY", "startTime", "x", "y", "ts", "mute", "timeoutId",
                "clearTimeout", "bind", "Date", "now", "Math", "abs",
                "number", "string", "function", "String", "fromCodePoint", "concat",
                configKey, emojiKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("ReactionSelectorWithEmojiPicker"))
            out.add(stringIds.getValue("ActivityPill"))
            out.add(stringIds.getValue("ZoomRotateSnapView"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            FeedAndSocialRewriter.applyDoubleTapQuickReact(doc, stringIds, this).sites
    }

    data class HistorySearchFilter(
        val configKey: String = "filteredHistory",
        val bookmarksKey: String = "bookmarks",
    ) : HermesMutation() {
        override val label: String
            get() = "HistorySearchFilter($configKey,$bookmarksKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "HistoryProvider", "UserOrPlaceholderAvatar",
                "useAuthState", "authUserId", "moments", "filteredAndSorted",
                "useEffect", "useState", "filteredHistory",
                "forEach", "sorted", "canonical_uid", "slice", "Object", "values",
                "filter", "unshift", "sortBy", "reverse",
                "push", "group_id", "areGroupMomentsVisible",
                "upload_status", "pending_deletion",
                "q", "media", "from", "bookmark", "photo", "video",
                "caption", "overlays", "data", "text",
                "toLowerCase", "includes", "length", "string",
                "video_url", "date", "seconds", "_seconds",
                "JSON", "parse",
                "LocketVectorDrawable", "personIcon", "peopleIcon",
                "reactionBar", "reactionBarWrapper", "reactionBarInner", "ActivityPill", "SendReaction",
                "openMessageInput", "useDimensions", "REACTION_BAR_HEIGHT", "appHeight", "appWidth",
                "insets", "headerHeight", "top", "position", "absolute", "left", "right",
                "pointerEvents", "box-none", "zIndex", "elevation",
                "rgba(255, 255, 255, 0.08)", "rgba(255, 255, 255, 0.12)",
                "rgba(255, 255, 255, 0.84)", "#FFB800",
                "friendFilterModalVisible", "setFriendFilterModalVisible",
                "FlatList", "dismissableModalBackground", "Modal",
                "jsx", "jsxs", "Pressable", "Text", "renderItem", "onPress",
                "ic_search", "bookmark-outline", "bookmark-filled", "ic_activity_sparkles", "ic_close",
                "resourceName", "resizeMode", "contain", "width", "height", "#FFD700", "tintColor", "style",
                "historyZoomStyle", "default",
                "#FFFFFF", "color", "fontSize", "600", "fontWeight",
                "Search", " ", "&", "Filter", "children", "bind",
                "row", "flexDirection", "center", "alignItems", "justifyContent",
                "rgba(255, 255, 255, 0.12)", "backgroundColor",
                "borderRadius", "paddingHorizontal", "paddingVertical",
                "marginHorizontal", "marginBottom", "gap", "ListHeaderComponent",
                "VolumeKeyModule", "NativeModules", "__turboModuleProxy", "nativeModuleProxy",
                "addListener", "locket", ":", "open", "history", "_",
                "snapshots", "Array", "isArray", "Number", "JSON", "stringify",
                "mode", "TouchableOpacity", "View", "bookmark", "bookmarks",
                "activeOpacity", "hitSlop", "onLongPress", "delayLongPress",
                "marginTop", "borderWidth", "borderColor",
                "String", "B", "all", "clear", "search",
                "pill", "saved", "bm", "s", "v", "m", "rev",
                "moment", "authUserId", "user", "thumbnail_url", "video_url",
                "vi", "p", "confirm", "function",
                "layoutState", "active",
                configKey, bookmarksKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue("HistoryProvider"))
            out.add(stringIds.getValue("UserOrPlaceholderAvatar"))
            out.add(stringIds.getValue(""))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            HistorySearchAndBookmarksRewriter.applyHistorySearchFilter(doc, stringIds, this).sites
    }

    data class BookmarksVault(
        val configKey: String = "bookmark",
        val uidMapKey: String = "bookmarks",
        val searchConfigKey: String = "filteredHistory",
    ) : HermesMutation() {
        override val label: String
            get() = "BookmarksVault($configKey,$uidMapKey,$searchConfigKey)"

        override fun collectRequiredStrings(out: MutableSet<String>) {
            out.addAllOf(
                "", "download_photo", "delete_photo", "report_photo",
                "androidBackgroundBlurEnabled", "isOwnMoment", "canShare",
                "moment", "flat",
                "string", "JSON", "parse", "stringify",
                "canonical_uid", "bookmark", "bookmarks", "id",
                "Save", "d", "ic_gold_heart", "slice", "B", "ic_heart_outline", "bookmark-outline", "ic_search",
                "label", "icon", "bind", "onPress", "push", "length", "map",
                "user", "thumbnail_url", "video_url", "caption", "date", "group_id", "overlays",
                "VolumeKeyModule", "NativeModules", "addListener", "locket", ":",
                "open", "history", "_", "filter",
                "TileGrid", "HistoryShareSheet", "getTiles", "FloatingActionSheet",
                "useCurrentHistoryMoment", "useHistoryMomentActions",
                "FrostedSurface", "ShareSheetActionIcon", "ShareSheetTile",
                "View", "Text", "LocketText", "jsx", "jsxs", "separator", "ActionButton",
                "tiles", "onTilePress", "paddingBottom", "grid", "row",
                "style", "children", "key", "title", "Custom", "Search",
                "variant", "strong", "tintColor", "background",
                "shareToApp", "confirmDelete", "confirmReport", "save",
                "#FFD700", "#FFFFFF",
                "rgba(255, 255, 255, 0.12)", "rgba(255, 255, 255, 0.5)",
                "textTransform", "uppercase", "letterSpacing",
                "marginTop", "marginHorizontal", "paddingHorizontal", "paddingTop",
                "height", "backgroundColor", "color", "fontSize", "fontWeight", "textAlign", "center", "600",
                "AbusiveContentPreview", "HistoryCellBottomData", "authUserId", "item",
                "index", "currentMomentIndex", "setTimeout", "m", "function",
                configKey, uidMapKey, searchConfigKey,
            )
            out.addRNFBConfigStrings()
        }

        override fun collectWantedFunctionNameIds(stringIds: Map<String, Int>, out: MutableSet<Int>) {
            out.add(stringIds.getValue(""))
            out.add(stringIds.getValue("TileGrid"))
            out.add(stringIds.getValue("HistoryShareSheet"))
            out.add(stringIds.getValue("getTiles"))
            out.add(stringIds.getValue("FloatingActionSheet"))
            out.add(stringIds.getValue("ActionButton"))
        }

        override fun apply(doc: HbcDocument, stringIds: Map<String, Int>): List<AppliedSite> =
            HistorySearchAndBookmarksRewriter.applyBookmarksVault(doc, stringIds, this).sites
    }

    companion object {
        const val DEFAULT_VIDEO_PICKER_MAX_FILE_BYTES: Int = 536_870_912 // 512 MiB
        const val STOCK_GOLD_HEX: String = "#FFD871"
        val ALLOWED_GOLD_HEX_COLORS: Set<String> = setOf(
            "#FFD871",
            "#FF2D65",
            "#19F1FF",
            "#88FF6A",
            "#EAAAFF",
            "#FFB800",
            "#FFFFFF",
            "#000000",
        )

        /** Verified exclusive 7-byte ASCII donors for the "Deleted" moment badge label. */
        private val DELETED_BADGE_CANDIDATES = listOf(
            "bow-tie",
            "boombox",
            "cutlery",
            "wpforms",
            "user-md",
        )

        /** Strings resolved opportunistically by the RNFBConfigModule guard (absent on some RN architectures). */
        internal val DEFAULT_OPTIONAL_STRINGS: Set<String> =
            setOf("__turboModuleProxy", "nativeModuleProxy", "getConstants")

        /** Native strings used by CommandChannel's optional live-overlay hot-reload, cover header, recipient preset & reaction emoji branches. */
        private val COMMAND_CHANNEL_OPTIONAL_STRINGS: Set<String> =
            DEFAULT_OPTIONAL_STRINGS + setOf(
                "overlays", "overlay_items", "overlayItems",
                "header", "layoutState",
                "recipients", "preset",
                "reactionEmoji",
                "history", "Filter", "filter", "filteredHistory", "bookmarks", "rev",
                "pill", "snapshots", "saved", "mode",
            )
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
 * Parses the bundle once into a mutable [HbcDocument], delegates exclusive ASCII string
 * repurposing, required string resolution, function indexing, and bytecode rewriting
 * polymorphically to each [HermesMutation], and emits the finalized bundle + SHA-1 footer once.
 */
object HermesPatcher {

    fun patch(bundle: ByteArray, mutations: List<HermesMutation>): BatchPatchResult =
        patchTagged(bundle, mutations.map { TaggedMutation("HermesPatcher", it) })

    fun patch(bundle: ByteArray, mutation: HermesMutation): BatchPatchResult =
        patch(bundle, listOf(mutation))

    fun patchTagged(bundle: ByteArray, entries: List<TaggedMutation>): BatchPatchResult {
        val (doc, appliedSites) = patchTaggedToDocument(bundle, entries, takeOwnership = false)
        return BatchPatchResult(bytes = doc.toFinalBytes(), appliedSites = appliedSites)
    }

    fun patchTaggedToOutput(
        bundle: ByteArray,
        entries: List<TaggedMutation>,
        openOutput: () -> OutputStream,
        takeOwnership: Boolean = true,
    ): List<AppliedSite> {
        val (doc, appliedSites) = patchTaggedToDocument(bundle, entries, takeOwnership = takeOwnership)
        openOutput().use { doc.writeFinalTo(it) }
        return appliedSites
    }

    private fun patchTaggedToDocument(
        bundle: ByteArray,
        entries: List<TaggedMutation>,
        takeOwnership: Boolean,
    ): Pair<HbcDocument, List<AppliedSite>> {
        require(entries.isNotEmpty()) { "At least one Hermes mutation is required." }

        val dedupEntries = deduplicateSingletonEntries(entries)
        val doc = HbcDocument.parse(bundle, takeOwnership = takeOwnership)
        val failures = ArrayList<MutationFailure>()

        // 1. Pre-pass: repurpose exclusive non-overlapping string slots before resolving string IDs.
        for (entry in dedupEntries) {
            try {
                entry.mutation.prepareDocument(doc)
            } catch (ex: RuntimeException) {
                failures.add(MutationFailure(entry, ex))
            }
        }
        throwIfFailed(failures)

        // 2. Resolve all required string IDs in one pass, attributing any missing strings to their owning patch.
        val requiredByEntry = dedupEntries.map { entry ->
            LinkedHashSet<String>().also { entry.mutation.collectRequiredStrings(it) }
        }
        val requiredStrings = requiredByEntry.flatMapTo(LinkedHashSet()) { it }
        val stringIds = doc.resolveStringIds(requiredStrings)
        for ((i, entry) in dedupEntries.withIndex()) {
            val optionalForEntry = entry.mutation.optionalStrings
            val missing = requiredByEntry[i].filter { it !in stringIds && it !in optionalForEntry }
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
        val wantedNameIds = LinkedHashSet<Int>()
        for (entry in dedupEntries) {
            entry.mutation.collectWantedFunctionNameIds(stringIds, wantedNameIds)
        }
        doc.indexWantedFunctions(wantedNameIds)

        // 4. Apply every mutation in deterministic order with owning-patch error context.
        val appliedSites = ArrayList<AppliedSite>(dedupEntries.size)
        for (entry in dedupEntries) {
            try {
                appliedSites.addAll(entry.mutation.apply(doc, stringIds))
            } catch (ex: RuntimeException) {
                // Keep going so one patch run reports every incompatible patch at once; the partially
                // mutated document is discarded because throwIfFailed aborts before toFinalBytes().
                failures.add(MutationFailure(entry, ex))
            }
        }
        throwIfFailed(failures)

        return doc to appliedSites
    }

    internal fun hermesIdentifierHash(value: String): Int = HbcDocument.hermesIdentifierHash(value)

    private fun deduplicateSingletonEntries(entries: List<TaggedMutation>): List<TaggedMutation> {
        val seenSingletons = HashMap<KClass<out HermesMutation>, TaggedMutation>()
        val out = ArrayList<TaggedMutation>(entries.size)
        for (entry in entries) {
            val m = entry.mutation
            val key = m.singletonKey
            if (key != null) {
                val prev = seenSingletons.putIfAbsent(key, entry)
                if (prev != null) {
                    require(prev.mutation == m) {
                        "Conflicting singleton Hermes mutation configs for ${m.javaClass.simpleName}: " +
                            "[${prev.ownerPatch}] ${prev.mutation.label} vs [${entry.ownerPatch}] ${m.label}."
                    }
                    continue
                }
            }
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
}
