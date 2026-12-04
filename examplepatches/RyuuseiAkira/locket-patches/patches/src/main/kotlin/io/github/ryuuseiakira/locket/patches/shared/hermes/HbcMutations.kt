// patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/shared/hermes/HbcMutations.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Declarative Hermes HBC v96 mutations & single-pass batch orchestrator

package io.github.ryuuseiakira.locket.patches.shared.hermes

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
    ) : HermesMutation {
        override val label: String
            get() = "GuardIntWithRNFBConfig($functionName:$configKey=$intValue)"
    }

    data class GuardDoubleWithRNFBConfig(
        val functionName: String,
        val configKey: String,
        val doubleValue: Double,
        val requiredStrings: List<String> = emptyList(),
    ) : HermesMutation {
        override val label: String
            get() = "GuardDoubleWithRNFBConfig($functionName:$configKey=$doubleValue)"
    }

    data class UpgradeCameraQualityAndVideoConfig(
        val configKey: String = "android_use_thumbnails_in_timeline",
        val videoResolutionPx: Int = 1080,
        val maxDurationMs: Int = 15_000,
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

    data class UnlockUnsendAndDelete(
        val configKey: String = "android_unsend_message_enabled",
        val skipConfirmation: Boolean = false,
    ) : HermesMutation {
        override val label: String
            get() = "UnlockUnsendAndDelete($configKey,skipConfirm=$skipConfirmation)"
    }

    data class UnlockUnlimitedCaptions(
        val configKey: String = "MULTILINE_MAX_CHARS",
        val maxLines: Int = 12,
        val maxMultilineChars: Int = 1000,
        val maxSingleLineChars: Int = 240,
    ) : HermesMutation {
        override val label: String
            get() = "UnlockUnlimitedCaptions(lines=$maxLines,multi=$maxMultilineChars,single=$maxSingleLineChars)"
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

        val doc = HbcDocument.parse(bundle)
        val mutations = entries.map { it.mutation }

        // 1. Pre-pass: repurpose exclusive non-overlapping string slots before resolving string IDs.
        for (entry in entries) {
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
            } catch (ex: IllegalArgumentException) {
                throw IllegalArgumentException("[${entry.ownerPatch}] ${entry.mutation.label}: ${ex.message}", ex)
            }
        }

        // 2. Resolve all required string IDs in one pass.
        val requiredStrings = collectRequiredStrings(mutations)
        val stringIds = doc.resolveStringIds(requiredStrings)
        val optionalStrings = setOf("__turboModuleProxy", "nativeModuleProxy", "getConstants")
        val missing = requiredStrings.filter { it !in stringIds && it !in optionalStrings }
        require(missing.isEmpty()) {
            "Target Hermes bundle is missing required string(s): ${missing.joinToString(", ")}."
        }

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
                        add(stringIds.getValue("t7"))
                        add(stringIds.getValue("?anon_0_"))
                    }
                    is HermesMutation.UnlockUnsendAndDelete -> {
                        add(stringIds.getValue("t25"))
                        add(stringIds.getValue("GroupConversation"))
                        add(stringIds.getValue("t18"))
                        add(stringIds.getValue("?anon_0_"))
                        add(stringIds.getValue("useCurrentHistoryMoment"))
                        if (m.skipConfirmation) {
                            add(stringIds.getValue("t16"))
                            add(stringIds.getValue(""))
                        }
                    }
                    is HermesMutation.UnlockUnlimitedCaptions -> add(stringIds.getValue(""))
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
                }
            }
        }
        doc.indexWantedFunctions(wantedNameIds)

        // 4. Apply every mutation in deterministic order with owning-patch error context.
        val appliedSites = ArrayList<AppliedSite>(entries.size)
        for (entry in entries) {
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
                        appliedSites.addAll(RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(doc, stringIds, m).sites)
                    is HermesMutation.GuardIntWithRNFBConfig ->
                        appliedSites.addAll(RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(doc, stringIds, m).sites)
                    is HermesMutation.GuardDoubleWithRNFBConfig ->
                        appliedSites.addAll(RNFBConfigGuardRewriter.applyGuardDoubleWithRNFBConfig(doc, stringIds, m).sites)
                    is HermesMutation.UpgradeCameraQualityAndVideoConfig ->
                        appliedSites.addAll(MediaQualityRewriter.applyUpgradeCameraQualityAndVideoConfig(doc, stringIds, m).sites)
                    is HermesMutation.UnlockAllCaptionOverlays ->
                        appliedSites.addAll(OverlaysRewriter.applyUnlockAllCaptionOverlays(doc, stringIds, m).sites)
                    is HermesMutation.UnlockMomentSavingAndSharing ->
                        appliedSites.addAll(MomentSaveShareRewriter.applyUnlockMomentSavingAndSharing(doc, stringIds, m).sites)
                    is HermesMutation.GuardChatReadReceipts ->
                        appliedSites.addAll(ChatGhostRewriter.applyGuardChatReadReceipts(doc, stringIds, m).sites)
                    is HermesMutation.UnlockUnsendAndDelete ->
                        appliedSites.addAll(UnsendDeleteRewriter.applyUnlockUnsendAndDelete(doc, stringIds, m).sites)
                    is HermesMutation.UnlockUnlimitedCaptions ->
                        appliedSites.addAll(CaptionAndMirrorRewriter.applyUnlockUnlimitedCaptions(doc, stringIds, m).sites)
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
                }
            } catch (ex: IllegalArgumentException) {
                throw IllegalArgumentException("[${entry.ownerPatch}] ${entry.mutation.label}: ${ex.message}", ex)
            }
        }

        return BatchPatchResult(bytes = doc.toFinalBytes(), appliedSites = appliedSites)
    }

    internal fun hermesIdentifierHash(value: String): Int = HbcDocument.hermesIdentifierHash(value)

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
                is HermesMutation.EnableCameraRollVideoUpload -> addAll(VideoUploadRewriter.REQUIRED_STRINGS)
                is HermesMutation.GuardWithRNFBConfig -> {
                    add(m.functionName); add(m.configKey); addAll(m.requiredStrings)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule"); add("getConstants")
                }
                is HermesMutation.GuardIntWithRNFBConfig -> {
                    add(m.functionName); add(m.configKey); addAll(m.requiredStrings)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule"); add("getConstants")
                }
                is HermesMutation.GuardDoubleWithRNFBConfig -> {
                    add(m.functionName); add(m.configKey); addAll(m.requiredStrings)
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule"); add("getConstants")
                }
                is HermesMutation.UpgradeCameraQualityAndVideoConfig -> {
                    add("?anon_0_"); add("takeSnapshot"); add("saveToTemporaryFileAsync")
                    add("Camera is not ready for a snapshot"); add("jpg")
                    add("getAndroidCameraVideoRecordingConfig"); add("android_camera_video_recording")
                    add("default"); add("gold"); add("maximumDuration"); add("size"); add("fileType"); add("mp4")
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
                    add("t7"); add("active"); add("markAsRead"); add("conversation_uid")
                    add("?anon_0_"); add("groupChatOp"); add("group_id"); add("setLastRead")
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
                    if (m.skipConfirmation) {
                        add("t16"); add(""); add("hasDeletedFirstPhoto"); add("user")
                        add("delete_first_photo_alert_title"); add("delete_photo_globally_confirmation")
                    }
                    add("__turboModuleProxy"); add("nativeModuleProxy"); add("RNFBConfigModule")
                    add("getConstants"); add(m.configKey)
                }
                is HermesMutation.UnlockUnlimitedCaptions -> {
                    add(""); add("MULTILINE_MAX_LINES"); add("MULTILINE_MAX_CHARS"); add("MAX_CHARS")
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
            }
        }
    }
}
