/*
 * Forked from https://github.com/SysAdminDoc/HushPinterest at debdac4 (GPL-3.0),
 * modified for HushTumblr (Tumblr), 2026.
 *
 * Forked from https://github.com/SysAdminDoc/HushTelegram at 8c54a1d (GPL-3.0),
 * modified for HushPinterest (Pinterest), 2026.
 *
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
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Every name Tumblr's R8 build made up for one release, written into this repository as though
 * it were the name of something.
 *
 * <p>R8 moves most of Tumblr's code into short classes with no package at all (`Lny7;` builds
 * Firebase's request headers in 46.5.0.109, `Lmjk;` and `Lr1a;` are what it answers), into short
 * top-level packages, and renames some classes it leaves in a package down to one, two or three
 * letters (`Lcom/google/android/engage/service/c;`). Views a layout names, activities,
 * services and a few deserializers keep their names. A patch that writes one of these short,
 * renamed-per-build class names down applies on the build it was written against and fails, or
 * does the wrong thing, on the next one. The patches here resolve such classes while patching
 * instead, from anchors R8 keeps: kept class and method names, string literals and method shapes
 * (see the fingerprints beside each patch).
 *
 * <p>R8's renamed classes are one to three characters, and so are countless real identifiers in
 * this codebase (`id`, `it`, a loop index), so this test guards only the class-descriptor shapes
 * above. Those are distinctive (the `L...;` form appears in bytecode-reference strings, not prose)
 * and the only ones a patch here would ever need to hardcode.
 *
 * <p>What is here today is recorded in `obfuscated-identities.txt`, one `path|descriptor` per line,
 * so that the list can only shrink: a descriptor that turns up and is not in it fails this test,
 * and so does a line in it that no longer matches anything, so the record stays the truth.
 * Comments are not read, so a note naming what a build called something is fine.
 */
class ObfuscatedIdentityTest {
    @Test
    fun `a short renamed com-tumblr class is inventoried`() {
        assertEquals(setOf("Lcom/tumblr/ui/ue;"), identitiesIn("""definingClass = "Lcom/tumblr/ui/ue;""""))
        assertEquals(setOf("Lcom/tumblr/z;"), identitiesIn("""returnType("Lcom/tumblr/z;")"""))
    }

    @Test
    fun `a short class with no package is inventoried`() {
        assertEquals(setOf("Lny7;"), identitiesIn("""definingClass = "Lny7;""""))
        assertEquals(setOf("Lmjk;"), identitiesIn("""returnType("Lmjk;")"""))
        assertEquals(setOf("Lr1a;"), identitiesIn("""val call = "Lr1a;->a()V""""))
    }

    @Test
    fun `a short top-level package is inventoried`() {
        assertEquals(setOf("Lxg/A;"), identitiesIn("""val type = "Lxg/A;""""))
        assertEquals(setOf("Lk12/e;"), identitiesIn("""val feed = "Lk12/e;""""))
        assertEquals(setOf("Lmr1/g0;"), identitiesIn("""val page = "Lmr1/g0;""""))
    }

    @Test
    fun `a short renamed AndroidX class is inventoried, an inner one too`() {
        // Kotlin writes the inner class's dollar escaped and Java plainly; both are the same name.
        assertEquals(setOf("Landroidx/recyclerview/widget/RecyclerView\$a0;"),
            identitiesIn("listOf(VIEW, \"Landroidx/recyclerview/widget/RecyclerView\\\$a0;\")"))
        assertEquals(setOf("Landroidx/recyclerview/widget/RecyclerView\$h;"),
            identitiesIn("\"Landroidx/recyclerview/widget/RecyclerView\$h;\""))
        assertEquals(setOf("Landroidx/compose/foundation/b;"), identitiesIn("\"Landroidx/compose/foundation/b;\""))
        assertTrue(identitiesIn("\"Landroidx/recyclerview/widget/RecyclerView;\"").isEmpty())
        assertTrue(identitiesIn("\"Landroidx/recyclerview/widget/RecyclerView\\\$ViewHolder;\"").isEmpty())
        assertTrue(identitiesIn("\"Landroidx/recyclerview/widget/RecyclerView\$LayoutParams;\"").isEmpty())
    }

    @Test
    fun `a kept, descriptive class name of any length is not`() {
        assertTrue(identitiesIn("""MAIN_ACTIVITY = "Lcom/tumblr/ui/activity/JumpoffActivity;"""").isEmpty())
        assertTrue(identitiesIn(""""Lcom/tumblr/App;"""").isEmpty())
        assertTrue(identitiesIn(""""Lcom/tumblr/CoreApp;"""").isEmpty())
        assertTrue(identitiesIn(""""Lio/reactivex/Single;"""").isEmpty())
        assertTrue(identitiesIn(""""Ljava/net/URL;"""").isEmpty())
        assertTrue(identitiesIn("""import java.util.List;""").isEmpty())
        assertTrue(identitiesIn(""""Ljava/util/List;"""").isEmpty())
    }

    @Test
    fun `no name one build made up is written down that the record does not already hold`() {
        val found = scan()
        val recorded = recorded()
        val added = found - recorded
        val gone = recorded - found
        assertTrue(
            "New class names one build's R8 run made up, written as identities. Anchor on what the " +
                "class is instead (a kept name, a string it carries, a call it makes), or record the " +
                "line with a reason:\n" + added.joinToString("\n"),
            added.isEmpty(),
        )
        assertTrue(
            "Recorded names that are no longer in the code. Delete these lines so the record keeps " +
                "saying what is left:\n" + gone.joinToString("\n"),
            gone.isEmpty(),
        )
    }

    private fun recorded(): Set<String> {
        val text = javaClass.getResourceAsStream("/obfuscated-identities.txt")
            ?.bufferedReader()?.readText().orEmpty()
        return text.lineSequence()
            .map { it.trim() }
            .filter { it.isNotEmpty() && !it.startsWith("#") }
            .toSet()
    }

    private fun scan(): Set<String> {
        val repo = RepoFiles.root
        val patches = File(repo, "patches/src/main/kotlin")
        val extension = File(repo, "extensions/tumblr/src/main/java")
        assertTrue("could not find the sources under $repo", patches.isDirectory && extension.isDirectory)

        val found = sortedSetOf<String>()
        for (root in listOf(patches, extension)) {
            root.walkTopDown().filter { it.extension == "kt" || it.extension == "java" }.forEach { file ->
                val path = file.relativeTo(repo).invariantSeparatorsPath
                file.readLines().forEach { raw ->
                    val line = raw.trim()
                    if (line.startsWith("*") || line.startsWith("//") || line.startsWith("/*")) return@forEach
                    identitiesIn(line).forEach { found.add("$path|$it") }
                }
            }
        }
        return found
    }

    private fun identitiesIn(line: String): Set<String> {
        val names = mutableSetOf<String>()
        UI_SHORT_CLASS.findAll(line).forEach { names.add(it.value) }
        TOP_LEVEL_SHORT_PACKAGE.findAll(line).forEach { names.add(it.value) }
        NO_PACKAGE_SHORT_CLASS.findAll(line).forEach { names.add(it.value) }
        ANDROIDX_SHORT_CLASS.findAll(line).forEach { names.add(it.value.replace("\\$", "$")) }
        return names - REAL_NAMES
    }

    private companion object {
        /** A class under com.tumblr that R8 renamed to one, two or three characters. */
        val UI_SHORT_CLASS = Regex("""Lcom/tumblr/(?:[A-Za-z0-9_]+/)*[A-Za-z][0-9A-Za-z_$]{0,2};""")

        /** A class in a short top-level package R8 made up, such as `Lxg/A;` or `Lk12/e;`. */
        val TOP_LEVEL_SHORT_PACKAGE = Regex("""L[a-z]{1,3}[0-9]{0,3}/[0-9A-Za-z_$]+;""")

        /**
         * A class R8 left in no package under a made-up name of two to four characters, such as
         * `Lny7;` or `Lmjk;`. The L has to start the descriptor, so a longer name ending in one
         * (`Ljava/util/List;`, `import java.util.List;`) doesn't count.
         */
        val NO_PACKAGE_SHORT_CLASS = Regex("""(?<![A-Za-z0-9_/$.])L[a-z][a-z0-9]{1,3};""")

        /**
         * An AndroidX class, or a class inside one, that R8 renamed to one to three characters
         * starting lowercase, such as `RecyclerView$a0` for the list's per-layout state. AndroidX
         * keeps the names of what it documents (`RecyclerView$ViewHolder`), and those start uppercase.
         * The dollar may be escaped, the way a Kotlin string writes it.
         */
        val ANDROIDX_SHORT_CLASS =
            Regex("""Landroidx/(?:[A-Za-z0-9_]+/)+(?:[A-Za-z0-9_]+(?:\\?\$[A-Za-z0-9_]+)*\\?\$)?[a-z][0-9a-z]{0,2};""")

        /**
         * Kept class names that happen to be short, so they are nobody's per-build invention. The
         * manifest names Tumblr's application class, and R8 never renames a class the manifest names.
         * A dashboard tab keeps its package and name from 47.4.1.100 through 47.6.0.109, and its
         * description prints its own field names (checked 2026-12-16).
         */
        val REAL_NAMES = setOf("Lcom/tumblr/App;", "Lcom/tumblr/tabs/Tab;")
    }
}
