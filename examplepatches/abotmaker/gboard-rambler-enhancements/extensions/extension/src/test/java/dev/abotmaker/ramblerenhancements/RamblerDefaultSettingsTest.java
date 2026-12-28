package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Looper;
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
import org.robolectric.shadows.ShadowAlertDialog;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 34, qualifiers = "en-rUS")
public class RamblerDefaultSettingsTest {
    /** Also saved by Gboard, so they are written back one by one. */
    private static final Set<String> GBOARD_SWITCHES = Set.of(
            RamblerEnhancementsSettings.PREF_KEY_USE_DICTIONARY_WORDS,
            RamblerEnhancementsSettings.PREF_KEY_APPEND_ONLY,
            RamblerEnhancementsSettings.PREF_KEY_CURSOR_EDITING_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_RESELECT_AFTER_EDIT,
            RamblerEnhancementsSettings.PREF_KEY_APP_CONTEXT_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_AUTO_PARALLEL_RETRY);
    private static final Set<String> KEPT = Set.of(
            RamblerEnhancementsSettings.PREF_KEY_HISTORY_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_STATS_ENABLED,
            RamblerEnhancementsSettings.PREF_KEY_UI_LANGUAGE,
            RamblerEnhancementsSettings.PREF_KEY_SEEDED_CONTACTS,
            RamblerEnhancementsSettings.PREF_KEY_LAST_NATIVE_BIASING_OVERRIDE,
            RamblerEnhancementsSettings.PREF_KEY_QUICK_ACTIONS_PLACEMENT_PENDING);

    private Context context;

    @Before
    public void setUp() {
        context = RuntimeEnvironment.getApplication();
        clear();
    }

    @After
    public void clear() {
        RamblerEnhancementsSettings.preferencesOrNull(context).edit().clear().commit();
        RamblerEnhancementsSettings.defaultPreferencesOrNull(context).edit().clear().commit();
        RamblerWaveformSettings.preferencesOrNull(context).edit().clear().commit();
    }

    @Test
    public void optionsGoBackToTheirDefaults() {
        changeOptions();

        assertTrue(RamblerDefaultSettings.restore(context));

        assertFalse(RamblerEnhancementsSettings.readLivePreviewEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readDictationSoundsEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readPauseResumeEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readUseDictionaryWords(context));
        assertFalse(RamblerEnhancementsSettings.readAppendOnly(context));
        assertTrue(RamblerEnhancementsSettings.readCursorEditingEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readReselectAfterEditEnabled(context));
        assertTrue(RamblerEnhancementsSettings.readAppContextEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readAutoParallelRetryEnabled(context));
        assertEquals(RamblerWaveformSettings.DEFAULT_GLOW_LOOK,
                RamblerWaveformSettings.snapshot(context).getGlowLook());
        assertTrue(RamblerWritingToolsPrompts.readHiddenBuiltInStyles(context).isEmpty());
    }

    @Test
    public void whatTheUserMadeStays() {
        RamblerWritingToolsPrompts.writePrompts(context, Collections.singletonList(
                new RamblerWritingToolsPrompts.SavedPrompt("p1", "Friendly", "Make this friendly", true)));
        RamblerTextPipeline.upsertSnippet(context,
                new RamblerTextPipeline.SnippetRule("s1", "my address", "12 Garden Street", true));
        RamblerCustomInstructionRules.upsertRule(context, new RamblerCustomInstructionRules.Rule(
                "r1", "Chat", "Casual", Arrays.asList("com.whatsapp"), true));
        SharedPreferences saved = RamblerEnhancementsSettings.preferencesOrNull(context);
        saved.edit()
                .putString(RamblerWritingToolsByokClient.PREF_KEY_BYOK_PROVIDER, "openai")
                .putBoolean(RamblerWritingToolsByokClient.PREF_KEY_BYOK_ENABLED, true)
                .putString(RamblerWritingToolsByokClient.PREF_KEY_BYOK_API_KEY_PREFIX + "x", "sample")
                .putString(RamblerTextPipeline.PREF_KEY_HISTORY_JSON, "[]")
                .putString(RamblerDictationStats.PREF_KEY_STATS_JSON, "{}")
                .putString(RamblerEnhancementsSettings.PREF_KEY_UI_LANGUAGE, "ru")
                .commit();
        java.util.Map<String, ?> before = new java.util.HashMap<>(saved.getAll());
        changeOptions();

        assertTrue(RamblerDefaultSettings.restore(context));

        for (java.util.Map.Entry<String, ?> entry : before.entrySet()) {
            assertEquals(entry.getKey(), entry.getValue(), saved.getAll().get(entry.getKey()));
        }
    }

    @Test
    public void aResetDoesNotStartSavingText() {
        RamblerEnhancementsSettings.writeHistoryEnabled(context, false);
        RamblerEnhancementsSettings.writeStatsEnabled(context, false);

        assertTrue(RamblerDefaultSettings.restore(context));

        assertFalse(RamblerEnhancementsSettings.readHistoryEnabled(context));
        assertFalse(RamblerEnhancementsSettings.readStatsEnabled(context));
    }

    /** A new setting must be added to the reset, or to the list of things that stay. */
    @Test
    public void everySettingIsEitherResetOrKept() throws Exception {
        Set<String> known = new HashSet<>(Arrays.asList(RamblerDefaultSettings.OPTION_KEYS));
        known.addAll(GBOARD_SWITCHES);
        for (String kept : KEPT) {
            assertTrue(kept, known.add(kept));
        }
        for (Field field : RamblerEnhancementsSettings.class.getDeclaredFields()) {
            if (field.getName().startsWith("PREF_KEY_")) {
                field.setAccessible(true);
                assertTrue(field.getName(), known.contains(field.get(null)));
            }
        }
    }

    @Test
    public void nothingChangesUntilItIsConfirmed() {
        RamblerEnhancementsSettings.writeLivePreviewEnabled(context, true);
        Intent intent = new Intent(context, RamblerEnhancementsActivity.class)
                .putExtra(RamblerEnhancementsActivity.EXTRA_SECTION,
                        RamblerEnhancementsActivity.SECTION_BACKUP);
        RamblerEnhancementsActivity activity = Robolectric
                .buildActivity(RamblerEnhancementsActivity.class, intent).setup().get();
        Shadows.shadowOf(Looper.getMainLooper()).idle();

        click(activity.findViewById(android.R.id.content), "Restore default settings");
        AlertDialog dialog = ShadowAlertDialog.getLatestAlertDialog();
        assertTrue(RamblerEnhancementsSettings.readLivePreviewEnabled(context));

        dialog.getButton(DialogInterface.BUTTON_POSITIVE).performClick();
        Shadows.shadowOf(Looper.getMainLooper()).idle();
        assertFalse(RamblerEnhancementsSettings.readLivePreviewEnabled(context));
    }

    private void changeOptions() {
        RamblerEnhancementsSettings.writeLivePreviewEnabled(context, true);
        RamblerEnhancementsSettings.writeDictationSoundsEnabled(context, true);
        RamblerEnhancementsSettings.writePauseResumeEnabled(context, false);
        RamblerEnhancementsSettings.writeUseDictionaryWords(context, false);
        RamblerEnhancementsSettings.writeAppendOnly(context, true);
        RamblerEnhancementsSettings.writeCursorEditingEnabled(context, false);
        RamblerEnhancementsSettings.writeReselectAfterEditEnabled(context, true);
        RamblerEnhancementsSettings.writeAppContextEnabled(context, false);
        RamblerEnhancementsSettings.writeAutoParallelRetryEnabled(context, true);
        RamblerWaveformSettings.writeTuning(context, "none", 5f, .1f, .1f);
        RamblerWritingToolsPrompts.writeHiddenBuiltInStyles(context, Set.of("rephrase"));
    }

    private static void click(View view, String text) {
        for (View v = find(view, text); v != null; v = (View) v.getParent()) {
            if (v.hasOnClickListeners()) {
                v.performClick();
                return;
            }
        }
        throw new AssertionError("No button for " + text);
    }

    private static View find(View view, String text) {
        if (view instanceof TextView && text.contentEquals(((TextView) view).getText())) {
            return view;
        }
        if (view instanceof ViewGroup group) {
            for (int i = 0; i < group.getChildCount(); i++) {
                View found = find(group.getChildAt(i), text);
                if (found != null) {
                    return found;
                }
            }
        }
        return null;
    }
}
