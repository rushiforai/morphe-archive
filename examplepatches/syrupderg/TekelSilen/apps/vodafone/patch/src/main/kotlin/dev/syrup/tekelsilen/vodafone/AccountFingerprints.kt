package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.method

internal const val MENU_ITEM = "com.vodafone.selfservis.core.model.squad.growth.profile.Item"

/** Fills the account menu. Two adapters log the same click listener name, but only this one reads account types. */
internal val fillAccountMenu =
    method("fillAccountMenu") {
        strings("trayAdapterItemWithTagClickListener")
        calls { owner(MENU_ITEM); name("getAccountType") }
    }
