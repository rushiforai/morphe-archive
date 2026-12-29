package app.morphe.extension.swiftkey.mods.settings;

import android.content.Context;
import android.content.SharedPreferences;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 35, manifest = Config.NONE)
public class ModJournalTest {
    @Test
    public void journalIsDisabledByDefaultAndRetainsOnlyRecentEvents() {
        Context context = RuntimeEnvironment.getApplication();
        SharedPreferences prefs = ModSettings.preferences(context);
        prefs.edit().putBoolean(ModSettings.DEBUG_LOGGING, false).commit();
        ModJournal.record(ModJournal.Event.VOICE_ONNX);
        assertFalse(ModJournal.report(context, "empty").contains("VOICE_ONNX"));

        try {
            prefs.edit().putBoolean(ModSettings.DEBUG_LOGGING, true).commit();
            ModJournal.record(ModJournal.Event.VOICE_ONNX);
            for (int i = 0; i < 200; i++) ModJournal.record(ModJournal.Event.THEME_IMPORT);
            String report = ModJournal.report(context, "empty");
            assertEquals(200, report.lines().filter(line -> line.endsWith("THEME_IMPORT")).count());
            assertFalse(report.contains("VOICE_ONNX"));
            assertTrue(report.contains("Firmware: "));
            assertTrue(report.contains("Mod: " + ModBuildVersion.VALUE));
        } finally {
            prefs.edit().putBoolean(ModSettings.DEBUG_LOGGING, false).commit();
        }
        assertTrue(ModJournal.report(context, "empty").endsWith("empty\n"));
    }
}
