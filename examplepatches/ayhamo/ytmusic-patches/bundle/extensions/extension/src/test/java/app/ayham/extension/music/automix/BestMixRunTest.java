package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.junit.Test;

/** Best Mix keeps going (best-mix.md rule 9; the extension's best_mix_tests.mjs pickBlock cases). */
public class BestMixRunTest {
    private static BestMix.Song at(String key, double bpm) {
        BestMix.Edge e = new BestMix.Edge();
        e.bpm = bpm;
        return new BestMix.Song(key, new BestMix.Summary("ours", e, e), false);
    }

    private static BestMix.Song blind(String key) {
        return new BestMix.Song(key, null, false);
    }

    private static List<String> keys(List<BestMix.Song> drawn, int[] ix) {
        List<String> out = new ArrayList<>();
        for (int i : ix) out.add(drawn.get(i).key);
        return out;
    }

    @Test
    public void pickBlockChainsFromTheSongBeforeThenTheBlindAtTheirShare() {
        BestMix.Song before = at("now", 120);
        List<BestMix.Song> drawn = Arrays.asList(at("slow1", 70), at("a", 121), blind("x"), at("fast", 200), at("b", 119), blind("y"), at("c", 120), at("slow2", 72));
        BestMix.Block b = BestMix.pickBlock(drawn, before, 5, null);
        // 2 of 8 drawn have no summary: their share of 5 is 1 (rounded)
        assertEquals(Arrays.asList("c", "a", "b", "slow1", "x"), keys(drawn, b.take));
        List<String> rest = keys(drawn, b.rest);
        rest.sort(null);
        assertEquals(Arrays.asList("fast", "slow2", "y"), rest);
        Set<Integer> all = new HashSet<>();
        for (int i : b.take) all.add(i);
        for (int i : b.rest) all.add(i);
        assertEquals(drawn.size(), all.size());
    }

    @Test
    public void pickBlockEdges() {
        BestMix.Song before = at("now", 120);
        // too few with a summary: more with none fill the block
        BestMix.Block few = BestMix.pickBlock(Arrays.asList(at("d", 120), blind("p"), blind("q"), blind("r"), blind("s"), blind("t")), before, 4, null);
        assertEquals("[0, 1, 2, 3]", Arrays.toString(few.take));
        // fewer drawn than a block: all of them
        List<BestMix.Song> four = Arrays.asList(at("slow1", 70), at("a", 121), blind("x"), at("fast", 200));
        BestMix.Block all = BestMix.pickBlock(four, before, 5, null);
        assertEquals(4, all.take.length);
        assertEquals(0, all.rest.length);
        // none with a summary: the first 5 drawn (they are drawn at random)
        List<BestMix.Song> none = new ArrayList<>();
        for (int i = 0; i < 8; i++) none.add(blind("n" + i));
        BestMix.Block noData = BestMix.pickBlock(none, before, 5, null);
        assertEquals("[0, 1, 2, 3, 4]", Arrays.toString(noData.take));
        assertEquals(3, noData.rest.length);
        // a copy of the song before never comes right after it
        BestMix.Block again = BestMix.pickBlock(Arrays.asList(at("now", 120), at("d", 120), at("e", 120)), before, 2, null);
        assertTrue(again.take[0] != 0);
        assertEquals(100, BestMix.DRAW);
        assertEquals(50, BestMix.MAX_SONGS);
    }

    private static BestMix.SavedPair mixes(String... pairs) {
        return (a, b) -> Arrays.asList(pairs).contains(a + ">" + b);
    }

    /** A saved mix leads the draw, whatever the tempo, and the song that leads into a picked one by a saved mix comes first. */
    @Test
    public void pickBlockTakesSavedMixesTogether() {
        BestMix.Song before = at("now", 120);
        List<BestMix.Song> drawn = Arrays.asList(at("near", 120), at("slow", 70), at("lead", 200), at("first", 90), at("other", 121));
        // the playing song's own saved mix first
        assertEquals("slow", keys(drawn, BestMix.pickBlock(drawn, before, 2, mixes("now>slow")).take).get(0));
        // "near" is the cheapest, but "first" leads into "lead" and "lead" into "near"
        assertEquals(Arrays.asList("first", "lead", "near"), keys(drawn, BestMix.pickBlock(drawn, before, 3, mixes("lead>near", "first>lead")).take));
        // a saved mix from the playing song into the picked one isn't cut by another song that leads into it
        assertEquals("near", keys(drawn, BestMix.pickBlock(drawn, before, 2, mixes("now>near", "lead>near")).take).get(0));
        // a ring of saved mixes ends
        assertEquals(4, BestMix.pickBlock(drawn, before, 4, mixes("near>lead", "lead>near")).take.length);
    }

    /** Pairs with a saved mix stand next to each other, one way only, unplanned and counted. */
    @Test
    public void sortPutsSavedMixesNextToEachOther() {
        List<BestMix.Song> songs = new ArrayList<>();
        for (int i = 0; i < 12; i++) {
            BestMix.Edge e = new BestMix.Edge();
            e.bpm = 80 + (i * 17) % 90;
            songs.add(new BestMix.Song("s" + i, new BestMix.Summary("ours", e, e), true));
        }
        BestMix.SavedPair saved = mixes("s0>s7", "s7>s3", "s9>s1", "now>s5");
        List<String> planned = new ArrayList<>();
        BestMix.Result r = BestMix.sortQueue(songs, at("now", 120), (a, b) -> {
            planned.add(a + ">" + b);
            return 0;
        }, saved);
        List<String> got = new ArrayList<>();
        for (int i : r.order) got.add(songs.get(i).key);
        assertEquals("s5", got.get(0));
        assertEquals(got.indexOf("s0") + 1, got.indexOf("s7"));
        assertEquals(got.indexOf("s7") + 1, got.indexOf("s3"));
        assertEquals(got.indexOf("s9") + 1, got.indexOf("s1"));
        assertEquals(4, r.saved);
        for (String p : planned) assertTrue(p, !saved.has(p.split(">")[0], p.split(">")[1]));
        assertTrue(BestMix.said(r), BestMix.said(r).startsWith("Best Mix: 12 songs sorted, 4 with your saved mix, "));
    }

    /** A long row of saved mixes, shuffled among other songs, stays whole; a circle of them ends and breaks once. */
    @Test
    public void longRowsOfSavedMixesStayWhole() {
        for (int seed = 0; seed < 20; seed++) {
            java.util.Random rnd = new java.util.Random(seed);
            for (int size : new int[]{25, 40}) {
                List<BestMix.Song> songs = new ArrayList<>();
                for (int i = 0; i < 50; i++) songs.add(at((i < size ? "r" : "x") + i, 70 + rnd.nextInt(110)));
                java.util.Collections.shuffle(songs, rnd);
                BestMix.SavedPair row = (a, b) -> a.startsWith("r") && b.startsWith("r")
                        && Integer.parseInt(b.substring(1)) == Integer.parseInt(a.substring(1)) + 1;
                BestMix.Result r = BestMix.sortQueue(songs, at("now", 120), null, row);
                assertEquals("a row of " + size + ", seed " + seed, size - 1, r.saved);
            }
            List<BestMix.Song> ring = new ArrayList<>();
            for (int i = 0; i < 10; i++) ring.add(at("r" + i, 70 + rnd.nextInt(110)));
            BestMix.SavedPair round = (a, b) -> a.startsWith("r") && b.equals("r" + (Integer.parseInt(a.substring(1)) + 1) % 10);
            BestMix.Result r = BestMix.sortQueue(ring, at("now", 120), null, round);
            assertEquals("a circle, seed " + seed, 9, r.saved);
            assertEquals(10, new HashSet<>(keys(ring, r.order)).size());
        }
    }

    @Test
    public void onlyAPresetOrAPlaceIsASavedMix() {
        assertTrue(!BestMix.isMix(null));
        MixOverride o = new MixOverride();
        o.bars = 8;
        o.beatMatch = "sync";
        o.family = "filter";
        assertTrue("a length, a beat match or a family alone", !BestMix.isMix(o));
        o.preset = "none";
        assertTrue("No transition", !BestMix.isMix(o));
        o.preset = "slam";
        assertTrue(BestMix.isMix(o));
        o.preset = null;
        o.in = new MixOverride.Position(1, 0, 0, 2);
        assertTrue("a place", BestMix.isMix(o));
    }

    /** The search's move, against the block taken out of a list and put back. */
    @Test
    public void aMoveTakesTheBlockOutAndPutsItBack() {
        Random r = new Random(1);
        for (int n = 2; n <= 50; n++) {
            List<Integer> all = new ArrayList<>();
            for (int i = 0; i < n; i++) all.add(i);
            java.util.Collections.shuffle(all, r);
            int[] order = new int[n], out = new int[n];
            for (int i = 0; i < n; i++) order[i] = all.get(i);
            for (int len = 1; len <= Math.min(3, n - 1); len++) {
                for (int from = 0; from + len <= n; from++) {
                    for (int to = 0; to + len <= n; to++) {
                        List<Integer> want = new ArrayList<>(all), block = new ArrayList<>(all.subList(from, from + len));
                        want.subList(from, from + len).clear();
                        want.addAll(to, block);
                        Arrays.fill(out, -1);
                        BestMix.move(order, from, len, to, out);
                        assertEquals(len + " at " + from + " to " + to, want.toString(), Arrays.toString(out));
                    }
                }
            }
        }
    }

    private static List<String> songs(int n) {
        List<String> l = new ArrayList<>();
        for (int i = 0; i < n; i++) l.add("s" + i);
        return l;
    }

    @Test
    public void thePoolIsThePlaylistButThePlayingSongEachOnce() {
        List<String> list = songs(10);
        list.add("s3");   // a song in the playlist twice
        BestMix.Run r = new BestMix.Run(list, "s0");
        assertEquals(9, r.total);
        assertFalse(r.pool.contains("s0"));
        assertEquals(0, r.queued());
    }

    @Test
    public void noSongIsQueuedTwiceAndTheMissedOnesComeBack() {
        BestMix.Run r = new BestMix.Run(songs(250), "s0");
        Random rnd = new Random(1);
        List<String> drawn = r.draw(rnd);
        assertEquals(100, drawn.size());
        assertEquals(249, r.pool.size());   // drawn songs stay in the pool until taken
        List<String> block = drawn.subList(0, 50);
        r.taken(block);
        assertEquals(199, r.pool.size());
        // 48 of them landed in YT's queue: those are written; the 2 others go back to the pool
        List<String> inQueue = new ArrayList<>(block.subList(0, 48));
        assertTrue(r.landed(block, inQueue));
        assertEquals(201, r.pool.size());
        assertEquals(48, r.written.size());
        assertEquals(1, r.block);
        assertEquals("Best Mix keeps going: block 1, 48 of 249 songs queued", r.said());
        // the next draws never hold a written song
        for (int k = 0; k < 5; k++) for (String id : r.draw(rnd)) assertFalse(r.written.contains(id));
    }

    @Test
    public void threeBlocksThatNeverLandEndIt() {
        BestMix.Run r = new BestMix.Run(songs(30), "s0");
        List<String> b = r.draw(new Random(2));
        r.taken(b);
        for (int i = 1; i <= BestMix.MISSES; i++) {
            assertFalse(r.landed(b, new ArrayList<>()));
            assertEquals(i, r.misses);
            r.taken(b);
        }
        // a block that lands resets the count
        assertTrue(r.landed(b, b));
        assertEquals(0, r.misses);
    }

    @Test
    public void itEndsWhenAnotherQueuePlaysOrOnShuffle() {
        BestMix.Run r = new BestMix.Run(songs(10), "s0");
        r.written.addAll(Arrays.asList("s0", "s1", "s2"));
        assertNull(r.ended("s1", false));
        assertEquals("the queue was replaced", r.ended("other", false));
        assertEquals("Shuffle is on", r.ended("s1", true));
        assertTrue(BestMix.Run.due(5));
        assertFalse(BestMix.Run.due(6));
    }

    @Test
    public void shuffleRewritesTheSongsBeforeThePlayingOne() {
        List<String> before = Arrays.asList("s0", "s1", "s2");
        assertFalse(BestMix.shuffled(before, Arrays.asList("s0", "s1", "s2")));
        // the next song: not this check's
        assertFalse(BestMix.shuffled(before, Arrays.asList("s0", "s1", "s2", "s3")));
        // YT's Shuffle: the playing song first, the rest drawn again
        assertTrue(BestMix.shuffled(before, Arrays.asList("s2")));
        assertTrue(BestMix.shuffled(before, Arrays.asList("s1", "s0", "s2")));
        assertFalse(BestMix.shuffled(null, before));
    }

    @Test
    public void restorePutsThePlaylistOrderBackAndKeepsTheListenersSongs() {
        BestMix.Run r = new BestMix.Run(songs(8), "s0");
        // queued so far: s5, s2 (s1 played); the listener added "mine"
        r.written.addAll(Arrays.asList("s0", "s1", "s5", "s2"));
        r.taken(Arrays.asList("s1", "s5", "s2"));
        List<String> ids = r.restore("s1", Arrays.asList("s5", "mine", "s2"));
        assertEquals(Arrays.asList("s2", "s3", "s4", "s5", "s6", "s7", "mine"), ids);
    }

    @Test
    public void theShelfsNextPartWinsOverTheSectionLists() {
        // seen 2026-12-08: the section list's token (the suggestions under the playlist) came after the
        // shelf's in the walk, so reading stopped at the first 100 of 633 songs
        String page = "{\"sectionListRenderer\":{\"contents\":[{\"musicPlaylistShelfRenderer\":{\"contents\":["
                + item("v1", "One", "Artist 1", false)
                + ",{\"continuationItemRenderer\":{\"continuationEndpoint\":{\"continuationCommand\":{\"token\":\"SHELF\"}}}}]}}],"
                + "\"continuations\":[{\"nextContinuationData\":{\"continuation\":\"SECTION\"}}]}}";
        assertEquals("SHELF", PlaylistSongs.parse(Json.parse(page)).next);
    }

    @Test
    public void playlistPagesAreReadWhereverTheirRenderersAre() {
        String page = "{\"contents\":{\"a\":[{\"musicPlaylistShelfRenderer\":{\"contents\":["
                + item("v1", "One", "Artist 1", false) + "," + item("v2", "Two", "Artist 2", true) + "," + item("v3", "Three", "Artist 3", false)
                + ",{\"continuationItemRenderer\":{\"continuationEndpoint\":{\"continuationCommand\":{\"token\":\"NEXT\"}}}}]}}]}}";
        PlaylistSongs.Page p = PlaylistSongs.parse(Json.parse(page));
        assertEquals(Arrays.asList("v1", "v3"), p.ids);
        assertEquals(1, p.greyed);
        assertEquals("NEXT", p.next);
        assertEquals("Three", p.names.get("v3")[0]);
        assertEquals("Artist 3", p.names.get("v3")[1]);
        // the older shape's continuation
        PlaylistSongs.Page q = PlaylistSongs.parse(Json.parse("{\"continuations\":[{\"nextContinuationData\":{\"continuation\":\"OLD\"}}]}"));
        assertEquals("OLD", q.next);
        assertTrue(q.ids.isEmpty());
        assertEquals("VLPL1", PlaylistSongs.browseId("PL1"));
        assertFalse(PlaylistSongs.listed("RDCLAK5uy"));
        assertFalse(PlaylistSongs.listed(null));
        assertTrue(PlaylistSongs.listed("PL1"));
    }

    private static String item(String id, String title, String artist, boolean greyed) {
        return "{\"musicResponsiveListItemRenderer\":{" + (greyed ? "\"musicItemRendererDisplayPolicy\":\"MUSIC_ITEM_RENDERER_DISPLAY_POLICY_GREY_OUT\"," : "")
                + "\"flexColumns\":[{\"musicResponsiveListItemFlexColumnRenderer\":{\"text\":{\"runs\":[{\"text\":\"" + title + "\"}]}}},"
                + "{\"musicResponsiveListItemFlexColumnRenderer\":{\"text\":{\"runs\":[{\"text\":\"" + artist + "\"}]}}}],"
                + "\"playlistItemData\":{\"videoId\":\"" + id + "\"}}}";
    }

    @Test
    public void foreignTailAfterTheWriteIsAllTakenOut() {
        BestMix.Run r = run();
        assertEquals(Arrays.asList(2, 3), r.foreignTail(Arrays.asList("a", "b", "y", "z"), true));
    }

    @Test
    public void aPageYouTubeAddsIsTakenOutWhereverItLands() {
        BestMix.Run r = run();
        assertEquals(Arrays.asList(2, 3, 4), r.foreignTail(Arrays.asList("a", "b", "p", "q", "s"), false));
        // seen 2026-12-08: YT's next part landed right after the playing song, before ours
        assertEquals(Arrays.asList(0, 1, 2), run().foreignTail(Arrays.asList("p", "q", "s", "a", "b"), false));
    }

    @Test
    public void theListenersOwnSongsStay() {
        BestMix.Run r = run();
        assertTrue(r.foreignTail(Arrays.asList("a", "mine", "b"), false).isEmpty());
        assertFalse("one check alone could be a burst still landing", r.kept.contains("mine"));
        assertTrue(r.foreignTail(Arrays.asList("a", "mine", "b"), false).isEmpty());
        assertTrue(r.kept.contains("mine"));
        // YT's page next to it: only the page goes
        assertEquals(Arrays.asList(3, 4, 5), r.foreignTail(Arrays.asList("a", "mine", "b", "p", "q", "s"), false));
    }

    @Test
    public void aBurstSeenHalfLandedStillGoesWhole() {
        BestMix.Run r = run();
        assertTrue(r.foreignTail(Arrays.asList("p", "a", "b"), false).isEmpty());
        assertEquals(Arrays.asList(0, 1, 2, 3), r.foreignTail(Arrays.asList("p", "q", "s", "t", "a", "b"), false));
    }

    @Test
    public void aSongVersionOfAnEntryIsThatEntry() {
        BestMix.Run r = run();
        java.util.Map<String, String[]> names = new java.util.HashMap<>();
        names.put("a", new String[]{"Hips Don't Lie", "Shakira"});
        assertTrue(r.versionOfOurs("a2", "hips don't lie", "Shakira & Wyclef Jean", names));
        assertNull(r.ended("a2", false));
        assertFalse(r.versionOfOurs("z", "Another Song", "Shakira", names));
        assertEquals("the queue was replaced", r.ended("z", false));
    }

    private static BestMix.Run run() {
        // p, q, s, t, y, z: the playlist's songs YouTube Music loads again
        BestMix.Run r = new BestMix.Run(Arrays.asList("a", "b", "c", "d", "p", "q", "s", "t", "y", "z"), "x");
        r.written.addAll(Arrays.asList("x", "a", "b"));
        return r;
    }

    @Test
    public void theFirstCheckTakesOutEverySongItDidntWrite() {
        BestMix.Run r = run();
        // rule 9.3: the first block replaced everything after the playing song, wherever YT put its own
        assertEquals(Arrays.asList(0, 3), r.foreignTail(Arrays.asList("y", "a", "b", "z"), true));
    }

    @Test
    public void anAlbumTheListenerAddsStays() {
        BestMix.Run r = run();
        // three songs at once, none of the playlist: the listener's Add to queue of an album
        assertTrue(r.foreignTail(Arrays.asList("a", "b", "m1", "m2", "m3"), false).isEmpty());
        assertTrue(r.kept.containsAll(Arrays.asList("m1", "m2", "m3")));
        // the playlist's own next part next to it still goes
        assertEquals(Arrays.asList(5, 6, 7), r.foreignTail(Arrays.asList("a", "b", "m1", "m2", "m3", "p", "q", "s"), false));
    }

    @Test
    public void aSongTheListenerAddedPlayingIsStillTheRun() {
        BestMix.Run r = run();
        // Play next on "mine": seen once after the playing song, then it plays before the second check
        assertTrue(r.foreignTail(Arrays.asList("mine", "a", "b"), false).isEmpty());
        assertNull(r.ended("mine", false));
        // it plays on through more checks, no longer after the playing one (the extension's live test, After Hours)
        for (int i = 0; i < 3; i++) {
            assertTrue(r.foreignTail(Arrays.asList("a", "b"), false).isEmpty());
            assertNull(r.ended("mine", false));
        }
        // Play next and Next at once: no check saw it, ours still wait after it (seen live 2026-12-09)
        BestMix.Run r3 = run();
        assertNull(r3.ended("quick", false, Arrays.asList("a", "b")));
        for (int i = 0; i < 2; i++) {
            assertTrue(r3.foreignTail(Arrays.asList("a", "b"), false).isEmpty());
            assertNull(r3.ended("quick", false, Arrays.asList("a", "b")));
        }
        // a new playlist: none of ours after it
        assertEquals("the queue was replaced", run().ended("new", false, Arrays.asList("n1", "n2")));
        // a song taken out as YT's is not the run's
        BestMix.Run r2 = run();
        r2.foreignTail(Arrays.asList("p", "q", "s", "a", "b"), false);
        assertEquals("the queue was replaced", r2.ended("p", false));
        assertEquals("the queue was replaced", r2.ended("elsewhere", false));
    }

    @Test
    public void shuffleIsSeenInTheOrderOfTheSongsItWrote() {
        BestMix.Run r = new BestMix.Run(songs(20), "s0");
        for (int i = 0; i < 20; i++) r.written.add("s" + i);
        assertFalse(r.outOfOrder(Arrays.asList("s1", "s2", "s3", "s4", "s5", "s6")));
        // the listener moved one song: one place out of order
        assertFalse(r.outOfOrder(Arrays.asList("s1", "s5", "s2", "s3", "s4", "s6", "s7", "s8")));
        // YT's Shuffle: the playing song stays first, the rest drawn again (nothing before it changed)
        assertTrue(r.outOfOrder(Arrays.asList("s7", "s2", "s9", "s1", "s5", "s3", "s8", "s4", "s6")));
        // songs it didn't write don't count
        assertFalse(r.outOfOrder(Arrays.asList("s1", "zz", "s2", "yy", "s3")));
    }

    @Test
    public void aBlockNotReadAgainIsNeverQueuedTwice() {
        BestMix.Run r = new BestMix.Run(songs(10), "s0");
        List<String> b = Arrays.asList("s1", "s2", "s3");
        r.taken(b);
        r.unread(b);
        assertTrue(r.written.containsAll(b));
        for (String id : b) assertFalse(r.pool.contains(id));
        assertEquals(1, r.block);
        assertEquals(0, r.misses);
    }
}
