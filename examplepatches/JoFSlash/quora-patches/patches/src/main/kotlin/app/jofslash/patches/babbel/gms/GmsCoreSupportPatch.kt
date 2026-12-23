package app.jofslash.patches.babbel.gms

import app.jofslash.patches.babbel.shared.Constants.COMPATIBILITY_BABBEL
import app.jofslash.patches.babbel.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.babbel.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_BABBEL, PACKAGE_NAME, SIGNATURE)
