package dev.jason.gboardpatches.extension.writingtools;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
public final class GboardAiWritingToolsSettingsScopeTest {
    @After public void tearDown() throws Exception {
        while (GboardAiWritingToolsRuntime.currentSettingsControllerScopeDepth() > 0) { GboardAiWritingToolsRuntime.exitSettingsControllerScope(); }
        applicationContextField().set(null, null);
    }
    @Test public void nestedControllerScopeBypassesOnlyThreeTargetKeysWhileMasterIsOn() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        applicationContextField().set(null, new SharedPreferencesContext(preferences)); GboardAiWritingToolsRuntime.enterSettingsControllerScope();
        GboardAiWritingToolsRuntime.enterSettingsControllerScope(); assertEquals(2, GboardAiWritingToolsRuntime.currentSettingsControllerScopeDepth());
        assertTrue(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY));
        assertTrue(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_PREF_KEY));
        assertTrue(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(GboardAiWritingToolsOfficialPreferences.WRITING_TOOLS_CATEGORY_KEY));
        assertFalse(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(0x12345678)); GboardAiWritingToolsRuntime.exitSettingsControllerScope();
        assertEquals(1, GboardAiWritingToolsRuntime.currentSettingsControllerScopeDepth()); GboardAiWritingToolsRuntime.exitSettingsControllerScope();
        assertFalse(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY));
    }
    @Test public void disabledMasterNeverBypassesInsideControllerScope() throws Exception {
        InMemoryPrefs preferences = new InMemoryPrefs(); GboardAiWritingToolsSettings.ensureDefaults(preferences);
        GboardAiWritingToolsSettings.writeEnabled(preferences, false); applicationContextField().set(null, new SharedPreferencesContext(preferences));
        GboardAiWritingToolsRuntime.enterSettingsControllerScope();
        assertFalse(GboardAiWritingToolsRuntime.shouldBypassSettingsRemoval(GboardAiWritingToolsOfficialPreferences.PROOFREAD_PREF_KEY));
    }
    private static Field applicationContextField() throws Exception {
        Field field = GboardAiWritingToolsRuntime.class.getDeclaredField("applicationContext"); field.setAccessible(true); return field;
    }
    private static final class SharedPreferencesContext extends ContextWrapper {
        private final SharedPreferences preferences;
        private SharedPreferencesContext(SharedPreferences preferences) { super(null); this.preferences = preferences; }
        @Override public Context getApplicationContext() { return this; }
        @Override public SharedPreferences getSharedPreferences(String name, int mode) { return preferences; }
    }
}
