package app.template.patches.hamrobazar.remoteconfig

import app.morphe.patcher.Fingerprint

/*
 * ConfigFetchHttpClient.fetch(...) performs the Remote Config network fetch.
 * Throwing IOException makes the fetch fail so callers fall back to cached/default values.
 */
object ConfigFetchHttpClientFetchFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/remoteconfig/internal/ConfigFetchHttpClient;",
    name = "fetch",
    parameters = listOf(
        "Ljava/net/HttpURLConnection;",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Ljava/lang/String;",
        "Ljava/util/Map;",
        "Ljava/lang/Long;",
        "Ljava/util/Date;",
        "Ljava/util/Map;",
    ),
)
