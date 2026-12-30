package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashSet;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Hours and words settings: lists underneath, so saving, profiles and resets are the list ones. */
public class HoursAndWordsTest {
    private static final String REGISTRY = "hevalcontrols-registry:1\n"
            + "quiet_hours\tQuiet hours\t\tNotifications\t0\t0\t0\t\thours\n"
            + "own_words\tHide by name\t\tLeagues\t0\t0\t0\t\twords\n";

    @Before
    public void setUp() {
        HevalSettings.resetForTests();
        Registry.install(REGISTRY);
        HevalSettings.initForTests(new FakeStore());
    }

    @After
    public void tearDown() {
        HevalSettings.resetForTests();
        Registry.install(null);
    }

    @Test
    public void bothKindsAreListsThatAProfileCarries() {
        Feature hours = Registry.get().feature("quiet_hours"), words = Registry.get().feature("own_words");
        assertTrue(hours.isList() && hours.isHours() && !hours.isWords() && !hours.isSwitch());
        assertTrue(words.isList() && words.isWords() && !words.isHours());
        assertTrue(HevalSettings.setHidden("quiet_hours", Collections.singleton("22:00-07:30")));
        assertTrue(HevalSettings.setHidden("own_words", new HashSet<>(Arrays.asList("U19", "Friendly"))));
        String text = SettingsTransfer.export(Registry.get());
        HevalSettings.resetAll();
        assertFalse(NameRules.matches("own_words", "Club Friendly"));
        assertTrue(SettingsTransfer.apply(SettingsTransfer.parse(text, Registry.get())));
        assertArrayEquals(new int[] {22 * 60, 7 * 60 + 30}, QuietHours.of(HevalSettings.pickedHidden("quiet_hours")));
        assertTrue(NameRules.matches("own_words", "Club Friendly"));
        assertTrue(NameRules.matches("own_words", "EURO u19, Qualification"));
        assertFalse("whole words only", NameRules.matches("own_words", "Friendlyville Cup"));
        HevalSettings.setPaused(true);
        assertFalse("the pause is stock", NameRules.matches("own_words", "Club Friendly"));
        assertFalse(QuietHours.active("quiet_hours"));
    }

    @Test
    public void rangesCrossMidnight() {
        int[] night = QuietHours.parse("22:00-07:00");
        assertTrue(QuietHours.contains(night, 22 * 60));
        assertTrue(QuietHours.contains(night, 0));
        assertTrue(QuietHours.contains(night, 7 * 60 - 1));
        assertFalse(QuietHours.contains(night, 7 * 60));
        assertFalse(QuietHours.contains(night, 12 * 60));
        int[] day = QuietHours.parse("09:15-17:00");
        assertTrue(QuietHours.contains(day, 9 * 60 + 15));
        assertFalse(QuietHours.contains(day, 17 * 60));
        assertFalse(QuietHours.contains(day, 0));
    }

    @Test
    public void onlyRealRangesAreRead() {
        assertEquals("22:05-00:00", QuietHours.key(22 * 60 + 5, 0));
        assertEquals("00:00-07:00", QuietHours.key(0, 7 * 60));
        assertArrayEquals(new int[] {0, 7 * 60}, QuietHours.parse("00:00-07:00"));
        assertArrayEquals(new int[] {23 * 60 + 59, 0}, QuietHours.parse("23:59-00:00"));
        assertNull(QuietHours.key(60, 60));
        assertNull(QuietHours.key(24 * 60, 60));
        assertNull(QuietHours.key(-1, 60));
        assertNull(QuietHours.key(0, 24 * 60));
        for (String bad : new String[] {null, "", "22-7", "24:00-07:00", "22:60-07:00", "22:00-22:00", "2a:00-07:00", "22:00_07:00"}) {
            assertNull(bad, QuietHours.parse(bad));
        }
        assertNull(QuietHours.of(Collections.<String>emptySet()));
        assertFalse(QuietHours.active("unknown"));
    }

    @Test
    public void womenYouthAndReserveNames() {
        for (String name : new String[] {"Women's Super League", "UEFA Champions League Women", "Frauen-Bundesliga", "Liga F",
                "Premi\u00e8re Ligue F\u00e9minine", "Serie A Femminile", "NWSL", "WTA Doha", "Friendlies (W)", "Damallsvenskan"}) {
            assertTrue(name, NameRules.isWomen(name));
        }
        for (String name : new String[] {"UEFA Youth League", "EURO U19", "U-21 Bundesliga", "Copa Sub-20", "Under 18 Premier League",
                "Primavera 1", "Junioren Bundesliga"}) {
            assertTrue(name, NameRules.isYouth(name));
        }
        for (String name : new String[] {"Premier League 2", "Reserve League", "Liga de Reservas"}) assertTrue(name, NameRules.isReserve(name));
        for (String name : new String[] {"Club Friendly Games", "int-friendly-games-women", "WORLD \u00b7 Friendlies", "Amichevoli"}) {
            assertTrue(name, NameRules.isFriendly(name));
        }
        for (String name : new String[] {"Premier League", "LaLiga", "Bundesliga", "2. Bundesliga", "Serie A", "Ligue 1", "UEFA Champions League",
                "Copa Sudamericana", "J1 League", "World Cup 2026", "ATP Doha", "NBA", "Superliga", "U100 Cup", "Subaru Cup", "Unfriendlyville", "", null}) {
            assertFalse(name, NameRules.isWomen(name) || NameRules.isYouth(name) || NameRules.isReserve(name) || NameRules.isFriendly(name));
        }
    }

    @Test
    public void typedWordsAreCleaned() {
        assertEquals(Arrays.asList("U19", "Friendly", "Copa del Rey"), NameRules.words(" U19,Friendly ,, u19\nCopa del Rey,"));
        assertTrue(NameRules.words("  ").isEmpty());
        assertTrue(NameRules.hasWord("fifa (w) cup", "(w)"));
        assertTrue(NameRules.hasWord("a1 a", "a"));
        assertFalse(NameRules.hasWord("a1", "a"));
    }

    @Test
    public void matchTextLeavesEmptyLinesOut() {
        assertEquals("Arsenal 2-1 Chelsea\nPremier League\nSat 20:45\nEmirates\nhttps://x",
                MatchText.of("Arsenal", " Chelsea", "2-1", "Premier League", "Sat 20:45", "Emirates", "https://x"));
        assertEquals("Arsenal vs Chelsea\nhttps://x", MatchText.of("Arsenal", "Chelsea", null, "", null, " ", "https://x"));
        assertNull(MatchText.of("Arsenal", "", "1-0", null, null, null, null));
    }

    @Test
    public void activeFollowsThePhonesClock() {
        Calendar clock = Calendar.getInstance();
        int now = clock.get(Calendar.HOUR_OF_DAY) * 60 + clock.get(Calendar.MINUTE), day = 24 * 60;
        // Two hours on each side, so a slow run cannot cross an edge.
        int before = (now + day - 120) % day, after = (now + 120) % day;
        assertTrue(HevalSettings.setHidden("quiet_hours", Collections.singleton(QuietHours.key(before, after))));
        assertTrue(QuietHours.active("quiet_hours"));
        assertTrue(HevalSettings.setHidden("quiet_hours", Collections.singleton(QuietHours.key(after, before))));
        assertFalse(QuietHours.active("quiet_hours"));
        assertTrue(HevalSettings.setHidden("quiet_hours", Collections.singleton("no range")));
        assertFalse(QuietHours.active("quiet_hours"));
    }

    @Test
    public void youthAgesAreTwelveToTwentyThree() {
        for (String name : new String[] {"U12 Cup", "Cup U23", "Under-12", "Sub 23"}) assertTrue(name, NameRules.isYouth(name));
        for (String name : new String[] {"U11 Cup", "Cup U24", "U190", "U1", "U 9 Cup"}) assertFalse(name, NameRules.isYouth(name));
    }
}
