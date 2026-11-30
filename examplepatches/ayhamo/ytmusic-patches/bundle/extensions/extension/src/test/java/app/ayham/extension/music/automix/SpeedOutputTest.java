package app.ayham.extension.music.automix;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

import org.junit.Test;

/**
 * Prism #510 (1.8.8.5, 06064530): with float PCM output Media3 sends the sound past Sonic, so the
 * output takes a new speed and puts it back to 1x by itself; Prism's onPlaybackParametersChanged put
 * the picked speed back, and the two fought several times a second until the app was stopped.
 *
 * Our decks can't fight that way: every speed we set (Engine.speed, used by the playlist speed, the
 * mix's tempo glide and its nudges, AddonDirect following them) is kept in our own record
 * (Engine.speedOf), and nothing reads the player's applied speed back or listens for it to change.
 * YT Music 9.30.53's media3 (dca = DefaultAudioSink, dcg = MediaCodecAudioRenderer, also the
 * classes of our addon player) has no float output: the sink reports float PCM as transcoded only,
 * so the renderer never asks a decoder for float, and every PCM input runs through its processors.
 * These tests keep it that way.
 */
public class SpeedOutputTest {

    /** A player as Morphe's speed patch leaves it; oneOnly: an output that plays at 1x whatever it is given. */
    public static final class Player {
        int calls;
        float applied = 1f;
        boolean oneOnly;

        public void patch_setPlaybackParameters(float speed, float pitch) {
            calls++;
            applied = oneOnly ? 1f : speed;
        }
    }

    @Test
    public void aSpeedChangedWhilePlayingIsSetOnceEach() {
        Player p = new Player();
        // the reporter's pattern: the extremes, then a few quick milder changes (a tempo glide's steps)
        float[] steps = {1.08f, 0.92f, 1.03f, 1.01f, 1f};
        for (float s : steps) {
            Engine.speed(p, s);
            assertEquals(s, p.applied, 0);
            assertEquals(s, Engine.speedOf(p), 0);
        }
        assertEquals(steps.length, p.calls);
    }

    @Test
    public void anOutputThatRefusesTheSpeedIsNotFought() {
        Player p = new Player();
        p.oneOnly = true;
        Engine.speed(p, 1.05f);
        assertEquals("the output put it back to 1x", 1f, p.applied, 0);
        // 3 s of servo ticks (AddonDirect's and the engine's, every 10 ms): they decide on the speed
        // we set, never on the one the output plays, so nothing is set again
        for (int tick = 0; tick < 300; tick++) assertEquals(1.05f, Engine.speedOf(p), 0);
        assertEquals("set once, not fought", 1, p.calls);
        // a later output that plays it: the next change goes through as usual
        p.oneOnly = false;
        Engine.speed(p, 1f);
        assertEquals(1f, p.applied, 0);
        assertEquals(2, p.calls);
    }

    @Test
    public void nothingReadsThePlayersSpeedBack() throws Exception {
        Path root = sourceRoot();
        StringBuilder found = new StringBuilder();
        try (Stream<Path> files = Files.walk(root)) {
            files.filter(f -> f.toString().endsWith(".java")).forEach(f -> {
                try {
                    String src = new String(Files.readAllBytes(f), StandardCharsets.UTF_8);
                    for (String bad : new String[]{"onPlaybackParametersChanged", "getPlaybackParameters", "getPlaybackParams"})
                        if (src.contains(bad)) found.append(root.relativize(f)).append(": ").append(bad).append('\n');
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            });
        }
        assertEquals("a speed read back from the player can fight an output that plays at 1x only (Prism #510)", "", found.toString());
        String engine = new String(Files.readAllBytes(root.resolve("automix/Engine.java")), StandardCharsets.UTF_8);
        int at = engine.indexOf("static float speedOf(Object player)");
        assertTrue("Engine.speedOf is there", at >= 0);
        String body = engine.substring(at, engine.indexOf('}', at));
        assertTrue("speedOf reads our own record", body.contains("speeds.get(player)"));
        assertFalse("speedOf never asks the player", body.contains("invoke("));
    }

    /** The extension's music sources, found from wherever the tests run (the module, the bundle or the repo). */
    private static Path sourceRoot() {
        String rel = "src/main/java/app/ayham/extension/music";
        for (Path d = Paths.get(System.getProperty("user.dir")).toAbsolutePath(); d != null; d = d.getParent())
            for (String sub : new String[]{"", "extension/", "extensions/extension/", "bundle/extensions/extension/"}) {
                Path p = d.resolve(sub + rel);
                if (Files.isDirectory(p)) return p;
            }
        throw new AssertionError(rel + " not found from " + System.getProperty("user.dir"));
    }
}
