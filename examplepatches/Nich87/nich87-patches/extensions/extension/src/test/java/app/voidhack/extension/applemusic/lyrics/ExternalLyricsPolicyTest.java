package app.voidhack.extension.applemusic.lyrics;

import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import app.voidhack.extension.applemusic.lyrics.ExternalLyricsPolicy.LoadAction;
import app.voidhack.extension.applemusic.lyrics.ExternalLyricsPolicy.NativeFallbackAction;
import app.voidhack.extension.applemusic.lyrics.ExternalLyricsPolicy.Scope;
import app.voidhack.extension.applemusic.lyrics.LrclibModels.OverrideMode;

import static app.voidhack.extension.applemusic.lyrics.ExternalLyricsPolicy.Scope.ALL_TRACKS;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class ExternalLyricsPolicyTest {

    @Test
    public void predeterminedScopeLeavesUnassignedAndUnavailableRecordingsNative() {
        assertNativeOnly(null, true, true, true, -1, false);
        assertNativeOnly(OverrideMode.AUTO, true, true, true, -1, false);
        assertNativeOnly(OverrideMode.FORCE_OFFICIAL, true, true, true, -1, false);
        assertNativeOnly(OverrideMode.FORCE_LOCAL_LRC, true, true, true, -1, false);
        assertNativeOnly(OverrideMode.FORCE_LOCAL_LRC, false, true, true, -1, true);
        assertNativeOnly(OverrideMode.FORCE_LRCLIB_ID, true, true, true, 0, false);
        assertNativeOnly(OverrideMode.FORCE_LRCLIB_ID, true, false, true, 12, false);
        assertNativeOnly(OverrideMode.FORCE_LRCLIB_AUTO, true, false, true, -1, false);
        assertNativeOnly(OverrideMode.FORCE_EXTERNAL_AUTO, true, false, false, -1, false);
        assertFalse(ExternalLyricsPolicy.shouldShowPlaybackExternalUi(true, true));
        assertFalse(ExternalLyricsPolicy.shouldKeepControlsVisible(
                true, true, true, LrclibModels.LyricsSource.NONE, false, false));
    }

    private static void assertNativeOnly(OverrideMode mode, boolean local, boolean lrclib,
            boolean folder, long pin, boolean file) {
        assertFalse(ExternalLyricsPolicy.isPredeterminedTrackEligible(local, lrclib, folder, mode, pin, file));
        for (boolean official : new boolean[]{true, false}) {
            assertEquals(official, ExternalLyricsPolicy.shouldEnableLyricsButton(
                    Scope.NATIVE_ONLY, official, local, lrclib, mode, pin));
            assertTrue(ExternalLyricsPolicy.shouldTryCustomLyricsFirst(
                    Scope.NATIVE_ONLY, local, lrclib, folder, null, null, mode, pin, false, false));
            assertEquals(LoadAction.NATIVE_LOAD, ExternalLyricsPolicy.decideOnLoad(
                    Scope.NATIVE_ONLY, local, lrclib, folder, null, null, mode, pin,
                    official, false, false, false).action);
            assertEquals(NativeFallbackAction.KEEP_NATIVE, ExternalLyricsPolicy.decideOnNativeResult(
                    Scope.NATIVE_ONLY, local, lrclib, folder, null, null, mode, pin, official, 0, false).action);
            assertNull(ExternalLyricsPolicy.computePrefetchPlan(Scope.NATIVE_ONLY, local, lrclib,
                    false, folder, null, null, mode, pin, official, false, false));
        }
    }

    @Test
    public void predeterminedSourcesRouteOnlyToAssignedProviderAndFallBackWhenNativeLyricsExist() {
        assertAssigned(OverrideMode.FORCE_LOCAL_LRC, true, true, true, LoadAction.LOAD_PER_SONG_LOCAL);
        assertAssigned(OverrideMode.FORCE_LRCLIB_ID, true, true, true, LoadAction.FETCH_PINNED_LRCLIB);
        assertAssigned(OverrideMode.FORCE_LRCLIB_AUTO, true, true, true, LoadAction.FETCH_AUTO_LRCLIB);
        assertAssigned(OverrideMode.FORCE_EXTERNAL_AUTO, true, false, true, LoadAction.FETCH_LOCAL_FOLDER);
        assertAssigned(OverrideMode.FORCE_EXTERNAL_AUTO, false, true, false, LoadAction.FETCH_AUTO_LRCLIB);
        assertAssigned(OverrideMode.FORCE_EXTERNAL_AUTO, true, true, true, LoadAction.FETCH_LOCAL_FOLDER);
    }

    private static void assertAssigned(OverrideMode mode, boolean local, boolean lrclib,
            boolean folder, LoadAction expected) {
        assertTrue(ExternalLyricsPolicy.isPredeterminedTrackEligible(local, lrclib, folder, mode, 19, true));
        assertTrue(ExternalLyricsPolicy.shouldEnableLyricsButton(Scope.PREDETERMINED, false, local, lrclib, mode, 19));
        LrclibModels.FallbackMode priority = LrclibModels.FallbackMode.PREFER_LRCLIB;
        assertFalse(ExternalLyricsPolicy.shouldTryCustomLyricsFirst(
                Scope.PREDETERMINED, local, lrclib, folder, null, priority, mode, 19, false, false));
        for (boolean hasOfficial : new boolean[]{true, false}) {
            for (boolean hasCustom : new boolean[]{true, false}) {
                ExternalLyricsPolicy.LoadDecision load = ExternalLyricsPolicy.decideOnLoad(
                        Scope.PREDETERMINED, local, lrclib, folder, null, priority, mode, 19,
                        hasOfficial, hasCustom, false, false);
                assertEquals(expected, load.action);
                assertEquals(hasOfficial || hasCustom, load.fallbackToOfficialOnMiss);
            }
        }
        assertEquals(mode == OverrideMode.FORCE_EXTERNAL_AUTO ? NativeFallbackAction.KEEP_NATIVE
                        : NativeFallbackAction.DROP_STALE_NATIVE,
                ExternalLyricsPolicy.decideOnNativeResult(Scope.PREDETERMINED, local, lrclib, folder,
                        null, priority, mode, 19, true, 0, false).action);
        ExternalLyricsPolicy.PrefetchDecision prefetch = ExternalLyricsPolicy.computePrefetchPlan(
                Scope.PREDETERMINED, local, lrclib, false, folder, null, priority, mode, 19, true, false, false);
        assertNotNull(prefetch);
        assertEquals(expected == LoadAction.LOAD_PER_SONG_LOCAL, prefetch.checkLocalFile);
        assertEquals(expected == LoadAction.FETCH_LOCAL_FOLDER, prefetch.checkLocalFolder);
        assertEquals(lrclib && mode != OverrideMode.FORCE_LOCAL_LRC, prefetch.checkLrclib);
        assertEquals(expected == LoadAction.FETCH_PINNED_LRCLIB ? 19 : -1, prefetch.pinnedId);
        assertTrue(prefetch.fallbackToOfficialOnMiss);
    }

    @Test
    public void predeterminedAutomaticHonorsNativeFirstAndSyncedUpgradePriorities() {
        OverrideMode mode = OverrideMode.FORCE_EXTERNAL_AUTO;
        LrclibModels.LocalLrcPriority priority = LrclibModels.LocalLrcPriority.MISSING_AND_UNSYNCED;
        assertTrue(ExternalLyricsPolicy.shouldTryCustomLyricsFirst(
                Scope.PREDETERMINED, true, true, true, priority, null, mode, -1, false, false));
        assertEquals(LoadAction.NATIVE_LOAD, ExternalLyricsPolicy.decideOnLoad(Scope.PREDETERMINED,
                true, true, true, priority, null, mode, -1, true, false, false, false).action);
        ExternalLyricsPolicy.NativeFallbackDecision decision = ExternalLyricsPolicy.decideOnNativeResult(
                Scope.PREDETERMINED, true, true, true, priority, null, mode, -1, true, 0, false);
        assertEquals(NativeFallbackAction.FETCH_LOCAL_FOLDER, decision.action);
        assertTrue(decision.requireSynced);
        assertTrue(decision.continueToLrclibOnFolderMiss);
        assertEquals(LoadAction.NATIVE_LOAD, ExternalLyricsPolicy.decideOnLoad(Scope.PREDETERMINED,
                true, false, true, priority, null, mode, -1, false, false, false, true).action);
    }

    @Test
    public void recordingOverridesWinOverExplicitArtistAndTitleRules() {
        Map<String, LrclibModels.TrackOverride> rules = new HashMap<>();
        String title = "Cello Suite No. 1";
        LrclibModels.TrackQuery first = new LrclibModels.TrackQuery("123", 123, 1, title, "Player A", "", 0, false, false);
        LrclibModels.TrackQuery second = new LrclibModels.TrackQuery("456", 456, 2, title, "Player A", "", 0, false, false);
        LrclibModels.TrackQuery third = new LrclibModels.TrackQuery("789", 789, 3, title, "Player B", "", 0, false, false);
        LrclibModels.TrackOverride exact = new LrclibModels.TrackOverride(first.trackKey, title, first.artist,
                OverrideMode.AUTO, -1, 200, 1);
        rules.put(exact.trackKey, exact);
        assertNull(LrclibMatcher.findOverride(rules, second));
        String artistKey = LrclibMatcher.metadataTrackKey(" Cello Suite No 1 ", "PLAYER A");
        assertEquals("meta:cello suite no 1|player a", artistKey);
        LrclibModels.TrackOverride artist = new LrclibModels.TrackOverride(artistKey, title, first.artist,
                OverrideMode.FORCE_LOCAL_LRC, -1, 0, 2);
        rules.put(artistKey, artist);
        assertNull(LrclibMatcher.findOverride(rules, third));
        String titleKey = LrclibMatcher.metadataTrackKey(title, "");
        LrclibModels.TrackOverride wildcard = new LrclibModels.TrackOverride(titleKey, title, "",
                OverrideMode.FORCE_EXTERNAL_AUTO, -1, 0, 3);
        rules.put(titleKey, wildcard);
        assertEquals(exact, LrclibMatcher.findOverride(rules, first));
        assertEquals(artist, LrclibMatcher.findOverride(rules, second));
        assertEquals(wildcard, LrclibMatcher.findOverride(rules, third));
        assertEquals("", LrclibMatcher.metadataTrackKey("...", "Player A"));

        // Manual entry with an explicit artist must not fall back to a broader title-only rule.
        String manualOtherArtistKey = LrclibMatcher.metadataTrackKey(title, "Player B");
        LrclibModels.TrackQuery manualOtherArtist = new LrclibModels.TrackQuery(
                manualOtherArtistKey, 0, 0, title, "Player B", "", 0, false, false);
        assertNull(LrclibMatcher.findOverride(rules, manualOtherArtist));
        assertFalse(LrclibMatcher.matchesAssignment(rules, titleKey, manualOtherArtist));
        LrclibModels.TrackQuery manualSameTitleOnly = new LrclibModels.TrackQuery(
                titleKey, 0, 0, title, "", "", 0, false, false);
        assertEquals(wildcard, LrclibMatcher.findOverride(rules, manualSameTitleOnly));
    }

    @Test
    public void metadataEditsKeepTheRuleKeyAndReloadOnlyRecordingsUsingIt() {
        Map<String, LrclibModels.TrackOverride> rules = new HashMap<>();
        LrclibModels.TrackQuery playing = new LrclibModels.TrackQuery(
                "123", 123, 7, "Song", "Artist", "Album", 212, true, false, true);
        LrclibModels.TrackOverride rule = new LrclibModels.TrackOverride(
                "meta:song|artist", "Song", "Artist", OverrideMode.FORCE_EXTERNAL_AUTO, -1, 100, 1);
        rules.put(rule.trackKey, rule);
        LrclibModels.TrackQuery target = playing.forAssignment(LrclibMatcher.findOverride(rules, playing));
        assertEquals(rule.trackKey, target.trackKey);
        assertEquals(playing.title, target.title);
        assertEquals(playing.artist, target.artist);
        assertEquals(playing.album, target.album);
        assertEquals(playing.durationSec, target.durationSec);
        assertFalse(LrclibMatcher.matchesAssignment(rules, "456", playing));
        assertFalse(LrclibMatcher.matchesAssignment(rules, "meta:song|other", playing));
        assertFalse(LrclibMatcher.matchesAssignment(rules, "meta:song|", playing));
        assertTrue(LrclibMatcher.matchesAssignment(rules, rule.trackKey, playing));
        rules.remove(rule.trackKey);
        assertTrue(LrclibMatcher.matchesAssignment(rules, rule.trackKey, playing));
        assertTrue(LrclibMatcher.matchesAssignment(rules, "meta:song|", playing));
        LrclibModels.TrackOverride exact = new LrclibModels.TrackOverride(
                "123", "Song", "Artist", OverrideMode.FORCE_OFFICIAL, -1, 0, 2);
        rules.put(exact.trackKey, exact);
        assertFalse(LrclibMatcher.matchesAssignment(rules, rule.trackKey, playing));
        assertTrue(LrclibMatcher.matchesAssignment(rules, exact.trackKey, playing));
    }

    @Test
    public void nativeReloadMarksEmptyTracksForRenderingWhenAssignmentOrProvidersDisappear() {
        for (boolean enabled : new boolean[]{false, true}) {
            Scope scope = enabled ? Scope.NATIVE_ONLY : ALL_TRACKS;
            ExternalLyricsPolicy.LoadDecision load = ExternalLyricsPolicy.decideOnLoad(
                    scope, enabled, enabled, false, null, null, OverrideMode.AUTO, -1,
                    false, false, false, false);
            assertEquals(LoadAction.NATIVE_LOAD, load.action);
            assertTrue(load.markNoneOnNative);
            assertFalse(ExternalLyricsPolicy.shouldShowPlaybackExternalUi(enabled, enabled));
            assertFalse(ExternalLyricsPolicy.decideOnLoad(scope, enabled, enabled, false, null, null,
                    OverrideMode.AUTO, -1, false, true, false, false).markNoneOnNative);
        }
    }

    @Test
    public void playbackLookupMustStillMatchTheRequestedSourceAndPin() {
        LrclibModels.TrackOverride pin = new LrclibModels.TrackOverride(
                "123", "Song", "", OverrideMode.FORCE_LRCLIB_ID, 41, 0, 1);
        for (boolean restricted : new boolean[]{false, true}) {
            assertTrue(ExternalLyricsPolicy.allowsLrclibLookup(restricted, true, pin, 41));
            assertFalse(ExternalLyricsPolicy.allowsLrclibLookup(restricted, true, pin, 42));
            assertFalse(ExternalLyricsPolicy.allowsLrclibLookup(restricted, true, null, 41));
            assertFalse(ExternalLyricsPolicy.allowsLrclibLookup(restricted, true, pin, -1));
        }
        assertFalse(ExternalLyricsPolicy.allowsLrclibLookup(true, true, null, -1));
        assertTrue(ExternalLyricsPolicy.allowsLrclibLookup(false, true, null, -1));
        for (OverrideMode mode : new OverrideMode[]{OverrideMode.FORCE_LOCAL_LRC, OverrideMode.FORCE_OFFICIAL,
                OverrideMode.FORCE_EXTERNAL_AUTO, OverrideMode.FORCE_LRCLIB_AUTO}) {
            LrclibModels.TrackOverride assignment = new LrclibModels.TrackOverride(
                    "123", "Song", "", mode, -1, 0, 1);
            assertEquals(mode == OverrideMode.FORCE_EXTERNAL_AUTO || mode == OverrideMode.FORCE_LRCLIB_AUTO,
                    ExternalLyricsPolicy.allowsLrclibLookup(true, true, assignment, -1));
        }
    }

    @Test
    public void sourceSheetHighlightsStoredExternalAutoEvenWhenProvidersAreSwitchedOff() {
        LrclibModels.TrackOverride rule = new LrclibModels.TrackOverride(
                "meta:song|", "Song", "", OverrideMode.FORCE_EXTERNAL_AUTO, -1, 0, 1);
        assertEquals(OverrideMode.FORCE_EXTERNAL_AUTO,
                ExternalLyricsPolicy.selectedSourceSheetMode(rule, false, true));
        assertEquals(OverrideMode.FORCE_EXTERNAL_AUTO,
                ExternalLyricsPolicy.selectedSourceSheetMode(rule, false, false));
        assertEquals(OverrideMode.AUTO, ExternalLyricsPolicy.selectedSourceSheetMode(null, true, true));
    }

    @Test
    public void effectiveOverrideModeDegradesDisabledProviderToAuto() {
        assertEquals(
                LrclibModels.OverrideMode.AUTO,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO, -1L, true, false));
        assertEquals(
                LrclibModels.OverrideMode.AUTO,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 42L, true, false));
        assertEquals(
                LrclibModels.OverrideMode.FORCE_LOCAL_LRC,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L, true, false));

        assertEquals(
                LrclibModels.OverrideMode.AUTO,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L, false, true));
        assertEquals(
                LrclibModels.OverrideMode.FORCE_LRCLIB_ID,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 42L, false, true));
        assertEquals(
                LrclibModels.OverrideMode.AUTO,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 0L, false, true));

        assertEquals(
                LrclibModels.OverrideMode.FORCE_OFFICIAL,
                ExternalLyricsPolicy.effectiveOverrideMode(
                        LrclibModels.OverrideMode.FORCE_OFFICIAL, -1L, true, false));
    }

    @Test
    public void lyricsButtonUnlockedWheneverAnyProviderIsEnabledExceptForceOfficial() {
        assertFalse(ExternalLyricsPolicy.shouldEnableLyricsButton(
                ALL_TRACKS, false, false, false, LrclibModels.OverrideMode.AUTO, -1L));
        assertTrue(ExternalLyricsPolicy.shouldEnableLyricsButton(
                ALL_TRACKS, true, false, false, LrclibModels.OverrideMode.AUTO, -1L));

        assertTrue(ExternalLyricsPolicy.shouldEnableLyricsButton(
                ALL_TRACKS, false, true, false, LrclibModels.OverrideMode.AUTO, -1L));
        assertTrue(ExternalLyricsPolicy.shouldEnableLyricsButton(
                ALL_TRACKS, false, false, true, LrclibModels.OverrideMode.AUTO, -1L));
        assertFalse(ExternalLyricsPolicy.shouldEnableLyricsButton(
                ALL_TRACKS, false, true, false, LrclibModels.OverrideMode.FORCE_OFFICIAL, -1L));
        assertTrue(ExternalLyricsPolicy.shouldEnableLyricsButton(
                ALL_TRACKS, true, true, false, LrclibModels.OverrideMode.FORCE_OFFICIAL, -1L));
    }

    @Test
    public void localOnlyNeverTriggersLrclibOnLoadInAnyMode() {
        for (LrclibModels.LocalLrcPriority prio : LrclibModels.LocalLrcPriority.values()) {
            for (LrclibModels.FallbackMode mode : LrclibModels.FallbackMode.values()) {
                for (LrclibModels.OverrideMode ov : LrclibModels.OverrideMode.values()) {
                    for (boolean folder : new boolean[]{false, true}) {
                        for (boolean hasOfficial : new boolean[]{false, true}) {
                            for (boolean hasCustom : new boolean[]{false, true}) {
                                ExternalLyricsPolicy.LoadDecision d = ExternalLyricsPolicy.decideOnLoad(
                                        ALL_TRACKS, true, false, folder, prio, mode, ov, 99L,
                                        hasOfficial, hasCustom, false, false);
                                assertFalse("LRCLIB action must never occur when LRCLIB is disabled",
                                        d.action == ExternalLyricsPolicy.LoadAction.FETCH_AUTO_LRCLIB
                                                || d.action == ExternalLyricsPolicy.LoadAction.FETCH_PINNED_LRCLIB);
                                assertFalse("Folder miss must never fall back to LRCLIB when disabled",
                                        d.fallbackToLrclibOnFolderMiss);
                                assertFalse("Loading state must never claim LRCLIB when disabled",
                                        d.markLoadingLrclib);
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void localOnlyNeverTriggersLrclibOnNativeFallbackOrPrefetch() {
        for (LrclibModels.LocalLrcPriority prio : LrclibModels.LocalLrcPriority.values()) {
            for (LrclibModels.FallbackMode mode : LrclibModels.FallbackMode.values()) {
                for (LrclibModels.OverrideMode ov : LrclibModels.OverrideMode.values()) {
                    for (boolean folder : new boolean[]{false, true}) {
                        for (boolean hasSong : new boolean[]{false, true}) {
                            for (long timing : new long[]{0L, 1L, 2L}) {
                                ExternalLyricsPolicy.NativeFallbackDecision n =
                                        ExternalLyricsPolicy.decideOnNativeResult(
                                                ALL_TRACKS, true, false, folder, prio, mode, ov, 77L,
                                                hasSong, timing, false);
                                assertFalse(n.action == ExternalLyricsPolicy.NativeFallbackAction.FETCH_AUTO_LRCLIB);
                                assertFalse(n.continueToLrclibOnFolderMiss);
                            }
                        }

                        for (boolean hasOfficial : new boolean[]{false, true}) {
                            for (boolean hasSynced : new boolean[]{false, true}) {
                                ExternalLyricsPolicy.PrefetchDecision p =
                                        ExternalLyricsPolicy.computePrefetchPlan(
                                                ALL_TRACKS, true, false, false, folder, prio, mode, ov, 77L,
                                                hasOfficial, false, hasSynced);
                                if (p != null) {
                                    assertFalse("Prefetch must never query LRCLIB when disabled", p.checkLrclib);
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    @Test
    public void lrclibOnlyNeverTouchesLocalFilesOrFolder() {
        for (LrclibModels.LocalLrcPriority prio : LrclibModels.LocalLrcPriority.values()) {
            for (LrclibModels.FallbackMode mode : LrclibModels.FallbackMode.values()) {
                for (LrclibModels.OverrideMode ov : LrclibModels.OverrideMode.values()) {
                    for (boolean hasOfficial : new boolean[]{false, true}) {
                        ExternalLyricsPolicy.LoadDecision d = ExternalLyricsPolicy.decideOnLoad(
                                ALL_TRACKS, false, true, true, prio, mode, ov, 55L,
                                hasOfficial, false, false, false);
                        assertFalse(d.action == ExternalLyricsPolicy.LoadAction.LOAD_PER_SONG_LOCAL);
                        assertFalse(d.action == ExternalLyricsPolicy.LoadAction.FETCH_LOCAL_FOLDER);
                        assertFalse(d.markLoadingLocal);

                        ExternalLyricsPolicy.NativeFallbackDecision n =
                                ExternalLyricsPolicy.decideOnNativeResult(
                                        ALL_TRACKS, false, true, true, prio, mode, ov, 55L,
                                        hasOfficial, 0L, false);
                        assertFalse(n.action == ExternalLyricsPolicy.NativeFallbackAction.FETCH_LOCAL_FOLDER);

                        ExternalLyricsPolicy.PrefetchDecision p =
                                ExternalLyricsPolicy.computePrefetchPlan(
                                        ALL_TRACKS, false, true, false, true, prio, mode, ov, 55L,
                                        hasOfficial, false, false);
                        if (p != null) {
                            assertFalse(p.checkLocalFile);
                            assertFalse(p.checkLocalFolder);
                        }
                    }
                }
            }
        }
    }

    @Test
    public void localOnlyMissingOfficialWithoutFolderEmitsNoneImmediately() {
        ExternalLyricsPolicy.LoadDecision d = ExternalLyricsPolicy.decideOnLoad(
                ALL_TRACKS, true, false, false,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                false, false, false, false);
        assertEquals(ExternalLyricsPolicy.LoadAction.EMIT_NONE, d.action);

        assertNull(ExternalLyricsPolicy.computePrefetchPlan(
                ALL_TRACKS, true, false, false, false,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                false, false, false));
    }

    @Test
    public void localOnlyWithFolderChecksFolderAndFallsBackToOfficial() {
        ExternalLyricsPolicy.LoadDecision prefer = ExternalLyricsPolicy.decideOnLoad(
                ALL_TRACKS, true, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                true, false, false, false);
        assertEquals(ExternalLyricsPolicy.LoadAction.FETCH_LOCAL_FOLDER, prefer.action);
        assertFalse(prefer.fallbackToLrclibOnFolderMiss);
        assertTrue(prefer.fallbackToOfficialOnMiss);

        // Missing & unsynced official -> native load first, then folder synced upgrade on unsynced official.
        ExternalLyricsPolicy.LoadDecision loadFirst = ExternalLyricsPolicy.decideOnLoad(
                ALL_TRACKS, true, false, true,
                LrclibModels.LocalLrcPriority.MISSING_AND_UNSYNCED,
                LrclibModels.FallbackMode.MISSING_AND_UNSYNCED,
                LrclibModels.OverrideMode.AUTO, -1L,
                true, false, false, false);
        assertEquals(ExternalLyricsPolicy.LoadAction.NATIVE_LOAD, loadFirst.action);

        ExternalLyricsPolicy.NativeFallbackDecision upgrade = ExternalLyricsPolicy.decideOnNativeResult(
                ALL_TRACKS, true, false, true,
                LrclibModels.LocalLrcPriority.MISSING_AND_UNSYNCED,
                LrclibModels.FallbackMode.MISSING_AND_UNSYNCED,
                LrclibModels.OverrideMode.AUTO, -1L,
                true, 0L, false);
        assertEquals(ExternalLyricsPolicy.NativeFallbackAction.FETCH_LOCAL_FOLDER, upgrade.action);
        assertTrue(upgrade.requireSynced);
        assertFalse(upgrade.continueToLrclibOnFolderMiss);

        // Prefetch scans folder locally with checkLrclib=false.
        ExternalLyricsPolicy.PrefetchDecision pf = ExternalLyricsPolicy.computePrefetchPlan(
                ALL_TRACKS, true, false, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                true, false, true);
        assertNotNull(pf);
        assertTrue(pf.checkLocalFolder);
        assertFalse(pf.checkLrclib);
        assertTrue(pf.fallbackToOfficialOnMiss);
    }

    @Test
    public void bothEnabledPreservesLocalFolderThenLrclibChain() {
        ExternalLyricsPolicy.LoadDecision d = ExternalLyricsPolicy.decideOnLoad(
                ALL_TRACKS, true, true, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                true, false, false, false);
        assertEquals(ExternalLyricsPolicy.LoadAction.FETCH_LOCAL_FOLDER, d.action);
        assertTrue(d.fallbackToLrclibOnFolderMiss);
        assertTrue(d.fallbackToOfficialOnMiss);

        ExternalLyricsPolicy.NativeFallbackDecision n = ExternalLyricsPolicy.decideOnNativeResult(
                ALL_TRACKS, true, true, true,
                LrclibModels.LocalLrcPriority.MISSING_AND_UNSYNCED,
                LrclibModels.FallbackMode.MISSING_AND_UNSYNCED,
                LrclibModels.OverrideMode.AUTO, -1L,
                true, 0L, false);
        assertEquals(ExternalLyricsPolicy.NativeFallbackAction.FETCH_LOCAL_FOLDER, n.action);
        assertTrue(n.requireSynced);
        assertTrue(n.continueToLrclibOnFolderMiss);
    }

    @Test
    public void customLyricsRespectedWhenActiveProvidersDoNotOverride() {
        assertTrue(ExternalLyricsPolicy.shouldTryCustomLyricsFirst(
                ALL_TRACKS, true, false, false,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                false, false));
        // Even though lrclibMode is PREFER_LRCLIB, LRCLIB is disabled so custom lyrics win!
        assertFalse(ExternalLyricsPolicy.shouldTryCustomLyricsFirst(
                ALL_TRACKS, true, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.MISSING_ONLY,
                LrclibModels.OverrideMode.AUTO, -1L,
                false, false));
        assertTrue(ExternalLyricsPolicy.shouldTryCustomLyricsFirst(
                ALL_TRACKS, true, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.MISSING_ONLY,
                LrclibModels.OverrideMode.AUTO, -1L,
                false, true));
    }

    @Test
    public void bothDisabledReturnsNativeAndNoPrefetch() {
        ExternalLyricsPolicy.LoadDecision d = ExternalLyricsPolicy.decideOnLoad(
                ALL_TRACKS, false, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.FORCE_LOCAL_LRC, 10L,
                false, false, false, false);
        assertEquals(ExternalLyricsPolicy.LoadAction.NATIVE_LOAD, d.action);

        ExternalLyricsPolicy.NativeFallbackDecision n = ExternalLyricsPolicy.decideOnNativeResult(
                ALL_TRACKS, false, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.AUTO, -1L,
                false, 0L, false);
        assertEquals(ExternalLyricsPolicy.NativeFallbackAction.KEEP_NATIVE, n.action);

        assertNull(ExternalLyricsPolicy.computePrefetchPlan(
                ALL_TRACKS, false, false, false, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO, -1L,
                false, false, false));

        assertFalse(ExternalLyricsPolicy.shouldKeepControlsVisible(
                false, false, false, LrclibModels.LyricsSource.NONE, false, false));
    }

    @Test
    public void emptyStateAndPillStringsReflectActiveProviders() {
        assertEquals("not_found_message", ExternalLyricsPolicy.resolveNotFoundMessageKey(true, true));
        assertEquals("not_found_message_lrclib_only", ExternalLyricsPolicy.resolveNotFoundMessageKey(false, true));
        assertEquals("not_found_message_local_only", ExternalLyricsPolicy.resolveNotFoundMessageKey(true, false));

        assertEquals("pill_search", ExternalLyricsPolicy.resolveEmptyPillKey(true, true));
        assertEquals("pill_search", ExternalLyricsPolicy.resolveEmptyPillKey(false, true));
        assertEquals("pill_add_local", ExternalLyricsPolicy.resolveEmptyPillKey(true, false));
    }

    @Test
    public void nativeResultDroppedWhenExternalOverrideActive() {
        ExternalLyricsPolicy.NativeFallbackDecision localOv = ExternalLyricsPolicy.decideOnNativeResult(
                ALL_TRACKS, true, false, false,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.MISSING_AND_UNSYNCED,
                LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L,
                true, 2L, false);
        assertEquals(ExternalLyricsPolicy.NativeFallbackAction.DROP_STALE_NATIVE, localOv.action);

        ExternalLyricsPolicy.NativeFallbackDecision lrclibOv = ExternalLyricsPolicy.decideOnNativeResult(
                ALL_TRACKS, false, true, false,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.MISSING_AND_UNSYNCED,
                LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 123L,
                true, 2L, false);
        assertEquals(ExternalLyricsPolicy.NativeFallbackAction.DROP_STALE_NATIVE, lrclibOv.action);

        ExternalLyricsPolicy.NativeFallbackDecision officialOv = ExternalLyricsPolicy.decideOnNativeResult(
                ALL_TRACKS, true, true, true,
                LrclibModels.LocalLrcPriority.PREFER_LOCAL,
                LrclibModels.FallbackMode.PREFER_LRCLIB,
                LrclibModels.OverrideMode.FORCE_OFFICIAL, -1L,
                true, 2L, false);
        assertEquals(ExternalLyricsPolicy.NativeFallbackAction.KEEP_NATIVE, officialOv.action);
    }

    @Test
    public void overrideVisibilityAndStateFilteringIsolateProviders() {
        LrclibModels.TrackOverride pinnedLrclib = new LrclibModels.TrackOverride(
                "k1", "Song", "Artist", LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 42L, 0, 1L);
        LrclibModels.TrackOverride pinnedLrclibWithOffset = new LrclibModels.TrackOverride(
                "k2", "Song", "Artist", LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 42L, 300, 1L);
        LrclibModels.TrackOverride localFile = new LrclibModels.TrackOverride(
                "k3", "Song", "Artist", LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L, 0, 1L, "a.lrc", false);

        // Local-only APK hides pure LRCLIB pins but keeps offsets and local overrides.
        assertFalse(ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(pinnedLrclib, true, false));
        assertTrue(ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(pinnedLrclibWithOffset, true, false));
        assertTrue(ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(localFile, true, false));

        // LRCLIB-only APK hides pure Local LRC overrides but keeps LRCLIB pins.
        assertFalse(ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(localFile, false, true));
        assertTrue(ExternalLyricsPolicy.isOverrideVisibleForInstalledPatches(pinnedLrclib, false, true));

        // State filtering rejects stale disabled-provider states.
        assertFalse(ExternalLyricsPolicy.isStateFromEnabledProvider(
                LrclibModels.LyricsSource.LRCLIB_LINE, true, false));
        assertFalse(ExternalLyricsPolicy.isStateFromEnabledProvider(
                LrclibModels.LyricsSource.LOADING_LRCLIB, true, false));
        assertTrue(ExternalLyricsPolicy.isStateFromEnabledProvider(
                LrclibModels.LyricsSource.LOCAL_LINE, true, false));
        assertFalse(ExternalLyricsPolicy.isStateFromEnabledProvider(
                LrclibModels.LyricsSource.LOCAL_LINE, false, true));
        assertFalse(ExternalLyricsPolicy.isStateFromEnabledProvider(
                LrclibModels.LyricsSource.LOADING_LOCAL, false, true));
        assertTrue(ExternalLyricsPolicy.isStateFromEnabledProvider(
                LrclibModels.LyricsSource.OFFICIAL_WORD, true, false));
    }

    @Test
    public void apiClientRequestGateBlocksHttpImmediatelyWhenDisabled() {
        LrclibApiClient.setRequestGate(() -> false);
        try {
            LrclibModels.TrackQuery q = new LrclibModels.TrackQuery(
                    "k1", 1L, 1L, "Track", "Artist", "Album", 200, false, false, false);
            boolean threwExact = false;
            try {
                LrclibApiClient.MANUAL.getExact("Track", "Artist", "Album", 200);
            } catch (LrclibApiClient.DisabledException expected) {
                threwExact = true;
            } catch (Exception unexpected) {
                throw new AssertionError(unexpected);
            }
            assertTrue(threwExact);

            boolean threwAuto = false;
            try {
                LrclibApiClient.MANUAL.resolveAutoMatch(q, false, true, true, true);
            } catch (LrclibApiClient.DisabledException expected) {
                threwAuto = true;
            } catch (Exception unexpected) {
                throw new AssertionError(unexpected);
            }
            assertTrue(threwAuto);

            boolean threwSearch = false;
            try {
                LrclibApiClient.MANUAL.search("Track", "Artist", null, null);
            } catch (LrclibApiClient.DisabledException expected) {
                threwSearch = true;
            } catch (Exception unexpected) {
                throw new AssertionError(unexpected);
            }
            assertTrue(threwSearch);

            boolean threwId = false;
            try {
                LrclibApiClient.MANUAL.getById(42L);
            } catch (LrclibApiClient.DisabledException expected) {
                threwId = true;
            } catch (Exception unexpected) {
                throw new AssertionError(unexpected);
            }
            assertTrue(threwId);

            // Dynamic opt-out: gate flips false right before getResponseCode() -> still blocks before network I/O.
            final int[] checks = new int[]{0};
            LrclibApiClient.setRequestGate(() -> (++checks[0]) <= 3);
            boolean threwLate = false;
            try {
                LrclibApiClient.MANUAL.getById(42L);
            } catch (LrclibApiClient.DisabledException expected) {
                threwLate = true;
            } catch (Exception unexpected) {
                throw new AssertionError(unexpected);
            }
            assertTrue(threwLate);
            assertEquals(4, checks[0]);
            LrclibApiClient.cancelActiveRequest();
        } finally {
            LrclibApiClient.setRequestGate(null);
        }
    }
}
