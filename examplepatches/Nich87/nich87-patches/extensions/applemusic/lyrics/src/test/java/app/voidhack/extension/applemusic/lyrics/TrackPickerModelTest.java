package app.voidhack.extension.applemusic.lyrics;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import org.junit.Test;
import static org.junit.Assert.*;

public class TrackPickerModelTest {
    private LrclibModels.TrackQuery track(String playbackKey, String subscriptionId) {
        return new LrclibModels.TrackQuery(playbackKey, 0, 0, "Hello", "Singer", "Album", 15,
                false, false, false, LrclibMatcher.assignmentKey(subscriptionId, playbackKey));
    }

    public static class LibrarySong {
        public String getId() { return "12345678901234"; }
        public String getSubscriptionStoreId() { return "9477"; }
        public long getPersistentId() { return -8123; }
        public String getTitle() { return "Hello"; }
        public String getCollectionName() { return "Album"; }
        public long getPlaybackDuration() { return 210; }
    }

    public static class StoreSong {
        public String getPlaybackStoreId() { return "9477"; }
        public String getSubscriptionStoreId() { return "9477"; }
        public long getPersistentId() { return 0; }
        public String getTitle() { return "Hello"; }
        public String getAlbumTitle() { return "Album"; }
        public long getDuration() { return 210000; }
    }

    @Test public void readsLibraryRowsAndPlayerMediaItemsThroughTheirActualGetters() {
        LrclibModels.TrackQuery library = PlaybackTrackReader.read(new LibrarySong());
        LrclibModels.TrackQuery store = PlaybackTrackReader.read(new StoreSong());
        assertEquals("12345678901234", library.trackKey);
        assertEquals("9477", library.forAssignment(null).trackKey);
        assertEquals(library.assignmentKey, store.trackKey);
        assertEquals(library.album, store.album);
        assertEquals(210, store.durationSec);
        assertEquals(library.durationSec, store.durationSec);
        assertEquals("pid:-8123", PlaybackTrackReader.read(new LibrarySong() {
            @Override public String getId() { return "0"; }
            @Override public String getSubscriptionStoreId() { return ""; }
        }).assignmentKey);
        assertNull(PlaybackTrackReader.read(new LibrarySong() { public int getContentType() { return 27; } }));
        assertNull(PlaybackTrackReader.read(new StoreSong() { public int getType() { return 3; } }));
        assertNull(PlaybackTrackReader.read(new StoreSong() { public boolean isLiveRadio() { return true; } }));
        assertNotNull(PlaybackTrackReader.read(new LibrarySong() { public int getContentType() { return 2; } }));
        assertNull(PlaybackTrackReader.readLibrarySong(new LibrarySong() { public int getContentType() { return 2; } }));
    }

    @Test public void uploadedPersistentIdMatchesBetweenLibraryAndBarePlaybackId() {
        Map<String, LrclibModels.TrackOverride> overrides = new HashMap<>();
        LrclibModels.TrackQuery libraryUploaded = PlaybackTrackReader.readLibrarySong(new LibrarySong() {
            @Override public String getId() { return "0"; }
            @Override public String getSubscriptionStoreId() { return ""; }
            @Override public long getPersistentId() { return -8123L; }
        });
        LrclibModels.TrackQuery playbackUploaded = PlaybackTrackReader.read(new LibrarySong() {
            @Override public String getId() { return "-8123"; }
            @Override public String getSubscriptionStoreId() { return ""; }
            @Override public long getPersistentId() { return 0L; }
        });
        assertEquals("pid:-8123", libraryUploaded.assignmentKey);
        assertEquals("-8123", playbackUploaded.trackKey);

        Set<String> changed = TrackPickerModel.assign(overrides, Arrays.asList(libraryUploaded),
                LrclibModels.OverrideMode.FORCE_EXTERNAL_AUTO, 1L);
        assertEquals(Set.of("pid:-8123"), changed);
        assertSame(overrides.get("pid:-8123"), LrclibMatcher.findOverride(overrides, playbackUploaded));
        assertTrue(TrackPickerModel.affected(overrides, changed, playbackUploaded));
    }

    @Test public void bulkAssignPreservesSharedMetaRulesAndExistingExplicitLyrics() {
        Map<String, LrclibModels.TrackOverride> overrides = new HashMap<>();
        LrclibModels.TrackOverride sharedMeta = new LrclibModels.TrackOverride(
                "meta:hello|singer", "Hello", "Singer", LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L, 50, 1L, "a.lrc", false);
        LrclibModels.TrackOverride explicitLocal = new LrclibModels.TrackOverride(
                "200", "Track B", "Artist B", LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L, 100, 1L, "b.lrc", false);
        LrclibModels.TrackOverride explicitPin = new LrclibModels.TrackOverride(
                "300", "Track C", "Artist C", LrclibModels.OverrideMode.FORCE_LRCLIB_ID, 77L, 0, 1L);
        overrides.put(sharedMeta.trackKey, sharedMeta);
        overrides.put(explicitLocal.trackKey, explicitLocal);
        overrides.put(explicitPin.trackKey, explicitPin);

        LrclibModels.TrackQuery recordingA = track("100", "100");
        LrclibModels.TrackQuery recordingB = new LrclibModels.TrackQuery("200", 200, 0, "Track B", "Artist B", "", 0, false, false);
        LrclibModels.TrackQuery recordingC = new LrclibModels.TrackQuery("300", 300, 0, "Track C", "Artist C", "", 0, false, false);

        Set<String> changed = TrackPickerModel.assign(overrides, Arrays.asList(recordingA, recordingB, recordingC),
                LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO, 20L);
        assertEquals(Set.of("100"), changed);
        assertSame(sharedMeta, overrides.get("meta:hello|singer"));
        assertSame(explicitLocal, overrides.get("200"));
        assertSame(explicitPin, overrides.get("300"));
        assertEquals(LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO, overrides.get("100").mode);
    }

    @Test public void legacyZeroOverrideRecoversOnlyForMatchingMetadata() {
        Map<String, LrclibModels.TrackOverride> overrides = new HashMap<>();
        LrclibModels.TrackOverride legacy = new LrclibModels.TrackOverride(
                "0", "Hello", "Singer", LrclibModels.OverrideMode.FORCE_LOCAL_LRC, -1L, 0, 1L, "legacy.lrc", false);
        overrides.put("0", legacy);
        LrclibModels.TrackQuery matching = track("pid:-99", "0");
        LrclibModels.TrackQuery other = new LrclibModels.TrackQuery("pid:-100", 0, 0, "Different", "Other", "", 0, false, false);
        assertSame(legacy, LrclibMatcher.findOverride(overrides, matching));
        assertNull(LrclibMatcher.findOverride(overrides, other));
    }

    @Test public void libraryAndCatalogAssignmentsShareStoreIdAndKeepOfflineTracksDistinct() {
        Map<String, LrclibModels.TrackOverride> overrides = new HashMap<>();
        LrclibModels.TrackQuery library = track("113300", "12345");
        LrclibModels.TrackQuery catalog = track("12345", "12345");
        LrclibModels.TrackQuery offline = track("pid:-5", "0");
        overrides.put("pid:-5", new LrclibModels.TrackOverride("pid:-5", "", "",
                LrclibModels.OverrideMode.AUTO, -1, 300, 0));
        Set<String> changed = TrackPickerModel.assign(overrides, Arrays.asList(library, offline),
                LrclibModels.OverrideMode.FORCE_LRCLIB_AUTO, 10);
        assertEquals(Set.of("12345", "pid:-5"), changed);
        assertEquals(300, overrides.get("pid:-5").offsetMs);
        assertSame(overrides.get("12345"), LrclibMatcher.findOverride(overrides, catalog));
        assertSame(overrides.get("12345"), LrclibMatcher.findOverride(overrides, library));
        assertTrue(TrackPickerModel.affected(overrides, changed, library));
        assertFalse(TrackPickerModel.affected(overrides, changed, track("999", null)));
    }

    @Test public void searchIncludesArtistAndAlbum() {
        LrclibModels.TrackQuery q = track("10", "10");
        assertTrue(TrackPickerModel.matches(q, "ell"));
        assertTrue(TrackPickerModel.matches(q, "ing"));
        assertTrue(TrackPickerModel.matches(q, "lbu"));
        assertFalse(TrackPickerModel.matches(q, "other"));
    }
}
