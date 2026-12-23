package app.jofslash.patches.app9gag.gms

import app.jofslash.patches.app9gag.shared.Constants.COMPATIBILITY_NINE_GAG
import app.jofslash.patches.app9gag.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.app9gag.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_NINE_GAG, PACKAGE_NAME, SIGNATURE)
