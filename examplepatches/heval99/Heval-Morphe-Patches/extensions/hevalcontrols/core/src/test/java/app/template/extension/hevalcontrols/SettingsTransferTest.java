package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Profiles and backup: exporting the choices, reading them back, and applying them in one write. */
public class SettingsTransferTest {
    /** ads (switch, on), quiet (switch, off), patchtime (build-time only), countries (list). */
    private static final String REGISTRY = "hevalcontrols-registry:1\n"
            + "ads\tHide ads\t\tA\t1\t0\t0\t\n"
            + "quiet\tQuiet\t\tA\t0\t0\t0\t\n"
            + "patchtime\tPatch time\t\tA\t1\t0\t1\t\n"
            + "countries\tHidden countries\t\tA\t0\t0\t0\t\tlist\n";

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

    @Test
    public void exportListsRuntimeSwitchesAndPickedKeysButNotBuildTimeFeatures() {
        HevalSettings.setEnabled("quiet", true);
        HevalSettings.setEnabled("ads", false);
        HevalSettings.setHidden("countries", set("FR", "ES"));
        String text = SettingsTransfer.export(Registry.get());
        assertEquals("hevalcontrols-settings:1\n"
                + "f\tads\t0\n"
                + "f\tquiet\t1\n"
                + "l\tcountries\tES\n"
                + "l\tcountries\tFR\n", text);
    }

    @Test
    public void resetPutsOnlyTheNamedSettingsBack() {
        HevalSettings.setEnabled("quiet", true);
        HevalSettings.setEnabled("ads", false);
        HevalSettings.setHidden("countries", set("FR"));
        HevalSettings.setPaused(true);
        for (String id : new String[] {"quiet", "ads", "countries"}) {
            assertFalse(id, HevalSettings.isOnDefault(Registry.get().feature(id)));
        }

        assertTrue(HevalSettings.reset(Arrays.asList("ads", "countries")));
        assertTrue(HevalSettings.isChosen("ads"));
        assertTrue(HevalSettings.pickedHidden("countries").isEmpty());
        assertTrue("not named, so kept", HevalSettings.isChosen("quiet"));
        assertTrue("the pause is not a setting of a page", HevalSettings.isPaused());
        assertTrue(HevalSettings.isOnDefault(Registry.get().feature("ads")));
        assertTrue(HevalSettings.isOnDefault(Registry.get().feature("countries")));
        assertTrue(HevalSettings.isOnDefault(Registry.get().feature("patchtime")));
        assertFalse(HevalSettings.reset(Collections.<String>emptyList()));
    }

    @Test
    public void exportThenImportRestoresTheChoices() {
        HevalSettings.setEnabled("quiet", true);
        HevalSettings.setHidden("countries", set("FR", "ES"));
        String text = SettingsTransfer.export(Registry.get());

        HevalSettings.resetAll();
        assertFalse(HevalSettings.isChosen("quiet"));
        assertTrue(HevalSettings.pickedHidden("countries").isEmpty());

        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text, Registry.get());
        assertTrue(parsed.valid);
        assertEquals(0, parsed.skipped);
        assertTrue(SettingsTransfer.apply(parsed));
        assertTrue(HevalSettings.isChosen("quiet"));
        assertTrue(HevalSettings.isChosen("ads"));
        assertEquals(set("FR", "ES"), HevalSettings.pickedHidden("countries"));
    }

    @Test
    public void countsTheRowsAProfileWouldChange() {
        SettingsTransfer.Parsed profile = SettingsTransfer.parse(SettingsTransfer.export(Registry.get()), Registry.get());
        assertEquals(0, SettingsTransfer.changes(profile));
        HevalSettings.setEnabled("quiet", true);
        HevalSettings.setHidden("countries", set("FR"));
        assertEquals(2, SettingsTransfer.changes(profile));
        assertEquals(-1, SettingsTransfer.changes(SettingsTransfer.parse("nothing", Registry.get())));
    }

    @Test
    public void theOptionsOfOneChoiceCountAsOneChange() {
        Registry.install("hevalcontrols-registry:1\n"
                + "slow\tSlower\t\tMotion\t0\t0\t0\t\t\t\tSpeed\n"
                + "off\tOff\t\tMotion\t0\t0\t0\t\t\t\tSpeed\n");
        HevalSettings.initForTests(new FakeStore());
        HevalSettings.setEnabled("slow", true);
        assertEquals(1, SettingsTransfer.changes(SettingsTransfer.parse(
                "hevalcontrols-settings:1\nf\tslow\t0\nf\toff\t1\n", Registry.get())));
    }

    private static java.util.List<String> differences(String records) {
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse("hevalcontrols-settings:1\n" + records, Registry.get());
        java.util.List<String> lines = SettingsTransfer.differences(parsed);
        assertEquals(lines.size(), SettingsTransfer.changes(parsed));
        if (parsed.valid) assertTrue(SettingsTransfer.apply(parsed));
        assertEquals("applied, so nothing differs", Collections.emptyList(), SettingsTransfer.differences(parsed));
        return lines;
    }

    @Test
    public void saysWhatChangesPerRow() {
        Registry.install("hevalcontrols-registry:1\n"
                + "ads\tHide ads\t\tA\t1\t0\t0\t\n"
                + "quiet\tQuiet\t\tA\t0\t0\t0\t\n"
                + "countries\tHide countries\t\tA\t0\t0\t0\t\tlist\n"
                + "words\tHide names\t\tA\t0\t0\t0\t\twords\n"
                + "times\tQuiet hours\t\tA\t0\t0\t0\t\thours\n"
                + "fast\tFaster\t\tMotion\t0\t0\t0\t\t\t\tSpeed\n"
                + "off\tOff\t\tMotion\t0\t0\t0\t\t\t\tSpeed\n");
        HevalSettings.resetForTests();
        HevalSettings.initForTests(new FakeStore());
        HevalSettings.setHidden("countries", set("FR", "ES"));
        HevalSettings.setEnabled("fast", true);

        assertEquals("in the order of the screen", Arrays.asList("Hide countries: 2 hidden \u2192 3 hidden", "Hide ads: On \u2192 Off",
                "Hide names: None \u2192 cup, u19", "Quiet hours: Off \u2192 22:00 to 07:00", "Speed: Faster \u2192 Off"),
                differences("f\tads\t0\nl\tcountries\tFR\nl\tcountries\tDK\nl\tcountries\tSE\nl\twords\tu19\nl\twords\tcup\n"
                        + "l\ttimes\t22:00-07:00\nf\toff\t1\n"));
        assertEquals("as many picks, but not the same ones; what the text leaves empty is emptied",
                Arrays.asList("Hide countries: 3 hidden \u2192 other picks, 3 hidden", "Hide names: cup, u19 \u2192 None",
                        "Quiet hours: 22:00 to 07:00 \u2192 Off", "Speed: Off \u2192 Normal"),
                differences("l\tcountries\tFR\nl\tcountries\tNO\nl\tcountries\tSE\nf\toff\t0\n"));
        assertTrue(SettingsTransfer.differences(SettingsTransfer.parse("nothing", Registry.get())).isEmpty());
    }

    @Test
    public void aChoiceTheTextTurnsOnWinsOverOneItDoesNotKnow() {
        Registry.install("hevalcontrols-registry:1\n"
                + "tab.new\tNew\t\tTabs\t0\t0\t0\t\t\t\tStart tab\n"
                + "tab.old\tOld\t\tTabs\t0\t0\t0\t\t\t\tStart tab\n");
        HevalSettings.resetForTests();
        HevalSettings.initForTests(new FakeStore());
        HevalSettings.setEnabled("tab.new", true);
        assertEquals(Collections.singletonList("Start tab: New \u2192 Old"), differences("f\ttab.old\t1\n"));
    }

    @Test
    public void anOlderProfileLeavesOneOptionOfAChoiceOn() {
        Registry.install("hevalcontrols-registry:1\n"
                + "tab.a\tA\t\tTabs\t0\t0\t0\t\t\t\tStart tab\n"
                + "tab.b\tB\t\tTabs\t0\t0\t0\t\t\t\tStart tab\n"
                + "tab.c\tC\t\tTabs\t0\t0\t0\t\t\t\tStart tab\n"
                + "other\tOther\t\tElsewhere\t0\t0\t0\t\t\t\tStart tab\n");
        HevalSettings.resetForTests();
        HevalSettings.initForTests(new FakeStore());
        HevalSettings.setEnabled("tab.c", true);
        HevalSettings.setEnabled("other", true);
        // Saved before tab.c existed, so it doesn't name it.
        assertTrue(SettingsTransfer.apply(SettingsTransfer.parse(
                "hevalcontrols-settings:1\nf\ttab.a\t0\nf\ttab.b\t1\n", Registry.get())));
        assertFalse(HevalSettings.isChosen("tab.a"));
        assertTrue(HevalSettings.isChosen("tab.b"));
        assertFalse(HevalSettings.isChosen("tab.c"));
        assertTrue("the same title in another section is another choice", HevalSettings.isChosen("other"));
        // A text edited by hand with two options on: the first one counts.
        assertTrue(SettingsTransfer.apply(SettingsTransfer.parse(
                "hevalcontrols-settings:1\nf\ttab.b\t1\nf\ttab.a\t1\n", Registry.get())));
        assertTrue(HevalSettings.isChosen("tab.a"));
        assertFalse(HevalSettings.isChosen("tab.b"));
    }

    @Test
    public void applyIsOneWrite() {
        int before = store.commits;
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(
                "hevalcontrols-settings:1\nf\tads\t0\nf\tquiet\t1\nl\tcountries\tES\n", Registry.get());
        assertTrue(SettingsTransfer.apply(parsed));
        assertEquals(before + 1, store.commits);
    }

    @Test
    public void aListMissingFromTheTextIsImportedAsEmpty() {
        HevalSettings.setHidden("countries", set("ES"));
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse("hevalcontrols-settings:1\nf\tads\t1\n", Registry.get());
        assertTrue(SettingsTransfer.apply(parsed));
        assertTrue(HevalSettings.pickedHidden("countries").isEmpty());
    }

    @Test
    public void unknownWrongKindAndBadRecordsAreSkippedAndCounted() {
        String text = "hevalcontrols-settings:1\n"
                + "f\tads\t0\n"
                + "f\tmissing.feature\t1\n"      // unknown id
                + "f\tcountries\t1\n"            // a list written as a switch
                + "l\tads\tES\n"                 // a switch written as a list
                + "f\tpatchtime\t0\n"            // build-time only
                + "f\tquiet\tmaybe\n"            // bad value
                + "l\tcountries\t\n"             // empty key
                + "not a record\n";
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text, Registry.get());
        assertTrue(parsed.valid);
        assertEquals(Collections.singletonMap("ads", false), parsed.switches);
        assertEquals(7, parsed.skipped);
        assertTrue(SettingsTransfer.apply(parsed));
        assertFalse(HevalSettings.isChosen("ads"));
        assertFalse(HevalSettings.isChosen("quiet"));
    }

    @Test
    public void textWithoutTheHeaderOrWithAnotherVersionIsRejectedWholly() {
        assertFalse(SettingsTransfer.parse(null, Registry.get()).valid);
        assertFalse(SettingsTransfer.parse("", Registry.get()).valid);
        assertFalse(SettingsTransfer.parse("f\tads\t0\n", Registry.get()).valid);
        assertFalse(SettingsTransfer.parse("hevalcontrols-settings:2\nf\tads\t0\n", Registry.get()).valid);
        assertFalse(SettingsTransfer.apply(SettingsTransfer.parse("nonsense", Registry.get())));
        assertTrue(HevalSettings.isChosen("ads"));
    }

    @Test
    public void windowsLineEndingsAreAccepted() {
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse("hevalcontrols-settings:1\r\nf\tads\t0\r\nl\tcountries\tES\r\n", Registry.get());
        assertTrue(parsed.valid);
        assertEquals(0, parsed.skipped);
        assertEquals(set("ES"), parsed.lists.get("countries"));
    }

    @Test
    public void applyChoicesIgnoresWhatTheRegistryDoesNotHave() {
        assertFalse(HevalSettings.applyChoices(Collections.singletonMap("nope", true), null));
        assertFalse(HevalSettings.applyChoices(Collections.singletonMap("countries", true), null));
        assertFalse(HevalSettings.applyChoices(null, Collections.singletonMap("ads", set("ES"))));
        assertTrue(HevalSettings.applyChoices(Collections.singletonMap("quiet", true), null));
        assertTrue(HevalSettings.isChosen("quiet"));
    }

    @Test
    public void aRefusedWriteIsNotReportedAsImported() {
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(SettingsTransfer.HEADER + SettingsTransfer.VERSION + "\nf\tquiet\t1\n", Registry.get());
        store.refuseCommits = true;
        assertFalse(SettingsTransfer.apply(parsed));
        assertFalse(HevalSettings.isChosen("quiet"));
        store.refuseCommits = false;
        assertTrue(SettingsTransfer.apply(parsed));
        assertTrue(HevalSettings.isChosen("quiet"));
    }

    @Test
    public void aRefusedUndoOrResetSaysSo() {
        HevalSettings.setEnabled("quiet", true);
        java.util.Map<String, Object> saved = HevalSettings.savedChoices();
        HevalSettings.setEnabled("quiet", false);
        store.refuseCommits = true;
        assertFalse(HevalSettings.restoreChoices(saved));
        assertFalse(HevalSettings.resetAll());
        assertFalse(HevalSettings.setHidden("countries", set("FR")));
        assertFalse(HevalSettings.clearHidden("countries"));
        store.refuseCommits = false;
        assertTrue(HevalSettings.restoreChoices(saved));
        assertTrue(HevalSettings.isChosen("quiet"));
        store.failReads = true;
        assertNull(HevalSettings.savedChoices());
        assertFalse("unreadable: nothing is replaced", HevalSettings.restoreChoices(saved));
        assertFalse(HevalSettings.resetAll());
    }

    @Test
    public void aListHoldsExactlyTheMostKeysAllowed() {
        StringBuilder text = new StringBuilder(SettingsTransfer.HEADER).append(SettingsTransfer.VERSION).append('\n');
        for (int i = 0; i < HevalSettings.MAX_HIDDEN; i++) text.append("l\tcountries\tk").append(i).append('\n');
        assertTrue(SettingsTransfer.apply(SettingsTransfer.parse(text.toString(), Registry.get())));
        assertEquals(HevalSettings.MAX_HIDDEN, HevalSettings.pickedHidden("countries").size());
        assertEquals("all of them come back after a restart", HevalSettings.MAX_HIDDEN, HevalSettings.getHidden("countries").size());
        text.append("l\tcountries\tone_more\n");
        assertFalse(SettingsTransfer.apply(SettingsTransfer.parse(text.toString(), Registry.get())));
        assertEquals("a list that is too long changes nothing", HevalSettings.MAX_HIDDEN, HevalSettings.pickedHidden("countries").size());
    }

    @Test
    public void onlyAHigherVersionIsANewerFormat() {
        assertEquals("newer format", SettingsTransfer.parse(SettingsTransfer.HEADER + (SettingsTransfer.VERSION + 1) + "\n", Registry.get()).reason);
        assertEquals("not Patch settings", SettingsTransfer.parse(SettingsTransfer.HEADER + "0" + SettingsTransfer.VERSION + "\n", Registry.get()).reason);
        assertEquals("not Patch settings", SettingsTransfer.parse(SettingsTransfer.HEADER + "x\n", Registry.get()).reason);
    }

    @Test
    public void namedCountsOnlyWhatTheTextHolds() {
        String text = SettingsTransfer.HEADER + SettingsTransfer.VERSION + "\nf\tads\t0\nf\tquiet\t1\n";
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text, Registry.get());
        assertEquals("the empty list is applied too", 3, parsed.count());
        assertEquals(2, parsed.named());
        assertEquals(3, SettingsTransfer.parse(text + "l\tcountries\tFR\nl\tcountries\tES\n", Registry.get()).named());
    }
}
