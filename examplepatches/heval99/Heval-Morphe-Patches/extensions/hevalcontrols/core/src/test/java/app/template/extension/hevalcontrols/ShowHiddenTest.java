package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** "Show hidden matches for now": the match filters off in this process, everything else and what is saved untouched. */
public class ShowHiddenTest {
    private static final String REGISTRY = "hevalcontrols-registry:1\n"
            + "app.competitions\tHide competitions\t\tMatch filters\t0\t1\t0\t\tlist\n"
            + "app.countries\tHide countries\t\tMatch filters\t0\t1\t0\t\tlist\n"
            + "app.countries_only\tOnly show picked countries\t\tMatch filters\t0\t1\t0\t\n"
            + "app.finished\tHide finished\t\tMatch filters\t0\t0\t0\t\n"
            + "sofascore.quick_hide\tHide from pages\t\tMatch filters\t0\t0\t0\t\n"
            + "app.spoiler\tSpoiler-free\t\tSpoiler-free\t0\t0\t0\t\n"
            + "app.spoiler_matches\tMarked matches\t\tSpoiler-free\t0\t0\t0\tapp.spoiler\tlist\n"
            + "app.quiet\tQuiet hours\t\tNotifications\t0\t0\t0\t\thours\n";

    private FakeStore store;

    @Before
    public void setUp() {
        HevalSettings.resetForTests();
        Registry.install(REGISTRY);
        store = new FakeStore();
        HevalSettings.initForTests(store);
    }

    @After
    public void tearDown() {
        HevalSettings.resetForTests();
        Registry.install(null);
    }

    private static Set<String> set(String... keys) {
        return new HashSet<>(Arrays.asList(keys));
    }

    private void setUpFilters() {
        HevalSettings.setHidden("app.competitions", set("17"));
        HevalSettings.setHidden("app.countries", set("DK"));
        HevalSettings.setEnabled("app.finished", true);
        HevalSettings.setEnabled("sofascore.quick_hide", true);
        HevalSettings.setEnabled("app.spoiler", true);
        HevalSettings.setHidden("app.spoiler_matches", set("5"));
        HevalSettings.setHidden("app.quiet", set("22:00-07:00"));
    }

    private static void assertFilters(boolean on) {
        assertEquals(on ? set("17") : set(), HevalSettings.getHidden("app.competitions"));
        assertEquals(on, HevalSettings.isHidden("app.competitions", "17"));
        assertEquals(on, CountryPicks.read("app.countries", null).hides("DK", "europe", null));
        assertEquals(on, HevalSettings.isEnabled("app.finished"));
        assertTrue("a menu entry hides nothing by itself", HevalSettings.isEnabled("sofascore.quick_hide"));
        assertTrue(HevalSettings.isEnabled("app.spoiler"));
        assertEquals("scores stay covered", set("5"), HevalSettings.getHidden("app.spoiler_matches"));
        assertEquals("alerts stay quiet", set("22:00-07:00"), HevalSettings.getHidden("app.quiet"));
    }

    @Test
    public void onlyTheMatchFiltersAreOffAndNothingIsSaved() {
        setUpFilters();
        assertFilters(true);
        int commits = store.commits;
        String saved = SettingsTransfer.export(Registry.get());

        HevalSettings.setShowingHidden(true);
        assertTrue(HevalSettings.isShowingHidden());
        assertFilters(false);
        assertEquals("the settings screen still shows the picks", set("17"), HevalSettings.pickedHidden("app.competitions"));
        assertTrue(HevalSettings.isChosen("app.finished"));
        assertEquals(saved, SettingsTransfer.export(Registry.get()));
        assertEquals("nothing is written", commits, store.commits);

        HevalSettings.setHidden("app.competitions", "8", true);
        assertTrue("a change of the lists does not end it", HevalSettings.getHidden("app.competitions").isEmpty());

        HevalSettings.setShowingHidden(false);
        assertEquals(set("17", "8"), HevalSettings.getHidden("app.competitions"));
    }

    @Test
    public void onlyShowingPickedCountriesIsOffToo() {
        HevalSettings.setHidden("app.countries", set("DK"));
        HevalSettings.setEnabled("app.countries_only", true);
        HevalSettings.setHidden("app.countries", set("DK"));
        assertTrue(CountryPicks.read("app.countries", null).hides("SE", "europe", null));
        HevalSettings.setShowingHidden(true);
        assertFalse(CountryPicks.read("app.countries", null).hides("SE", "europe", null));
        HevalSettings.setShowingHidden(false);
        assertTrue(CountryPicks.read("app.countries", null).hides("SE", "europe", null));
    }

    @Test
    public void asksForARestartWhereTheAppKeepsItsLists() {
        HevalSettings.setHidden("app.competitions", set("17"));
        HevalSettings.setHidden("app.countries", set("DK"));
        HevalSettings.resetForTests();
        HevalSettings.initForTests(store);
        assertEquals(0, HevalSettings.pendingRestartCount());
        HevalSettings.setShowingHidden(true);
        assertEquals("one tap is one change", 1, HevalSettings.pendingRestartCount());
        HevalSettings.setShowingHidden(false);
        assertEquals(0, HevalSettings.pendingRestartCount());
    }

    @Test
    public void livesThroughARestartFromPatchSettingsButNotThroughALaterStart() {
        setUpFilters();
        HevalSettings.keepShowingHidden();
        assertFalse("not showing: nothing to keep", store.values.containsKey(HevalSettings.KEY_SHOW_HIDDEN));

        HevalSettings.setShowingHidden(true);
        HevalSettings.keepShowingHidden();
        HevalSettings.resetForTests();
        HevalSettings.initForTests(store);
        assertTrue(HevalSettings.isShowingHidden());
        assertFilters(false);
        assertEquals("the lists were built that way", 0, HevalSettings.pendingRestartCount());
        long at = Long.parseLong((String) store.values.get(HevalSettings.KEY_SHOW_HIDDEN));
        HevalSettings.setShowingHidden(false);
        assertFilters(true);
        HevalSettings.keepShowingHidden();
        HevalSettings.resetForTests();
        HevalSettings.initForTests(store);
        assertFalse("hidden again, then a restart right after the first one", HevalSettings.isShowingHidden());
        assertFilters(true);

        store.values.put(HevalSettings.KEY_SHOW_HIDDEN, String.valueOf(at));
        assertTrue(HevalSettings.restartedShowingHidden(store, at));
        assertFalse(HevalSettings.restartedShowingHidden(store, at + HevalSettings.RESTART_WINDOW_MS));
        assertFalse("the clock went back", HevalSettings.restartedShowingHidden(store, at - 1));
        store.values.put(HevalSettings.KEY_SHOW_HIDDEN, "soon");
        assertFalse(HevalSettings.restartedShowingHidden(store, at));
        store.values.put(HevalSettings.KEY_SHOW_HIDDEN, true);
        assertFalse(HevalSettings.restartedShowingHidden(store, at));
    }

    @Test
    public void isOfferedOnlyWithAFilter() {
        assertFalse(HevalSettings.hasMatchFilters());
        HevalSettings.setEnabled("sofascore.quick_hide", true);
        HevalSettings.setEnabled("app.spoiler", true);
        HevalSettings.setEnabled("app.countries_only", true);
        assertFalse("none of them hides a match", HevalSettings.hasMatchFilters());
        HevalSettings.setHidden("app.countries", Collections.singleton("DK"));
        assertTrue(HevalSettings.hasMatchFilters());
    }
}
