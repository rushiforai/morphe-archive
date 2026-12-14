package app.patches.adm

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.fieldAccess
import app.morphe.patcher.string
import com.android.tools.smali.dexlib2.Opcode

/** The RevenueCat callback that writes the entitlement flag. */
internal object DisableAdsCallback : Fingerprint(
    returnType = "V",
    // The purchase dialog also reads the entitlement name but takes an Activity.
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
    filters = listOf(
        string(Constants.ENTITLEMENT_DISABLE_ADS),
        fieldAccess(
            definingClass = "this",
            type = "Z",
            opcode = Opcode.SPUT_BOOLEAN,
        ),
    ),
)
