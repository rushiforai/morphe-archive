/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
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
        val externalNames = (
            extNameRegex.findAll(matrixText).map { it.groupValues[1].trim().lowercase() } +
                sequenceOf(
                    // External Messenger & Spotify Morphe/ReVanced community guard set
                    "hide inbox ads", "hide inbox promotions", "hide chat promotions",
                    "hide typing indicator", "hide read receipts", "hide delivery receipts",
                    "appear offline", "view stories anonymously", "remove meta ai",
                    "amoled pure black theme", "clone install", "settings menu",
                    "hide stories tab", "hide tab badges", "hide tab bar while scrolling",
                    "hide tab labels", "hide friend requests", "hide people you may know",
                    "hide suggested in search", "fix photos picker button not opening",
                    "send photos at original quality", "spoof package version",
                    "unlock spotify premium", "block in-app messages", "home pull to refresh",
                    "sanitize share links", "sanitize sharing links", "hide premium tab",
                    "hide premium tab and upsell", "raise pin limit", "raise your library pin limit",
                    "empty esperanto ad queue", "spotify oled black theme", "disable capture restriction",
                    "hide create button", "custom app name", "disable play store auto-updates",
                    // Expanded live Morphe Compare Matrix guard set (HushMessenger / aqua-patches / De-Vanced / Akash-Sriram)
                    "ask before a call", "bigger chat preview", "block meta ai chats",
                    "bold and italic text", "disable audience network", "fix videos in chat heads",
                    "hide ai sticker tools", "install beside meta apps", "keep a renamed copy working",
                    "keep chat pop-ups", "keep the search bar", "mark as read stays on this phone",
                    "open links externally", "preview chats on long press", "record calls",
                    "restore screens on re-signed builds", "save any story", "save button for voice messages",
                    "save voice messages you play", "screen refresh rate", "send videos without re-encoding",
                    "skip passkey sign-in", "slide chats in and out", "stop analytics uploads",
                    "unsend several messages", "use system emoji", "write longer notes",
                    "remove telemetry & analytics", "timeline folder filter",
                    // External Facebook Lite Morphe community guard set
                    "disable in-app browser", "double tap to seek", "hide sponsored posts",
                    "install beside meta's apps", "morphe settings", "open profile when no reels",
                    "seek bar for short videos", "skip creator's reels page", "use system font",
                    "use system font in feed", "video download and auto next reel",
                )
            ).toSet()
        assertTrue(externalNames.size >= 240, "Expected >= 240 external patch names in guard set, found ${externalNames.size}")

        val patchesDir = File(root, "patches/src/main/kotlin/app/zaxor/patches")
        val patchNameRegex = Regex("""val\s+[a-zA-Z0-9_]+\s*=\s*(?:(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=|(?:pluginGroupPatch|manifestPatch|windowPatch|notificationPatch)\s*\()\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val collisions = mutableListOf<String>()
        val perAppNames = mutableMapOf<String, MutableList<String>>()
        val globalNames = mutableMapOf<String, MutableList<String>>()

        patchesDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .forEach { file ->
                val rel = file.relativeTo(patchesDir).path.replace('\\', '/')
                val appKey = rel.substringBefore('/')
                val src = file.readText(Charsets.UTF_8)
                for (m in patchNameRegex.findAll(src)) {
                    val name = m.groupValues[1].trim()
                    perAppNames.getOrPut(appKey) { mutableListOf() }.add(name)
                    globalNames.getOrPut(name.lowercase()) { mutableListOf() }.add("$appKey :: $name")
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
        val crossAppDups = globalNames.filterValues { it.size > 1 }
        assertEquals(emptyMap(), crossAppDups, "Duplicate cross-app patch names across KazeXor portfolio: $crossAppDups")
        assertTrue(globalNames.keys.none { it.startsWith("x0r") })
        val research = File(patchesDir, "zalo/ZaloResearchLab.kt")
        val names = patchNameRegex.findAll(research.readText()).map { it.groupValues[1].trim() }.toList()
        assertEquals(listOf("Confirm Calls in Floating Chats", "Sculpted Glass Chat Controls", "Conversation Notification Groups and Quiet Hours", "Highlighted Chat Filter", "Draft Countdown and Text Attachments", "Chat Attachment Audit and PDF Export", "Local OA List and Timed Chat Mute", "Metered Network Photo Rules", "Composer Translation and Checked Copy", "Conversation Tints and Bubble Contrast", "Wristwatch Video Speaker Routing", "Visible Profile Image Export", "Offline Chat Image Text Search", "Personal Maps SDK Credential"), names)
        assertEquals(mapOf("photos" to 36, "netflix" to 50, "locket" to 150, "zalo" to 88, "messenger" to 62, "booking" to 9), perAppNames.mapValues { it.value.size })
    }

    @Test
    fun `All AuroraReflectCache-backed extensions use zero raw uncached reflection`() {
        val root = locateRepoRoot()
        val rawReflectionRegex = Regex("""\b(Class\.forName|getDeclaredField|getDeclaredMethod|getDeclaredConstructor)\s*\(""")
        val tokenStripRegex = Regex(
            """"(?:\\.|[^"\\\n])*"|'(?:\\.|[^'\\\n])*'|/\*[\s\S]*?\*/|//[^\n]*""",
        )
        val violations = mutableListOf<String>()
        for (app in listOf("locket")) {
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
