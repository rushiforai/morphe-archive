package io.github.sabopura.violatv.danmaku;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.Collections;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import io.github.sabopura.violatv.Fields;
import io.github.sabopura.violatv.emotes.Emotes;

/** A message's pieces: runs of words, and each emote alone, whether Twitch's or a third party's. */
public class LineTest {
    @Before
    @After
    public void reset() throws ReflectiveOperationException {
        java.lang.reflect.Field failed = io.github.sabopura.violatv.core.Guard.class.getDeclaredField("FAILED");
        failed.setAccessible(true);
        Arrays.fill((boolean[]) failed.get(null), false);
        Fields.write(Emotes.class, "global", Collections.emptyMap());
        Fields.write(Emotes.class, "channel", Collections.emptyMap());
    }

    @Test
    public void wordsRunTogetherAndEachEmoteIsAPieceOfItsOwn() {
        Fields.write(Emotes.class, "global", Collections.singletonMap("KEKW", "bttv-kekw"));
        Line line = new Line(true);
        line.text("  so KEKW\tthat ", Collections.singletonMap("that", "twitch-that"));
        line.text(" was");
        line.twitch("Kappa", "25");
        line.text("  ");
        line.done();
        assertEquals(Arrays.asList("so ", "KEKW", "\t", "that", "  was", "Kappa"), line.texts);
        assertEquals(Arrays.asList(null, "bttv-kekw", null, "twitch-that", null, String.format(Line.TWITCH, "25")), line.urls);
        assertEquals("so KEKW\tthat  wasKappa", line.plain());
        // Only spaces: nothing is left.
        Line spaces = new Line(true);
        spaces.text("   ");
        assertEquals(Collections.emptyList(), spaces.done().texts);
    }

    @Test
    public void withImagesOffEverythingIsWords() {
        Fields.write(Emotes.class, "global", Collections.singletonMap("KEKW", "bttv-kekw"));
        Line line = new Line(false);
        line.text("KEKW ", Collections.singletonMap("KEKW", "twitch"));
        line.twitch("Kappa", "25");
        line.done();
        assertEquals(Collections.singletonList("KEKW Kappa"), line.texts);
        assertEquals(Collections.singletonList(null), line.urls);
    }

    @Test
    public void anEmptyMessageHasNoPieces() {
        Line line = new Line(true).done();
        assertEquals(Collections.emptyList(), line.texts);
        assertEquals("", line.plain());
    }
}
