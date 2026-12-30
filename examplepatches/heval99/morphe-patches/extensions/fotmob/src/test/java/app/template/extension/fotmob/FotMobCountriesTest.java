package app.template.extension.fotmob;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

import app.template.extension.hevalcontrols.Continents;

/** Every country of the picker has a continent. */
public class FotMobCountriesTest {
    @Test
    public void everySeedHasAContinent() {
        for (String code : CountrySeeds.NAMES.keySet()) assertNotEquals(code, Continents.COUNTRY, FotMobCountries.continent(code));
        assertEquals("europe", FotMobCountries.continent("ENG"));
        assertEquals("africa", FotMobCountries.continent("RSA"));
        assertEquals("international", FotMobCountries.continent("INT-2"));
        assertEquals("countries", FotMobCountries.continent("ZZZ"));
        assertEquals("asia", FotMobCountries.INSTANCE.groupOf("KSA", "Saudi Arabia"));
    }
}
