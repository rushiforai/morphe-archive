package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

/**
 * spec/automix/best-mix-cases.json (best-mix.md rules 4-6) on BestMix, read the way the PC's
 * scripts/best_mix_tests.mjs reads it; and the queue rewrite's moves (rule 7).
 */
@SuppressWarnings("unchecked")
public class BestMixCasesTest {

    private static Map<String, Object> cases() throws Exception {
        for (File d = new File("").getAbsoluteFile(); d != null; d = d.getParentFile()) {
            File f = new File(d, "spec/automix/best-mix-cases.json");
            if (f.isFile()) return (Map<String, Object>) Json.parse(new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
        }
        throw new AssertionError("spec/automix/best-mix-cases.json not found above " + new File("").getAbsolutePath());
    }

    private static BestMix.Key key(Object o) {
        if (!(o instanceof Map)) return null;
        Map<String, Object> m = (Map<String, Object>) o;
        return new BestMix.Key(((Number) m.get("num")).intValue(), ((String) m.get("letter")).charAt(0));
    }

    private static double num(Map<String, Object> m, String k) {
        return m.get(k) instanceof Number ? ((Number) m.get(k)).doubleValue() : Double.NaN;
    }

    private static BestMix.Edge edge(Object o) {
        Map<String, Object> m = (Map<String, Object>) o;
        BestMix.Edge e = new BestMix.Edge();
        e.bpm = num(m, "bpm");
        e.subBass = num(m, "subBass");
        e.loudness = num(m, "loudness");
        e.energy = num(m, "energy");
        e.vocal = num(m, "vocal");
        e.key = key(m.get("key"));
        return e;
    }

    private static BestMix.Summary summary(Object o) {
        if (!(o instanceof Map)) return null;
        Map<String, Object> m = (Map<String, Object>) o;
        return new BestMix.Summary("ours", edge(m.get("head")), edge(m.get("tail")));
    }

    @Test
    public void predict() throws Exception {
        List<Object> list = (List<Object>) cases().get("predict");
        assertTrue(!list.isEmpty());
        for (Object o : list) {
            Map<String, Object> c = (Map<String, Object>) o;
            double got = BestMix.predict(edge(c.get("tail")), edge(c.get("head")));
            assertEquals((String) c.get("name"), num(c, "cost"), got, 1e-6);
        }
    }

    @Test
    public void harmony() throws Exception {
        List<Object> list = (List<Object>) cases().get("harmony");
        assertTrue(!list.isEmpty());
        for (Object o : list) {
            List<Object> c = (List<Object>) o;
            BestMix.Key x = key(c.get(0)), y = key(c.get(1));
            double want = ((Number) c.get(2)).doubleValue();
            assertEquals("harmony " + x.num + x.letter + " " + y.num + y.letter, want, BestMix.harmony(x, y), 0);
        }
    }

    @Test
    public void optimize() throws Exception {
        List<Object> list = (List<Object>) cases().get("optimize");
        assertTrue(!list.isEmpty());
        for (Object o : list) {
            Map<String, Object> c = (Map<String, Object>) o;
            double[] start = Json.nums(c.get("start"));
            List<Object> rows = (List<Object>) c.get("pair");
            double[][] pair = new double[rows.size()][];
            for (int i = 0; i < pair.length; i++) {
                List<Object> row = (List<Object>) rows.get(i);
                pair[i] = new double[row.size()];
                for (int j = 0; j < row.size(); j++)
                    pair[i][j] = row.get(j) == null ? Double.POSITIVE_INFINITY : ((Number) row.get(j)).doubleValue();
            }
            int[] want = Json.nums(c.get("order")) == null ? null : Arrays.stream(Json.nums(c.get("order"))).mapToInt(d -> (int) d).toArray();
            assertEquals((String) c.get("name"), Arrays.toString(want), Arrays.toString(BestMix.optimize(start, pair, null)));
        }
    }

    @Test
    public void sort() throws Exception {
        List<Object> list = (List<Object>) cases().get("sort");
        assertTrue(!list.isEmpty());
        for (Object o : list) {
            Map<String, Object> c = (Map<String, Object>) o;
            String name = (String) c.get("name");
            Map<String, Object> plans = (Map<String, Object>) c.get("plans");
            List<BestMix.Song> songs = new ArrayList<>();
            for (Object so : (List<Object>) c.get("songs")) {
                Map<String, Object> s = (Map<String, Object>) so;
                BestMix.Summary sum = summary(s.get("summary"));
                songs.add(new BestMix.Song((String) s.get("key"), sum, plans != null && sum != null));
            }
            BestMix.Song before = null;
            if (c.get("before") instanceof Map) {
                Map<String, Object> b = (Map<String, Object>) c.get("before");
                BestMix.Summary sum = summary(b.get("summary"));
                before = new BestMix.Song((String) b.get("key"), sum, plans != null && sum != null);
            }
            int[] calls = {0};
            BestMix.PlanPair planPair = plans == null ? null : (a, b) -> {
                calls[0]++;
                Object v = plans.get(a + ">" + b);
                if (!(v instanceof Number)) throw new IllegalStateException("not plannable");
                return ((Number) v).doubleValue();
            };
            BestMix.Result r = BestMix.sortQueue(songs, before, planPair);
            if (c.get("refused") != null) {
                assertEquals(name, c.get("refused"), r.refused);
                continue;
            }
            assertEquals(name + ": refused " + r.refused, null, r.refused);
            List<String> got = new ArrayList<>();
            for (int i : r.order) got.add(songs.get(i).key);
            assertEquals(name, c.get("order"), got);
            if (c.containsKey("planned")) {
                int want = ((Number) c.get("planned")).intValue();
                assertEquals(name + ": plans", want, r.planned);
                assertEquals(name + ": planner calls", want, calls[0]);
            }
        }
    }

    // ---- rule 7: the rewrite ----

    private static List<String> applied(List<String> now, List<int[]> moves) {
        List<String> cur = new ArrayList<>(now);
        for (int[] m : moves) cur.add(m[1], cur.remove(m[0]));
        return cur;
    }

    @Test
    public void rewriteMovesEachEntryIntoItsPlace() {
        // distinct String objects: the moves go by identity, as YT's queue entries do
        List<String> now = new ArrayList<>();
        for (String s : new String[]{"a", "b", "c", "a", "d", "e"}) now.add(new String(s));
        List<String> want = BestMix.reordered(now, Arrays.asList("d", "a", "c", "zz", "a"), s -> s);
        assertEquals(Arrays.asList("d", "a", "c", "a", "b", "e"), want);
        // nothing added or removed: the same entries
        for (String s : now) assertTrue(want.stream().anyMatch(w -> w == s));
        assertTrue(want.get(1) == now.get(0) && want.get(3) == now.get(3));
        List<int[]> moves = BestMix.moves(now, want);
        List<String> after = applied(now, moves);
        assertEquals(want, after);
        for (int i = 0; i < want.size(); i++) assertTrue(after.get(i) == want.get(i));
        assertTrue(moves.size() <= now.size());
        assertTrue(BestMix.moves(now, now).isEmpty());
    }

    @Test
    public void restorePutsMovedSongsBackAndKeepsAddedOnesAfter() {
        List<String> old = Arrays.asList("a", "b", "c", "d");
        // after the sort, and a song added at the end since
        List<String> now = new ArrayList<>(Arrays.asList("c", "a", "d", "b", "new"));
        List<String> back = BestMix.reordered(now, old, s -> s);
        assertEquals(Arrays.asList("a", "b", "c", "d", "new"), back);
        assertEquals(back, applied(now, BestMix.moves(now, back)));
    }

    @Test
    public void songsPastTheFirstFiftyStayAfterThem() {
        List<BestMix.Song> songs = new ArrayList<>();
        for (int i = 0; i < 53; i++) {
            BestMix.Edge e = new BestMix.Edge();
            e.bpm = 100 + (i * 7) % 40;
            songs.add(new BestMix.Song("s" + i, new BestMix.Summary("ours", e, e), false));
        }
        BestMix.Result r = BestMix.sortQueue(songs, null, null);
        assertEquals(53, r.order.length);
        assertEquals(50, r.sorted);
        assertEquals(50, r.order[50]);
        assertEquals(52, r.order[52]);
        assertEquals("Best Mix: 50 songs sorted, 0 pairs checked by the planner (0 mix on the beat)", BestMix.said(r));
    }

    /** Rule 8: N counts the songs with a summary, not the ones that kept their place without one. */
    @Test
    public void sortedCountsOnlySongsWithASummary() {
        List<BestMix.Song> songs = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            BestMix.Edge e = new BestMix.Edge();
            e.bpm = 100 + i * 10;
            songs.add(new BestMix.Song("s" + i, i % 2 == 0 ? new BestMix.Summary("ours", e, e) : null, false));
        }
        assertEquals(3, BestMix.sortQueue(songs, null, null).sorted);
    }

    @Test
    public void summaryFromOurAnalysis() {
        Analysis a = new Analysis();
        a.durationSec = 200;
        a.bpm = 120;
        a.headBeats = new Analysis.BeatSide();
        a.headBeats.bpm = 121;
        a.tailBeats = new Analysis.BeatSide();
        a.tailBeats.bpm = 119;
        a.camelotNum = 8;
        a.camelotLetter = 'B';
        a.keyConfidence = 0.6;
        a.subBassRatio = 0.3;
        a.energy = 2;
        a.energyCurve = new double[200];
        Arrays.fill(a.energyCurve, 2);
        for (int i = 170; i < 200; i++) a.energyCurve[i] = 1;
        a.loudnessCurve = new Analysis.Curve();
        a.loudnessCurve.start = 0;
        a.loudnessCurve.step = 0.1;
        a.loudnessCurve.values = new double[2000];
        Arrays.fill(a.loudnessCurve.values, -10);
        Analysis.VocalWindow w = new Analysis.VocalWindow();
        w.startSec = 0;
        w.fps = 10;
        w.curve = new float[300];
        for (int i = 0; i < 150; i++) w.curve[i] = 0.5f;
        a.vocals.add(w);
        BestMix.Summary s = BestMix.fromOurs(a);
        assertEquals(121, s.head.bpm, 0);
        assertEquals(119, s.tail.bpm, 0);
        assertEquals(8, s.head.key.num);
        assertEquals(0.3, s.tail.subBass, 0);
        assertEquals(-10.691, s.head.loudness, 1e-9);
        assertEquals(1, s.head.energy, 1e-9);
        assertEquals(0.5, s.tail.energy, 1e-9);
        assertEquals(0.5, s.head.vocal, 0.01);
        assertTrue("the window doesn't reach the tail", Double.isNaN(s.tail.vocal));
        a.keyConfidence = 0.4;
        assertEquals(null, BestMix.fromOurs(a).head.key);
    }

    @Test
    public void summaryFromApples() {
        Map<String, Object> attrs = new LinkedHashMap<>();
        List<Object> beats = new ArrayList<>();
        for (int i = 0; i < 400; i++) beats.add(i * 500.0);   // 120 BPM
        Map<String, Object> b = new LinkedHashMap<>();
        b.put("beatsInMilliseconds", beats);
        attrs.put("beats", b);
        Map<String, Object> main = new LinkedHashMap<>();
        main.put("tonic", "F#");
        main.put("mode", "minor");
        Map<String, Object> k = new LinkedHashMap<>();
        k.put("main", main);
        attrs.put("key", k);
        Map<String, Object> e = new LinkedHashMap<>();
        e.put("main", 0.5);
        e.put("beginning", 0.25);
        e.put("ending", 0.75);
        attrs.put("energy", e);
        Map<String, Object> v = new LinkedHashMap<>();
        v.put("startInMilliseconds", 0.0);
        v.put("endInMilliseconds", 15000.0);
        v.put("strength", "high");
        attrs.put("vocalActivity", new ArrayList<>(Arrays.asList(v)));
        BestMix.Summary s = BestMix.fromApple(attrs, 180);
        assertEquals("apple", s.source);
        assertEquals(120, s.head.bpm, 1e-6);
        assertEquals(11, s.head.key.num);   // F# minor: 11A
        assertEquals('A', s.head.key.letter);
        assertEquals(0.5, s.head.energy, 1e-9);
        assertEquals(1.5, s.tail.energy, 1e-9);
        assertEquals(0.5, s.head.vocal, 1e-9);
        assertEquals(0, s.tail.vocal, 1e-9);
        assertTrue(Double.isNaN(s.head.subBass) && Double.isNaN(s.head.loudness));
    }
}
