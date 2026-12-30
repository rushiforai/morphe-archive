package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class CalendarTvTest {
    @Test
    public void namesKeepTheAppsOrderAndAreListedOnce() {
        List<String> names = new ArrayList<>();
        for (String name : new String[] {"TV 2 Sport", null, " ", " Viaplay ", "TV 2 Sport"}) CalendarTv.add(names, name);
        assertEquals(Arrays.asList("TV 2 Sport", "Viaplay"), names);
        assertEquals("TV: TV 2 Sport, Viaplay", CalendarTv.line(names));
        assertNull(CalendarTv.line(new ArrayList<String>()));
    }

    @Test
    public void theLineGoesBelowTheAppsOwnText() {
        assertEquals("https://example.org/1\nTV: DR1", CalendarTv.withLine("https://example.org/1", "TV: DR1"));
        assertEquals("TV: DR1", CalendarTv.withLine(null, "TV: DR1"));
        assertEquals("TV: DR1", CalendarTv.withLine(" ", "TV: DR1"));
    }

    @Test
    public void aLineBelongsToItsMatchAndOnlyTheLastFewAreKept() {
        for (int id = 1; id <= CalendarTv.MAX_MATCHES; id++) CalendarTv.keep(id, "TV: " + id);
        assertEquals("TV: 1", CalendarTv.lineOf(1));
        assertNull(CalendarTv.lineOf(99));
        CalendarTv.keep(1, "TV: other country");
        CalendarTv.keep(99, "TV: 99");
        assertEquals("seen again last, so it stays", "TV: other country", CalendarTv.lineOf(1));
        assertNull("the oldest goes", CalendarTv.lineOf(2));
        assertEquals("TV: 3", CalendarTv.lineOf(3));
        CalendarTv.keep(3, null);
        assertNull("a list without channels forgets the old one", CalendarTv.lineOf(3));
    }
}
