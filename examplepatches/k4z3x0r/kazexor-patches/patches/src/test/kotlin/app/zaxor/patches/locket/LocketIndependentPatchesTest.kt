/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/test/kotlin/app/zaxor/patches/locket/LocketIndependentPatchesTest.kt
// Kotlin / JUnit 5 / 1:1 sync & provenance integrity test for Locket 2.6.0 patches

package app.zaxor.patches.locket

import app.zaxor.patches.locket.shared.LocketConstants
import app.zaxor.patches.locket.shared.isCombinedClick
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableMethodReference
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class LocketIndependentPatchesTest {

    @Test
    fun `Locket 2_6_0 matches the minimum SDK of stock build 734`() {
        val target = LocketConstants.COMPATIBILITY_LOCKET.targets.single { it.version == "2.6.0" }
        assertEquals(29, target.minSdk)
    }

    @Test
    fun `Locket 2_6_2 matches the minimum SDK of stock build 738`() {
        val target = LocketConstants.COMPATIBILITY_LOCKET.targets.single { it.version == "2.6.2" }
        assertEquals(32, target.minSdk)
    }

    @Test
    fun `gesture binding rejects other compose overloads and non foundation classes`() {
        val fn = "Lkotlin/jvm/functions/Function0;"
        val params = listOf("LModifier;", "LSource;", "Z", "Ljava/lang/String;", fn, fn, fn, "I")
        fun matches(owner: String, args: List<String>) =
            ImmutableMethodReference(owner, "click", args, "LModifier;").isCombinedClick()
        val owner = "Landroidx/compose/foundation/Clickable;"
        assertTrue(matches(owner, params))
        assertFalse(matches(owner, params.dropLast(1)))
        assertFalse(matches(owner, params.toMutableList().apply { set(5, "Ljava/lang/Object;") }))
        assertFalse(matches("LOther;", params))
    }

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
    fun `Locket hub leaves the installed package and certificate headers to the SDK`() {
        val sources = File(locateRepoRoot(), "patches/src/main/kotlin/app/zaxor/patches/locket")
        sources.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { file ->
            val source = file.readText()
            for (header in listOf("X-Android-Cert", "X-Android-Package", "releaseCertSha1", "FBA-PackageInfo", "IntegrityManagerFactory", "getOriginalPackageContext")) {
                assertFalse(source.contains(header, ignoreCase = true), "Unexpected identity override in ${file.name}")
            }
        }
    }

    @Test
    fun `Kotlin LocketFeatureId constants match Java LocketPatchFeature IDs 1-to-1`() {
        val root = locateRepoRoot()
        val ktSrc = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket/shared/LocketConstants.kt").readText()
        val javaSrc = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketPatchFeature.java").readText()

        val ktIds = Regex("""const val [A-Z0-9_]+ = "(lk_kx_[a-z0-9_]+)"""").findAll(ktSrc).map { it.groupValues[1] }.toSet()
        val javaIds = Regex(""""(lk_kx_[a-z0-9_]+)"""").findAll(javaSrc).map { it.groupValues[1] }.toSet()

        assertEquals(150, ktIds.size, "Expected 150 Kotlin LocketFeatureId constants")
        assertEquals(ktIds, javaIds, "Kotlin LocketFeatureId and Java LocketPatchFeature IDs must match 1:1")
    }

    @Test
    fun locketCreditsStayInNoticesOutsideSettings() {
        val root = locateRepoRoot()
        val dialog = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettingsDialog.java").readText()
        assertFalse(dialog.contains("root.addView(legalNotices"))
        assertFalse(dialog.contains("AuroraLicenseNotices.addTo("))
        for (path in listOf("NOTICE", "THIRD_PARTY_NOTICES.md", "README.md", "docs/UPSTREAM.md",
                "docs/PROVENANCE.md", "docs/PROVENANCE_AUDIT.md")) {
            val text = File(root, path).readText()
            for (source in listOf("https://github.com/toidicakhia/morphe-app-patches",
                    "https://github.com/RyuuseiAkira/locket-patches")) {
                assertTrue(text.contains(source), "Missing upstream in $path: $source")
            }
        }
    }

    @Test
    fun `Locket patches avoid legacy Hermes dependencies`() {
        val root = locateRepoRoot()
        val forbidden = listOf("HermesMutation", "HbcDocument", "com.facebook.react", "com.margelo.nitro")
        val locketDirs = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/locket"),
            File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket"),
        )
        for (dir in locketDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (token in forbidden) {
                    assertFalse(text.contains(token), "Forbidden legacy dependency '$token' found in ${f.path}")
                }
            }
        }
    }

    @Test
    fun `Exactly 150 public Locket patches are declared`() {
        val root = locateRepoRoot()
        val dir = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket")
        val regex = Regex("""val\s+\w+\s*=\s*(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"""")
        val names = dir.walkTopDown().filter { it.isFile && it.extension == "kt" }
            .flatMap { f -> regex.findAll(f.readText()).map { it.groupValues[1] } }
            .toList()
        assertEquals(150, names.size, "Expected 150 public Locket patches, found ${names.size}")
        assertTrue(names.toSet().size == 150, "All 150 Locket patch names must be unique")
    }
}
