package dev.abotmaker.ramblerenhancements;

import static org.junit.Assert.*;

import android.app.Application;
import android.content.*;
import android.view.inputmethod.EditorInfo;

import org.json.JSONObject;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.*;
import org.robolectric.annotation.Config;

import java.lang.reflect.*;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 33)
public final class RamblerV404FeaturesTest {
    private Application app;

    @Before
    public void setUp() {
        app = RuntimeEnvironment.getApplication();
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        RamblerFlagRuntime.resetForTesting(); RamblerPerAppAutocorrectRuntime.resetForTesting();
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = true; RamblerDynamicConfig.FEATURE_PER_APP_AUTOCORRECT = true;
    }

    @After
    public void tearDown() {
        RamblerFlagRuntime.resetForTesting(); RamblerPerAppAutocorrectRuntime.resetForTesting();
        RamblerDynamicConfig.FEATURE_CURSOR_EDITING = false; RamblerDynamicConfig.FEATURE_PER_APP_AUTOCORRECT = false;
    }

    @Test
    public void smaliHookedClassesAndEntrypointsArePublic() throws Exception {
        for (Class<?> cls : new Class<?>[]{RamblerDynamicConfig.class, RamblerFlagRuntime.class, RamblerContactsRuntime.class,
                RamblerWaveformRuntime.class, RamblerPreferenceLauncher.class, RamblerCustomInstructionRules.class, RamblerTextPipeline.class,
                RamblerDictationStats.class, RamblerDictationSounds.class, RamblerToolbarAccessPoint.class, RamblerSpacebarTrigger.class,
                RamblerLearnedFixesTracker.class, RamblerEnhancementsActivity.class, RamblerVoiceOrbRuntime.class, RamblerRowSwipeRuntime.class,
                RamblerBluetoothAudioRuntime.class, RamblerPerAppAutocorrectRuntime.class, RamblerAtMentionStripRuntime.class})
            assertTrue("Smali-hooked class MUST be public: " + cls.getName(), Modifier.isPublic(cls.getModifiers()));
        Method sup = RamblerDictationSounds.class.getMethod("shouldSuppressStockVoiceSound"),
                ac = RamblerPerAppAutocorrectRuntime.class.getMethod("shouldDisableAutocorrect", EditorInfo.class);
        assertTrue(Modifier.isPublic(sup.getModifiers()) && Modifier.isStatic(sup.getModifiers()));
        assertTrue(Modifier.isPublic(ac.getModifiers()) && Modifier.isStatic(ac.getModifiers()));
    }

    @Test
    public void stripTrailingPeriodSupportsMultilingualFullStopsAndPreservesEdgeCases() {
        for (String[] p : new String[][]{
                {"আজকে অফিস আছে\u0964", "আজকে অফিস আছে"}, {"আজকে অফিস আছে\u0964 ", "আজকে অফিস আছে "},
                {"你好世界\u3002", "你好世界"}, {"你好世界\u3002 ", "你好世界 "},
                {"テスト\uFF0E", "テスト"}, {"ﾃｽﾄ\uFF61", "ﾃｽﾄ"}, {"سلام دنیا\u06D4", "سلام دنیا"}, {"hello world.", "hello world"},
                {".", "."}, {"\u0964", "\u0964"}, {"\u3002", "\u3002"}, {"\u06D4", "\u06D4"},
                {"শ্লোক\u0965\u0964", "শ্লোক\u0965\u0964"}, {"你好\u3002\u3002", "你好\u3002\u3002"},
                {"wait...", "wait..."}, {"今日は\u2026", "今日は\u2026"}, {"Dr.", "Dr."}, {"e.g.", "e.g."}
        }) assertEquals(p[1], RamblerTextPipeline.stripTrailingPeriod(p[0]));
    }

    @Test
    public void smartCursorAfterEditFlagAndBackupRoundTrip() throws Exception {
        RamblerFlagRuntime.seedApplicationContext(app);
        assertTrue(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertEquals(Boolean.TRUE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.POSITION_CURSOR_AFTER_LAST_DIFF_FLAG, Boolean.FALSE));
        RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, false);
        assertFalse(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        assertEquals(Boolean.FALSE, RamblerFlagRuntime.applyFlagByName(null, RamblerFlagRuntime.POSITION_CURSOR_AFTER_LAST_DIFF_FLAG, Boolean.TRUE));
        String json = RamblerBackupManager.exportJson(app);
        assertFalse(new JSONObject(json).getJSONObject("behavior").getBoolean("smartCursorAfterEdit"));
        RamblerEnhancementsSettings.writeSmartCursorAfterEditEnabled(app, true);
        assertTrue(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
        RamblerBackupManager.importJson(app, json);
        assertFalse(RamblerEnhancementsSettings.readSmartCursorAfterEditEnabled(app));
    }

    @Test
    public void perAppAutocorrectBlacklistWhitelistForceOffAndBackupWork() throws Exception {
        EditorInfo wa = ed("com.whatsapp"), tm = ed("com.termux"), gm = ed("com.google.android.gm");
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, wa) || RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        RamblerEnhancementsSettings.writePerAppAutocorrectEnabled(app, true);
        RamblerEnhancementsSettings.writePerAppAutocorrectMode(app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED);
        RamblerEnhancementsSettings.writePerAppAutocorrectPackages(app, "  COM.WHATSAPP , com.termux ; ../evil_pkg ; nodot ");
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, wa) && RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, tm));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        RamblerFlagRuntime.onActivePackageChanged(app, "com.whatsapp");
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, null));

        RamblerEnhancementsSettings.writePerAppAutocorrectMode(app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_ALLOW_ONLY);
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, wa));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        RamblerEnhancementsSettings.writePerAppAutocorrectMode(app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_FORCE_OFF);
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, wa) && RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        RamblerEnhancementsSettings.writePerAppAutocorrectMode(app, RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED);
        RamblerEnhancementsSettings.writePerAppAutocorrectIntentsEnabled(app, true);
        String json = RamblerBackupManager.exportJson(app);
        app.getSharedPreferences(RamblerEnhancementsSettings.PREF_FILE, Context.MODE_PRIVATE).edit().clear().commit();
        RamblerPerAppAutocorrectRuntime.resetForTesting();
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, wa));

        RamblerBackupManager.importJson(app, json);
        assertTrue(RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(app) && RamblerEnhancementsSettings.readPerAppAutocorrectIntentsEnabled(app));
        assertEquals(RamblerEnhancementsSettings.AUTOCORRECT_MODE_DISABLE_SELECTED, RamblerEnhancementsSettings.readPerAppAutocorrectMode(app));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, wa));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));
    }

    @Test
    public void automationIntentsFailClosedWhenDisabledAndWorkWhenOptedIn() {
        EditorInfo disc = ed("com.discord"), gm = ed("com.google.android.gm");
        Intent disAll = new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT).putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, false);
        assertFalse(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, disAll));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        RamblerEnhancementsSettings.writePerAppAutocorrectIntentsEnabled(app, true);
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, disAll));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT)
                .putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_MODE, "per_app").putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_DISABLE_PACKAGE, "com.discord")));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, disc));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));

        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT)
                .putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLE_PACKAGE, "com.discord")));
        assertFalse(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, disc));

        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT)
                .putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, true)));
        assertFalse(RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(app));

        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT)
                .putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, "false")));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));
        assertFalse(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT)
                .putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, "not-a-bool")));
        assertTrue(RamblerPerAppAutocorrectRuntime.shouldDisableAutocorrect(app, gm));
        assertTrue(RamblerPerAppAutocorrectRuntime.handleAutomationIntent(app, new Intent(RamblerPerAppAutocorrectRuntime.ACTION_SET_AUTOCORRECT)
                .putExtra(RamblerPerAppAutocorrectRuntime.EXTRA_ENABLED, "true")));
        assertFalse(RamblerEnhancementsSettings.readPerAppAutocorrectEnabled(app));
    }

    private static EditorInfo ed(String pkg) { EditorInfo i = new EditorInfo(); i.packageName = pkg; return i; }
}
