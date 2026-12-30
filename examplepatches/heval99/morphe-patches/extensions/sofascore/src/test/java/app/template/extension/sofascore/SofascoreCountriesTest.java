package app.template.extension.sofascore;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;

import org.junit.Test;

import app.template.extension.hevalcontrols.OptionIcons;

/** The continents of Sofascore's country keys, and the flags of "Hide countries in one sport". */
public class SofascoreCountriesTest {
    @Test
    public void keysHaveAContinent() {
        String[][] keys = {{"DK", "europe"}, {"EN", "europe"}, {"SX", "europe"}, {"WA", "europe"}, {"NX", "europe"}, {"XK", "europe"}, {"TU", "oceania"},
                {"SW", "north-america"}, {"BR", "south-america"}, {"JP", "asia"}, {"EG", "africa"}, {"QQ", "countries"}, {"slug:world", "international"},
                {"slug:europe-amateur", "international"}, {"slug:south-america", "international"}, {"slug:atp", "tours"}};
        for (String[] key : keys) assertEquals(key[0], key[1], SofascoreCountries.continent(key[0]));
        assertEquals("basketball/north-america", SofascoreCountries.INSTANCE.groupOf("basketball:US", "USA"));
        assertEquals("international", SofascoreCountries.INSTANCE.groupOf("slug:world", "World"));
        assertEquals("Football", SofascoreCountries.INSTANCE.groupLabel("football"));
    }

    @Test
    public void aCountryInOneSportHasItsFlag() {
        assertEquals(OptionIcons.countryFlag("US"), CountryIcons.icon("basketball:US"));
        assertEquals(CountryIcons.imageUrl("US"), CountryIcons.imageUrl("basketball:US"));
        assertNotNull(CountryIcons.icon("slug:world"));
    }
}
