/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/test/kotlin/app/zaxor/patches/spotify/SpotifyPatchLogicTest.kt
// Kotlin / JUnit 5 / Pure-logic, 1:1 FeatureId sync, Zero-Collision & real-APK dexlib2 fingerprint tests.

package app.zaxor.patches.spotify

import app.zaxor.patches.spotify.ads.AD_DISMISS_AND_STOP_FLAG_KEYS
import app.zaxor.patches.spotify.ads.PLAYER_UPSELL_FLAG_KEYS
import app.zaxor.patches.spotify.ads.PLAYLIST_AD_AND_TRACKER_FLAG_KEYS
import app.zaxor.patches.spotify.ads.VIDEO_AD_CACHE_FLAG_KEYS
import app.zaxor.patches.spotify.ads.blockInAppMessagesPatch
import app.zaxor.patches.spotify.ads.blockPlaylistAdsAndTrackersPatch
import app.zaxor.patches.spotify.ads.esperantoGetAdsPatch
import app.zaxor.patches.spotify.ads.isGetAdsClient
import app.zaxor.patches.spotify.ads.isPresentationApply
import app.zaxor.patches.spotify.ads.isResponseParser
import app.zaxor.patches.spotify.ads.smartAudioAdAutoMutePatch
import app.zaxor.patches.spotify.appearance.CANVAS_FLAG_KEYS
import app.zaxor.patches.spotify.appearance.HEART_HAPTIC_FLAG_KEYS
import app.zaxor.patches.spotify.audio.isCapturePolicyHelper
import app.zaxor.patches.spotify.home.AUDIOBOOKS_LOCKED_FLAG_KEYS
import app.zaxor.patches.spotify.home.CONCERTS_MERCH_FLAG_KEYS
import app.zaxor.patches.spotify.home.CREATE_TAB_FLAG_KEYS
import app.zaxor.patches.spotify.home.SMART_SHUFFLE_FLAG_KEYS
import app.zaxor.patches.spotify.library.raisePinLimitPatch
import app.zaxor.patches.spotify.lyrics.ENHANCED_LYRICS_FLAG_KEYS
import app.zaxor.patches.spotify.premium.hidePremiumTabPatch
import app.zaxor.patches.spotify.premium.isPremiumConfigClass
import app.zaxor.patches.spotify.privacy.AD_ID_INFO_CLASS
import app.zaxor.patches.spotify.pro.COIL_IMAGE_VIEW_TARGET
import app.zaxor.patches.spotify.pro.androidAutoCarBridgePatch
import app.zaxor.patches.spotify.pro.audiophileDacLoopShuffleSkipperSuitePatch
import app.zaxor.patches.spotify.pro.customAccentVinylRoundySuitePatch
import app.zaxor.patches.spotify.pro.isAndroidAutoAllowlistMethod
import app.zaxor.patches.spotify.pro.lanSonglinkPomodoroSaverSuitePatch
import app.zaxor.patches.spotify.pro.nowPlayingControlGesturesSuitePatch
import app.zaxor.patches.spotify.pro.ultraLiteImageBlockerPatch
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_AUTOMIX_CROSSFADE_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_BEAT_QUEUE_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_CURATOR_COMMENTS_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_DIRECT_CHAT_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_DJ_CAR_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_DJ_MIXING_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_IMPORT_BLENDS_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_INTERNAL_DEBUG_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_JAM_SOCIAL_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_KARAOKE_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_LYRICS_PRO_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_MUSIC_VIDEOS_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_PLAYBACK_UX_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_SMART_GLASSES_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_SNAKE_GESTURES_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS
import app.zaxor.patches.spotify.settings.SPOTIFY_LAB_VISUAL_ICONS_FLAGS
import app.zaxor.patches.spotify.settings.spotifyPlaybackAutoMixHiddenLabSuite
import app.zaxor.patches.spotify.settings.spotifySettingsMenuPatch
import app.zaxor.patches.spotify.settings.spotifySocialChatAiHiddenLabSuite
import app.zaxor.patches.spotify.settings.spotifyVideoLyricsHiddenLabSuite
import app.zaxor.patches.spotify.settings.spotifyVisualSnakeImportDebugHiddenLabSuite
import app.zaxor.patches.spotify.setup.WIDGET_ACCESS_FLAG_KEYS
import app.zaxor.patches.spotify.setup.spoofSpotifySignaturePatch
import app.zaxor.patches.spotify.setup.authorityToClone
import app.zaxor.patches.spotify.setup.customSpotifyAppNamePatch
import app.zaxor.patches.spotify.setup.isValidClonePackage
import app.zaxor.patches.spotify.setup.moveToClone
import app.zaxor.patches.spotify.setup.spotifyClonePackagePatch
import app.zaxor.patches.spotify.share.isShareTokenAppender
import app.zaxor.patches.spotify.share.sanitizeShareLinksPatch
import app.zaxor.patches.spotify.shared.SpotifyFeatureId
import app.zaxor.patches.spotify.shared.isFlagListBuilderWithAnyKey
import app.zaxor.patches.spotify.shared.resolveFlagGettersByKeys
import app.zaxor.patches.spotify.theme.OLED_BLACK
import app.zaxor.patches.spotify.theme.oledReplacement
import app.zaxor.patches.spotify.theme.oledThemePatch
import com.android.tools.smali.dexlib2.DexFileFactory
import com.android.tools.smali.dexlib2.Opcodes
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class SpotifyPatchLogicTest {

    private fun locateRepoRoot(): File {
        var cur: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "patches-list.json").isFile) {
                return cur
            }
            cur = cur?.parentFile
        }
        error("Could not locate repo root")
    }

    @Test fun cloneNamespacesForeignAuthorities() {
        assertEquals("com.x.y.com.spotify.mobile.android.mediaapi", authorityToClone("com.spotify.mobile.android.mediaapi", "com.x.y"))
        assertEquals("com.x.y.share", authorityToClone("com.spotify.music.share", "com.x.y"))
    }

    @Test fun cloneMovesOnlyOwnedIdentifiers() {
        assertEquals("com.x.y", moveToClone("com.spotify.music", "com.x.y"))
        assertEquals("com.x.y.permission.C2D_MESSAGE", moveToClone("com.spotify.music.permission.C2D_MESSAGE", "com.x.y"))
        assertNull(moveToClone("com.spotify.musicappplatform.Foo", "com.x.y"))
        assertNull(moveToClone("androidx.car.app.connection", "com.x.y"))
        assertTrue(!isValidClonePackage("com.spotify.music") && !isValidClonePackage(null) && isValidClonePackage("com.spotify.music.x0r"))
    }

    @Test fun oledReplacesOnlyKnownDarkColors() {
        assertEquals(OLED_BLACK, oledReplacement("spotify_black_7", "#ff121212"))
        assertEquals(OLED_BLACK, oledReplacement("gray_7", " #FF121212 "))
        assertEquals(OLED_BLACK, oledReplacement("dark_base_background_elevated_base", "#ff181818"))
        assertEquals(OLED_BLACK, oledReplacement("bottom_sheet_background", "#ff282828"))
        assertEquals(OLED_BLACK, oledReplacement("bottom_navigation_background", "#cc121212"))
        assertNull(oledReplacement("spotify_black_7", "#ff1db954"))
        assertNull(oledReplacement("some_other_color", "#ff121212"))
    }

    @Test fun repoRuleDefaults() {
        // Runtime-toggleable patches default true; packaging/static-irreversible/experimental stay opt-in (false).
        assertTrue(spotifySettingsMenuPatch.default)
        assertTrue(spotifyPlaybackAutoMixHiddenLabSuite.default)
        assertTrue(spotifyVideoLyricsHiddenLabSuite.default)
        assertTrue(spotifySocialChatAiHiddenLabSuite.default)
        assertTrue(spotifyVisualSnakeImportDebugHiddenLabSuite.default)
        assertTrue(hidePremiumTabPatch.default)
        assertTrue(blockInAppMessagesPatch.default)
        assertTrue(raisePinLimitPatch.default)
        assertTrue(sanitizeShareLinksPatch.default)
        assertTrue(esperantoGetAdsPatch.default)
        assertTrue(blockPlaylistAdsAndTrackersPatch.default)
        assertTrue(smartAudioAdAutoMutePatch.default)
        assertTrue(spoofSpotifySignaturePatch.default)
        assertTrue(androidAutoCarBridgePatch.default)
        assertTrue(ultraLiteImageBlockerPatch.default)
        assertTrue(nowPlayingControlGesturesSuitePatch.default)
        assertTrue(audiophileDacLoopShuffleSkipperSuitePatch.default)
        assertTrue(customAccentVinylRoundySuitePatch.default)
        assertTrue(lanSonglinkPomodoroSaverSuitePatch.default)
        assertTrue(!oledThemePatch.default)
        assertTrue(!spotifyClonePackagePatch.default)
        assertTrue(!customSpotifyAppNamePatch.default)
    }

    @Test fun kotlinFeatureIdsSyncWithJavaEnumAndZeroNameCollisions() {
        val root = locateRepoRoot()
        val javaEnum = File(root, "extensions/spotify/src/main/java/app/zaxor/extension/spotify/SpotifyPatchFeature.java").readText()
        val javaIds = Regex("""\(\s*"([a-z0-9_]+)",""").findAll(javaEnum).map { it.groupValues[1] }.toSet()
        val ktIds = SpotifyFeatureId::class.java.declaredFields
            .filter { it.type == String::class.java }
            .map { it.get(null) as String }
            .toSet()
        assertEquals(95, ktIds.size, "Expected 95 Spotify feature IDs")
        assertEquals(ktIds, javaIds, "SpotifyFeatureId and SpotifyPatchFeature enum must match 1:1")

        val matrixText = File(root, "docs/FEATURE_GAP_MATRIX.json").readText(Charsets.UTF_8)
        val externalNames = Regex(""""external_patch_name"\s*:\s*"([^"]+)"""")
            .findAll(matrixText).map { it.groupValues[1].trim().lowercase() }.toSet()

        val spotifyDir = File(root, "patches/src/main/kotlin/app/zaxor/patches/spotify")
        val patchNameRegex = Regex("""val\s+[a-zA-Z0-9_]+\s*=\s*(?:bytecodePatch|resourcePatch|patch)\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val names = mutableListOf<String>()
        val collisions = mutableListOf<String>()
        spotifyDir.walkTopDown().filter { it.isFile && it.extension == "kt" }.forEach { f ->
            for (m in patchNameRegex.findAll(f.readText())) {
                val n = m.groupValues[1].trim()
                names += n
                if (n.lowercase() in externalNames) collisions += "$n (${f.name})"
            }
        }
        assertEquals(49, names.size, "Expected 49 consolidated Spotify patches")
        assertEquals(49, names.toSet().size, "Duplicate Spotify patch names found")
        assertEquals(emptyList(), collisions, "Spotify patch name collision with external matrix: $collisions")

        // Also confirm ZERO raw reflection in extensions/spotify
        val rawRef = Regex("""\b(Class\.forName|getDeclaredField|getDeclaredMethod|getDeclaredConstructor)\s*\(""")
        val extDir = File(root, "extensions/spotify/src/main/java")
        val bad = extDir.walkTopDown().filter { it.isFile && it.extension == "java" }
            .filter { rawRef.containsMatchIn(it.readText()) }.map { it.name }.toList()
        assertEquals(emptyList(), bad, "Raw reflection found in extensions/spotify: $bad")
    }

    /** Runs when SPOTIFY_APK points at the stock 9.2.8.2987 APK: proves every structural fingerprint matches the real DEX. */
    @Test fun fingerprintsMatchRealApk() {
        val apk = System.getenv("SPOTIFY_APK")?.let(::File)?.takeIf { it.isFile } ?: return
        val container = DexFileFactory.loadDexContainer(apk, Opcodes.getDefault())
        val classes = container.dexEntryNames.flatMap { container.getEntry(it)!!.dexFile.classes }

        assertEquals(listOf("Lp/a62;"), classes.filter(::isGetAdsClient).map { it.type })
        val resp = classes.first { it.type == "Lcom/spotify/ads/esperanto/proto/GetAdsResponse;" }
        assertEquals(listOf("r"), resp.methods.filter(::isResponseParser).map { it.name })
        assertEquals(listOf("Lp/kn01;"), classes.filter(::isPremiumConfigClass).map { it.type })
        assertEquals(listOf("Lp/uxv1;"), classes.filter { cd -> cd.methods.any(::isShareTokenAppender) }.map { it.type })
        assertEquals(1, classes.count { cd -> cd.methods.any(::isPresentationApply) }, "CMP presentation apply must match uniquely")
        assertEquals(1, classes.count { cd -> cd.methods.any(::isCapturePolicyHelper) }, "Capture policy helper must match uniquely")

        assertNotNull(classes.firstOrNull { it.type == AD_ID_INFO_CLASS })
        assertNotNull(classes.firstOrNull { it.type == COIL_IMAGE_VIEW_TARGET })
        assertTrue(classes.any { cd -> cd.methods.any(::isAndroidAutoAllowlistMethod) }, "Android Auto allowlist method must match in real DEX")
        assertNotNull(classes.firstOrNull { it.type == "Lcom/spotify/casita/v1/resolved/HomeStructure;" })
        assertNotNull(classes.firstOrNull { it.type == "Lcom/spotify/browsita/v1/resolved/BrowseStructure;" })

        // Verify all new remote-config flag groups resolve getters cleanly on the real DEX
        val flagGroups = listOf(
            PLAYER_UPSELL_FLAG_KEYS to 5,
            VIDEO_AD_CACHE_FLAG_KEYS to 1,
            CONCERTS_MERCH_FLAG_KEYS to 3,
            CREATE_TAB_FLAG_KEYS to 1,
            SMART_SHUFFLE_FLAG_KEYS to 3,
            AUDIOBOOKS_LOCKED_FLAG_KEYS to 1,
            CANVAS_FLAG_KEYS to 2,
            HEART_HAPTIC_FLAG_KEYS to 1,
            ENHANCED_LYRICS_FLAG_KEYS to 2,
            WIDGET_ACCESS_FLAG_KEYS to 1,
            SPOTIFY_LAB_KARAOKE_FLAGS to 1,
            SPOTIFY_LAB_TRANSCRIPT_PIP_FLAGS to 4,
            SPOTIFY_LAB_PLAYBACK_UX_FLAGS to 5,
            SPOTIFY_LAB_DJ_CAR_FLAGS to 2,
            PLAYLIST_AD_AND_TRACKER_FLAG_KEYS to 10,
            SPOTIFY_LAB_AUTOMIX_CROSSFADE_FLAGS to 4,
            SPOTIFY_LAB_MUSIC_VIDEOS_FLAGS to 5,
            SPOTIFY_LAB_LYRICS_PRO_FLAGS to 5,
            SPOTIFY_LAB_JAM_SOCIAL_FLAGS to 4,
            AD_DISMISS_AND_STOP_FLAG_KEYS to 1,
            SPOTIFY_LAB_DIRECT_CHAT_FLAGS to 6,
            SPOTIFY_LAB_DJ_MIXING_FLAGS to 6,
            SPOTIFY_LAB_SNAKE_GESTURES_FLAGS to 5,
            SPOTIFY_LAB_CURATOR_COMMENTS_FLAGS to 6,
            SPOTIFY_LAB_VISUAL_ICONS_FLAGS to 4,
            SPOTIFY_LAB_BEAT_QUEUE_FLAGS to 4,
            SPOTIFY_LAB_IMPORT_BLENDS_FLAGS to 6,
            SPOTIFY_LAB_SMART_GLASSES_FLAGS to 2,
            SPOTIFY_LAB_INTERNAL_DEBUG_FLAGS to 4,
        )
        for ((keys, minCount) in flagGroups) {
            var resolved = 0
            for (cd in classes) {
                val b = cd.methods.firstOrNull { isFlagListBuilderWithAnyKey(it, keys) } ?: continue
                resolved += resolveFlagGettersByKeys(cd.type, b.implementation!!.instructions.toList(), keys).size
            }
            assertTrue(resolved >= minCount, "Flag group $keys resolved $resolved < $minCount")
        }
    }
}
