/*
 * Forked from https://github.com/SysAdminDoc/HushThreads at b141524 (GPL-3.0),
 * modified for HushTelegram (Telegram), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * What the README's Privacy section says about the extension, held to its source: which web
 * addresses the code names, and the few places that open a connection by themselves.
 *
 * <p>Comments don't count. Licence headers and design notes name hosts the code never contacts,
 * so string literals and code are read apart first, which also stops the `//` inside a URL from
 * being taken for a comment.
 */
class ExtensionHostsTest {
    @Test
    fun `the extension names only the hosts the README lists`() {
        val found = sortedMapOf<String, MutableSet<String>>()
        for ((path, source) in sources()) {
            for (literal in split(source).first) {
                URL.findAll(literal).forEach { found.getOrPut(it.groupValues[1].lowercase()) { sortedSetOf() } += path }
            }
        }
        assertTrue("found no web address at all, so this compares nothing: $found", "github.com" in found)
        val others = found.filterKeys { it !in ALLOWED_HOSTS }
        assertTrue(
            "The extension names hosts the README's Privacy section doesn't list. Take them out, or " +
                "add them here and to that section:\n" +
                others.entries.joinToString("\n") { "${it.key}: ${it.value.joinToString()}" },
            others.isEmpty(),
        )
    }

    @Test
    fun `only the release check, the two translators, the assistant, the proxy features and lyrics open a connection themselves`() {
        val openers = sources().filter { (_, source) -> NETWORK.containsMatchIn(split(source).second) }
            .map { it.first }.filter { it != FIREBASE_HEADER }.toSortedSet()
        assertEquals(
            "The README says the extension goes online itself only to ask GitHub for the newest " +
                "release, to send text the person turned on to Google's translate or the AI service they set " +
                "up, for Ask assistant to send the messages they picked to the service they set up for it, for Free proxies to download a proxy list and time a connect to each proxy, for V2Ray-style " +
                "servers to reach the person's own servers, and for Lyrics to look a song up on lrclib.net. " +
                "These files open connections",
            (TRANSPORTS + TUNNELS + VIDEO_STREAM).toSortedSet(),
            openers,
        )
    }

    @Test
    fun `the video stream for another player listens on the phone itself and nowhere else`() {
        val code = split(sources().single { it.first == VIDEO_STREAM }.second).second
        assertEquals("the stream opens one listening socket", 1, Regex("""new ServerSocket\s*\(""").findAll(code).count())
        assertTrue("the socket is made on 127.0.0.1, on a port the system picks",
            Regex("""new ServerSocket\s*\(\s*0\s*,\s*\w+\s*,\s*InetAddress\.getByAddress\s*\(\s*new byte\s*\[\s*]\s*\{\s*127\s*,\s*0\s*,\s*0\s*,\s*1\s*}\s*\)\s*\)""")
                .containsMatchIn(code))
        assertFalse("nothing binds the socket again somewhere else", Regex("""\.bind\s*\(""").containsMatchIn(code))
        assertFalse("the stream never connects out", Regex("""new Socket\s*\(|openConnection\s*\(""").containsMatchIn(code))
    }

    @Test
    fun `the V2Ray-style local proxy listens on the phone itself and nowhere else`() {
        val code = split(sources().single { it.first == V2RAY_SERVER }.second).second
        assertEquals("the local proxy binds once", 1, Regex("""\.bind\s*\(""").findAll(code).count())
        assertTrue("the local proxy binds 127.0.0.1",
            Regex("""\.bind\s*\(\s*new InetSocketAddress\s*\(\s*InetAddress\.getByAddress\s*\(\s*new byte\s*\[\s*]\s*\{\s*127\s*,\s*0\s*,\s*0\s*,\s*1\s*}\s*\)""")
                .containsMatchIn(code))
        assertTrue("a ServerSocket made with a port binds at once, to every address", !Regex("""new ServerSocket\s*\(\s*[^)\s]""").containsMatchIn(code))
    }

    @Test
    fun `every transport refuses a redirect, so text and a key never follow one to another host`() {
        for (path in TRANSPORTS) {
            val code = split(sources().single { it.first == path }.second).second
            assertTrue("$path follows redirects", NO_REDIRECTS.containsMatchIn(code))
        }
    }

    @Test
    fun `Firebase certificate repair only reads the existing connection and never starts a request`() {
        val code = split(sources().single { it.first == FIREBASE_HEADER }.second).second
        assertFalse("the certificate helper starts network work", HEADER_NETWORK.containsMatchIn(code))
        assertEquals("the existing Firebase connection must only be read for public request scope",
            setOf("getURL", "getRequestProperty"),
            Regex("""\bconnection\.([A-Za-z_][A-Za-z0-9_]*)\s*\(""").findAll(code).map { it.groupValues[1] }.toSet())
    }

    @Test
    fun `the release check asks api github com and nothing else`() {
        val check = sources().single { it.first == RELEASE_CHECK }.second
        val hosts = split(check).first.flatMap { literal -> URL.findAll(literal).map { it.groupValues[1] }.toList() }
        assertEquals(listOf("api.github.com"), hosts)
    }

    @Test
    fun `the outside translator talks to Google's translate and nothing else`() {
        val translator = sources().single { it.first == TRANSLATOR }.second
        val hosts = split(translator).first.flatMap { literal -> URL.findAll(literal).map { it.groupValues[1] }.toList() }
        assertEquals(listOf("translate.googleapis.com"), hosts)
    }

    @Test
    fun `the AI translator names only its default address`() {
        val translator = sources().single { it.first == AI_TRANSLATOR }.second
        val hosts = split(translator).first.flatMap { literal -> URL.findAll(literal).map { it.groupValues[1] }.toList() }
        assertEquals(listOf("api.openai.com"), hosts)
    }

    @Test
    fun `the assistant names no address at all`() {
        val client = sources().filter { it.first == ASSISTANT || it.first.contains("/Assistant") }
        assertTrue("the assistant's files moved", client.any { it.first == ASSISTANT } && client.size >= 5)
        val hosts = client.flatMap { split(it.second).first }
            .flatMap { literal -> URL.findAll(literal).map { it.groupValues[1] }.toList() }
        assertEquals(emptyList<String>(), hosts)
    }

    @Test
    fun `the free proxy finder downloads its lists from GitHub's raw files and jsDelivr over https only`() {
        val finder = sources().single { it.first == FREE_PROXIES }.second
        val literals = split(finder).first
        val hosts = literals.flatMap { literal -> URL.findAll(literal).map { it.groupValues[1] }.toList() }.toSet()
        assertEquals(setOf("raw.githubusercontent.com", "cdn.jsdelivr.net"), hosts)
        assertFalse("a list address isn't https", literals.any { it.startsWith("http://") })
    }

    @Test
    fun `lyrics come from lrclib net over https and name the app with its GitHub page`() {
        val literals = split(sources().single { it.first == LYRICS }.second).first
        val hosts = literals.flatMap { literal -> URL.findAll(literal).map { it.groupValues[1] }.toList() }.toSet()
        assertEquals(setOf("lrclib.net", "github.com"), hosts)
        assertFalse("a lyrics address isn't https", literals.any { it.contains("http://") })
    }

    @Test
    fun `a sentence that ends in https colon slash slash names no host`() {
        // The translator's refusal "The address has to start with https://." read as the host "." once.
        assertEquals(emptyList<String>(), URL.findAll("The address has to start with https://.").map { it.groupValues[1] }.toList())
        assertEquals(listOf("example.org"), URL.findAll("see https://example.org.").map { it.groupValues[1] }.toList())
    }

    @Test
    fun `strings and code are read apart`() {
        val (literals, code) = split(
            "String a = \"https://example.org/x\"; // HttpURLConnection\n" +
                "/* Socket */ char c = '\"'; String d = \"new Socket(\";"
        )
        assertEquals(listOf("https://example.org/x", "new Socket("), literals)
        assertFalse("a comment or a string was read as code: $code", NETWORK.containsMatchIn(code))
    }

    /** Every Java source file under an extension's `src/main`, by path from the repository root. */
    private fun sources(): List<Pair<String, String>> {
        val repo = if (File("src/main/kotlin").isDirectory) File("..") else File(".")
        val extensions = File(repo, "extensions")
        assertTrue("could not find the extension sources from ${File(".").absolutePath}", extensions.isDirectory)
        return extensions.walkTopDown()
            .filter { it.isFile && it.extension == "java" && "/src/main/" in it.invariantSeparatorsPath }
            .map { it.relativeTo(repo).invariantSeparatorsPath to it.readText() }
            .sortedBy { it.first }
            .toList()
    }

    /** The string literals of [source], and its code with comments and literals taken out. */
    private fun split(source: String): Pair<List<String>, String> {
        val literals = mutableListOf<String>()
        val code = StringBuilder()
        var i = 0
        while (i < source.length) {
            when {
                source.startsWith("//", i) -> i = source.indexOf('\n', i).let { if (it < 0) source.length else it }
                source.startsWith("/*", i) -> i = source.indexOf("*/", i + 2).let { if (it < 0) source.length else it + 2 }
                source.startsWith("\"\"\"", i) -> {
                    val end = source.indexOf("\"\"\"", i + 3).let { if (it < 0) source.length else it }
                    literals += source.substring(i + 3, end)
                    i = end + 3
                }
                source[i] == '"' || source[i] == '\'' -> {
                    val quote = source[i]
                    var j = i + 1
                    while (j < source.length && source[j] != quote) j += if (source[j] == '\\') 2 else 1
                    if (quote == '"') literals += source.substring(i + 1, minOf(j, source.length))
                    code.append(' ')
                    i = j + 1
                }
                else -> code.append(source[i++])
            }
        }
        return literals to code.toString()
    }

    private companion object {
        /**
         * The hosts the README's Privacy section names. 127.0.0.1 is where Disable analytics sends
         * Telegram's event logs: the phone itself, on a port nothing listens on.
         * translate.googleapis.com is Translate with an outside service, and api.openai.com is the
         * AI service's address until the person types another (the one they type isn't in the code).
         * ko-fi.com is the Support HushTelegram row, opened in the browser. raw.githubusercontent.com
         * and cdn.jsdelivr.net are where Free proxies downloads its public proxy lists. lrclib.net is
         * where Lyrics looks a song up. t.me is the channel page Open on the web opens in the browser.
         * telegram.org is Telegram's own help page that If your account gets suspended opens in the
         * browser.
         */
        val ALLOWED_HOSTS = setOf("github.com", "api.github.com", "gitlab.com", "www.gnu.org", "127.0.0.1",
            "translate.googleapis.com", "api.openai.com", "ko-fi.com", "raw.githubusercontent.com", "cdn.jsdelivr.net",
            "lrclib.net", "t.me", "telegram.org")
        const val RELEASE_CHECK =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/settings/ReleaseCheck.java"
        const val FIREBASE_HEADER =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/FirebasePush.java"
        val TRANSPORTS = listOf(
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/settings/ReleaseTransport.java",
            TRANSLATOR,
            AI_TRANSLATOR,
            ASSISTANT,
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/FreeProxyTransport.java",
            LYRICS,
        )
        /**
         * V2Ray-style servers: the dialer reaches the servers in the person's own links, and the
         * local proxy Telegram connects to listens on 127.0.0.1. Neither speaks HTTP, so neither is a
         * transport that could follow a redirect.
         */
        val TUNNELS = listOf(
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/V2RayDialer.java",
            V2RAY_SERVER,
        )
        const val V2RAY_SERVER =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/V2RayServer.java"
        /** Play videos in another app: listens on 127.0.0.1 for the player and never goes online itself. */
        const val VIDEO_STREAM =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/VideoStreamServer.java"
        const val TRANSLATOR =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/GoogleTranslate.java"
        const val AI_TRANSLATOR =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/AiTranslate.java"
        /** Ask assistant: the address is whatever the person types, and there's none in the code. */
        const val ASSISTANT =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/AssistantClient.java"
        const val LYRICS =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/LyricsSource.java"
        const val FREE_PROXIES =
            "extensions/telegram/src/main/java/app/hushtelegram/extension/telegram/misc/FreeProxies.java"
        /** A host starts and ends with a letter or digit, so a sentence that ends in `https://.` names none. */
        val URL = Regex("""(?:https?|wss?)://([A-Za-z0-9](?:[A-Za-z0-9.-]*[A-Za-z0-9])?)""")
        val NO_REDIRECTS = Regex("""\bsetInstanceFollowRedirects\s*\(\s*false\s*\)""")
        val NETWORK = Regex(
            """\b(?:HttpURLConnection|HttpsURLConnection|URLConnection|openConnection|Socket|SSLSocket|""" +
                """OkHttpClient|WebSocket|DatagramSocket)\b"""
        )
        val HEADER_NETWORK = Regex(
            """\b(?:HttpURLConnection|HttpsURLConnection|openConnection|connect|getInputStream|getOutputStream|""" +
                """getErrorStream|getResponseCode|getContent|Socket|SSLSocket|OkHttpClient|WebSocket|DatagramSocket)\b"""
        )
    }
}
