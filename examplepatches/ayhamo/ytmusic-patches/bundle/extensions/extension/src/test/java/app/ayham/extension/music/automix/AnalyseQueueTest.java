package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.Test;

/** Analyse the queue (analyse-queue.md; the extension's "Analyse the queue" audit cases). */
public class AnalyseQueueTest {

    /** A fake phone: what each song is known as, how its download and analysis go, and what was done. */
    private static class Fake implements AnalyseQueue.Host {
        final Map<String, String> known = new HashMap<>();
        final Set<String> downloadFails = new HashSet<>();
        final Set<String> downloadHangs = new HashSet<>();
        final Map<String, String> outcomes = new HashMap<>();
        final List<String> downloaded = new ArrayList<>(), analysed = new ArrayList<>(), released = new ArrayList<>();
        final List<Long> sleeps = new ArrayList<>();
        boolean enabled = true;
        int mixTicks;
        /** Runs after each analysis (to stop the run or turn Automix off mid-run). */
        Runnable afterAnalysis;

        @Override
        public boolean enabled() {
            return enabled;
        }

        @Override
        public boolean mixPlaying() {
            return mixTicks > 0;
        }

        @Override
        public String known(String id) {
            return known.get(id);
        }

        @Override
        public File download(String id) throws Exception {
            if (downloadHangs.contains(id)) Thread.sleep(5000);
            if (downloadFails.contains(id)) throw new java.io.IOException("no stream for " + id);
            downloaded.add(id);
            return new File("slot", id + ".webm");
        }

        @Override
        public String analyse(String id, File file, long waitMs) {
            analysed.add(id);
            if (afterAnalysis != null) afterAnalysis.run();
            return outcomes.getOrDefault(id, "done");
        }

        @Override
        public void release(File file) {
            released.add(file == null ? "*" : file.getName());
        }

        @Override
        public void sleep(long ms) {
            sleeps.add(ms);
            if (mixTicks > 0) mixTicks--;
        }
    }

    private static AnalyseQueue.State running(int total) {
        AnalyseQueue.State s = new AnalyseQueue.State();
        s.running = true;
        s.total = total;
        return s;
    }

    private static List<String> notes = new ArrayList<>();

    private static void run(AnalyseQueue.State s, List<String> ids, Fake f) {
        notes = new ArrayList<>();
        AnalyseQueue.run(s, ids, f, st -> notes.add(AnalyseQueue.text(st)), 2000, 300000, AnalyseQueue.GAP_MS);
    }

    // rule 1

    @Test
    public void songsArePlayingThenQueueThenTheRestOfThePlaylistEachOnce() {
        List<String> ids = AnalyseQueue.songs("b", Arrays.asList("c", "d", "c"), Arrays.asList("a", "b", "c", "d", "e"), Collections.emptySet());
        assertEquals(Arrays.asList("b", "c", "d", "a", "e"), ids);
    }

    @Test
    public void songsNotPlayableHereAreLeftOutButThePlayingOne() {
        Set<String> grey = new HashSet<>(Arrays.asList("b", "x"));
        List<String> ids = AnalyseQueue.songs("b", Arrays.asList("x", "c"), Arrays.asList("a", "c"), grey);
        assertEquals(Arrays.asList("b", "c", "a"), ids);
    }

    @Test
    public void withoutThePlaylistsPagesTheQueueAlone() {
        assertEquals(Arrays.asList("b", "c", "d"), AnalyseQueue.songs("b", Arrays.asList("c", "", "d"), null, null));
    }

    @Test
    public void playlistPagesKeepTheirGreyedSongsAndDropThePlayingRowByItsIndex() {
        PlaylistSongs.Page p = new PlaylistSongs.Page();
        p.rows.addAll(Arrays.asList("a", "g", "b", "c"));
        p.greyedIds.add("g");
        PlaylistSongs.Page q = new PlaylistSongs.Page();
        q.rows.addAll(Arrays.asList("d", "a"));
        LinkedHashSet<String> out = new LinkedHashSet<>();
        Set<String> grey = new HashSet<>();
        int[] row = {0};
        // the player's index 2 is "b": the greyed out row before it counts
        PlaylistSongs.take(p, row, 2, out, grey);
        PlaylistSongs.take(q, row, 2, out, grey);
        assertEquals(Arrays.asList("a", "c", "d"), new ArrayList<>(out));
        assertEquals(Collections.singleton("g"), grey);
        assertEquals(6, row[0]);
    }

    @Test
    public void playlistPageParseKeepsEveryRowAndTheGreyedOnes() {
        String page = "{\"contents\":[" + item("v1", false) + "," + item("v2", true) + "," + item("v3", false) + "]}";
        PlaylistSongs.Page p = PlaylistSongs.parse(Json.parse(page));
        assertEquals(Arrays.asList("v1", "v2", "v3"), p.rows);
        assertEquals(Collections.singletonList("v2"), p.greyedIds);
        assertEquals(Arrays.asList("v1", "v3"), p.ids);
    }

    private static String item(String id, boolean greyed) {
        return "{\"musicResponsiveListItemRenderer\":{" + (greyed ? "\"musicItemRendererDisplayPolicy\":\"MUSIC_ITEM_RENDERER_DISPLAY_POLICY_GREY_OUT\"," : "")
                + "\"playlistItemData\":{\"videoId\":\"" + id + "\"}}}";
    }

    // rules 2-4

    @Test
    public void savedAndTooLongSongsAreCountedNotDownloaded() {
        Fake f = new Fake();
        f.known.put("a", "saved");
        f.known.put("b", "tooLong");
        AnalyseQueue.State s = running(3);
        run(s, Arrays.asList("a", "b", "c"), f);
        assertEquals(Collections.singletonList("c"), f.downloaded);
        assertEquals(1, s.before);
        assertEquals(1, s.tooLong);
        assertEquals(1, s.analysed);
        assertEquals(3, s.checked);
        // rule 4: one rest, after the one download
        assertEquals(Collections.singletonList(AnalyseQueue.GAP_MS), f.sleeps);
        assertFalse(s.running);
        assertEquals("Queue analysed: 3 / 3, 1 analysed now, 1 analysed before, 1 too long.", notes.get(notes.size() - 1));
    }

    @Test
    public void aFailedDownloadOrAnalysisCountsAsFailedAndTheNextOneStarts() {
        Fake f = new Fake();
        f.downloadFails.add("a");
        f.outcomes.put("b", "failed");
        f.outcomes.put("c", "tooLong");
        AnalyseQueue.State s = running(4);
        run(s, Arrays.asList("a", "b", "c", "d"), f);
        assertEquals(Arrays.asList("b", "c", "d"), f.analysed);
        assertEquals(2, s.failed);
        assertEquals(1, s.tooLong);
        assertEquals(1, s.analysed);
        assertEquals(4, s.checked);
        assertEquals("Queue analysed: 4 / 4, 1 analysed now, 2 failed, 1 too long.", notes.get(notes.size() - 1));
    }

    @Test
    public void aDownloadThatTakesTooLongFails() {
        Fake f = new Fake();
        f.downloadHangs.add("a");
        AnalyseQueue.State s = running(2);
        notes = new ArrayList<>();
        AnalyseQueue.run(s, Arrays.asList("a", "b"), f, st -> notes.add(AnalyseQueue.text(st)), 100, 300000, 0);
        assertEquals(Collections.singletonList("b"), f.analysed);
        assertEquals(1, s.failed);
        assertEquals(1, s.analysed);
    }

    // rule 5

    @Test
    public void nothingNewStartsWhileAMixPlays() {
        Fake f = new Fake();
        f.mixTicks = 3;
        AnalyseQueue.State s = running(1);
        run(s, Collections.singletonList("a"), f);
        assertTrue(notes.contains("Analysing the queue: 0 / 1 (waiting for the mix to end)."));
        // three waits of a second, then the download, then the rest
        assertEquals(Arrays.asList(1000L, 1000L, 1000L, AnalyseQueue.GAP_MS), f.sleeps);
        assertEquals(1, s.analysed);
    }

    // rule 6

    @Test
    public void aStopTakesEffectBeforeTheNextSong() {
        Fake f = new Fake();
        AnalyseQueue.State s = running(3);
        f.afterAnalysis = () -> s.stop = true;
        run(s, Arrays.asList("a", "b", "c"), f);
        assertEquals(Collections.singletonList("a"), f.analysed);
        assertTrue(s.stopped);
        assertEquals("Analysis stopped: 1 / 3, 1 analysed now.", notes.get(notes.size() - 1));
        // the slot emptied at the end
        assertTrue(f.released.contains("*"));
    }

    @Test
    public void itStopsWhenAutomixIsTurnedOff() {
        Fake f = new Fake();
        f.known.put("a", "saved");
        AnalyseQueue.State s = running(3);
        f.afterAnalysis = () -> f.enabled = false;
        f.known.put("c", "saved");
        run(s, Arrays.asList("a", "b", "c"), f);
        assertEquals(2, s.checked);
        assertTrue(s.stopped);
        assertEquals("Analysis stopped: 2 / 3, 1 analysed now, 1 analysed before (Automix v2 is off).", notes.get(notes.size() - 1));
    }

    @Test
    public void aStopWhileWaitingForAMixReleasesTheDownload() {
        AnalyseQueue.State s = running(1);
        // the mix arms during the download; the stop comes while waiting for it
        Fake g = new Fake() {
            int calls;

            @Override
            public boolean mixPlaying() {
                if (++calls == 2) s.stop = true;
                return calls >= 2;
            }
        };
        run(s, Collections.singletonList("a"), g);
        assertTrue(g.analysed.isEmpty());
        assertEquals(Arrays.asList("a.webm", "*"), g.released);
        assertTrue(s.stopped);
        assertFalse(s.running);
    }

    // rule 7

    @Test
    public void theNoteShowsOnlyTheCountsThatAreNotZero() {
        AnalyseQueue.State s = running(10);
        s.checked = 4;
        s.before = 4;
        assertEquals("Analysing the queue: 4 / 10, 4 analysed before.", AnalyseQueue.text(s));
        s.stop = true;
        assertEquals("Stopping: 4 / 10, 4 analysed before.", AnalyseQueue.text(s));
    }

    // audit fixes (2026-12-09)

    /** A page whose every song is greyed out has rows: the read goes on to the next page; a page with no rows ends it. */
    @Test
    public void anAllGreyedPageDoesNotEndThePlaylistRead() {
        String page = "{\"contents\":[" + item("g1", true) + "," + item("g2", true) + "],"
                + "\"continuations\":[{\"nextContinuationData\":{\"continuation\":\"NEXT\"}}]}";
        PlaylistSongs.Page p = PlaylistSongs.parse(Json.parse(page));
        assertTrue(p.ids.isEmpty());
        assertFalse(PlaylistSongs.lastPage(p, "THIS", 1));
        PlaylistSongs.Page empty = PlaylistSongs.parse(Json.parse("{\"continuations\":[{\"nextContinuationData\":{\"continuation\":\"MORE\"}}]}"));
        assertTrue(PlaylistSongs.lastPage(empty, "THIS", 1));
        assertFalse(PlaylistSongs.lastPage(empty, null, 0)); // the first page: its shelf may come in the next part
        assertTrue(PlaylistSongs.lastPage(p, "NEXT", 1)); // the same token again
    }

    @Test
    public void anAuthorizationKeyWithNoValueIsNotASignIn() {
        Map<String, String> auth = new HashMap<>();
        assertFalse(PlaylistSongs.signedIn(null));
        assertFalse(PlaylistSongs.signedIn(auth));
        auth.put("Authorization", null);
        assertFalse(PlaylistSongs.signedIn(auth));
        auth.put("Authorization", "");
        assertFalse(PlaylistSongs.signedIn(auth));
        auth.put("Authorization", "Bearer x");
        assertTrue(PlaylistSongs.signedIn(auth));
    }

    @Test
    public void theCountryIsTheNetworksThenTheSimsThenTheLanguageSettingsThenUs() {
        assertEquals("DE", PlaylistSongs.country("de", "tr", "US"));
        assertEquals("TR", PlaylistSongs.country("", "tr", "US"));
        assertEquals("GB", PlaylistSongs.country(null, null, "GB"));
        assertEquals("US", PlaylistSongs.country(null, "", ""));
        assertEquals("US", PlaylistSongs.country("419", null, null));
    }

    /** A song marked too long stays marked after a restart (a file beside the analyses): not downloaded again. */
    @Test
    public void aTooLongMarkOutlivesARestart() throws Exception {
        File dir = java.nio.file.Files.createTempDirectory("toolong").toFile();
        try {
            assertFalse(Analyzer.markedTooLong(dir, "longlonglon"));
            Analyzer.markTooLong(dir, "longlonglon");
            assertTrue(Analyzer.markedTooLong(dir, "longlonglon"));
            assertFalse(Analyzer.markedTooLong(dir, "shortshorts"));
            // a run after the restart: the host reads the marks
            Fake f = new Fake() {
                @Override
                public String known(String id) {
                    return Analyzer.markedTooLong(dir, id) ? "tooLong" : super.known(id);
                }
            };
            AnalyseQueue.State s = running(2);
            run(s, Arrays.asList("longlonglon", "shortshorts"), f);
            assertEquals(Collections.singletonList("shortshorts"), f.downloaded);
            assertEquals(1, s.tooLong);
            assertEquals(1, s.analysed);
        } finally {
            File[] files = dir.listFiles();
            if (files != null) for (File x : files) //noinspection ResultOfMethodCallIgnored
                x.delete();
            //noinspection ResultOfMethodCallIgnored
            dir.delete();
        }
    }

    /** A failure of Analyse the queue doesn't hold the song back from the mix; the mix's own failure does, for a while. */
    @Test
    public void aBatchFailureDoesNotHoldBackTheMixsOwnRequest() {
        long now = android.os.SystemClock.elapsedRealtime();
        Analyzer.failed("batchfail01", "IOException", false);
        assertFalse(Analyzer.retryHeld("batchfail01", now));
        assertEquals("failed", Analyzer.outcome("batchfail01")[0]);
        Analyzer.failed("mixfail0001", "IOException", true);
        assertTrue(Analyzer.retryHeld("mixfail0001", now));
        assertFalse(Analyzer.retryHeld("mixfail0001", now + (long) Analyzer.RETRY_FAILED_MS + 1));
        // the queue's later try failing too clears the mix's hold
        Analyzer.failed("mixfail0001", "IOException", false);
        assertFalse(Analyzer.retryHeld("mixfail0001", now));
    }
}
