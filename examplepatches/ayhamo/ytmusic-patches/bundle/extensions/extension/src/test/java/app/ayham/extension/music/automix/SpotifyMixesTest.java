package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Collections;

import org.junit.Test;

/** spotify-mixes.md on files that bend the rules: malformed curves, jogwheel, no timing. */
public class SpotifyMixesTest {
    private static final String A = "AAAAAAAAAAA", B = "BBBBBBBBBBB", C = "CCCCCCCCCCC";

    private static String track(String title, String id) {
        return "{\"title\":\"" + title + "\",\"youtubeVideoId\":\"" + id + "\"}";
    }

    private static MixFile.Read read(String mixes) {
        return MixFile.read("{\"format\":\"spotify-mix-export\",\"version\":3,\"playlist\":{\"name\":\"T\",\"tracks\":["
                + track("One", A) + "," + track("Two", B) + "]},\"mixes\":[" + mixes + "]}");
    }

    /**
     * Rule 4: a mix with no bars and no curves keeps its own length: its named lanes are drawn in seconds, so the
     * planner's longer window still ends the mix where Spotify's ends (bearsjourney's 5 s How Deep Is Your Love >
     * Shake It Off, which played over 12 s; the extension's test of 2026-12-11).
     */
    @Test
    public void aMixWithNoBarsKeepsItsLength() {
        MixFile.Read r = read("{\"index\":1,\"from\":" + track("One", A) + ",\"to\":" + track("Two", B)
                + ",\"fromStartMs\":204621,\"toStartMs\":287,\"durationMs\":5000,\"style\":{\"volume\":1,\"eq\":11}}");
        MixOverride ov = r.mixes.get(0).override;
        assertNotNull("volume is drawn, not only named", ov.drawn[0]);
        assertNotNull("eq is drawn, not only named", ov.drawn[1]);
        Curves c = MixOverride.presetCurves(ov, 12, 0);
        assertEquals("A is out at 5 s", 0, at(c.out.get("gain"), 5), 1e-9);
        assertEquals("B is in at 5 s", 1, at(c.in.get("gain"), 5), 1e-9);
    }

    /** A curve's value at x: the last point at or before it. */
    private static double at(double[][] pts, double x) {
        double v = pts[0][1];
        for (double[] p : pts) if (p[0] <= x + 1e-9) v = p[1];
        return v;
    }

    /** Rule 5: a point that isn't two numbers, or a segment with no numeric start or end, is left out; nothing throws. */
    @Test
    public void malformedCurvePointsAreLeftOut() {
        MixFile.Read r = read("{\"index\":1,\"from\":" + track("One", A) + ",\"to\":" + track("Two", B)
                + ",\"fromStartMs\":1000,\"durationMs\":8000,\"bars\":4,\"style\":{\"volume\":7},\"curves\":{\"volume\":{\"from\":{\"curve\":["
                + "{\"start\":0,\"end\":1,\"points\":[null,[0.5],\"x\",[1,\"y\"],{},[0,1],[1,0]]},"
                + "{\"start\":\"a\",\"end\":1,\"points\":[[0,0.5],[1,0.5]]},"
                + "{\"start\":0,\"end\":1,\"points\":[[0.5]]}]}}}}");
        assertNull(r.refused);
        assertEquals(Collections.emptyList(), r.skipped);
        assertEquals(1, r.mixes.size());
        MixOverride.Drawing d = r.mixes.get(0).override.drawn[0];
        assertNotNull(d);
        double[][] gain = d.out.get("gain");
        assertEquals(2, gain.length);
        assertArrayEquals(new double[]{0, 1}, gain[0], 1e-9);
        assertArrayEquals(new double[]{16, 0}, gain[1], 1e-9);
    }

    /** A curve of more points than a line holds is thinned, its last point kept. */
    @Test
    public void aLongCurveKeepsItsEnd() {
        StringBuilder pts = new StringBuilder();
        for (int i = 0; i <= 300; i++) pts.append(i > 0 ? "," : "").append("[").append(i / 300.0).append(",").append(i % 2 == 0 ? 1 - i / 300.0 : 1 - i / 600.0).append("]");
        MixFile.Read r = read("{\"index\":1,\"from\":" + track("One", A) + ",\"to\":" + track("Two", B)
                + ",\"fromStartMs\":1000,\"durationMs\":8000,\"bars\":4,\"style\":{\"volume\":7},\"curves\":{\"volume\":{\"from\":{\"curve\":["
                + "{\"start\":0,\"end\":1,\"points\":[" + pts + "]}]}}}}");
        double[][] gain = r.mixes.get(0).override.drawn[0].out.get("gain");
        assertEquals(MixOverride.DRAW_MAX_POINTS, gain.length);
        assertArrayEquals(new double[]{0, 1}, gain[0], 1e-9);
        assertArrayEquals(new double[]{16, 0}, gain[gain.length - 1], 1e-9);
    }

    /** The heap keeps the very points that trying each one in turn kept, and a huge curve is quick. */
    @Test
    public void thinningKeepsTheSamePoints() {
        java.util.Random r = new java.util.Random(7);
        for (int n : new int[]{3, 128, 129, 400}) {
            for (int levels : new int[]{3, 1000}) {   // (few levels: many equal distances and points at one x)
                java.util.List<double[]> pts = new java.util.ArrayList<>();
                for (int i = 0; i < n; i++) pts.add(new double[]{levels == 3 ? i / 2 : i, r.nextInt(levels)});
                java.util.List<double[]> slow = new java.util.ArrayList<>(pts);
                while (slow.size() > 128) {
                    int at = 1;
                    double least = Double.POSITIVE_INFINITY;
                    for (int i = 1; i < slow.size() - 1; i++) {
                        double[] a = slow.get(i - 1), p = slow.get(i), b = slow.get(i + 1);
                        double off = Math.abs(p[1] - (b[0] > a[0] ? a[1] + (b[1] - a[1]) * (p[0] - a[0]) / (b[0] - a[0]) : a[1]));
                        if (off < least) {
                            least = off;
                            at = i;
                        }
                    }
                    slow.remove(at);
                }
                assertEquals(slow, SpotifyMixes.thinned(pts, 128));
            }
        }
        java.util.List<double[]> huge = new java.util.ArrayList<>();
        for (int i = 0; i < 200_000; i++) huge.add(new double[]{i, r.nextInt(1000)});
        long t = System.nanoTime();
        assertEquals(128, SpotifyMixes.thinned(huge, 128).size());
        assertTrue("took " + (System.nanoTime() - t) / 1_000_000 + " ms", System.nanoTime() - t < 10_000_000_000L);
    }

    /** A window position past an hour is no position. */
    @Test
    public void aPositionPastAnHourIsLeftOut() {
        for (String sec : new String[]{"3600", "3600.5", "1e300"}) {
            MixOverride o = MixOverride.fromJson(Json.parse("{\"v\":1,\"preset\":\"blend\",\"bars\":8,\"window\":{\"out\":{\"sec\":" + sec + "}}}"));
            assertEquals(sec, sec.equals("3600"), o.out != null);
        }
    }

    /** A playlist whose tracks aren't a list (or no playlist) reads the mixes and doesn't throw (extension step 2). */
    @Test
    public void tracksThatArentAListDontThrow() {
        String mix = "{\"index\":1,\"from\":" + track("One", A) + ",\"to\":" + track("Two", B) + ",\"fromStartMs\":1000,\"durationMs\":8000,\"style\":{}}";
        for (String pl : new String[]{"{\"name\":\"T\",\"tracks\":\"x\"}", "{\"name\":\"T\",\"tracks\":{}}", "{\"name\":\"T\",\"tracks\":[null,1,\"y\"]}", "null", "[]"}) {
            MixFile.Read r = MixFile.read("{\"format\":\"spotify-mix-export\",\"version\":3,\"playlist\":" + pl + ",\"mixes\":[" + mix + "]}");
            assertNull(pl, r.refused);
            assertEquals(pl, 1, r.mixes.size());
        }
    }

    /** Rules 3, 6, 7, 9: jogwheel is named as not carried; a mix with no timing at all is skipped, a straight cut stays No transition. */
    @Test
    public void jogwheelIsNotCarriedAndNoTimingIsSkipped() {
        MixFile.Read r = read("{\"index\":1,\"from\":" + track("One", A) + ",\"to\":" + track("Two", B)
                + ",\"fromStartMs\":1000,\"durationMs\":8000,\"style\":{\"jogwheel\":3}},"
                + "{\"index\":2,\"from\":" + track("Two", B) + ",\"to\":" + track("One", A) + ",\"style\":{}},"
                + "{\"index\":3,\"from\":" + track("One", A) + ",\"to\":" + track("Three", C) + ",\"durationMs\":1,\"style\":{}}");
        assertNull(r.refused);
        assertTrue(r.notes.toString(), r.notes.contains("not carried: jogwheel"));
        assertEquals(Collections.singletonList("mix 2 skipped: its timing is not valid"), r.skipped);
        assertEquals(2, r.mixes.size());
        assertEquals("custom", r.mixes.get(0).override.preset);
        assertEquals("none", r.mixes.get(1).override.preset);
    }
}
