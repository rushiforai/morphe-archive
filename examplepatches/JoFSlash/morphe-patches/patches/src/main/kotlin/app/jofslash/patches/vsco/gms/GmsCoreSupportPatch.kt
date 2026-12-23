package app.jofslash.patches.vsco.gms

import app.jofslash.patches.vsco.shared.Constants.COMPATIBILITY_VSCO
import app.jofslash.patches.vsco.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.vsco.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_VSCO, PACKAGE_NAME, SIGNATURE)
