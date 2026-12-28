// Copyright (C) 2026 KazeXor contributors (https://github.com/k4z3x0r/kazexor-patches)
// SPDX-License-Identifier: GPL-3.0-or-later
package app.zaxor.patches.messenger

import app.morphe.patcher.Patcher
import app.morphe.patcher.PatcherConfig
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking

/**
 * Applies the privacy and feature patches to the stock base APK named by KZX_MESSENGER_APK; does nothing without it.
 * KZX_MESSENGER_DEX_OUT, when set, keeps the patched dex files for inspection.
 */
class MessengerApplyTest {
    @Test fun patchesApplyToStockApk() {
        val apk = System.getenv("KZX_MESSENGER_APK")?.let(::File) ?: return
        val work = kotlin.io.path.createTempDirectory("kzx-messenger").toFile()
        try {
            Patcher(PatcherConfig(apk, work)).use { patcher ->
                patcher += setOf(
                    messengerTypingPatch, messengerReadReceiptPatch, messengerAppearOfflinePatch,
                    messengerHideAdsPatch, messengerHideMetaAiPatch, messengerHideAiStickersPatch,
                    messengerHideClutterPatch, messengerHideExtraTabsPatch,
                    messengerAnonymousStoriesPatch, messengerHoldStoriesPatch,
                    messengerAllowScreenshotsPatch, messengerBlockCaptureDetectionPatch,
                    messengerBlockUpdatePromptsPatch, messengerFullQualityPhotosPatch,
                    messengerSaveVoicePatch, messengerExternalLinksPatch,
                    messengerShowUnsentPatch, messengerChatLockPatch,
                    messengerHideInstantsPatch, messengerHideGamesPatch, messengerHideStoryCardsPatch,
                    messengerHideFriendCardsPatch, messengerHideQrCodePatch, messengerHideNewMessagePatch,
                    messengerHideStatusBarPatch, messengerRefreshRatePatch,
                    messengerMessageLogPatch, messengerQuietModePatch, messengerOpenChatListPatch,
                    messengerBlurMenusPatch, messengerAppListPatch, messengerSharedPermissionsPatch,
                    messengerHideMarkReadPatch, messengerSaveStoriesPatch,
                    messengerHideCallButtonsPatch, messengerHideAvatarStickersPatch, messengerHideQuickReactionPatch,
                    messengerHideMenuItemsPatch, messengerHideCommunitySuggestionsPatch, messengerDeviceIdSharingPatch,
                    messengerAutoReplyPatch, messengerCustomSoundPatch, messengerQuietGroupsPatch, messengerHideWordsPatch,
                )
                val failures = runBlocking { patcher().toList() }.mapNotNull { result ->
                    result.exception?.let { "${result.patch.name}: ${it.message}" }
                }
                assertEquals(emptyList(), failures)
                val out = System.getenv("KZX_MESSENGER_DEX_OUT")?.let(::File)?.apply { mkdirs() }
                patcher.get().dexFiles.forEach { dex ->
                    dex.stream.use { input -> out?.let { File(it, dex.name).outputStream().use(input::copyTo) } }
                }
            }
        } finally {
            work.deleteRecursively()
        }
    }
}
