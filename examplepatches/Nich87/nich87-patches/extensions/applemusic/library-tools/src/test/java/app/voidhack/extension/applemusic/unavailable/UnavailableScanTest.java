package app.voidhack.extension.applemusic.unavailable;

import app.voidhack.extension.applemusic.metadata.LibraryMetadata;
import app.voidhack.extension.applemusic.shared.CatalogRateLimit;
import app.voidhack.extension.applemusic.shared.LibraryDaap;
import app.voidhack.extension.applemusic.unavailable.UnavailableModels.*;

import org.junit.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.Assert.*;

public class UnavailableScanTest {
    private final AtomicBoolean cancelled = new AtomicBoolean();
    private final List<String> urls = new ArrayList<>();
    private final List<Long> times = new ArrayList<>();
    private long now, stopAt = Long.MAX_VALUE;
    private final CatalogRateLimit limits = new CatalogRateLimit(cancelled, () -> now, () -> 0, ms -> {
        now += ms;
        if (now >= stopAt) cancelled.set(true);
    });
    private final UnavailableRepairService.Progress progress = (stage, done, total) -> assertTrue(done <= total);

    interface Response { String get(String operation, String url) throws IOException; }

    private UnavailableRepairService service(Response response) {
        return new UnavailableRepairService(cancelled, new UnavailableCatalog(cancelled, limits,
                (op, url, policy) -> policy.execute(op, () -> {
                    urls.add(url);
                    times.add(now);
                    return response.get(op, url).getBytes(StandardCharsets.UTF_8);
                })));
    }

    private ScanCheckpoint state(int count, boolean withIds) {
        List<UnavailableTrack> tracks = new ArrayList<>();
        for (int i = 1; i <= count; i++) {
            tracks.add(new UnavailableTrack(i, i, withIds ? String.valueOf(i) : "", "Song" + i,
                    "Artist", "Album", 180, i, 1, 0, false, true, 0, "", "", null, null));
        }
        return new ScanCheckpoint(24392, 40, "jp", "ja", tracks, Collections.emptySet());
    }

    private static String hit(int i) {
        return "{\"results\":{\"songs\":{\"data\":[{\"id\":\"900\",\"attributes\":{\"name\":\"Song" + i
                + "\",\"artistName\":\"Artist\",\"albumName\":\"Album\",\"durationInMillis\":180000,"
                + "\"playParams\":{\"id\":\"900\"}}}]}}}";
    }

    private static LibraryDaap.Failure limit(String operation, String delay) {
        return new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 429, operation, delay);
    }

    @Test public void titleFallbackIsPacedAndRetriesSameQueryBeforeNextTrack() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 1) return "{}";
            if (urls.size() == 2) throw limit(op, "2");
            return hit(urls.size() == 3 ? 1 : 2);
        });
        ScanResult result = service.resume(state(2, false), progress);
        assertEquals(2, result.matchedCount);
        assertEquals(0, result.pendingCount);
        assertEquals(List.of(0L, 400L, 2400L, 3000L), times);
        assertTrue(urls.get(0).endsWith("Song1+Artist"));
        assertTrue(urls.get(1).endsWith("Song1"));
        assertEquals(urls.get(1), urls.get(2));
        assertTrue(urls.get(3).endsWith("Song2+Artist"));
    }

    @Test public void exhaustedFallbackKeepsPartialResultsAndResumesAfterCooldown() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (url.contains("Song1")) return hit(1);
            if (url.contains("Song2")) throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 404);
            if (url.endsWith("Song3+Artist")) return "{}";
            if (url.endsWith("Song3") && urls.size() <= 9) throw limit(op, null);
            return hit(url.contains("Song3") ? 3 : 4);
        });
        ScanResult paused = service.resume(state(4, false), progress);
        assertEquals(PauseReason.RATE_LIMITED, paused.pauseReason);
        assertEquals(1, paused.matchedCount);
        assertEquals(1, paused.unmatchedCount);
        assertEquals(2, paused.pendingCount);
        assertEquals(4, paused.candidates.size());
        assertTrue(paused.candidates.get(0).hasOptions());
        assertFalse(paused.candidates.get(1).pending);
        assertTrue(paused.candidates.get(2).pending);
        assertFalse(paused.candidates.get(2).hasOptions());
        assertNull(paused.candidates.get(2).selectedOption("900"));
        assertTrue(paused.checkpoint.searchByPid.get(2L).isEmpty());
        assertFalse(paused.checkpoint.searchByPid.containsKey(3L));
        assertEquals(Set.of(3L), paused.checkpoint.titleOnlyPendingPids);
        assertEquals(60000, paused.retryAfterMs);
        assertEquals(110000, limits.waitedMs());
        assertEquals(4, limits.retries());
        assertEquals(5, limits.lastLimit().attempts);
        assertEquals("search", limits.lastLimit().operation);
        assertEquals(List.of(1600L, 6600L, 21600L, 51600L, 111600L), times.subList(4, 9));

        String report = UnavailableDiagnostics.formatLogReport("date", "app", "Android", "en", "scan",
                service, paused, List.of("stage=search"), "stage=search (2/4)", null);
        for (String field : List.of("Unavailable Track Repair Diagnostic Log", "tracks_raw=24392",
                "tracks_unavailable=4", "tracks_matched=1", "tracks_unmatched=1", "tracks_pending=2",
                "rate_limit_retries=4", "rate_limit_wait_ms=110000", "HTTP (429) operation=search attempts=5")) {
            assertTrue(field, report.contains(field));
        }
        assertFalse(report.contains("tracks_library="));
        String metadata = LibraryMetadata.formatLogReport("date", "app", "Android", "en", "scan",
                12, 10, List.of(), "stage=reading", null);
        assertTrue(metadata.contains("Metadata Repair Diagnostic Log"));
        assertTrue(metadata.contains("tracks_library=10"));

        long pausedAt = now;
        now += 13000;
        ScanResult done = service.resume(paused.checkpoint, progress);
        assertEquals(pausedAt + 60000, times.get(9).longValue());
        assertTrue(urls.get(9).endsWith("Song3"));
        assertTrue(urls.get(10).endsWith("Song4+Artist"));
        assertEquals(11, urls.size());
        assertTrue(paused.checkpoint.titleOnlyPendingPids.isEmpty());
        assertEquals(PauseReason.NONE, done.pauseReason);
        assertEquals(3, done.matchedCount);
        assertEquals(1, done.unmatchedCount);
        assertEquals(0, done.pendingCount);
    }

    @Test public void stopAfterEmptyPrimaryResumesWithTitleOnly() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 1) {
                cancelled.set(true);
                return "{}";
            }
            return hit(1);
        });
        ScanResult paused = service.resume(state(1, false), progress);
        assertEquals(PauseReason.CANCELLED, paused.pauseReason);
        assertEquals(Set.of(1L), paused.checkpoint.titleOnlyPendingPids);
        cancelled.set(false);
        assertEquals(1, service.resume(paused.checkpoint, progress).matchedCount);
        assertEquals(2, urls.size());
        assertTrue(urls.get(1).endsWith("Song1"));
        assertTrue(paused.checkpoint.titleOnlyPendingPids.isEmpty());
    }

    @Test public void freshScanHonorsStoppedSearchCooldownBeforeResolvingStorefront() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 1) {
                cancelled.set(true);
                throw limit(op, "200");
            }
            if (op.equals("storefront")) return "{\"data\":[{\"id\":\"us\"}]}";
            return hit(1);
        });
        ScanResult stopped = service.resume(state(1, false), progress);
        assertEquals(PauseReason.CANCELLED, stopped.pauseReason);
        assertEquals(200000, stopped.retryAfterMs);
        cancelled.set(false);
        service.limits().beginScan();
        ScanCheckpoint fresh = new ScanCheckpoint(1, 0, "", "", state(1, false).unavailableTracks, Set.of());
        ScanResult paused = service.resume(fresh, progress);
        assertEquals(PauseReason.RATE_LIMITED, paused.pauseReason);
        assertEquals(1, urls.size());
        assertEquals("", fresh.storefront);
        now = 190000;
        ScanResult done = service.resume(fresh, progress);
        assertEquals(List.of(0L, 200000L, 200000L), times);
        assertTrue(urls.get(1).endsWith("/v1/me/storefront"));
        assertTrue(urls.get(2).contains("/catalog/us/search"));
        assertEquals(1, done.matchedCount);
    }

    @Test public void failureLogUsesProgressMadeDuringResume() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 1) throw limit(op, "150");
            if (url.contains("Song1")) return hit(1);
            if (url.contains("Song2")) return "{}";
            throw new IOException("offline");
        });
        ScanResult paused = service.resume(state(3, false), progress);
        assertEquals(3, paused.pendingCount);
        now = 150000;
        IOException failure = assertThrows(IOException.class, () -> service.resume(paused.checkpoint, progress));
        String report = UnavailableDiagnostics.formatLogReport("date", "app", "Android", "en", "scan",
                service, paused, List.of(), "stage=search (2/3)", failure);
        assertTrue(report.contains("tracks_matched=1\n"));
        assertTrue(report.contains("tracks_unmatched=1\n"));
        assertTrue(report.contains("tracks_pending=1\n"));
    }

    @Test public void largeLibraryResumesAtTrack77After76CompletedSearches() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 77) throw limit(op, "180");
            int id = Integer.parseInt(url.substring(url.indexOf("term=Song") + 9, url.indexOf("+Artist")));
            return hit(id);
        });
        ScanResult paused = service.resume(state(1629, false), progress);
        assertEquals(76, paused.matchedCount);
        assertEquals(1553, paused.pendingCount);
        assertEquals(0, paused.unmatchedCount);
        assertEquals(76, paused.checkpoint.searchByPid.size());
        now += 180000;
        ScanResult complete = service.resume(paused.checkpoint, progress);
        assertEquals(1629, complete.matchedCount);
        assertEquals(0, complete.pendingCount);
        assertEquals(1630, urls.size());
        assertEquals(urls.get(76), urls.get(77));
        assertTrue(urls.get(77).endsWith("Song77+Artist"));
    }

    @Test public void stopDuringWaitThenRepairAndResumeKeepsPendingAndUnrepaired() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 3) throw limit(op, "60");
            return hit(url.contains("Song1") ? 1 : url.contains("Song2") ? 2 : 3);
        });
        stopAt = 850;
        ScanResult paused = service.resume(state(3, false), progress);
        assertEquals(PauseReason.CANCELLED, paused.pauseReason);
        assertEquals(900, now);
        assertEquals(2, paused.matchedCount);
        assertEquals(1, paused.pendingCount);
        assertEquals(59900, paused.retryAfterMs);
        ScanCheckpoint checkpoint = paused.checkpoint;
        checkpoint.reconcile(new RepairSummary(Set.of(1L), Set.of("900"), 0, 0, 0, 1, 0, 0, ""));
        assertEquals(Set.of(2L), checkpoint.searchByPid.keySet());
        assertEquals(Set.of("900"), checkpoint.availableCatalogIds);
        assertEquals(2, checkpoint.unavailableTracks.size());
        cancelled.set(false);
        stopAt = Long.MAX_VALUE;
        ScanResult done = service.resume(checkpoint, progress);
        assertEquals(60800, now);
        assertEquals(4, urls.size());
        assertEquals(urls.get(2), urls.get(3));
        assertEquals(2, done.matchedCount);
        assertEquals(2, done.candidates.get(0).track.persistentId);
        assertTrue(done.candidates.get(0).options.get(0).alreadyInLibrary);
        assertEquals(3, done.candidates.get(1).track.persistentId);
    }

    @Test public void completedEmptyEquivalentBatchIsNotRepeatedAfterPause() throws Exception {
        UnavailableRepairService service = service((op, url) -> {
            if (urls.size() == 1) throw new LibraryDaap.Failure(LibraryDaap.Kind.HTTP, 404);
            if (urls.size() == 2) throw limit(op, "150");
            return "{}";
        });
        ScanResult paused = service.resume(state(51, true), progress);
        assertEquals(51, paused.pendingCount);
        assertEquals(0, paused.unmatchedCount);
        assertEquals(50, paused.checkpoint.songs.equivalentsByCatalogId.size());
        assertTrue(paused.checkpoint.songs.equivalentsByCatalogId.get("50").isEmpty());
        assertFalse(paused.checkpoint.songs.equivalentsByCatalogId.containsKey("51"));
        assertEquals(PauseReason.RATE_LIMITED, service.resume(paused.checkpoint, progress).pauseReason);
        assertEquals(2, urls.size());
        now = 149000;
        ScanResult result = service.resume(paused.checkpoint, progress);
        assertEquals(150000, times.get(2).longValue());
        assertEquals(urls.get(1), urls.get(2));
        assertEquals(3 + 51 * 2, urls.size());
        assertEquals(51, result.unmatchedCount);
    }

    @Test public void isrcResumeSkipsCompletedRecordingsAndDoesNotSearchOfficialMatches() throws Exception {
        ScanCheckpoint checkpoint = state(26, true);
        for (UnavailableTrack track : checkpoint.unavailableTracks) {
            ReplacementOption eq = new ReplacementOption("900", track.title, track.artist, "Album",
                    "AA000000" + track.persistentId, 180000, "", 1, 1, "", "", false,
                    MatchSource.EQUIVALENT, false, 0);
            checkpoint.songs.equivalentsByCatalogId.put(track.catalogId, List.of(eq));
        }
        UnavailableRepairService service = service((op, url) -> {
            assertEquals("isrc", op);
            if (urls.size() == 2) throw limit(op, "121");
            return "{}";
        });
        ScanResult paused = service.resume(checkpoint, progress);
        assertEquals(25, paused.matchedCount);
        assertEquals(1, paused.pendingCount);
        assertEquals(25, checkpoint.songs.isrcByCode.size());
        now = 121000;
        ScanResult result = service.resume(checkpoint, progress);
        assertEquals(26, result.matchedCount);
        assertEquals(3, urls.size());
        assertEquals(urls.get(1), urls.get(2));
        assertTrue(urls.get(2).contains("=AA00000026&"));
        assertTrue(checkpoint.searchByPid.isEmpty());
    }
}
