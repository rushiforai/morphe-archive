package dev.syrup.tekelsilen.patches.vodafone.popups

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.BUSINESS_HOME_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.FIXED_HOME_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.HOME_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.IN_APP_ITEMS
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.IN_APP_RESPONSE
import dev.syrup.tekelsilen.patches.vodafone.shared.disable
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.methodOf
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch
import dev.syrup.tekelsilen.patches.vodafone.shared.returnNull

/** Opens the full screen web popup on top of any screen. */
internal object ShowInAppPopupFingerprint : Fingerprint(
    returnType = "V",
    parameters = listOf(IN_APP_ITEMS),
    strings = listOf("InAppPopUpFragment"),
)

/** Opens the "rate us" sheet after every few app launches. */
internal object ShowRateUsFingerprint : Fingerprint(
    returnType = "V",
    strings = listOf("rateUsAppOpenLastDate", "isMarketDirection"),
)

@Suppress("unused")
val disablePopupsPatch =
    patch(
        name = "Disable popups",
        description = "Disables campaign popups, popups triggered by push messages, and the rating prompt.",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("disable_popups")

            // The dialog class itself is left alone, because the shop also uses it for its own pages.
            listOf(HOME_RESPONSE, FIXED_HOME_RESPONSE, BUSINESS_HOME_RESPONSE, IN_APP_RESPONSE)
                .forEach { returnNull(it, "getInAppResponse", "disable_popups") }

            // The generic popup listener forwards null to this method, which would crash on it.
            ShowInAppPopupFingerprint.method.disable("disable_popups")

            ShowRateUsFingerprint.method.disable("disable_popups")

            // Netmera is the push provider. Opening a notification takes a different path and still works.
            methodOf("Lcom/netmera/PushManager;", "handlePopup").disable("disable_popups")
            methodOf("Lcom/netmera/PushManager;", "handleInAppMessage").disable("disable_popups")
            methodOf("Lcom/netmera/NetmeraExecutor;", "showPopupIfHasAny").disable("disable_popups")
            methodOf("Lcom/netmera/NetmeraExecutor;", "showInAppMessageIfHasAny").disable("disable_popups")
        }
    }
