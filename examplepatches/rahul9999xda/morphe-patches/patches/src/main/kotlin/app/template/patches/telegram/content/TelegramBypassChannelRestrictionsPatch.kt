package app.template.patches.telegram.content

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY
import app.template.patches.telegram.Telegram1346GetRestrictionReasonAndroidFingerprint
import app.template.patches.telegram.Telegram1346GetRestrictionReasonWebFingerprint
import app.template.patches.telegram.Telegram1346IsSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1346IsSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1346ShowSensitiveContentAndroidFingerprint
import app.template.patches.telegram.Telegram1346ShowSensitiveContentWebFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectSensitiveAndroidFingerprint
import app.template.patches.telegram.Telegram1346MessageObjectSensitiveWebFingerprint
import app.template.patches.telegram.Telegram1346ShowCantOpenAlertAndroidFingerprint
import app.template.patches.telegram.Telegram1346ShowCantOpenAlertWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency

@Suppress("unused")
val telegramBypassChannelRestrictionsPatch = patch(
    name = "Bypass channel restrictions",
    description = "Bypasses Telegram 13.4.6 sensitive-content and restricted-channel access gates.",
) {
    compatibleWith(TELEGRAM_COMPATIBILITY, TELEGRAM_WEB_COMPATIBILITY)
    dependsOn(telegramSpoofDependency())

    execute {
        val android = Telegram1346GetRestrictionReasonAndroidFingerprint.methodOrNull
        val web = Telegram1346GetRestrictionReasonWebFingerprint.methodOrNull
        require((android != null) xor (web != null)) {
            "Expected exactly one Telegram 13.4.6 Android/Web restriction-reason method; Android=${android != null}, Web=${web != null}"
        }
        val isAndroid = android != null

        requireNotNull(android ?: web).addInstructions(0, """
            const/4 v0, 0x0
            return-object v0
        """)

        requireNotNull(
            if (isAndroid) Telegram1346IsSensitiveAndroidFingerprint.methodOrNull
            else Telegram1346IsSensitiveWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 isSensitive restriction predicate" }.addInstructions(0, """
            const/4 v0, 0x0
            return v0
        """)

        requireNotNull(
            if (isAndroid) Telegram1346ShowSensitiveContentAndroidFingerprint.methodOrNull
            else Telegram1346ShowSensitiveContentWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 showSensitiveContent setting" }.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        requireNotNull(
            if (isAndroid) Telegram1346MessageObjectSensitiveAndroidFingerprint.methodOrNull
            else Telegram1346MessageObjectSensitiveWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 MessageObject sensitive-content gate" }.addInstructions(0, """
            const/4 v0, 0x0
            return v0
        """)

        requireNotNull(
            if (isAndroid) Telegram1346ShowCantOpenAlertAndroidFingerprint.methodOrNull
            else Telegram1346ShowCantOpenAlertWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 showCantOpenAlert handler" }.addInstructions(0, "return-void")
    }
}
