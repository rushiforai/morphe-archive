package app.southstar21.extension.pinterest.bar;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class FullPageTest {
    @Test
    public void onlyAListThatEndsAtTheStripGrows() {
        assertTrue(FullPage.reaches(149, 149));
        assertFalse(FullPage.reaches(317, 149)); // Below a header.
        assertFalse(FullPage.reaches(0, 149)); // Up there already.
        assertFalse(FullPage.reaches(0, 0)); // No strip.
    }

    @Test
    public void ourShareIsNeverTakenForPinterests() {
        assertEquals(28, FullPage.own(177, 177, 149));
        // Set by Pinterest since: all of it is its own.
        assertEquals(56, FullPage.own(56, 177, 149));
        assertEquals(0, FullPage.own(0, 0, 0));
    }
}
