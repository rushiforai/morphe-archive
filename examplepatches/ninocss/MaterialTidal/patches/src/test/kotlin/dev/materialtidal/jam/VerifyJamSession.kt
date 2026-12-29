package dev.materialtidal.jam

import java.io.File
import java.lang.reflect.Proxy
import java.net.URLClassLoader
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference
import kotlin.concurrent.thread

fun main(args: Array<String>) {
    require(args.isNotEmpty()) { "Usage: VerifyJamSessionKt <extensionsTidalClassesDir>" }
    val classesDir = File(args[0])
    require(classesDir.isDirectory) { "Missing compiled extension classes dir: $classesDir" }

    val loader = URLClassLoader(arrayOf(classesDir.toURI().toURL()), object {}.javaClass.classLoader)

    testJamJson(loader)
    testQrCodeGenerator(loader)
    testQrLayoutDecomposition(loader)
    testM3QrShapes(loader)
    testUserProfileParser(loader)
    testLanDiscoveryCodec(loader)
    testJoinLinkParsing(loader)
    testConfigAndPrefsOverrides(loader)
    testHttpServerAndSseLoopback(loader)

    println("ALL JAM SESSION UNIT TESTS PASSED.")
}

@Suppress("UNCHECKED_CAST")
private fun testJamJson(loader: ClassLoader) {
    val jsonCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamJson")
    val stringify = jsonCls.getMethod("stringify", Any::class.java)
    val parseObj = jsonCls.getMethod("parseObject", String::class.java)
    val parse = jsonCls.getMethod("parse", String::class.java)

    val original = linkedMapOf<String, Any?>(
        "title" to "Björk — \"Live\" \n\t\\24-bit",
        "id" to 123456789L,
        "explicit" to true,
        "rating" to 4.5,
        "missing" to null,
        "tags" to listOf("LOSSLESS", "HIRES_LOSSLESS"),
        "nested" to linkedMapOf("ok" to true, "count" to 3L),
    )

    val encoded = stringify.invoke(null, original) as String
    val decoded = parseObj.invoke(null, encoded) as Map<String, Any?>
    check(decoded["title"] == original["title"]) { "Unicode/escape mismatch: ${decoded["title"]}" }
    check((decoded["id"] as Number).toLong() == 123456789L) { "Long mismatch: ${decoded["id"]}" }
    check(decoded["explicit"] == true) { "Bool mismatch" }
    check((decoded["rating"] as Number).toDouble() == 4.5) { "Double mismatch" }
    check(decoded["missing"] == null) { "Null mismatch" }
    check((decoded["tags"] as List<*>) == listOf("LOSSLESS", "HIRES_LOSSLESS")) { "Array mismatch" }
    check(((decoded["nested"] as Map<*, *>)["ok"]) == true) { "Nested mismatch" }

    var threw = false
    try {
        parse.invoke(null, "{bad json")
    } catch (e: java.lang.reflect.InvocationTargetException) {
        threw = e.targetException is IllegalArgumentException
    }
    check(threw) { "Expected IllegalArgumentException on malformed JSON" }
    println("PASS: JamJson round-trip & validation")
}

private fun testQrCodeGenerator(loader: ClassLoader) {
    val qrCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator")
    val encode = qrCls.getMethod("encode", String::class.java)

    val urls = listOf(
        "http://192.168.1.42:8765/?t=AbCdEfGh12345678",
        "http://192.168.178.105:8765/?t=VeryLongToken_0123456789_ABCDEFGHIJKLMNOPQRSTUVWXYZ_0123456789",
    )
    for (url in urls) {
        val matrix = encode.invoke(null, url) as Array<BooleanArray>
        val n = matrix.size
        check(n >= 21 && (n - 17) % 4 == 0) { "Invalid QR size $n for $url" }
        check(matrix.all { it.size == n }) { "QR matrix is not square" }

        // Check top-left, top-right, bottom-left 7x7 finder outer borders & center
        for (origin in listOf(0 to 0, (n - 7) to 0, 0 to (n - 7))) {
            val (ox, oy) = origin
            for (i in 0 until 7) {
                check(matrix[oy][ox + i]) { "Finder top border failed at $origin" }
                check(matrix[oy + 6][ox + i]) { "Finder bottom border failed at $origin" }
                check(matrix[oy + i][ox]) { "Finder left border failed at $origin" }
                check(matrix[oy + i][ox + 6]) { "Finder right border failed at $origin" }
            }
            check(matrix[oy + 3][ox + 3]) { "Finder center dot failed at $origin" }
        }
        // Dark module at (8, n - 8)
        check(matrix[n - 8][8]) { "Mandatory QR dark module missing for $url" }

        // Reasonable dark/light balance
        val dark = matrix.sumOf { row -> row.count { it } }
        val ratio = dark.toDouble() / (n * n).toDouble()
        check(ratio in 0.25..0.75) { "Suspicious QR module ratio $ratio for $url" }

        // Deterministic output
        val second = encode.invoke(null, url) as Array<BooleanArray>
        check(matrix.indices.all { y -> matrix[y].contentEquals(second[y]) }) { "QR output not deterministic" }
    }
    println("PASS: JamQrCodeGenerator matrix structure & determinism")
}

private fun testQrLayoutDecomposition(loader: ClassLoader) {
    val qrGenCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator")
    val encode = qrGenCls.getMethod("encode", String::class.java)
    val decompose = qrGenCls.getMethod("decomposeDataPrimitives", Array<BooleanArray>::class.java)
    val isInFinder = qrGenCls.getMethod("isInFinderArea", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val layoutCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator\$QrLayout")
    val primCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator\$QrPrimitive")

    val urls = listOf(
        "http://192.168.1.42:8765/?t=AbCdEfGh12345678",
        "http://10.0.0.12:8765/?t=LongToken_0123456789_ABCDEFGHIJKLMNOPQRSTUVWXYZ",
    )
    for (url in urls) {
        val matrix = encode.invoke(null, url) as Array<BooleanArray>
        val n = matrix.size
        val layout = decompose.invoke(null, matrix)!!
        check(layoutCls.getField("size").getInt(layout) == n) { "QrLayout size mismatch" }
        val prims = layoutCls.getField("primitives").get(layout) as List<*>
        val covered = Array(n) { IntArray(n) }
        var hasBlock = false
        var hasPill = false
        for (p in prims) {
            val px = primCls.getField("x").getInt(p)
            val py = primCls.getField("y").getInt(p)
            val pw = primCls.getField("w").getInt(p)
            val ph = primCls.getField("h").getInt(p)
            if (pw == 2 && ph == 2) hasBlock = true
            if ((pw >= 2 && ph == 1) || (ph >= 2 && pw == 1)) hasPill = true
            for (dy in 0 until ph) {
                for (dx in 0 until pw) {
                    val cx = px + dx
                    val cy = py + dy
                    check(cx in 0 until n && cy in 0 until n) { "Primitive out of bounds ($cx,$cy)" }
                    check(!(isInFinder.invoke(null, cx, cy, n) as Boolean)) { "Primitive overlaps finder ($cx,$cy)" }
                    check(matrix[cy][cx]) { "Primitive covers light module ($cx,$cy)" }
                    covered[cy][cx]++
                    check(covered[cy][cx] == 1) { "Overlapping primitives at ($cx,$cy)" }
                }
            }
        }
        for (y in 0 until n) {
            for (x in 0 until n) {
                val inF = isInFinder.invoke(null, x, y, n) as Boolean
                if (!inF && matrix[y][x]) {
                    check(covered[y][x] == 1) { "Uncovered dark module at ($x,$y) for $url" }
                }
            }
        }
        check(hasBlock && hasPill) { "Expected both 2x2 blocks and capsule pills for $url" }
    }
    println("PASS: ExpressiveQrCodeView.decomposeDataPrimitives 100% coverage & zero overlap")
}

private fun testM3QrShapes(loader: ClassLoader) {
    val qrCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamQrCodeGenerator")
    val radiusFn = qrCls.getMethod("m3ShapeRadiusNorm", Int::class.javaPrimitiveType, Double::class.javaPrimitiveType)
    val scaleFn = qrCls.getMethod("computeSafeMatrixScale", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
    val count = qrCls.getField("SHAPE_M3_COUNT").getInt(null)
    check(count == 4) { "Expected 4 curated M3 QR shapes, got $count" }

    val anglesDeg = listOf(0.0, 45.0, 90.0, 135.0, 180.0, 225.0, 270.0, 315.0)
    for (shape in 0 until count) {
        for (deg in anglesDeg) {
            val r = radiusFn.invoke(null, shape, Math.toRadians(deg)) as Float
            check(r in 0.78f..1.0001f) { "Shape $shape radius out of bounds at $deg deg: $r" }
        }
        // Verify corner & edge quiet-zone clearance for Versions 3, 5, 7 (29, 37, 45 modules)
        for (n in listOf(29, 37, 45)) {
            val s = scaleFn.invoke(null, shape, n) as Float
            check(s in 0.48f..0.62f) { "Shape $shape scale out of bounds for n=$n: $s" }
            val cornerMatDist = (Math.sqrt(2.0) * 0.5 * s).toFloat()
            val cornerBlobR = (radiusFn.invoke(null, shape, Math.PI * 0.25) as Float) * 0.474f
            check(cornerMatDist < cornerBlobR) {
                "QR corner exceeds M3 shape boundary for shape=$shape n=$n ($cornerMatDist >= $cornerBlobR)"
            }
            val quietRad = (cornerBlobR - cornerMatDist) / (s / n)
            check(quietRad >= 2.0f) {
                "Insufficient corner quiet zone for shape=$shape n=$n: $quietRad modules"
            }
        }
    }
    println("PASS: JamQrCodeGenerator M3 shape geometry & quiet-zone clearance")
}

private fun testUserProfileParser(loader: ClassLoader) {
    val apiCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamTidalApiClient")
    val parseProfile = apiCls.getMethod("parseUserProfileJson", Map::class.java, Map::class.java, Int::class.javaPrimitiveType)
    val profCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamTidalApiClient\$TidalUserProfile")

    // 1. v2 profiles/me complete
    val v2 = mapOf("name" to "Nino", "picture" to mapOf("url" to "https://img.tidal.com/avatar.jpg"))
    val p1 = parseProfile.invoke(null, v2, null, 42)!!
    check(profCls.getField("displayName").get(p1) == "Nino")
    check(profCls.getField("avatarUrl").get(p1) == "https://img.tidal.com/avatar.jpg")

    // 2. v1 users/{id} fallback with firstName/lastName and UUID picture
    val v1 = mapOf("firstName" to "Alex", "lastName" to "Smith", "picture" to "aa11bb22-cc33-dd44-ee55-ff6677889900")
    val p2 = parseProfile.invoke(null, null, v1, 99)!!
    check(profCls.getField("displayName").get(p2) == "Alex Smith")
    check(profCls.getField("avatarUrl").get(p2) == "https://resources.tidal.com/images/aa11bb22/cc33/dd44/ee55/ff6677889900/160x160.jpg")

    // 3. v1 nickname wins over firstName/lastName
    val v1Nick = mapOf("nickname" to "DJ Nino", "firstName" to "Nino", "lastName" to "X")
    val p3 = parseProfile.invoke(null, null, v1Nick, 7)!!
    check(profCls.getField("displayName").get(p3) == "DJ Nino")

    // 4. v1 username email strip fallback
    val v1Email = mapOf("username" to "musiclover@example.com")
    val p4 = parseProfile.invoke(null, null, v1Email, 8)!!
    check(profCls.getField("displayName").get(p4) == "musiclover")

    // 5. Empty returns null
    check(parseProfile.invoke(null, null, null, 0) == null)
    check(parseProfile.invoke(null, emptyMap<String, Any>(), emptyMap<String, Any>(), 1) == null)

    // 6. Avatar URL round-trip on JamParticipant & JamTrack
    val trackCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JamTrack")
    val tr = trackCls.getDeclaredConstructor().newInstance()
    trackCls.getField("addedBy").set(tr, "Nino")
    trackCls.getField("addedByAvatarUrl").set(tr, "https://img.tidal.com/nino.jpg")
    val trMap = trackCls.getMethod("toMap").invoke(tr) as Map<*, *>
    val tr2 = trackCls.getMethod("fromMap", Map::class.java).invoke(null, trMap)
    check(trackCls.getField("addedByAvatarUrl").get(tr2) == "https://img.tidal.com/nino.jpg")

    val partCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JamParticipant")
    val part = partCls.getDeclaredConstructor(String::class.java, String::class.java, String::class.java, String::class.java, String::class.java, Long::class.javaPrimitiveType)
        .newInstance("u1", "Nino", "host", "app", "https://img.tidal.com/nino.jpg", 123L)
    val pMap = partCls.getMethod("toMap").invoke(part) as Map<*, *>
    val pRound = partCls.getMethod("fromMap", Map::class.java).invoke(null, pMap)
    check(partCls.getField("avatarUrl").get(pRound) == "https://img.tidal.com/nino.jpg")

    println("PASS: JamTidalApiClient.parseUserProfileJson & avatarUrl round-trip")
}

private fun testLanDiscoveryCodec(loader: ClassLoader) {
    val discCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamLanDiscovery")
    val modelCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$DiscoveredJam")
    val encodeBeacon = discCls.getMethod("encodeBeaconPacket", modelCls)
    val encodeBye = discCls.getMethod("encodeByePacket", String::class.java)
    val decode = discCls.getMethod("decodePacket", ByteArray::class.java, Int::class.javaPrimitiveType, String::class.java)

    val jam = modelCls.getDeclaredConstructor().newInstance()
    modelCls.getField("sessionId").set(jam, "sid-123")
    modelCls.getField("sessionCode").set(jam, "ABC-DEF")
    modelCls.getField("hostName").set(jam, "Nino's Pixel 8")
    modelCls.getField("hostIp").set(jam, "192.168.1.50")
    modelCls.getField("port").setInt(jam, 8765)
    modelCls.getField("joinToken").set(jam, "tokXYZ")
    modelCls.getField("participantCount").setInt(jam, 4)
    modelCls.getField("currentTrackTitle").set(jam, "Midnight City")
    modelCls.getField("currentTrackArtist").set(jam, "M83")

    val pkt = encodeBeacon.invoke(null, jam) as ByteArray
    val decoded = decode.invoke(null, pkt, pkt.size, "192.168.1.99")!!
    val decodedCls = decoded.javaClass
    check(!(decodedCls.getField("isBye").getBoolean(decoded))) { "Expected beacon, got bye" }
    val outJam = decodedCls.getField("jam").get(decoded)!!
    check(modelCls.getField("hostName").get(outJam) == "Nino's Pixel 8")
    check(modelCls.getField("port").getInt(outJam) == 8765)
    check(modelCls.getField("participantCount").getInt(outJam) == 4)
    check(modelCls.getField("currentTrackTitle").get(outJam) == "Midnight City")

    val byePkt = encodeBye.invoke(null, "sid-123") as ByteArray
    val decodedBye = decode.invoke(null, byePkt, byePkt.size, "192.168.1.50")!!
    check(decodedCls.getField("isBye").getBoolean(decodedBye))
    check(decodedCls.getField("sessionId").get(decodedBye) == "sid-123")

    val garbage = "NOPE:{}".toByteArray()
    check(decode.invoke(null, garbage, garbage.size, "1.2.3.4") == null)
    println("PASS: JamLanDiscovery packet codec")
}

private fun testJoinLinkParsing(loader: ClassLoader) {
    val modelsCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels")
    val parseJoin = modelsCls.getMethod("parseJoinInput", String::class.java)
    val jtCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JoinTarget")

    fun checkParse(input: String, expectedKind: Int, expectedBase: String, expectedToken: String, expectedCode: String) {
        val jt = parseJoin.invoke(null, input)!!
        val kind = jtCls.getField("kind").getInt(jt)
        val base = jtCls.getField("baseUrl").get(jt) as String
        val tok = jtCls.getField("token").get(jt) as String
        val code = jtCls.getField("sessionCode").get(jt) as String
        check(kind == expectedKind) { "For '$input': expected kind=$expectedKind got $kind" }
        check(base == expectedBase) { "For '$input': expected base='$expectedBase' got '$base'" }
        check(tok == expectedToken) { "For '$input': expected token='$expectedToken' got '$tok'" }
        check(code == expectedCode) { "For '$input': expected code='$expectedCode' got '$code'" }
    }

    checkParse("http://192.168.1.20:8765/?t=abc_123", 1, "http://192.168.1.20:8765", "abc_123", "")
    checkParse("192.168.1.20:8765", 1, "http://192.168.1.20:8765", "", "")
    checkParse("materialtidal://jam?host=10.0.0.5&port=9000&t=tok9", 1, "http://10.0.0.5:9000", "tok9", "")
    checkParse("tidal://jam?host=10.0.0.6&port=8765&t=tokT&code=XYZ-123", 1, "http://10.0.0.6:8765", "tokT", "XYZ-123")
    checkParse("wss://jam.example.com/ws#code=abc-def&t=rz9", 2, "wss://jam.example.com/ws", "rz9", "ABC-DEF")
    checkParse("abcdef", 3, "", "", "ABC-DEF")
    checkParse("   ", 0, "", "", "")

    val isAppDeepLink = modelsCls.getMethod("isAppJamDeepLinkUri", String::class.java)
    check(isAppDeepLink.invoke(null, "materialtidal://jam?host=192.168.1.2&port=8765&t=abc") == true)
    check(isAppDeepLink.invoke(null, "TIDAL://JAM?relay=wss://r.example.com/ws&code=ABC-DEF") == true)
    check(isAppDeepLink.invoke(null, "http://192.168.1.2:8765/?t=abc") == false)
    check(isAppDeepLink.invoke(null, "tidal://track/12345") == false)

    val buildDeepLink = modelsCls.getMethod(
        "buildAppDeepLink",
        String::class.java,
        Int::class.javaPrimitiveType,
        String::class.java,
        String::class.java,
        String::class.java,
    )
    val builtLan = buildDeepLink.invoke(null, "192.168.1.5", 8765, "tok1", "abc-def", "") as String
    checkParse(builtLan, 1, "http://192.168.1.5:8765", "tok1", "ABC-DEF")
    val builtRelay = buildDeepLink.invoke(null, "", 0, "tokR", "xyz987", "wss://jam.example.com/ws") as String
    checkParse(builtRelay, 2, "wss://jam.example.com/ws", "tokR", "XYZ-987")

    val clientCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamRawHttpClient")
    val isUsableLanIp = clientCls.getMethod("isUsableLanIp", String::class.java)
    check(isUsableLanIp.invoke(null, "192.168.1.20") == true)
    check(isUsableLanIp.invoke(null, "10.0.0.5") == true)
    check(isUsableLanIp.invoke(null, "127.0.0.1") == false)
    check(isUsableLanIp.invoke(null, "0.0.0.0") == false)
    check(isUsableLanIp.invoke(null, "") == false)
    check(isUsableLanIp.invoke(null, null) == false)

    val sanitizeCode = modelsCls.getMethod("sanitizeCodeDigits", String::class.java)
    check(sanitizeCode.invoke(null, null) == "")
    check(sanitizeCode.invoke(null, "") == "")
    check(sanitizeCode.invoke(null, "ab-c1 234") == "ABC123")
    check(sanitizeCode.invoke(null, "  x9_k-7!m2  ") == "X9K7M2")
    check(sanitizeCode.invoke(null, "abc") == "ABC")
    check(sanitizeCode.invoke(null, "---   ") == "")

    val looksLikeLink = modelsCls.getMethod("looksLikeJoinLink", String::class.java)
    check(looksLikeLink.invoke(null, "http://192.168.1.20:8765/?t=abc") == true)
    check(looksLikeLink.invoke(null, "HTTPS://example.com/jam") == true)
    check(looksLikeLink.invoke(null, "ws://10.0.0.1:8080/ws") == true)
    check(looksLikeLink.invoke(null, "wss://jam.example.com/ws#code=ABC-DEF") == true)
    check(looksLikeLink.invoke(null, "materialtidal://jam?host=10.0.0.5&port=9000") == true)
    check(looksLikeLink.invoke(null, "192.168.1.20:8765") == true)
    check(looksLikeLink.invoke(null, "jam.example.com") == true)
    check(looksLikeLink.invoke(null, "ABC-DEF") == false)
    check(looksLikeLink.invoke(null, "abcdef") == false)
    check(looksLikeLink.invoke(null, "   ") == false)
    check(looksLikeLink.invoke(null, null) == false)

    println("PASS: JamModels.parseJoinInput, sanitizeCodeDigits & looksLikeJoinLink")
}

private fun testConfigAndPrefsOverrides(loader: ClassLoader) {
    val cfgCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamConfig")
    val prefsCls = loader.loadClass("dev.materialtidal.extension.tidal.settings.PatchSettingsPrefs")

    val resetAll = prefsCls.getMethod("resetAll")
    resetAll.invoke(null)
    check(cfgCls.getMethod("isAllowGuestPlaybackControl").invoke(null) == true)
    check(cfgCls.getMethod("isAllowGuestQueueEdit").invoke(null) == true)
    check(cfgCls.getMethod("isAllowGuestPlayNext").invoke(null) == true)
    check(cfgCls.getMethod("isRouteSwipesToJamEnabled").invoke(null) == true)

    cfgCls.getMethod("setAllowGuestPlaybackControl", Boolean::class.javaPrimitiveType).invoke(null, false)
    cfgCls.getMethod("setHostDisplayName", String::class.java).invoke(null, "Party Phone")
    cfgCls.getMethod("setRelayServerUrl", String::class.java).invoke(null, "wss://jam.example.com/ws")
    check(cfgCls.getMethod("isAllowGuestPlaybackControl").invoke(null) == false)
    check(cfgCls.getMethod("getHostDisplayName").invoke(null) == "Party Phone")
    check(cfgCls.getMethod("getRelayServerUrl").invoke(null) == "wss://jam.example.com/ws")

    resetAll.invoke(null)
    check(cfgCls.getMethod("isAllowGuestPlaybackControl").invoke(null) == true)
    check(cfgCls.getMethod("isAllowGuestQueueEdit").invoke(null) == true)
    check(cfgCls.getMethod("getHostDisplayName").invoke(null) == "")
    println("PASS: JamConfig & PatchSettingsPrefs overrides")
}

@Suppress("UNCHECKED_CAST")
private fun testHttpServerAndSseLoopback(loader: ClassLoader) {
    val serverCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamHttpServer")
    val delegateIface = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamHttpServer\$JamHostDelegate")
    val clientCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamRawHttpClient")
    val sseIface = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamRawHttpClient\$SseListener")
    val stateCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JamSessionState")
    val trackCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JamTrack")
    val partCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JamParticipant")
    val permsCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamModels\$JamPermissions")
    val jsonCls = loader.loadClass("dev.materialtidal.extension.tidal.jam.JamJson")

    val token = "test_token_12345"
    val state = stateCls.getDeclaredConstructor().newInstance()
    stateCls.getField("sessionId").set(state, "s1")
    stateCls.getField("sessionCode").set(state, "XYZ-789")
    stateCls.getField("joinToken").set(state, token)
    stateCls.getField("hostName").set(state, "Test Host")
    val perms = permsCls.getDeclaredConstructor(Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType, Boolean::class.javaPrimitiveType)
        .newInstance(false, false, true)
    stateCls.getField("permissions").set(state, perms)
    val queue = stateCls.getField("queue").get(state) as MutableList<Any>
    val participants = stateCls.getField("participants").get(state) as MutableList<Any>

    val hostPart = partCls.getDeclaredConstructor(String::class.java, String::class.java, String::class.java, String::class.java, Long::class.javaPrimitiveType)
        .newInstance("host", "Test Host", "host", "app", System.currentTimeMillis())
    participants.add(hostPart)

    var allowCtrl = false
    var allowEdit = false
    val serverRef = AtomicReference<Any?>()

    val delegateProxy = Proxy.newProxyInstance(loader, arrayOf(delegateIface)) { _, method, mArgs ->
        when (method.name) {
            "getStateSnapshot" -> state
            "validateToken" -> (mArgs?.get(0) as? String) == token
            "searchTracks" -> {
                val t = trackCls.getDeclaredConstructor().newInstance()
                trackCls.getField("trackId").set(t, "555")
                trackCls.getField("title").set(t, "Result for ${mArgs?.get(0)}")
                trackCls.getField("artist").set(t, "Mock Artist")
                listOf(t)
            }
            "registerParticipant" -> {
                val name = mArgs?.get(0) as String
                val type = mArgs[1] as String
                val avatar = if (mArgs.size > 2 && mArgs[2] is String) mArgs[2] as String else ""
                val existingPid = if (mArgs.size > 3 && mArgs[3] is String) mArgs[3] as String else ""
                if (existingPid.isNotEmpty()) {
                    val found = participants.firstOrNull { partCls.getField("id").get(it) == existingPid }
                    if (found != null) {
                        partCls.getField("name").set(found, name)
                        if (avatar.isNotEmpty()) partCls.getField("avatarUrl").set(found, avatar)
                        return@newProxyInstance found
                    }
                }
                val p = partCls.getDeclaredConstructor(String::class.java, String::class.java, String::class.java, String::class.java, String::class.java, Long::class.javaPrimitiveType)
                    .newInstance("p-${participants.size}", name, "guest", type, avatar, System.currentTimeMillis())
                participants.add(p)
                p
            }
            "unregisterParticipant" -> {
                val pid = mArgs?.get(0) as String
                participants.removeIf { partCls.getField("id").get(it) == pid }
                null
            }
            "touchParticipant" -> null
            "addTrack" -> {
                val t = mArgs?.get(0)!!
                val pid = mArgs[2] as String
                val pname = mArgs[3] as String
                val pavatar = if (mArgs.size > 4 && mArgs[4] is String) mArgs[4] as String else ""
                trackCls.getField("addedBy").set(t, pname)
                trackCls.getField("addedById").set(t, pid)
                trackCls.getField("addedByAvatarUrl").set(t, pavatar)
                trackCls.getField("queueUid").set(t, "uid-${queue.size}")
                trackCls.getField("queueIndex").setInt(t, queue.size)
                queue.add(t)
                val rev = stateCls.getField("revision").getLong(state) + 1
                stateCls.getField("revision").setLong(state, rev)
                val pubJson = stateCls.getMethod("toPublicJson").invoke(state) as String
                serverCls.getMethod("pushState", String::class.java).invoke(serverRef.get(), pubJson)
                null
            }
            "removeTrack" -> {
                val idx = mArgs?.get(0) as Int
                val pid = mArgs[2] as String
                val target = queue.firstOrNull { trackCls.getField("queueIndex").getInt(it) == idx }
                if (target == null) {
                    "Not found"
                } else if (!allowEdit && trackCls.getField("addedById").get(target) != pid) {
                    "FORBIDDEN:Cannot remove other guest track"
                } else {
                    queue.remove(target)
                    null
                }
            }
            "playQueueIndex" -> if (!allowCtrl) "FORBIDDEN:No playback control" else null
            "playTrackNow" -> if (!allowCtrl) "FORBIDDEN:No playback control" else null
            "addTracksBatch" -> {
                val list = mArgs?.get(0) as? List<Any> ?: return@newProxyInstance "Missing tracks"
                for (t in list) {
                    trackCls.getField("queueUid").set(t, "uid-${queue.size}")
                    trackCls.getField("queueIndex").setInt(t, queue.size)
                    queue.add(t)
                }
                null
            }
            "reorderQueue" -> if (!allowEdit) "FORBIDDEN:No queue edit" else null
            "playbackControl" -> if (!allowCtrl) "FORBIDDEN:No playback control" else null
            else -> null
        }
    }

    val server = serverCls.getDeclaredConstructor(delegateIface).newInstance(delegateProxy)
    serverRef.set(server)
    val port = serverCls.getMethod("start", Int::class.javaPrimitiveType).invoke(server, 0) as Int
    val base = "http://127.0.0.1:$port"

    val httpGet = clientCls.getMethod("get", String::class.java, String::class.java)
    val httpPost = clientCls.getMethod("postJson", String::class.java, String::class.java, String::class.java)
    val parseObj = jsonCls.getMethod("parseObject", String::class.java)

    try {
        // 1. Web UI HTML served at / and /jam with MaterialTidal Android Intent handoff
        val htmlResp = httpGet.invoke(null, "$base/", null)!!
        check(htmlResp.javaClass.getField("statusCode").getInt(htmlResp) == 200)
        val htmlBody = htmlResp.javaClass.getField("body").get(htmlResp) as String
        check(htmlBody.contains("/api/events") && htmlBody.contains("Test Host")) { "Web UI missing expected markers" }
        check(htmlBody.contains("scheme=materialtidal;package=com.aspiro.tidal")
            && htmlBody.contains("S.browser_fallback_url=")) { "Web UI missing Android app handoff intent URL" }
        val jamHtmlResp = httpGet.invoke(null, "$base/jam", null)!!
        check(jamHtmlResp.javaClass.getField("statusCode").getInt(jamHtmlResp) == 200)

        // 2. Public info works without token, protected route rejects bad token
        val infoResp = httpGet.invoke(null, "$base/api/info", null)!!
        check(infoResp.javaClass.getField("statusCode").getInt(infoResp) == 200)
        val unauthResp = httpPost.invoke(null, "$base/api/queue/add", "wrong", """{"trackId":"1"}""")!!
        check(unauthResp.javaClass.getField("statusCode").getInt(unauthResp) == 401)

        // 3. Join as guest (with avatarUrl) and verify existingParticipantId reuse
        val joinResp = httpPost.invoke(null, "$base/api/join", token, """{"name":"Alex","clientType":"app","avatarUrl":"https://img.tidal.com/alex.jpg"}""")!!
        check(joinResp.javaClass.getField("statusCode").getInt(joinResp) == 200)
        val joinMap = parseObj.invoke(null, joinResp.javaClass.getField("body").get(joinResp) as String) as Map<String, Any?>
        val pid = joinMap["participantId"] as String
        check(pid.isNotEmpty())
        val pObj = joinMap["participant"] as Map<*, *>
        check(pObj["avatarUrl"] == "https://img.tidal.com/alex.jpg") { "Expected avatarUrl in /api/join response" }

        val countBeforeRejoin = participants.size
        val rejoinResp = httpPost.invoke(null, "$base/api/join", token, """{"name":"Alex M","clientType":"web","existingParticipantId":"$pid"}""")!!
        check(rejoinResp.javaClass.getField("statusCode").getInt(rejoinResp) == 200)
        val rejoinMap = parseObj.invoke(null, rejoinResp.javaClass.getField("body").get(rejoinResp) as String) as Map<String, Any?>
        check(rejoinMap["participantId"] == pid) { "Expected reused participantId on rejoin" }
        check(participants.size == countBeforeRejoin) { "Rejoin must not create duplicate participant" }

        // 4. Open SSE stream and verify both initial frame and live push frame on addTrack
        val receivedEvents = CopyOnWriteArrayList<String>()
        val initLatch = CountDownLatch(1)
        val pushLatch = CountDownLatch(2)
        val stopFlag = AtomicBoolean(false)
        val sseListener = Proxy.newProxyInstance(loader, arrayOf(sseIface)) { _, m, mArgs ->
            if (m.name == "onEvent" && mArgs?.get(0) == "state") {
                receivedEvents.add(mArgs[1] as String)
                initLatch.countDown()
                pushLatch.countDown()
            }
            null
        }
        val sseThread = thread(isDaemon = true) {
            clientCls.getMethod("streamSse", String::class.java, String::class.java, sseIface, AtomicBoolean::class.java)
                .invoke(null, "$base/api/events?t=$token&pid=$pid", token, sseListener, stopFlag)
        }
        check(initLatch.await(3, TimeUnit.SECONDS)) { "Timed out waiting for initial SSE state" }

        // 5. Add track -> triggers live SSE push (with addedByAvatarUrl)
        val addResp = httpPost.invoke(null, "$base/api/queue/add", token,
            """{"participantId":"$pid","participantName":"Alex","participantAvatarUrl":"https://img.tidal.com/alex.jpg","track":{"trackId":"777","title":"One More Time","artist":"Daft Punk"}}""")!!
        check(addResp.javaClass.getField("statusCode").getInt(addResp) == 200)
        check(pushLatch.await(3, TimeUnit.SECONDS)) { "Timed out waiting for live SSE push after add" }
        check(receivedEvents.last().contains("One More Time")) { "Pushed SSE missing new track" }
        check(receivedEvents.last().contains("https://img.tidal.com/alex.jpg")) { "Pushed SSE missing addedByAvatarUrl" }

        // 6. Permissions: playback control denied when false, allowed when true
        val ctrlDeny = httpPost.invoke(null, "$base/api/playback/control", token, """{"action":"next","participantId":"$pid"}""")!!
        check(ctrlDeny.javaClass.getField("statusCode").getInt(ctrlDeny) == 403)
        allowCtrl = true
        val ctrlOk = httpPost.invoke(null, "$base/api/playback/control", token, """{"action":"next","participantId":"$pid"}""")!!
        check(ctrlOk.javaClass.getField("statusCode").getInt(ctrlOk) == 200)

        // 7. Remove own track allowed; remove other's denied until allowEdit=true
        val otherTrack = trackCls.getDeclaredConstructor().newInstance()
        trackCls.getField("trackId").set(otherTrack, "888")
        trackCls.getField("addedById").set(otherTrack, "someone-else")
        trackCls.getField("queueIndex").setInt(otherTrack, 1)
        queue.add(otherTrack)
        val rmDeny = httpPost.invoke(null, "$base/api/queue/remove", token, """{"queueIndex":1,"participantId":"$pid"}""")!!
        check(rmDeny.javaClass.getField("statusCode").getInt(rmDeny) == 403)
        val rmOwn = httpPost.invoke(null, "$base/api/queue/remove", token, """{"queueIndex":0,"participantId":"$pid"}""")!!
        check(rmOwn.javaClass.getField("statusCode").getInt(rmOwn) == 200)
        allowEdit = true
        val rmOtherOk = httpPost.invoke(null, "$base/api/queue/remove", token, """{"queueIndex":1,"participantId":"$pid"}""")!!
        check(rmOtherOk.javaClass.getField("statusCode").getInt(rmOtherOk) == 200)

        // 8. Search works
        val searchResp = httpGet.invoke(null, "$base/api/search?q=daft&pid=$pid", token)!!
        check(searchResp.javaClass.getField("statusCode").getInt(searchResp) == 200)
        check((searchResp.javaClass.getField("body").get(searchResp) as String).contains("Result for daft"))

        // 8b. State round-trip for shuffle/repeat/hasPrev/hasNext/ended
        stateCls.getField("isShuffled").setBoolean(state, true)
        stateCls.getField("repeatMode").set(state, "ALL")
        stateCls.getField("hasPrevious").setBoolean(state, true)
        stateCls.getField("hasNext").setBoolean(state, false)
        val roundJson = stateCls.getMethod("toPublicJson").invoke(state) as String
        val roundState = stateCls.getMethod("fromJson", String::class.java).invoke(null, roundJson)!!
        check(stateCls.getField("isShuffled").getBoolean(roundState))
        check(stateCls.getField("repeatMode").get(roundState) == "ALL")
        check(stateCls.getField("hasPrevious").getBoolean(roundState))
        check(!stateCls.getField("hasNext").getBoolean(roundState))
        check(!stateCls.getField("ended").getBoolean(roundState))

        // 8c. Native collective queue endpoints: play-now, add-batch, reorder, shuffle/repeat
        val pid2 = "test-guest-2"
        allowCtrl = false
        val playNowDeny = httpPost.invoke(null, "$base/api/queue/play-now", token,
            """{"participantId":"$pid2","track":{"trackId":"901","title":"Immediate"}}""")!!
        check(playNowDeny.javaClass.getField("statusCode").getInt(playNowDeny) == 403)
        allowCtrl = true
        val playNowOk = httpPost.invoke(null, "$base/api/queue/play-now", token,
            """{"participantId":"$pid2","track":{"trackId":"901","title":"Immediate"}}""")!!
        check(playNowOk.javaClass.getField("statusCode").getInt(playNowOk) == 200)

        val batchResp = httpPost.invoke(null, "$base/api/queue/add-batch", token,
            """{"participantId":"$pid2","tracks":[{"trackId":"902","title":"A"},{"trackId":"903","title":"B"}]}""")!!
        check(batchResp.javaClass.getField("statusCode").getInt(batchResp) == 200)

        allowEdit = false
        val reorderDeny = httpPost.invoke(null, "$base/api/queue/reorder", token,
            """{"participantId":"$pid2","uids":["uid-1","uid-0"]}""")!!
        check(reorderDeny.javaClass.getField("statusCode").getInt(reorderDeny) == 403)
        allowEdit = true
        val reorderOk = httpPost.invoke(null, "$base/api/queue/reorder", token,
            """{"participantId":"$pid2","uids":["uid-1","uid-0"]}""")!!
        check(reorderOk.javaClass.getField("statusCode").getInt(reorderOk) == 200)

        val shuffleResp = httpPost.invoke(null, "$base/api/playback/control", token,
            """{"action":"shuffle","participantId":"$pid2"}""")!!
        check(shuffleResp.javaClass.getField("statusCode").getInt(shuffleResp) == 200)
        val repeatResp = httpPost.invoke(null, "$base/api/playback/control", token,
            """{"action":"repeat","participantId":"$pid2"}""")!!
        check(repeatResp.javaClass.getField("statusCode").getInt(repeatResp) == 200)

        // 8d. pushEnded() broadcasts SSE ended event
        val endedLatch = CountDownLatch(1)
        val stopFlag2 = AtomicBoolean(false)
        val endedListener = Proxy.newProxyInstance(loader, arrayOf(sseIface)) { _, m, mArgs ->
            if (m.name == "onEvent" && mArgs?.get(0) == "ended") {
                endedLatch.countDown()
            }
            null
        }
        val endedSseThread = thread(isDaemon = true) {
            clientCls.getMethod("streamSse", String::class.java, String::class.java, sseIface, AtomicBoolean::class.java)
                .invoke(null, "$base/api/events?t=$token&pid=$pid", token, endedListener, stopFlag2)
        }
        Thread.sleep(200)
        serverCls.getMethod("pushEnded").invoke(server)
        check(endedLatch.await(3, TimeUnit.SECONDS)) { "Timed out waiting for SSE ended event" }
        stopFlag2.set(true)
        endedSseThread.interrupt()

        // 9. Rate limiting kicks in after 10 mutations in 10s
        var got429 = false
        for (i in 1..15) {
            val r = httpPost.invoke(null, "$base/api/playback/control", token, """{"action":"toggle","participantId":"rl-user"}""")!!
            if (r.javaClass.getField("statusCode").getInt(r) == 429) {
                got429 = true
                break
            }
        }
        check(got429) { "Expected 429 rate limit response" }

        stopFlag.set(true)
        sseThread.interrupt()
        println("PASS: JamHttpServer + JamRawHttpClient HTTP/SSE loopback, auth, permissions & rate limiting")
    } finally {
        serverCls.getMethod("stop").invoke(server)
    }
}
