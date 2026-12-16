package dev.syrup.tekelsilen.patches.vodafone.tariff

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.patch
import dev.syrup.tekelsilen.patches.vodafone.shared.Constants.COMPATIBILITY_VODAFONE
import dev.syrup.tekelsilen.patches.vodafone.shared.addFirstIfOn
import dev.syrup.tekelsilen.patches.vodafone.shared.extensionPatch
import dev.syrup.tekelsilen.patches.vodafone.shared.offerSwitch
import dev.syrup.tekelsilen.patches.vodafone.shared.returnNull

private const val TARIFF_MODEL = "Lcom/vodafone/selfservis/feature/squad/shared/model/tariff"
private const val TARIFF_BANNERS = "$TARIFF_MODEL/TariffAndBannerResponse;"
private const val TARIFF_TARGETED_BANNER = "$TARIFF_MODEL/TariffAndPackagesComponentResponse;"
private const val CONTRACT_BANNER = "$TARIFF_MODEL/ContractBannerResponse;"

/** The state of the "Tarifem ve Paketlerim" page. */
internal object TariffPageStateToStringFingerprint : Fingerprint(
    name = "toString",
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
    strings = listOf("TariffMainUIState(tariff="),
)

@Suppress("unused")
val hideTariffBannerPatch =
    patch(
        name = "Hide tariff page banners",
        description = "Hides the tariff and Happy promotions on \"Tarifem ve Paketlerim\" and \"Taahhüt Detaylarım\".",
        default = true,
    ) {
        compatibleWith(COMPATIBILITY_VODAFONE)
        dependsOn(extensionPatch)

        execute {
            offerSwitch("hide_tariff_banners")

            // The banner comes from Vodafone's own API and, aimed at the customer, from Tealium.
            returnNull(TARIFF_BANNERS, "getItems", "hide_tariff_banners")
            returnNull(TARIFF_TARGETED_BANNER, "getTariffAndPackagesComponent", "hide_tariff_banners")
            returnNull(CONTRACT_BANNER, "getTariffAndPackagesDetailComponent", "hide_tariff_banners")

            // Without a banner the page falls back to Happy campaigns. Only this page's list is
            // emptied (the parameter before the two banners), so the Happy pages keep working.
            TariffPageStateToStringFingerprint.classDef.methods
                .single { it.name == "<init>" }
                .also { check(it.parameterTypes[9].toString() == "Ljava/util/List;") }
                .addFirstIfOn("hide_tariff_banners", "const/16 p11, 0x0")
        }
    }
