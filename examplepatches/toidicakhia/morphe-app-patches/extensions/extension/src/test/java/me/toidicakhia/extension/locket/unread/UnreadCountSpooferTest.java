package me.toidicakhia.extension.locket.unread;

import android.content.SharedPreferences;
import java.util.Properties;
import me.toidicakhia.extension.locket.InMemorySharedPreferences;
import me.toidicakhia.extension.locket.LocketSettings;
import me.toidicakhia.extension.locket.settings.LocketPreferences;
import me.toidicakhia.extension.shared.reflect.Reflect;
import me.toidicakhia.extension.shared.reflect.ReflectField;
import me.toidicakhia.extension.shared.reflect.ReflectMethod;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashSet;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pure JVM proof of the input count; no Android, backend, or readAt fixtures are used. */
public class UnreadCountSpooferTest {
    @Test
    public void disabledPassesEveryStockIntThroughExactly() {
        int[] stockValues = {Integer.MIN_VALUE, -213, -1, 0, 1, 2, 6, 99, 100, 999, Integer.MAX_VALUE};
        for (int stock : stockValues) {
            assertEquals(stock, UnreadCountSpoofer.transform(false, 100, stock));
            assertEquals(stock, UnreadCountSpoofer.transform(false, 0, stock));
        }
    }

    @Test
    public void invalidLocalValuesPreserveStockRatherThanHideRealUnreadMessages() {
        for (int invalid : new int[] {Integer.MIN_VALUE, -1, UnreadCountSpoofer.MAX_COUNT + 1, Integer.MAX_VALUE}) {
            for (int stock : new int[] {0, 1, 99, 100, 104, -1}) {
                assertEquals(stock, UnreadCountSpoofer.transform(true, invalid, stock));
            }
        }
        assertEquals(42, UnreadCountSpoofer.transform(true, -100, 42));
        assertArrayEquals(new int[] {0, 0, 1, 100000, 100000},
                new int[] {UnreadCountSpoofer.clamp(Integer.MIN_VALUE), UnreadCountSpoofer.clamp(-10),
                        UnreadCountSpoofer.clamp(1), UnreadCountSpoofer.clamp(100001),
                        UnreadCountSpoofer.clamp(Integer.MAX_VALUE)});
    }

    @Test
    public void hookPreservesStockForInvalidStoredCounts() throws Exception {
        ReflectField cachedPrefs = Reflect.declaredField(LocketPreferences.class, "cachedPreferences");
        Object originalPrefs = cachedPrefs.get(null);
        ReflectField pausedOverride = Reflect.declaredField(LocketSettings.class, "pausedOverrideForTest");
        Object originalPause = pausedOverride.get(null);
        String feature = LocketUnreadSettings.UNREAD_COUNT_SPOOF.featureId();
        boolean wasApplied = LocketSettings.isApplied(feature);
        SharedPreferences prefs = new InMemorySharedPreferences();
        try {
            cachedPrefs.set(null, prefs);
            pausedOverride.set(null, false);
            prefs.edit().putBoolean(LocketUnreadSettings.UNREAD_COUNT_SPOOF.key(), true).apply();
            String count = LocketUnreadSettings.UNREAD_COUNT.key();
            for (int invalid : new int[] {Integer.MIN_VALUE, -1, UnreadCountSpoofer.MAX_COUNT + 1, Integer.MAX_VALUE}) {
                prefs.edit().putInt(count, invalid).apply();
                assertEquals(42, LocketUnreadSettings.spoofCount(42), "stored count: " + invalid);
            }
            for (int valid : new int[] {0, 1, UnreadCountSpoofer.MAX_COUNT}) {
                prefs.edit().putInt(count, valid).apply();
                assertEquals(valid, LocketUnreadSettings.spoofCount(42));
            }
            prefs.edit().putBoolean(LocketUnreadSettings.UNREAD_COUNT_SPOOF.key(), false).apply();
            assertEquals(42, LocketUnreadSettings.spoofCount(42));
        } finally {
            cachedPrefs.set(null, originalPrefs);
            pausedOverride.set(null, originalPause);
            if (!wasApplied) LocketSettings.unmarkApplied(feature);
        }
    }

    @Test
    public void zeroUsesNativeHideBranch() {
        assertEquals(0, UnreadCountSpoofer.transform(true, 0, 83));
        assertEquals("", UnreadCountSpoofer.previewLabel(0));
        assertTrue(UnreadCountSpoofer.previewDescription(0).contains("hidden"));
    }

    @Test
    public void oneThroughNinetyNineUsesNativeNumberBranch() {
        for (int value = 1; value <= 99; value++) {
            assertEquals(value, UnreadCountSpoofer.transform(true, value, 0));
            assertEquals(String.valueOf(value), UnreadCountSpoofer.previewLabel(value));
            assertEquals(String.valueOf(value), UnreadCountSpoofer.previewDescription(value));
        }
    }

    @Test
    public void oneHundredAndLargerUsesNative99PlusBranch() {
        assertEquals(100, UnreadCountSpoofer.transform(true, 100, 12));
        assertEquals(101, UnreadCountSpoofer.transform(true, 101, 12));
        assertEquals(100000, UnreadCountSpoofer.transform(true, 100000, 12));
        assertEquals(12, UnreadCountSpoofer.transform(true, UnreadCountSpoofer.MAX_COUNT + 1, 12));
        for (int value : new int[] {100, 101, 999, 100000, Integer.MAX_VALUE}) {
            assertEquals(String.valueOf(UnreadCountSpoofer.clamp(value)), UnreadCountSpoofer.previewLabel(value));
            assertEquals(UnreadCountSpoofer.previewLabel(value), UnreadCountSpoofer.previewDescription(value));
        }
    }

    @Test
    public void transformationHasNoPreferencesReadAtOrBackendMembers() {
        assertEquals(1, Reflect.declaredFields(UnreadCountSpoofer.class).size()); // MAX_COUNT only.
        assertEquals(java.util.Set.of("transform", "clamp", "previewLabel", "previewDescription"),
                Reflect.declaredMethods(UnreadCountSpoofer.class).stream().map(ReflectMethod::getName).collect(java.util.stream.Collectors.toSet()));
        for (ReflectMethod method : Reflect.declaredMethods(UnreadCountSpoofer.class)) {
            assertFalse(method.getName().contains("save"));
            assertFalse(method.getName().contains("read"));
            assertFalse(method.getName().contains("persist"));
            assertFalse(method.getName().contains("server"));
        }
    }

    @Test
    public void englishAndVietnameseResourcesCoverEveryUiKey() throws Exception {
        Path root = Paths.get("src/main/java/me/toidicakhia/extension/locket/unread");
        Set<String> keys = new HashSet<>();
        try (java.util.stream.Stream<Path> paths = Files.walk(root)) {
            for (Path file : paths.filter(Files::isRegularFile).toList()) {
                Matcher matcher = Pattern.compile("\\\"(unread\\.[a-z_]+)\\\"").matcher(
                        Files.readString(file, StandardCharsets.UTF_8));
                while (matcher.find()) keys.add(matcher.group(1));
            }
        }
        assertTrue(keys.size() >= 15);
        me.toidicakhia.extension.locket.LocketStrings.setLanguage("en");
        Properties english = read("strings_en.properties");
        for (String key : keys) {
            assertEquals(english.getProperty(key), LocketUnreadStrings.text(key));
            assertFalse(LocketUnreadStrings.text(key).isEmpty());
        }
        Properties vietnamese = read("strings_vi.properties");
        assertEquals(english.stringPropertyNames(), vietnamese.stringPropertyNames());
        assertEquals(keys, english.stringPropertyNames());
        assertTrue(vietnamese.getProperty("unread.disclosure").contains("Không thay đổi readAt"));
        assertTrue(vietnamese.getProperty("unread.enable_summary").contains("Mặc định TẮT"));
        try {
            me.toidicakhia.extension.locket.LocketStrings.setLanguage("vi");
            assertEquals(vietnamese.getProperty("unread.enable_title"),
                    LocketUnreadStrings.text("unread.enable_title"));
            assertEquals(vietnamese.getProperty("unread.row_title"),
                    LocketUnreadStrings.text("unread.row_title"));
        } finally {
            me.toidicakhia.extension.locket.LocketStrings.setLanguage("en");
        }
    }

    private static java.util.Properties read(String name) throws Exception {
        java.util.Properties result = new java.util.Properties();
        try (java.io.Reader reader = new java.io.InputStreamReader(
                LocketUnreadStrings.class.getResourceAsStream("/locket/unread/i18n/" + name), StandardCharsets.UTF_8)) {
            result.load(reader);
        }
        return result;
    }
}
