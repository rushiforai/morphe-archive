/*
 * Forked from https://github.com/SysAdminDoc/Hushfacebook at c15d4f79 (GPL-3.0),
 * modified for HushThreads (Threads), 2026.
 *
 * Modified for Hushfacebook (Facebook), 2026.
 * Copyright 2026 Hushfeed contributors
 * https://github.com/SysAdminDoc/hushfeed
 */
package app.morphe

import com.google.gson.JsonParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The generated patch list against the patches the sources declare. Morphe Manager reads the
 * list, so a patch missing from it can't be picked, and a name left behind offers a patch that
 * isn't in the bundle.
 */
class PatchListNamesTest {
    /**
     * Every name a patch declares, and how many patches were found declaring one.
     *
     * <p>The bracket is walked from the factory to the parenthesis that closes its argument list,
     * so `description` before `name`, a KDoc block between them and a one-line call all read, and
     * the count is returned so a factory whose name wasn't found fails rather than going missing.
     */
    private fun namesIn(source: String): Pair<List<String>, Int> {
        val names = mutableListOf<String>()
        var factories = 0
        var at = 0
        while (true) {
            val factory = FACTORY.find(source, at) ?: break
            at = factory.range.last + 1
            factories++
            val open = factory.range.last
            val close = closingBracket(source, open)
            if (close < 0) continue
            NAME.find(source.substring(open, close))?.let { match ->
                // A name passed as a constant is the same file's `const val`. One that isn't found
                // stays out, so the factory counts as nameless and the test says so.
                val name = match.groups[1]?.value
                    ?: Regex("""\bconst\s+val\s+${Regex.escape(match.groupValues[2])}\s*=\s*"([^"]+)"""")
                        .find(source)?.groupValues?.get(1)
                name?.let(names::add)
            }
        }
        return names to factories
    }

    /** The parenthesis closing the one at [open], skipping literals and comments. */
    private fun closingBracket(source: String, open: Int): Int {
        var depth = 0
        var at = open
        while (at < source.length) {
            val c = source[at]
            when {
                c == '/' && source.startsWith("//", at) -> {
                    val end = source.indexOf('\n', at)
                    at = if (end < 0) source.length else end
                }
                c == '/' && source.startsWith("/*", at) -> {
                    val end = source.indexOf("*/", at + 2)
                    at = if (end < 0) source.length else end + 1
                }
                c == '"' || c == '\'' -> {
                    at++
                    while (at < source.length) {
                        if (source[at] == '\\') at++ else if (source[at] == c) break
                        at++
                    }
                }
                c == '(' -> depth++
                c == ')' -> if (--depth == 0) return at
            }
            at++
        }
        return -1
    }

    private fun patchSources(): List<String> {
        val root = File("src/main/kotlin").takeIf { it.isDirectory }
            ?: File("patches/src/main/kotlin")
        assertTrue("could not find the patch sources from ${File(".").absolutePath}",
            root.isDirectory)
        return root.walkTopDown().filter { it.extension == "kt" }.map { it.readText() }.toList()
    }

    /** The names in the generated catalog shipped beside the bundle. */
    private fun shippedPatchNames(): List<String> {
        val catalog = File("../patches-list.json").takeIf { it.isFile }
            ?: File("patches-list.json")
        assertTrue("could not find the patch list from ${File(".").absolutePath}", catalog.isFile)
        return JsonParser.parseString(catalog.readText()).asJsonObject.getAsJsonArray("patches")
            .map { it.asJsonObject.get("name").asString }
    }

    @Test
    fun `the generated patch list names the patches the sources declare`() {
        var factories = 0
        val declared = mutableSetOf<String>()
        patchSources().forEach { source ->
            val (names, count) = namesIn(source)
            declared += names
            factories += count
            assertEquals("a patch factory declares no name, so nothing can look it up",
                count, names.size)
        }
        assertTrue("the scan found no patches", factories >= 5)
        assertEquals(
            "the generated patch list and patch sources name different patches",
            declared.sorted(),
            shippedPatchNames().sorted(),
        )
    }

    private companion object {
        val FACTORY = Regex("""\b(?:bytecodePatch|resourcePatch|rawResourcePatch)\s*\(""")
        val NAME = Regex("""(?:^|[(,\s])name\s*=\s*(?:"([^"]+)"|([A-Za-z_][A-Za-z0-9_]*))""")
    }
}
