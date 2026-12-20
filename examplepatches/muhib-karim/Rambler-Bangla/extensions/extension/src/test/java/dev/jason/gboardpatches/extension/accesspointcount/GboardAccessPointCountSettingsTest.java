package dev.jason.gboardpatches.extension.accesspointcount;
import android.content.Context;
import android.content.SharedPreferences;
import org.junit.*;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import static org.junit.Assert.*;
@RunWith(RobolectricTestRunner.class) public final class GboardAccessPointCountSettingsTest {
    private SharedPreferences preferences;
    @Before public void setUp() {
        preferences = RuntimeEnvironment.getApplication().getSharedPreferences("access-point-count-test", Context.MODE_PRIVATE);
        preferences.edit().clear().commit();
    }
    @Test public void missingValuesDefaultToDisabledAndSix() {
        GboardAccessPointCountSettings.Snapshot snapshot = GboardAccessPointCountSettings.readRuntimeOrNull(preferences); assertNotNull(snapshot);
        assertFalse(snapshot.enabled); assertEquals(6, snapshot.count);
    }
    @Test public void validValuesRoundTripAndInvalidCountsAreRejected() {
        assertTrue(GboardAccessPointCountSettings.writeEnabled(preferences, true)); assertTrue(GboardAccessPointCountSettings.writeCount(preferences, 3));
        GboardAccessPointCountSettings.Snapshot snapshot = GboardAccessPointCountSettings.readRuntimeOrNull(preferences); assertNotNull(snapshot);
        assertTrue(snapshot.enabled); assertEquals(3, snapshot.count); assertFalse(GboardAccessPointCountSettings.writeCount(preferences, 2));
        assertFalse(GboardAccessPointCountSettings.writeCount(preferences, 9)); assertEquals(3, GboardAccessPointCountSettings.read(preferences).count);
    }
    @Test public void malformedAndOutOfRangeStoredValuesFailClosed() {
        preferences.edit().putBoolean(GboardAccessPointCountSettings.PREF_KEY_ENABLED, true).putInt(GboardAccessPointCountSettings.PREF_KEY_COUNT, 2).commit();
        assertNull(GboardAccessPointCountSettings.readRuntimeOrNull(preferences));
        preferences.edit().putString(GboardAccessPointCountSettings.PREF_KEY_COUNT, "six").commit();
        assertNull(GboardAccessPointCountSettings.readRuntimeOrNull(preferences)); assertNull(GboardAccessPointCountSettings.readRuntimeOrNull(null));
    }
}
