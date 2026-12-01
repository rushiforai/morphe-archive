package app.focusguard.patches.firefox

import app.morphe.patcher.Fingerprint

/** The Gecko engine implementation class that owns the WebExtension management methods. */
internal const val GECKO_ENGINE = "Lmozilla/components/browser/engine/gecko/GeckoEngine;"

/** The WebExtension class of mozilla-components. Its `id` field identifies an extension. */
internal const val WEB_EXTENSION = "Lmozilla/components/concept/engine/webextension/WebExtension;"

/**
 * `GeckoEngine.disableWebExtension(ext, source, onSuccess, onError)`.
 *
 * The parameters are deliberately not declared, so that the fingerprint keeps matching when
 * mozilla-components evolves the signature. Everything the injected guard needs (the extension
 * parameter, the error callback, register numbers) is derived from the matched method and
 * verified by the patch before anything is modified.
 */
internal object DisableWebExtensionFingerprint : Fingerprint(
    definingClass = GECKO_ENGINE,
    name = "disableWebExtension",
    returnType = "V",
)

/** `GeckoEngine.uninstallWebExtension(ext, onSuccess, onError)`. See [DisableWebExtensionFingerprint]. */
internal object UninstallWebExtensionFingerprint : Fingerprint(
    definingClass = GECKO_ENGINE,
    name = "uninstallWebExtension",
    returnType = "V",
)

/** `GeckoEngine.setAllowedInPrivateBrowsing(ext, allowed, onSuccess, onError)`. See [DisableWebExtensionFingerprint]. */
internal object SetAllowedInPrivateBrowsingFingerprint : Fingerprint(
    definingClass = GECKO_ENGINE,
    name = "setAllowedInPrivateBrowsing",
    returnType = "V",
)
