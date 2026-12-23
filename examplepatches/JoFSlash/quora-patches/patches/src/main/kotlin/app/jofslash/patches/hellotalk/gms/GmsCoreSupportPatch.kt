package app.jofslash.patches.hellotalk.gms

import app.jofslash.patches.hellotalk.shared.Constants.COMPATIBILITY_HELLOTALK
import app.jofslash.patches.hellotalk.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.hellotalk.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_HELLOTALK, PACKAGE_NAME, SIGNATURE)
