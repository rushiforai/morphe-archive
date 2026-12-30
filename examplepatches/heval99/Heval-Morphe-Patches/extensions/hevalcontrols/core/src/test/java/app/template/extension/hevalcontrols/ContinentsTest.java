package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.junit.Test;

/** The groups of the country lists, the code of a country's name, and what the picks hide. */
public class ContinentsTest {
    private static final Continents ISO = new Continents(CompetitionKinds.PLAIN) {
        @Override
        protected String continent(String key, String label) {
            return of(key);
        }
    };

    private static Set<String> set(String... keys) {
        return new HashSet<>(Arrays.asList(keys));
    }

    @Test
    public void footballCountriesGoByRanking() {
        String[] order = {"Europe", "England", "Italy", "Spain", "Germany", "France", "Denmark", "Wales", "San Marino", "South America", "Argentina",
                "Brazil", "Mexico", "USA", "Morocco", "Japan", "Australia", "Neverland", "World"};
        for (int i = 1; i < order.length; i++) assertTrue(order[i - 1] + " before " + order[i], Continents.place(order[i - 1]) < Continents.place(order[i]));
        assertEquals(Continents.place("England"), Continents.place("ENGLAND Amateur"));
        assertEquals("Africa", Continents.continentName(Continents.place("Morocco")));
        assertEquals("North and Central America", Continents.continentName(Continents.place("North & Central America")));
        assertEquals("International", Continents.continentName(Continents.place("International (clubs)")));
        assertEquals("South America", Continents.continentName(Continents.place("Am\u00e9rique du Sud")));
        assertEquals("Europe", Continents.continentName(Continents.place("Avrupa")));
        assertEquals("Asia", Continents.continentName(Continents.place("Asien")));
        assertEquals("International", Continents.continentName(Continents.place("Welt")));
        assertTrue(Continents.isRanked("football/leagues") && Continents.isRanked("leagues") && Continents.isRanked("europe"));
        assertFalse(Continents.isRanked("basketball/leagues") || Continents.isRanked(null) || Continents.isRanked(""));
    }

    @Test
    public void everyCountryHasAContinent() {
        // Not countries with teams: Antarctica and uninhabited islands.
        Set<String> none = set("AQ", "BV", "GS", "HM", "TF", "UM");
        for (String iso : Locale.getISOCountries()) if (!none.contains(iso)) assertNotNull(iso, Continents.of(iso));
        assertEquals("europe", Continents.of("GB-ENG"));
        assertEquals("europe", Continents.of("XK"));
        assertNull(Continents.of("ZZ"));
        assertNull(Continents.of(null));
    }

    @Test
    public void namesGiveTheCode() {
        String[][] names = {{"ENGLAND", "GB-ENG"}, {"USA", "US"}, {"South Korea", "KR"}, {"Ivory Coast", "CI"}, {"C\u00f4te d\u2019Ivoire", "CI"},
                {"Bosnia & Herzegovina", "BA"}, {"Bosnia-Herzegovina", "BA"}, {"T\u00fcrkiye", "TR"}, {"DENMARK", "DK"}, {"Cura\u00e7ao", "CW"}};
        for (String[] name : names) assertEquals(name[0], name[1], Continents.isoOf(name[0]));
        assertNull(Continents.isoOf("ATP - SINGLES"));
        assertNull(Continents.isoOf(" "));
        Locale before = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("da", "DK"));
            assertEquals("DE", Continents.isoOf("TYSKLAND"));
            assertEquals("GB-SCT", Continents.isoOf("SKOTLAND"));
            Locale.setDefault(Locale.GERMANY);
            assertEquals("ES", Continents.isoOf("SPANIEN"));
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    public void groupsOfBothLists() {
        assertEquals("africa", ISO.groupOf("EG", "Egypt"));
        assertEquals("basketball/north-america", ISO.groupOf("basketball:US", "USA"));
        assertNull("a key of another kind", ISO.groupOf("slug:world", "World"));
        assertEquals("Africa", ISO.groupLabel("africa"));
        assertEquals("North and Central America", ISO.groupLabel("basketball/north-america"));
        assertEquals("Basketball", ISO.groupLabel("basketball"));
        assertEquals("All of Africa", ISO.wholeGroupLabel("basketball/africa"));
        assertNull(ISO.wholeGroupLabel("basketball"));
        assertNull(ISO.wholeGroupLabel(Continents.TOURS));
        assertTrue(ISO.groupOrder("europe") < ISO.groupOrder("international"));
        assertTrue(ISO.groupOrder("football") < ISO.groupOrder("basketball"));
    }

    @Test
    public void picksHideCountriesAndContinents() {
        CountryPicks picks = new CountryPicks(set("DK", "@africa"), false, Collections.<String>emptySet());
        assertTrue(picks.hides("DK", "europe", null));
        assertTrue(picks.hides("EG", "africa", "football"));
        assertFalse(picks.hides("ES", "europe", "football"));
        assertFalse(picks.hides(null, "africa", null));
        assertTrue(CountryPicks.NONE.none());
        assertFalse(CountryPicks.NONE.hides("DK", "europe", "football"));
    }

    @Test
    public void turnedAroundEverythingElseGoes() {
        CountryPicks picks = new CountryPicks(set("DK", "@south-america"), true, Collections.<String>emptySet());
        assertFalse(picks.hides("DK", "europe", null));
        assertFalse(picks.hides("BR", "south-america", null));
        assertTrue(picks.hides("ES", "europe", null));
        assertTrue(picks.hides("Atlantis", Continents.COUNTRY, null));
        for (String stays : new String[] {Continents.INTERNATIONAL, Continents.TOURS, null}) assertFalse(picks.hides("x", stays, null));
        assertFalse("a search finds everything", picks.hidesInSearch("ES", "europe", null));
        // Without a pick it would hide every match.
        assertFalse(new CountryPicks(Collections.<String>emptySet(), true, Collections.<String>emptySet()).hides("ES", "europe", null));
    }

    @Test
    public void oneSportOnly() {
        CountryPicks picks = new CountryPicks(Collections.<String>emptySet(), false, set("football:US", "@basketball/asia"));
        assertTrue(picks.hides("US", "north-america", "football"));
        assertFalse(picks.hides("US", "north-america", "basketball"));
        assertTrue(picks.hides("CN", "asia", "basketball"));
        assertFalse(picks.hides("CN", "asia", "football"));
        assertFalse(picks.hides("US", "north-america", null));
        // With both: a shown country can still be hidden in one sport.
        CountryPicks both = new CountryPicks(set("US"), true, set("football:US"));
        assertTrue(both.hides("US", "north-america", "football"));
        assertFalse(both.hides("US", "north-america", "basketball"));
        assertTrue(both.hidesInSearch("US", "north-america", "football"));
    }

    @Test
    public void namesAsTheAppsWriteThem() {
        assertEquals("DO", Continents.isoOf("Dominican Rep."));
        assertEquals("VC", Continents.isoOf("Saint Vincent and The Grenadines"));
        assertEquals("TL", Continents.isoOf("Timor-Leste (East Timor)"));
        assertEquals("ST", Continents.isoOf("Sao Tome and Principe"));
        for (String south : new String[] {"SOUTH AMERICA", "Ju\u017ena Amerika", "Ji\u017en\u00ed Amerika", "D\u00e9l-Amerika"}) {
            assertEquals(south, "south-america", Continents.continentAt(Continents.place(south)));
        }
        assertEquals("north-america", Continents.continentAt(Continents.place("Am\u00e9rica del Norte")));
    }
}
