/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/test/kotlin/app/zaxor/patches/fblite/FbLitePatchLogicTest.kt
// Kotlin / JUnit 5 / Facebook Lite Kotlin <-> Java extension feature ID sync & zero-obfuscation guard

package app.zaxor.patches.fblite

import app.zaxor.patches.fblite.shared.FbLiteFeatureId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FbLitePatchLogicTest {

    private fun locateRepoRoot(): File {
        var cur: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "AGENTS.md").isFile) {
                return cur
            }
            cur = cur?.parentFile
        }
        error("Could not locate repository root from user.dir=${System.getProperty("user.dir")}")
    }

    @Test
    fun `FbLiteFeatureId matches FbLitePatchFeature enum 1-to-1`() {
        val root = locateRepoRoot()
        val javaEnum = File(root, "extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLitePatchFeature.java")
            .readText(Charsets.UTF_8)
        val javaIds = Regex(""""(fblite_[a-z0-9_]+)"""").findAll(javaEnum).map { it.groupValues[1] }.toList()
        assertEquals(50, FbLiteFeatureId.ALL.size, "Expected 50 Facebook Lite feature IDs")
        assertEquals(FbLiteFeatureId.ALL, javaIds, "Kotlin FbLiteFeatureId.ALL must match Java FbLitePatchFeature enum 1-to-1")
    }

    @Test
    fun `all Facebook Lite patches avoid hardcoded obfuscation and X0R prefixes`() {
        val root = locateRepoRoot()
        val dir = File(root, "patches/src/main/kotlin/app/zaxor/patches/fblite")
        val nameRe = Regex("""(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val obfRe = Regex("""L[Xp]/[A-Za-z0-9_]+;|0x7f[0-9a-fA-F]{6}""")
        var count = 0
        dir.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            val text = f.readText(Charsets.UTF_8)
            assertTrue(!obfRe.containsMatchIn(text), "Hardcoded obfuscation found in ${f.name}")
            for (m in nameRe.findAll(text)) {
                val n = m.groupValues[1]
                assertTrue(!n.contains("X0R"), "Patch name must not contain X0R prefix: $n")
                count++
            }
        }
        assertEquals(50, count, "Expected 50 modular Facebook Lite patches")
    }
}
