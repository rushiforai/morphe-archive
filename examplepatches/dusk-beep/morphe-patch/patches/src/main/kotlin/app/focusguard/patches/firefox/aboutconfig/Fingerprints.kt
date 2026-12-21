package app.focusguard.patches.firefox.aboutconfig

import app.morphe.patcher.Fingerprint

internal const val GECKO_RUNTIME_SETTINGS_BUILDER = "Lorg/mozilla/geckoview/GeckoRuntimeSettings\$Builder;"

/**
 * `GeckoRuntimeSettings.Builder.aboutConfigEnabled(enabled)`.
 *
 * This is a public GeckoView API, so its signature is pinned to the documented types: if a future
 * GeckoView changes them, the fingerprint fails to match and the patch aborts with an error
 * instead of patching a method it does not understand. Like every GeckoView API it is kept
 * readable by the GeckoView consumer rules in every Firefox build, obfuscated or not, so the
 * fingerprint anchors the patch across Firefox versions the same way the DNS filter patch
 * anchors on the TRR setters.
 */
internal object AboutConfigEnabledFingerprint :
    Fingerprint(
        definingClass = GECKO_RUNTIME_SETTINGS_BUILDER,
        name = "aboutConfigEnabled",
        parameters = listOf("Z"),
    )
