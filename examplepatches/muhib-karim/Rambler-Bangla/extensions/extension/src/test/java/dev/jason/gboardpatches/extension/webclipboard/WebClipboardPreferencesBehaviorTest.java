package dev.jason.gboardpatches.extension.webclipboard;
import dev.jason.gboardpatches.extension.GboardExtensionTestHarness.InMemoryPrefs;
import android.content.SharedPreferences;
import org.junit.*;
import java.util.*;
import static org.junit.Assert.*;
public final class WebClipboardPreferencesBehaviorTest {
    private static final String LOOPBACK_TOKEN = "0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef";
    @Test public void runtimeWritesUseSynchronousCommitNotApply() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.setEnabled(preferences, true);
        WebClipboardPreferences.setPort(preferences, 9000); WebClipboardPreferences.setRuntimeActive(preferences, true);
        WebClipboardPreferences.setPairingRequired(preferences, true); WebClipboardPreferences.setPairingCode(preferences, "1234");
        WebClipboardPreferences.setLoopbackIngressToken(preferences, LOOPBACK_TOKEN); assertEquals(6, preferences.getCommitCount());
        assertEquals(0, preferences.getApplyCount()); assertTrue(WebClipboardPreferences.readEnabled(preferences));
        assertEquals(9000, WebClipboardPreferences.readPort(preferences)); assertTrue(WebClipboardPreferences.readRuntimeActive(preferences));
        assertEquals("1234", WebClipboardPreferences.getPairingCode(preferences));
        assertEquals(LOOPBACK_TOKEN, WebClipboardPreferences.getLoopbackIngressToken(preferences));
    }
    @Test public void customCodeOfLettersAndDigitsIsStoredExactly() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.setPairingCode(preferences, "AbCd1234efGH5678ijKL");
        assertEquals("AbCd1234efGH5678ijKL", WebClipboardPreferences.getPairingCode(preferences)); WebClipboardPreferences.ensureDefaults(preferences);
        assertEquals("AbCd1234efGH5678ijKL", WebClipboardPreferences.getPairingCode(preferences));
    }
    @Test public void surroundingWhitespaceIsTrimmedBeforeStoring() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.setPairingCode(preferences, "  Ab12 \n");
        assertEquals("Ab12", WebClipboardPreferences.getPairingCode(preferences));
    }
    @Test public void malformedCodesAreNotStored() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.setPairingCode(preferences, "Good1234");
        int commitsBefore = preferences.getCommitCount();
        for (String malformed : new String[] {
            null, "", "   ", "123", "A".repeat(21), "12 34", "12-34", "abc_", "12\u00e934"
        }) { WebClipboardPreferences.setPairingCode(preferences, malformed); assertFalse(WebClipboardPreferences.isValidPairingCode(malformed)); }
        assertEquals("Good1234", WebClipboardPreferences.getPairingCode(preferences)); assertEquals(commitsBefore, preferences.getCommitCount());
    }
    @Test public void malformedStoredCodeIsReplacedWithAGeneratedOne() {
        for (Object stored : new Object[] {
            "ab", "", "12 34", "A".repeat(21), 1234
        }) {
            InMemoryPrefs preferences = new InMemoryPrefs(); SharedPreferences.Editor editor = preferences.edit();
            if (stored instanceof Integer number) {
                editor.putInt(WebClipboardPreferences.PREF_KEY_PAIRING_CODE, number);
            } else { editor.putString(WebClipboardPreferences.PREF_KEY_PAIRING_CODE, (String) stored); }
            editor.commit(); WebClipboardPreferences.ensureDefaults(preferences); String code = WebClipboardPreferences.getPairingCode(preferences);
            assertTrue("stored=" + stored + ", code=" + code, code.matches("[0-9]{4}"));
            assertEquals(code, preferences.getAll().get(WebClipboardPreferences.PREF_KEY_PAIRING_CODE));
        }
    }
    @Test public void pairingBlocksAreRecordedPerSourceAndKeptForOneDay() {
        InMemoryPrefs preferences = new InMemoryPrefs(); long nowMs = 1_700_000_000_000L;
        WebClipboardPreferences.recordPairingBlock(preferences, "192.168.1.20", nowMs);
        WebClipboardPreferences.recordPairingBlock(preferences, "192.168.1.21", nowMs + 1_000L);
        WebClipboardPreferences.recordPairingBlock(preferences, "192.168.1.20", nowMs + 90_000L);
        java.util.List<dev.jason.gboardpatches.extension.webclipboard.WebClipboardPairingBlockHistory.Entry> entries = WebClipboardPreferences.getPairingBlockHistory(preferences, nowMs + 90_000L);
        assertEquals(2, entries.size()); assertEquals("192.168.1.20", entries.get(0).source); assertEquals(2, entries.get(0).blockCount);
        assertEquals("192.168.1.21", entries.get(1).source); assertEquals(0, preferences.getApplyCount()); long dayMs = 24L * 60L * 60L * 1_000L;
        assertEquals(1, WebClipboardPreferences.getPairingBlockHistory(preferences, nowMs + 1_000L + dayMs).size());
        assertTrue(WebClipboardPreferences.getPairingBlockHistory(preferences, nowMs + 90_000L + dayMs).isEmpty());
    }
    @Test public void unreadableBlockRecordIsTreatedAsEmptyAndCanBeRewritten() {
        InMemoryPrefs preferences = new InMemoryPrefs(); long nowMs = 1_700_000_000_000L;
        preferences.edit().putInt(WebClipboardPreferences.PREF_KEY_PAIRING_BLOCK_HISTORY, 7).commit();
        assertTrue(WebClipboardPreferences.getPairingBlockHistory(preferences, nowMs).isEmpty());
        assertTrue(WebClipboardPreferences.getPairingBlockHistory(null, nowMs).isEmpty());
        WebClipboardPreferences.recordPairingBlock(preferences, "10.0.0.7", nowMs); WebClipboardPreferences.recordPairingBlock(null, "10.0.0.7", nowMs);
        assertEquals(1, WebClipboardPreferences.getPairingBlockHistory(preferences, nowMs).size());
    }
    @Test public void remoteReadHelpersDoNotWriteDefaultsOrMintTokens() {
        InMemoryPrefs preferences = new InMemoryPrefs(); assertFalse(WebClipboardPreferences.readEnabled(preferences));
        assertEquals(WebClipboardPreferences.DEFAULT_PORT, WebClipboardPreferences.readPort(preferences));
        assertFalse(WebClipboardPreferences.readRuntimeActive(preferences));
        assertEquals(WebClipboardPreferences.DEFAULT_LOOPBACK_INGRESS_TOKEN, WebClipboardPreferences.getLoopbackIngressToken(preferences));
        assertEquals(0, preferences.getCommitCount()); assertEquals(0, preferences.getApplyCount());
        assertFalse(preferences.contains(WebClipboardPreferences.PREF_KEY_LOOPBACK_INGRESS_TOKEN));
    }
    @Test public void ensureDefaultsRequiresPairingAndSeedsFreshCodeAndLoopbackToken() {
        InMemoryPrefs preferences = new InMemoryPrefs(); WebClipboardPreferences.ensureDefaults(preferences);
        assertTrue(WebClipboardPreferences.isPairingRequired(preferences));
        assertTrue(WebClipboardPreferences.getPairingCode(preferences).matches("\\d{4}"));
        assertNotEquals(WebClipboardPreferences.DEFAULT_PAIRING_CODE, WebClipboardPreferences.getPairingCode(preferences));
        assertTrue(WebClipboardPreferences.getLoopbackIngressToken(preferences).length() >= 32);
    }
    @Test public void explicitEnabledStateReadsDirectBooleanWithoutExtraFallbackPlumbing() {
        SnapshotBackedSharedPreferences preferences = new SnapshotBackedSharedPreferences();
        preferences.values.put(WebClipboardPreferences.PREF_KEY_ENABLED, Boolean.TRUE);
        assertEquals(Boolean.TRUE, WebClipboardPreferences.readExplicitEnabledState(preferences));
    }
    @Test public void remotePortReaderPreservesNumberAndNumericStringCompatibilityWithoutWrites() {
        SnapshotBackedSharedPreferences preferences = new SnapshotBackedSharedPreferences();
        preferences.values.put(WebClipboardPreferences.PREF_KEY_PORT, Integer.valueOf(9000));
        assertEquals(9000, WebClipboardPreferences.readPort(preferences));
        preferences.values.put(WebClipboardPreferences.PREF_KEY_PORT, Long.valueOf(9001L));
        assertEquals(9001, WebClipboardPreferences.readPort(preferences)); preferences.values.put(WebClipboardPreferences.PREF_KEY_PORT, "9002");
        assertEquals(9002, WebClipboardPreferences.readPort(preferences)); preferences.values.put(WebClipboardPreferences.PREF_KEY_PORT, "not-a-port");
        assertEquals(WebClipboardPreferences.DEFAULT_PORT, WebClipboardPreferences.readPort(preferences));
        preferences.values.put(WebClipboardPreferences.PREF_KEY_PORT, "65536");
        assertEquals(WebClipboardPreferences.DEFAULT_PORT, WebClipboardPreferences.readPort(preferences));
    }
    private static final class SnapshotBackedSharedPreferences implements SharedPreferences {
        private final Map<String, Object> values = new HashMap<>();
        @Override public Map<String, ?> getAll() { return Collections.unmodifiableMap(values); }
        @Override public String getString(String key, String defValue) { return defValue; }
        @Override public Set<String> getStringSet(String key, Set<String> defValues) { return defValues; }
        @Override public int getInt(String key, int defValue) { return defValue; }
        @Override public long getLong(String key, long defValue) { return defValue; }
        @Override public float getFloat(String key, float defValue) { return defValue; }
        @Override public boolean getBoolean(String key, boolean defValue) { return defValue; }
        @Override public boolean contains(String key) { return values.containsKey(key); }
        @Override public Editor edit() { throw new UnsupportedOperationException(); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) { }
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener listener) { }
    }
}
