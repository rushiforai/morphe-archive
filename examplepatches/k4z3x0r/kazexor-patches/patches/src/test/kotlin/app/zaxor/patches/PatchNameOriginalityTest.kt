/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/test/kotlin/app/zaxor/patches/PatchNameOriginalityTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Permanent zero-collision & AuroraReflectCache regression guard

package app.zaxor.patches

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PatchNameOriginalityTest {

    private fun locateRepoRoot(): File {
        var cur: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "patches-list.json").isFile) {
                return cur
            }
            cur = cur?.parentFile
        }
        error("Could not locate repository root from user.dir=${System.getProperty("user.dir")}")
    }

    @Test
    fun `zero KazeXor patch names collide with any external repo patch name in FEATURE_GAP_MATRIX`() {
        val root = locateRepoRoot()
        val matrixText = File(root, "docs/FEATURE_GAP_MATRIX.json").readText(Charsets.UTF_8)
        val extNameRegex = Regex(""""external_patch_name"\s*:\s*"([^"]+)"""")
        val externalNames = extNameRegex.findAll(matrixText)
            .map { it.groupValues[1].trim().lowercase() }
            .toSet()
        assertTrue(externalNames.size >= 200, "Expected >= 200 external patch names in matrix, found ${externalNames.size}")

        val patchesDir = File(root, "patches/src/main/kotlin/app/zaxor/patches")
        val patchNameRegex = Regex("""val\s+[a-zA-Z0-9_]+\s*=\s*(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val collisions = mutableListOf<String>()
        val perAppNames = mutableMapOf<String, MutableList<String>>()

        patchesDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val rel = file.relativeTo(patchesDir).path.replace('\\', '/')
                val appKey = rel.substringBefore('/')
                val src = file.readText(Charsets.UTF_8)
                for (m in patchNameRegex.findAll(src)) {
                    val name = m.groupValues[1].trim()
                    perAppNames.getOrPut(appKey) { mutableListOf() }.add(name)
                    if (name.lowercase() in externalNames) {
                        collisions += "$appKey :: $name (${file.name})"
                    }
                }
            }

        assertEquals(
            emptyList(),
            collisions,
            "Found KazeXor patch names colliding with external community repos: $collisions",
        )
        for ((appKey, names) in perAppNames) {
            val dups = names.groupingBy { it }.eachCount().filterValues { it > 1 }
            assertEquals(emptyMap(), dups, "Duplicate intra-app patch names in $appKey: $dups")
        }
        val totalPatches = perAppNames.values.sumOf { it.size }
        assertEquals(280, totalPatches, "Expected 280 modular clean-room Studio & Feature patches across the 5-app KazeXor portfolio (Locket 65, Zalo 60, Google Maps 48, Google Photos 36, Netflix 71)")
    }

    @Test
    fun `Locket, Netflix, and Photos extensions use AuroraReflectCache with zero raw reflection`() {
        val root = locateRepoRoot()
        val rawReflectionRegex = Regex("""\b(Class\.forName|getDeclaredField|getDeclaredMethod|getDeclaredConstructor)\s*\(""")
        val tokenStripRegex = Regex(
            """"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*'|/\*[\s\S]*?\*/|//[^\n]*""",
        )
        val violations = mutableListOf<String>()
        for (app in listOf("locket", "maps", "netflix", "photos")) {
            val extMain = File(root, "extensions/$app/src/main/java")
            extMain.walkTopDown()
                .filter { it.isFile && it.extension == "java" }
                .forEach { f ->
                    val stripped = tokenStripRegex.replace(f.readText(Charsets.UTF_8)) { m ->
                        if (m.value.startsWith("/") || m.value.startsWith("//")) " " else m.value
                    }
                    if (rawReflectionRegex.containsMatchIn(stripped)) {
                        violations += f.relativeTo(root).path.replace('\\', '/')
                    }
                }
        }
        assertEquals(
            emptyList(),
            violations,
            "Raw uncached reflection found outside AuroraReflectCache: $violations",
        )
    }

    @Test
    fun `ChatAvatarCometPatch is high-register and D8-clobber safe without registerCount 16 cap`() {
        val root = locateRepoRoot()
        val src = File(root, "patches/src/main/kotlin/app/zaxor/patches/zalo/ChatAvatarCometPatch.kt").readText(Charsets.UTF_8)
        assertTrue(src.contains("->beginRowDraw(Landroid/view/View;)V"), "Must capture ChatRow view at onDraw entry")
        assertTrue(
            src.contains("->drawActiveRowAvatarAndRestore(Landroid/graphics/Canvas;)V"),
            "Must replace Canvas.restore() with 1-arg range invoke",
        )
        assertTrue(!src.contains("registerCount <= 16"), "Must not fail on registerCount > 16")
        assertTrue(!src.contains("registerCount in 4..16"), "Must not fail on drawAvatar registerCount > 16")
    }
}
