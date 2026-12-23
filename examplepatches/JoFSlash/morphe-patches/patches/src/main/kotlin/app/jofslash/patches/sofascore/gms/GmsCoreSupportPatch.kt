package app.jofslash.patches.sofascore.gms

import app.jofslash.patches.sofascore.shared.Constants.COMPATIBILITY_SOFASCORE
import app.jofslash.patches.sofascore.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.sofascore.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_SOFASCORE, PACKAGE_NAME, SIGNATURE)
