package app.ayham.extension.music.automix;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * The effect lane's filters (editor.md §3, ruled 2026-12-12 [all]): every two-deck filter takes Spotify's
 * half-window shape, A's flat to the centre and then closing, B's open by the centre (DJ club pairs 34
 * and 84, BitChord bef2c9d24); the one-deck lpIn and lpOut still run over the whole window.
 */
public class FilterShapeTest {
    private static final double D = 16;

    private static Curves fx(String e) {
        return MixOverride.presetCurves(MixOverride.fromJson(Json.parse(
                "{\"preset\":\"custom\",\"lanes\":{\"volume\":\"crossfade\",\"eq\":\"none\",\"effect\":\"" + e + "\"}}")), D, 0.5);
    }

    private static void same(double[][] want, double[][] got) {
        assertEquals(want.length, got.length);
        for (int i = 0; i < want.length; i++) assertArrayEquals(want[i], got[i], 1e-6);
    }

    @Test
    public void lpInHpOutTakesTheHalfWindow() {
        Curves c = fx("lpInHpOut");
        same(new double[][]{{8, 20}, {16, 1000}}, c.out.get("highpassHz"));
        same(new double[][]{{0, 400}, {8, 20000}}, c.in.get("lowpassHz"));
        assertNull(c.out.get("lowpassHz"));
        assertNull(c.in.get("highpassHz"));
    }

    @Test
    public void hpInLpOutTakesTheHalfWindow() {
        Curves c = fx("hpInLpOut");
        same(new double[][]{{8, 20000}, {16, 400}}, c.out.get("lowpassHz"));
        same(new double[][]{{0, 1000}, {8, 20}}, c.in.get("highpassHz"));
        assertNull(c.out.get("highpassHz"));
        assertNull(c.in.get("lowpassHz"));
    }

    @Test
    public void theOneDeckFiltersStillRunTheWholeWindow() {
        same(new double[][]{{0, 400}, {16, 20000}}, fx("lpIn").in.get("lowpassHz"));
        same(new double[][]{{0, 20000}, {16, 400}}, fx("lpOut").out.get("lowpassHz"));
    }
}
