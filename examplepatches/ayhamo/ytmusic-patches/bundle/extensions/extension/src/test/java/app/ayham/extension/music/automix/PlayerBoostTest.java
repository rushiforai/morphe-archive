package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import org.junit.Test;

/**
 * Our player's boost is the decks' boost (the Judas jump, 2026-11-28): the same gain, the same
 * ceiling, the same rule for when there is one, and never Android's LoudnessEnhancer, a compressor
 * that played a loud master 2 to 4 dB under its level, so a mix's decks stepped it up.
 */
public class PlayerBoostTest {
    @Test
    public void aBoostTooSmallToHearGetsNoEffectOnEitherSide() {
        // Judas: +0.01 dB set the enhancer on, and with it the drop
        assertFalse(PlayerBoost.wanted(0.01));
        assertFalse(PlayerBoost.wanted(0));
        assertFalse(PlayerBoost.wanted(-3));
        assertFalse(PlayerBoost.wanted(Double.NaN));
        assertTrue(PlayerBoost.wanted(0.05));
        assertTrue(PlayerBoost.wanted(6));
        // no effect asked for: nothing is touched on the session (no Android call made)
        assertNull(PlayerBoost.attach("x", 1, 0.01));
    }

    @Test
    public void thePlayersLimiterHasTheDecksCeilingAndRelease() {
        // only these two: the decks' limiter is a brick-wall with look-ahead, the player's has none
        assertEquals(AddonPcm.DECK_CEILING_DBFS, PlayerBoost.CEILING_DBFS, 1e-6);
        assertEquals(app.ayham.extension.music.addons.AtmosWav.RELEASE_SEC * 1000, PlayerBoost.RELEASE_MS, 1e-3);
    }

    @Test
    public void aBoostTakenByAnotherAppIsNotCountedAsHeard() {
        // no effect, or an equalizer app took it: a mix turns that song's deck down by the boost (Engine.unboost)
        assertFalse(PlayerBoost.active(null));
        PlayerBoost.Boost b = new PlayerBoost.Boost(null);
        assertTrue(PlayerBoost.active(b));
        b.control = false;
        assertFalse(PlayerBoost.active(b));
    }

    /** A source file of this package, found from wherever the tests run (the module, the bundle or the repo). */
    private static String source(String name) throws Exception {
        String rel = "src/main/java/app/ayham/extension/music/automix/" + name;
        for (Path d = Paths.get(System.getProperty("user.dir")).toAbsolutePath(); d != null; d = d.getParent())
            for (String sub : new String[]{"", "extension/", "extensions/extension/", "bundle/extensions/extension/"}) {
                Path p = d.resolve(sub + rel);
                if (Files.isRegularFile(p)) return new String(Files.readAllBytes(p), StandardCharsets.UTF_8);
            }
        throw new AssertionError(rel + " not found from " + System.getProperty("user.dir"));
    }

    @Test
    public void bothSidesUseTheSameRuleAndNoEnhancer() throws Exception {
        String direct = source("AddonDirect.java"), pcm = source("AddonPcm.java"), engine = source("Engine.java");
        assertTrue("our player boosts through PlayerBoost", direct.contains("PlayerBoost.attach("));
        assertTrue("the decks bake a boost by the same rule", pcm.contains("PlayerBoost.wanted(db)"));
        assertTrue("a mix's addon deck follows the player's boost", engine.contains("unboost(ro, m.outId)") && engine.contains("unboost(ri, m.inId)"));
        assertFalse("LoudnessEnhancer is a compressor, not a gain", direct.contains("new android.media.audiofx.LoudnessEnhancer"));
    }
}
