package dev.jason.gboardpatches.extension.clipboardcontentlimit;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardClipboardContentLimitSettingsTest {
    private Context context;
    private SharedPreferences preferences;
    @Before public void setUp() {
        context = RuntimeEnvironment.getApplication(); preferences = GboardClipboardContentLimitSettings.preferences(context);
        preferences.edit().clear().commit();
    }
    @Test public void defaultsToOfficialLimitAndPersistsPositiveValues() {
        assertEquals(20_000, GboardClipboardContentLimitSettings.readMaxCharacters(preferences));
        GboardClipboardContentLimitSettings.ensureDefault(preferences);
        assertEquals(20_000, preferences.getInt(GboardClipboardContentLimitSettings.PREF_KEY_MAX_CHARACTERS, -1));
        assertTrue(GboardClipboardContentLimitSettings.writeMaxCharacters(context, 30_000));
        assertEquals(30_000, GboardClipboardContentLimitSettings.readMaxCharacters(preferences));
        assertFalse(GboardClipboardContentLimitSettings.writeMaxCharacters(context, 0));
    }
    @Test public void runtimeChangesOnlyTheExactLongFlag() {
        preferences.edit().putInt(GboardClipboardContentLimitSettings.PREF_KEY_MAX_CHARACTERS, 40_000).commit();
        assertEquals(Long.valueOf(40_000L), GboardClipboardContentLimitRuntime.applyOverriddenFlagValue("text_clip_item_char_limit", Long.valueOf(20_000L), preferences));
        assertEquals(Long.valueOf(20_000L), GboardClipboardContentLimitRuntime.applyOverriddenFlagValue("another_flag", Long.valueOf(20_000L), preferences));
        assertEquals(Integer.valueOf(20_000), GboardClipboardContentLimitRuntime.applyOverriddenFlagValue("text_clip_item_char_limit", Integer.valueOf(20_000), preferences));
    }
    @Test public void invalidStoredValuesFallBackToOfficialLimit() {
        preferences.edit().putInt(GboardClipboardContentLimitSettings.PREF_KEY_MAX_CHARACTERS, -1).commit();
        assertEquals(20_000, GboardClipboardContentLimitSettings.readMaxCharacters(preferences));
        preferences.edit().putString(GboardClipboardContentLimitSettings.PREF_KEY_MAX_CHARACTERS, "not-a-number").commit();
        assertEquals(20_000, GboardClipboardContentLimitSettings.readMaxCharacters(preferences));
    }
    @Test public void unlimitedModeRemovesCharacterCapAndWritingCustomRestoresBoundedLimit() {
        assertFalse(GboardClipboardContentLimitSettings.readUnlimited(preferences));
        assertTrue(GboardClipboardContentLimitSettings.writeUnlimited(context, true));
        assertTrue(GboardClipboardContentLimitSettings.readUnlimited(preferences));
        assertEquals(Long.valueOf(Integer.MAX_VALUE), GboardClipboardContentLimitRuntime.applyOverriddenFlagValue("text_clip_item_char_limit", Long.valueOf(20_000L), preferences));
        // Writing a bounded custom limit turns unlimited mode back off cleanly.
        assertTrue(GboardClipboardContentLimitSettings.writeMaxCharacters(context, 100_000));
        assertFalse(GboardClipboardContentLimitSettings.readUnlimited(preferences));
        assertEquals(Long.valueOf(100_000L), GboardClipboardContentLimitRuntime.applyOverriddenFlagValue("text_clip_item_char_limit", Long.valueOf(20_000L), preferences));
    }
    @Test public void settingsRowDisplaysUnlimitedWhenEnabledAndNumericValueWhenBounded() {
        GboardClipboardContentLimitSettingsRow rowBuilder = new GboardClipboardContentLimitSettingsRow();
        dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.FeatureHost host = new dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.FeatureHost() {
            @Override public Context getContext() { return context; }
            @Override public void submit(dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.Intent intent) { }
        };
        java.util.List<dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.Row> bounded = new java.util.ArrayList<>();
        rowBuilder.appendRow(bounded, host); assertEquals(1, bounded.size());
        assertEquals("20000", ((dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.SelectorRow) bounded.get(0)).getCurrentValue());
        GboardClipboardContentLimitSettings.writeUnlimited(context, true);
        java.util.List<dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.Row> unlimited = new java.util.ArrayList<>();
        rowBuilder.appendRow(unlimited, host);
        assertEquals("Unlimited", ((dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract.SelectorRow) unlimited.get(0)).getCurrentValue());
    }
}
