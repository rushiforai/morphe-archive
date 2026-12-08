package dev.jason.gboardpatches.extension.applanguage;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public final class GboardAppLanguageSettingsTest {
    @Test
    public void appsRoundTripWithCleanedLabels() {
        Map<String, GboardAppLanguageSettings.Entry> apps = new LinkedHashMap<>();
        apps.put("com.zing.zalo", new GboardAppLanguageSettings.Entry(-42, "Zalo", "Tiếng Việt"));
        apps.put("com.termux", new GboardAppLanguageSettings.Entry(7, "Ter\tmux", "English\n(US)"));
        Map<String, GboardAppLanguageSettings.Entry> decoded =
                GboardAppLanguageSettings.decode(GboardAppLanguageSettings.encode(apps));
        assertEquals(List.of("com.zing.zalo", "com.termux"), new ArrayList<>(decoded.keySet()));
        assertEquals(-42, decoded.get("com.zing.zalo").subtype);
        assertEquals("Tiếng Việt", decoded.get("com.zing.zalo").languageLabel);
        assertEquals("Ter mux", decoded.get("com.termux").appLabel);
        assertEquals("English (US)", decoded.get("com.termux").languageLabel);
    }

    @Test
    public void decodeSkipsMalformedLines() {
        Map<String, GboardAppLanguageSettings.Entry> decoded = GboardAppLanguageSettings.decode(
                "bad\n\t1\ta\tb\ncom.a\tnotanumber\tA\tL\ncom.b\t5\t\tL\n");
        assertEquals(1, decoded.size());
        assertEquals("com.b", decoded.get("com.b").appLabel);
        assertTrue(GboardAppLanguageSettings.decode(null).isEmpty());
    }

    @Test
    public void newestAppGoesFirstAndOldestDropOff() {
        Map<String, GboardAppLanguageSettings.Entry> apps = new LinkedHashMap<>();
        for (int i = 0; i < GboardAppLanguageSettings.MAX_APPS; i++) {
            apps.put("app" + i, new GboardAppLanguageSettings.Entry(i, "App", "L"));
        }
        Map<String, GboardAppLanguageSettings.Entry> updated = GboardAppLanguageSettings.with(
                apps, "app5", new GboardAppLanguageSettings.Entry(99, "App", "L"));
        assertEquals("app5", updated.keySet().iterator().next());
        assertEquals(99, updated.get("app5").subtype);
        assertEquals(GboardAppLanguageSettings.MAX_APPS, updated.size());
        Map<String, GboardAppLanguageSettings.Entry> added = GboardAppLanguageSettings.with(
                apps, "new", new GboardAppLanguageSettings.Entry(1, "New", "L"));
        assertEquals(GboardAppLanguageSettings.MAX_APPS, added.size());
        assertTrue(!added.containsKey("app" + (GboardAppLanguageSettings.MAX_APPS - 1)));
    }
}
