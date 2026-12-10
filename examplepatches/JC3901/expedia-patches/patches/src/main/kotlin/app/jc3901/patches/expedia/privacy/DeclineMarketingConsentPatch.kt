package app.jc3901.patches.expedia.privacy

import app.jc3901.patches.expedia.shared.Constants.COMPATIBILITY_EXPEDIA
import app.jc3901.patches.expedia.shared.addSetting
import app.jc3901.patches.expedia.shared.denyConsent
import app.jc3901.patches.expedia.shared.patchSettingsPatch
import app.morphe.patcher.patch.bytecodePatch

@Suppress("unused")
val declineMarketingConsentPatch = bytecodePatch(
    name = "Decline marketing consent",
    description = "Answers Expedia's \"targeting\" (marketing) cookie question with no, as when you decline it in the " +
            "EU: Salesforce marketing, the Facebook SDK's tracking and the marketing analytics cookie stay off. " +
            "Expedia ties its push notification sign-up to this consent, so you may get no push " +
            "notifications (trips still update in the app and by email).",
    default = false
) {
    category("Privacy")
    compatibleWith(COMPATIBILITY_EXPEDIA)

    dependsOn(patchSettingsPatch)

    execute {
        addSetting("decline_marketing")
        denyConsent("decline_marketing", listOf("TARGETING"))
    }
}
