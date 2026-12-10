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

private object EnableSuggestStickerFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("enable_suggest_sticker")),
)

private object UseSuggestStickerV2Fingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("useSuggestStickerV2")),
)

private object UseSuggestStickerOnFeedFingerprint : Fingerprint(
    returnType = "Z",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    parameters = emptyList(),
    filters = listOf(string("useSuggestStickerOnFeed")),
)

@Suppress("unused")
val hideStickerSuggestionsPatch = patch(
    name = "Hide sticker suggestions",
    description = "Opt-in toggle in Zaxor Settings to disable floating sticker auto-suggestion popups while typing in chats and feed.",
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
        registerApplied(PatchId.HIDE_STICKER_SUGGESTIONS)
        val targets = listOf(
            EnableSuggestStickerFingerprint,
            UseSuggestStickerV2Fingerprint,
            UseSuggestStickerOnFeedFingerprint,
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
                    invoke-static {}, $ZAXOR_EXTRAS->isStickerSuggestionsHidden()Z
                    move-result v0
                    if-eqz v0, :zaxor_allow_suggest_$idx
                    const/4 v0, 0x0
                    return v0
                """.trimIndent(),
                ExternalLabel("zaxor_allow_suggest_$idx", first),
            )
        }
        registerHooks(PatchId.HIDE_STICKER_SUGGESTIONS, *targets.toTypedArray())
        attachZaxorSettings("attachStickerSuggestions")
    }
}
