/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic

import com.sun.net.httpserver.HttpServer
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.lang.reflect.AccessibleObject
import java.net.InetSocketAddress
import java.net.URLClassLoader
import java.net.URLDecoder
import java.util.concurrent.CopyOnWriteArrayList
import java.util.concurrent.Executors
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit
import javax.tools.ToolProvider
import kotlin.io.path.createTempDirectory
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

/**
 * The background fill of the track details the F_ckCensor search and tab need. The extension is
 * compiled from its source against small Android stubs, with the catalog's address replaced by a
 * local server's and with shorter delays. Every [App] is one start of the app.
 */
class FcensorCatalogTest {
    private val files = createTempDirectory("fcensor-files").toFile()
    private val details = File(files, "nyandex-fcensor-tracks.json")

    /** The ids of every catalog request. */
    private val requests = CopyOnWriteArrayList<List<String>>()

    /** The number of the request that gets an error, counted from 1. */
    @Volatile
    private var failing = 0
    private val executor = Executors.newCachedThreadPool()
    private val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0).apply {
        executor = this@FcensorCatalogTest.executor
        createContext("/tracks") { exchange ->
            val body = URLDecoder.decode(exchange.requestBody.readBytes().decodeToString(), "UTF-8")
            val ids = body.removePrefix("track-ids=").split(",")
            requests += ids
            val failed = requests.size == failing
            val answer = JSONObject().put("result", JSONArray(ids.map(::catalogTrack))).toString().encodeToByteArray()
            exchange.sendResponseHeaders(if (failed) 500 else 200, answer.size.toLong())
            exchange.responseBody.use { it.write(answer) }
        }
        start()
    }

    private fun catalogTrack(id: String) = JSONObject()
        .put("id", id)
        .put("title", if (id == REMOVED) "Фобия" else "Песня $id")
        .put("available", id != REMOVED)
        .put("artists", JSONArray().put(JSONObject().put("id", 77).put("name", if (id == REMOVED) "Кишлак" else "Другой")))

    /** The list as an earlier start saved it: only ids, like most of the real list. */
    private fun saveList(ids: Iterable<Int>) {
        val urls = JSONObject()
        ids.forEach { urls.put("$it", "https://example.invalid/$it.mp3") }
        File(files, "nyandex-fcensor.json").writeText(JSONObject().put("replacements", urls).toString())
    }

    @AfterTest
    fun stop() {
        server.stop(0)
        executor.shutdownNow()
        files.deleteRecursively()
    }

    private inner class App(quietMs: Long = 3_600_000, pauseMs: Long = 1, start: Boolean = true) {
        private val loader = URLClassLoader(
            arrayOf(compile(server.address.port, quietMs, pauseMs).toURI().toURL()),
            FcensorCatalogTest::class.java.classLoader,
        )
        val context: Any = type("android.content.Context").getConstructor(File::class.java).newInstance(files)

        init {
            if (start) start()
        }

        fun start() {
            call("Fcensor", "install", context, "")
        }

        private fun type(name: String) =
            loader.loadClass(if (name.startsWith("android.")) name else "app.nyandex.extension.yandexmusic.fcensor.$name")

        fun call(type: String, name: String, vararg arguments: Any?): Any? = type(type).declaredMethods
            .single { it.name == name && it.parameterCount == arguments.size }.open().invoke(null, *arguments)

        fun network(name: String, value: Boolean) {
            val manager = context.javaClass.getField("connectivity").get(context)
            manager.javaClass.getField(name).set(manager, value)
        }

        @Suppress("UNCHECKED_CAST")
        val preferences: MutableMap<String, Any>
            get() {
                val preferences = context.javaClass.getField("preferences").get(context)
                return preferences.javaClass.getField("values").get(preferences) as MutableMap<String, Any>
            }

        fun fillQuietly() = call("FcensorCatalog", "fillQuietly") as Boolean

        @Suppress("UNCHECKED_CAST")
        fun fill() = call("FcensorCatalog", "fill", true) as Future<Boolean>

        fun description() = (call("FcensorCatalog", "album") as JSONObject?)?.getString("description")

        /** Ids of the songs the app's search gets for a query. */
        fun found(query: String): List<String> {
            val index = call("FcensorApi", "searchIndex")!!
            val entries = index.javaClass.getDeclaredField("entries").open().get(index) as List<*>
            return entries.filterNotNull().filter { entry ->
                call("FcensorSearch", "matches", entry.javaClass.getDeclaredField("key").open().get(entry), query) as Boolean
            }.map { it.javaClass.getDeclaredField("id").open().get(it) as String }
        }
    }

    @Test
    fun `a start without the tab fills the details and the search finds the song`() {
        saveList(1001..1600)
        val app = App(quietMs = 3_000)
        assertEquals(emptyList(), app.found("фобия кишлак"), "There are no details yet")
        assertEquals(0, requests.size, "A search must not ask the catalog")

        waitFor("the file") { details.isFile }
        waitFor("the song") { app.found("фобия кишлак") == listOf(REMOVED) }
        assertEquals(listOf(250, 250, 100), requests.map { it.size })
        assertEquals("Удалено: 1, изменено: 599", app.description())
        assertEquals(0, posts(app), "The fill must not touch the screen")
    }

    @Test
    fun `after an error the fill waits for the next start and goes on there`() {
        saveList(1001..1600)
        failing = 2
        val first = App()
        assertFalse(first.fillQuietly())
        assertEquals(2, requests.size)
        assertFalse(first.fillQuietly())
        assertEquals(2, requests.size, "The same start must not try again")

        assertFalse(App().fillQuietly())
        assertEquals(listOf(250, 250, 250, 100), requests.map { it.size })
        assertEquals((1001..1600).map(Int::toString).toSet(), (requests[0] + requests[2] + requests[3]).toSet())
        assertEquals(listOf(REMOVED), App().found("фобия"))
    }

    @Test
    fun `only new tracks and old details are asked for`() {
        saveList(1001..1300)
        App().fillQuietly()
        assertEquals(2, requests.size)

        assertFalse(App().fillQuietly())
        assertEquals(2, requests.size, "A fresh file needs no request")

        saveList(1001..1301)
        App().fillQuietly()
        assertEquals(listOf("1301"), requests.last())
        assertEquals(3, requests.size)

        val saved = JSONObject(details.readText())
        details.writeText(saved.put("fetchedAt", System.currentTimeMillis() - 8L * 24 * 60 * 60 * 1000).toString())
        App().fillQuietly()
        assertEquals(301, requests.drop(3).sumOf { it.size }, "Details older than a week are loaded again")
        App().fillQuietly()
        assertEquals(5, requests.size)
    }

    @Test
    fun `a tap joins the running fill and ends its pauses`() {
        saveList(1001..1600)
        val app = App(pauseMs = 600_000)
        val background = executor.submit<Boolean> { app.fillQuietly() }
        waitFor("the first request") { requests.size == 1 }

        val tap = app.fill()
        assertSame(tap, app.fill(), "A second tap starts nothing")
        assertTrue(tap.get(20, TimeUnit.SECONDS))
        background.get(20, TimeUnit.SECONDS)
        assertEquals(listOf(250, 250, 100), requests.map { it.size }, "Every track is asked for once")
    }

    @Test
    fun `a tap opens the album during a fill`() {
        saveList(1001..1600)
        val first = App(pauseMs = 600_000)
        executor.submit { first.fillQuietly() }
        waitFor("the first request") { requests.size == 1 }
        first.call("FcensorTab", "open")
        waitFor("the message and the album") { posts(first) == 2 }
        assertEquals("Удалено: 1, изменено: 599", first.description(), "The first album has every track")

        // With old details the album does not wait for the new ones.
        details.writeText(JSONObject(details.readText()).put("fetchedAt", 1L).toString())
        val later = App(pauseMs = 600_000)
        executor.submit { later.fillQuietly() }
        waitFor("the first request") { requests.size == 4 }
        later.call("FcensorTab", "open")
        waitFor("the album") { posts(later) == 1 }
        waitFor("the rest") { requests.size == 6 }
    }

    @Test
    fun `an unmetered network is preferred for a day`() {
        saveList(1001..1010)
        val app = App()
        app.network("connected", false)
        assertTrue(app.fillQuietly(), "Without a network the fill is for later")
        app.network("connected", true)
        app.network("metered", true)
        assertTrue(app.fillQuietly())
        assertTrue(app.fillQuietly())
        assertEquals(0, requests.size)

        val key = app.preferences.keys.single()
        app.preferences[key] = System.currentTimeMillis() - 25L * 60 * 60 * 1000
        assertFalse(app.fillQuietly())
        assertEquals(1, requests.size)
        assertNull(app.preferences[key], "The next wait starts anew")
    }

    @Test
    fun `nothing is loaded while F_ckCensor is off`() {
        saveList(1001..1010)
        val app = App(start = false)
        app.preferences["fcensor_enabled"] = false
        app.start()
        assertFalse(app.fillQuietly())
        assertEquals(0, requests.size)
    }

    /** How often the extension asked the main thread to show a message or open the album. */
    private fun posts(app: App): Int {
        val handler = app.context.javaClass.classLoader.loadClass("android.os.Handler")
        return (handler.getField("POSTED").get(null) as List<*>).size
    }

    private fun waitFor(what: String, condition: () -> Boolean) {
        val end = System.nanoTime() + TimeUnit.SECONDS.toNanos(20)
        while (!condition()) {
            assertTrue(System.nanoTime() < end, "Waited too long for $what")
            Thread.sleep(20)
        }
    }

    private fun compile(port: Int, quietMs: Long, pauseMs: Long): File {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "extensions/fcensor").isDirectory }
        val output = File(files, "classes-$quietMs-$pauseMs")
        if (output.isDirectory) return output
        val replaced = mapOf(
            "Fcensor.java" to listOf(
                Regex("""(String LIST_URL =\s*)"[^"]+"""") to "$1\"http://127.0.0.1:$port/list\"",
                Regex("""(long QUIET_MS = )[^;]+""") to "$1${quietMs}L",
            ),
            "FcensorCatalog.java" to listOf(
                Regex("""(String TRACKS_URL =\s*)"[^"]+"""") to "$1\"http://127.0.0.1:$port/tracks\"",
                Regex("""(long PAUSE_MS = )[^;]+""") to "$1${pauseMs}L",
            ),
        )
        val sources = File(root, "extensions/fcensor/src/main/java").walk().filter { it.extension == "java" }.map { source ->
            val text = replaced[source.name].orEmpty().fold(source.readText()) { text, (pattern, value) ->
                assertEquals(1, pattern.findAll(text).count(), "${pattern.pattern} in ${source.name}")
                pattern.replace(text, value)
            }
            File(files, "source-$quietMs-$pauseMs/${source.name}").apply {
                parentFile.mkdirs()
                writeText(text)
            }.path
        }.toList()
        val stubs = File(root, "patches/src/test/resources/fcensor-stubs").walk().filter { it.extension == "java" }.map { it.path }
        val result = ToolProvider.getSystemJavaCompiler().run(
            null, null, null,
            "-d", output.path, "--release", "17", "-nowarn", "-classpath", System.getProperty("java.class.path"),
            *(sources + stubs).toTypedArray(),
        )
        assertEquals(0, result, "The F_ckCensor extension did not compile")
        return output
    }

    private fun <T : AccessibleObject> T.open() = apply { isAccessible = true }

    private companion object {
        /** A track the catalog no longer plays, and for which the list has no title. */
        const val REMOVED = "1207"
    }
}
