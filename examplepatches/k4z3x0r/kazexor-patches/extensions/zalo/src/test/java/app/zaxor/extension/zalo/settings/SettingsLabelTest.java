package app.zaxor.extension.zalo.settings;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

public class SettingsLabelTest {
    @Test
    public void presetsKeepTheDefaultFirst() {
        assertEquals(SettingsLabel.DEFAULT, SettingsLabel.PRESETS.get(0));
        assertEquals("Cài đặt Zalo Aurora", SettingsLabel.DEFAULT);
        assertEquals(3, SettingsLabel.PRESETS.size());
        assertEquals("Zalo Aurora Settings", SettingsLabel.DEFAULT_EN);
        assertEquals(SettingsLabel.DEFAULT_EN, SettingsLabel.presets(false).get(0));
        assertEquals(3, SettingsLabel.presets(false).size());
    }

    @Test
    public void normalizeTrimsAndRejectsBlank() {
        assertEquals("Cài đặt", SettingsLabel.normalize("  Cài đặt  "));
        assertNull(SettingsLabel.normalize("   "));
        assertNull(SettingsLabel.normalize(""));
        assertNull(SettingsLabel.normalize(null));
    }

    @Test
    public void normalizeKeepsOneLine() {
        assertEquals("Một hai", SettingsLabel.normalize("Một\nhai"));
        assertEquals("A B", SettingsLabel.normalize("A\r\n\nB"));
    }

    @Test
    public void normalizeCapsLengthCountingEmojiAsOne() {
        String thirtyFive = "abcdefghijklmnopqrstuvwxyz123456789";
        assertEquals(30, SettingsLabel.length(SettingsLabel.normalize(thirtyFive)));
        String cats = "🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱🐱";
        String capped = SettingsLabel.normalize(cats);
        assertEquals(30, SettingsLabel.length(capped));
        assertEquals(60, capped.length());
        assertEquals("Mèo 🐱", SettingsLabel.normalize("Mèo 🐱"));
        assertEquals(5, SettingsLabel.length("Mèo 🐱"));
    }

    @Test
    public void truncateDropsTrailingSpaceLeftByTheCut() {
        String name = "abcdefghijklmnopqrstuvwxyz123 trailing";
        assertEquals("abcdefghijklmnopqrstuvwxyz123", SettingsLabel.normalize(name));
    }

    @Test
    public void orDefaultFallsBackOnBlank() {
        assertEquals(SettingsLabel.DEFAULT, SettingsLabel.orDefault(null));
        assertEquals(SettingsLabel.DEFAULT, SettingsLabel.orDefault("  "));
        assertEquals("Tên riêng", SettingsLabel.orDefault(" Tên riêng "));
    }

    @Test
    public void presetIndexIgnoresOuterSpacesButNotCase() {
        assertEquals(0, SettingsLabel.presetIndex("Cài đặt Zalo Aurora"));
        assertEquals(2, SettingsLabel.presetIndex("  Cài đặt nâng cao "));
        assertEquals(-1, SettingsLabel.presetIndex("cài đặt nâng cao"));
        assertEquals(-1, SettingsLabel.presetIndex("Tên khác"));
        assertEquals(-1, SettingsLabel.presetIndex(null));
        assertEquals(0, SettingsLabel.presetIndex("Zalo Aurora Settings", false));
        assertEquals(2, SettingsLabel.presetIndex("  Advanced settings ", false));
    }
}
