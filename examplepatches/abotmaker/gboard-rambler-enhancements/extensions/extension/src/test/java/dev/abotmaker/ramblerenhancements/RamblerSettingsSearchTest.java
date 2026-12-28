package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.Shadows;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/** The settings search must find every text a user can read in the settings. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34)
public class RamblerSettingsSearchTest {
    private static final String[] PAGES = {
            "waveform", "custom_instructions", "writing_tools", "behavior", "productivity",
            "post_ai", "dictionary", "history", "backup"};

    /** Short messages, errors, screen reader labels, and texts shown on the keyboard itself. */
    private static final Pattern NOT_A_SETTING = Pattern.compile(
            "toast|(^|_)err(_|$)|_cd$|failed$|_err$|^enh|^common_|^cat_|^wt_runtime_|^start_"
                    + "|^section_|^hub_search_|^host_card|^backup_(empty|invalid|restored)"
                    + "|_error$|^uikit_|^pd_common_enabled$|^prod_enabled_checkbox$"
                    // Shown on the page itself once an AI service is set up.
                    + "|^pd_byok_footer_ready$"
                    // Not used by any screen.
                    + "|^wt_row_fix_|^pd_translate_enable_summary$|^pd_translate_default_(title|empty)$"
                    + "|^pd_byok_status_ready$|^pd_tpl_example_summary$");

    private final Context context = RuntimeEnvironment.getApplication();
    private boolean writingTools;
    private boolean rotation;
    private boolean pause;
    private boolean livePreview;

    @Before
    public void setUp() {
        writingTools = RamblerDynamicConfig.FEATURE_WRITING_TOOLS;
        rotation = RamblerDynamicConfig.FEATURE_ROTATION_GRACE;
        pause = RamblerDynamicConfig.FEATURE_PAUSE_RESUME;
        livePreview = RamblerDynamicConfig.FEATURE_LIVE_PREVIEW;
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(true);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = true;
        RamblerDynamicConfig.FEATURE_ROTATION_GRACE = true;
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = true;
        RamblerDynamicConfig.FEATURE_LIVE_PREVIEW = true;
    }

    @After
    public void tearDown() {
        RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerEnhancementsTest.setAllFeatureFlagsForUiTest(false);
        RamblerDynamicConfig.FEATURE_WRITING_TOOLS = writingTools;
        RamblerDynamicConfig.FEATURE_ROTATION_GRACE = rotation;
        RamblerDynamicConfig.FEATURE_PAUSE_RESUME = pause;
        RamblerDynamicConfig.FEATURE_LIVE_PREVIEW = livePreview;
    }

    private RamblerEnhancementsActivity open(Intent intent) {
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup().get();
    }

    private RamblerEnhancementsActivity openPage(String section) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class);
        if (section != null) {
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section);
        }
        return open(intent);
    }

    private static void collectTexts(View view, Set<String> out) {
        if (view instanceof TextView && !"waveform_live_preview".equals(view.getTag())) {
            for (String line : ((TextView) view).getText().toString().split("\n")) {
                if (!RamblerSettingsSearch.normalize(line).isEmpty()) {
                    out.add(line.trim());
                }
            }
        } else if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                collectTexts(((ViewGroup) view).getChildAt(i), out);
            }
        }
    }

    private static List<String> missing(RamblerEnhancementsActivity hub, Collection<String> texts) {
        List<String> missing = new ArrayList<>();
        for (String text : texts) {
            RamblerSettingsSearch.Result result = hub.searchForTesting(text);
            if (!result.exact || result.matches.isEmpty()) {
                missing.add(text);
            }
        }
        return missing;
    }

    private static RamblerSettingsSearch.Match first(RamblerEnhancementsActivity hub, String query) {
        List<RamblerSettingsSearch.Match> matches = hub.searchForTesting(query).matches;
        assertFalse("nothing found for " + query, matches.isEmpty());
        return matches.get(0);
    }

    private static RamblerSettingsSearch.Match byKey(
            RamblerEnhancementsActivity hub, String query, String key) {
        for (RamblerSettingsSearch.Match match : hub.searchForTesting(query).matches) {
            if (key.equals(match.entry.key)) {
                return match;
            }
        }
        StringBuilder found = new StringBuilder();
        for (RamblerSettingsSearch.Match match : hub.searchForTesting(query).matches) {
            found.append('\n').append(match.entry.key).append(": ").append(match.entry.title);
        }
        throw new AssertionError(key + " not found for " + query + ", only" + found);
    }

    @Test
    public void findsEveryTextOnEveryPage() {
        for (String language : new String[]{"en", "ru", "uk", "zh-Hant"}) {
            RamblerEnhancementsSettings.writeUiLanguage(context, language);
            RamblerEnhancementsActivity hub = openPage(null);
            for (String page : PAGES) {
                Set<String> texts = new LinkedHashSet<>();
                collectTexts(openPage(page).getContentContainerForTesting(), texts);
                assertTrue(page, texts.size() > 3);
                assertEquals(language + " " + page, Collections.emptyList(), missing(hub, texts));
            }
        }
    }

    @Test
    public void findsEveryTextInEveryPopup() throws Exception {
        RamblerEnhancementsActivity hub = openPage(null);
        List<String> missing = new ArrayList<>();
        for (Field field : R.string.class.getFields()) {
            if (!field.getName().startsWith("rambler_")) {
                continue;
            }
            String name = field.getName().substring("rambler_".length());
            String text = RamblerSettingsSearch.withoutPlaceholders(
                    RamblerText.get(context, field.getInt(null)));
            if (NOT_A_SETTING.matcher(name).find()
                    || RamblerSettingsSearch.normalize(text).isEmpty()) {
                continue;
            }
            if (!missing(hub, Collections.singletonList(text)).isEmpty()) {
                missing.add(name + " = " + text);
            }
        }
        assertEquals("", String.join("\n", missing));
    }

    @Test
    public void findsWhatTheUserSaved() {
        RamblerMuseStatsBridge.setBackendForTesting(new FakeWords(
                ("Aberdeen Bristol Cardiff Dundee Exeter Falkirk Glasgow Hereford Ipswich Jarrow "
                        + "Keswick Lincoln Morecambe Norwich Oxford Penzance Kubernetes").split(" ")));
        RamblerLearnedFixes.writeRecords(context, Collections.singletonList(
                new RamblerLearnedFixes.FixRecord("claud", "claude", 2, 0, 1L)));
        String longText = "Hello there, thank you for writing to us about the matter you raised last "
                + "week. We will answer soon, and the parcel goes to Birmingham.";
        RamblerTextPipeline.upsertSnippet(context, new RamblerTextPipeline.SnippetRule(
                "s1", "my reply", longText, true));
        RamblerCustomInstructionRules.upsertRule(context, new RamblerCustomInstructionRules.Rule(
                "r1", "Work chat", longText.replace("Birmingham", "Liverpool"),
                Collections.singletonList("com.example.chat"), true));
        RamblerPostDictationByok.upsertCustomPrompt(context, new RamblerPostDictationByok.CustomPrompt(
                "c1", "Tidy", longText.replace("Birmingham", "Newcastle"), "",
                Collections.<String>emptyList(), true));
        RamblerTextPipeline.recordHistory(
                context, "com.example.chat", "Meet me by the lighthouse at noon", 1L);

        RamblerEnhancementsActivity hub = openPage(null);
        assertEquals("Kubernetes", byKey(hub, "kubernetes", "stored_words").shown);
        assertEquals("claud → claude", byKey(hub, "claud", "learned_fixes").shown);
        RamblerSettingsSearch.Match snippet = first(hub, "birmingham");
        assertTrue(snippet.entry.title, snippet.entry.title.contains("my reply"));
        assertTrue(snippet.shown, snippet.shownIsFromInside && snippet.shown.contains("Birmingham"));
        assertEquals("Work chat", first(hub, "liverpool").entry.title);
        assertEquals("Tidy", first(hub, "newcastle").entry.title);

        // A past dictation opens the history with the same search already filled in.
        type(hub, "lighthouse noon");
        rowIn(hub, 0).performClick();
        Intent opened = Shadows.shadowOf(hub).getNextStartedActivity();
        assertEquals(RamblerEnhancementsActivity.SECTION_HISTORY_LIST,
                opened.getStringExtra(RamblerEnhancementsActivity.EXTRA_SECTION));
        RamblerEnhancementsActivity history = open(opened);
        assertEquals("lighthouse noon", ((EditText) history.getContentContainerForTesting()
                .findViewWithTag("history_search_input")).getText().toString());
        Set<String> shown = new LinkedHashSet<>();
        collectTexts(history.getContentContainerForTesting()
                .findViewWithTag("history_list_box"), shown);
        assertTrue(shown.toString(), shown.contains("Meet me by the lighthouse at noon"));
    }

    @Test
    public void neverFindsAnApiKey() {
        assertTrue(RamblerWritingToolsByokClient.writeConfig(
                context,
                new RamblerWritingToolsByokClient.Config(
                        true,
                        RamblerWritingToolsByokClient.PROVIDER_GEMINI,
                        "gskverysecretvalue",
                        RamblerWritingToolsByokClient.DEFAULT_GEMINI_BASE_URL,
                        "gemini-2.5-flash")));
        RamblerEnhancementsActivity hub = openPage(null);
        assertFalse(first(hub, "api key").entry.title.isEmpty());
        RamblerSettingsSearch.Result result = hub.searchForTesting("gskverysecretvalue");
        assertTrue(result.matches.isEmpty());
    }

    @Test
    public void forgivesSpellingAccentsAndSpaces() {
        RamblerEnhancementsActivity hub = openPage(null);
        assertNotNull(byKey(hub, "autolearn", "auto_learn"));
        assertNotNull(byKey(hub, "auto-learn", "auto_learn"));
        assertNotNull(byKey(hub, "auto learn", "auto_learn"));
        assertNotNull(byKey(hub, "SPACEBAR", "spacebar_mode"));

        RamblerSettingsSearch.Result typo = hub.searchForTesting("dictoinary");
        assertFalse(typo.exact);
        assertTrue(typo.matches.get(0).entry.sectionLabel + typo.matches.get(0).entry.title,
                (typo.matches.get(0).entry.sectionLabel + typo.matches.get(0).entry.title)
                        .toLowerCase().contains("dictionary"));
        assertEquals("dictation_haptics", first(hub, "turn off vibration").entry.key);
        assertEquals("dictation_haptics", first(hub, "turn off haptics").entry.key);
        assertEquals("sound_volume", first(hub, "how to change sound volume").entry.key);
        assertTrue(hub.searchForTesting("xqzvwk").matches.isEmpty());

        assertEquals("creme brulee", RamblerSettingsSearch.normalize("Crème-Brûlée!"));
        assertTrue(RamblerSettingsSearch.isTypo("vibartion", "vibration"));
        assertFalse(RamblerSettingsSearch.isTypo("sound", "words"));
    }

    @Test
    public void findsPartsOfWordsInAnyOrder() {
        RamblerEnhancementsActivity hub = openPage(null);
        for (String part : new String[]{"brat", "ibration", "bra", "ation vib"}) {
            assertEquals(part, "dictation_haptics", byKey(hub, part, "dictation_haptics").entry.key);
            assertTrue(part, hub.searchForTesting(part).exact);
        }
        assertEquals("sound_volume", first(hub, "volume sound").entry.key);
        assertEquals("sound_volume", first(hub, "lume oun").entry.key);
        assertNotNull(byKey(hub, "tionary", "use_dictionary"));
    }

    private static String marked(String text, String query, boolean allowTypos) {
        List<String> parts = new ArrayList<>();
        for (int[] part : RamblerSettingsSearch.matchedParts(text, query, allowTypos)) {
            parts.add(text.substring(part[0], part[1]));
        }
        return String.join("|", parts);
    }

    @Test
    public void marksTheSearchedWordsInTheResults() {
        assertEquals("brat", marked("Vibration", "BRAT", false));
        assertEquals("volume|Sound", marked("Sound volume", "volume sound", false));
        assertEquals("Auto-learn", marked("Auto-learn from my fixes", "autolearn", false));
        assertEquals("Wi-Fi", marked("Tries again if Wi-Fi drops", "wifi", false));
        assertEquals("Crème", marked("A Crème-brûlée", "creme", false));
        assertEquals("cafe\u0301", marked("my cafe\u0301.", "café", false));
        assertEquals("громк", marked("🔊 Громкость", "громк", false).toLowerCase());
        assertEquals("dictionary", marked("Use dictionary words", "dictoinary", true));
        assertEquals("", marked("Vibration", "sound", true));

        // "Includes:" itself is never marked, only the text that was found.
        RamblerEnhancementsActivity hub = openPage(null);
        for (String query : new String[]{"thock", "vibration", "work email"}) {
            type(hub, query);
            List<String> marks = new ArrayList<>();
            collectMarks(rowIn(hub, 0), marks);
            assertEquals(query, String.join(" ", marks).toLowerCase());
        }
    }

    private static void collectMarks(View view, List<String> out) {
        if (view instanceof TextView && ((TextView) view).getText() instanceof Spanned) {
            Spanned text = (Spanned) ((TextView) view).getText();
            for (BackgroundColorSpan span
                    : text.getSpans(0, text.length(), BackgroundColorSpan.class)) {
                out.add(text.subSequence(text.getSpanStart(span), text.getSpanEnd(span)).toString());
            }
        } else if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                collectMarks(((ViewGroup) view).getChildAt(i), out);
            }
        }
    }

    @Test
    public void betterMatchesComeFirst() {
        RamblerEnhancementsActivity hub = openPage(null);
        assertEquals("sound_volume", first(hub, "sound volume").entry.key);
        assertEquals("max_duration", first(hub, RamblerText.get(
                context, R.string.rambler_beh_duration_title)).entry.key);
        assertEquals("spacebar_gestures", first(hub, RamblerText.get(
                context, R.string.rambler_beh_spacebar_gestures_title)).entry.key);
    }

    @Test
    public void searchingLeavesTheMainPageAsItWas() {
        RamblerEnhancementsActivity hub = openPage(null);
        int children = hub.getContentContainerForTesting().getChildCount();
        View language = hub.findRegisteredRowForTesting(RamblerSettingsCatalog.KEY_UI_LANGUAGE);
        type(hub, "vibration");
        assertEquals(children, hub.getContentContainerForTesting().getChildCount());
        assertEquals(language,
                hub.findRegisteredRowForTesting(RamblerSettingsCatalog.KEY_UI_LANGUAGE));
        assertNull(hub.findRegisteredRowForTesting("dictation_haptics"));
    }

    @Test
    public void longListsStartShortAndCanBeOpened() {
        RamblerEnhancementsActivity hub = openPage(null);
        type(hub, "a");
        ViewGroup results = hub.getContentContainerForTesting().findViewWithTag("hub_search_results");
        View showAll = results.findViewWithTag("hub_search_show_all");
        assertNotNull(showAll);
        int before = groupIn(hub).getChildCount();
        showAll.performClick();
        assertTrue(groupIn(hub).getChildCount() > before);
        assertNull(results.findViewWithTag("hub_search_show_all"));
    }

    @Test
    public void everyResultLeadsToAVisibleRow() {
        RamblerEnhancementsActivity hub = openPage(null);
        List<String> lost = new ArrayList<>();
        Set<String> tried = new LinkedHashSet<>();
        for (String letter : new String[]{"a", "e", "i", "o"}) {
            for (RamblerSettingsSearch.Match match : hub.searchForTesting(letter).matches) {
                RamblerSettingsSearch.Entry entry = match.entry;
                if (entry.section == null || !tried.add(entry.section + entry.title)) {
                    continue;
                }
                Intent intent = hub.searchResultIntent(entry);
                RamblerEnhancementsActivity page = open(intent);
                Shadows.shadowOf(android.os.Looper.getMainLooper()).idle();
                if (!isOnScreen(page.getHighlightedRowForTesting())
                        && !RamblerSettingsSearch.KEY_HISTORY_TEXT.equals(entry.key)) {
                    lost.add(entry.section + ": " + entry.title);
                }
                page.finish();
            }
        }
        assertTrue("only " + tried.size(), tried.size() > 80);
        assertEquals("", String.join("\n", lost));
    }

    private static boolean isOnScreen(View view) {
        for (View v = view; v != null; v = v.getParent() instanceof View ? (View) v.getParent() : null) {
            if (v.getVisibility() != View.VISIBLE) {
                return false;
            }
        }
        return view != null;
    }

    private static final class FakeWords implements RamblerMuseStatsBridge.Backend {
        private final List<String> words;

        FakeWords(String... words) {
            this.words = Arrays.asList(words);
        }

        @Override
        public List<String> readWords(Context c) {
            return words;
        }

        @Override
        public boolean addWords(Context c, Collection<String> added) {
            return false;
        }

        @Override
        public boolean removeWord(Context c, String word) {
            return false;
        }

        @Override
        public boolean clearAllWords(Context c) {
            return false;
        }

        @Override
        public String readCustomInstruction(Context c) {
            return "";
        }

        @Override
        public boolean writeCustomInstruction(Context c, String text) {
            return false;
        }
    }

    private static void type(RamblerEnhancementsActivity hub, String query) {
        ((EditText) hub.getContentContainerForTesting().findViewWithTag("hub_search_input"))
                .setText(query);
    }

    private static ViewGroup groupIn(RamblerEnhancementsActivity hub) {
        ViewGroup results = hub.getContentContainerForTesting().findViewWithTag("hub_search_results");
        for (int i = 0; i < results.getChildCount(); i++) {
            if (RamblerUiKit.isCardGroup(results.getChildAt(i))) {
                return (ViewGroup) results.getChildAt(i);
            }
        }
        throw new AssertionError("no results");
    }

    private static View rowIn(RamblerEnhancementsActivity hub, int index) {
        return groupIn(hub).getChildAt(index);
    }
}
