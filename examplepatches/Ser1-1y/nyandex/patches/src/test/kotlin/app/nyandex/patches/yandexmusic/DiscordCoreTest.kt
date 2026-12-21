/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic

import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.InputStream
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy
import java.net.ServerSocket
import java.net.URLClassLoader
import java.security.SecureRandom
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.util.zip.Deflater
import javax.tools.ToolProvider
import kotlin.concurrent.thread
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

/**
 * Unit tests of the plain Java part of the Discord status extension (gateway payloads, the track
 * to activity mapping, reconnect rules, zlib-stream and the WebSocket client), compiled from the
 * extension module source.
 */
class DiscordCoreTest {
    private val loader: ClassLoader by lazy { compile() }
    private val core: Class<*> by lazy { loader.loadClass("$PACKAGE.DiscordCore") }
    private val trackClass: Class<*> by lazy { loader.loadClass("$PACKAGE.DiscordCore\$Track") }

    private fun call(name: String, vararg arguments: Any?): Any? {
        val method = core.declaredMethods.single { it.name == name && it.parameterCount == arguments.size }
        method.isAccessible = true
        return try {
            method.invoke(null, *arguments)
        } catch (e: InvocationTargetException) {
            throw e.targetException
        }
    }

    private fun track(title: String?, artist: String?, album: String?, durationMs: Long, cover: String? = null): Any =
        trackClass.getConstructor(String::class.java, String::class.java, String::class.java, Long::class.java, String::class.java)
            .newInstance(title, artist, album, durationMs, cover)

    private fun activity(track: Any, positionMs: Long, nowMs: Long, appId: String? = null, image: String? = null) =
        call("activity", track, positionMs, nowMs, appId, image) as String?

    @Test
    fun `a playing track becomes a Listening activity with title, artist and times`() {
        val json = JSONObject(activity(track("Группа крови", "Кино", "Группа крови", 285_000), 60_000, 1_000_000_000)!!)
        assertEquals("Яндекс Музыка", json.getString("name"))
        assertEquals(2, json.getInt("type"))
        assertEquals("Группа крови", json.getString("details"))
        assertEquals("Кино", json.getString("state"))
        assertEquals(1_000_000_000L - 60_000, json.getJSONObject("timestamps").getLong("start"))
        assertEquals(1_000_000_000L - 60_000 + 285_000, json.getJSONObject("timestamps").getLong("end"))
        assertFalse(json.has("assets"))
        assertFalse(json.has("application_id"))
    }

    @Test
    fun `cover and application id are added only when known`() {
        val json = JSONObject(activity(track("Song", "Artist", "Album", 200_000), 0, 5_000, "1234567890123456789", "mp:external/abc")!!)
        assertEquals("1234567890123456789", json.getString("application_id"))
        assertEquals("mp:external/abc", json.getJSONObject("assets").getString("large_image"))
        assertEquals("Album", json.getJSONObject("assets").getString("large_text"))
    }

    @Test
    fun `edge cases of the activity`() {
        assertNull(activity(track(null, "Artist", null, 1000), 0, 0))
        assertNull(activity(track("  ", "Artist", null, 1000), 0, 0))
        // No duration: no end time; no artist: no state.
        val live = JSONObject(activity(track("Radio", null, null, 0), 10_000, 50_000)!!)
        assertFalse(live.getJSONObject("timestamps").has("end"))
        assertFalse(live.has("state"))
        // The position never goes past the duration or below zero.
        val past = JSONObject(activity(track("Song", "A", null, 100_000), 500_000, 1_000_000)!!)
        assertEquals(900_000L, past.getJSONObject("timestamps").getLong("start"))
        val negative = JSONObject(activity(track("Song", "A", null, 100_000), -5, 1_000_000)!!)
        assertEquals(1_000_000L, negative.getJSONObject("timestamps").getLong("start"))
        // Quotes, backslashes and control characters survive as valid JSON.
        val tricky = "He said \"hi\" \\ tab\tnew\nline " + Char(1) + Char(0x2028)
        assertEquals(tricky, JSONObject(activity(track(tricky, "A", null, 1000), 0, 0)!!).getString("details"))
    }

    @Test
    fun `text is cut to 128 bytes of UTF-8 and padded to 2 characters`() {
        val long = "Очень длинное название ".repeat(20)
        val details = JSONObject(activity(track(long, "X", null, 1000), 0, 0)!!).getString("details")
        assertTrue(details.toByteArray(Charsets.UTF_8).size <= 128, "${details.toByteArray().size} bytes")
        assertTrue(details.endsWith(ELLIPSIS))
        assertTrue(long.startsWith(details.removeSuffix(ELLIPSIS)))
        // An emoji is not split in half.
        val emoji = "😀".repeat(40)
        val cut = call("fitText", emoji) as String
        assertTrue(cut.toByteArray(Charsets.UTF_8).size <= 128)
        assertEquals(0, cut.removeSuffix(ELLIPSIS).length % 2)
        assertEquals("A" + BLANK, call("fitText", "A"))
        assertEquals("AB", call("fitText", "AB"))
    }

    @Test
    fun `gateway payloads`() {
        val identify = JSONObject(call("identify", "Bearer acc.ess") as String)
        assertEquals(2, identify.getInt("op"))
        val data = identify.getJSONObject("d")
        assertEquals("Bearer acc.ess", data.getString("token"))
        assertEquals(0, data.getInt("intents"))
        assertFalse(data.has("capabilities"))
        assertEquals("Android", data.getJSONObject("properties").getString("os"))
        assertEquals("Nyandex", data.getJSONObject("properties").getString("browser"))
        assertEquals("Nyandex", data.getJSONObject("properties").getString("device"))
        assertFalse(data.getBoolean("compress"))
        assertFalse(data.has("presence"))
        assertEquals("Bearer abc", call("authorization", "abc"))
        assertEquals("""{"op":1,"d":null}""", call("heartbeat", 0L))
        assertEquals("""{"op":1,"d":42}""", call("heartbeat", 42L))

        val resume = JSONObject(call("resume", "tok", "abc", 7L) as String)
        assertEquals(6, resume.getInt("op"))
        assertEquals("abc", resume.getJSONObject("d").getString("session_id"))
        assertEquals(7, resume.getJSONObject("d").getLong("seq"))

        val activity = activity(track("Song", "Artist", null, 1000), 0, 0)
        val update = JSONObject(call("presenceUpdate", activity, "dnd") as String)
        assertEquals(3, update.getInt("op"))
        val presence = update.getJSONObject("d")
        assertEquals("dnd", presence.getString("status"))
        assertTrue(presence.getBoolean("afk"))
        assertEquals(0, presence.getLong("since"))
        assertEquals("Song", presence.getJSONArray("activities").getJSONObject(0).getString("details"))

        val clear = JSONObject(call("presenceUpdate", null, "something") as String).getJSONObject("d")
        assertEquals(0, clear.getJSONArray("activities").length())
        assertEquals("online", clear.getString("status"))
        assertEquals("invisible", call("normalizeStatus", "invisible"))
        assertEquals("idle", call("normalizeStatus", "idle"))
        assertEquals("online", call("normalizeStatus", null))
    }

    @Test
    fun `READY is read only as deep as needed`() {
        val guilds = JSONArray(
            (1..200).map {
                JSONObject(mapOf("id" to "$it", "channels" to JSONArray(listOf(JSONObject(mapOf("name" to "c$it"))))))
            },
        )
        val ready = JSONObject(
            mapOf(
                "op" to 0, "s" to 1, "t" to "READY",
                "d" to JSONObject(
                    mapOf(
                        "v" to 10,
                        "session_id" to "sess",
                        "resume_gateway_url" to "wss://gateway-us-east1-b.discord.gg",
                        "user" to JSONObject(mapOf("username" to "name", "global_name" to "Имя \"N\"")),
                        "user_settings" to JSONObject(mapOf("status" to "dnd", "theme" to "dark")),
                        "guilds" to guilds,
                    ),
                ),
            ),
        ).toString()
        val message = call("parseMessage", ready)!!
        val type = message.javaClass
        fun field(name: String) = type.getField(name).get(message)
        assertEquals(0, field("op"))
        assertEquals("READY", field("type"))
        assertEquals(1L, field("sequence"))
        val string = type.getMethod("string", Array<String>::class.java)
        assertEquals("sess", string.invoke(message, arrayOf("session_id")))
        assertEquals("Имя \"N\"", string.invoke(message, arrayOf("user", "global_name")))
        assertEquals("dnd", string.invoke(message, arrayOf("user_settings", "status")))
        val get = type.getMethod("get", Array<String>::class.java)
        // The contents of guild entries (depth 4) are skipped, not built.
        val list = get.invoke(message, arrayOf("guilds")) as List<*>
        assertEquals(200, list.size)
        assertTrue(list.all { guild -> guild is Map<*, *> && guild.values.all { it == null } })

        val hello = call("parseMessage", """{"t":null,"s":null,"op":10,"d":{"heartbeat_interval":41250}}""")!!
        assertEquals(10, hello.javaClass.getField("op").get(hello))
        assertEquals(41250L, hello.javaClass.getMethod("number", Array<String>::class.java).invoke(hello, arrayOf("heartbeat_interval")))
        val invalid = call("parseMessage", """{"op":9,"d":false}""")!!
        assertEquals(false, invalid.javaClass.getField("data").get(invalid))
        assertNull(call("parseMessage", "[1,2]"))
    }

    @Test
    fun `close codes, backoff and the resume address`() {
        fun action(code: Int) = call("closeAction", code).toString()
        assertEquals("LOGGED_OUT", action(4004))
        for (code in listOf(4010, 4011, 4012, 4013, 4014)) assertEquals("STOP", action(code))
        for (code in listOf(4001, 4002, 4003, 4005, 4007, 4008, 4009)) assertEquals("IDENTIFY", action(code))
        for (code in listOf(1000, 1001, 1006, 4000)) assertEquals("RESUME", action(code))

        assertEquals(2_000L, call("backoffMs", 0, 1006))
        assertEquals(4_000L, call("backoffMs", 1, 1006))
        assertEquals(300_000L, call("backoffMs", 20, 1006))
        assertEquals(60_000L, call("backoffMs", 0, 4008))

        assertEquals(
            "wss://gateway-us-east1-b.discord.gg/?v=10&encoding=json&compress=zlib-stream",
            call("resumeUrl", "wss://gateway-us-east1-b.discord.gg"),
        )
        assertEquals("wss://g.discord.gg/?v=10&encoding=json&compress=zlib-stream", call("resumeUrl", "wss://g.discord.gg/?v=9"))
        assertEquals(core.getField("GATEWAY_URL").get(null), call("resumeUrl", null))
        assertEquals(core.getField("GATEWAY_URL").get(null), call("resumeUrl", "http://evil.example"))
    }

    @Test
    fun `seeks are told from normal playback`() {
        assertEquals(15_000L, call("expectedPosition", 10_000L, 1_000L, 1f, 6_000L))
        assertEquals(10_000L, call("expectedPosition", 10_000L, 1_000L, 0f, 6_000L))
        assertEquals(10_000L, call("expectedPosition", 10_000L, 0L, 1f, 6_000L))
        // Shown start 100 000: 20 s in at 120 000.
        assertFalse(call("isSeek", 100_000L, 21_000L, 120_000L) as Boolean)
        assertTrue(call("isSeek", 100_000L, 60_000L, 120_000L) as Boolean)
        assertTrue(call("isSeek", 100_000L, 0L, 120_000L) as Boolean)
    }

    @Test
    fun `PKCE verifier and challenge`() {
        // RFC 7636, appendix B.
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM",
            call("codeChallenge", "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk"))
        val random = SecureRandom()
        val verifier = call("randomBase64Url", random, 32) as String
        assertEquals(43, verifier.length)
        assertTrue(verifier.all { it.isLetterOrDigit() || it == '-' || it == '_' }, verifier)
        assertFalse(verifier == call("randomBase64Url", random, 32))
        assertEquals("AQID", call("base64Url", byteArrayOf(1, 2, 3)))
        assertEquals("-_8", call("base64Url", byteArrayOf(0xFB.toByte(), 0xFF.toByte())))
    }

    @Test
    fun `the authorization page address`() {
        val url = call("authorizeUrl", "st/ate+1", "dBjftJeZ4CVP-mB92K27uhbUJU1p1r_wW1gFWFOEjXk") as String
        assertTrue(url.startsWith("https://discord.com/oauth2/authorize?"), url)
        @Suppress("UNCHECKED_CAST")
        val query = call("query", url) as Map<String, String>
        assertEquals("1584260166390649023", query["client_id"])
        assertEquals("code", query["response_type"])
        assertEquals("discord-1584260166390649023:/authorize/callback", query["redirect_uri"])
        assertEquals("openid sdk.social_layer_presence", query["scope"])
        assertEquals("st/ate+1", query["state"])
        assertEquals("E9Melhoa2OwvFrEMTJguCHaoeK1t8URWbuGJSstw-cM", query["code_challenge"])
        assertEquals("S256", query["code_challenge_method"])
        // Spaces are %20 and reserved characters are escaped in the raw address.
        assertTrue(url.contains("scope=openid%20sdk.social_layer_presence"), url)
        assertTrue(url.contains("state=st%2Fate%2B1"), url)
        java.net.URI(url) // a valid URI
    }

    @Test
    fun `the redirect is checked before the code is used`() {
        val base = "discord-1584260166390649023:/authorize/callback"
        fun parse(url: String, state: String?): Pair<String?, String?> {
            val redirect = call("parseRedirect", url, state)!!
            val type = redirect.javaClass
            return type.getField("code").get(redirect) as String? to type.getField("error").get(redirect) as String?
        }
        assertTrue(call("isRedirect", "$base?code=abc&state=s") as Boolean)
        assertTrue(call("isRedirect", base) as Boolean)
        assertFalse(call("isRedirect", "https://discord.com/app") as Boolean)
        assertFalse(call("isRedirect", "discord-1584260166390649023:/authorize/callbackX?code=1") as Boolean)
        assertFalse(call("isRedirect", null) as Boolean)

        assertEquals("c0de" to null, parse("$base?code=c0de&state=s1", "s1"))
        assertEquals("c0de" to null, parse("$base?code=c0de&state=s1&iss=https%3A%2F%2Fdiscord.com", "s1"))
        assertEquals(null to "state", parse("$base?code=c0de&state=other", "s1"))
        assertEquals(null to "state", parse("$base?code=c0de", "s1"))
        assertEquals(null to "state", parse("$base?code=c0de&state=s1", null))
        assertEquals(null to "issuer", parse("$base?code=c0de&state=s1&iss=https%3A%2F%2Fevil.example", "s1"))
        assertEquals(null to "access_denied", parse("$base?error=access_denied&state=s1", "s1"))
        assertEquals(null to "no_code", parse("$base?state=s1", "s1"))
    }

    @Test
    fun `token exchange, refresh and revoke`() {
        assertEquals(
            "client_id=1584260166390649023&grant_type=authorization_code&code=a%2Bb" +
                "&redirect_uri=discord-1584260166390649023%3A%2Fauthorize%2Fcallback&code_verifier=ver",
            call("tokenForm", call("codeGrant", "a+b", "ver")),
        )
        assertEquals("client_id=1584260166390649023&grant_type=refresh_token&refresh_token=r1",
            call("tokenForm", call("refreshGrant", "r1")))
        assertEquals("client_id=1584260166390649023&token=r1&token_type_hint=refresh_token", call("revokeForm", "r1"))

        fun tokens(body: String, previous: String?, now: Long): Triple<String, String, Long>? {
            val tokens = call("parseTokens", body, previous, now) ?: return null
            val type = tokens.javaClass
            return Triple(type.getField("accessToken").get(tokens) as String,
                type.getField("refreshToken").get(tokens) as String, type.getField("expiresAtMs").getLong(tokens))
        }
        val answer = """{"token_type":"Bearer","access_token":"A1","expires_in":604800,"refresh_token":"R1","scope":"openid sdk.social_layer_presence"}"""
        assertEquals(Triple("A1", "R1", 1_000L + 604_800_000L), tokens(answer, null, 1_000))
        // A refresh answer without a new refresh token keeps the old one.
        assertEquals(Triple("A2", "R1", 604_800_000L), tokens("""{"access_token":"A2","expires_in":604800}""", "R1", 0))
        assertNull(tokens("""{"access_token":"A2","expires_in":604800}""", null, 0))
        assertNull(tokens("""{"error":"invalid_grant"}""", "R1", 0))
        assertNull(tokens("<html>", "R1", 0))

        val day = 24 * 60 * 60 * 1000L
        assertFalse(call("needsRefresh", "A", 10 * day, 8 * day) as Boolean)
        assertTrue(call("needsRefresh", "A", 10 * day, 9 * day + 1) as Boolean)
        assertTrue(call("needsRefresh", "", 10 * day, 0L) as Boolean)
        assertTrue(call("needsRefresh", null, 10 * day, 0L) as Boolean)

        assertTrue(call("isInvalidGrant", 400, """{"error":"invalid_grant","error_description":"Invalid refresh token"}""") as Boolean)
        assertFalse(call("isInvalidGrant", 400, """{"error":"invalid_request"}""") as Boolean)
        assertFalse(call("isInvalidGrant", 500, """{"error":"invalid_grant"}""") as Boolean)
        assertEquals("invalid_client", call("oauthError", """{"error":"invalid_client"}"""))
        assertNull(call("oauthError", "not json"))
    }

    @Test
    fun `the Discord app gets a SET_ACTIVITY frame with the cover URL`() {
        val activity = activity(track("Song", "Artist", "Album", 200_000), 0, 5_000, null, "https://avatars.yandex.net/a/400x400")!!
        val frame = JSONObject(call("setActivityFrame", 1234, activity, "n-1") as String)
        assertEquals("SET_ACTIVITY", frame.getString("cmd"))
        assertEquals("n-1", frame.getString("nonce"))
        assertEquals(1234, frame.getJSONObject("args").getInt("pid"))
        val sent = frame.getJSONObject("args").getJSONObject("activity")
        assertFalse(sent.has("application_id"))
        assertEquals("https://avatars.yandex.net/a/400x400", sent.getJSONObject("assets").getString("large_image"))
        assertEquals(2, sent.getInt("type"))
        val clear = JSONObject(call("setActivityFrame", 1, null, "n") as String)
        assertTrue(clear.getJSONObject("args").isNull("activity"))
        assertEquals("READY", call("rpcEvent", """{"cmd":"DISPATCH","evt":"READY","data":{"v":1}}"""))
        assertEquals("ERROR", call("rpcEvent", """{"evt":"ERROR","data":{"code":4000}}"""))
        assertNull(call("rpcEvent", "garbage"))
        // A connection refusal ends the connection; the error answer to one command does not.
        assertTrue(call("isRpcRefusal", """{"cmd":"DISPATCH","evt":"ERROR","data":{"code":4000,"message":"no"}}""") as Boolean)
        assertTrue(call("isRpcRefusal", """{"evt":"ERROR","data":{"code":4000}}""") as Boolean)
        assertFalse(call("isRpcRefusal", """{"cmd":"SET_ACTIVITY","evt":"ERROR","nonce":"n-1","data":{"code":4000}}""") as Boolean)
        assertFalse(call("isRpcRefusal", """{"cmd":"SET_ACTIVITY","evt":"ERROR","data":{"code":4000}}""") as Boolean)
        assertFalse(call("isRpcRefusal", """{"cmd":"DISPATCH","evt":"READY"}""") as Boolean)
        assertFalse(call("isRpcRefusal", "garbage") as Boolean)
    }

    @Test
    fun `api failures are logged without query or token`() {
        assertEquals("/api/v9/applications/1/external-assets",
            call("apiPath", "https://discord.com/api/v9/applications/1/external-assets"))
        assertEquals("/api/v10/users/@me", call("apiPath", "https://discord.com/api/v10/users/@me?x=secret#y"))
        assertEquals("/", call("apiPath", "https://discord.com"))
        assertEquals("", call("apiPath", null))
        assertEquals("0 401: Unauthorized", call("apiError", "{\"message\": \"401: Unauthorized\", \"code\": 0}"))
        assertEquals("50035 Invalid Form Body",
            call("apiError", "{\"code\":50035,\"errors\":{\"urls\":{}},\"message\":\"Invalid Form Body\"}"))
        assertEquals("", call("apiError", "<html>bad gateway</html>"))
        assertEquals("", call("apiError", "[1,2]"))
        assertEquals("", call("apiError", ""))
        assertEquals(200, (call("apiError", "{\"message\":\"" + "x".repeat(500) + "\"}") as String).length)
    }

    @Test
    fun `external assets and the user name`() {
        assertEquals(
            """{"urls":["https://avatars.yandex.net/a/400x400"]}""",
            call("externalAssetsBody", "https://avatars.yandex.net/a/400x400"),
        )
        assertEquals(
            "mp:external/xyz/https/avatars.yandex.net/a",
            call("externalAssetKey", """[{"url":"https://avatars.yandex.net/a","external_asset_path":"external/xyz/https/avatars.yandex.net/a"}]"""),
        )
        assertNull(call("externalAssetKey", "[]"))
        assertNull(call("externalAssetKey", """{"message":"401: Unauthorized","code":0}"""))
        assertNull(call("externalAssetKey", ""))
        assertEquals("Shown", call("username", """{"id":"1","username":"user","global_name":"Shown"}"""))
        assertEquals("user", call("username", """{"id":"1","username":"user","global_name":null}"""))
        assertNull(call("username", "not json"))
    }

    @Test
    fun `zlib-stream messages are decoded across frames`() {
        val deflater = Deflater()
        fun compress(text: String): ByteArray {
            deflater.setInput(text.toByteArray(Charsets.UTF_8))
            val out = ByteArrayOutputStream()
            val buffer = ByteArray(64)
            while (true) {
                val count = deflater.deflate(buffer, 0, buffer.size, Deflater.SYNC_FLUSH)
                out.write(buffer, 0, count)
                if (count < buffer.size) break
            }
            return out.toByteArray()
        }
        val streamClass = loader.loadClass("$PACKAGE.DiscordCore\$ZlibStream")
        val stream = streamClass.getConstructor().newInstance()
        val add = streamClass.getMethod("add", ByteArray::class.java)
        val first = """{"op":10,"d":{"heartbeat_interval":41250}}"""
        val second = """{"op":0,"t":"READY","s":1,"d":{"session_id":"${"x".repeat(100_000)}"}}"""
        assertEquals(first, add.invoke(stream, compress(first)))
        val bytes = compress(second)
        // A message split over several frames is complete only with its last part.
        val half = bytes.size / 2
        assertNull(add.invoke(stream, bytes.copyOfRange(0, half)))
        assertEquals(second, add.invoke(stream, bytes.copyOfRange(half, bytes.size)))
        streamClass.getMethod("close").invoke(stream)
    }

    @Test
    fun `base64 and the WebSocket accept key`() {
        assertEquals("", call("base64", ByteArray(0)))
        assertEquals("Zg==", call("base64", "f".toByteArray()))
        assertEquals("Zm9vYmFy", call("base64", "foobar".toByteArray()))
        val socket = loader.loadClass("$PACKAGE.DiscordWebSocket")
        val accept = socket.getDeclaredMethod("acceptKey", String::class.java).apply { isAccessible = true }
        // The example of RFC 6455, section 1.3.
        assertEquals("s3pPLMBiTxaQ9kYGzzhZRbK+xOo=", accept.invoke(null, "dGhlIHNhbXBsZSBub25jZQ=="))
    }

    @Test
    fun `frames are masked and sized as a client must`() {
        val socket = loader.loadClass("$PACKAGE.DiscordWebSocket")
        val encode = socket.getDeclaredMethod("encodeFrame", Int::class.java, ByteArray::class.java, SecureRandom::class.java)
            .apply { isAccessible = true }
        for (size in listOf(0, 125, 126, 65_535, 65_536, 200_000)) {
            val payload = ByteArray(size) { (it % 251).toByte() }
            val frame = encode.invoke(null, 1, payload, SecureRandom()) as ByteArray
            val (decoded, opcode) = decodeClientFrame(frame.inputStream())
            assertEquals(1, opcode)
            assertTrue(payload.contentEquals(decoded), "size $size")
        }
    }

    @Test
    fun `the WebSocket client talks to a server`() {
        val socketClass = loader.loadClass("$PACKAGE.DiscordWebSocket")
        val listenerClass = loader.loadClass("$PACKAGE.DiscordWebSocket\$Listener")
        val accept = socketClass.getDeclaredMethod("acceptKey", String::class.java).apply { isAccessible = true }
        val texts = mutableListOf<String>()
        val opened = CountDownLatch(1)
        val closed = CountDownLatch(1)
        var closeCode = 0
        val listener = Proxy.newProxyInstance(loader, arrayOf(listenerClass)) { _, method, args ->
            when (method.name) {
                "onOpen" -> opened.countDown()
                "onText" -> synchronized(texts) { texts += args[0] as String }
                "onClosed" -> {
                    closeCode = args[0] as Int
                    closed.countDown()
                }
            }
            null
        }

        ServerSocket(0).use { server ->
            val received = mutableListOf<String>()
            val failures = mutableListOf<Throwable>()
            val serverThread = thread {
                try {
                    server.accept().use { client ->
                        val input = client.getInputStream()
                        val output = client.getOutputStream()
                        val headers = generateSequence { readLine(input) }.takeWhile { it.isNotEmpty() }.toList()
                        check(headers.first().startsWith("GET /?v=10&encoding=json HTTP/1.1")) { headers.first() }
                        val key = headers.first { it.startsWith("Sec-WebSocket-Key:", ignoreCase = true) }
                            .substringAfter(":").trim()
                        output.write(
                            (
                                "HTTP/1.1 101 Switching Protocols\r\nUpgrade: websocket\r\nConnection: Upgrade\r\n" +
                                    "Sec-WebSocket-Accept: ${accept.invoke(null, key)}\r\n\r\n"
                                ).toByteArray(),
                        )
                        // A ping, then a text message split in two frames.
                        output.write(byteArrayOf(0x89.toByte(), 0))
                        output.write(byteArrayOf(0x01, 3) + "hel".toByteArray())
                        output.write(byteArrayOf(0x80.toByte(), 2) + "lo".toByteArray())
                        output.flush()
                        // The pong, then the client's message.
                        val (pong, pongOpcode) = decodeClientFrame(input)
                        check(pongOpcode == 0xA && pong.isEmpty())
                        val (text, opcode) = decodeClientFrame(input)
                        check(opcode == 1)
                        received += String(text)
                        // Close with 4004, "authentication failed".
                        output.write(byteArrayOf(0x88.toByte(), 2, 0x0F, 0xA4.toByte()))
                        output.flush()
                        decodeClientFrame(input)
                    }
                } catch (throwable: Throwable) {
                    failures += throwable
                }
            }
            val socket = socketClass.getDeclaredConstructor(String::class.java, listenerClass).apply { isAccessible = true }
                .newInstance("ws://127.0.0.1:${server.localPort}/?v=10&encoding=json", listener)
            val run = socketClass.getDeclaredMethod("run").apply { isAccessible = true }
            val send = socketClass.getDeclaredMethod("send", String::class.java).apply { isAccessible = true }
            val clientThread = thread { run.invoke(socket) }
            assertTrue(opened.await(5, TimeUnit.SECONDS), "connected")
            val deadline = System.currentTimeMillis() + 5_000
            while (synchronized(texts) { texts.isEmpty() } && System.currentTimeMillis() < deadline) Thread.sleep(10)
            assertEquals(listOf("hello"), synchronized(texts) { texts.toList() })
            assertTrue(send.invoke(socket, """{"op":1,"d":null}""") as Boolean)
            assertTrue(closed.await(5, TimeUnit.SECONDS), "closed")
            assertEquals(4004, closeCode)
            serverThread.join(5_000)
            clientThread.join(5_000)
            assertEquals(emptyList(), failures)
            assertEquals(listOf("""{"op":1,"d":null}"""), received)
        }
    }

    /** Read one masked client frame: payload and opcode. */
    private fun decodeClientFrame(input: InputStream): Pair<ByteArray, Int> {
        val b0 = input.read()
        val b1 = input.read()
        check(b0 and 0x80 != 0) { "FIN" }
        check(b1 and 0x80 != 0) { "client frames are masked" }
        var length = (b1 and 0x7F).toLong()
        if (length == 126L) {
            length = ((input.read() shl 8) or input.read()).toLong()
        } else if (length == 127L) {
            length = 0
            repeat(8) { length = (length shl 8) or input.read().toLong() }
        }
        val mask = input.readNBytes(4)
        val payload = input.readNBytes(length.toInt())
        for (i in payload.indices) payload[i] = (payload[i].toInt() xor mask[i and 3].toInt()).toByte()
        return payload to (b0 and 0x0F)
    }

    private fun readLine(input: InputStream): String {
        val line = StringBuilder()
        while (true) {
            val c = input.read()
            if (c < 0 || c == '\n'.code) break
            if (c != '\r'.code) line.append(c.toChar())
        }
        return line.toString()
    }

    private fun compile(): ClassLoader {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "extensions/discord-rpc").isDirectory }
        val directory = File(root, "extensions/discord-rpc/src/main/java/app/nyandex/extension/yandexmusic/discord")
        val sources = listOf("DiscordCore.java", "DiscordWebSocket.java").map { File(directory, it).path }
        val output = createTempDirectory("discord-rpc").toFile()
        val result = ToolProvider.getSystemJavaCompiler()
            .run(null, null, null, "-d", output.path, "--release", "17", *sources.toTypedArray())
        assertEquals(0, result, "The Discord extension core did not compile")
        return URLClassLoader(arrayOf(output.toURI().toURL()), javaClass.classLoader)
    }

    private companion object {
        const val PACKAGE = "app.nyandex.extension.yandexmusic.discord"
        val ELLIPSIS = Char(0x2026).toString()
        val BLANK = Char(0x2800).toString()
    }
}
