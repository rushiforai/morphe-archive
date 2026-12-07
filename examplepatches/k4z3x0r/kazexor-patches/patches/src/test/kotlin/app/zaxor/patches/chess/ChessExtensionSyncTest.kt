package app.zaxor.patches.chess

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/**
 * Verifies 1:1 synchronization between Kotlin Chess.com patches (`markFeaturePatched`)
 * and `Features.java` stubs, AND enforces our zero-paywall-bypass compliance gate.
 */
class ChessExtensionSyncTest {

    private fun repoRoot(): File {
        var dir = File(System.getProperty("user.dir"))
        while (!File(dir, "settings.gradle.kts").isFile && dir.parentFile != null) {
            dir = dir.parentFile
        }
        return dir
    }

    @Test
    fun `every markFeaturePatched marker exists in Features java and vice versa`() {
        val root = repoRoot()
        val patchesDir = File(root, "patches/src/main/kotlin/app/zaxor/patches/chess")
        val featuresFile = File(root, "extensions/chess/src/main/java/app/zaxor/extension/chess/Features.java")
        assertTrue(patchesDir.isDirectory, "Missing chess patches directory")
        assertTrue(featuresFile.isFile, "Missing Chess Features.java")

        val markerRegex = Regex("""markFeaturePatched\("([a-zA-Z0-9_]+)"\)""")
        val patchMarkers = patchesDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { file -> markerRegex.findAll(file.readText()).map { it.groupValues[1] } }
            .toSet()

        val stubRegex = Regex("""public static boolean ([a-zA-Z0-9_]+Patched)\(\)\s*\{\s*return false;\s*\}""")
        val javaStubs = stubRegex.findAll(featuresFile.readText()).map { it.groupValues[1] }.toSet()

        assertTrue(patchMarkers.size >= 40, "Expected >= 40 Chess X0R feature markers, found ${patchMarkers.size}")
        assertEquals(
            javaStubs,
            patchMarkers,
            "Mismatch between Kotlin markFeaturePatched(...) calls and Features.java stubs.\n" +
                "Missing in Java: ${patchMarkers - javaStubs}\n" +
                "Unused in Java: ${javaStubs - patchMarkers}",
        )
    }

    @Test
    fun `zero paywall or subscription bypass patches exist in chess suite`() {
        val root = repoRoot()
        val chessDirs = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/chess"),
            File(root, "extensions/chess/src/main/java/app/zaxor/extension/chess"),
        )
        val forbiddenTokens = listOf("PremiumUnlock", "BotUnlock", "UnlimitedCoach", "PremiumStatus->DIAMOND")
        for (dir in chessDirs) {
            dir.walkTopDown().filter { it.isFile }.forEach { file ->
                val text = file.readText()
                for (token in forbiddenTokens) {
                    assertFalse(
                        text.contains(token),
                        "Forbidden paywall-bypass token '$token' found in ${file.relativeTo(root)}",
                    )
                }
            }
        }
    }

    @Test
    fun `extension contains no root or Xposed runtime dependencies`() {
        val root = repoRoot()
        val extDir = File(root, "extensions/chess/src/main/java")
        assertTrue(extDir.isDirectory, "Missing chess extension source directory")
        val forbiddenPatterns = listOf(
            Regex("""\bRuntime\.getRuntime\(\)\.exec\b"""),
            Regex("""["']/system/(?:x?bin|sbin)/su["']"""),
            Regex("""de\.robv\.android\.xposed"""),
            Regex("""org\.lsposed"""),
            Regex("""com\.topjohnwu\.superuser"""),
        )
        extDir.walkTopDown().filter { it.isFile && it.extension == "java" }.forEach { file ->
            val text = file.readText()
            for (pattern in forbiddenPatterns) {
                assertFalse(
                    pattern.containsMatchIn(text),
                    "Forbidden root/Xposed reference '${pattern.pattern}' found in ${file.relativeTo(root)}",
                )
            }
        }
    }
}
