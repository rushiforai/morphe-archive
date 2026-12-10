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

private object AutoPlayStickerBannerFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_AUTO_PLAY_STICKER_IN_BANNER")),
)

private object AutoPlayStickerBubbleFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_AUTO_PLAY_STICKER_IN_BUBBLE")),
)

private object AutoPlayStickerPanelFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_AUTO_PLAY_STICKER_IN_STICKER_PANEL")),
)

private object AutoPlayStickerReplyFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_AUTO_PLAY_STICKER_IN_STICKER_REPLY")),
)

private object StickerPopupEnableFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    parameters = emptyList(),
    filters = listOf(string("ENABLE_STICKER_POPUP")),
)

@Suppress("unused")
val disableAutoPlayStickersPatch = patch(
    name = "Disable animated sticker autoplay",
    description = "Opt-in toggle in Zaxor Settings to stop animated stickers from auto-playing in bubbles, banners, replies, and the sticker panel, and to suppress full-screen sticker popups.",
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
        registerApplied(PatchId.DISABLE_ANIMATED_STICKER_AUTOPLAY)
        val targets = listOf(
            AutoPlayStickerBannerFingerprint,
            AutoPlayStickerBubbleFingerprint,
            AutoPlayStickerPanelFingerprint,
            AutoPlayStickerReplyFingerprint,
            StickerPopupEnableFingerprint,
        ).map { fp ->
            check(fp.matchAll(1..1).size == 1)
            fp.method
        }
        targets.forEachIndexed { idx, method ->
            val impl = method.implementation!!
            check(impl.registerCount >= 1)
            val first = impl.instructions.first()
            method.addInstructionsWithLabels(
                0,
                """
                    invoke-static {}, $ZAXOR_EXTRAS->isStickerAutoPlayDisabled()Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_sticker_anim_$idx
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_allow_sticker_anim_$idx", first),
            )
        }
        registerHooks(PatchId.DISABLE_ANIMATED_STICKER_AUTOPLAY, *targets.toTypedArray())
        attachZaxorSettings("attachDisableAutoPlayStickers")
    }
}
