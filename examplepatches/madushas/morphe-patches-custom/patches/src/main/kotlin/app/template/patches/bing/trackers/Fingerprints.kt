package app.template.patches.bing.trackers

import app.morphe.patcher.Fingerprint

// Verified against Bing / Copilot 34.3.441014006 (441014006),
// 34.7.441217022 (441217022) and 34.7.441218006 (441218006).
internal val microsoftTelemetrySink = Fingerprint(
    definingClass = "Lcom/microsoft/applications/telemetry/core/Logger;",
    name = "sendRecord",
    returnType = "V",
    parameters = listOf(
        "Lcom/microsoft/applications/telemetry/datamodels/Record;",
        "Lcom/microsoft/applications/telemetry/EventPriority;",
    ),
)

internal val adjustInitialization = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "initSdk",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustConfig;"),
)

internal val adjustEventSink = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackEvent",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustEvent;"),
)

internal val adjustThirdPartySharingSink = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackThirdPartySharing",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustThirdPartySharing;"),
)

internal val adjustAdRevenueSink = Fingerprint(
    definingClass = "Lcom/adjust/sdk/Adjust;",
    name = "trackAdRevenue",
    returnType = "V",
    parameters = listOf("Lcom/adjust/sdk/AdjustAdRevenue;"),
)
