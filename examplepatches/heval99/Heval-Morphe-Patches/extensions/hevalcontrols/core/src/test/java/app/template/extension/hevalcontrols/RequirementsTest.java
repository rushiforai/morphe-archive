package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** What the settings screen shows and does for settings that need another one, and its undo (2026-12-23). */
public class RequirementsTest {
    private static final String REGISTRY = "hevalcontrols-registry:1\n"
            + "master\tSpoiler-free\t\tSpoilers\t0\t0\t0\t\n"
            + "lists\tHide in lists\t\tSpoilers\t1\t0\t0\tmaster\n"
            + "deep\tHide in search\t\tSpoilers\t0\t0\t0\tlists\n"
            + "gone\tLeft out\t\tSpoilers\t1\t0\t0\tnot_here\n"
            + "countries\tHide countries\t\tLists\t0\t0\t0\t\tlist\n"
            + "picky\tNeeds a pick\t\tLists\t1\t0\t0\tcountries\n";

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

    private static Feature feature(String id) {
        return Registry.get().feature(id);
    }

    @Test
    public void aSettingWorksOnlyWhenAllItNeedsIsOn() {
        assertTrue(Requirements.met(feature("master")));
        assertFalse(Requirements.met(feature("lists")));
        assertFalse(Requirements.met(feature("deep")));
        HevalSettings.setEnabled("master", true);
        assertTrue(Requirements.met(feature("lists")));
        assertTrue(Requirements.met(feature("deep")));
        assertFalse(Requirements.met(feature("gone")));
    }

    @Test
    public void turningOnIncludesWhatIsNeededOutermostFirst() {
        HevalSettings.setEnabled("lists", false);
        Map<String, Boolean> plan = Requirements.toTurnOn(feature("deep"));
        assertEquals(Arrays.asList("master", "lists", "deep"), new ArrayList<>(plan.keySet()));
        assertEquals(Arrays.asList("Spoiler-free", "Hide in lists"), Requirements.others(plan, feature("deep")));
        assertTrue(HevalSettings.applyChoices(plan, null));
        assertTrue(HevalSettings.isEnabled("deep"));
    }

    @Test
    public void aChecklistSavesOnlyWhatChangedAndWhatItNeeds() {
        java.util.List<Feature> options = Arrays.asList(feature("lists"), feature("deep"), feature("gone"));
        // lists and gone start on, deep off.
        assertTrue(Requirements.toSave(options, new boolean[] {true, false, true}).isEmpty());
        assertEquals(Collections.singletonMap("lists", false), Requirements.toSave(options, new boolean[] {false, false, true}));
        Map<String, Boolean> picked = Requirements.toSave(options, new boolean[] {true, true, true});
        assertEquals(Arrays.asList("master", "deep"), new ArrayList<>(picked.keySet()));
        HevalSettings.setEnabled("gone", false);
        assertEquals(Collections.singletonMap("gone", true), Requirements.toSave(options, new boolean[] {true, false, true}));
    }

    @Test
    public void whatSwitchesCannotSolveHasNoPlan() {
        assertNull(Requirements.toTurnOn(feature("gone")));
        assertNull(Requirements.toTurnOn(feature("picky")));
        HevalSettings.setHidden("countries", "FR", true);
        assertEquals(Collections.singletonMap("picky", true), Requirements.toTurnOn(feature("picky")));
    }

    @Test
    public void aPageCountsOnlyRowsThatWork() {
        SettingsLayout layout = SettingsLayout.of(Registry.get().features());
        SettingsLayout.Page spoilers = layout.page(Groups.SPOILERS);
        assertEquals(0, spoilers.onCount());
        HevalSettings.setEnabled("master", true);
        assertEquals(2, spoilers.onCount());
        assertFalse(layout.item("countries").isOn());
        HevalSettings.setHidden("countries", "FR", true);
        assertTrue(layout.item("countries").isOn());
        // The pause is shown by its own notice.
        HevalSettings.setPaused(true);
        assertEquals(2, spoilers.onCount());
    }

    @Test
    public void undoPutsBackExactlyWhatWasSaved() {
        HevalSettings.setEnabled("master", true);
        HevalSettings.setHidden("countries", new HashSet<>(Arrays.asList("FR", "ES")));
        HevalSettings.setPaused(true);
        Map<String, Object> saved = HevalSettings.savedChoices();
        assertTrue(HevalSettings.resetAll());
        HevalSettings.setEnabled("deep", true);
        assertFalse(HevalSettings.isPaused());

        assertTrue(HevalSettings.restoreChoices(saved));
        assertTrue(HevalSettings.isChosen("master"));
        assertFalse(HevalSettings.isChosen("deep"));
        assertEquals(new HashSet<>(Arrays.asList("FR", "ES")), HevalSettings.pickedHidden("countries"));
        assertTrue(HevalSettings.isPaused());
        // "lists" was never touched: it stays on its default instead of being saved.
        assertEquals(saved, HevalSettings.savedChoices());
        assertFalse(HevalSettings.restoreChoices(null));
    }
}
