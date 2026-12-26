package app.template.patches.ncellapp.webview

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.shared.Constants.COMPATIBILITY_NCELL_APP

@Suppress("unused")
val disableWebViewDebuggingPatch = patch(
    name = "Disable Ncell WebView debugging",
    description = "Prevents React Native WebView from enabling WebContents debugging.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_NCELL_APP)

    execute {
        SetWebContentsDebuggingEnabledFingerprint.method.returnEarly()
    }
}
