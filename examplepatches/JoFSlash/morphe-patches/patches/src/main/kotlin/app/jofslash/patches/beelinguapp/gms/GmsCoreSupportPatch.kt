package app.jofslash.patches.beelinguapp.gms

import app.jofslash.patches.beelinguapp.shared.Constants.COMPATIBILITY_BEELINGUAPP
import app.jofslash.patches.beelinguapp.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.beelinguapp.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_BEELINGUAPP, PACKAGE_NAME, SIGNATURE)
