package app.template.patches.telegram.premium

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import app.template.patches.shared.Constants.TELEGRAM_COMPATIBILITY
import app.template.patches.shared.Constants.TELEGRAM_WEB_COMPATIBILITY

import app.template.patches.telegram.Telegram1346TranslationsManualAndroidFingerprint
import app.template.patches.telegram.Telegram1346TranslationsManualWebFingerprint
import app.template.patches.telegram.Telegram1346TranslationsAutoAndroidFingerprint
import app.template.patches.telegram.Telegram1346TranslationsAutoWebFingerprint
import app.template.patches.telegram.Telegram1346DevicePerformanceClassAndroidFingerprint
import app.template.patches.telegram.Telegram1346DevicePerformanceClassWebFingerprint
import app.template.patches.telegram.signature.telegramSpoofDependency

private val telegram1346PremiumUserAndroidFingerprint = Fingerprint(
    definingClass = "Lx87;", name = "F2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
private val telegram1346PremiumUserWebFingerprint = Fingerprint(
    definingClass = "Ld97;", name = "F2", returnType = "Z",
    parameters = listOf("Lorg/telegram/tgnet/TLRPC\$User;"),
)
private val telegram1346UserConfigPremiumAndroidFingerprint = Fingerprint(
    definingClass = "La6c;", name = "p", returnType = "Z", parameters = emptyList(),
)
private val telegram1346UserConfigPremiumWebFingerprint = Fingerprint(
    definingClass = "Le7c;", name = "p", returnType = "Z", parameters = emptyList(),
)
private val telegram1346UserConfigHasPremiumOnAccountsAndroidFingerprint = Fingerprint(
    definingClass = "La6c;", name = "n", returnType = "Z", parameters = emptyList(),
)
private val telegram1346UserConfigHasPremiumOnAccountsWebFingerprint = Fingerprint(
    definingClass = "Le7c;", name = "n", returnType = "Z", parameters = emptyList(),
)

@Suppress("unused")
val telegramPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Telegram 13.4.6 local Premium entitlement gates and available Premium conveniences.",
) {
    compatibleWith(
        TELEGRAM_COMPATIBILITY,
        TELEGRAM_WEB_COMPATIBILITY,
    )

    dependsOn(telegramSpoofDependency())

    execute {
        // Select only fingerprints belonging to Telegram Android/Web targets.
        val premiumUserMethod = requireNotNull(
            telegram1346PremiumUserAndroidFingerprint.methodOrNull
                ?: telegram1346PremiumUserWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 MessagesController.isPremiumUser(User)Z gate" }

        premiumUserMethod.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        // Telegram 13.4.6 also gates Premium UI and feature availability through
        // UserConfig.isPremium(). The 2.8.2 migration retained its exact Android/Web
        // fingerprints but accidentally stopped applying the hook, leaving the paywall
        // path enabled even while MessagesController.isPremiumUser(User) was forced true.
        val androidUserConfigPremium = telegram1346UserConfigPremiumAndroidFingerprint.methodOrNull
        val webUserConfigPremium = telegram1346UserConfigPremiumWebFingerprint.methodOrNull
        require((androidUserConfigPremium != null).xor(webUserConfigPremium != null)) {
            "Expected exactly one Telegram 13.4.6 UserConfig.isPremium()Z target; " +
                "Android=${androidUserConfigPremium != null}, Web=${webUserConfigPremium != null}"
        }
        val userConfigPremiumMethod = androidUserConfigPremium ?: webUserConfigPremium!!
        val expectedUserConfigOwner = if (androidUserConfigPremium != null) "La6c;" else "Le7c;"
        require(userConfigPremiumMethod.definingClass == expectedUserConfigOwner &&
            userConfigPremiumMethod.name == "p" &&
            userConfigPremiumMethod.parameterTypes.isEmpty() &&
            userConfigPremiumMethod.returnType == "Z") {
            "Telegram 13.4.6 UserConfig.isPremium()Z fingerprint resolved to an unexpected method"
        }
        userConfigPremiumMethod.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        // R8 13.4.6 moved UserConfig.hasPremiumOnAccounts() into an obfuscated
        // static helper. It aggregates isPremium() across accounts and is a
        // separate client-side gate from the per-account p() method above.
        val userConfigHasPremiumOnAccounts = requireNotNull(
            telegram1346UserConfigHasPremiumOnAccountsAndroidFingerprint.methodOrNull
                ?: telegram1346UserConfigHasPremiumOnAccountsWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 UserConfig.hasPremiumOnAccounts()Z fingerprint" }
        userConfigHasPremiumOnAccounts.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        // Translation toggles are present in the Telegram and Telegram Web targets.
        val translationsManual = requireNotNull(
            Telegram1346TranslationsManualAndroidFingerprint.methodOrNull
                ?: Telegram1346TranslationsManualWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 manual translation entitlement gate" }
        translationsManual?.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        val translationsAuto = requireNotNull(
            Telegram1346TranslationsAutoAndroidFingerprint.methodOrNull
                ?: Telegram1346TranslationsAutoWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 automatic translation entitlement gate" }
        translationsAuto?.addInstructions(0, """
            const/4 v0, 0x1
            return v0
        """)

        val devicePerformanceClass = requireNotNull(
            Telegram1346DevicePerformanceClassAndroidFingerprint.methodOrNull
                ?: Telegram1346DevicePerformanceClassWebFingerprint.methodOrNull,
        ) { "Missing Telegram 13.4.6 device performance class accessor" }
        devicePerformanceClass?.addInstructions(0, """
            const/4 v0, 0x2
            return v0
        """)
    }
}
