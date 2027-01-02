package app.lowmist.patches.telegramx.privacy

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.InstructionLocation.MatchAfterWithin
import app.morphe.patcher.methodCall
import app.morphe.patcher.resource.ResourceType
import app.morphe.patcher.resourceLiteral

/**
 * Shows the switches in the menu for testers. The one for the phone number checks a hidden feature, and the parameter
 * is the feature.
 */
internal object ShowPhoneNumberSwitchFingerprint : Fingerprint(
    returnType = "V",
    filters = listOf(
        resourceLiteral(ResourceType.ID, "btn_secret_replacePhoneNumber"),
        methodCall(returnType = "Z", parameters = listOf("I"), location = MatchAfterWithin(10)),
        // Updates the switch. Another method creates the row of it, and also checks the feature.
        methodCall(returnType = "V", parameters = listOf("Z", "Z"), location = MatchAfterWithin(2))
    )
)
