package dev.syrup.tekelsilen.vodafone

import app.reseam.patch.method

/** The name of the section that an entry of the account menu belongs to. Only the menu itself reads it. */
internal val menuSectionName =
    methodOf("com.vodafone.selfservis.core.model.squad.growth.profile.Item", "getAccountType")

/** The titles of the settings, permissions and security sections, by their resource names. */
internal val sectionTitles =
    listOf("mva_account_settings_title", "mva_account_permissions_title_2", "mva_account_security_title")

/** Looks up a text of the app by its resource name. The server can replace these texts. */
internal val appText = method("appText") { strings("Formatting error") }
