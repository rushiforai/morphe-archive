package app.template.extension.truecaller;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RecentsPreviewTest {
    @Test
    public void aNewScreenHearsNothingWhileTheSwitchIsOff() {
        assertFalse(RecentsPreview.mustTell(null, false, false));
        assertTrue(RecentsPreview.mustTell(null, true, false));
    }

    @Test
    public void aRestoredScreenIsToldEitherWay() {
        assertTrue(RecentsPreview.mustTell(null, false, true));
        assertTrue(RecentsPreview.mustTell(null, true, true));
    }

    @Test
    public void laterOnlyAChangeIsTold() {
        assertFalse(RecentsPreview.mustTell(true, true, false));
        assertFalse(RecentsPreview.mustTell(false, false, false));
        assertTrue(RecentsPreview.mustTell(true, false, false));
        assertTrue(RecentsPreview.mustTell(false, true, false));
    }
}
