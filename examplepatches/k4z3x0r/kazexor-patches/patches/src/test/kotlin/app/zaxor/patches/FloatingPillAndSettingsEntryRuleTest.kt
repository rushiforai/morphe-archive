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
    fun `all apps default their Floating X0R Pill to OFF and integrate an Exclusive Settings Entry`() {
        val root = locateRepoRoot()

        // 1. Google Photos: FLOATING_SETTINGS_PILL defaults false + uses AuroraExclusiveSettingsEntry
        val photosFeat = File(root, "extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosPatchFeature.java").readText().replace("\r\n", "\n")
        val photosBlock = photosFeat.substringAfter("FLOATING_SETTINGS_PILL(").substringBefore("CRASH_HANDLER_LOGS(")
        assertTrue(photosBlock.contains("false,\n            Section.SYSTEM_COEXIST"), "Photos FLOATING_SETTINGS_PILL must default false")
        val photosWin = File(root, "extensions/photos/src/main/java/app/zaxor/extension/photos/PhotosWindowController.java").readText()
        assertTrue(photosWin.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Photos must mount AuroraExclusiveSettingsEntry in stock Settings")

        // 2. Google Maps: KEY_FLOATING_PILL defaults false + uses AuroraExclusiveSettingsEntry
        val mapsPrefs = File(root, "extensions/maps/src/main/java/app/zaxor/extension/maps/ZaxorMapsPrefs.java").readText()
        assertTrue(mapsPrefs.contains("safeBool(p, KEY_FLOATING_PILL, false)"), "Maps KEY_FLOATING_PILL must default false")
        val mapsRt = File(root, "extensions/maps/src/main/java/app/zaxor/extension/maps/MapsX0RRuntime.java").readText()
        assertTrue(mapsRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Maps must mount AuroraExclusiveSettingsEntry in Settings")

        // 3. Spotify: X0R_SETTINGS_HUB (sp_floating_pill) defaults false + uses AuroraExclusiveSettingsEntry
        val spotifyFeat = File(root, "extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyPatchFeature.java").readText().replace("\r\n", "\n")
        val spotifyBlock = spotifyFeat.substringAfter("X0R_SETTINGS_HUB(").substringBefore("HIDE_PREMIUM_TAB(")
        assertTrue(spotifyBlock.contains("\"sp_floating_pill\",\n            false,"), "Spotify sp_floating_pill must default false")
        val spotifyRt = File(root, "extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyRuntime.java").readText()
        assertTrue(spotifyRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Spotify must mount AuroraExclusiveSettingsEntry in Settings")

        // 4. Instagram: isFloatingPillEnabled defaults false + live toggle + uses AuroraExclusiveSettingsEntry
        val igSettings = File(root, "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSettings.java").readText()
        assertTrue(igSettings.contains("getBool(KEY_FLOATING_PILL, false)"), "Instagram KEY_FLOATING_PILL must default false")
        val igDialog = File(root, "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramSettingsDialog.java").readText()
        assertTrue(igDialog.contains("InstagramSettings.isFloatingPillEnabled()"), "Instagram Hub must expose live Floating Pill toggle")
        val igRt = File(root, "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramRuntime.java").readText()
        assertTrue(igRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Instagram must mount AuroraExclusiveSettingsEntry in Settings")

        // 5. Messenger: isQuickPillEnabled defaults false + uses AuroraExclusiveSettingsEntry
        val msgSettings = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerSettings.java").readText()
        assertTrue(msgSettings.contains("patchDefaultBoolean(KEY_QUICK_PILL, false)"), "Messenger KEY_QUICK_PILL must default false")
        val msgRt = File(root, "extensions/messenger/src/main/java/app/zaxor/extension/messenger/MessengerRuntime.java").readText()
        assertTrue(msgRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Messenger must mount AuroraExclusiveSettingsEntry in Settings")

        // 6. Netflix: PLAYER_AB_LOOP defaults false + uses AuroraExclusiveSettingsEntry.buildCard
        val nfFeat = File(root, "extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixPatchFeature.java").readText().replace("\r\n", "\n")
        val nfBlock = nfFeat.substringAfter("PLAYER_AB_LOOP(").substringBefore("APP_REFRESH_RATE(")
        assertTrue(nfBlock.contains("\"nf_player_ab_loop\",\n            false,"), "Netflix PLAYER_AB_LOOP pill must default false")
        val nfRt = File(root, "extensions/netflix/src/main/java/app/zaxor/extension/netflix/NetflixRuntime.java").readText()
        assertTrue(nfRt.contains("AuroraExclusiveSettingsEntry.buildCard"), "Netflix must render AuroraExclusiveSettingsEntry in App Settings")

        // 7. Facebook Lite: isFloatingPillEnabled defaults false + live toggle + uses AuroraExclusiveSettingsEntry
        val fbSettings = File(root, "extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSettings.java").readText()
        assertTrue(fbSettings.contains("getBool(KEY_FLOATING_PILL, false)"), "Facebook Lite KEY_FLOATING_PILL must default false")
        val fbDialog = File(root, "extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteSettingsDialog.java").readText()
        assertTrue(fbDialog.contains("FbLiteSettings.isFloatingPillEnabled()"), "Facebook Lite Hub must expose live Floating Pill toggle")
        val fbRt = File(root, "extensions/fblite/src/main/java/app/zaxor/extension/fblite/FbLiteRuntime.java").readText()
        assertTrue(fbRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Facebook Lite must mount AuroraExclusiveSettingsEntry in Settings")

        // 7b. Locket Widget: isFloatingPillEnabled defaults false + live toggle + uses AuroraExclusiveSettingsEntry
        val lkSettings = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettings.java").readText()
        assertTrue(lkSettings.contains("getBool(KEY_FLOATING_PILL, false)"), "Locket KEY_FLOATING_PILL must default false")
        val lkDialog = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketSettingsDialog.java").readText()
        assertTrue(lkDialog.contains("LocketSettings.isFloatingPillEnabled()"), "Locket Hub must expose live Floating Pill toggle")
        val lkRt = File(root, "extensions/locket/src/main/java/app/zaxor/extension/locket/LocketRuntime.java").readText()
        assertTrue(lkRt.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"), "Locket must mount AuroraExclusiveSettingsEntry in Settings")

        // 8–17. All 10 newer Aurora Hub extensions default KEY_FLOATING_PILL to false and mount AuroraExclusiveSettingsEntry
        val modernSuiteApps = listOf(
            "booking" to "Booking",
            "duolingo" to "Duolingo",
            "facebook" to "Facebook",
            "reddit" to "Reddit",
            "soundcloud" to "SoundCloud",
            "threads" to "Threads",
            "tinder" to "Tinder",
            "warp1111" to "Warp1111",
            "waze" to "Waze",
        )
        for ((slug, prefix) in modernSuiteApps) {
            val settingsSrc = File(root, "extensions/$slug/src/main/java/app/zaxor/extension/$slug/${prefix}Settings.java").readText()
            assertTrue(
                settingsSrc.contains("getBoolean(KEY_FLOATING_PILL, false)"),
                "$prefix KEY_FLOATING_PILL must default strictly to false",
            )
            val runtimeSrc = File(root, "extensions/$slug/src/main/java/app/zaxor/extension/$slug/${prefix}Runtime.java").readText()
            assertTrue(
                runtimeSrc.contains("AuroraExclusiveSettingsEntry.attachToSettingsActivity"),
                "$prefix must mount AuroraExclusiveSettingsEntry in host Settings",
            )
        }
    }

    @Test
    fun `Android 16 Safer Intents shortcut resolution and Compose-Bloks Settings detection are enforced`() {
        val root = locateRepoRoot()
        val igHub = File(root, "patches/src/main/kotlin/app/zaxor/patches/instagram/settings/InstagramSettingsHubPatch.kt").readText()
        assertTrue(
            igHub.contains("android.intent.category.BROWSABLE"),
            "InstagramSettingsHubPatch must declare CATEGORY_BROWSABLE for Android 12–16 launcher deep-link shortcuts",
        )
        val entrySrc = File(root, "shared-ui/src/main/java/app/zaxor/aurora/AuroraExclusiveSettingsEntry.java").readText()
        assertTrue(entrySrc.contains("EXTRA_OPEN_HUB"), "AuroraExclusiveSettingsEntry must define EXTRA_OPEN_HUB fallback")
        assertTrue(entrySrc.contains("buildSafeShortcutIntent("), "AuroraExclusiveSettingsEntry must resolve explicit ComponentName + fallback launch intent")
        assertTrue(entrySrc.contains("consumeOpenHubIntent("), "AuroraExclusiveSettingsEntry must expose consumeOpenHubIntent")
        assertTrue(entrySrc.contains("matchesComposeOrVirtualSettingsHeader("), "AuroraExclusiveSettingsEntry must detect Compose/Bloks Settings headers")

        val igRt = File(root, "extensions/instagram/src/main/java/app/zaxor/extension/instagram/InstagramRuntime.java").readText()
        assertTrue(igRt.contains("InstagramSettingsActivity.class.getName()"), "InstagramRuntime must pass explicit SettingsActivity class to ensureLauncherShortcut")
        assertTrue(igRt.contains("consumeOpenHubIntent(activity)"), "InstagramRuntime must handle EXTRA_OPEN_HUB fallback intent")

        val spRt = File(root, "extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyRuntime.java").readText()
        assertTrue(spRt.contains("SpotifySettingsActivity.class.getName()"), "SpotifyRuntime must pass explicit SettingsActivity class to ensureLauncherShortcut")
        assertTrue(spRt.contains("consumeOpenHubIntent(activity)"), "SpotifyRuntime must handle EXTRA_OPEN_HUB fallback intent")
    }
}
