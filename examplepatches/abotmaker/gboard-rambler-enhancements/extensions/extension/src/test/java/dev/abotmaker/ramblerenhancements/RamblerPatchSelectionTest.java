package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.content.Context;
import android.content.Intent;
import android.text.Editable;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.BaseInputConnection;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.TextView;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.Robolectric;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** "Rambler Offline Dictation" on its own, and every other patch without it. */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerPatchSelectionTest {
    private final Context context = RuntimeEnvironment.getApplication();
    private final Map<Field, Boolean> saved = new HashMap<>();

    @Before
    public void setUp() throws Exception {
        for (Field field : RamblerDynamicConfig.class.getFields()) {
            if (field.getType() == boolean.class) {
                saved.put(field, field.getBoolean(null));
            }
        }
    }

    @After
    public void tearDown() throws Exception {
        for (Map.Entry<Field, Boolean> flag : saved.entrySet()) {
            flag.getKey().setBoolean(null, flag.getValue());
        }
        RamblerMuseStatsBridge.setBackendForTesting(null);
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
    }

    private void select(boolean offline, boolean others) throws Exception {
        for (Field field : saved.keySet()) {
            field.setBoolean(null, field.getName().startsWith("FEATURE_") && others);
        }
        RamblerDynamicConfig.FEATURE_LOCAL_TINYASR = offline;
        RamblerDynamicConfig.LOCAL_MIC_BUTTON_HOOKED = offline;
        RamblerDynamicConfig.MIC_ICON_HOOKED = offline;
    }

    private RamblerEnhancementsActivity open(String section) {
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class);
        if (section != null) {
            intent.putExtra(RamblerEnhancementsActivity.EXTRA_SECTION, section);
        }
        return Robolectric.buildActivity(RamblerEnhancementsActivity.class, intent).setup().get();
    }

    private String texts(String section) {
        StringBuilder out = new StringBuilder();
        collect(open(section).getContentContainerForTesting(), out);
        return out.toString();
    }

    private static void collect(View view, StringBuilder out) {
        if (view instanceof TextView) {
            out.append(((TextView) view).getText()).append('\n');
        } else if (view instanceof ViewGroup) {
            for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                collect(((ViewGroup) view).getChildAt(i), out);
            }
        }
    }

    private void assertEverySearchResultOpens() {
        RamblerEnhancementsActivity hub = open(null);
        Map<String, RamblerEnhancementsActivity> pages = new HashMap<>();
        for (RamblerSettingsCatalog.SettingSearchItem item
                : RamblerSettingsCatalog.allSearchableSettings(hub)) {
            RamblerEnhancementsActivity page = item.section == null
                    ? hub
                    : pages.computeIfAbsent(item.section, this::open);
            assertTrue(item.section + " " + item.key,
                    page.findRegisteredRowForTesting(item.key) != null
                            || page.findRegisteredRowForTesting(item.fallbackKey) != null);
        }
    }

    private String dictate(String words) {
        EditText box = new EditText(context);
        BaseInputConnection connection = new BaseInputConnection(box, true) {
            @Override
            public Editable getEditable() {
                return box.getEditableText();
            }
        };
        EditorInfo info = new EditorInfo();
        info.packageName = "com.example.chat";
        assertTrue(RamblerTextPipeline.commitFromLocalAsr(context, connection, info, words));
        return box.getText().toString();
    }

    @Test
    public void onlyOfflineShowsWhatItNeedsAndNothingElse() throws Exception {
        select(true, false);
        String hub = texts(null);
        assertTrue(hub, hub.contains("Online or offline"));
        assertTrue(hub, hub.contains("Start with the space bar or a toolbar button."));
        for (String other : new String[]{
                "Voice animation", "Live preview", "Writing style", "Names, words and fixes",
                "Voice commands and shortcuts", "Quick actions", "History", "AI"}) {
            assertFalse(other + " in\n" + hub, hub.contains("\n" + other + "\n"));
        }
        assertEverySearchResultOpens();

        // The space bar starts it, so its switch has to be there.
        RamblerEnhancementsActivity dictation = open(RamblerEnhancementsActivity.SECTION_BEHAVIOR);
        assertNotNull(dictation.findRegisteredRowForTesting("spacebar_long_press"));
        for (String key : new String[]{
                "pause_resume_dictation", "minimize_keyboard_button", "max_duration",
                "append_only", "app_context", "strip_trailing_period"}) {
            assertNull(key, dictation.findRegisteredRowForTesting(key));
        }

        for (String engine : new String[]{
                RamblerEnhancementsSettings.VOICE_ENGINE_RAMBLER,
                RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL}) {
            RamblerEnhancementsSettings.writeVoiceEngine(context, engine);
            String page = texts(RamblerEnhancementsActivity.SECTION_LOCAL_ASR);
            for (String missing : new String[]{
                    "tyle", "app rules", "Shortcuts", "Quick actions", "saved words"}) {
                assertFalse(engine + ": " + missing + " in\n" + page, page.contains(missing));
            }
        }
    }

    @Test
    public void onlyOfflineIgnoresWhatHasNoSettings() throws Exception {
        select(true, true);
        RamblerTextPipeline.upsertSnippet(context,
                new RamblerTextPipeline.SnippetRule("s1", "my reply", "See you soon", true));
        RamblerEnhancementsSettings.preferencesOrNull(context).edit()
                .putBoolean(RamblerEnhancementsSettings.PREF_KEY_DICTATION_HAPTICS_ENABLED, true)
                .commit();
        RamblerMuseStatsBridge.setBackendForTesting(new FakeWords("Kubernetes"));
        List<RamblerDictationHaptics.Cue> cues = new ArrayList<>();
        RamblerDictationHaptics.setObserverForTesting(cues::add);
        try {
            assertEquals("See you soon", dictate("my reply"));
            assertEquals(1, RamblerTextPipeline.readHistory(context).size());
            assertNotNull(RamblerTinyAsrRuntime.collectBiasingWords(context));
            RamblerDictationHaptics.playCue(context, RamblerDictationHaptics.Cue.START);
            assertEquals(1, cues.size());
            RamblerEnhancementsSettings.writePostActionChipsEnabled(context, true);
            assertTrue(RamblerPostDictationByok.quickActionsOn(context));

            select(true, false);
            assertFalse(RamblerPostDictationByok.quickActionsOn(context));
            assertTrue("a backup still has the choice",
                    RamblerEnhancementsSettings.readPostActionChipsEnabled(context));
            assertEquals("my reply", dictate("my reply"));
            assertEquals("not kept where nobody can see or clear it",
                    1, RamblerTextPipeline.readHistory(context).size());
            assertNull(RamblerTinyAsrRuntime.collectBiasingWords(context));
            RamblerDictationHaptics.playCue(context, RamblerDictationHaptics.Cue.START);
            assertEquals(1, cues.size());
        } finally {
            RamblerDictationHaptics.setObserverForTesting(null);
        }
    }

    @Test
    public void withoutOfflineNothingMentionsItAndGoogleDoesTheWork() throws Exception {
        select(true, true);
        for (String engine : new String[]{
                RamblerEnhancementsSettings.VOICE_ENGINE_LOCAL,
                RamblerEnhancementsSettings.VOICE_ENGINE_AUTO}) {
            // Chosen before, and still saved.
            RamblerEnhancementsSettings.writeVoiceEngine(context, engine);
            select(false, true);
            assertFalse(RamblerTinyAsrRuntime.shouldHandleNewDictation(context));
            for (String page : new String[]{
                    null, "live_preview", "custom_instructions", "behavior", "dictionary"}) {
                String shown = texts(page);
                for (String offline : new String[]{
                        "Online or offline", "Not used", "need Google Rambler", "Telegram",
                        "your phone does"}) {
                    assertFalse(page + ": " + offline, shown.contains(offline));
                }
            }
            for (RamblerSettingsSearch.Match match
                    : open(null).searchForTesting("telegram offline model").matches) {
                assertFalse(match.entry.key, match.entry.key.startsWith("local_asr"));
            }
        }
        assertEverySearchResultOpens();
        assertTrue(texts("live_preview").contains("It hides when you're offline."));
        select(true, true);
        assertTrue(texts("live_preview").contains("only when your phone does the dictation"));
        assertEquals("the choice is back with the patch",
                RamblerEnhancementsSettings.VOICE_ENGINE_AUTO,
                RamblerEnhancementsSettings.readVoiceEngine(context));
    }

    private static class FakeWords implements RamblerMuseStatsBridge.Backend {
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
}
