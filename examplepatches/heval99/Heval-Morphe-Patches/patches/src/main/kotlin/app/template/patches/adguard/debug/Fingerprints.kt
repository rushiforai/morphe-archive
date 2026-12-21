package app.template.patches.adguard.debug

import app.morphe.patcher.Fingerprint

/*
 * AdGuard's filter library (com.adguard.flm) is not obfuscated: its classes and methods keep their
 * names in every build, the phone and TV builds of 4.16.2 included.
 */

internal const val FLM_LOGGER = "Lcom/adguard/flm/logging/FlmLogger;"
internal const val FLM_ADAPTER_IMPL = "Lcom/adguard/flm/FlmAdapterImpl;"
internal const val UPDATE_RESULT = "Lcom/adguard/flm/protobuf/UpdateResult;"

/** FlmLogger.error(message, throwable): every library error ends here and goes to a callback the app never sets. */
internal val FlmLoggerErrorFingerprint = Fingerprint(
    definingClass = FLM_LOGGER,
    name = "error\$flm_release",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;", "Ljava/lang/Throwable;"),
)

/** FlmLogger.warn(message): non-fatal library problems, such as a filter that could not be downloaded or parsed. */
internal val FlmLoggerWarnFingerprint = Fingerprint(
    definingClass = FLM_LOGGER,
    name = "warn\$flm_release",
    returnType = "V",
    parameters = listOf("Ljava/lang/String;"),
)

/** The three filter update calls; each returns the library's UpdateResult with its per-filter errors. */
internal val UpdateFiltersFingerprint = Fingerprint(
    definingClass = FLM_ADAPTER_IMPL,
    name = "updateFilters",
    returnType = UPDATE_RESULT,
)

internal val UpdateFiltersByIdsFingerprint = Fingerprint(
    definingClass = FLM_ADAPTER_IMPL,
    name = "updateFiltersByIds",
    returnType = UPDATE_RESULT,
)

internal val ForceUpdateFiltersByIdsFingerprint = Fingerprint(
    definingClass = FLM_ADAPTER_IMPL,
    name = "forceUpdateFiltersByIds",
    returnType = UPDATE_RESULT,
)
