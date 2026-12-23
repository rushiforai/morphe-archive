package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.classTarget
import app.reseam.patch.method

/** Opens the TOBi assistant from the home screen. Only used to find the class of the home screen. */
private val openAssistant =
    method("openAssistant") {
        strings("_hide_new_")
        hasParam(NOTIFY_COUNT)
    }

/** The home screen of postpaid lines. */
internal val homeScreen = classTarget("homeScreen") { openAssistant.method.classDef }

/** Creates the bill of the home screen, in a row with two small cards. */
internal val createBill = methodOf(POSTPAID_BILL, "<init>")
