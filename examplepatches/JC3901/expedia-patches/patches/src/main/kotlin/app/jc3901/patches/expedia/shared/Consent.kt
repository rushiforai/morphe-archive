package app.jc3901.patches.expedia.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.smali.ExternalLabel

internal const val PRIVACY_SDK = "Lcom/expedia/privacy/onetrust/PrivacySdkImpl;"
internal const val CONSENT_CATEGORY = "Lcom/expedia/platformfeatures/onetrust/Consent\$Category;"
internal const val CONSENT_STATUS = "Lcom/expedia/platformfeatures/onetrust/Consent\$Status;"

/**
 * Makes Expedia's cookie-consent check (OneTrust, the "Privacy preferences" in the app) answer
 * "declined" for these consent [categories] (PERFORMANCE, TARGETING, SOCIAL_MEDIA), wherever you
 * are and whatever you picked. Every part of the app that asks before tracking then acts as if you
 * had said no, the same as when you decline in the EU.
 *
 * All consent questions go through this one private method, so it covers the public
 * getConsentStatus and the app's other checks too. Only while the switch [key] is on.
 */
internal fun BytecodePatchContext.denyConsent(key: String, categories: List<String>) {
    val method = methodOf(PRIVACY_SDK, "getConsentStatus", listOf(CONSENT_CATEGORY, "Z"))
    val code = method.implementation ?: throw PatchException("$PRIVACY_SDK->getConsentStatus has no code")
    // this, category, oneTrustEnabled
    if (code.registerCount - 3 < 1) throw PatchException("$PRIVACY_SDK->getConsentStatus has no free register")

    val checks = categories.joinToString("\n") { category ->
        """
            sget-object v0, $CONSENT_CATEGORY->$category:$CONSENT_CATEGORY
            if-eq p1, v0, :deny
        """
    }
    method.addInstructionsWithLabels(
        0,
        """
            ${isOnSmali(key, 0)}
            if-eqz v0, :original
            $checks
            goto :original
            :deny
            sget-object v0, $CONSENT_STATUS->DENIED:$CONSENT_STATUS
            return-object v0
        """,
        ExternalLabel("original", method.getInstruction(0)),
    )
}
