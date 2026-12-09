package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import android.app.Application;
import android.content.Context;
import android.content.Intent;
import android.view.inputmethod.EditorInfo;

import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * Unit tests for Rambler Bangla v40.4.0 features & upstream fixes:
 * 1) Public visibility guard for all Smali-hooked classes (fixes RamblerDictationSounds IllegalAccessError),
 * 2) Multilingual trailing period stripping (Bengali, CJK, Urdu, ASCII),
 * 3) Smart Cursor After Edit (jetson_position_cursor_after_last_diff),
 * 4) Per-App Autocorrect Disable & opt-in Tasker/MacroDroid automation intents.
 */
@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public final class RamblerV404FeaturesTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit();
        RamblerFlagRuntime.resetForTesting();
        RamblerPerAppAutocorrectRuntime.resetForTesting();
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true;
        RamblerDynamicConfig.FEATURE_PER_APP_AUTOCORRECT = true;
    }

    @After
    public void tearDown() {
        RamblerFlagRuntime.resetForTesting();
        RamblerPerAppAutocorrectRuntime.resetForTesting();
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false;
        RamblerDynamicConfig.FEATURE_PER_APP_AUTOCORRECT = false;
    }

    @Test
    public void smaliHookedClassesAndEntrypointsArePublic() throws Exception {
        Class<?>[] hookedClasses = {
                RamblerDynamicConfig.class,
                RamblerFlagRuntime.class,
                RamblerContactsRuntime.class,
                RamblerWaveformRuntime.class,
                RamblerPreferenceLauncher.class,
                RamblerCustomInstructionRules.class,
                RamblerTextPipeline.class,
                RamblerDictationStats.class,
                RamblerDictationSounds.class,
                RamblerToolbarAccessPoint.class,
                RamblerSpacebarTrigger.class,
                RamblerLearnedFixesTracker.class,
                RamblerEnhancementsActivity.class,
                RamblerVoiceOrbRuntime.class,
                RamblerRowSwipeRuntime.class,
                RamblerBluetoothAudioRuntime.class,
                RamblerPerAppAutocorrectRuntime.class,
                RamblerAtMentionStripRuntime.class
        };
        for (Class<?> cls : hookedClasses) {
            assertTrue(
                    "Smali-hooked class MUST be public to avoid ART IllegalAccessError: " + cls.getName(),
                    Modifier.isPublic(cls.getModifiers()));
        }

        Method suppressMethod =
                RamblerDictationSounds.class.getMethod("shouldSuppressStockVoiceSound");
        assertTrue(Modifier.isPublic(suppressMethod.getModifiers()));
        assertTrue(Modifier.isStatic(suppressMethod.getModifiers()));

        Method acMethod = RamblerPerAppAutocorrectRuntime.class.getMethod(
                "shouldDisableAutocorrect", EditorInfo.class);
        assertTrue(Modifier.isPublic(acMethod.getModifiers()));
        assertTrue(Modifier.isStatic(acMethod.getModifiers()));
    }

    @Test
    public void stripTrailingPeriodSupportsMultilingualFullStopsAndPreservesEdgeCases() {
        // Bengali & Devanagari danda (।), CJK (。, ．, ｡), Urdu (۔), ASCII (.)
        assertEquals("আজকে অফিস আছে", RamblerTextPipeline.stripTrailingPeriod("আজকে অফিস আছে\u0964"));
        assertEquals("আজকে অফিস আছে ", RamblerTextPipeline.stripTrailingPeriod("আজকে অফিস আছে\u0964 "));
        assertEquals("你好世界", RamblerTextPipeline.stripTrailingPeriod("你好世界\u3002"));
        assertEquals("你好世界 ", RamblerTextPipeline.stripTrailingPeriod("你好世界\u3002 "));
        assertEquals("テスト", RamblerTextPipeline.stripTrailingPeriod("テスト\uFF0E"));
        assertEquals("ﾃｽﾄ", RamblerTextPipeline.stripTrailingPeriod("ﾃｽﾄ\uFF61"));
        assertEquals("سلام دنیا", RamblerTextPipeline.stripTrailingPeriod("سلام دنیا\u06D4"));
        assertEquals("hello world", RamblerTextPipeline.stripTrailingPeriod("hello world."));

        // Preserve standalone marks, repeated marks, double-dari, ellipses, and ASCII abbreviations.
        assertEquals(".", RamblerTextPipeline.stripTrailingPeriod("."));
        assertEquals("\u0964", RamblerTextPipeline.stripTrailingPeriod("\u0964"));
        assertEquals("\u3002", RamblerTextPipeline.stripTrailingPeriod("\u3002"));
        assertEquals("\u06D4", RamblerTextPipeline.stripTrailingPeriod("\u06D4"));
        assertEquals("শ্লোক\u0965\u0964", RamblerTextPipeline.stripTrailingPeriod("শ্লোক\u0965\u0964"));
        assertEquals("你好\u3002\u3002", RamblerTextPipeline.stripTrailingPeriod("你好\u3002\u3002"));
        assertEquals("wait...", RamblerTextPipeline.stripTrailingPeriod("wait..."));
        assertEquals("今日は\u2026", RamblerTextPipeline.stripTrailingPeriod("今日は\u2026"));
        assertEquals("Dr.", RamblerTextPipeline.stripTrailingPeriod("Dr."));
        assertEquals("e.g.", RamblerTextPipeline.stripTrailingPeriod("e.g."));
    }

    @Test
    public void smartCursorAfterEditFlagAndBackupRoundTrip() throws Exception {
        RamblerFlagRuntime.seedApplicationContext(app);
        assertTrue(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertEquals(
                Boolean.TRUE,
                RamblerFlagRuntime.applyFlagByName(
                        null, RamblerFlagRuntime.POSITION_CURSOR_AFTER_LAST_DIFF_FLAG, Boolean.FALSE));

        RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, false);
        assertFalse(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertEquals(
                Boolean.FALSE,
                RamblerFlagRuntime.applyFlagByName(
                        null, RamblerFlagRuntime.POSITION_CURSOR_AFTER_LAST_DIFF_FLAG, Boolean.TRUE));

        String json = RamblerBackupManager.exportJson(app);
        JSONObject behavior = new JSONObject(json).getJSONObject("behavior");
        assertFalse(behavior.getBoolean("smartCursorAfterEdit"));

        RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, true);
        assertTrue(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));

        RamblerBackupManager.importJson(app, json);
        assertFalse(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
    }

    @Test
    public void perAppAutocorrectBlacklistWhitelistForceOffAndBackupWork() throws Exception {
        EditorInfo whatsapp = editorFor("com.whatsapp");
        EditorInfo termux = editorFor("com.termux");
        EditorInfo gmail = editorFor("com.google.android.gm");

        // Default OFF: never disables autocorrect anywhere.
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, whatsapp));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        // Enable Blacklist mode for WhatsApp & Termux (with dirty whitespace/case/invalid input).
        RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(app, true);
        RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED);
        RamblerEnhancementsSettings.writePerAppAutocorrectPackages(
                app, "  COM.WHATSAPP , com.termux ; ../evil_pkg ; nodot ");

        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, whatsapp));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, termux));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        // Null EditorInfo falls back to activePackageName tracked by RamblerFlagRuntime.
        RamblerFlagRuntime.onActivePackageChanged(app, "com.whatsapp");
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, null));

        // Whitelist (allow_only) mode: allows ONLY selected apps, disables everywhere else.
        RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_ALLOW_ONLY);
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, whatsapp));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        // Force OFF mode: disables autocorrect globally regardless of package list.
        RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_FORCE_OFF);
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, whatsapp));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        // Backup & restore round-trip preserves all 4 per-app autocorrect settings.
        RamblerEnhancementsSettings.writePerAppAutocorrectMode(
                app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED);
        RamblerEnhancementsSettings.writePerAppAutocorrectIntentsEnabled(app, true);
        String json = RamblerBackupManager.exportJson(app);

        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE)
                .edit()
                .clear()
                .commit();
        RamblerPerAppAutocorrectRuntime.resetForTesting();
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, whatsapp));

        RamblerBackupManager.importJson(app, json);
        assertTrue(RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(app));
        assertEquals(
                RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED,
                RamblerEnhancementsSettings.readPerAppAutocorrectMode(app));
        assertTrue(RamblerEnhancementsSettings.readPerAppAutocorrectIntentsEnabled(app));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, whatsapp));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));
    }

    @Test
    public void automationIntentsFailClosedWhenDisabledAndWorkWhenOptedIn() {
        EditorInfo discord = editorFor("com.discord");
        EditorInfo gmail = editorFor("com.google.android.gm");

        // Fail-closed: automation intent toggle is OFF by default -> broadcast ignored.
        Intent disableAll = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        disableAll.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, false);
        assertFalse(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, disableAll));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        // Opt in -> Tasker intent toggles autocorrect OFF globally, adds Discord, switches to per_app.
        RamblerEnhancementsSettings.writePerAppAutocorrectIntentsEnabled(app, true);
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, disableAll));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        Intent perAppAdd = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        perAppAdd.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_MODE, "per_app");
        perAppAdd.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_DISABLE_PACKAGE, "com.discord");
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, perAppAdd));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, discord));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        Intent removeDiscord = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        removeDiscord.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLE_PACKAGE, "com.discord");
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, removeDiscord));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, discord));

        Intent restoreStock = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        restoreStock.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, true);
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, restoreStock));
        assertFalse(RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(app));

        // String extras from adb/Tasker ("false" / "true") parse strictly; invalid extras are ignored.
        Intent strFalse = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        strFalse.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, "false");
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, strFalse));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        Intent bogus = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        bogus.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, "not-a-bool");
        assertFalse(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, bogus));
        // Must NOT have inverted state to ON.
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gmail));

        Intent strTrue = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT);
        strTrue.putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, "true");
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, strTrue));
        assertFalse(RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(app));
    }

    private static EditorInfo editorFor(String pkg) {
        EditorInfo info = new EditorInfo();
        info.packageName = pkg;
        return info;
    }
}
