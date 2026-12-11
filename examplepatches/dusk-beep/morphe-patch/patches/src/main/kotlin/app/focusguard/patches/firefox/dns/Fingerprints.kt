package app.focusguard.patches.firefox.dns

import app.morphe.patcher.Fingerprint

internal const val GECKO_RUNTIME = "Lorg/mozilla/geckoview/GeckoRuntime;"

internal const val GECKO_RUNTIME_SETTINGS = "Lorg/mozilla/geckoview/GeckoRuntimeSettings;"

/** The DoH protection level enum of mozilla-components shown by the Firefox settings screen. */
internal const val DOH_SETTINGS_MODE = "Lmozilla/components/concept/engine/Engine\$DohSettingsMode;"

/**
 * `GeckoRuntimeSettings.setTrustedRecursiveResolverMode(mode)`.
 *
 * These are public GeckoView APIs, so the parameters are pinned to their documented types: if a
 * future GeckoView changes them, the fingerprint fails to match and the patch aborts with an error
 * instead of patching a method it does not understand.
 */
internal object SetTrrModeFingerprint :
    Fingerprint(
        definingClass = GECKO_RUNTIME_SETTINGS,
        name = "setTrustedRecursiveResolverMode",
        parameters = listOf("I"),
    )

/** `GeckoRuntimeSettings.setTrustedRecursiveResolverUri(uri)`. See [SetTrrModeFingerprint]. */
internal object SetTrrUriFingerprint :
    Fingerprint(
        definingClass = GECKO_RUNTIME_SETTINGS,
        name = "setTrustedRecursiveResolverUri",
        parameters = listOf("Ljava/lang/String;"),
    )

/**
 * `GeckoRuntimeSettings.setTrustedRecursiveResolverExcludedDomains(domains)`. See
 * [SetTrrModeFingerprint].
 */
internal object SetTrrExcludedDomainsFingerprint :
    Fingerprint(
        definingClass = GECKO_RUNTIME_SETTINGS,
        name = "setTrustedRecursiveResolverExcludedDomains",
        parameters = listOf("Ljava/util/List;"),
    )

/**
 * `GeckoRuntime.create(context, settings)`.
 *
 * `isStatic` is declared instead of exact access flags, because visibility and final flags are not
 * stable between app builds, while the method being static is part of the API contract.
 */
internal object RuntimeCreateFingerprint :
    Fingerprint(
        definingClass = GECKO_RUNTIME,
        name = "create",
        isStatic = true,
        returnType = GECKO_RUNTIME,
        parameters =
            listOf(
                "Landroid/content/Context;",
                GECKO_RUNTIME_SETTINGS,
            ),
    )

/**
 * The Fenix settings getter that reports the DoH protection level to the settings screen.
 *
 * The defining class is deliberately not declared: R8 relocates Fenix's own Settings class between
 * builds (it was `org.mozilla.fenix.utils.Settings` in Firefox 160.0), while the method name and
 * return type have been stable. The patch requires exactly one match and skips this part with a
 * warning when Firefox renames the method, because it only affects what the settings screen
 * displays, not the enforced DNS behavior.
 */
internal object GetDohSettingsModeFingerprint :
    Fingerprint(
        name = "getDohSettingsMode",
        returnType = DOH_SETTINGS_MODE,
        parameters = emptyList(),
    )
