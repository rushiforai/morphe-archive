package app.template.patches.telegram.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.StoriesReadReceiptFlowFingerprint
import app.template.patches.telegram.StoriesReadReceiptFlowLegacyFingerprint
import app.template.patches.telegram.Telegram1344StoriesReadReceiptAndroidFingerprint
import app.template.patches.telegram.Telegram1344StoriesReadReceiptWebFingerprint
import app.template.patches.telegram.Telegram1342StoriesReadReceiptAndroidFingerprint
import app.template.patches.telegram.Telegram1342StoriesReadReceiptWebFingerprint
import app.template.patches.telegram.Telegram1341StoriesReadReceiptAndroidFingerprint
import app.template.patches.telegram.Telegram1341StoriesReadReceiptWebFingerprint
import app.template.patches.telegram.Telegram1340StoriesReadReceiptNormalFingerprint
import app.template.patches.telegram.Telegram1340StoriesReadReceiptWebFingerprint
import app.template.patches.telegram.Telegram1331StoriesReadReceiptNormalFingerprint
import app.template.patches.telegram.Telegram1331StoriesReadReceiptWebFingerprint
import app.template.patches.telegram.TelegramR8StoriesReadReceiptNormalFingerprint
import app.template.patches.telegram.TelegramR8StoriesReadReceiptWebFingerprint

@Suppress("unused")
val telegramHideStoriesReadPatch = bytecodePatch(
    name = "Hide Stories read status",
    description = "Prevents the client from processing and sending Stories read receipts.",
    default = true,
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )

    execute {
        // The target method returns Z. Returning true preserves its success/handled
        // contract while skipping the local read update and TL_stories_readStories request.
        // Telegram 13.4.0 Android/Web use independently fingerprinted boolean
        // dispatchers (zta.X and xua.X); Telegram 13.3.1 retains wg.f5.Y and zg.d5.Y.
        val currentR8Methods = listOfNotNull(
            Telegram1344StoriesReadReceiptAndroidFingerprint.methodOrNull,
            Telegram1344StoriesReadReceiptWebFingerprint.methodOrNull,
            Telegram1342StoriesReadReceiptAndroidFingerprint.methodOrNull,
            Telegram1342StoriesReadReceiptWebFingerprint.methodOrNull,
            Telegram1341StoriesReadReceiptAndroidFingerprint.methodOrNull,
            Telegram1341StoriesReadReceiptWebFingerprint.methodOrNull,
            Telegram1340StoriesReadReceiptNormalFingerprint.methodOrNull,
            Telegram1340StoriesReadReceiptWebFingerprint.methodOrNull,
            Telegram1331StoriesReadReceiptNormalFingerprint.methodOrNull,
            Telegram1331StoriesReadReceiptWebFingerprint.methodOrNull,
            TelegramR8StoriesReadReceiptNormalFingerprint.methodOrNull,
            TelegramR8StoriesReadReceiptWebFingerprint.methodOrNull,
        ).distinct()
        if (currentR8Methods.isNotEmpty()) {
            currentR8Methods.forEach { method ->
                method.addInstructions(0, """
                    const/4 v0, 0x1
                    return v0
                """)
            }
        } else {
            val legacyMethod = StoriesReadReceiptFlowFingerprint.methodOrNull
                ?: StoriesReadReceiptFlowLegacyFingerprint.methodOrNull
            // Older builds retain their separately fingerprinted named helper.
            legacyMethod?.addInstructions(
                0,
                """
                    const/4 v0, 0x1
                    return v0
                """,
            )
        }
    }
}
