package app.docscanner.patches.universal

import app.jigar.patches.universal.appGmsCoreSupportPatch
import app.docscanner.patches.shared.Constants.COMPATIBILITY_DOCSCANNER

@Suppress("unused")
val gmsCoreSupportPatch = appGmsCoreSupportPatch(
    name = "GmsCore support (Doc Scanner)",
    description = "Google sign-in, Drive and notifications work through MicroG-RE instead of Google Play " +
        "services. MicroG-RE must be installed and signed in.",
    compatibility = COMPATIBILITY_DOCSCANNER,
)
