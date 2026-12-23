package app.jofslash.patches.photoroom.gms

import app.jofslash.patches.photoroom.shared.Constants.COMPATIBILITY_PHOTOROOM
import app.jofslash.patches.photoroom.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.photoroom.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_PHOTOROOM, PACKAGE_NAME, SIGNATURE)
