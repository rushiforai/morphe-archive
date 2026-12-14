/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.patches.instagram

import app.zaxor.patches.instagram.shared.InstagramFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class InstagramPatchLogicTest {

    private fun locateRepoRoot(): File {
        var cur: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "patches-list.json").isFile) {
                return cur
            }
            cur = cur?.parentFile
        }
        error("Could not locate repository root")
    }

    @Test
    fun `Kotlin InstagramFeatureId and Java InstagramPatchFeature enum are 1-to-1 synced (250 features)`() {
        val root = locateRepoRoot()
        val javaEnum = File(root, "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramPatchFeature.java")
            .readText(Charsets.UTF_8)
        val javaIds = Regex(""""(ig_[a-z0-9_]+)"""").findAll(javaEnum).map { it.groupValues[1] }.toList()
        assertEquals(250, InstagramFeatureId.ALL.size, "Expected 250 Kotlin InstagramFeatureId constants")
        assertEquals(InstagramFeatureId.ALL, javaIds, "Kotlin InstagramFeatureId and Java InstagramPatchFeature must match 1:1")
    }

    @Test
    fun `Instagram extension uses zero raw uncached reflection`() {
        val root = locateRepoRoot()
        val rawRef = Regex("""\b(Class\.forName|getDeclaredField|getDeclaredMethod|getDeclaredConstructor)\s*\(""")
        val extDir = File(root, "extensions/instagram/src/main/java")
        val hits = extDir.walkTopDown()
            .filter { it.isFile && it.extension == "java" }
            .filter { rawRef.containsMatchIn(it.readText(Charsets.UTF_8)) }
            .map { it.name }
            .toList()
        assertEquals(emptyList(), hits, "Found raw reflection in Instagram extension: $hits")
    }

    @Test
    fun `Instagram patches directory defines exactly 250 uniquely named patches with zero X0R prefix`() {
        val root = locateRepoRoot()
        val dir = File(root, "patches/src/main/kotlin/app/zaxor/patches/instagram")
        val patchRegex = Regex("""val\s+[a-zA-Z0-9_]+\s*=\s*(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val names = dir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { patchRegex.findAll(it.readText(Charsets.UTF_8)).map { m -> m.groupValues[1].trim() } }
            .toList()
        assertEquals(250, names.size, "Expected 250 Instagram patches, found ${names.size}")
        assertEquals(names.size, names.map { it.lowercase() }.toSet().size, "Duplicate Instagram patch names detected")
        assertTrue(names.all { it.startsWith("Instagram ") }, "All Instagram patch names should be distinctively scoped")
        assertTrue(names.none { it.contains("X0R", ignoreCase = true) }, "Instagram Morphe patch names must not contain X0R prefix")
    }
}
