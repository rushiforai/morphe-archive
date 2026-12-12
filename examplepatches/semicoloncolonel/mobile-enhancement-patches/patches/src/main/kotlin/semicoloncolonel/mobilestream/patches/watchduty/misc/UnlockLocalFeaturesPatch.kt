package semicoloncolonel.mobilestream.patches.watchduty.misc

import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.watchduty.shared.Constants
import semicoloncolonel.mobilestream.patches.watchduty.shared.Edit
import semicoloncolonel.mobilestream.patches.watchduty.shared.editWebBundle

// Client-side gates that do not require a server membership response.
//
// County limit: free accounts are limited to 4 notification counties. The
//   check is local (if !showMembershipFeatures && count > maxChecked). Raising
//   the limit lets the client select more counties. The server may still
//   reject the extra subscriptions.
// Coordinate blur: exact incident coordinates are blurred with a CSS filter
//   and the expand action becomes a paywall link when showMembershipFeatures
//   is false. The coordinates are already in the data the client received.
//   Removing the blur shows the numbers.
// Membership features: showMembershipFeatures and showMembershipProFeatures
//   gate the UI for member layers, tools, and the county selector. Forcing
//   them true unlocks the buttons. The data endpoints may still check the
//   auth token.

private const val ID = "[\\w$]+"

// The county limit check. b is showMembershipFeatures, r is maxChecked (default 4).
private const val COUNTY_LIMIT =
    "if\\(!($ID)&&($ID)!==($ID)\\.OFF\\.key&&($ID)>($ID)\\)"

// The blur filter assignment in the coordinate component.
private const val COORD_BLUR =
    "($ID)=($ID)\\?`blur\\(3px\\)`:void 0"

// The isProMember and showMembershipProFeatures computation.
// c = hasActiveMembership && planType === 'pro'
// u = isProMember || staffRoles
private const val MEMBERSHIP_FLAGS =
    "($ID)=($ID)&&($ID)\\?\\.supporterStatus\\?\\.planType===`pro`,($ID)=($ID)\\(($ID)\\),($ID)=($ID)\\|\\|($ID)\\(($ID)\\)"

private val webUnlockPatch = resourcePatch {
    execute {
        val edits = mutableListOf<Edit>()
        if (isOptionOn(unlockLocalFeaturesPatch, "countyLimit")) {
            edits += Edit(
                label = "the county notification limit check",
                pattern = COUNTY_LIMIT,
                // Always pass the check.
                replacement = "if(!1)",
            )
        }
        if (isOptionOn(unlockLocalFeaturesPatch, "coordinateBlur")) {
            edits += Edit(
                label = "the incident coordinate blur",
                pattern = COORD_BLUR,
                // Never blur.
                replacement = "$1=void 0",
            )
        }
        if (isOptionOn(unlockLocalFeaturesPatch, "membershipFeatures")) {
            edits += Edit(
                label = "the membership feature flags",
                pattern = MEMBERSHIP_FLAGS,
                // Force both flags true.
                replacement = "$1=!0,$4=$5($6),$7=!0",
            )
        }
        if (edits.isNotEmpty()) editWebBundle(*edits.toTypedArray())
    }
}

@Suppress("unused")
val unlockLocalFeaturesPatch: BytecodePatch = bytecodePatch(
    default = false,
    name = "Unlock local features",
    description = "Unlocks features that are decided on the device. Server data is not changed.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(webUnlockPatch)

    booleanOption(
        key = "countyLimit",
        default = false,
        title = "County limit",
        description = "Removes the 4-county limit on notifications. The server may still reject extra counties.",
    )
    booleanOption(
        key = "coordinateBlur",
        default = false,
        title = "Coordinate blur",
        description = "Shows exact incident coordinates instead of blurring them.",
    )
    booleanOption(
        key = "membershipFeatures",
        default = false,
        title = "Membership features",
        description = "Unlocks the buttons for member layers and tools. The data behind them may still be server-gated.",
    )

    execute { }
}
