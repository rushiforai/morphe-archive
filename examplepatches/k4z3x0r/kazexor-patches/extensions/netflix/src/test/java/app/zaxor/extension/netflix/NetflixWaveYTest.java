/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixWaveYTest.java
// Java / Pure JVM JUnit 4 / Comprehensive unit tests for Netflix Wave Y engines

package app.zaxor.extension.netflix;

import android.view.KeyEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.LinkedHashMap;

import static org.junit.Assert.*;

public final class NetflixWaveYTest {

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixExternalSubtitles.resetForTest();
        NetflixCinemaHud.resetForTest();
        NetflixCinemaClock.resetForTest();
        NetflixPlayerToolbox.resetForTest();
        NetflixRuntime.cancelSleepTimer();
        NetflixSettings.markApplied(NetflixPatchFeature.AUDIO_VOLUME_BOOST.id);
        NetflixSettings.markApplied(NetflixPatchFeature.CUSTOM_SUBTITLE_STYLE.id);
        NetflixSettings.markApplied(NetflixPatchFeature.PLAYER_AB_LOOP.id);
        NetflixSettings.markApplied(NetflixPatchFeature.PERSISTENT_PLAYBACK_SPEED.id);
        NetflixSettings.markApplied(NetflixPatchFeature.DEFAULT_VIDEO_ZOOM.id);
        NetflixSettings.markApplied(NetflixPatchFeature.CINEMA_NIGHT_FILTER.id);
        NetflixSettings.markApplied(NetflixPatchFeature.VOLUME_KEY_SEEK.id);
        NetflixSettings.markApplied(NetflixPatchFeature.PLAYER_SWIPE_GESTURES.id);
        NetflixSettings.markApplied(NetflixPatchFeature.HORIZONTAL_SWIPE_SEEK.id);
    }

    @After
    public void tearDown() {
        NetflixRuntime.cancelSleepTimer();
        NetflixExternalSubtitles.resetForTest();
        NetflixCinemaHud.resetForTest();
        NetflixCinemaClock.resetForTest();
        NetflixPlayerToolbox.resetForTest();
        NetflixSettings.clearTestState();
    }

    // ---- 1. 5-Band Parametric Cinema Equalizer Studio ----

    @Test
    public void audioEqStudio_parsesClampsFormatsAndValidatesPresets() {
        assertArrayEquals(new int[]{0, 0, 0, 0, 0}, NetflixAudioEqStudio.parseBands(null));
        assertArrayEquals(new int[]{0, 0, 0, 0, 0}, NetflixAudioEqStudio.parseBands(""));
        assertArrayEquals(new int[]{12, -12, 0, 4, -3},
                NetflixAudioEqStudio.parseBands("99, -45, bad, 4, -3, 7"));
        assertEquals("6,-4,0,3,-12",
                NetflixAudioEqStudio.serializeBands(new int[]{6, -4, 0, 3, -99}));

        float[] floats = NetflixAudioEqStudio.toFloatGains("-4,-1,4,6,2");
        assertArrayEquals(new float[]{-4f, -1f, 4f, 6f, 2f}, floats, 0.0001f);
        assertEquals("+6 dB", NetflixAudioEqStudio.formatBandDb(6));
        assertEquals("0 dB", NetflixAudioEqStudio.formatBandDb(0));
        assertEquals("-12 dB", NetflixAudioEqStudio.formatBandDb(-99));
        assertEquals("-4/-1/+4/+6/+2 dB", NetflixAudioEqStudio.formatSummary("-4,-1,4,6,2"));

        int[][] presets = {
                NetflixAudioEqStudio.PRESET_FLAT,
                NetflixAudioEqStudio.PRESET_WHISPER_VOCAL,
                NetflixAudioEqStudio.PRESET_ANIME_OST,
                NetflixAudioEqStudio.PRESET_CINEMA_IMAX,
                NetflixAudioEqStudio.PRESET_LATE_NIGHT_SAFE,
        };
        for (int[] p : presets) {
            assertEquals(NetflixAudioEqStudio.BAND_COUNT, p.length);
            for (int db : p) {
                assertTrue(db >= NetflixAudioEqStudio.MIN_DB && db <= NetflixAudioEqStudio.MAX_DB);
            }
        }
    }

    @Test
    public void audioDsp_acceptsCustomEqPresetInSettings() {
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_VOLUME_BOOST, true);
        NetflixSettings.setCustomEqBands("6,3,0,2,3");
        NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CUSTOM);
        assertEquals(NetflixAudioDsp.PRESET_CUSTOM, NetflixSettings.getAudioDspPreset());
        assertEquals("6,3,0,2,3", NetflixSettings.getCustomEqBands());
        assertEquals(NetflixAudioDsp.PRESET_CUSTOM, NetflixAudioDsp.getEffectiveDspPreset());
    }

    // ---- 2. Subtitle Auto-Loop Cue, Transcript Lookup & 1-Tap Dictionary ----

    @Test
    public void externalSubtitles_findCueAtAutoLoopRangeAndDictionaryUrls() {
        String srt = "1\n00:00:03,000 --> 00:00:06,200\nHello world!\n\n"
                + "2\n00:00:12,000 --> 00:00:15,500\nSecond sentence.\n";
        assertEquals(2, NetflixExternalSubtitles.loadFromContent("ep01.srt", srt));
        assertEquals(2, NetflixExternalSubtitles.getLoadedCues().size());

        NetflixExternalSubtitles.Cue hit = NetflixExternalSubtitles.findCueAt(4_000L);
        assertNotNull(hit);
        assertEquals(3_000L, hit.startMs);
        assertEquals(6_200L, hit.endMs);
        assertEquals("Hello world!", hit.text);
        assertNull(NetflixExternalSubtitles.findCueAt(9_000L));

        // Explicit range loop via NetflixPlayerToolbox.setLoopRangeMs
        NetflixPlayerToolbox.setLoopRangeMs(3_000L, 6_200L);
        assertTrue(NetflixPlayerToolbox.isAbLoopActive());
        assertEquals(3_000L, NetflixPlayerToolbox.getLoopStartMs());
        assertEquals(6_200L, NetflixPlayerToolbox.getLoopEndMs());

        // Short span clamping enforces minimum >= 900ms
        NetflixPlayerToolbox.setLoopRangeMs(5_000L, 5_100L);
        assertTrue(NetflixPlayerToolbox.isAbLoopActive());
        assertEquals(5_900L, NetflixPlayerToolbox.getLoopEndMs());

        // 1-Tap Dictionary URL generation & sanitization
        assertEquals("", NetflixExternalSubtitles.buildDictionaryUrl(NetflixExternalSubtitles.DICT_GOOGLE, "   "));
        assertEquals("", NetflixExternalSubtitles.buildDictionaryUrl("unknown", "hello"));
        assertEquals("https://translate.google.com/?sl=auto&tl=vi&text=Hello+world&op=translate",
                NetflixExternalSubtitles.buildDictionaryUrl(NetflixExternalSubtitles.DICT_GOOGLE, "<i>Hello\nworld\u202E</i>"));
        assertEquals("https://dictionary.cambridge.org/search/direct/?datasetsearch=english&q=resilient",
                NetflixExternalSubtitles.buildDictionaryUrl(NetflixExternalSubtitles.DICT_CAMBRIDGE, "resilient"));
        assertEquals("https://jisho.org/search/%E5%A4%A7%E4%B8%88%E5%A4%AB",
                NetflixExternalSubtitles.buildDictionaryUrl(NetflixExternalSubtitles.DICT_JISHO, "大丈夫"));
        assertEquals("https://en.dict.naver.com/#/search?query=cinema",
                NetflixExternalSubtitles.buildDictionaryUrl(NetflixExternalSubtitles.DICT_NAVER, "cinema"));
    }

    // ---- 3. OLED Burn-In-Safe Cinema Clock Badge ----

    @Test
    public void cinemaClock_formatsBatteryChargingAndSleepModesCleanly() {
        assertEquals("22:45", NetflixCinemaClock.formatBadgeText("22:45", -1, false, 0, 0));
        assertEquals("22:45  ·  🔋64%", NetflixCinemaClock.formatBadgeText("22:45", 64, false, 0, 0));
        assertEquals("22:45  ·  ⚡98%  ·  💤15m", NetflixCinemaClock.formatBadgeText("22:45", 98, true, 15, 0));
        assertEquals("22:45  ·  🔋42%  ·  💤2Ep", NetflixCinemaClock.formatBadgeText("22:45", 42, false, 30, 2));
        String formattedTime = NetflixCinemaClock.formatCurrentTime(0L);
        assertEquals(5, formattedTime.length());
        assertEquals(':', formattedTime.charAt(2));
    }

    // ---- 4. Hardware Keyboard / Tablet / DeX / Bluetooth Remote KeyMapper ----

    @Test
    public void keyMapper_resolvesShortcutsZoomCycleAndSpeedSteps() {
        assertEquals(NetflixKeyMapper.ACTION_SEEK_BACK, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_J));
        assertEquals(NetflixKeyMapper.ACTION_SEEK_BACK, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_DPAD_LEFT));
        assertEquals(NetflixKeyMapper.ACTION_SEEK_FWD, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_L));
        assertEquals(NetflixKeyMapper.ACTION_SEEK_FWD, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_DPAD_RIGHT));
        assertEquals(NetflixKeyMapper.ACTION_SPEED_DOWN, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_LEFT_BRACKET));
        assertEquals(NetflixKeyMapper.ACTION_SPEED_UP, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_RIGHT_BRACKET));
        assertEquals(NetflixKeyMapper.ACTION_TOGGLE_HUD, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_S));
        assertEquals(NetflixKeyMapper.ACTION_TOGGLE_CLOCK, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_T));
        assertEquals(NetflixKeyMapper.ACTION_CYCLE_ZOOM, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_Z));
        assertEquals(NetflixKeyMapper.ACTION_BOOKMARK, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_B));
        assertEquals(NetflixKeyMapper.ACTION_PREV_CUE, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_P));
        assertEquals(NetflixKeyMapper.ACTION_NEXT_CUE, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_N));
        assertEquals(NetflixKeyMapper.ACTION_LOOP_CUE, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_A));
        assertEquals(NetflixKeyMapper.ACTION_OPEN_TOOLBOX, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_X));
        assertEquals(NetflixKeyMapper.ACTION_NONE, NetflixKeyMapper.resolveShortcutAction(KeyEvent.KEYCODE_SPACE));

        // Zoom cycle: 100 -> 110 -> 120 -> 0 -> 100
        assertEquals(110, NetflixKeyMapper.computeNextZoomCycle(100));
        assertEquals(120, NetflixKeyMapper.computeNextZoomCycle(110));
        assertEquals(0, NetflixKeyMapper.computeNextZoomCycle(120));
        assertEquals(100, NetflixKeyMapper.computeNextZoomCycle(0));
        assertEquals(100, NetflixKeyMapper.computeNextZoomCycle(135));

        // Speed steps honor floor (50) and configured slider max
        NetflixSettings.setSpeedSliderMaxX10(20);
        assertEquals(50, NetflixKeyMapper.computeSteppedSpeedX100(50, -25));
        assertEquals(125, NetflixKeyMapper.computeSteppedSpeedX100(100, 25));
        assertEquals(200, NetflixKeyMapper.computeSteppedSpeedX100(200, 25));
    }

    // ---- 5. Gesture Sensitivity & Horizontal Seek Span Math ----

    @Test
    public void playerGestures_scalesSensitivityClampsSeekSpanAndOledFloor() {
        assertEquals(0.01f, NetflixPlayerGestures.MIN_OLED_BRIGHTNESS, 0.0001f);
        assertEquals(0.70f, NetflixPlayerGestures.computeScaledDeltaRatio(1.0f, 70), 0.0001f);
        assertEquals(1.40f, NetflixPlayerGestures.computeScaledDeltaRatio(1.0f, 140), 0.0001f);
        assertEquals(0.50f, NetflixPlayerGestures.computeScaledDeltaRatio(1.0f, 10), 0.0001f);
        assertEquals(1.80f, NetflixPlayerGestures.computeScaledDeltaRatio(1.0f, 500), 0.0001f);

        assertEquals(30_000L, NetflixPlayerGestures.computeSeekDeltaMs(0.5f, 60));
        assertEquals(-150_000L, NetflixPlayerGestures.computeSeekDeltaMs(-0.5f, 300));
        assertEquals(30_000L, NetflixPlayerGestures.computeSeekDeltaMs(1.0f, 5));
        assertEquals(300_000L, NetflixPlayerGestures.computeSeekDeltaMs(1.0f, 999));
    }

    // ---- 6. Per-Title Memory v2 (6-Field) + v1 Backward Compat + Watch Summary ----

    @Test
    public void perTitleMemory_supportsV1BackCompatV2RoundTripAndWrappedReport() {
        // Legacy v1 4-column line parses with ZOOM_UNSET so user zoom is preserved
        LinkedHashMap<String, NetflixPerTitleMemory.TitleProfile> legacy =
                NetflixPerTitleMemory.parse("One Piece|125|dialogue|20");
        assertEquals(1, legacy.size());
        NetflixPerTitleMemory.TitleProfile v1 = legacy.get("one piece");
        assertNotNull(v1);
        assertEquals(125, v1.speedX100);
        assertEquals(NetflixAudioDsp.PRESET_DIALOGUE, v1.dspPreset);
        assertEquals(20, v1.nightDimPct);
        assertEquals(0, v1.audioBoostDb);
        assertEquals(NetflixPerTitleMemory.ZOOM_UNSET, v1.videoZoomPct);
        assertEquals(0, v1.darkLiftPct);

        // Full v2 7-column round-trip
        NetflixPerTitleMemory.TitleProfile v2 = new NetflixPerTitleMemory.TitleProfile(
                "Dune Part Two", 100, NetflixAudioDsp.PRESET_CUSTOM, 0, 9, 115, 30);
        LinkedHashMap<String, NetflixPerTitleMemory.TitleProfile> map =
                NetflixPerTitleMemory.upsertLru(legacy, v2);
        String raw = NetflixPerTitleMemory.serialize(map);
        LinkedHashMap<String, NetflixPerTitleMemory.TitleProfile> restored = NetflixPerTitleMemory.parse(raw);
        NetflixPerTitleMemory.TitleProfile dune = restored.get("dune part two");
        assertNotNull(dune);
        assertEquals(100, dune.speedX100);
        assertEquals(NetflixAudioDsp.PRESET_CUSTOM, dune.dspPreset);
        assertEquals(9, dune.audioBoostDb);
        assertEquals(115, dune.videoZoomPct);
        assertEquals(30, dune.darkLiftPct);

        // Live application updates all 6 fields for v2, preserves zoom for v1
        NetflixPerTitleMemory.applyProfileLive(null, dune);
        assertEquals(NetflixAudioDsp.PRESET_CUSTOM, NetflixSettings.getAudioDspPreset());
        assertEquals(9, NetflixSettings.getAudioBoostDb());
        assertEquals(115, NetflixSettings.getVideoZoomPercent());
        assertEquals(30, NetflixSettings.getDarkSceneLiftPercent());

        NetflixPerTitleMemory.applyProfileLive(null, v1);
        assertEquals(115, NetflixSettings.getVideoZoomPercent());
        assertEquals(20, NetflixSettings.getNightDimPercent());

        // Local Cinema Wrapped report formatting
        NetflixBingeAnalytics.WeeklySummary weekly =
                new NetflixBingeAnalytics.WeeklySummary(420, 60, 125, "▁▃▅█▄▂▅");
        String report = NetflixPerTitleMemory.formatWatchSummaryReport(weekly, 37_800L, 4, 18, 9);
        assertTrue(report.contains("10h 30m"));
        assertTrue(report.contains("420 min (Avg 60 min/day, Peak 125 min)"));
        assertTrue(report.contains("[▁▃▅█▄▂▅]"));
        assertTrue(report.contains("Saved Per-Title Profiles: 4 / 200"));
        assertTrue(report.contains("Anki Study Quotes: 18"));
        assertTrue(report.contains("Scene Bookmarks: 9"));
    }

    // ---- 7. Wave Y Typed JSON Backup & Restore Round-Trip ----

    @Test
    public void waveYSettings_surviveTypedJsonBackupRoundTrip() {
        NetflixSettings.setAudioDspPreset(NetflixAudioDsp.PRESET_CUSTOM);
        NetflixSettings.setCustomEqBands("-4,-1,4,6,2");
        NetflixSettings.setShowCinemaClock(true);
        NetflixSettings.setKeyboardShortcutsEnabled(false);
        NetflixSettings.setSwipeSeekRangeSec(60);
        NetflixSettings.setGestureSensitivityPct(140);

        String exported = NetflixSettings.exportJson();
        NetflixSettings.resetAllToDefaults();
        assertEquals(NetflixAudioDsp.PRESET_OFF, NetflixSettings.getAudioDspPreset());
        assertEquals(NetflixAudioEqStudio.DEFAULT_BANDS, NetflixSettings.getCustomEqBands());
        assertFalse(NetflixSettings.isShowCinemaClock());
        assertTrue(NetflixSettings.isKeyboardShortcutsEnabled());
        assertEquals(120, NetflixSettings.getSwipeSeekRangeSec());
        assertEquals(100, NetflixSettings.getGestureSensitivityPct());

        int restored = NetflixSettings.importJson(exported);
        assertTrue("Expected >= 6 restored Wave Y keys, got " + restored, restored >= 6);
        assertEquals(NetflixAudioDsp.PRESET_CUSTOM, NetflixSettings.getAudioDspPreset());
        assertEquals("-4,-1,4,6,2", NetflixSettings.getCustomEqBands());
        assertTrue(NetflixSettings.isShowCinemaClock());
        assertFalse(NetflixSettings.isKeyboardShortcutsEnabled());
        assertEquals(60, NetflixSettings.getSwipeSeekRangeSec());
        assertEquals(140, NetflixSettings.getGestureSensitivityPct());
    }
}
