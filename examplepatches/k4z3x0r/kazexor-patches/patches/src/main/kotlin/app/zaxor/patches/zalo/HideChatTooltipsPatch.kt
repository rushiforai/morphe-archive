/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.zalo

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.patch
import app.morphe.patcher.string
import app.morphe.patcher.util.smali.ExternalLabel
import com.android.tools.smali.dexlib2.AccessFlags

private object ChatPromoTooltipFingerprint : Fingerprint(
    definingClass = "Lcom/zing/zalo/ui/chat/ChatView;",
    returnType = "Z",
    parameters = listOf("Ljava/lang/String;", "L"),
    filters = listOf(
        string("tip.csc.sticker.trending"),
        string("tip.zcloud.file.status"),
        string("tip.community.auto_upgrade"),
    ),
)

private object RecommendPhotoHdBannerFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_SETTING_RECOMMEND_SEND_PHOTO_HD_%s")),
)

private object SuggestRemoveFriendBannerFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_SUGGEST_REMOVE_FRIEND")),
)

private object MissedCallPopupSettingFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("SETTING_SHOW_MISS_CALL_POPUP")),
)

@Suppress("unused")
val hideChatTooltipsPatch = patch(
    name = "Hide chat tooltips",
    description = "Opt-in toggle in Zaxor Settings to suppress promotional tooltips in chat (trending stickers, zCloud/HD photo nags, community upgrades, remove-friend suggestions, and missed-call popups).",
    default = true,
) {
    compatibleWith(Compatibility(
        name = "Zalo",
        packageName = "com.zing.zalo",
        description = "Fast and reliable messaging, HD voice and video calls, file sharing, and social moments.",
        apkFileType = ApkFileType.APKM,
        appIconColor = 0x0068FF,
        targets = listOf(AppTarget(version = "26.12.01", minSdk = 32), AppTarget(version = null, minSdk = 26, isExperimental = true)),
    ))

    dependsOn(nativeSignaturePatch)
    extendWith("extensions/zalo.mpe")

    execute {
        registerApplied(PatchId.HIDE_CHAT_TOOLTIPS)
        val targets = listOf(
            ChatPromoTooltipFingerprint,
            RecommendPhotoHdBannerFingerprint,
            SuggestRemoveFriendBannerFingerprint,
            MissedCallPopupSettingFingerprint,
        ).map { fp ->
            check(fp.matchAll(1..1).size == 1)
            fp.method
        }
        targets.forEachIndexed { idx, method ->
            val impl = method.implementation!!
            val paramSlots = (if (AccessFlags.STATIC.isSet(method.accessFlags)) 0 else 1) +
                method.parameterTypes.sumOf { if (it.toString() == "J" || it.toString() == "D") 2 else 1 }
            check(impl.registerCount - paramSlots >= 1) {
                "Hide chat tooltips: ${method.definingClass}->${method.name} lacks a free local register (regs=${impl.registerCount}, params=$paramSlots)"
            }
            val first = impl.instructions.first()
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZAXOR_EXTRAS->isChatTooltipsHidden()Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_tooltip_$idx
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_allow_tooltip_$idx", first),
            )
        }
        registerHooks(PatchId.HIDE_CHAT_TOOLTIPS, *targets.toTypedArray())
        attachZaxorSettings("attachHideChatTooltips")
    }
}
