package app.template.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference

// Hide chat tips (issue 130).

/** Shows one tooltip on the chat screen and tells whether it did; on false Zalo tries its next tip. */
private object ShowChatTipFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "L"),
    filters = listOf(string("tip.csc.sticker.trending"), string("tip.zcloud.file.status")),
)

/** Asks to always send photos in HD after the user has done it a few times; does nothing when it was asked before. */
private object RecommendHdFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf("Lcom/zing/zalo/ui/zviews/BaseZaloView;"),
    filters = listOf(string("ENABLE_POPUP_RECOMMEND_SEND_PHOTO_HD_%s")),
)

/** Zalo's switch for the unfriend suggestions after a friend is removed. The manual review tool has its own. */
private object UnfriendSuggestionsFingerprint : Fingerprint(
    returnType = "Z",
    parameters = emptyList(),
    filters = listOf(string("friend@relation_cleanup@suggest_from_delete_friend@enable")),
)

/** Shows or hides the friend list's banner about friends removed from the phone book. */
private object UnfriendBannerFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/zviews/ZaloListView;",
    returnType = "V",
    parameters = emptyList(),
    filters = listOf(string("ENABLE_HINT_DELETE_FRIEND_TAB_CONTACT")),
)

@Suppress("unused")
val hideChatTipsPatch = patch(
    name = "Hide chat tips",
    description = "Hides promotional chat tooltips, the suggestion to send photos in HD and the suggestions to remove " +
        "friends, with a switch in Nezumi's Settings.",
    default = true,
) {
    category("Ads & clutter")

    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01")),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/extension.mpe")

    execute {
        registerApplied(PatchId.HIDE_CHAT_TIPS)

        listOf(ShowChatTipFingerprint, RecommendHdFingerprint, UnfriendSuggestionsFingerprint, UnfriendBannerFingerprint)
            .forEach { check(it.matchAll(1..1).size == 1) }

        // The tip's id is the String field Zalo passes to a static call right after its visibility checks.
        val showTip = ShowChatTipFingerprint.method
        val tipType = showTip.parameterTypes[1].toString()
        val idField = showTip.implementation!!.instructions.zipWithNext().first { (read, call) ->
            read.opcode == Opcode.IGET_OBJECT && call.opcode == Opcode.INVOKE_STATIC &&
                ((read as ReferenceInstruction).reference as FieldReference).let {
                    it.definingClass == tipType && it.type == "Ljava/lang/String;"
                }
        }.let { (read, _) -> (read as ReferenceInstruction).reference }
        showTip.addInstructionsWithLabels(0, """
            if-eqz p2, :nezumi_show_tip
            iget-object v0, p2, $idField
            invoke-static {v0}, $CHAT_TIPS->isTipHidden(Ljava/lang/String;)Z
            move-result v0
            if-eqz v0, :nezumi_show_tip
            const/4 v0, 0x0
            return v0
        """.trimIndent(), ExternalLabel("nezumi_show_tip", showTip.getInstruction(0)))

        val recommendHd = RecommendHdFingerprint.method
        recommendHd.returnEarlyIf("invoke-static {}, $CHAT_TIPS->isHidden()Z", "return-void")

        val suggestions = UnfriendSuggestionsFingerprint.method
        suggestions.returnEarlyIf("invoke-static {}, $CHAT_TIPS->isHidden()Z", "const/4 v0, 0x0\n        return v0")

        // The method's first call reads the banner's switch; off hides a banner already on screen.
        val banner = UnfriendBannerFingerprint.method
        banner.filterResultAfter(0, "$CHAT_TIPS->suggestUnfriend(Z)Z")

        registerHooks(PatchId.HIDE_CHAT_TIPS, showTip, recommendHd, suggestions, banner)
        attachNezumiSettings("attachHideChatTips")
    }
}
