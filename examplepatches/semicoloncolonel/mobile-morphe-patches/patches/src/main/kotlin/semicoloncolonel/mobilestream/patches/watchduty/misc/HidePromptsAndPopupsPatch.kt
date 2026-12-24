package semicoloncolonel.mobilestream.patches.watchduty.misc

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.BytecodePatch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.patch.resourcePatch
import semicoloncolonel.mobilestream.patches.shared.misc.blockPlayReviewSheet
import semicoloncolonel.mobilestream.patches.shared.misc.isOptionOn
import semicoloncolonel.mobilestream.patches.shared.misc.returnEarly
import semicoloncolonel.mobilestream.patches.watchduty.shared.Constants
import semicoloncolonel.mobilestream.patches.watchduty.shared.Edit
import semicoloncolonel.mobilestream.patches.watchduty.shared.editWebBundle

// The app's prompts and pop-ups, one option each.
//
// Update prompt: every 14 days the app shows an "update available" bar when
//   the Capacitor AppUpdate plugin reports a newer Play Store version. The
//   plugin's getAppUpdateInfo now answers UPDATE_NOT_AVAILABLE (1) without
//   asking Play. Updating through Morphe is not affected.
// Rating prompt: Google Play's rate-this-app sheet, which the app requests
//   after a donation or membership payment.
// Donation pop-ups: the monthly "Support Us" dialog over the map and the
//   weekly donation banner on new wildfire pages. Both hooks return early when
//   the user is a supporter. Those two hooks now read the user as a supporter.
//   Nothing else reads that value from them, so membership features, the
//   menu, and the Donate and Membership pages are unchanged.
// Support menu: the "Support Our Mission" section of the side menu, with its
//   Membership and Donate links. The menu shows it when showSupportUs is true.
//   That value now follows hasActiveMembership, so a member keeps the "Your
//   membership" link for managing the plan and everyone else no longer sees
//   the section. The Membership and Donate pages still open from elsewhere,
//   and member features stay locked to members.

private const val APP_UPDATE_PLUGIN = "Lio/capawesome/capacitorjs/plugins/appupdate/AppUpdatePlugin;"
private const val PLUGIN_CALL = "Lcom/getcapacitor/PluginCall;"
private const val JS_OBJECT = "Lcom/getcapacitor/JSObject;"

internal object GetAppUpdateInfoFingerprint : Fingerprint(
    definingClass = APP_UPDATE_PLUGIN,
    name = "getAppUpdateInfo",
    parameters = listOf(PLUGIN_CALL),
    returnType = "V",
)

// The destructuring at the top of the dialog's and the banner's hooks, each
// followed by the state it alone reads. Minified names change per release.
private const val ID = "[\\w$]+"
private const val SUPPORT_US_HOOKS =
    "\\{isSupporter:($ID),showSupportUs:($ID)\\}=($ID)\\(\\)" +
        "(?=,\\{combinedOnboardedAt:$ID\\}=$ID\\(\\),\\{(?:popupLastShownTimestamp|getGeoEventBannerLastShownTimestamp))"

// The side menu's useAuthState() destructuring. The default value refers to
// hasActiveMembership, bound earlier in the same pattern. The December 2026
// version also reads showMembershipProFeatures, before user.
private const val DRAWER_NAV_AUTH =
    "(\\{isAuthenticated:$ID,hasActiveMembership:($ID),(?:showMembershipProFeatures:$ID,)?user:$ID," +
        "permissions:\\{canManageOrganization:$ID,isInternalUser:$ID\\},)showSupportUs:($ID)\\}"

private val webPromptsPatch = resourcePatch {
    execute {
        val edits = mutableListOf<Edit>()
        if (isOptionOn(hidePromptsAndPopupsPatch, "donationPopUps")) {
            edits += Edit(
                label = "the Support Us dialog and banner checks",
                pattern = SUPPORT_US_HOOKS,
                // The hook still runs, so React's hook order is unchanged.
                replacement = "{isSupporter:$1,showSupportUs:$2}=($3(),{isSupporter:!0,showSupportUs:!1})",
                minMatches = 2,
            )
        }
        if (isOptionOn(hidePromptsAndPopupsPatch, "supportMenu")) {
            edits += Edit(
                label = "the side menu's Support Our Mission check",
                pattern = DRAWER_NAV_AUTH,
                // An unknown key, so the default (hasActiveMembership) applies.
                replacement = "$1showSupportUsMsp:$3=$2}",
            )
        }
        if (edits.isNotEmpty()) editWebBundle(*edits.toTypedArray())
    }
}

@Suppress("unused")
val hidePromptsAndPopupsPatch: BytecodePatch = bytecodePatch(
    name = "Hide prompts and pop-ups",
    description = "Hides the prompts and pop-ups you choose in the patch options.",
) {
    category("Interface")
    compatibleWith(Constants.COMPATIBILITY)
    dependsOn(webPromptsPatch)
    extendWith("extensions/extension.mpe")

    booleanOption(
        key = "updatePrompt",
        default = true,
        title = "Update prompt",
        description = "Stops the bar that asks you to update the app.",
    )
    booleanOption(
        key = "rating",
        default = true,
        title = "Rating prompt",
        description = "Stops Google Play's rate-this-app sheet after a payment.",
    )
    booleanOption(
        key = "donationPopUps",
        default = true,
        title = "Donation pop-ups",
        description = "Stops the Support Us pop-up on the map and the donation banner on wildfire pages. Memberships and the Donate page are not affected.",
    )
    booleanOption(
        key = "supportMenu",
        default = true,
        title = "Support menu",
        description = "Removes the Membership and Donate links from the side menu. Members keep the link to their membership.",
    )

    execute {
        if (isOptionOn(hidePromptsAndPopupsPatch, "updatePrompt")) {
            // Two locals only: the method has v0 and v1 before its parameters.
            GetAppUpdateInfoFingerprint.method.returnEarly(
                """
                    new-instance v0, $JS_OBJECT
                    const-string v1, "{\"updateAvailability\":1}"
                    invoke-direct { v0, v1 }, $JS_OBJECT-><init>(Ljava/lang/String;)V
                    invoke-virtual { p1, v0 }, $PLUGIN_CALL->resolve($JS_OBJECT)V
                    return-void
                """,
            )
        }
        if (isOptionOn(hidePromptsAndPopupsPatch, "rating")) blockPlayReviewSheet()
    }
}
