package app.template.extension.fotmob;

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
        for (String name : new String[] {"DR1", null, "", " Viaplay ", "DR1"}) CalendarTv.add(names, name);
        assertEquals(Arrays.asList("DR1", "Viaplay"), names);
        assertEquals("TV: DR1, Viaplay", CalendarTv.line(names));
        assertNull(CalendarTv.line(new ArrayList<String>()));
    }
}
