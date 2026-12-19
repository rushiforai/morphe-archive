/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/test/kotlin/app/zaxor/patches/locket/LocketIndependentPatchesTest.kt
// Kotlin / JUnit 5 / 1:1 sync & provenance integrity test for independent Locket 2.6.0 patches

package app.zaxor.patches.locket

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketIndependentPatchesTest {

    private fun locateRepoRoot(): File {
        var cur: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "patches").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        error("Could not locate repo root from ${System.getProperty("user.dir")}")
    }

    @Test
    fun `Kotlin LocketFeatureId constants match Java LocketPatchFeature IDs 1-to-1`() {
        val root = locateRepoRoot()
        val ktSrc = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketConstants.kt").readText()
        val javaSrc = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java").readText()

        val ktIds = Regex("""const val [A-Z0-9_]+ = "(lk_kx_[a-z0-9_]+)"""").findAll(ktSrc).map { it.groupValues[1] }.toSet()
        val javaIds = Regex(""""(lk_kx_[a-z0-9_]+)"""").findAll(javaSrc).map { it.groupValues[1] }.toSet()

        assertEquals(50, ktIds.size, "Expected 50 Kotlin LocketFeatureId constants")
        assertEquals(ktIds, javaIds, "Kotlin LocketFeatureId and Java LocketPatchFeature IDs must match 1:1")
    }

    @Test
    fun `Locket patches contain zero legacy Hermes or upstream residue`() {
        val root = locateRepoRoot()
        val forbidden = listOf("RyuuseiAkira", "toidicakhia", "HermesMutation", "HbcDocument", "com.facebook.react", "com.margelo.nitro")
        val locketDirs = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/locket"),
            File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket"),
        )
        for (dir in locketDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (token in forbidden) {
                    assertFalse(text.contains(token), "Forbidden legacy/upstream token '$token' found in ${f.path}")
                }
            }
        }
    }

    @Test
    fun `Exactly 50 public Locket patches are declared`() {
        val root = locateRepoRoot()
        val dir = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket")
        val regex = Regex("""val\s+\w+\s*=\s*(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"""")
        val names = dir.walkTopDown().filter { it.isFile && it.extension == "kt" }
            .flatMap { f -> regex.findAll(f.readText()).map { it.groupValues[1] } }
            .toList()
        assertEquals(50, names.size, "Expected 50 public Locket patches, found ${names.size}")
        assertTrue(names.toSet().size == 50, "All 50 Locket patch names must be unique")
    }
}
