package app.template.extension.scores365;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/** The continent of a country goes by its name, the rest by the app's marks. */
public class Scores365CountriesTest {
    @Test
    public void namesAndMarksDecide() {
        assertEquals("europe", Scores365Countries.group(false, false, "England"));
        assertEquals("north-america", Scores365Countries.group(false, false, "USA"));
        assertEquals("international", Scores365Countries.group(true, false, "International"));
        assertEquals("tours", Scores365Countries.group(false, true, "ATP"));
        assertEquals("a real one the app marks wrong", "europe", Scores365Countries.group(false, true, "Scotland"));
        assertEquals("countries", Scores365Countries.group(false, false, "Atlantis"));
        assertEquals("asia", Scores365Countries.INSTANCE.groupOf("12", "Japan"));
        assertNull(Scores365Countries.INSTANCE.groupOf("12", "Atlantis"));
    }
}
