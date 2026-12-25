package app.hushmessenger.extension;

import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IllegalFormatException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;
import static org.junit.Assert.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = {28, 36})
public class SettingsTranslationTest {
    private static final Pattern PLACEHOLDER = Pattern.compile("%(\\d+\\$)?[-#+ 0,(]*\\d*(?:\\.\\d+)?([a-zA-Z%])");

    @Before public void reset() {
        Settings.initialize(RuntimeEnvironment.getApplication());
        Settings.preferences.edit().clear().commit();
        OpenSections.all();
    }

    private Map<String, String> shippedSpanish;

    @Before public void keepShippedSpanish() { shippedSpanish = SettingsTranslations.LOCALES.get("es"); }

    /** The display test swaps in its own Spanish table; put back the real one so the shipped check still sees it. */
    @After public void restoreShippedSpanish() {
        if (shippedSpanish == null) SettingsTranslations.LOCALES.remove("es");
        else SettingsTranslations.LOCALES.put("es", shippedSpanish);
    }

    /** Every id a locale table has to cover, with its English. */
    static Map<String, String> englishIds() {
        Map<String, String> ids = new LinkedHashMap<>(SettingsText.ENGLISH);
        for (String[] spec : SettingsActivity.CONTROLS) {
            ids.put(spec[0] + ".title", spec[1]);
            ids.put(spec[0] + ".description", spec[2]);
        }
        return ids;
    }

    /** Each argument the text formats, as argument number and conversion, so reordering with %2$s is allowed. */
    static List<String> placeholders(String text) {
        List<String> found = new ArrayList<>();
        Matcher m = PLACEHOLDER.matcher(text);
        for (int next = 1; m.find(); ) {
            String conversion = m.group(2);
            if (conversion.equals("%") || conversion.equals("n")) continue;
            int argument = m.group(1) != null ? Integer.parseInt(m.group(1).substring(0, m.group(1).length() - 1)) : next++;
            found.add(argument + conversion);
        }
        Collections.sort(found);
        return found;
    }

    /** Arguments shaped like the English text's placeholders, so a translation can be formatted the way get() does. */
    static Object[] sampleArguments(String english) {
        List<String> found = placeholders(english);
        int count = 0;
        for (String p : found) count = Math.max(count, Integer.parseInt(p.substring(0, p.length() - 1)));
        Object[] arguments = new Object[count];
        for (String p : found) {
            char conversion = p.charAt(p.length() - 1);
            arguments[Integer.parseInt(p.substring(0, p.length() - 1)) - 1] = "doxX".indexOf(conversion) >= 0 ? (Object) 7 : "x";
        }
        return arguments;
    }

    /** What's wrong with a locale table: ids it lacks or doesn't know, empty text, changed placeholders, and text that won't format. */
    static List<String> problems(Map<String, String> table) {
        Map<String, String> english = englishIds();
        List<String> problems = new ArrayList<>();
        for (String id : english.keySet()) if (!table.containsKey(id)) problems.add("missing " + id);
        for (Map.Entry<String, String> entry : table.entrySet()) {
            // A language with a third plural form (2 to 4 in Polish) gives it as the _many id's _few twin.
            String id = SettingsText.pluralSource(entry.getKey());
            String source = english.get(id);
            if (source == null) problems.add("unknown " + entry.getKey());
            else if (entry.getValue().trim().isEmpty()) problems.add("empty " + entry.getKey());
            // Control rows are shown as is; only text ids go through get(), which runs String.format on them.
            else if (!SettingsText.ENGLISH.containsKey(id)) continue;
            else if (!placeholders(source).equals(placeholders(entry.getValue()))) problems.add("placeholders differ in " + entry.getKey());
            else {
                // A stray % that isn't %% passes the placeholder list but crashes the screen.
                try {
                    String.format(Locale.ROOT, entry.getValue(), sampleArguments(source));
                } catch (IllegalFormatException e) {
                    problems.add("won't format " + entry.getKey());
                }
            }
        }
        Collections.sort(problems);
        return problems;
    }

    private static String[][] marked(Map<String, String> english) {
        List<String[]> pairs = new ArrayList<>();
        for (Map.Entry<String, String> entry : english.entrySet()) pairs.add(new String[] {entry.getKey(), "ES " + entry.getValue()});
        return pairs.toArray(new String[0][]);
    }

    /** Search's hint, the first words on the main page. */
    private static String searchHint(View root) {
        return ((EditText) root.findViewWithTag("find_control")).getHint().toString();
    }

    private static boolean showsText(View view, String text) {
        if (view instanceof TextView && text.equals(((TextView) view).getText().toString()) && view.isShown()) return true;
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) if (showsText(group.getChildAt(i), text)) return true;
        }
        return false;
    }

    /** #27: "Messenger's icon" read as the Messenger title inside the app, where a long-press does nothing. */
    @Test public void settingsDirectionsNameTheHomeScreenIcon() {
        int directed = 0;
        for (Map.Entry<String, String> entry : englishIds().entrySet()) {
            if (!entry.getValue().contains("Patch controls")) continue;
            directed++;
            assertTrue(entry.getKey(), entry.getValue().contains("Messenger's home screen icon"));
        }
        assertEquals(16, directed);
        for (String key : List.of("access_help_menu", "hide_drawer_icon_help", "hide_menu_row_help", "menu_row_needs_shortcut"))
            assertTrue(key, englishIds().get(key).contains("home screen icon"));
    }

    @Test public void everyShippedLocaleCoversEveryIdAndKeepsItsPlaceholders() {
        for (Map.Entry<String, Map<String, String>> locale : SettingsTranslations.LOCALES.entrySet())
            assertEquals(locale.getKey(), List.of(), problems(locale.getValue()));
    }

    /** English is what a translation that won't format falls back to, so a stray % there takes the screen down. */
    @Test public void theEnglishTextFormats() {
        assertEquals(List.of(), problems(englishIds()));
    }

    @Test public void theCheckFindsAMissingIdAnUnknownIdEmptyTextAndAChangedPlaceholder() {
        Map<String, String> table = new HashMap<>();
        for (String[] pair : marked(englishIds())) table.put(pair[0], pair[1]);
        assertEquals(List.of(), problems(table));
        // Reordering arguments by number is fine.
        table.put("results_many", "%2$d controls installed, %1$d shown");
        assertEquals(List.of(), problems(table));
        table.remove("controls");
        table.put("results_one", "%d control installed");
        table.put("update_available", "Version %d is available");
        table.put("people.title", " ");
        table.put("no_such_text", "x");
        table.put("saved", "PX 100%.");
        // A control row is shown as is, never formatted, so a percent sign is fine there.
        table.put("people.description", "Hides 100% of suggestions.");
        table.put("saved_one", "%d saved choice, 100%% kept.");
        assertEquals(List.of("empty people.title", "missing controls", "placeholders differ in results_one",
            "placeholders differ in update_available", "unknown no_such_text", "won't format saved"), problems(table));
    }

    @Test public void aShippedSpanishTableIsCheckedEvenAfterTheDisplayTestSwapsItsOwnIn() {
        Map<String, String> reallyShipped = shippedSpanish;
        String[][] missingOne = marked(englishIds());
        SettingsTranslations.add("es", java.util.Arrays.stream(missingOne).filter(p -> !p[0].equals("controls")).toArray(String[][]::new));
        // Run the display test with its own before and after around it, as JUnit would.
        keepShippedSpanish();
        aLocaleTableTranslatesTheScreenAndKeepsPreferenceKeysAndEnglishSearch();
        restoreShippedSpanish();
        assertEquals(List.of("missing controls"), problems(SettingsTranslations.LOCALES.get("es")));
        shippedSpanish = reallyShipped;
    }

    @Test public void aTranslationThatWontFormatFallsBackToEnglishInsteadOfCrashing() {
        Map<String, String> english = englishIds();
        english.put("results_many", "%d of %d installed controls, 100%");
        SettingsTranslations.add("es", marked(english));
        SettingsText text = new SettingsText(Locale.forLanguageTag("es"));
        assertEquals("3 of 20 installed controls", text.get("results_many", 3, 20));
        assertEquals("ES 5m", text.format("minutes_short", 5L));
        assertEquals("ES Used ES 5m ago", text.get("active_ago", text.format("minutes_short", 5L)));
        assertEquals("Used 5m ago", new SettingsText(Locale.US).get("active_ago", new SettingsText(Locale.US).format("minutes_short", 5L)));
    }

    @Test public void everyTextIdIsFormattedSoADoubledPercentShowsOnce() {
        Map<String, String> english = englishIds();
        english.put("light_help", "Use a light background in settings, 100%% of the time.");
        english.put("check_updates_help", "Checks GitHub 100% of the time.");
        String[][] table = marked(english);
        SettingsTranslations.add("es", table);
        assertEquals(List.of("placeholders differ in check_updates_help"), problems(SettingsTranslations.LOCALES.get("es")));
        RuntimeEnvironment.setQualifiers("es-rES-w400dp-h800dp-mdpi");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(showsText(root, "ES Use a light background in settings, 100% of the time."));
            // A line that won't format shows in English instead.
            assertTrue(showsText(root, new SettingsText(Locale.US).get("check_updates_help")));
        }
    }

    @Test public void aLocaleTableTranslatesTheScreenAndKeepsPreferenceKeysAndEnglishSearch() {
        SettingsTranslations.add("es", marked(englishIds()));
        assertEquals(List.of(), problems(SettingsTranslations.LOCALES.get("es")));
        // A regional locale uses its language's table. Descriptions under the names, so the translated one shows.
        RuntimeEnvironment.setQualifiers("es-rMX-w400dp-h800dp-mdpi");
        RuntimeEnvironment.getApplication().getSharedPreferences(SettingsActivity.SECTIONS_STORE, 0).edit()
            .putBoolean(SettingsActivity.DESCRIPTIONS, true).commit();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertEquals("ES Search settings", searchHint(root));
            assertTrue(showsText(root, "ES Hide People You May Know"));
            assertTrue(showsText(root, "ES Hides suggested people in chats, search and stories, and on the People and Notifications tabs. Good if you only want people you know."));
            assertFalse(showsText(root, "Hide People You May Know"));
            root.findViewWithTag("people").performClick();
            assertEquals(Map.of("people", true), Settings.preferences.getAll());
            EditText search = root.findViewWithTag("find_control");
            for (String query : new String[] {"People You", "ES Hide People"}) {
                search.setText(query);
                assertTrue(query, root.findViewWithTag("people").isShown());
                assertFalse(query, root.findViewWithTag("stories").isShown());
            }
        }
        assertEquals("ES 3 of 20 installed controls", new SettingsText(Locale.forLanguageTag("es-MX")).get("results_many", 3, 20));
        // "zxx" is the tag for no linguistic content, so no table will ever be added for it.
        assertEquals("3 of 20 installed controls", new SettingsText(Locale.forLanguageTag("zxx")).get("results_many", 3, 20));
    }

    /** A table is read from its class only when its language's text is asked for, once, and Traditional Chinese's two tags share one. */
    @Test public void aTableLoadsOnlyWhenItsLanguageIsRead() {
        int[] reads = {0};
        SettingsTranslations.later("zz", () -> {
            reads[0]++;
            return new String[][] {{"controls", "Zz"}};
        });
        try {
            assertEquals("Controls", new SettingsText(Locale.US).get("controls"));
            SettingsText zz = new SettingsText(Locale.forLanguageTag("zz"));
            assertEquals("Picking the language reads nothing yet", 0, reads[0]);
            assertEquals("Zz", zz.get("controls"));
            assertEquals("Zz", new SettingsText(Locale.forLanguageTag("zz-ZZ")).get("controls"));
            assertEquals(1, reads[0]);
            assertTrue(((SettingsTranslations.Later) SettingsTranslations.LOCALES.get("zz")).isLoaded());
        } finally {
            SettingsTranslations.LOCALES.remove("zz");
        }
        assertSame(SettingsTranslations.LOCALES.get("zh-TW"), SettingsTranslations.LOCALES.get("zh-Hant"));
        IllegalStateException refused = assertThrows(IllegalStateException.class, () -> {
            SettingsTranslations.later("zy", () -> new String[][] {{"controls", "A"}, {"controls", "B"}});
            SettingsTranslations.LOCALES.get("zy").get("controls");
        });
        SettingsTranslations.LOCALES.remove("zy");
        assertEquals("zy translates controls twice", refused.getMessage());
    }

    @Test public void aTableThatGivesAnIdTwiceIsRefused() {
        IllegalStateException refused = assertThrows(IllegalStateException.class,
            () -> SettingsTranslations.add("zxx", new String[][] {{"controls", "A"}, {"apply", "B"}, {"controls", "C"}}));
        assertEquals("zxx translates controls twice", refused.getMessage());
        assertFalse(SettingsTranslations.LOCALES.containsKey("zxx"));
    }

    @Test public void traditionalChineseReachesEveryTraditionalTagAndSimplifiedStaysEnglish() {
        String traditional = "功能控制";
        for (String tag : new String[] {"zh-TW", "zh-Hant-TW", "zh-Hant", "zh-Hant-HK", "zh-Hant-MO", "zh-HK", "zh-MO", "zh-TW-u-nu-latn"})
            assertEquals(tag, traditional, new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
        for (String tag : new String[] {"zh", "zh-CN", "zh-SG", "zh-Hans", "zh-Hans-CN", "zh-Hans-TW", "zh-Hans-HK", "ja-TW", "en-TW"})
            assertEquals(tag, "Controls", new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
    }

    /** #281: a language picked under Appearance wins over Messenger's, stays out of backups, and Same as Messenger undoes it. */
    @Test public void aPickedSettingsLanguageWinsOverMessengersAndStaysOutOfBackups() {
        String spanishControls = SettingsTranslations.LOCALES.get("es").get("controls");
        String spanishSearch = SettingsTranslations.LOCALES.get("es").get("search_settings");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertTrue(((android.widget.RadioButton) root.findViewWithTag(SettingsLanguageRow.FOLLOW)).isChecked());
            // Every shipped table is offered, named in its own language.
            for (String tag : new String[] {"bg", "es", "it", "pl", "ru", "th", "tr", "vi", "zh-TW"}) {
                assertTrue(tag, SettingsTranslations.LOCALES.containsKey(tag));
                assertNotNull(tag, root.findViewWithTag(SettingsText.PICKED_LANGUAGE + "_" + tag));
            }
            assertEquals("Español", ((TextView) root.findViewWithTag(SettingsText.PICKED_LANGUAGE + "_es")).getText().toString());
            root.findViewWithTag(SettingsText.PICKED_LANGUAGE + "_es").performClick();
            // The pick reopens the settings, already in Spanish.
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals(spanishSearch, searchHint(screen.get().getWindow().getDecorView()));
        }
        assertEquals("es", Settings.preferences.getString(SettingsText.PICKED_LANGUAGE, null));
        assertEquals(spanishControls, new SettingsText(RuntimeEnvironment.getApplication()).get("controls"));
        assertFalse(ChoiceCodec.encode(Settings.preferences, Settings.installed).contains(SettingsText.PICKED_LANGUAGE));
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertEquals(spanishSearch, searchHint(root));
            assertTrue(((android.widget.RadioButton) root.findViewWithTag(SettingsText.PICKED_LANGUAGE + "_es")).isChecked());
            root.findViewWithTag(SettingsLanguageRow.FOLLOW).performClick();
            org.robolectric.Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
            assertEquals("Search settings", searchHint(screen.get().getWindow().getDecorView()));
        }
        assertNull(Settings.preferences.getString(SettingsText.PICKED_LANGUAGE, null));
        assertEquals("Controls", new SettingsText(RuntimeEnvironment.getApplication()).get("controls"));
        // A tag that's no longer offered follows Messenger again.
        Settings.preferences.edit().putString(SettingsText.PICKED_LANGUAGE, "xx").commit();
        assertEquals("Controls", new SettingsText(RuntimeEnvironment.getApplication()).get("controls"));
    }

    @Test public void vietnameseReachesEveryVietnameseTag() {
        for (String tag : new String[] {"vi", "vi-VN", "vi-US", "vi-VN-u-nu-latn"})
            assertEquals(tag, "Điều khiển tính năng", new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
        assertEquals("Controls", new SettingsText(Locale.forLanguageTag("en-VN")).get("controls"));
    }

    @Test public void thaiReachesEveryThaiTag() {
        for (String tag : new String[] {"th", "th-TH", "th-TH-u-nu-thai", "th-US"})
            assertEquals(tag, "การควบคุม", new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
        assertEquals("Controls", new SettingsText(Locale.forLanguageTag("en-TH")).get("controls"));
    }

    @Test public void turkishReachesEveryTurkishTag() {
        for (String tag : new String[] {"tr", "tr-TR", "tr-CY", "tr-DE"})
            assertEquals(tag, "Kontroller", new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
        assertEquals("Controls", new SettingsText(Locale.forLanguageTag("en-TR")).get("controls"));
    }

    @Test public void bulgarianReachesEveryBulgarianTag() {
        for (String tag : new String[] {"bg", "bg-BG", "bg-Cyrl-BG", "bg-US"})
            assertEquals(tag, "Функции", new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
        assertEquals("Controls", new SettingsText(Locale.forLanguageTag("en-BG")).get("controls"));
    }

    @Test public void italianReachesEveryItalianTag() {
        for (String tag : new String[] {"it", "it-IT", "it-CH", "it-SM", "it-US"})
            assertEquals(tag, "Controlli", new SettingsText(Locale.forLanguageTag(tag)).get("controls"));
        assertEquals("Controls", new SettingsText(Locale.forLanguageTag("en-IT")).get("controls"));
    }

    @Test public void polishReachesEveryPolishTag() {
        for (String tag : new String[] {"pl", "pl-PL", "pl-US", "pl-PL-u-nu-latn"})
            assertEquals(tag, "Połączenia", new SettingsText(Locale.forLanguageTag(tag)).get("calls"));
        assertEquals("Calls", new SettingsText(Locale.forLanguageTag("en-PL")).get("calls"));
    }

    /** Polish counts 2 to 4 (and 22 to 24, never 12 to 14) in a third form; Russian and Bulgarian tables word around it. */
    @Test public void aTableWithAFewFormUsesItForTheNumbersThatTakeIt() {
        SettingsText polish = new SettingsText(Locale.forLanguageTag("pl"));
        Map<String, String> table = SettingsTranslations.LOCALES.get("pl");
        String one = table.get("enabled_one"), few = table.get("enabled_few"), many = table.get("enabled_many");
        assertEquals(String.format(Locale.ROOT, one, 1), polish.count("enabled", 1));
        for (int n : new int[] {2, 3, 4, 22, 34, 102}) assertEquals(n + "", String.format(Locale.ROOT, few, n), polish.count("enabled", n));
        for (int n : new int[] {0, 5, 11, 12, 14, 21, 25, 111}) assertEquals(n + "", String.format(Locale.ROOT, many, n), polish.count("enabled", n));
        assertEquals("enabled_few", polish.plural("enabled", 3));
        // A table without a _few row keeps its _many one.
        SettingsText russian = new SettingsText(Locale.forLanguageTag("ru"));
        assertEquals(String.format(Locale.ROOT, SettingsTranslations.LOCALES.get("ru").get("enabled_many"), 3), russian.count("enabled", 3));
        assertEquals("3 controls enabled", new SettingsText(Locale.US).count("enabled", 3));
    }

    @Test public void russianReachesEveryRussianTag() {
        for (String tag : new String[] {"ru", "ru-RU", "ru-UA", "ru-Cyrl-RU", "ru-US"})
            assertEquals(tag, "Звонки", new SettingsText(Locale.forLanguageTag(tag)).get("calls"));
        assertEquals("Calls", new SettingsText(Locale.forLanguageTag("en-RU")).get("calls"));
    }

    @Test public void traditionalChineseSearchFindsChineseLabelsAndEnglishAndKeepsPreferenceKeys() {
        RuntimeEnvironment.setQualifiers("zh-rTW-w400dp-h800dp-mdpi");
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            assertEquals("搜尋設定", searchHint(root));
            assertTrue(showsText(root, "隱藏你可能認識的人"));
            root.findViewWithTag("people").performClick();
            assertEquals(Map.of("people", true), Settings.preferences.getAll());
            EditText search = root.findViewWithTag("find_control");
            for (String query : new String[] {"你可能認識", "People You"}) {
                search.setText(query);
                assertTrue(query, root.findViewWithTag("people").isShown());
                assertFalse(query, root.findViewWithTag("stories").isShown());
            }
        }
    }

    @Test public void setupScopesUseEnglishFallbackForEsUs() {
        SettingsTranslations.LOCALES.remove("es");
        assertSetupScopes(false);
    }

    @Test public void setupScopesReuseSyntheticRegionalTranslations() {
        SettingsTranslations.add("es", marked(englishIds()));
        assertSetupScopes(true);
    }

    private void assertSetupScopes(boolean translated) {
        RuntimeEnvironment.setQualifiers("es-rUS-w400dp-h800dp-mdpi");
        Map<String, ?> before = Settings.preferences.getAll();
        try (var screen = Robolectric.buildActivity(SettingsActivity.class).setup()) {
            View root = screen.get().getWindow().getDecorView();
            root.findViewWithTag("copy_setup").performClick();
            String report = screen.get().getSystemService(android.content.ClipboardManager.class)
                .getPrimaryClip().getItemAt(0).getText().toString();
            String prefix = translated ? "ES " : "";
            assertTrue(report.contains(prefix + "Activity notes only show that a control ran. They don't prove it had a visible effect or protected your privacy.\n"));
            for (String[] control : SettingsActivity.CONTROLS)
                assertTrue(control[0], report.contains(", scope=" + prefix + control[2] + "\n"));
            assertEquals(before, Settings.preferences.getAll());
            assertNull(org.robolectric.Shadows.shadowOf(screen.get()).getNextStartedActivity());
        }
    }
}
