package dev.jason.gboardpatches.extension.closeproactivesuggestions;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import java.lang.reflect.Proxy;
import java.nio.file.*;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardCloseProactiveSuggestionsContractTest {
    @Test public void exactFlagDefaultsOnAndPreservesStockWhenDisabledOrPreferencesFail() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences preferences = context.getSharedPreferences("close-proactive-suggestions-test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
        assertEquals("enable_close_proactive_suggestions_access_point", GboardCloseProactiveSuggestionsPolicy.FLAG_NAME);
        assertTrue(GboardCloseProactiveSuggestionsSettings.DEFAULT_ENABLED);
        assertEquals(Boolean.TRUE, GboardCloseProactiveSuggestionsRuntime.applyFlagValue(GboardCloseProactiveSuggestionsPolicy.FLAG_NAME, Boolean.FALSE, preferences));
        preferences.edit().putBoolean(GboardCloseProactiveSuggestionsSettings.PREF_KEY_ENABLED, false).commit();
        assertSame(Boolean.FALSE, GboardCloseProactiveSuggestionsRuntime.applyFlagValue(GboardCloseProactiveSuggestionsPolicy.FLAG_NAME, Boolean.FALSE, preferences));
        assertSame(Boolean.FALSE, GboardCloseProactiveSuggestionsRuntime.applyFlagValue("unrelated", Boolean.FALSE, preferences));
        assertEquals("false", GboardCloseProactiveSuggestionsRuntime.applyFlagValue(GboardCloseProactiveSuggestionsPolicy.FLAG_NAME, "false", preferences));
        assertSame(Boolean.FALSE, GboardCloseProactiveSuggestionsRuntime.applyFlagValue(GboardCloseProactiveSuggestionsPolicy.FLAG_NAME, Boolean.FALSE, throwingPreferences()));
    }
    @Test public void patchesScreenHasOneSummarylessDefaultOnToggleAndOnePreviewImage() {
        GboardCloseProactiveSuggestionsSettingsFeature feature = new GboardCloseProactiveSuggestionsSettingsFeature(RuntimeEnvironment.getApplication());
        GboardPatchesSettingsContract.Screen screen = feature.buildScreenForState(true, enabled -> { });
        assertEquals("Dismiss Suggestions Button", feature.getEntryTitle());
        assertEquals("Show a quick button to dismiss proactive suggestion banners.", feature.getEntrySummary()); assertEquals(1, screen.getRows().size());
        GboardPatchesSettingsContract.ToggleRow row = (GboardPatchesSettingsContract.ToggleRow) screen.getRows().get(0); assertTrue(row.isChecked());
        assertEquals("Show a quick button to dismiss proactive suggestion banners.", row.getSummary());
        assertEquals(1, row.getPreviewSpec().getMediaItems().size());
        GboardPatchesSettingsContract.PreviewImage preview = (GboardPatchesSettingsContract.PreviewImage) row.getPreviewSpec().getMediaItems().get(0);
        assertEquals("settings-previews/closeproactivesuggestions/" + "01_close_proactive_suggestions.png", preview.getAssetPath());
        assertTrue(Files.exists(Path.of("..", "..", "patches", "src", "main", "resources", preview.getAssetPath())));
    }
    private static SharedPreferences throwingPreferences() {
        return (SharedPreferences) Proxy.newProxyInstance(SharedPreferences.class.getClassLoader(), new Class<?>[]{
            SharedPreferences.class
        }, (proxy, method, arguments) -> {
            throw new AssertionError("preferences failure");
        });
    }
}
