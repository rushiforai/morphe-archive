// extensions/netflix/src/test/java/app/zaxor/extension/netflix/NetflixWaveGTest.java
package app.zaxor.extension.netflix;

import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class NetflixWaveGTest {

    @Before
    public void setUp() {
        NetflixSettings.clearTestState();
        NetflixSceneBookmarks.resetForTest();
        NetflixWatchlistNotes.resetForTest();
        NetflixAudioDsp.resetForTest();
        NetflixRuntime.cancelSleepTimer();
        NetflixRuntime.resetBackExitForTest();
        NetflixPlayerToolbox.resetForTest();
        NetflixDeviceAudioProfile.setActiveRouteForTest(NetflixDeviceAudioProfile.ROUTE_SPEAKER);
    }

    @Test
    public void deviceAudioProfileRoutesDefaultPresetsDeterministically() {
        assertEquals(NetflixAudioDsp.PRESET_DIALOGUE,
                NetflixSettings.getDeviceProfileDspPreset(NetflixDeviceAudioProfile.ROUTE_SPEAKER));
        assertEquals(NetflixAudioDsp.PRESET_OFF,
                NetflixSettings.getDeviceProfileDspPreset(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH));
        assertEquals(NetflixAudioDsp.PRESET_OFF,
                NetflixSettings.getDeviceProfileDspPreset(NetflixDeviceAudioProfile.ROUTE_WIRED));
        NetflixDeviceAudioProfile.setActiveRouteForTest(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH);
        assertEquals(NetflixDeviceAudioProfile.ROUTE_BLUETOOTH, NetflixDeviceAudioProfile.getActiveRoute());
    }

    @Test
    public void sceneBookmarksSanitizesBoundsAndRemovesCleanly() {
        assertNull(NetflixSceneBookmarks.add(-5L, "invalid"));

        NetflixSceneBookmarks.Bookmark b1 = NetflixSceneBookmarks.add(95_000L, "  Boss\u0007\nFight\u202E  ");
        assertNotNull(b1);
        assertEquals("BossFight", b1.label);
        assertEquals(95_000L, b1.positionMs);

        NetflixSceneBookmarks.Bookmark b2 = NetflixSceneBookmarks.add(12_000L, "   ");
        assertNotNull(b2);
        assertEquals("Scene @ 00:12", b2.label);

        List<NetflixSceneBookmarks.Bookmark> list = NetflixSceneBookmarks.list();
        assertEquals(2, list.size());
        assertEquals(b2.id, list.get(0).id);

        assertTrue(NetflixSceneBookmarks.remove(b1.id));
        assertFalse(NetflixSceneBookmarks.remove(999_999L));
        assertEquals(1, NetflixSceneBookmarks.list().size());

        for (int i = 0; i < 40; i++) {
            NetflixSceneBookmarks.add(i * 1000L, "Mark " + i);
        }
        assertEquals(NetflixSceneBookmarks.MAX_BOOKMARKS, NetflixSceneBookmarks.list().size());

        NetflixSceneBookmarks.clearAll();
        assertTrue(NetflixSceneBookmarks.list().isEmpty());
    }

    @Test
    public void sleepTimerSupportsMinutesExtendAndEndOfEpisodeBadge() {
        assertEquals("X0R", NetflixPlayerToolbox.getAbLoopBadgeText());

        NetflixRuntime.startSleepTimer(15);
        int rem = NetflixRuntime.getSleepTimerRemainingMinutes();
        assertTrue(rem >= 14 && rem <= 15);
        assertFalse(NetflixRuntime.isSleepAtEndOfEpisode());
        assertTrue(NetflixPlayerToolbox.getAbLoopBadgeText().startsWith("X0R · "));

        NetflixRuntime.extendSleepTimer(10);
        int ext = NetflixRuntime.getSleepTimerRemainingMinutes();
        assertTrue(ext >= 24 && ext <= 25);

        NetflixRuntime.startSleepAtEndOfEpisode();
        assertTrue(NetflixRuntime.isSleepAtEndOfEpisode());
        assertEquals(0, NetflixRuntime.getSleepTimerRemainingMinutes());
        assertEquals("X0R · EndEp", NetflixPlayerToolbox.getAbLoopBadgeText());

        assertTrue(NetflixRuntime.consumeEndOfEpisodeSleepTimer());
        assertFalse(NetflixRuntime.isSleepAtEndOfEpisode());
        assertFalse(NetflixRuntime.consumeEndOfEpisodeSleepTimer());
        assertEquals("X0R", NetflixPlayerToolbox.getAbLoopBadgeText());
    }

    @Test
    public void doubleBackExitRespectsNullAndDisabledState() {
        assertFalse(NetflixRuntime.shouldConsumeBackExit(null));
        assertFalse(NetflixRuntime.isBrowseExitCandidate(null));
        assertFalse(NetflixRuntime.hasOpenFragmentBackStack(null));
    }

    @Test
    public void stereoBalanceComputesChannelGainsAndPersistsBounds() {
        float[] center = NetflixAudioDsp.computeStereoChannelGains(0);
        assertEquals(1.0f, center[0], 0.0001f);
        assertEquals(1.0f, center[1], 0.0001f);

        float[] fullLeft = NetflixAudioDsp.computeStereoChannelGains(-100);
        assertEquals(1.0f, fullLeft[0], 0.0001f);
        assertEquals(0.0f, fullLeft[1], 0.0001f);

        float[] halfRight = NetflixAudioDsp.computeStereoChannelGains(50);
        assertEquals(0.5f, halfRight[0], 0.0001f);
        assertEquals(1.0f, halfRight[1], 0.0001f);

        float[] clamped = NetflixAudioDsp.computeStereoChannelGains(250);
        assertEquals(0.0f, clamped[0], 0.0001f);
        assertEquals(1.0f, clamped[1], 0.0001f);

        NetflixSettings.setAudioBalancePct(-150);
        assertEquals(-100, NetflixSettings.getAudioBalancePct());
        NetflixSettings.setAudioBalancePct(50);
        assertEquals(50, NetflixSettings.getAudioBalancePct());
        assertEquals(0, NetflixAudioDsp.getEffectiveBalancePct());
        NetflixSettings.markApplied(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE.id);
        NetflixSettings.setFeatureEnabled(NetflixPatchFeature.AUDIO_CHANNEL_BALANCE, true);
        assertEquals(50, NetflixAudioDsp.getEffectiveBalancePct());
    }

    @Test
    public void watchlistNotesSanitizesSearchesExportsAndEnforcesCap() {
        assertNull(NetflixWatchlistNotes.add("   ", 5, "ignored"));
        NetflixWatchlistNotes.NoteEntry n1 = NetflixWatchlistNotes.add("Dark\u0007 S02E06", 7, "Mind-bending\u202E loop");
        assertNotNull(n1);
        assertEquals("Dark S02E06", n1.title);
        assertEquals(5, n1.rating);
        assertEquals("Mind-bending loop", n1.note);
        assertEquals("\u2605\u2605\u2605\u2605\u2605", NetflixWatchlistNotes.formatStars(n1.rating));

        NetflixWatchlistNotes.NoteEntry n2 = NetflixWatchlistNotes.add("Arcane", 0, "Rewatch with headphones");
        assertNotNull(n2);
        assertEquals(1, n2.rating);

        assertEquals(1, NetflixWatchlistNotes.search("arcane").size());
        assertEquals(1, NetflixWatchlistNotes.search("loop").size());
        assertEquals(2, NetflixWatchlistNotes.search("").size());
        assertTrue(NetflixWatchlistNotes.exportPlainText().contains("Dark S02E06"));
        assertTrue(NetflixWatchlistNotes.remove(n1.id));
        assertFalse(NetflixWatchlistNotes.remove(999_999L));

        for (int i = 0; i < 80; i++) {
            NetflixWatchlistNotes.add("Show " + i, 4, "Ep " + i);
        }
        assertEquals(NetflixWatchlistNotes.MAX_NOTES, NetflixWatchlistNotes.list().size());
        NetflixWatchlistNotes.clearAll();
        assertTrue(NetflixWatchlistNotes.list().isEmpty());
    }
}
