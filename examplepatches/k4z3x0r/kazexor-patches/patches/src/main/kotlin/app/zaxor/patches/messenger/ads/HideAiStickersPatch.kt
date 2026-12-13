/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/messenger/ads/HideAiStickersPatch.kt
package app.zaxor.patches.messenger.ads

import app.morphe.patcher.patch.bytecodePatch
import app.zaxor.patches.messenger.settings.messengerSettingsMenuPatch
import app.zaxor.patches.messenger.shared.MessengerConstants.CATEGORY_ADS_AI
import app.zaxor.patches.messenger.shared.MessengerConstants.COMPATIBILITY_MESSENGER
import app.zaxor.patches.messenger.shared.MessengerConstants.EXTENSION_FILE
import app.zaxor.patches.messenger.shared.MessengerFeatureId
import app.zaxor.patches.messenger.shared.hookPluginGates
import app.zaxor.patches.messenger.shared.markMessengerFeatureApplied

private val AI_STICKER_GATES = setOf(
    "com.facebook.stickers.keyboardls.generatedtab.plugins.core.KeyboardlsGeneratedtabCoreKillSwitch",
    "com.facebook.messaging.suggestedkeyboard.plugins.core.composer.rows.genai.GenAiSearchSuggestedRow",
)

@Suppress("unused")
val hideAiStickersPatch = bytecodePatch(
    name = "Strip AI sticker creation tools",
    description = "Hides AI-generated sticker tabs and GenAI sticker suggestion rows in the sticker tray. [Toggle in Settings: Restart]",
    default = true,
) {
    compatibleWith(COMPATIBILITY_MESSENGER)
    category(CATEGORY_ADS_AI)
    dependsOn(messengerSettingsMenuPatch)
    extendWith(EXTENSION_FILE)

    execute {
        markMessengerFeatureApplied(MessengerFeatureId.HIDE_AI_STICKERS)
        hookPluginGates(MessengerFeatureId.HIDE_AI_STICKERS, AI_STICKER_GATES, required = true)
    }
}
