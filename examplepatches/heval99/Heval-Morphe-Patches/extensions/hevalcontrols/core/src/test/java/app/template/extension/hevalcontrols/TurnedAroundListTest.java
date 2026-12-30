package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/**
 * "Hide countries" and "Only show picked countries" (2026-12-26): one list used in two ways, with picks of its own for each, so
 * that a list of hidden countries never becomes a list of the only ones shown.
 */
public class TurnedAroundListTest {
    private static final String LIST = "app.countries", ONLY = "app.countries_only";
    private static final String REGISTRY = "hevalcontrols-registry:1\n"
            + LIST + "\tHide countries\tHides them.\tMatch filters\t0\t1\t0\t\tlist\n"
            + ONLY + "\tOnly show picked countries\tShows them.\tMatch filters\t0\t1\t0\t\n"
            + "app.countries_sport\tHide countries in one sport\t\tMatch filters\t0\t1\t0\t\tlist\n"
            + "app.finished\tHide finished\t\tMatch filters\t0\t1\t0\t\n";

    private FakeStore store;

    @Before
    public void setUp() {
        HevalSettings.resetForTests();
        Registry.install(REGISTRY);
        store = new FakeStore();
        HevalSettings.synchronousOptionsFlush = true;
    }

    @After
    public void tearDown() {
        HevalSettings.resetForTests();
        Registry.install(null);
    }

    private static Set<String> set(String... keys) {
        return new HashSet<>(Arrays.asList(keys));
    }

    private void start(boolean only, String... picks) {
        store.values.put("f." + ONLY, only);
        if (picks.length > 0) store.values.put("l." + LIST, set(picks));
        HevalSettings.initForTests(store);
    }

    private static boolean hides(String country) {
        return CountryPicks.read(LIST, "app.countries_sport").hides(country, "europe", null);
    }

    @Test
    public void hiddenCountriesDoNotBecomeTheOnlyOnesShown() {
        start(false, "ES", "IT");
        assertTrue(hides("ES"));

        assertTrue(HevalSettings.setEnabled(ONLY, true));
        assertTrue("nothing is picked for this way yet", HevalSettings.pickedHidden(LIST).isEmpty());
        assertEquals(set("ES", "IT"), HevalSettings.pickedOtherWay(LIST));
        assertFalse("without a pick everything shows", hides("ES"));
        assertFalse(hides("DK"));

        assertTrue(HevalSettings.setHidden(LIST, set("DK")));
        assertFalse(hides("DK"));
        assertTrue(hides("ES"));

        assertTrue(HevalSettings.setEnabled(ONLY, false));
        assertEquals(set("ES", "IT"), HevalSettings.pickedHidden(LIST));
        assertEquals(set("DK"), HevalSettings.pickedOtherWay(LIST));
        assertTrue(hides("ES"));
        assertFalse(hides("DK"));
    }

    @Test
    public void whoUsesItTurnedAroundKeepsWhatIsShown() {
        // Saved by a bundle from before: the picks are what stays.
        start(true, "DK", "SE");
        assertFalse(hides("DK"));
        assertTrue(hides("ES"));
        assertTrue(HevalSettings.setEnabled(ONLY, true));
        assertEquals("already so, nothing moves", set("DK", "SE"), HevalSettings.pickedHidden(LIST));
        assertTrue(HevalSettings.setEnabled(ONLY, false));
        assertFalse("shown countries do not become the hidden ones", hides("DK"));
        assertEquals(set("DK", "SE"), HevalSettings.pickedOtherWay(LIST));
    }

    @Test
    public void bothListsSurviveARestartAndGoWithAReset() {
        start(false, "ES");
        HevalSettings.setEnabled(ONLY, true);
        HevalSettings.setHidden(LIST, set("DK"));
        HevalSettings.resetForTests();
        Registry.install(REGISTRY);
        HevalSettings.initForTests(store);
        assertEquals(set("DK"), HevalSettings.pickedHidden(LIST));
        assertEquals(set("ES"), HevalSettings.pickedOtherWay(LIST));

        Map<String, Object> before = HevalSettings.savedChoices();
        HevalSettings.setHidden(LIST, Collections.<String>emptySet());
        HevalSettings.setEnabled(ONLY, false);
        HevalSettings.setHidden(LIST, Collections.<String>emptySet());
        assertTrue(HevalSettings.isOnDefault(Registry.get().feature(LIST)));
        assertTrue(HevalSettings.restoreChoices(before));
        assertEquals("undo brings both back", set("ES"), HevalSettings.pickedOtherWay(LIST));

        assertTrue(HevalSettings.reset(Arrays.asList(LIST, ONLY)));
        assertTrue(HevalSettings.pickedOtherWay(LIST).isEmpty());
        assertTrue(HevalSettings.restoreChoices(before));
        assertTrue(HevalSettings.resetAll());
        assertTrue(HevalSettings.pickedHidden(LIST).isEmpty());
        assertTrue(HevalSettings.pickedOtherWay(LIST).isEmpty());
    }

    @Test
    public void aSettingsTextCarriesBothLists() {
        start(false, "ES");
        HevalSettings.setEnabled(ONLY, true);
        HevalSettings.setHidden(LIST, set("DK"));
        String text = SettingsTransfer.export(Registry.get());
        HevalSettings.resetAll();

        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text, Registry.get());
        assertEquals(0, parsed.skipped);
        assertTrue(SettingsTransfer.apply(parsed));
        assertTrue(HevalSettings.isChosen(ONLY));
        assertEquals(set("DK"), HevalSettings.pickedHidden(LIST));
        assertEquals(set("ES"), HevalSettings.pickedOtherWay(LIST));
        assertEquals("the same again changes nothing", 0, SettingsTransfer.changes(parsed));
    }

    /** What a bundle from before wrote: no line about the other way. */
    private static String oldText(boolean only, String... picks) {
        StringBuilder text = new StringBuilder("hevalcontrols-settings:1\n");
        for (String pick : picks) text.append("l\t" + LIST + "\t").append(pick).append('\n');
        return text + "f\t" + ONLY + "\t" + (only ? 1 : 0) + "\n";
    }

    @Test
    public void anOldBackupMeansWhatItMeantThen() {
        for (boolean only : new boolean[] {false, true}) {
            for (boolean now : new boolean[] {false, true}) {
                HevalSettings.resetForTests();
                Registry.install(REGISTRY);
                store = new FakeStore();
                start(now, "ES", "IT");
                assertTrue(SettingsTransfer.apply(SettingsTransfer.parse(oldText(only, "DK"), Registry.get())));
                String what = "backup only=" + only + ", now only=" + now;
                assertEquals(what, only, HevalSettings.isChosen(ONLY));
                assertEquals(what, set("DK"), HevalSettings.pickedHidden(LIST));
                assertEquals(what, !only, hides("DK"));
                assertEquals(what, only, hides("ES"));
                // Replaced like every list when it is the same way; put aside when it is the other one.
                assertEquals(what, only == now ? set() : set("ES", "IT"), HevalSettings.pickedOtherWay(LIST));
            }
        }
    }

    /** Up to 4.0.0-dev.6 a list could only hide, and no text names the switch (review of 27 December 2026). */
    @Test
    public void aBackupFromBeforeTheSwitchStillHides() {
        for (boolean now : new boolean[] {false, true}) {
            for (String[] picks : new String[][] {{"DK"}, {}}) {
                HevalSettings.resetForTests();
                Registry.install(REGISTRY);
                store = new FakeStore();
                start(now, "ES", "IT");
                StringBuilder text = new StringBuilder("hevalcontrols-settings:1\n");
                for (String pick : picks) text.append("l\t" + LIST + "\t").append(pick).append('\n');
                SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text.toString(), Registry.get());
                String what = "picks=" + picks.length + ", now only=" + now;
                assertEquals(what + ": hidden countries in use are lost, those shown go aside", !now && picks.length == 0 ? 1 : 0, SettingsTransfer.emptied(parsed));
                assertEquals(what, picks.length, parsed.named());
                assertTrue(what, SettingsTransfer.changes(parsed) > 0);
                assertTrue(what, SettingsTransfer.apply(parsed));
                assertFalse(what, HevalSettings.isChosen(ONLY));
                assertEquals(what, set(picks), HevalSettings.pickedHidden(LIST));
                assertEquals(what, picks.length == 1, hides("DK"));
                assertFalse(what, hides("ES"));
                assertEquals(what, now ? set("ES", "IT") : set(), HevalSettings.pickedOtherWay(LIST));
            }
        }
    }

    /** Written by the real exporter of that version, with 208 countries (and two picks for one sport where it had them). */
    private static String written(String name) throws Exception {
        try (java.io.InputStream in = TurnedAroundListTest.class.getResourceAsStream("/settings-texts/" + name + ".txt")) {
            java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
            byte[] part = new byte[8192];
            for (int n; (n = in.read(part)) > 0; ) out.write(part, 0, n);
            return out.toString("UTF-8");
        }
    }

    @Test
    public void realTextsOfOlderVersionsKeepTheirMeaning() throws Exception {
        for (String name : new String[] {"v3.6.0-hide", "v4.0.0-dev.9-hide", "v4.0.0-dev.9-only"}) {
            for (boolean now : new boolean[] {false, true}) {
                String what = name + ", now only=" + now;
                boolean only = name.endsWith("only"), knowsSports = !name.startsWith("v3");
                HevalSettings.resetForTests();
                Registry.install(REGISTRY);
                store = new FakeStore();
                store.values.put("l.app.countries_sport", set("tennis:FR"));
                start(now, "XX", "YY");

                SettingsTransfer.Parsed parsed = SettingsTransfer.parse(written(name), Registry.get());
                assertEquals(what, 0, parsed.skipped);
                assertTrue(what, SettingsTransfer.apply(parsed));

                assertEquals(what, only, HevalSettings.isChosen(ONLY));
                assertEquals(what, 208, HevalSettings.pickedHidden(LIST).size());
                assertEquals(what, !only, hides("DE"));
                assertEquals(what, only, hides("ZZ"));
                assertEquals("the user's own picks for the other way stay: " + what, only == now ? set() : set("XX", "YY"),
                        HevalSettings.pickedOtherWay(LIST));
                assertEquals("a text from before the sport list leaves it alone: " + what,
                        knowsSports ? set("tennis:US", "football:DK") : set("tennis:FR"), HevalSettings.pickedHidden("app.countries_sport"));
                CountryPicks picks = CountryPicks.read(LIST, "app.countries_sport");
                assertEquals(what, !knowsSports || only, picks.hides(knowsSports ? "ZZ" : "FR", "europe", "tennis"));
                assertEquals("written again it says the same: " + what, 0,
                        SettingsTransfer.changes(SettingsTransfer.parse(SettingsTransfer.export(Registry.get()), Registry.get())));
            }
        }
    }

    /** An update in place: what older versions stored is read as it was. */
    @Test
    public void anUpdateKeepsTheStoredChoices() throws Exception {
        for (boolean only : new boolean[] {false, true}) {
            HevalSettings.resetForTests();
            Registry.install(REGISTRY);
            store = new FakeStore();
            store.values.put("l.app.countries_sport", set("tennis:US"));
            start(only, "ES", "IT");
            Map<String, Object> before = new HashMap<>(store.values);
            assertEquals(!only, hides("ES"));
            assertEquals(only, hides("DK"));
            assertTrue(CountryPicks.read(LIST, "app.countries_sport").hides("US", "northamerica", "tennis"));
            assertEquals("nothing is rewritten", before, store.values);
        }
    }

    @Test
    public void theQuestionBeforeAnImportCountsWhatIsLost() {
        start(true, "DK");
        assertTrue(HevalSettings.applyChoices(null, Collections.singletonMap(LIST + HevalSettings.OTHER_SUFFIX, set("ES", "IT"))));
        String head = SettingsTransfer.export(Registry.get()).split("\n")[0] + "\n";

        // Written before the switch: its empty hide list replaces the hidden countries that are aside; DK goes aside.
        SettingsTransfer.Parsed old = SettingsTransfer.parse(head + "l\t" + LIST + "\t\n", Registry.get());
        assertTrue(old.valid);
        assertEquals("ES and IT go", 1, SettingsTransfer.emptied(old));
        assertEquals("one row", 1, SettingsTransfer.changes(old));
        assertTrue(SettingsTransfer.apply(old));
        assertTrue(HevalSettings.pickedHidden(LIST).isEmpty());
        assertEquals(set("DK"), HevalSettings.pickedOtherWay(LIST));

        // Again: nothing left to lose, nothing to change.
        assertEquals(0, SettingsTransfer.emptied(old));
        assertEquals(0, SettingsTransfer.changes(old));
    }

    @Test
    public void anOldBackupLeavesTheOtherWayAlone() {
        start(false, "ES");
        HevalSettings.setEnabled(ONLY, true);
        HevalSettings.setHidden(LIST, set("SE"));
        assertTrue(SettingsTransfer.apply(SettingsTransfer.parse(oldText(true, "DK"), Registry.get())));
        assertEquals(set("DK"), HevalSettings.pickedHidden(LIST));
        assertEquals(set("ES"), HevalSettings.pickedOtherWay(LIST));
    }

    @Test
    public void oneWriteForBoth() {
        start(false, "ES");
        int before = store.commits;
        HevalSettings.setEnabled(ONLY, true);
        assertEquals(before + 1, store.commits);
        // A plain switch and a list nobody can turn around are written as before.
        HevalSettings.setEnabled("app.finished", true);
        HevalSettings.setHidden("app.countries_sport", set("tennis:US"));
        assertNull(store.values.get("x.app.countries_sport"));
        assertEquals(before + 3, store.commits);
    }

    @Test
    public void aFailedWriteChangesNeither() {
        start(false, "ES");
        store.failCommits = true;
        assertFalse(HevalSettings.setEnabled(ONLY, true));
        assertFalse(HevalSettings.isChosen(ONLY));
        assertEquals(set("ES"), HevalSettings.pickedHidden(LIST));
        assertTrue(HevalSettings.pickedOtherWay(LIST).isEmpty());
    }

    @Test
    public void theListAndItsSwitchAreOneRow() {
        start(false, "ES");
        SettingsLayout layout = SettingsLayout.of(Registry.get().features());
        assertEquals(3, layout.items.size());
        SettingsLayout.Item row = layout.item(LIST);
        assertEquals(row, layout.item(ONLY));
        assertEquals(SettingsLayout.Item.LIST, row.type);
        assertEquals("Hide countries", row.shownTitle());
        assertTrue(row.isOn());
        HevalSettings.setEnabled(ONLY, true);
        assertEquals("Only show picked countries", row.shownTitle());
        assertFalse("nothing is picked, so everything shows", row.isOn());
        assertEquals("still found by its name", row, SettingsSearch.search(layout, "only show").get(0).item);
        assertNull(layout.item("app.countries_sport").only());
        assertEquals("the row is one change", 1, HevalSettings.pendingRestartCount());
    }
}
