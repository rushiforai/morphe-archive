package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.View;
import android.view.ViewGroup;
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

import java.io.File;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** The "New" labels after an update. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerNewSettingsTest {
    private Application context;
    private SharedPreferences prefs;
    private boolean savedFeature;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        prefs = RamblerEnhancementsSettings.preferencesOrNull(context);
        prefs.edit().clear().commit();
        savedFeature = RamblerDynamicConfig.FEATURE_LOCAL_TINYASR;
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = true;
    }

    @After
    public void tearDown() {
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = savedFeature;
        File[] files = RamblerTinyAsrModels.modelsDir(context).listFiles();
        for (File f : files == null ? new File[0] : files) {
            f.delete();
        }
        prefs.edit().clear().commit();
    }

    private void install(String pack) throws Exception {
        RamblerTinyAsrModels.modelsDir(context).mkdirs();
        setSize(RamblerTinyAsrModels.vadFile(context), 200_000);
        setSize(RamblerTinyAsrModels.packFile(
                context, RamblerTinyAsrModels.findPackById(pack)), 2_000_000);
    }

    private static void setSize(File file, long size) throws Exception {
        try (RandomAccessFile f = new RandomAccessFile(file, "rw")) {
            f.setLength(size);
        }
    }

    private Set<String> marked() {
        Set<String> keys = new TreeSet<String>();
        for (RamblerNewSettings.Item item : RamblerNewSettings.items()) {
            if (RamblerNewSettings.isNew(context, item.key)) {
                keys.add(item.key);
            }
        }
        return keys;
    }

    private void updateFrom(String version) {
        prefs.edit().putString(RamblerNewSettings.PREF_KEY_VERSION, version).commit();
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.4", false);
    }

    private RamblerEnhancementsActivity open(String section) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class);
        if (section != null) {
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section);
        }
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup().get();
    }

    /** The titles that have a "New" next to them. */
    private static List<String> labelled(RamblerEnhancementsActivity page) {
        List<String> titles = new ArrayList<String>();
        collect(page.getContentContainerForTesting(), titles);
        return titles;
    }

    private static void collect(View view, List<String> titles) {
        if (!(view instanceof ViewGroup)) {
            return;
        }
        ViewGroup group = (ViewGroup) view;
        for (int i = 0; i < group.getChildCount(); i++) {
            if (RamblerUiKit.NEW_LABEL_TAG.equals(group.getChildAt(i).getTag())) {
                assertEquals("New", ((TextView) group.getChildAt(i)).getText().toString());
                titles.add(((TextView) group.getChildAt(i - 1)).getText().toString());
            }
            collect(group.getChildAt(i), titles);
        }
    }

    private static void tapRow(RamblerEnhancementsActivity page, String title) {
        ArrayList<View> found = new ArrayList<View>();
        page.getContentContainerForTesting().findViewsWithText(
                found, title, View.FIND_VIEWS_WITH_TEXT);
        View view = found.get(0);
        while (!view.isClickable()) {
            view = (View) view.getParent();
        }
        view.performClick();
    }

    @Test
    public void versionsAreInOrder() {
        String[] order = {"4.2.0-dev.3", "4.2.0", "4.3.0-dev.1", "4.3.0-dev.9", "4.3.0-dev.10",
                "4.3.0", "4.3.1-dev.1", "4.10.0", "5.0.0"};
        for (int i = 1; i < order.length; i++) {
            assertTrue(order[i], RamblerNewSettings.parse(order[i])
                    > RamblerNewSettings.parse(order[i - 1]));
        }
        assertEquals(RamblerNewSettings.parse("4.3.0"), RamblerNewSettings.parse("v4.3.0"));
        for (String odd : new String[] {null, "", "unspecified", "4.3", "4.3.0-beta"}) {
            assertEquals(-1, RamblerNewSettings.parse(odd));
        }
    }

    @Test
    public void everyNewSettingExistsAndHasAVersion() {
        for (RamblerNewSettings.Item item : RamblerNewSettings.items()) {
            assertTrue(item.key, RamblerNewSettings.parse(item.since) > 0);
            RamblerSettingsCatalog.SettingSearchItem found = null;
            for (RamblerSettingsCatalog.SettingSearchItem row
                    : RamblerSettingsCatalog.allSearchableSettings(context)) {
                if (row.key.equals(item.key)) {
                    found = row;
                }
            }
            assertNotNull(item.key, found);
            assertEquals(item.key, item.section, found.section);
        }
    }

    @Test
    public void anUpdateMarksWhatWasAddedSinceThen() {
        updateFrom("4.3.0-dev.3");
        assertEquals(Set.of("local_asr_language", "local_asr_suggest",
                "local_asr_paragraphs", "local_asr_mic_swipe", "swap_toolbar_mic_menu"), marked());

        prefs.edit().clear().commit();
        updateFrom("4.2.0");
        assertEquals(Set.of("ui_accent_color", "local_asr_engine", "local_asr_language",
                "local_asr_suggest", "local_asr_paragraphs", "local_asr_mic_swipe",
                "swap_toolbar_mic_menu"), marked());
    }

    @Test
    public void aFirstInstallMarksNothingAndNeitherDoesOpeningAgain() {
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.4", true);
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.4", false);
        RamblerNewSettings.onSettingsOpened(context, "4.3.0", false);
        assertEquals(Set.of(), marked());
    }

    @Test
    public void versionsThatDidNotKeepTheirNumberAreRecognised() {
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.4", false);
        assertEquals(7, marked().size());

        prefs.edit().clear().commit();
        RamblerEnhancementsSettings.writeVoiceEngine(
                context, RamblerEnhancementsSettings.VOICE_ENGINE_AUTO);
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.4", false);
        assertEquals(Set.of("local_asr_language", "local_asr_suggest",
                "local_asr_paragraphs", "local_asr_mic_swipe", "swap_toolbar_mic_menu"), marked());
    }

    @Test
    public void unopenedLabelsSurviveTheNextUpdateAndOpenedOnesNeverReturn() {
        updateFrom("4.3.0-dev.3");
        RamblerNewSettings.markOpened(context, "local_asr_suggest");
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.6", false);
        assertEquals(Set.of("local_asr_language", "local_asr_paragraphs",
                "local_asr_mic_swipe", "swap_toolbar_mic_menu"), marked());

        // Back to an older version and forward again.
        RamblerNewSettings.markOpened(context, "local_asr_language");
        RamblerNewSettings.markOpened(context, "local_asr_paragraphs");
        RamblerNewSettings.markOpened(context, "local_asr_mic_swipe");
        RamblerNewSettings.markOpened(context, "swap_toolbar_mic_menu");
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.3", false);
        RamblerNewSettings.onSettingsOpened(context, "4.3.0-dev.6", false);
        assertEquals(Set.of(), marked());
    }

    @Test
    public void theLabelLeadsToTheSettingAndGoesOnceItWasSeen() throws Exception {
        install("en-es-it-pt");
        install("hi-mr-ur");
        assertTrue(RamblerTinyAsrModels.pickLanguages(context, List.of("en", "hi")));
        updateFrom("4.3.0-dev.3");
        assertEquals(List.of("Dictation", "Online or offline"), labelled(open(null)));
        // The search reads every page, which is not the same as opening it.
        open(null).searchForTesting("language");
        assertEquals(List.of("Dictation", "Online or offline"), labelled(open(null)));

        // It can be far down the page, so the row leads right to it.
        tapRow(open(null), "Online or offline");
        Intent opened = Shadows.shadowOf(context).getNextStartedActivity();
        assertEquals("local_asr_language",
                opened.getStringExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY));

        RamblerEnhancementsActivity page = open(RamblerEnhancementsActivity.SECTION_LOCAL_ASR);
        List<String> all = List.of("Languages you speak", "Suggest the right language",
                "Paragraphs in long dictations");
        assertEquals(all, labelled(page));
        assertEquals(List.of("Dictation"), labelled(open(null)));
        tapRow(open(null), "Online or offline");
        assertNull(Shadows.shadowOf(context).getNextStartedActivity()
                .getStringExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY));
        assertEquals(List.of(),
                labelled(open(RamblerEnhancementsActivity.SECTION_LOCAL_ASR)));
    }

    /** Without a downloaded language the page has nothing new to show yet. */
    @Test
    public void aSettingThatIsNotThereYetIsMarkedOnceItIs() throws Exception {
        updateFrom("4.3.0-dev.3");
        assertEquals(List.of("Dictation"), labelled(open(null)));
        assertEquals(List.of(), labelled(open(RamblerEnhancementsActivity.SECTION_LOCAL_ASR)));

        install("en-es-it-pt");
        assertEquals(List.of("Dictation", "Online or offline"), labelled(open(null)));
        assertEquals(List.of("Languages you speak", "Paragraphs in long dictations"),
                labelled(open(RamblerEnhancementsActivity.SECTION_LOCAL_ASR)));
        assertTrue(RamblerNewSettings.isNew(context, "local_asr_suggest"));
    }

    @Test
    public void aSettingOnTheMainPageIsMarkedUntilItIsTapped() {
        updateFrom("4.2.0");
        RamblerEnhancementsActivity hub = open(null);
        assertEquals(List.of("Dictation", "Online or offline", "Accent color"), labelled(hub));
        assertEquals(List.of("Dictation", "Online or offline", "Accent color"),
                labelled(open(null)));
        hub.findRegisteredRowForTesting(RamblerSettingsCatalog.KEY_UI_ACCENT_COLOR).performClick();
        assertEquals(List.of("Dictation", "Online or offline"), labelled(open(null)));
        // That whole page is new, so it opens at the top.
        tapRow(open(null), "Online or offline");
        assertNull(Shadows.shadowOf(context).getNextStartedActivity()
                .getStringExtra(RamblerEnhancementsActivity.EXTRA_HIGHLIGHT_KEY));
        open(RamblerEnhancementsActivity.SECTION_LOCAL_ASR);
        assertEquals(List.of("Dictation"), labelled(open(null)));
    }

    @Test
    public void theLabelIsNotPartOfTheSearch() throws Exception {
        install("en-es-it-pt");
        updateFrom("4.3.0-dev.3");
        RamblerEnhancementsActivity hub = open(null);
        RamblerSettingsSearch.Entry row = null;
        for (RamblerSettingsSearch.Entry entry : RamblerSettingsSearch.readPage(
                hub.getContentContainerForTesting(), null, "", RamblerUiKit.IconType.BEHAVIOR,
                Collections.<View, String>emptyMap())) {
            if ("Online or offline".equals(entry.title)) {
                row = entry;
            }
        }
        assertNotNull(row);
        assertEquals("Choose Google, your phone, or automatic", row.summary);
    }

    @Test
    public void damagedNotesShowNoLabels() {
        prefs.edit().putString(RamblerNewSettings.PREF_KEY_NOT_OPENED, "x").commit();
        assertFalse(RamblerNewSettings.isNew(context, "local_asr_language"));
        assertFalse(RamblerNewSettings.isNew(context, null));
        assertNotNull(open(null));
    }
}
