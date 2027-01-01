package app.voidhack.extension.applemusic.analysis;

import app.voidhack.extension.applemusic.shared.LibraryDaap;

import java.io.IOException;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.Test;

import static org.junit.Assert.*;

public class AppleAudioAnalysisTest {
    @Test public void acceptsOnlyPositiveDecimalCatalogIds() {
        assertTrue(AppleAudioAnalysis.isCatalogId("1"));
        assertTrue(AppleAudioAnalysis.isCatalogId("1234567890123456789"));
        for (String invalid : new String[]{null, "", "0", "01", "-2", "+2", "42 ", "i.42", "12345678901234567890"}) {
            assertFalse(invalid, AppleAudioAnalysis.isCatalogId(invalid));
        }
    }

    @Test public void recordingKeyChangesWithIdTitleArtistOrDuration() {
        String key = AppleAudioAnalysis.recordingKey(null, "One", "Two", 2000);
        assertEquals(key, AppleAudioAnalysis.recordingKey("", "One", "Two", 2000));
        assertNotEquals(key, AppleAudioAnalysis.recordingKey("42", "One", "Two", 2000));
        assertNotEquals(key, AppleAudioAnalysis.recordingKey(null, "Two", "Two", 2000));
        assertNotEquals(key, AppleAudioAnalysis.recordingKey(null, "One", "One", 2000));
        assertNotEquals(key, AppleAudioAnalysis.recordingKey(null, "One", "Two", 0));
    }

    @Test public void normalizesTitlesWithoutRemovingVersionNames() {
        assertTrue(AppleAudioAnalysis.sameTitle("  Track  ONE ", "track one"));
        assertTrue(AppleAudioAnalysis.sameTitle("Café", "Cafe\u0301"));
        assertFalse(AppleAudioAnalysis.sameTitle("Track", "Track (Live)"));
        assertFalse(AppleAudioAnalysis.sameTitle(null, null));
        assertFalse(AppleAudioAnalysis.sameTitle(" ", ""));
    }

    @Test public void acceptsPrimaryAndEquivalentFeaturedCredits() {
        for (String credit : new String[]{"Lead feat. Guest", "Lead (ft. Guest)", "Lead featuring Guest",
                "Lead with Guest", "Lead x Guest", "Lead, Guest", "Lead & Guest"}) {
            assertTrue(credit, AppleAudioAnalysis.sameArtist("lead", credit));
            assertTrue(credit, AppleAudioAnalysis.sameArtist(credit, "Lead & Guest"));
        }
    }

    @Test public void rejectsDifferentPrimaryArtistsAndConflictingCredits() {
        assertFalse(AppleAudioAnalysis.sameArtist("Guest", "Lead feat. Guest"));
        assertFalse(AppleAudioAnalysis.sameArtist("Lead & Guest", "Lead feat. Other"));
        assertFalse(AppleAudioAnalysis.sameArtist("Lead & Guest", "Lead & Guest & Other"));
        assertFalse(AppleAudioAnalysis.sameArtist("Common Name", "Common Word"));
        assertFalse(AppleAudioAnalysis.sameArtist("Lead", "Leader"));
        assertFalse(AppleAudioAnalysis.sameArtist(null, ""));
    }

    private static JSONObject song(String id, String title, String artist, long duration) throws Exception {
        JSONObject attributes = new JSONObject().put("name", title).put("artistName", artist)
                .put("durationInMillis", duration).put("playParams", new JSONObject().put("id", id));
        return new JSONObject().put("id", id).put("attributes", attributes);
    }

    private static JSONObject results(JSONObject... songs) throws Exception {
        JSONObject bucket = new JSONObject().put("data", new JSONArray(songs));
        return new JSONObject().put("results", new JSONObject().put("songs", bucket));
    }

    @Test public void findsOnlyPlayableMatchingSongsWithinThreeSeconds() throws Exception {
        JSONObject unavailable = song("1", "Track", "Lead", 180000);
        unavailable.getJSONObject("attributes").remove("playParams");
        JSONObject response = results(unavailable, song("2", "Track (Live)", "Lead", 180000),
                song("3", "Track", "Other", 180000), song("4", "Track", "Lead", 183001),
                song("5", "Track", "Lead feat. Guest", 177000));
        assertEquals("5", AppleAudioAnalysis.matchingId(response, "Track", "Lead", 180000));
        assertNull(AppleAudioAnalysis.matchingId(response, "Track", "Lead", 173999));
    }

    @Test public void rejectsMissingDurationsAndIncompleteSearchResults() throws Exception {
        assertNull(AppleAudioAnalysis.matchingId(results(song("1", "Track", "Lead", 0)), "Track", "Lead", 1000));
        assertNull(AppleAudioAnalysis.matchingId(results(song("1", "Track", "Lead", 1000)), "Track", "Lead", 0));
        assertNull(AppleAudioAnalysis.matchingId(new JSONObject(), "Track", "Lead", 1000));
        assertNull(AppleAudioAnalysis.matchingId(results(new JSONObject()), "Track", "Lead", 1000));
    }

    @Test public void ranksExactCreditsThenClosestDurationAcrossAllSongs() throws Exception {
        JSONObject response = results(song("1", "Track", "Lead & Guest", 183000),
                song("2", "Track", " Lead ", 178000), song("3", "Track", "LEAD", 180000),
                song("4", "Track", "Lead", 180001));
        assertEquals("3", AppleAudioAnalysis.matchingId(response, "Track", "Lead", 180000));
        assertEquals("2", AppleAudioAnalysis.matchingId(results(song("1", "Track", "Lead & Guest", 180000),
                song("2", "Track", "Lead", 183000)), "Track", "Lead", 180000));
    }

    @Test public void treatsMissingSearchAndAnalysisAsUnavailable() throws Exception {
        for (String id : new String[] {null, "42"}) {
            assertNull(AppleAudioAnalysis.lookup((operation, url) -> {
                assertEquals(id == null ? "search" : "audio_analysis", operation);
                throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 404);
            }, "base", id, "Track", "Lead", 180000));
        }
    }

    @Test public void propagatesTransientFailuresAndRejectsDoubleOrPermanentRetries() throws Exception {
        for (String id : new String[] {null, "42"}) {
            LibraryDaap.Failure failure = new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, id == null ? 500 : 504);
            try {
                AppleAudioAnalysis.lookup((operation, url) -> { throw failure; }, "base", id, "Track", "Lead", 180000);
                fail("Expected a transient failure");
            } catch (IOException error) {
                assertSame(failure, error);
                assertTrue(AppleAudioAnalysis.isTransient(error));
            }
        }
        assertTrue(AppleAudioAnalysis.isTransient(new IOException()));
        assertTrue(AppleAudioAnalysis.isTransient(new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 408)));
        assertTrue(AppleAudioAnalysis.isTransient(new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 502)));
        assertFalse(AppleAudioAnalysis.isTransient(new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 429)));
        assertFalse(AppleAudioAnalysis.isTransient(new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 503)));
        assertFalse(AppleAudioAnalysis.isTransient(new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 403)));
        assertFalse(AppleAudioAnalysis.isTransient(new LibraryDaap.Failure(LibraryDaap.Kind.PROTOCOL)));
    }
}
