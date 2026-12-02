package app.glassworks.patches.tidal.branding

import app.morphe.patcher.Fingerprint

/** Marks the app name and icon feature as present for the settings page. */
internal object AppBrandingFeatureFingerprint : Fingerprint(
    definingClass = "Lapp/glassworks/extension/tidal/settings/Features;",
    name = "appBranding",
    returnType = "Z",
    parameters = listOf(),
)
