/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/test/kotlin/app/zaxor/patches/FloatingPillAndSettingsEntryRuleTest.kt
// Kotlin / kotlin.test + JUnit 5 / Permanent regression guard for Floating X0R Pill Default OFF + Exclusive Settings Entry

package app.zaxor.patches

import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue

class FloatingPillAndSettingsEntryRuleTest {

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
    fun `AGENTS constitution locks Floating X0R Pill default OFF and Exclusive Settings Entry rule`() {
        val root = locateRepoRoot()
        val agents = File(root, "AGENTS.md").readText(Charsets.UTF_8)
        assertTrue(
            agents.contains("Floating `X0R` Pill Default OFF + Exclusive In-App Settings Entry"),
            "AGENTS.md must document the permanent Floating X0R Pill Default OFF + Exclusive Settings Entry invariant",
        )
        val entryFile = File(root, "shared-ui/src/main/java/app/zaxor/aurora/AuroraExclusiveSettingsEntry.java")
        assertTrue(entryFile.isFile, "Shared AuroraExclusiveSettingsEntry.java must exist in shared-ui")
        val entrySrc = entryFile.readText(Charsets.UTF_8)
        assertTrue(entrySrc.contains("public static View buildCard("))
        assertTrue(entrySrc.contains("public static boolean attachToSettingsActivity("))
        assertTrue(entrySrc.contains("public static void ensureLauncherShortcut("))
    }

    @Test
    fun `active apps default their Floating X0R Pill to OFF and integrate an Exclusive Settings Entry`() {
        val root = locateRepoRoot()

        // Locket Widget: isFloatingPillEnabled defaults false + live toggle + uses AuroraExclusiveSettingsEntry
        val lkSettings = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettings.java").readText()
        assertTrue(lkSettings.contains("getBool(KEY_FLOATING_PILL, false)"), "Locket KEY_FLOATING_PILL must default false")
        val lkDialog = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettingsDialog.java").readText()
        assertTrue(lkDialog.contains("LocketSettings.isFloatingPillEnabled()"), "Locket Hub must expose live Floating Pill toggle")
        val lkRt = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRuntime.java").readText()
        assertTrue(lkRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Locket must mount AuroraExclusiveSettingsEntry in Settings")
    }

    @Test
    fun `Android 16 Safer Intents shortcut resolution and Compose-Bloks Settings detection are enforced`() {
        val root = locateRepoRoot()
        val entrySrc = File(root, "shared-ui/src/main/java/app/zaxor/aurora/AuroraExclusiveSettingsEntry.java").readText()
        assertTrue(entrySrc.contains("EXTRA_OPEN_HUB"), "AuroraExclusiveSettingsEntry must define EXTRA_OPEN_HUB fallback")
        assertTrue(entrySrc.contains("buildSafeShortcutIntent("), "AuroraExclusiveSettingsEntry must resolve explicit ComponentName + fallback launch intent")
        assertTrue(entrySrc.contains("consumeOpenHubIntent("), "AuroraExclusiveSettingsEntry must expose consumeOpenHubIntent")
        assertTrue(entrySrc.contains("matchesComposeOrVirtualSettingsHeader("), "AuroraExclusiveSettingsEntry must detect Compose/Bloks Settings headers")
    }
}
