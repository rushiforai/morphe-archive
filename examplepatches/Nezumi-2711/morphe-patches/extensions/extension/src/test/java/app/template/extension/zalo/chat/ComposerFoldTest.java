package app.template.extension.zalo.chat;

import static app.template.extension.zalo.chat.ComposerFold.AA;
import static app.template.extension.zalo.chat.ComposerFold.MIC;
import static app.template.extension.zalo.chat.ComposerFold.MORE;
import static app.template.extension.zalo.chat.ComposerFold.OTHER;
import static app.template.extension.zalo.chat.ComposerFold.PHOTO;
import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class ComposerFoldTest {
    private static final int[] ALL = { AA, MORE, MIC, PHOTO };

    private static boolean[] folds(boolean... values) {
        return values;
    }

    @Test
    public void allFold() {
        boolean[] result = ComposerFold.folds(ALL, true, true, true, true, false);
        assertArrayEquals(folds(true, true, true, true), result);
        assertTrue(ComposerFold.arrow(result));
    }

    @Test
    public void keptButtonsStay() {
        assertArrayEquals(folds(true, false, true, false), ComposerFold.folds(ALL, true, false, true, false, false));
    }

    @Test
    public void oneButtonToFoldStaysShown() {
        boolean[] result = ComposerFold.folds(ALL, false, true, false, false, false);
        assertArrayEquals(folds(false, false, false, false), result);
        assertFalse(ComposerFold.arrow(result));
    }

    @Test
    public void nothingToFold() {
        assertFalse(ComposerFold.arrow(ComposerFold.folds(ALL, false, false, false, false, false)));
        assertFalse(ComposerFold.arrow(ComposerFold.folds(new int[0], true, true, true, true, false)));
    }

    @Test
    public void unknownButtonsAlwaysFold() {
        assertArrayEquals(folds(true, true, false),
            ComposerFold.folds(new int[] { OTHER, OTHER, PHOTO }, false, false, false, false, false));
    }

    @Test
    public void floatingKeepsTheLastButton() {
        assertArrayEquals(folds(true, true, true, false), ComposerFold.folds(ALL, true, true, true, true, true));
        assertArrayEquals(folds(false, false), ComposerFold.folds(new int[] { MIC, PHOTO }, true, true, true, true, true));
        assertArrayEquals(folds(true, true, false),
            ComposerFold.folds(new int[] { MORE, MIC, OTHER }, true, true, true, true, true));
    }

    @Test
    public void timeoutIsAChoiceOrTheDefault() {
        assertEquals(3000, ComposerFold.timeout(3000));
        assertEquals(10000, ComposerFold.timeout(10000));
        assertEquals(ComposerFold.DEFAULT_TIMEOUT, ComposerFold.timeout(0));
        assertEquals(ComposerFold.DEFAULT_TIMEOUT, ComposerFold.timeout(1234));
    }

    @Test
    public void timerWaitsForAHeldButtonThenStartsAgain() {
        assertEquals(ComposerFold.POLL, ComposerFold.tick(true, false));
        assertEquals(ComposerFold.POLL, ComposerFold.tick(true, true));
        assertEquals(ComposerFold.RESTART, ComposerFold.tick(false, true));
        assertEquals(ComposerFold.COLLAPSE, ComposerFold.tick(false, false));
    }
}
