package app.jofslash.patches.tradingview.gms

import app.jofslash.patches.tradingview.shared.Constants.COMPATIBILITY_TRADINGVIEW
import app.jofslash.patches.tradingview.shared.Constants.PACKAGE_NAME
import app.jofslash.patches.tradingview.shared.Constants.SIGNATURE
import app.jofslash.patches.shared.microGSupportPatch

@Suppress("unused")
val gmsCoreSupportPatch = microGSupportPatch(COMPATIBILITY_TRADINGVIEW, PACKAGE_NAME, SIGNATURE)
