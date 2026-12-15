package app.brokenn.patches.zee5.shared

import app.morphe.patcher.Fingerprint

private const val CONTINUATION = "Lkotlin/coroutines/Continuation;"
// Remote-config key matcher — matches by server-side string, not class name.
// Type guard prevents ClassCastException when a flag returns a non-Boolean config object.
internal fun flagFingerprint(key: String) = Fingerprint(
    name = "execute",
    parameters = listOf(CONTINUATION),
    returnType = "Ljava/lang/Object;",
    strings = listOf(key),
    custom = { _, classDef -> classDef.annotations.toString().contains("Ljava/lang/Boolean;") },
)
