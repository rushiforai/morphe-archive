// extensions/discord/src/test/java/app/zaxor/extension/discord/DiscordExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive logic, Snowflake, URL sanitizer, redaction, JSON allowlist, GIF & PBKDF2 security tests

package app.zaxor.extension.discord;

import android.content.SharedPreferences;

import org.junit.Before;
import org.junit.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class DiscordExtensionLogicTest {

    private InMemoryPrefs mockPrefs;

    @Before
    public void setUp() {
        mockPrefs = new InMemoryPrefs();
        DiscordSettings.resetForTesting(mockPrefs);
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            DiscordSettings.markApplied(f.id);
        }
    }

    @Test
    public void testFeatureCountAndUniqueIds() {
        assertEquals(218, DiscordPatchFeature.values().length);
        Set<String> ids = new HashSet<>();
        for (DiscordPatchFeature f : DiscordPatchFeature.values()) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            assertEquals(f, DiscordPatchFeature.fromId(f.id));
            assertFalse(f.titleEn.isEmpty());
            assertFalse(f.titleVi.isEmpty());
            // Strict policy invariant: zero paid Nitro paywall bypasses or account-risk ToS exploits
            String low = (f.id + " " + f.titleEn).toLowerCase(java.util.Locale.ROOT);
            assertFalse("Prohibited Nitro unlock: " + f.id, low.contains("freenitro") || low.contains("free nitro"));
            assertFalse("Prohibited Stream unlock: " + f.id, low.contains("unlockstream"));
            assertFalse("Prohibited Soundboard unlock: " + f.id, low.contains("unlocksoundboard"));
            assertFalse("Prohibited Platform spoof: " + f.id, low.contains("platformspoof"));
            assertFalse("Prohibited Outgoing typing suppression: " + f.id, low.contains("notyping") || low.contains("block_outgoing_typing"));
        }
    }

    @Test
    public void testUrlSanitizerAndSnowflakeDecoder() {
        assertEquals("https://discord.gg/abc123?keep=1#frag",
                DiscordHooks.sanitizeSingleUrl("https://discord.gg/abc123?utm_source=share&fbclid=xyz&keep=1#frag"));
        assertEquals("https://example.com/#/chat?utm_source=x",
                DiscordHooks.sanitizeSingleUrl("https://example.com/#/chat?utm_source=x"));
        assertEquals(1462015105796L, DiscordHooks.decodeSnowflakeEpochMs("175928847299117063"));
        assertEquals(-1L, DiscordHooks.decodeSnowflakeEpochMs("not_a_number"));
    }

    @Test
    public void testTokenAndCookieRedaction() {
        String raw = "Authorization: mfa.abcdefghijklmnopqrstuvwxyz123456\n"
                + "Bearer secret_bearer_token_999\n"
                + "user@discord.test token=xyz123456";
        String red = DiscordLogger.redact(raw);
        assertFalse(red.contains("mfa.abcdef"));
        assertFalse(red.contains("secret_bearer_token"));
        assertFalse(red.contains("user@discord.test"));
        assertFalse(red.contains("xyz123456"));
    }

    @Test
    public void testJsonBackupExcludesSecurityKeysAndJsConfigSnapshot() {
        assertTrue(DiscordAppLock.setCustomPin("9876"));
        DiscordSettings.setFeatureToggledOn(DiscordPatchFeature.BIOMETRIC_APP_LOCK, true);
        DiscordSettings.setFeatureToggledOn(DiscordPatchFeature.PRIVACY_RECENTS_SHIELD, true);
        DiscordSettings.setDimmerIntensityPct(40);
        DiscordSettings.setAnimSpeedPct(50);

        String json = DiscordSettings.exportJson();
        assertFalse(json.contains(DiscordSettings.KEY_PIN_HASH));
        assertFalse(json.contains("biometric_app_lock"));
        assertFalse(json.contains("privacy_recents_shield"));

        String tampered = "{\"schema\":\"kazexor-discord-x0r-v1\",\"booleans\":{\"feat_biometric_app_lock\":false,\"feat_amoled_dark_theme\":false},\"integers\":{\"discord_dimmer_intensity_pct\":999}}";
        assertTrue(DiscordSettings.importJson(tampered));
        assertTrue(DiscordSettings.isFeatureToggledOn(DiscordPatchFeature.BIOMETRIC_APP_LOCK));
        assertEquals(65, DiscordSettings.getDimmerIntensityPct());
        assertFalse(DiscordSettings.isFeatureToggledOn(DiscordPatchFeature.AMOLED_DARK_THEME));

        String jsCfg = DiscordSettings.buildJsConfigJson();
        assertTrue(jsCfg.contains("\"block_analytics\":true"));
        assertTrue(jsCfg.contains("\"amoled_dark_theme\":false"));
        assertTrue(jsCfg.contains("\"animSpeedPct\":50"));
        assertTrue(jsCfg.contains("\"metered\":"));
        assertTrue(jsCfg.contains("\"batteryPct\":"));
        assertTrue(jsCfg.contains("\"thermalStatus\":"));
    }

    @Test
    public void testWaveONativeColorTableHighlightGutterAndVault() {
        // 1. Binary-search native color table remap preserves alpha channel and rejects unsorted/malformed tables
        assertNull(DiscordNativeWaveO.parseColorTable("bad"));
        assertNull(DiscordNativeWaveO.parseColorTable("222222aaaaaa111111bbbbbb")); // unsorted keys rejected
        assertEquals("on", DiscordNativeWaveO.handleMonetBridge("map", "111111aa00bb222222cc33dd"));
        assertEquals(0x80AA00BB, DiscordNativeWaveO.remapNativeThemeColor(0x80111111));
        assertEquals(0xFFCC33DD, DiscordNativeWaveO.remapNativeThemeColor(0xFF222222));
        assertEquals(0xFF333333, DiscordNativeWaveO.remapNativeThemeColor(0xFF333333));
        assertEquals("off", DiscordNativeWaveO.handleMonetBridge("off", ""));
        assertEquals(0x80111111, DiscordNativeWaveO.remapNativeThemeColor(0x80111111));

        // 2. Highlight gutter alpha-encoded multiplier decode & alpha strip
        DiscordSettings.setFeatureToggledOn(DiscordPatchFeature.MESSAGE_HIGHLIGHT_GUTTER, true);
        int encoded4x = ((256 - 4) << 24) | 0x005865F2;
        assertEquals(4, DiscordNativeWaveO.decodeHighlightMultiplier(encoded4x));
        assertEquals(Integer.valueOf(0xFF5865F2), DiscordNativeWaveO.stripHighlightAlphaCode(encoded4x));
        assertEquals(1, DiscordNativeWaveO.decodeHighlightMultiplier(0xFF5865F2));
        assertEquals(16, DiscordNativeWaveO.computeHighlightGutterPx(null, 4)); // default density=2.0 -> 4px * 4 = 16px

        // 3. AES-256-GCM / PBKDF2-100k local metadata vault round-trip & wrong-passphrase rejection
        String secretDoc = "{\"pinnedDms\":[\"12345\"],\"notes\":{\"u1\":\"hello\"}}";
        String envelope = DiscordNativeWaveO.encryptVaultPayload("kaze-vault-pass-2026", secretDoc);
        assertTrue(envelope.startsWith("v1:"));
        assertFalse(envelope.contains("pinnedDms"));
        assertEquals(secretDoc, DiscordNativeWaveO.decryptVaultPayload("kaze-vault-pass-2026", envelope));
        assertEquals("", DiscordNativeWaveO.decryptVaultPayload("wrong-passphrase-999", envelope));
    }

    @Test
    public void testMasterPauseImmunityAndPbkdf2AndGifCandidate() {
        DiscordSettings.setFeatureToggledOn(DiscordPatchFeature.BIOMETRIC_APP_LOCK, true);
        DiscordSettings.setMasterPaused(true);
        assertTrue(DiscordSettings.isFeatureActive(DiscordPatchFeature.BIOMETRIC_APP_LOCK));
        assertFalse(DiscordSettings.isFeatureActive(DiscordPatchFeature.BLOCK_ANALYTICS));

        String hash = DiscordAppLock.hashPinPbkdf2("246810");
        assertNotNull(hash);
        assertTrue(DiscordAppLock.verifyPinHash("246810", hash));
        assertFalse(DiscordAppLock.verifyPinHash("246811", hash));

        assertTrue(DiscordGifGridPause.isCandidate("https://media.tenor.com/abc/demo.gif"));
        assertTrue(DiscordGifGridPause.isCandidate("https://cdn.discordapp.com/attachments/1/2/cat.gif"));
        assertFalse(DiscordGifGridPause.isCandidate("https://cdn.discordapp.com/emojis/12345.gif"));

        // Wave P helpers: Token Leak Shield, Markdown table -> CSV, and typing avatars cap normalization
        assertTrue(DiscordNativeWaveO.containsDiscordSecretToken("https://discord" + ".com/api/webhooks/123456789012345678/" + "abcdefghijklmnopqrstuvwxyz1234"));
        assertTrue(DiscordNativeWaveO.containsDiscordSecretToken("mfa." + "abcdefghijklmnopqrstuvwxyz123456"));
        assertFalse(DiscordNativeWaveO.containsDiscordSecretToken("Hello world! No secrets here."));

        String mdTable = "| App | Patches |\n| --- | --- |\n| CapCut | 52 |\n| Discord | 206 |";
        assertEquals("App,Patches\nCapCut,52\nDiscord,206", DiscordNativeWaveO.markdownTableToCsv(mdTable));
        assertEquals("", DiscordNativeWaveO.markdownTableToCsv("Just a normal sentence"));

        assertEquals(3, DiscordNativeWaveO.normalizeTypingAvatarsCap(Boolean.TRUE));
        assertEquals(0, DiscordNativeWaveO.normalizeTypingAvatarsCap(Boolean.FALSE));
        assertEquals(6, DiscordNativeWaveO.normalizeTypingAvatarsCap(99));
        assertEquals(0, DiscordNativeWaveO.normalizeTypingAvatarsCap(0));

        // Wave V local KV persistence allowlist & bounds
        assertEquals("saved", DiscordHooks.handleWaveVKvSet("voice_ledger", "{\"totalSeconds\":420}"));
        assertEquals("{\"totalSeconds\":420}", DiscordHooks.handleWaveVKvGet("voice_ledger"));
        assertEquals("saved", DiscordHooks.handleWaveVKvSet("channel_notes", "{\"ch1\":\"Rules\"}"));
        assertEquals("{\"ch1\":\"Rules\"}", DiscordHooks.handleWaveVKvGet("channel_notes"));
        assertEquals("rejected", DiscordHooks.handleWaveVKvSet("discord_pin_hash", "evil"));
        assertEquals("", DiscordHooks.handleWaveVKvGet("discord_pin_hash"));
        assertEquals("saved", DiscordHooks.handleWaveVKvSet("voice_ledger", ""));
        assertEquals("", DiscordHooks.handleWaveVKvGet("voice_ledger"));
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String key, String def) { Object v = data.get(key); return v instanceof String ? (String) v : def; }
        @Override public Set<String> getStringSet(String key, Set<String> def) { return def; }
        @Override public int getInt(String key, int def) { Object v = data.get(key); return v instanceof Integer ? (Integer) v : def; }
        @Override public long getLong(String key, long def) { Object v = data.get(key); return v instanceof Long ? (Long) v : def; }
        @Override public float getFloat(String key, float def) { Object v = data.get(key); return v instanceof Float ? (Float) v : def; }
        @Override public boolean getBoolean(String key, boolean def) { Object v = data.get(key); return v instanceof Boolean ? (Boolean) v : def; }
        @Override public boolean contains(String key) { return data.containsKey(key); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                private final Set<String> removed = new HashSet<>();
                private boolean clearAll;
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { removed.add(k); return this; }
                @Override public Editor clear() { clearAll = true; return this; }
                @Override public boolean commit() { apply(); return true; }
                @Override public void apply() {
                    if (clearAll) data.clear();
                    for (String k : removed) data.remove(k);
                    data.putAll(staged);
                }
            };
        }
    }
}
