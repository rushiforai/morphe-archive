package app.template.extension.sofascore;

import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class MatchRowsTest {

    @Test
    public void aHiddenPartIsNullAndAShownOneUntouched() {
        Object part = new Object();
        assertNull(MatchRows.without(true, part));
        assertSame(part, MatchRows.without(false, part));
        assertNull(MatchRows.without(false, null));
    }

    @Test
    public void withoutSettingsTheRowStaysStock() {
        Object part = new Object();
        assertSame(part, MatchRows.logo(part));
        assertSame(part, MatchRows.bell(part));
        assertSame(part, MatchRows.liveStream(part));
        assertSame(part, MatchRows.crowdsourcing(part));
    }
}
