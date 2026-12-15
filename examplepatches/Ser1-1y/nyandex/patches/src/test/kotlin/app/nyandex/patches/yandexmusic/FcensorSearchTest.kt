/*
 * Copyright 2026 Nyandex contributors.
 *
 * Nyandex: Yandex Music patches for Morphe Patcher.
 * Licensed under the GNU General Public License v3.0; see LICENSE and NOTICE.
 */

package app.nyandex.patches.yandexmusic

import java.io.File
import java.net.URLClassLoader
import javax.tools.ToolProvider
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** Unit tests of the search rules of the F_ckCensor extension, compiled from its source like [LrcLibCoreTest]. */
class FcensorSearchTest {
    private val rules: Class<*> by lazy { compileRules() }

    private fun call(name: String, vararg arguments: Any?): Any? {
        val method = rules.declaredMethods.single { it.name == name && it.parameterCount == arguments.size }
        method.isAccessible = true
        return method.invoke(null, *arguments)
    }

    private fun kinds(vararg query: Pair<String, String>) = (call("kinds", mapOf(*query)) as Set<*>).toList()

    @Test
    fun `text is compared without case, punctuation and the letter ё`() {
        assertEquals("елка feat face", call("normalize", "  Ёлка (feat. FACE) "))
        assertEquals("", call("normalize", "?!"))
        assertEquals("", call("normalize", null))
    }

    @Test
    fun `every word of the query must be in the text`() {
        assertTrue(call("matches", "бургер face hate love", "face бургер") as Boolean)
        assertFalse(call("matches", "бургер face hate love", "face пицца") as Boolean)
    }

    @Test
    fun `only the kinds the request asks for are added`() {
        val all = listOf("artist", "track", "album")
        val mixed = "type" to "track,album,artist,playlist,podcast,podcast-episode"
        assertEquals(all, kinds("type" to "all"))
        assertEquals(all, kinds(mixed))
        assertEquals(all, kinds(mixed, "filter" to "top"), "The default filter is the mixed results")
        assertEquals(listOf("artist"), kinds(mixed, "filter" to "artist"))
        assertEquals(listOf("track"), kinds("type" to "all", "filter" to "track"))
        assertEquals(listOf("artist"), kinds("type" to "artist"))
        assertEquals(listOf("track"), kinds("type" to "track"))
        assertEquals(emptyList(), kinds("type" to "track", "filter" to "artist"))
        listOf("playlist", "podcast", "book", "something-new").forEach { filter ->
            assertEquals(emptyList(), kinds("type" to "all", "filter" to filter), filter)
        }
        assertEquals(emptyList(), kinds(), "A request without a type is not known")
    }

    @Test
    fun `other sections get nothing and an artist's search gets no artists`() {
        listOf("kids", "podcasts", "concerts").forEach { section ->
            assertEquals(emptyList(), kinds("type" to "all", "contentType" to section), section)
        }
        assertEquals(listOf("track", "album"), kinds("type" to "all", "artistId" to "5330511"))
    }

    @Test
    fun `artists need an id of the catalog`() {
        assertTrue(call("isCatalogId", "5330511") as Boolean)
        listOf(null, "", "0", "null", "-1", "600000001000046").forEach {
            assertFalse(call("isCatalogId", it) as Boolean, "$it")
        }
    }

    private fun compileRules(): Class<*> {
        val root = generateSequence(File("").absoluteFile) { it.parentFile }
            .first { File(it, "extensions/fcensor").isDirectory }
        val source = File(
            root,
            "extensions/fcensor/src/main/java/app/nyandex/extension/yandexmusic/fcensor/FcensorSearch.java",
        )
        val output = createTempDirectory("fcensor-search").toFile()
        val result = ToolProvider.getSystemJavaCompiler()
            .run(null, null, null, "-d", output.path, "--release", "17", source.path)
        assertEquals(0, result, "FcensorSearch.java did not compile")
        return URLClassLoader(arrayOf(output.toURI().toURL()), javaClass.classLoader)
            .loadClass("app.nyandex.extension.yandexmusic.fcensor.FcensorSearch")
    }
}
