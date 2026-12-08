// patches/src/test/kotlin/app/zaxor/patches/zalo/ZaloExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, bitmask uniqueness, Issue #6 guard & non-root check for Zalo X0R

package app.zaxor.patches.zalo

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ZaloExtensionSyncTest {

    @Test
    fun `Zalo extension and patches are strictly non-root and never reference zrtc_peer_start_record_audio`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/zalo/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/zalo")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "libmagisk",
            "XposedBridge",
            // Issue #6 permanent regression guard: native ZRTC audio recording hook removed for call-audio integrity.
            "zrtc_peer_start_record_audio",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 80, "Expected >= 80 Zalo Java extension files, found ${javaFiles.size}")
        assertTrue(ktFiles.size >= 100, "Expected >= 100 Zalo Kotlin patch files, found ${ktFiles.size}")

        // String-literal-aware comment stripper (preserves URLs inside string literals).
        val tokenRe = Regex(
            "\"\"\"[\\s\\S]*?\"\"\"|\"(?:\\\\.|[^\"\\\\\\n])*\"|'(?:\\\\.|[^'\\\\\\n])*'|/\\*[\\s\\S]*?\\*/|//[^\\n]*",
        )

        for (file in javaFiles + ktFiles) {
            val code = tokenRe.replace(file.readText()) { m ->
                val tok = m.value
                when {
                    tok.startsWith("//") -> ""
                    tok.startsWith("/*") -> " "
                    else -> tok
                }
            }
            for (token in forbiddenTokens) {
                assertFalse(
                    code.contains(token),
                    "Forbidden token '$token' found in ${file.name}",
                )
            }
        }
    }

    @Test
    fun `Zalo Patch enum ids are unique kebab-case and ZaxorSettingsPage feature bitmasks have zero collisions`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchEnumFile = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/buglog/Patch.java")
        val patchText = patchEnumFile.readText()

        val idReAll = Regex("""^\s+[A-Z0-9_]+\(\s*"([^"]+)"[,)]""", RegexOption.MULTILINE)
        val kebabRe = Regex("""^[a-z0-9-]+$""")
        val ids = idReAll.findAll(patchText).map { it.groupValues[1] }.toList()
        assertTrue(ids.size >= 120, "Expected >= 120 Zalo Patch enum constants, found ${ids.size}")
        for (id in ids) {
            assertTrue(kebabRe.matches(id), "Non-kebab-case Patch id in Patch.java: '$id'")
        }
        assertTrue(ids.size == ids.toSet().size, "Duplicate Patch kebab-case id detected in Patch.java")

        val settingsFile = File(repoRoot, "extensions/zalo/src/main/java/app/zaxor/extension/zalo/settings/ZaxorSettingsPage.java")
        val settingsText = settingsFile.readText()

        val featureLineRe = Regex("""^\s*static\s+final\s+long\s+(FEATURE2?_[A-Z0-9_]+)\s*=\s*([^;]+);""", RegexOption.MULTILINE)
        val validMaskRe = Regex("""^1L(?:\s*<<\s*(\d+))?$""")

        val seenMask1 = mutableMapOf<Int, String>()
        val seenMask2 = mutableMapOf<Int, String>()
        for (m in featureLineRe.findAll(settingsText)) {
            val name = m.groupValues[1]
            val expr = m.groupValues[2].trim()
            val vm = validMaskRe.matchEntire(expr)
            assertTrue(vm != null, "Malformed bitmask expression for $name: '$expr' (expected 1L or 1L << N)")
            val shift = vm.groupValues[1].ifEmpty { "0" }.toInt()
            assertTrue(shift in 0..62, "Bit shift out of signed 64-bit range for $name: $shift")
            val targetMap = if (name.startsWith("FEATURE2_")) seenMask2 else seenMask1
            val prev = targetMap.put(shift, name)
            assertTrue(prev == null, "Bit collision at shift $shift between $prev and $name")
        }
        assertTrue(seenMask1.size >= 40, "Expected >= 40 FEATURE_* bitmask constants, found ${seenMask1.size}")
        assertTrue(seenMask2.size >= 20, "Expected >= 20 FEATURE2_* bitmask constants, found ${seenMask2.size}")
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/zalo").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
