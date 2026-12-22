package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.*
import app.reseam.patch.dex.Opcode

internal const val RECYCLER_VIEW = "androidx.recyclerview.widget.RecyclerView"

/** Constructor of the view binding of the home screen, the only class that holds both the bill and the tiles. */
internal val homeBinding =
    method("homeBinding") {
        name("<init>")
        hasParam(POSTPAID_BILL)
        hasParam(SUPER_APP_CATEGORIES)
    }

internal val homeBindingClass = classTarget("homeBindingClass") { homeBinding.method.classDef }

/** The state of the "Tarifem ve Paketlerim" page. */
private val tariffPageToString = method("tariffPageToString") { stringsStartingWith("TariffMainUIState(tariff=") }

internal val tariffPageState = classTarget("tariffPageState") { tariffPageToString.method.classDef }

/** The Happy campaigns that the page shows when there is no tariff banner, as its toString labels them. */
internal val loyaltyCampaigns =
    fieldTarget("loyaltyCampaigns") {
        tariffPageToString.point { string(", loyaltyCampaign=") }.next { opcode(Opcode.IGET_OBJECT) }.field().ref
    }
