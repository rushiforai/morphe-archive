package app.jofslash.patches.indeed.gms

import app.jofslash.patches.indeed.shared.Constants.COMPATIBILITY_INDEED
import app.jofslash.patches.indeed.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.indeed.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_INDEED, PACKAGE_NAME, SIGNATURE)
