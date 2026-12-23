package app.jofslash.patches.busuu.gms

import app.jofslash.patches.busuu.shared.Constants.COMPATIBILITY_BUSUU
import app.jofslash.patches.busuu.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.busuu.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_BUSUU, PACKAGE_NAME, SIGNATURE)
