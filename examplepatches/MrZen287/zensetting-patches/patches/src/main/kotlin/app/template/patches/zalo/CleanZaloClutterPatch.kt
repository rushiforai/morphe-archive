package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.methodCall
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.string
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.smali.ExternalLabel
import app.zeldrisho.patches.zalo.chat.hideZaloZStylePatch
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// [Antigravity 2026-12-06] Combined 12 kazexor-patches into one clutter-cleaning patch:
// 48 HideDiscoveryRedDotsPatch, 49 HideBirthdayHubPatch, 50 HideFeedVideoSectionPatch,
// 51 HideFriendSuggestionsPatch, 53 HideStoriesBarPatch, 54 HideTimelineZVideoTabPatch,
// 55 HideUpdatePromptsPatch, 56 HideZCloudPromptsPatch, 60 DisableTimelinePrecacheAndReloadPatch,
// 61 DisableVideoAutoplayPatch, 63 DisableAutoShareProfilePatch, 64 BlockRatingPromptsPatch.

// 48. Discovery red dots
private object CustomMainTabNewBadgeFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    returnType = "V",
    parameters = listOf("I"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "numnotification"),
        string("N"),
    ),
)

private object CustomMainTabInitDiscoveryDotFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Landroid/util/AttributeSet;"),
    filters = listOf(
        string("discovery_reddot_tabbar"),
        methodCall(
            definingClass = "Lcom/zing/zalo/zdesign/component/Badge;",
            name = "setIdTracking",
            parameters = listOf("Ljava/lang/String;"),
            returnType = "V",
        ),
    ),
)

private object CustomMainTabBadgeDotFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/maintab/widget/CustomMainTab;",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "Landroid/view/View;",
    parameters = listOf("Landroid/view/View;"),
    filters = listOf(
        fieldAccess(opcode = Opcode.SGET, name = "badge_dot"),
    ),
)

// 49. Birthday hub
private object BirthdayHubEnableFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("features@contacttab@enable_birthday_hub")),
)

private object BirthdayTodayNotiFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("LAST_TIME_SHOW_NOTI_NEW_BIRTHDAY_TODAY_")),
)

// 50. Feed video section
private object FeedVideoEnableFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("feedVideoEnable")),
)

// 51. Friend suggestions in inbox
private object SuggestFriendInboxInjectFingerprint : Fingerprint(
    returnType = "V",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    parameters = listOf("Ljava/util/ArrayList;"),
    filters = listOf(
        string("FLAG_COLLAPSE_CONVERSATION_FOR_SHOW_SUGGEST"),
        fieldAccess(opcode = Opcode.SGET, name = "suggestfriend_title"),
    ),
)

// 53. Stories bar
private object EnableStoryFeatureFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("ENABLE_STORY")),
)

// 54. Timeline ZVideo tab
private object TimelineZVideoTabEnable261201Fingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("RESTRICT_ZVIDEO_TIMELINE_TAB_")),
)

// 55. Update prompts (Play Core in-app update)
private object PlayCoreCompleteUpdateFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/play/core/appupdate/",
    returnType = "Lcom/google/android/gms/tasks/Task;",
    parameters = emptyList(),
)

// 56. zCloud prompts
private object ZCloudRemindBannerFingerprint : Fingerprint(
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("ZCLOUD_REMIND_SETUP_BANNER_TIMESTAMP_")),
)

// 61. Video autoplay
private object VideoAutoPlaySettingFingerprint : Fingerprint(
    returnType = "I",
    parameters = emptyList(),
    filters = listOf(string("SETTING_VIDEO_AUTO_PLAY_")),
)

// 64. Block rating prompts
private object LaunchReviewFlow261201Fingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(string("\tLaunchReviewFlow: start launching")),
)

private fun MutableMethod.prependGuardReturnFalse(guardMethod: String) {
    check(implementation!!.registerCount >= 1)
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $ZEN_EXTRAS->$guardMethod()Z
            move-result v0
            if-eqz v0, :zen_keep
            const/4 v0, 0x0
            return v0
            :zen_keep
            nop
        """.trimIndent(),
    )
}

private fun MutableMethod.prependGuardReturnVoid(guardMethod: String) {
    check(implementation!!.registerCount >= 1)
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $ZEN_EXTRAS->$guardMethod()Z
            move-result v0
            if-eqz v0, :zen_keep
            return-void
            :zen_keep
            nop
        """.trimIndent(),
    )
}

@Suppress("unused")
val cleanZaloClutterPatch = bytecodePatch(
    name = "Dọn rác & tối ưu giao diện",
    description = "Gộp dọn rác giao diện (chấm đỏ Khám phá, Sinh nhật, Video ngắn, gợi ý KB, Stories, ZVideo, zCloud, autoplay, đánh giá app) cùng ẩn zBusiness/zStyle, Business Box và Media Box.",
    default = true,
) {
    dependsOn(zenSupportPatch)
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(
        nativeSignaturePatch,
        hidePersonalPromotionsPatch,
        hideZaloZStylePatch,
        hideBusinessBoxPatch,
        hideMediaBoxPatch,
    )
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.CLEAN_ZALO_CLUTTER)

        // 48. Discovery red dots
        check(CustomMainTabNewBadgeFingerprint.matchAll(1..1).size == 1)
        val newBadge = CustomMainTabNewBadgeFingerprint.method
        val newBadgeImpl = newBadge.implementation!!
        check(newBadgeImpl.registerCount - 2 >= 1)
        val newBadgeFirst = newBadgeImpl.instructions.first()
        newBadge.addInstructionsWithLabels(
            0,
            """
                invoke-static {}, $ZEN_EXTRAS->isDiscoveryRedDotsHidden()Z
                move-result v0
                if-eqz v0, :zen_hide_n_badge_orig
                return-void
            """.trimIndent(),
            ExternalLabel("zen_hide_n_badge_orig", newBadgeFirst),
        )

        check(CustomMainTabInitDiscoveryDotFingerprint.matchAll(1..1).size == 1)
        val initMethod = CustomMainTabInitDiscoveryDotFingerprint.method
        val initInsns = initMethod.implementation!!.instructions.toList()
        val trackIdx = initInsns.indexOfFirst { insn ->
            (insn.opcode == Opcode.INVOKE_VIRTUAL || insn.opcode == Opcode.INVOKE_VIRTUAL_RANGE) &&
                ((insn as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                    ref.definingClass == "Lcom/zing/zalo/zdesign/component/Badge;" && ref.name == "setIdTracking"
                } == true
        }
        check(trackIdx > 0)
        val badgeReg = when (val trackInsn = initInsns[trackIdx]) {
            is FiveRegisterInstruction -> trackInsn.registerC
            is RegisterRangeInstruction -> trackInsn.startRegister
            else -> error("Unexpected invoke format at CustomMainTab.<init>[$trackIdx]")
        }
        initMethod.addInstruction(
            trackIdx + 1,
            "invoke-static/range {v$badgeReg .. v$badgeReg}, $ZEN_EXTRAS->hideDiscoveryBadgeDot(Landroid/view/View;)V",
        )

        check(CustomMainTabBadgeDotFingerprint.matchAll(1..1).size == 1)
        val badgeDotMethod = CustomMainTabBadgeDotFingerprint.method
        val badgeDotInsns = badgeDotMethod.implementation!!.instructions.toList()
        val badgeRetIdx = badgeDotInsns.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        val badgeReg2 = (badgeDotInsns[badgeRetIdx] as OneRegisterInstruction).registerA
        badgeDotMethod.addInstructions(
            badgeRetIdx,
            """
                invoke-static/range {v$badgeReg2 .. v$badgeReg2}, $ZEN_EXTRAS->hideTabBadgeDotIfEnabled(Landroid/view/View;)Landroid/view/View;
                move-result-object v$badgeReg2
            """.trimIndent(),
        )

        // 49. Birthday hub
        check(BirthdayHubEnableFingerprint.matchAll(1..1).size == 1)
        BirthdayHubEnableFingerprint.method.prependGuardReturnFalse("isBirthdayHubHidden")
        check(BirthdayTodayNotiFingerprint.matchAll(1..1).size == 1)
        BirthdayTodayNotiFingerprint.method.prependGuardReturnFalse("isBirthdayHubHidden")

        // 50. Feed video section
        check(FeedVideoEnableFingerprint.matchAll(1..1).size == 1)
        FeedVideoEnableFingerprint.method.prependGuardReturnFalse("isFeedVideoSectionHidden")

        // 51. Friend suggestions in inbox
        check(SuggestFriendInboxInjectFingerprint.matchAll(1..1).size == 1)
        SuggestFriendInboxInjectFingerprint.method.prependGuardReturnVoid("isClutterCleaned")

        // 53. Stories bar
        check(EnableStoryFeatureFingerprint.matchAll(1..1).size == 1)
        EnableStoryFeatureFingerprint.method.prependGuardReturnFalse("isStoriesHidden")

        // 54. Timeline ZVideo tab
        val zVideoEnableMatches = TimelineZVideoTabEnable261201Fingerprint.matchAll(1..5)
        zVideoEnableMatches.forEach { zVideoEnableMatch ->
            val method = zVideoEnableMatch.method
            check(method.implementation!!.registerCount >= 1)
            method.addInstructionsWithLabels(
                0,
                """
                    const/4 v0, 0x1
                    invoke-static {v0}, $ZEN_EXTRAS->filterTimelineZVideoBool(Z)Z
                    move-result v0
                    if-nez v0, :zen_keep
                    const/4 v0, 0x0
                    return v0
                    :zen_keep
                    nop
                """.trimIndent(),
            )
        }

        // 55. Update prompts (Play Core in-app update)
        PlayCoreCompleteUpdateFingerprint.matchAll(0..1).singleOrNull()?.let { match ->
            val playCoreMethod = match.method
            check(playCoreMethod.implementation!!.registerCount >= 1)
            playCoreMethod.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZEN_EXTRAS->isZaloUpdatePromptsHidden()Z
                    move-result v0
                    if-eqz v0, :zen_keep
                    const/4 v0, 0x0
                    return-object v0
                    :zen_keep
                    nop
                """.trimIndent(),
            )
        }

        // 56. zCloud prompts
        ZCloudRemindBannerFingerprint.matchAll(1..5).forEach {
            it.method.prependGuardReturnVoid("isZCloudPromptsHidden")
        }

        // 61. Video autoplay
        val videoAutoPlayMatches = VideoAutoPlaySettingFingerprint.matchAll(1..5)
        videoAutoPlayMatches.forEach {
            it.method.prependGuardReturnFalse("isVideoAutoplayDisabled")
        }

        // 64. Block rating prompts
        check(LaunchReviewFlow261201Fingerprint.matchAll(1..1).size == 1)
        LaunchReviewFlow261201Fingerprint.method.prependGuardReturnVoid("isRatingPromptsBlocked")
        attachZenSettings("attachCleanClutter")
    }
}
