package app.template.extension.hevalcontrols;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

/** Heval Controls 2.0: home groups, the screen layout, search, and file transfer metadata (2026-12-19). */
public class SettingsLayoutTest {
    @Before
    public void setUp() {
        HevalSettings.resetForTests();
    }

    @After
    public void tearDown() {
        HevalSettings.resetForTests();
        Registry.install(null);
    }

    private static String fixture(String name) throws Exception {
        try (InputStream in = SettingsLayoutTest.class.getClassLoader().getResourceAsStream(name)) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buffer = new byte[4096];
            int read;
            while ((read = in.read(buffer)) != -1) out.write(buffer, 0, read);
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static String record(String id, String name, String description, String category, String extra) {
        return id + "\t" + name + "\t" + description + "\t" + category + "\t" + extra + "\n";
    }

    // ---- Checklists ----

    @Test
    public void switchesOfOneChecklistFormOneRow() throws Exception {
        RegistryCodec.Result result = RegistryCodec.decode(fixture("registry-v1-checklists.txt"));
        assertEquals(0, result.skipped);
        SettingsLayout layout = SettingsLayout.of(result.features);
        assertEquals(2, layout.items.size());
        SettingsLayout.Item tabs = layout.items.get(0);
        assertEquals(SettingsLayout.Item.CHECKLIST, tabs.type);
        assertEquals("Hide team page tabs", tabs.title);
        assertEquals(3, tabs.options.size());
        assertEquals("Squad", tabs.options.get(1).label);
        assertEquals(SettingsLayout.Item.SWITCH, layout.items.get(1).type);
        assertEquals("", layout.items.get(1).feature.checklist);
        // A link or a search to any of the options opens the row.
        assertEquals(tabs, layout.item("demo.hide_news"));
        assertEquals(tabs, SettingsSearch.search(layout, "squad").get(0).item);
        assertEquals(1, SettingsSearch.search(layout, "team media").size());
    }

    @Test
    public void aChecklistWithOneSwitchStaysASwitch() throws Exception {
        List<Feature> one = RegistryCodec.decode(fixture("registry-v1-checklists.txt")).features.subList(0, 1);
        SettingsLayout.Item item = SettingsLayout.of(one).items.get(0);
        assertEquals(SettingsLayout.Item.SWITCH, item.type);
        assertEquals("Hide Media on team pages", item.title);
    }

    @Test
    public void aChoiceKnowsWhenItsSentencesOnlyRepeatTheNames() {
        String header = "hevalcontrols-registry:1\n", end = "\t0\t0\t0\t\t\t\tStart";
        String tennis = record("a.tennis", "Tennis", "Starts the app on Tennis.", "Sports", end.substring(1));
        assertTrue(SettingsLayout.of(RegistryCodec.decode(header + tennis
                + record("a.rugby", "Rugby", "Starts the app on Rugby.", "Sports", end.substring(1))).features).items.get(0).onlyRepeatsNames());
        assertFalse(SettingsLayout.of(RegistryCodec.decode(header
                + record("a.stats", "Stats", "Opens on the Stats tab when the match has it.", "Sports", end.substring(1))
                + record("a.table", "Table", "Opens on the Table tab when the match has it.", "Sports", end.substring(1))).features).items.get(0).onlyRepeatsNames());
        assertFalse(SettingsLayout.of(RegistryCodec.decode(header + tennis
                + record("a.rugby", "Rugby", "Rugby, when a match is on.", "Sports", end.substring(1))).features).items.get(0).onlyRepeatsNames());
    }

    @Test
    public void aChecklistSaysWhatIsHidden() {
        assertEquals("Nothing hidden", SettingsLayout.Item.hidden(new ArrayList<String>(), 3));
        assertEquals("Media, News", SettingsLayout.Item.hidden(java.util.Arrays.asList("Media", "News"), 3));
        assertEquals("All hidden", SettingsLayout.Item.hidden(java.util.Arrays.asList("Media", "News"), 2));
    }

    // ---- Codec ----

    @Test
    public void decodesGroupAndKeywordsFields() throws Exception {
        RegistryCodec.Result result = RegistryCodec.decode(fixture("registry-v1-groups.txt"));
        assertEquals(0, result.skipped);
        assertEquals("", result.features.get(0).group);
        assertEquals("appearance", result.features.get(1).group);
        assertEquals("navigation", result.features.get(2).group);
        assertEquals("oled black", result.features.get(2).keywords);
    }

    @Test
    public void unknownGroupFallsBackToInference() {
        RegistryCodec.Result result = RegistryCodec.decode("hevalcontrols-registry:1\n"
                + "a.b\tA\t\tScores and spoilers\t1\t0\t0\t\t\t\t\t\t\tfuture_group\n");
        assertEquals(1, result.features.size());
        assertEquals("", result.features.get(0).group);
        assertEquals(Groups.SPOILERS, Groups.of(result.features.get(0)).key);
    }

    @Test
    public void olderRegistriesStillDecodeUnchanged() throws Exception {
        for (String name : new String[] {"registry-v1.txt", "registry-v1-lists.txt", "registry-v1-icons.txt", "registry-v1-pages.txt"}) {
            RegistryCodec.Result result = RegistryCodec.decode(fixture(name));
            assertEquals(name, 0, result.skipped);
            for (Feature feature : result.features) {
                assertEquals("", feature.group);
                assertEquals("", feature.keywords);
            }
        }
    }

    // ---- Search while typing ----

    @Test
    public void synonymsWorkBeforeTheWordIsComplete() {
        SettingsLayout layout = SettingsLayout.of(RegistryCodec.decode("hevalcontrols-registry:1\n"
                + "a.alerts\tHide alerts for marked matches\t\tSpoilers\t1\t0\t0\t\n"
                + "a.links\tClean shared links\t\tPrivacy\t1\t0\t0\t\n").features);
        for (String typed : new String[] {"noti", "notif", "notification", "notifications"}) {
            List<SettingsSearch.Hit> hits = SettingsSearch.search(layout, typed);
            assertEquals(typed, 1, hits.size());
            assertEquals(typed, "a.alerts", hits.get(0).item.key());
        }
        assertTrue(SettingsSearch.search(layout, "not").isEmpty());
        assertTrue(SettingsSearch.search(layout, "better").isEmpty());
    }

    // ---- Groups ----

    @Test
    public void infersGroupsFromCategoryNames() {
        assertEquals(Groups.SPOILERS, Groups.infer("Spoiler-free", "x"));
        assertEquals(Groups.PROMOTIONS, Groups.infer("Betting and promotions", "x"));
        assertEquals(Groups.PROMOTIONS, Groups.infer("Pop-ups and banners", "x"));
        assertEquals(Groups.PERFORMANCE, Groups.infer("Performance", "x"));
        assertEquals(Groups.APPEARANCE, Groups.infer("Look and feel", "x"));
        assertEquals(Groups.APPEARANCE, Groups.infer("Display", "x"));
        assertEquals(Groups.NAVIGATION, Groups.infer("Bottom tabs", "x"));
        assertEquals(Groups.NAVIGATION, Groups.infer("Tabs & buttons", "x"));
        assertEquals(Groups.CALLS, Groups.infer("Call log & search", "x"));
        assertEquals(Groups.CONTENT, Groups.infer("Match page", "x"));
        assertEquals(Groups.CONTENT, Groups.infer("Leagues and countries", "x"));
        assertEquals(Groups.TYPING, Groups.infer("Clipboard", "x"));
        assertEquals(Groups.NOTIFICATIONS, Groups.infer("Notifications", "x"));
        assertEquals(Groups.PRIVACY, Groups.infer("Privacy", "x"));
        // The name decides only when the category says nothing.
        assertEquals(Groups.APPEARANCE, Groups.infer("General", "AMOLED black"));
        assertEquals(Groups.GENERAL, Groups.infer("Sign-in", "Skip sign-in"));
        // Whole words only: these used to match inside other words.
        assertEquals(Groups.GENERAL, Groups.infer("Player ratings", "x"));
        assertEquals(Groups.GENERAL, Groups.infer("Tabular figures", "x"));
        assertEquals(Groups.GENERAL, Groups.infer("Ticket Tracker", "x"));
        assertEquals(Groups.GENERAL, Groups.infer("Recall", "x"));
        assertEquals(Groups.GENERAL, Groups.infer("Barcode", "x"));
        assertEquals(Groups.TYPING, Groups.infer("GIFs", "x"));
        assertEquals(Groups.MESSAGES, Groups.infer("Messages", "x"));
        assertEquals(Groups.NOTIFICATIONS, Groups.infer("Live alerts", "x"));
    }

    // ---- Layout ----

    private static final String APP = "hevalcontrols-registry:1\n"
            + record("app.spoil", "Hide scores", "No scores.", "Scores and spoilers", "0\t0\t0\t")
            + record("app.fast", "Fast", "Quicker.", "Look and feel", "0\t0\t0\t\t\t\tAnimation speed")
            + record("app.off", "Off", "None.", "Look and feel", "0\t0\t0\t\t\t\tAnimation speed")
            + record("app.black", "Pure black", "Black.", "Look and feel", "1\t0\t1\t")
            + record("app.compact", "Compact lists", "Denser.", "Look and feel", "0\t0\t0\t")
            + record("app.links", "Open links in browser", "Browser.", "Look and feel", "0\t0\t0\t\t\t\t\t\t\tnavigation")
            + record("app.list", "Hidden leagues", "Pick.", "Leagues", "0\t0\t0\t\tlist")
            + record("app.promo", "Hide promos", "Promos.", "Pop-ups", "1\t0\t0\t\t\t\t\t\t\t\tads adverts")
            + record("app.widget", "Update widgets less often", "Battery.", "Performance", "0\t1\t0\t")
            + record("app.tabs", "Hide tab", "Tab.", "Bottom tabs", "0\t0\t0\t");

    @Test
    public void masterSwitchComesBeforeItsOptionsAndCyclesEnd() {
        List<Feature> features = java.util.Arrays.asList(
                feature("a.option", "a.master"), feature("a.other"), feature("a.master"),
                feature("c.one", "c.two"), feature("c.two", "c.one"));
        List<String> ids = new ArrayList<>();
        for (Feature feature : SettingsLayout.dependenciesFirst(features)) ids.add(feature.id);
        assertEquals(java.util.Arrays.asList("a.master", "a.option", "a.other", "c.two", "c.one"), ids);
    }

    private static Feature feature(String id, String... dependencies) {
        return new Feature(id, id, "", "Section", false, false, false, java.util.Arrays.asList(dependencies));
    }

    @Test
    public void groupsSectionsChoicesAndPatchTimeRows() {
        Registry.install(APP);
        SettingsLayout layout = SettingsLayout.of(Registry.get().features());
        List<String> order = new ArrayList<>();
        for (SettingsLayout.Page page : layout.pages) order.add(page.group.key);
        // Home order follows Groups.ALL, not registration order.
        assertEquals(java.util.Arrays.asList(Groups.SPOILERS, Groups.CONTENT, Groups.NAVIGATION, Groups.APPEARANCE,
                Groups.PROMOTIONS, Groups.PERFORMANCE), order);

        SettingsLayout.Page appearance = layout.page(Groups.APPEARANCE);
        assertEquals(2, appearance.sections.size());
        SettingsLayout.Section look = appearance.sections.get(0);
        assertEquals("Look and feel", look.title);
        assertEquals(2, look.items.size());
        SettingsLayout.Item choice = look.items.get(0);
        assertEquals(SettingsLayout.Item.CHOICE, choice.type);
        assertEquals("Animation speed", choice.title);
        assertEquals(2, choice.options.size());
        // Patch-time rows are last, in their own section, never mixed with switches.
        SettingsLayout.Section fixed = appearance.sections.get(1);
        assertEquals(SettingsLayout.FIXED_SECTION, fixed.title);
        assertEquals(SettingsLayout.Item.FIXED, fixed.items.get(0).type);
        // An explicit group wins over the category's inferred one.
        assertEquals(Groups.NAVIGATION, layout.item("app.links").group.key);
        assertEquals(SettingsLayout.Item.LIST, layout.item("app.list").type);
        assertEquals(choice, layout.item("app.off"));
        assertTrue(layout.item("app.widget").restartRequired());
        assertEquals(8, layout.runtimeItems);
        assertFalse(layout.isFlat());
    }

    @Test
    public void fewSettingsMakeOneFlatPage() {
        Registry.install("hevalcontrols-registry:1\n"
                + record("s.a", "Spoiler-free mode", "", "Spoiler-free", "0\t0\t0\t")
                + record("s.b", "Leagues", "", "Spoiler-free", "0\t0\t0\t\tlist")
                + record("s.c", "AMOLED", "", "Display", "1\t0\t1\t"));
        SettingsLayout layout = SettingsLayout.of(Registry.get().features());
        assertTrue(layout.isFlat());
        assertEquals(2, layout.runtimeItems);
    }

    @Test
    public void emptyRegistryHasNoPages() {
        SettingsLayout layout = SettingsLayout.of(new ArrayList<Feature>());
        assertTrue(layout.pages.isEmpty());
        assertTrue(layout.isFlat());
        assertNull(layout.item("x"));
    }

    // ---- Search ----

    private static List<String> titles(List<SettingsSearch.Hit> hits) {
        List<String> titles = new ArrayList<>();
        for (SettingsSearch.Hit hit : hits) titles.add(hit.item.title);
        return titles;
    }

    @Test
    public void searchMatchesTitlesDescriptionsOptionsAndKeywords() {
        Registry.install(APP);
        SettingsLayout layout = SettingsLayout.of(Registry.get().features());
        assertEquals("Hide scores", titles(SettingsSearch.search(layout, "hide sc")).get(0));
        // Choice options are searchable through their row.
        assertEquals("Animation speed", titles(SettingsSearch.search(layout, "fast")).get(0));
        // Feature keywords.
        assertTrue(titles(SettingsSearch.search(layout, "adverts")).contains("Hide promos"));
        // Built-in synonyms: "battery" finds performance rows.
        assertTrue(titles(SettingsSearch.search(layout, "battery")).contains("Update widgets less often"));
        // Accents and case are ignored; every word must match.
        assertEquals("Open links in browser", titles(SettingsSearch.search(layout, "BRÓWSER links")).get(0));
        assertTrue(SettingsSearch.search(layout, "browser zebra").isEmpty());
        assertTrue(SettingsSearch.search(layout, "   ").isEmpty());
        // Title matches rank above description matches.
        List<String> tab = titles(SettingsSearch.search(layout, "tab"));
        assertEquals("Hide tab", tab.get(0));
    }

    @Test
    public void searchWordsSplitHyphens() {
        List<String> words = SettingsSearch.words("Pop-ups and 24-hour");
        assertTrue(words.contains("pop-ups"));
        assertTrue(words.contains("pop"));
        assertTrue(words.contains("popups"));
        assertTrue(words.contains("24"));
    }

    // ---- File transfer ----

    @Test
    public void fileExportCarriesMetadataAndReadsBack() {
        Registry.install(APP);
        HevalSettings.initForTests(new FakeStore());
        String file = SettingsTransfer.exportFile(Registry.get(), "com.example", "1.2\t3", "v9", 0L);
        assertTrue(file.startsWith(SettingsTransfer.HEADER + SettingsTransfer.VERSION + "\n#\tapp\tcom.example\n"));
        assertTrue(file.contains("#\tapp_version\t1.2 3\n"));
        assertTrue(file.contains("#\tbundle\tv9\n"));
        assertTrue(file.contains("#\texported\t1970-01-01T00:00:00Z\n"));
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(file, Registry.get());
        assertTrue(parsed.valid);
        assertEquals(0, parsed.skipped);
        assertEquals("com.example", parsed.meta.get("app"));
        assertFalse(parsed.fromOtherApp("com.example"));
        assertTrue(parsed.fromOtherApp("com.other"));
        // Clipboard text has no metadata and is never "from another app".
        assertFalse(SettingsTransfer.parse(SettingsTransfer.export(Registry.get()), Registry.get()).fromOtherApp("x"));
    }

    @Test
    public void importReportsIgnoredEntriesAndRejectsBadInput() {
        Registry.install(APP);
        HevalSettings.initForTests(new FakeStore());
        String text = "\ufeff" + SettingsTransfer.HEADER + "1\r\n"
                + "f\tapp.spoil\t1\n"
                + "f\tgone.feature\t1\n"
                + "f\tapp.black\t0\n"
                + "f\tgone.feature\t0\n"
                + "garbage line\n"
                + "# a comment\n";
        SettingsTransfer.Parsed parsed = SettingsTransfer.parse(text, Registry.get());
        assertTrue(parsed.valid);
        assertEquals(Boolean.TRUE, parsed.switches.get("app.spoil"));
        assertEquals(4, parsed.skipped);
        assertEquals(java.util.Arrays.asList("gone.feature", "app.black"), parsed.ignored);
        // The garbage line is unreadable; the other three name settings this app doesn't have (or can't change).
        assertEquals(1, parsed.unreadable);
        // Only the settings the text names count, not the lists every import resets.
        assertEquals(1, parsed.named());

        assertEquals("newer format", SettingsTransfer.parse(SettingsTransfer.HEADER + "2\n", Registry.get()).reason);
        assertEquals("not Patch settings", SettingsTransfer.parse(SettingsTransfer.HEADER + "0\n", Registry.get()).reason);
        assertEquals("not Patch settings", SettingsTransfer.parse(SettingsTransfer.HEADER + "x\n", Registry.get()).reason);
        assertEquals("not Patch settings", SettingsTransfer.parse("hello", Registry.get()).reason);
        assertEquals("empty", SettingsTransfer.parse("  \n", Registry.get()).reason);
        StringBuilder huge = new StringBuilder(SettingsTransfer.HEADER + "1\n");
        while (huge.length() <= SettingsTransfer.MAX_CHARS) huge.append("f\tapp.spoil\t1\n");
        SettingsTransfer.Parsed big = SettingsTransfer.parse(huge.toString(), Registry.get());
        assertFalse(big.valid);
        assertEquals("too large", big.reason);
    }

    @Test
    public void failedImportLeavesSettingsUnchanged() {
        Registry.install(APP);
        FakeStore store = new FakeStore();
        HevalSettings.initForTests(store);
        assertTrue(HevalSettings.setEnabled("app.spoil", true));
        assertFalse(SettingsTransfer.apply(SettingsTransfer.parse("not settings", Registry.get())));
        assertTrue(HevalSettings.isChosen("app.spoil"));
        assertNotNull(Registry.get().feature("app.spoil"));
    }
}
