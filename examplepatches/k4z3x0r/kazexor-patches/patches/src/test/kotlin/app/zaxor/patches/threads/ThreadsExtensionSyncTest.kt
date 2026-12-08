// patches/src/test/kotlin/app/zaxor/patches/threads/ThreadsExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, PatchFamily parity & non-root guard for Threads X0R

package app.zaxor.patches.threads

import java.io.File
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ThreadsExtensionSyncTest {

    @Test
    fun `Threads extension and patches are strictly non-root and free of shell exec`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/threads/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/threads")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "libmagisk",
            "XposedBridge",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 40, "Expected >= 40 Threads Java extension files, found ${javaFiles.size}")
        assertTrue(ktFiles.size >= 50, "Expected >= 50 Threads Kotlin patch files, found ${ktFiles.size}")

        for (file in javaFiles + ktFiles) {
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    content.contains(token),
                    "Forbidden root/exec token '$token' found in ${file.name}",
                )
            }
        }
    }

    @Test
    fun `every PatchFamily statusMethod and FamilyNames constant stays synced with SettingsStatus`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val settingsDir = File(repoRoot, "extensions/threads/src/main/java/app/zaxor/extension/threads/settings")
        val patchFamilyText = File(settingsDir, "PatchFamily.java").readText()
        val statusText = File(settingsDir, "SettingsStatus.java").readText()
        val familyNamesText = File(settingsDir, "FamilyNames.java").readText()

        val familyEntryRe = Regex("""([A-Z0-9_]+)\(\s*FamilyNames\.([A-Z0-9_]+)\s*,\s*"([a-zA-Z0-9_]+)"\s*,""")
        val entries = familyEntryRe.findAll(patchFamilyText).toList()
        assertTrue(entries.size >= 60, "Expected >= 60 Threads PatchFamily entries, found ${entries.size}")

        val missingStatus = mutableListOf<String>()
        val missingNameConst = mutableListOf<String>()
        for (m in entries) {
            val enumName = m.groupValues[1]
            val constName = m.groupValues[2]
            val methodName = m.groupValues[3]
            if (!statusText.contains("boolean $methodName()")) {
                missingStatus.add("$enumName -> SettingsStatus.$methodName()")
            }
            val nameDeclRe = Regex("""\bString\s+${Regex.escape(constName)}\s*=""")
            if (!nameDeclRe.containsMatchIn(familyNamesText)) {
                missingNameConst.add("$enumName -> FamilyNames.$constName")
            }
        }

        assertTrue(missingStatus.isEmpty(), "Missing SettingsStatus markers for PatchFamily: $missingStatus")
        assertTrue(missingNameConst.isEmpty(), "Missing FamilyNames constants for PatchFamily: $missingNameConst")
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/threads").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
