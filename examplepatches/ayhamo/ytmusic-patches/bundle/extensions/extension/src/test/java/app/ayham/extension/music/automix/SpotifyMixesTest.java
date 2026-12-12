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
