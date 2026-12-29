package dev.materialtidal.scrobble

import com.sun.net.httpserver.HttpServer
import java.io.File
import java.net.InetSocketAddress
import java.net.URLClassLoader
import java.nio.charset.StandardCharsets
import java.nio.file.Files
import java.security.MessageDigest
import java.util.TreeMap
import java.util.concurrent.CopyOnWriteArrayList

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyScrobblerKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    testThresholdCalculation(loader)
    testQueuePersistenceAndDeduplication(loader)
    testLastFmSignatureAndLoopback(loader)
    testListenBrainzLoopback(loader)
    testConfigAndPrefsOverrides(loader)

    println("ALL SCROBBLER UNIT TESTS PASSED.")
}

private fun testThresholdCalculation(loader: ClassLoader) {
    val modelsCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleModels")
    val compute = modelsCls.getMethod("computeThresholdMs", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)

    check((compute.invoke(null, 29, 50) as Long) == -1L) { "Tracks < 30s must not scrobble" }
    check((compute.invoke(null, 30, 50) as Long) == 15_000L) { "30s @ 50% -> 15s" }
    check((compute.invoke(null, 200, 50) as Long) == 100_000L) { "200s @ 50% -> 100s" }
    check((compute.invoke(null, 200, 75) as Long) == 150_000L) { "200s @ 75% -> 150s" }
    check((compute.invoke(null, 600, 50) as Long) == 240_000L) { "600s @ 50% capped at 4 min" }
    check((compute.invoke(null, 600, 90) as Long) == 240_000L) { "600s @ 90% capped at 4 min" }
}

private fun testQueuePersistenceAndDeduplication(loader: ClassLoader) {
    val trackCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleModels\$ScrobbleTrack")
    val queuedCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleModels\$QueuedScrobble")
    val storeCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleQueueStore")

    val tmpFile = Files.createTempFile("mt_scrobble_q_", ".json").toFile()
    try {
        tmpFile.delete()
        val store = storeCls.getConstructor(File::class.java).newInstance(tmpFile)
        val tCtor = trackCls.getConstructor(
            String::class.java, String::class.java, String::class.java, String::class.java,
            String::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Long::class.javaPrimitiveType,
        )
        val qCtor = queuedCls.getConstructor(
            trackCls, Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType,
            Int::class.javaPrimitiveType, Long::class.javaPrimitiveType,
        )

        val track = tCtor.newInstance("12345", "Midnight City", "M83", "Hurry Up, We're Dreaming", "M83", 243, 1, 1700000000L)
        val shortTrack = tCtor.newInstance("99", "Skit", "Artist", "Album", "Artist", 12, 2, 1700000100L)

        val q1 = qCtor.newInstance(track, true, true, 0, 0L)
        val qDup = qCtor.newInstance(track, true, true, 0, 0L)
        val qShort = qCtor.newInstance(shortTrack, true, false, 0, 0L)

        val enqueue = storeCls.getMethod("enqueue", queuedCls)
        val size = storeCls.getMethod("size")
        check(enqueue.invoke(store, q1) as Boolean)
        check(!(enqueue.invoke(store, qDup) as Boolean)) { "Duplicate track@timestamp must be rejected" }
        check(!(enqueue.invoke(store, qShort) as Boolean)) { "Short track must be rejected" }
        check((size.invoke(store) as Int) == 1)

        // Reload from disk into fresh store
        val store2 = storeCls.getConstructor(File::class.java).newInstance(tmpFile)
        check((size.invoke(store2) as Int) == 1)
        val key = queuedCls.getMethod("dedupeKey").invoke(q1) as String
        storeCls.getMethod("markLastFmDone", Set::class.java).invoke(store2, setOf(key))
        check((size.invoke(store2) as Int) == 1) { "Still pending ListenBrainz" }
        storeCls.getMethod("markListenBrainzDone", Set::class.java).invoke(store2, setOf(key))
        check((size.invoke(store2) as Int) == 0) { "Complete item should be removed" }
    } finally {
        tmpFile.delete()
        File(tmpFile.path + ".tmp").delete()
    }
}

private fun testLastFmSignatureAndLoopback(loader: ClassLoader) {
    val lfmCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.LastFmClient")
    val trackCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleModels\$ScrobbleTrack")

    val params = TreeMap<String, String>()
    params["method"] = "track.updateNowPlaying"
    params["api_key"] = "KEY123"
    params["sk"] = "SK456"
    params["artist"] = "Daft Punk"
    params["track"] = "One More Time"
    params["format"] = "json"
    val sig = lfmCls.getMethod("computeApiSignature", Map::class.java, String::class.java)
        .invoke(null, params, "SECRET789") as String
    val expectedInput = "api_keyKEY123artistDaft Punkmethodtrack.updateNowPlayingskSK456trackOne More TimeSECRET789"
    val expectedSig = md5Hex(expectedInput)
    check(sig == expectedSig) { "api_sig mismatch: $sig vs $expectedSig" }

    val received = CopyOnWriteArrayList<String>()
    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/2.0/") { exchange ->
        val body = exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8)
        received.add(body)
        val resp = when {
            body.contains("method=auth.getMobileSession") ->
                """{"session":{"name":"nino","key":"SESSION_KEY_OK"}}"""
            body.contains("error_transient") ->
                """{"error":16,"message":"Temporarily unavailable"}"""
            else ->
                """{"scrobbles":{"@attr":{"accepted":1,"ignored":0}}}"""
        }
        val bytes = resp.toByteArray(StandardCharsets.UTF_8)
        exchange.sendResponseHeaders(if (body.contains("error_transient")) 503 else 200, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
    server.start()
    try {
        val url = "http://127.0.0.1:${server.address.port}/2.0/"
        val authRes = lfmCls.getMethod(
            "getMobileSession", String::class.java, String::class.java, String::class.java, String::class.java, String::class.java,
        ).invoke(null, url, "KEY123", "SECRET789", "nino", "pw")
        check(authRes.javaClass.getField("ok").getBoolean(authRes))
        check(authRes.javaClass.getField("sessionKey").get(authRes) == "SESSION_KEY_OK")

        val tCtor = trackCls.getConstructor(
            String::class.java, String::class.java, String::class.java, String::class.java,
            String::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Long::class.javaPrimitiveType,
        )
        val track = tCtor.newInstance("1", "One More Time", "Daft Punk", "Discovery", "Daft Punk", 320, 1, 1700001000L)
        val npRes = lfmCls.getMethod(
            "updateNowPlaying", String::class.java, String::class.java, String::class.java, String::class.java, trackCls,
        ).invoke(null, url, "KEY123", "SECRET789", "SESSION_KEY_OK", track)
        check(npRes.javaClass.getField("ok").getBoolean(npRes))

        val batchRes = lfmCls.getMethod(
            "scrobbleBatch", String::class.java, String::class.java, String::class.java, String::class.java, List::class.java,
        ).invoke(null, url, "KEY123", "SECRET789", "SESSION_KEY_OK", listOf(track))
        check(batchRes.javaClass.getField("ok").getBoolean(batchRes))
        check(received.size == 3)
    } finally {
        server.stop(0)
    }
}

private fun testListenBrainzLoopback(loader: ClassLoader) {
    val lbCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ListenBrainzClient")
    val trackCls = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleModels\$ScrobbleTrack")

    val payloads = CopyOnWriteArrayList<String>()
    val authHeaders = CopyOnWriteArrayList<String>()
    val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
    server.createContext("/1/validate-token") { exchange ->
        authHeaders.add(exchange.requestHeaders.getFirst("Authorization") ?: "")
        val bytes = """{"valid":true,"user_name":"lb_nino"}""".toByteArray(StandardCharsets.UTF_8)
        exchange.sendResponseHeaders(200, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
    server.createContext("/1/submit-listens") { exchange ->
        authHeaders.add(exchange.requestHeaders.getFirst("Authorization") ?: "")
        payloads.add(exchange.requestBody.readBytes().toString(StandardCharsets.UTF_8))
        val bytes = """{"status":"ok"}""".toByteArray(StandardCharsets.UTF_8)
        exchange.sendResponseHeaders(200, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
    server.start()
    try {
        val baseUrl = "http://127.0.0.1:${server.address.port}"
        val valRes = lbCls.getMethod("validateToken", String::class.java, String::class.java)
            .invoke(null, baseUrl, "MY_TOKEN")
        check(valRes.javaClass.getField("valid").getBoolean(valRes))
        check(valRes.javaClass.getField("userName").get(valRes) == "lb_nino")

        val tCtor = trackCls.getConstructor(
            String::class.java, String::class.java, String::class.java, String::class.java,
            String::class.java, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Long::class.javaPrimitiveType,
        )
        val t1 = tCtor.newInstance("1", "Track A", "Artist A", "Album A", "Artist A", 210, 1, 1700002000L)
        val t2 = tCtor.newInstance("2", "Track B", "Artist B", "Album B", "Artist B", 180, 2, 1700002210L)

        val np = lbCls.getMethod("submitPlayingNow", String::class.java, String::class.java, trackCls)
            .invoke(null, baseUrl, "MY_TOKEN", t1)
        check(np.javaClass.getField("ok").getBoolean(np))

        val single = lbCls.getMethod("submitBatch", String::class.java, String::class.java, List::class.java)
            .invoke(null, baseUrl, "MY_TOKEN", listOf(t1))
        check(single.javaClass.getField("ok").getBoolean(single))

        val multi = lbCls.getMethod("submitBatch", String::class.java, String::class.java, List::class.java)
            .invoke(null, baseUrl, "MY_TOKEN", listOf(t1, t2))
        check(multi.javaClass.getField("ok").getBoolean(multi))

        check(payloads[0].contains("\"playing_now\""))
        check(payloads[1].contains("\"single\""))
        check(payloads[2].contains("\"import\""))
        check(authHeaders.all { it == "Token MY_TOKEN" })
    } finally {
        server.stop(0)
    }
}

private fun testConfigAndPrefsOverrides(loader: ClassLoader) {
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")
    val scrobbleCfg = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobbleConfig")
    val scrobblePrefs = loader.loadClass("dev.materialtidal.extension.tidal.scrobble.ScrobblePrefs")

    prefsCls.getMethod("resetAll").invoke(null)
    scrobblePrefs.getMethod("resetInMemoryForTest").invoke(null)

    val setInt = prefsCls.getMethod("setInt", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val setStr = prefsCls.getMethod("setString", Int::class.javaPrimitiveType, String::class.java)

    val optThreshold = prefsCls.getField("OPT_SCROBBLE_THRESHOLD_PERCENT").getInt(null)
    val optLbUrl = prefsCls.getField("OPT_SCROBBLE_LISTENBRAINZ_URL").getInt(null)
    setInt.invoke(null, optThreshold, 75)
    setStr.invoke(null, optLbUrl, "https://lb.example.org///")

    check((scrobbleCfg.getMethod("getThresholdPercent").invoke(null) as Int) == 75)
    check((scrobbleCfg.getMethod("getListenBrainzUrl").invoke(null) as String) == "https://lb.example.org")

    scrobblePrefs.getMethod("saveLastFmSession", String::class.java, String::class.java, String::class.java, String::class.java)
        .invoke(null, "k", "s", "sk", "alice")
    check(scrobblePrefs.getMethod("isLastFmSignedIn").invoke(null) as Boolean)
    scrobblePrefs.getMethod("clearLastFmSession").invoke(null)
    check(!(scrobblePrefs.getMethod("isLastFmSignedIn").invoke(null) as Boolean))

    prefsCls.getMethod("resetAll").invoke(null)
    scrobblePrefs.getMethod("resetInMemoryForTest").invoke(null)
}

private fun md5Hex(input: String): String {
    val digest = MessageDigest.getInstance("MD5").digest(input.toByteArray(StandardCharsets.UTF_8))
    return digest.joinToString("") { "%02x".format(it) }
}
