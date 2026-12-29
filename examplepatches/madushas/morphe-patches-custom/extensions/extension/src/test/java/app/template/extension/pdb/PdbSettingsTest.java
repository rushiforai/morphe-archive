package app.template.extension.pdb;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.HashSet;
import java.util.Set;

import app.template.extension.shared.settings.Setting;
import org.junit.Test;

public class PdbSettingsTest {
    @Test
    public void definitionsAreUniqueAndHaveExpectedDefaults() {
        Setting<?>[] definitions = PdbSettings.definitions();
        Set<String> keys = new HashSet<>();
        for (Setting<?> definition : definitions) {
            assertTrue("duplicate key " + definition.key(), keys.add(definition.key()));
        }
        assertEquals(PdbSettings.ALL_KEYS.length, keys.size());
        assertTrue(PdbSettings.defaultBool(PdbSettings.IDS_EVERYWHERE));
        assertTrue(PdbSettings.defaultBool(PdbSettings.SOUL_HISTORY));
        assertTrue(PdbSettings.defaultBool(PdbSettings.PRIVACY_RECEIPTS));
        assertTrue(PdbSettings.defaultBool(PdbSettings.PRIVACY_SEE_MORE));
        assertTrue(PdbSettings.defaultBool(PdbSettings.REMEMBER_AUTH));
        assertFalse(PdbSettings.defaultBool(PdbSettings.NO_VISITOR_LIMIT));
        assertFalse(PdbSettings.defaultBool(PdbSettings.PAUSE));
        assertFalse(PdbSettings.defaultBool(PdbSettings.FORCE_OFFER));
        assertEquals("", PdbSettings.defaultString(PdbSettings.GEO_COUNTRY));
        assertTrue(PdbSettings.defaultBool(PdbSettings.REMEMBER_AUTH) == true);
    }

    @Test
    public void oldMainScreenBubbleSettingIsGone() {
        for (String key : PdbSettings.ALL_KEYS) {
            assertFalse(key.contains("bubble") && !key.equals(PdbSettings.BUBBLE_URL));
        }
    }

    @Test
    public void profileIdsDecorationIsIdempotentAndSafe() {
        boolean previous = PdbUi.IDS_EVERYWHERE;
        boolean previousSoul = PdbUi.SOUL_HISTORY;
        try {
            PdbUi.SOUL_HISTORY = false;
            PdbUi.IDS_EVERYWHERE = false;
            assertEquals("Camette", PdbUi.decorateName("Camette", "1234567"));
            PdbUi.IDS_EVERYWHERE = true;
            assertEquals("Camette #1234567", PdbUi.decorateName("Camette", "1234567"));
            assertEquals("Camette #1234567", PdbUi.decorateName("Camette #1234567", "1234567"));
            assertEquals("Camette", PdbUi.decorateName("Camette", null));
            assertEquals("Camette", PdbUi.decorateName("Camette", ""));
            assertNull(PdbUi.decorateName(null, "1234567"));
        } finally {
            PdbUi.IDS_EVERYWHERE = previous;
            PdbUi.SOUL_HISTORY = previousSoul;
        }
    }

    @Test
    public void visitorLimitUsesSwitchAndClientCap() {
        boolean previous = PdbLimits.NO_VISITOR_LIMIT;
        try {
            PdbLimits.NO_VISITOR_LIMIT = false;
            assertFalse(PdbLimits.visitorLimitReached(2, 2));
            assertTrue(PdbLimits.visitorLimitReached(3, 0));
            assertTrue(PdbLimits.visitorLimitReached(0, 3));
            PdbLimits.NO_VISITOR_LIMIT = true;
            assertFalse(PdbLimits.visitorLimitReached(100, 100));
        } finally {
            PdbLimits.NO_VISITOR_LIMIT = previous;
        }
    }

    @Test
    public void installedStatusDefaultsFalseAndCanBeSetForTests() {
        PdbSettingsStatus.setInstalledForTests("profileIds", true);
        assertTrue(PdbSettingsStatus.profileIds());
        PdbSettingsStatus.setInstalledForTests("profileIds", false);
        assertFalse(PdbSettingsStatus.profileIds());
        assertEquals("morphe_settings_entry", SettingsEntryHook.ENTRY_ID);
        assertEquals("Morphe settings", SettingsEntryHook.LABEL);
        assertNotNull(PdbSettingsActivity.class);
    }

    @Test
    public void settingsEntryHasNoMainFABControllerAndUsesSharedChrome() {
        assertEquals(
            "app.template.extension.shared.settings.MorpheSettingsActivity",
            PdbSettingsActivity.class.getSuperclass().getName());
    }
}
