package app.jofslash.patches.udemy.gms

import app.jofslash.patches.udemy.shared.Constants.COMPATIBILITY_UDEMY
import app.jofslash.patches.udemy.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.udemy.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_UDEMY, PACKAGE_NAME, SIGNATURE)
