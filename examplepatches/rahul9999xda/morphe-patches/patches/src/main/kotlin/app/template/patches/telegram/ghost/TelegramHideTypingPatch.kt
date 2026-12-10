package app.template.patches.telegram.ghost

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.bytecodePatch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.signature.telegramSpoofDependency
import app.template.patches.telegram.Telegram1344SendTypingAndroidFingerprint
import app.template.patches.telegram.Telegram1344SendTypingWebFingerprint
import app.template.patches.telegram.Telegram1343SendTypingAndroidFingerprint
import app.template.patches.telegram.Telegram1343SendTypingWebFingerprint
import app.template.patches.telegram.Telegram1342SendTypingAndroidFingerprint
import app.template.patches.telegram.Telegram1342SendTypingWebFingerprint
import app.template.patches.telegram.Telegram1341SendTypingAndroidFingerprint
import app.template.patches.telegram.Telegram1341SendTypingWebFingerprint
import app.template.patches.telegram.Telegram1340SendTypingNormalFingerprint
import app.template.patches.telegram.Telegram1340SendTypingWebFingerprint
import app.template.patches.telegram.Telegram1331SendTypingNormalFingerprint
import app.template.patches.telegram.Telegram1331SendTypingWebFingerprint
import app.template.patches.telegram.TelegramR8SendTypingNormalFingerprint
import app.template.patches.telegram.TelegramR8SendTypingWebFingerprint

/**
 * Telegram and Telegram Web use independently mapped controller-level
 * sendTyping dispatchers. Older named builds retain their legacy overloads.
 */
private val sendTypingLegacyFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "sendTyping",
    returnType = "Z",
    parameters = listOf("J", "J", "I", "I"),
)

private val sendTypingActionFingerprint = Fingerprint(
    definingClass = "Lorg/telegram/messenger/MessagesController;",
    name = "sendTyping",
    returnType = "Z",
    parameters = listOf("J", "J", "I", "Ljava/lang/String;", "I"),
)

@Suppress("unused")
val telegramHideTypingPatch = bytecodePatch(
    name = "Hide typing indicator",
    description = "Blocks Telegram's controller-level sendTyping dispatch on audited Telegram/Web 13.4.4, 13.4.3 and supported legacy builds.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )
    dependsOn(telegramSpoofDependency())

    execute {
        val currentR8Method =
            Telegram1344SendTypingAndroidFingerprint.methodOrNull
                ?: Telegram1344SendTypingWebFingerprint.methodOrNull
                ?: Telegram1343SendTypingAndroidFingerprint.methodOrNull
                ?: Telegram1343SendTypingWebFingerprint.methodOrNull
                ?: Telegram1342SendTypingAndroidFingerprint.methodOrNull
                ?: Telegram1342SendTypingWebFingerprint.methodOrNull
                ?: Telegram1341SendTypingAndroidFingerprint.methodOrNull
                ?: Telegram1341SendTypingWebFingerprint.methodOrNull
                ?: Telegram1340SendTypingNormalFingerprint.methodOrNull
                ?: Telegram1340SendTypingWebFingerprint.methodOrNull
                ?: Telegram1331SendTypingNormalFingerprint.methodOrNull
                ?: Telegram1331SendTypingWebFingerprint.methodOrNull
                ?: TelegramR8SendTypingNormalFingerprint.methodOrNull
                ?: TelegramR8SendTypingWebFingerprint.methodOrNull
        if (currentR8Method != null) {
            // Current Android/Web builds use independently mapped sendTyping dispatchers.
            currentR8Method.addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        } else {
            requireNotNull(sendTypingLegacyFingerprint.methodOrNull) {
                "Missing MessagesController.sendTyping(JJII)Z"
            }.addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
            requireNotNull(sendTypingActionFingerprint.methodOrNull) {
                "Missing MessagesController.sendTyping(JJILjava/lang/String;I)Z"
            }.addInstructions(0, """
                const/4 v0, 0x0
                return v0
            """)
        }
    }
}
