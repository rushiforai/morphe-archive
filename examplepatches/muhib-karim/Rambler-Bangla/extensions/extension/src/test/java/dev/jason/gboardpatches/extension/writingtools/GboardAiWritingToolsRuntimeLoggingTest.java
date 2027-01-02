package dev.jason.gboardpatches.extension.writingtools;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsAll;
import static dev.jason.gboardpatches.extension.GboardExtensionTestHarness.assertContainsNone;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.shadows.ShadowLog;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.Properties;
import java.util.concurrent.atomic.AtomicInteger;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardAiWritingToolsRuntimeLoggingTest {
    private static final String TAG = "GboardPatches";
    @Before @After public void resetRuntimeState() throws Exception {
        while (GboardAiWritingToolsRuntime.currentSettingsControllerScopeDepth() > 0) { GboardAiWritingToolsRuntime.exitSettingsControllerScope(); }
        staticField("applicationContext").set(null, null); GboardAiWritingToolsOfficialPreferences.clearForTest();
        for (Field field : GboardAiWritingToolsRuntime.class.getDeclaredFields()) {
            if (field.getType() == AtomicInteger.class) { field.setAccessible(true); ((AtomicInteger) field.get(null)).set(0); }
        }
        ShadowLog.clear();
    }
    @Test public void persistentFailureLoggingIsBoundedPerSite() throws Exception {
        staticField("applicationContext").set(null, new ThrowingSharedPreferencesContext()); GboardAiWritingToolsRuntime.enterSettingsControllerScope();
        for (int index = 0; index < 85; index++) {
            assertSame(Boolean.FALSE, GboardAiWritingToolsRuntime.applyOverriddenFlagValue(new Object(), Boolean.FALSE));
            assertFalse(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY));
            assertFalse(GboardAiWritingToolsRuntime.applySignalResult(new Object(), false));
        }
        assertEquals(80L, warningCount("failed to apply flag override")); assertEquals(80L, warningCount("failed to evaluate settings removal"));
        assertEquals(80L, warningCount("failed to evaluate signal"));
    }
    @Test public void serverModelPinningDoesNotReadApplicationPackage() throws Exception {
        Context base = RuntimeEnvironment.getApplication();
        SharedPreferences preferences = base.getSharedPreferences(GboardAiWritingToolsSettings.PREF_FILE, Context.MODE_PRIVATE);
        preferences.edit().clear().commit(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        Context context = new ContextWrapper(base) {
            @Override public Context getApplicationContext() { return this; }
            @Override public String getPackageName() { throw new AssertionError("Server model selection must not query package identity"); }
        };
        staticField("applicationContext").set(null, context); Properties expectedModels = new Properties();
        try(InputStream input = getClass().getResourceAsStream("/writingtools/pixel11-18.5-server-models.properties")) {
            assertNotNull(input); expectedModels.load(input);
        }
        for (String name : new String[]{
            "writing_helper_server_target", "gboard_imagen_api_host",
            "writing_helper_model_version", "writing_helper_voice_input_model_version", "writing_helper_text_stylization_model_version"
        }) {
            assertEquals(name, expectedModels.getProperty(name), GboardAiWritingToolsRuntime.applyOverriddenFlagValue(new ModelFlagReceiver(name), "stock-model"));
        }
    }
    @Test public void successfulFlagLogsDoNotConsumeTheFailureBudget() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences preferences = context.getSharedPreferences(GboardAiWritingToolsSettings.PREF_FILE, Context.MODE_PRIVATE);
        preferences.edit().clear().commit(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        staticField("applicationContext").set(null, context);
        for (int index = 0; index < 80; index++) {
            assertSame(Boolean.TRUE, GboardAiWritingToolsRuntime.applyOverriddenFlagValue(new FlagReceiver(), Boolean.FALSE));
        }
        ShadowLog.clear(); staticField("applicationContext").set(null, new ThrowingSharedPreferencesContext());
        assertSame(Boolean.FALSE, GboardAiWritingToolsRuntime.applyOverriddenFlagValue(new Object(), Boolean.FALSE));
        assertEquals(1L, warningCount("failed to apply flag override"));
    }
    @Test public void successfulSignalLogsDoNotConsumeTheFailureBudget() throws Exception {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences preferences = context.getSharedPreferences(GboardAiWritingToolsSettings.PREF_FILE, Context.MODE_PRIVATE);
        preferences.edit().clear().commit(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        staticField("applicationContext").set(null, context); Object forcedSignal = Class.forName("gvu").getField("a").get(null);
        for (int index = 0; index < 80; index++) { assertTrue(GboardAiWritingToolsRuntime.applySignalResult(forcedSignal, false)); }
        ShadowLog.clear(); staticField("applicationContext").set(null, new ThrowingSharedPreferencesContext());
        assertFalse(GboardAiWritingToolsRuntime.applySignalResult(new Object(), false)); assertEquals(1L, warningCount("failed to evaluate signal"));
    }
    @Test public void failureSitesUseTheBoundedLogger() throws Exception {
        String source = new String(Files.readAllBytes(Path.of("src/main/java/dev/jason/gboardpatches/extension/writingtools/" + "GboardAiWritingToolsRuntime.java")), StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertContainsAll(source, "logLimited(FLAG_FAILURE_LOG_COUNT,\n" + "                    \"failed to apply flag override\", throwable);");
        assertContainsAll(source, "logLimited(SETTINGS_REMOVAL_LOG_COUNT,\n" + "                    \"failed to evaluate settings removal\", throwable);");
        assertContainsAll(source, "logLimited(SIGNAL_FAILURE_LOG_COUNT,\n" + "                    \"failed to evaluate signal\", throwable);");
        assertContainsNone(source, "Log.w(TAG, LOG_PREFIX + \"failed to apply flag override\", throwable)");
        assertContainsNone(source, "Log.w(TAG, LOG_PREFIX + \"failed to evaluate settings removal\", throwable)");
        assertContainsNone(source, "safeLog(\"failed to evaluate signal\", throwable)");
    }
    private static long warningCount(String message) {
        String expected = "[gboard-writing-tools-18.0.3] " + message;
        return ShadowLog.getLogsForTag(TAG).stream().filter(item -> item.type == android.util.Log.WARN).filter(item -> expected.equals(item.msg)).count();
    }
    private static Field staticField(String name) throws Exception {
        Field field = GboardAiWritingToolsRuntime.class.getDeclaredField(name); field.setAccessible(true); return field;
    }
    private static final class FlagReceiver {
        @SuppressWarnings("unused") private final String a = GboardAiWritingToolsRuntime.FLAG_WRITING_TOOLS;
    }
    private static final class ModelFlagReceiver {
        @SuppressWarnings("unused") private final String a;
        private ModelFlagReceiver(String name) { a = name; }
    }
    private static final class ThrowingSharedPreferencesContext extends ContextWrapper {
        private ThrowingSharedPreferencesContext() { super(null); }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) { throw new IllegalStateException("settings unavailable"); }
    }
}
