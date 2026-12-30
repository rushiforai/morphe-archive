package app.template.extension.flashscore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.Test;

import app.template.extension.hevalcontrols.CountryPicks;

/** The countries of the headers and what the picks hide. */
public class CountryFilterTest {
    private static final Set<String> NONE = Collections.emptySet();

    private static Set<String> set(String... keys) {
        return new HashSet<>(Arrays.asList(keys));
    }

    @Test
    public void theHeaderNamesTheCountry() {
        assertEquals("GB-ENG", CountryFilter.key("football", "ENGLAND"));
        assertEquals("US", CountryFilter.key("basketball", "USA"));
        assertEquals("name europe", CountryFilter.key("football", "EUROPE"));
        assertEquals("name atlantis", CountryFilter.key("football", "ATLANTIS"));
        assertNull("a tour", CountryFilter.key("tennis", "ATP - SINGLES"));
        assertNull(CountryFilter.key("football", ""));
        assertNull(CountryFilter.key("football", null));
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("da", "DK"));
            assertEquals("the same key in every language", "DE", CountryFilter.key("football", "TYSKLAND"));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    public void picksDecide() {
        CountryPicks picks = new CountryPicks(set("DK", "@africa"), false, set("basketball:US"));
        assertTrue(CountryFilter.hides(picks, "football", "DENMARK"));
        assertTrue(CountryFilter.hides(picks, "football", "EGYPT"));
        assertTrue(CountryFilter.hides(picks, "basketball", "USA"));
        assertFalse(CountryFilter.hides(picks, "football", "USA"));
        assertFalse(CountryFilter.hides(picks, "football", "AFRICA"));
        CountryPicks only = new CountryPicks(set("DK"), true, NONE);
        assertFalse(CountryFilter.hides(only, "football", "DENMARK"));
        assertTrue(CountryFilter.hides(only, "football", "SPAIN"));
        for (String stays : new String[] {"EUROPE", "WORLD", "SOUTH AMERICA", "\u0395\u03a5\u03a1\u03a9\u03a0\u0397"}) assertFalse(stays, CountryFilter.hides(only, "football", stays));
        assertFalse(CountryFilter.hides(only, "tennis", "ATP - SINGLES"));
        assertFalse(CountryFilter.hides(CountryPicks.NONE, "football", "SPAIN"));
    }

    @Test
    public void namesReadWell() {
        assertEquals("North & Central America", CountryFilter.title("NORTH & CENTRAL AMERICA"));
        assertEquals("USA", CountryFilter.title("USA"));
        assertEquals("Denmark", CountryFilter.title("Denmark"));
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("tr", "TR"));
            assertEquals("no Turkish dotless i", "Finland", CountryFilter.title("FINLAND"));
        } finally {
            Locale.setDefault(before);
        }
    }
}
