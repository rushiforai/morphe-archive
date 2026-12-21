package app.polishapps.patches.onet.ads

import app.morphe.patcher.patch.bytecodePatch
import app.polishapps.patches.inpost.shared.parameterTypeNames
import app.polishapps.patches.inpost.shared.singleClass
import app.polishapps.patches.inpost.shared.strings
import app.polishapps.patches.onet.shared.CONFIG_PACKAGE
import app.polishapps.patches.onet.shared.pinFirstField
import app.polishapps.patches.poczta.shared.methodIn
import app.polishapps.patches.shared.Constants.COMPATIBILITY_ONET
import app.polishapps.patches.shared.prependReturn

private const val ADS_CONFIG = "${CONFIG_PACKAGE}AdsConfig;"
private const val ENTITLEMENT_STORE = "Lpl/rasp/premium/onet/mail/ads/AdsEntitlementStore;"
private const val ADS_SERVICE = "Lpl/rasp/premium/onet/mail/ads/internal/AndroidAdsServiceImpl;"
private const val STRING = "Ljava/lang/String;"

@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove ads",
    description = "Removes the ads in the mail list and messages, and tells the article pages that the reader " +
        "has no ads. Paid articles stay paid.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_ONET)

    execute {
        // AdsConfig.enabled: no ad slot is created.
        pinFirstField(ADS_CONFIG) { "const/4 v$it, 0x0" }

        // Starting the Google and Prebid SDKs does not look at that flag.
        methodIn(ADS_SERVICE, "SDK start") { method ->
            method.name == "initializeSdk" && method.returnType == "V" && method.parameterTypes.isEmpty()
        }.prependReturn("return-void")

        // The mail screens only plan ads while this flag is FALSE, so keep it at "ad free".
        methodIn(ENTITLEMENT_STORE, "update") { method ->
            method.returnType == "V" && method.parameterTypeNames() == listOf("Ljava/lang/Boolean;")
        }.prependReturn("sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;")

        // Article pages are web pages. The app tells them about the reader through cookies, prm_no_ads
        // among them, which come from this value class. hasNoAds is its last constructor parameter.
        val userContext = singleClass("web view user context") { classDef ->
            classDef.methods.any { method -> method.strings().any { "WebViewUserContext(" in it } }
        }
        methodIn(userContext.type, "constructor") { method ->
            method.name == "<init>" &&
                method.parameterTypeNames() == listOf(STRING, "Z", "Z", "Z", STRING, "Z", "Z")
        }.prependReturn("const/16 p7, 0x1")
    }
}
