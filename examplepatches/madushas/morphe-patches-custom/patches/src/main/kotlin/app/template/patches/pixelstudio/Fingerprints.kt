package app.template.patches.pixelstudio

import app.morphe.patcher.Fingerprint

// Verified against Pixel Studio 2.3.001.1014772875.01 (192741).
internal val pixelExperienceGate = Fingerprint(
    definingClass = "Lhfp;",
    name = "c",
    returnType = "Z",
    parameters = emptyList(),
)

internal val clearcutUpload = Fingerprint(
    definingClass = "Lcom/google/android/libraries/performance/primes/transmitter/clearcut/ClearcutMetricSnapshotTransmitter;",
    name = "a",
    returnType = "Lqnn;",
    parameters = listOf("Landroid/content/Context;", "Lndi;"),
)

internal val completedFutureFactory = Fingerprint(
    definingClass = "Lkig;",
    name = "bP",
    returnType = "Lqnn;",
    parameters = listOf("Ljava/lang/Iterable;"),
)

/** Apps Framework ClientLoggingBackend: direct Clearcut logging path separate from Primes. */
internal val directClearcutLog = Fingerprint(
    definingClass = "Lqtm;",
    name = "b",
    returnType = "V",
    parameters = listOf("Lqas;"),
)
