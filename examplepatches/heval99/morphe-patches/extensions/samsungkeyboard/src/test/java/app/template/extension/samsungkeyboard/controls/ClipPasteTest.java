package app.template.extension.samsungkeyboard.controls;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** The order of several ticked clips and the text they make. */
public class ClipPasteTest {
    @Test
    public void clipsStayInTheOrderTheyWereTicked() {
        String a = "a", b = "b", c = "c";
        List<Object> ticked = ClipPaste.merge(Collections.emptyList(), Arrays.asList(c));
        // The keyboard hands them over as they are in the list.
        ticked = ClipPaste.merge(ticked, Arrays.asList(a, c));
        ticked = ClipPaste.merge(ticked, Arrays.asList(a, b, c));
        assertEquals(Arrays.asList(c, a, b), ticked);
        // Unticked and ticked again: now the last one.
        ticked = ClipPaste.merge(ticked, Arrays.asList(a, b));
        assertEquals(Arrays.asList(a, b, c), ClipPaste.merge(ticked, Arrays.asList(a, b, c)));
    }

    @Test
    public void twoClipsWithTheSameTextAreTwoClips() {
        String one = new String("same"), two = new String("same");
        assertEquals(2, ClipPaste.merge(Arrays.asList(one), Arrays.asList(two, one)).size());
        assertEquals(0, ClipPaste.merge(Arrays.asList(one), Arrays.asList()).size());
    }

    @Test
    public void textsAreJoinedWithNewLinesAndPicturesLeftOut() {
        assertEquals("one\ntwo", ClipPaste.join(Arrays.asList("one", "", null, "two")));
        assertEquals("one", ClipPaste.join(Arrays.asList("one")));
        assertEquals("", ClipPaste.join(Arrays.asList(null, "")));
    }
}
