package app.jofslash.patches.pikpak.gms

import app.jofslash.patches.pikpak.shared.Constants.COMPATIBILITY_PIKPAK
import app.jofslash.patches.pikpak.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.pikpak.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_PIKPAK, PACKAGE_NAME, SIGNATURE)
