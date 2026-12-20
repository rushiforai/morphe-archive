package dev.jason.gboardpatches.extension.clipboard;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.SharedPreferences;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsContract;
import dev.jason.gboardpatches.extension.settings.GboardPatchesSettingsTestHost;
import dev.jason.gboardpatches.extension.webclipboard.WebClipboardPreferences;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardWebClipboardPairingLockoutFailureBoundaryTest {
    private static final String BLOCKED_TITLE = "Blocked IP addresses (last 24 hours)";
    @Test public void unavailablePreferencesRenderTheErrorScreenInsteadOfThrowing() {
        Context context = new ContextWrapper(RuntimeEnvironment.getApplication()) {
            @Override public Context getApplicationContext() { return this; }
            @Override public SharedPreferences getSharedPreferences(String name, int mode) { throw new IllegalStateException("preferences unavailable"); }
        };
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(new GboardPatchesSettingsTestHost(context));
        assertNotNull(screen); assertEquals(1, screen.getStatusBlocks().size()); assertNull(findRow(screen, BLOCKED_TITLE));
    }
    @Test public void blockRecordOfTheWrongTypeIsShownAsEmpty() {
        Context context = RuntimeEnvironment.getApplication(); SharedPreferences preferences = WebClipboardPreferences.preferences(context);
        preferences.edit().putInt(WebClipboardPreferences.PREF_KEY_PAIRING_BLOCK_HISTORY, 7).commit();
        GboardPatchesSettingsContract.Screen screen = new GboardWebClipboardSettingsFeature().buildScreen(new GboardPatchesSettingsTestHost(context));
        GboardPatchesSettingsContract.Row row = findRow(screen, BLOCKED_TITLE); assertNotNull(row);
        assertEquals("No IP address was blocked in the last 24 hours.", row.getSummary());
    }
    private static GboardPatchesSettingsContract.Row findRow(GboardPatchesSettingsContract.Screen screen, String title) {
        for (GboardPatchesSettingsContract.Row row : screen.getRows()) {
            if (title.contentEquals(row.getTitle())) { return row; }
        }
        return null;
    }
}
