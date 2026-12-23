package app.jofslash.patches.lingq.gms

import app.jofslash.patches.lingq.shared.Constants.COMPATIBILITY_LINGQ
import app.jofslash.patches.lingq.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.lingq.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_LINGQ, PACKAGE_NAME, SIGNATURE)
