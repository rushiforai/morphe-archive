package app.archivetune.patches.brand

import app.morphe.patcher.Fingerprint

/**
 * core's YouTube.booleanValue(JsonObject, String): Boolean? , the helper behind
 * `renderer.booleanValue("hasChannel") ?: true` in parseAccountChannel() and accountDataSyncId().
 * `public static` in 16.1.0 (FOSS and GMS). Both "hasChannel" checks sit inside R8-merged lambdas whose class
 * names change between builds, so the hook targets this shared helper instead of the call sites.
 */
internal object JsonBooleanValueFingerprint : Fingerprint(
    definingClass = "Lmoe/rukamori/archivetune/innertube/YouTube;",
    name = "booleanValue",
    parameters = listOf("Lkotlinx/serialization/json/JsonObject;", "Ljava/lang/String;"),
    returnType = "Ljava/lang/Boolean;",
)
