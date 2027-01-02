package app.lowmist.extension.telegramx.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.BeforeClass;
import org.junit.Test;

import app.lowmist.extension.telegramx.TestContext;
import app.morphe.extension.shared.settings.Setting;

public class SettingsFileTest {

    @BeforeClass
    public static void setUpClass() {
        TestContext.install();
        // Settings exist once the class is loaded.
        Settings.HIDE_TYPING.resetToDefault();
    }

    @Test
    public void onlyFilesWithSettingsAreValid() {
        assertTrue(SettingsFile.isValid("{\"lowmist_hide_typing\": true, \"lowmist_of_another_version\": 1}"));
        assertTrue(SettingsFile.isValid("{}"));
        assertFalse(SettingsFile.isValid("{\"name\": \"Something else\"}"));
        assertFalse(SettingsFile.isValid("{\"lowmist_hide_typing\": \"yes\"}"));
        assertFalse(SettingsFile.isValid("Not JSON"));
        assertFalse(SettingsFile.isValid(""));
    }

    @Test
    public void exportAndImportKeepEverythingTheUserChanged() throws Exception {
        SavedNames names = new SavedNames(Settings.CUSTOM_NAMES);
        names.put(-100123, "My \"name\" 🚀");
        Settings.HIDDEN_WORDS.save("one\ntwo words");
        Settings.HIDE_BLOCKED_PEOPLE.save(false);
        Settings.BLOCKED_PEOPLE.save("{\"1\":[2]}");

        String json = SettingsFile.toJson(null);
        assertFalse(json.contains("lowmist_blocked_people"));
        assertTrue(SettingsFile.isValid(json));

        names.remove(-100123);
        Settings.HIDDEN_WORDS.resetToDefault();
        Settings.HIDE_BLOCKED_PEOPLE.resetToDefault();
        Settings.HIDE_TYPING.save(true);
        Setting.importFromJSON(null, json);

        assertEquals("My \"name\" 🚀", new SavedNames(Settings.CUSTOM_NAMES).get(-100123));
        assertEquals("one\ntwo words", Settings.HIDDEN_WORDS.get());
        assertFalse(Settings.HIDE_BLOCKED_PEOPLE.get());
        // It had the default value when the file was created.
        assertFalse(Settings.HIDE_TYPING.get());

        for (Setting<?> setting : Setting.allLoadedSettings()) {
            if (setting.key.startsWith("lowmist_")) setting.resetToDefault();
        }
    }
}
