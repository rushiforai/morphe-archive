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
 * Every Kotlin file in the patch tree opens with a notice saying where it came from.
 *
 * <p>The extension module holds the same rule for its Java. CONTRIBUTING requires a
 * `Forked from:` URL on source derived from another project and requires an existing notice to
 * survive a file being modified or moved, and on 2026-09-15 two files in this tree were found to
 * have been imported with a ReVanced notice and to have lost it since. Morphe's DMCA notice took
 * 702 repositories off GitHub over attribution, so it is a gate rather than a paragraph.
 *
 * <p>The wording is not policed, only its presence and its position: a notice below the imports
 * is one a reader opening the file does not see.
 */
class SourceNoticeTest {
    /**
     * A leading comment carrying one of these is a notice. The URL forms matter: some files open
     * with a credit and an upstream link and no keyword at all, which says where the code came
     * from better than the word "Copyright" on its own does.
     */
    private val originMarkers = listOf(
        "Forked from", "Adapted from", "Copyright", "SPDX-FileCopyrightText",
        "https://github.com/", "https://gitlab.com/",
    )

    /** Below this the scan has stopped finding the tree and the case proves nothing. */
    private val fewestCredibleSources = 15

    @Test
    fun everyPatchSourceSaysWhereItCameFrom() {
        val sources = patchSources()
        assertTrue(
            "only ${sources.size} sources were found, so this case proves nothing",
            sources.size >= fewestCredibleSources,
        )

        val bare = sources.filter { !hasLeadingNotice(it.readText()) }
            .map { it.path.replace('\\', '/').substringAfter("/app/morphe/") }

        assertEquals(
            "these patch sources ship with no word of where they came from. A file derived from " +
                "another project needs a Forked from: URL, and one written here needs the " +
                "HushTumblr notice. If you are moving a file, its old notice moves with it: $bare",
            emptyList<String>(),
            bare,
        )
    }

    /** Whether the file opens with a comment that names an origin. */
    internal fun hasLeadingNotice(source: String): Boolean {
        val text = source.replace("\r\n", "\n").trimStart()
        val comment = when {
            text.startsWith("/*") -> text.substringBefore("*/")
            text.startsWith("//") -> text.lineSequence().takeWhile { it.trimStart().startsWith("//") }
                .joinToString("\n")
            else -> return false
        }
        return originMarkers.any { comment.contains(it) }
    }

    private fun patchSources(): List<File> {
        val root = File(RepoFiles.root, "patches/src/main/kotlin")
        assertTrue("no patch source tree was found under ${RepoFiles.root}", root.isDirectory)
        return root.walkTopDown().filter { it.isFile && it.extension == "kt" }.sortedBy { it.path }.toList()
    }
}
