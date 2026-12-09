// extensions/gboard/src/test/java/app/zaxor/extension/gboard/GboardWaveVLogicTest.java
// JUnit 4 ON/OFF verification tests for all 10 Gboard Wave V features

package app.zaxor.extension.gboard;

import android.content.SharedPreferences;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public class GboardWaveVLogicTest {

    @Rule
    public TemporaryFolder tmpFolder = new TemporaryFolder();

    private InMemoryPrefs settingsPrefs;
    private InMemoryPrefs waveVPrefs;

    @Before
    public void setUp() {
        GboardSettings.clearForTests();
        GboardFlagEngine.resetStatsForTests();
        GboardHooks.resetStatsForTests();
        GboardWaveVHelpers.clearForTests();
        GboardLogger.setSafeModeForTests(false);
        settingsPrefs = new InMemoryPrefs();
        waveVPrefs = new InMemoryPrefs();
        GboardSettings.initForTests(settingsPrefs);
        GboardWaveVHelpers.initForTests(waveVPrefs);
        for (GboardPatchFeature f : GboardPatchFeature.values()) {
            GboardSettings.markApplied(f.featureId);
        }
    }

    @After
    public void tearDown() {
        GboardWaveVHelpers.clearForTests();
        GboardSettings.clearForTests();
    }

    @Test
    public void featureCountIs47() {
        assertEquals(47, GboardPatchFeature.values().length);
    }

    @Test
    public void disableAiProofreadNagsOnAndOff() {
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("enable_proofread_promo_nags", Boolean.TRUE));
        assertTrue(GboardWaveVHelpers.shouldSuppressProofreadNag("Try Magic Rewrite"));
        assertFalse(GboardWaveVHelpers.shouldSuppressProofreadNag("Paste"));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.DISABLE_AI_PROOFREAD_NAGS, false);
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("enable_proofread_promo_nags", Boolean.TRUE));
        assertFalse(GboardWaveVHelpers.shouldSuppressProofreadNag("Try Magic Rewrite"));
    }

    @Test
    public void compactSuggestionStripOnAndOff() {
        GboardWaveVHelpers.setCompactStripHeightDp(32);
        assertEquals(32, GboardWaveVHelpers.resolveSuggestionStripHeightDp(44));
        assertEquals(32L, GboardFlagEngine.interceptFlag("suggestion_strip_height_dp", 44L));
        assertTrue(GboardWaveVHelpers.getSuggestionStripScale() < 0.85f);

        GboardSettings.setFeatureEnabled(GboardPatchFeature.COMPACT_SUGGESTION_STRIP, false);
        assertEquals(44, GboardWaveVHelpers.resolveSuggestionStripHeightDp(44));
        assertEquals(44L, GboardFlagEngine.interceptFlag("suggestion_strip_height_dp", 44L));
        assertEquals(1.0f, GboardWaveVHelpers.getSuggestionStripScale(), 0.001f);
    }

    @Test
    public void highContrastLongPressHintsOnAndOff() {
        int faintDark = 0xFF454952;
        int boosted = GboardWaveVHelpers.resolveLongPressHintColor(faintDark, true);
        assertNotEquals(faintDark, boosted);
        assertTrue(GboardWaveVHelpers.computeContrastRatio(boosted, 0x181A1F) >= 4.5);
        assertEquals(0.92f, GboardWaveVHelpers.resolveLongPressHintAlpha(0.5f), 0.01f);

        GboardSettings.setFeatureEnabled(GboardPatchFeature.HIGH_CONTRAST_LONGPRESS_HINTS, false);
        assertEquals(faintDark, GboardWaveVHelpers.resolveLongPressHintColor(faintDark, true));
        assertEquals(0.5f, GboardWaveVHelpers.resolveLongPressHintAlpha(0.5f), 0.01f);
    }

    @Test
    public void sensitiveClipboardAutoExpireDetectsAndExpiresOnAndOff() {
        assertTrue(GboardWaveVHelpers.looksLikeSensitiveText("Your OTP code is 849201"));
        assertTrue(GboardWaveVHelpers.looksLikeSensitiveText("sk-AbCdEfGhIjKlMnOpQrStUv"));
        assertFalse(GboardWaveVHelpers.looksLikeSensitiveText("See you at lunch tomorrow!"));

        assertFalse(GboardWaveVHelpers.isSensitiveClipExpired(10_000L, 45_000L));
        assertTrue(GboardWaveVHelpers.isSensitiveClipExpired(10_000L, 71_000L));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.SENSITIVE_CLIPBOARD_AUTO_EXPIRE, false);
        assertFalse(GboardWaveVHelpers.isSensitiveClipExpired(10_000L, 999_000L));
    }

    @Test
    public void sensitiveClipboardAutoExpireResetsOnNonSensitiveCopyAndVerifiesHashBeforeClear() {
        String otp = "Your OTP code is 849201";
        long t0 = 100_000L;
        assertTrue(GboardWaveVHelpers.onClipboardTextObserved(otp, t0));
        int otpHash = otp.hashCode();
        assertEquals(otpHash, GboardWaveVHelpers.getLastSensitiveClipHashForTests());
        assertEquals(t0, GboardWaveVHelpers.getLastSensitiveClipTimeMsForTests());

        // Matching current primary clip text allows clear
        assertTrue(GboardWaveVHelpers.shouldClearPrimaryClipNow(otpHash, t0, otp));

        // Hash mismatch (user copied a new non-sensitive clip without listener seeing it) MUST NOT clear!
        assertFalse(GboardWaveVHelpers.shouldClearPrimaryClipNow(otpHash, t0, "Shopping list: milk, eggs"));
        assertFalse(GboardWaveVHelpers.shouldClearPrimaryClipNow(otpHash, t0, null));

        // Observing a non-sensitive copy resets hash & timestamp to 0, cancelling any prior pending timer
        assertFalse(GboardWaveVHelpers.onClipboardTextObserved("Shopping list: milk, eggs", t0 + 5_000L));
        assertEquals(0, GboardWaveVHelpers.getLastSensitiveClipHashForTests());
        assertEquals(0L, GboardWaveVHelpers.getLastSensitiveClipTimeMsForTests());
        assertFalse(GboardWaveVHelpers.shouldClearPrimaryClipNow(otpHash, t0, otp));

        // scheduleSensitiveClipboardAutoExpire(null, ...) also resets state on non-sensitive text
        GboardWaveVHelpers.scheduleSensitiveClipboardAutoExpire(null, otp);
        assertEquals(otpHash, GboardWaveVHelpers.getLastSensitiveClipHashForTests());
        assertTrue(GboardWaveVHelpers.getLastSensitiveClipTimeMsForTests() > 0L);
        GboardWaveVHelpers.scheduleSensitiveClipboardAutoExpire(null, "Plain non-sensitive greeting");
        assertEquals(0, GboardWaveVHelpers.getLastSensitiveClipHashForTests());
        assertEquals(0L, GboardWaveVHelpers.getLastSensitiveClipTimeMsForTests());

        // Feature OFF never authorizes clear even with matching hash
        GboardWaveVHelpers.onClipboardTextObserved(otp, t0);
        GboardSettings.setFeatureEnabled(GboardPatchFeature.SENSITIVE_CLIPBOARD_AUTO_EXPIRE, false);
        assertFalse(GboardWaveVHelpers.shouldClearPrimaryClipNow(otpHash, t0, otp));
    }

    @Test
    public void hideStickerEmojiPromosAndVoiceFeedbackTelemetryOnAndOff() {
        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("enable_emoji_kitchen_promo_badge", Boolean.TRUE));
        assertTrue(GboardWaveVHelpers.isStickerEmojiPromoBadge("emoji_kitchen_promo_pill"));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.HIDE_STICKER_EMOJI_PROMOS, false);
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("enable_emoji_kitchen_promo_badge", Boolean.TRUE));
        assertFalse(GboardWaveVHelpers.isStickerEmojiPromoBadge("emoji_kitchen_promo_pill"));

        assertEquals(Boolean.FALSE, GboardFlagEngine.interceptFlag("enable_voice_feedback_prompt", Boolean.TRUE));
        assertTrue(GboardWaveVHelpers.shouldBlockVoiceFeedbackEvent("voice_donation_prompt"));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.BLOCK_VOICE_FEEDBACK_TELEMETRY, false);
        assertEquals(Boolean.TRUE, GboardFlagEngine.interceptFlag("enable_voice_feedback_prompt", Boolean.TRUE));
        assertFalse(GboardWaveVHelpers.shouldBlockVoiceFeedbackEvent("voice_donation_prompt"));
    }

    @Test
    public void customHapticDurationCapAndLandscapeSplitPrefGuardOnAndOff() {
        GboardWaveVHelpers.setHapticDurationCapMs(10);
        assertEquals(10, GboardWaveVHelpers.clampHapticDurationMs(35));
        assertEquals(10L, GboardWaveVHelpers.clampHapticDurationLong(25L));
        assertEquals(6L, GboardWaveVHelpers.clampHapticDurationLong(6L));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.CUSTOM_HAPTIC_DURATION_CAP, false);
        assertEquals(35, GboardWaveVHelpers.clampHapticDurationMs(35));
        assertEquals(25L, GboardWaveVHelpers.clampHapticDurationLong(25L));

        GboardWaveVHelpers.setPreferredLandscapeSplitMode(true);
        assertTrue(GboardWaveVHelpers.resolveLandscapeSplitState(true, false));
        // Portrait never overridden
        assertFalse(GboardWaveVHelpers.resolveLandscapeSplitState(false, false));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.LANDSCAPE_SPLIT_PREF_GUARD, false);
        assertFalse(GboardWaveVHelpers.resolveLandscapeSplitState(true, false));
    }

    @Test
    public void localShortcutBackupJsonAndGifCacheCapOnAndOff() throws Exception {
        assertTrue(GboardWaveVHelpers.addPersonalShortcut("addr", "123 Main St, Hanoi"));
        assertEquals("123 Main St, Hanoi", GboardWaveVHelpers.resolvePersonalShortcut("addr"));
        String json = GboardWaveVHelpers.exportShortcutsJson();
        assertTrue(json.contains("zaxor-gboard-shortcuts-v1"));
        assertTrue(GboardWaveVHelpers.removePersonalShortcut("addr"));
        assertNull(GboardWaveVHelpers.resolvePersonalShortcut("addr"));
        assertTrue(GboardWaveVHelpers.importShortcutsJson(json));
        assertEquals("123 Main St, Hanoi", GboardWaveVHelpers.resolvePersonalShortcut("addr"));

        GboardSettings.setFeatureEnabled(GboardPatchFeature.LOCAL_SHORTCUT_BACKUP_JSON, false);
        assertNull(GboardWaveVHelpers.resolvePersonalShortcut("addr"));
        assertEquals("{}", GboardWaveVHelpers.exportShortcutsJson());

        // GIF / Sticker cache cap ON: evicts oldest files above byte budget
        File cacheRoot = tmpFolder.newFolder("gb_cache");
        File gifDir = new File(cacheRoot, "gif_cache");
        assertTrue(gifDir.mkdirs());
        File oldFile = new File(gifDir, "old.gif");
        File newFile = new File(gifDir, "new.gif");
        try (FileOutputStream fos = new FileOutputStream(oldFile)) { fos.write(new byte[2048]); }
        assertTrue(oldFile.setLastModified(1_000_000L));
        try (FileOutputStream fos = new FileOutputStream(newFile)) { fos.write(new byte[2048]); }
        assertTrue(newFile.setLastModified(2_000_000L));

        long freed = GboardWaveVHelpers.enforceCacheCapBytes(cacheRoot, 2500L);
        assertEquals(2048L, freed);
        assertFalse(oldFile.exists());
        assertTrue(newFile.exists());

        GboardSettings.setFeatureEnabled(GboardPatchFeature.GIF_STICKER_CACHE_CAP, false);
        assertEquals(0L, GboardWaveVHelpers.computeBytesToEvict(500L * 1024L * 1024L));
        assertEquals(0L, GboardWaveVHelpers.enforceCacheCapBytes(cacheRoot, 100L));
    }

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> map = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(map); }
        @Override public String getString(String k, String d) { return map.containsKey(k) ? (String) map.get(k) : d; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> d) { return map.containsKey(k) ? (Set<String>) map.get(k) : d; }
        @Override public int getInt(String k, int d) { return map.containsKey(k) ? (Integer) map.get(k) : d; }
        @Override public long getLong(String k, long d) { return map.containsKey(k) ? (Long) map.get(k) : d; }
        @Override public float getFloat(String k, float d) { return map.containsKey(k) ? (Float) map.get(k) : d; }
        @Override public boolean getBoolean(String k, boolean d) { return map.containsKey(k) ? (Boolean) map.get(k) : d; }
        @Override public boolean contains(String k) { return map.containsKey(k); }
        @Override public Editor edit() { return new MemEditor(); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        private final class MemEditor implements Editor {
            private final Map<String, Object> pending = new HashMap<>();
            private boolean clear;
            @Override public Editor putString(String k, String v) { pending.put(k, v); return this; }
            @Override public Editor putStringSet(String k, Set<String> v) { pending.put(k, v); return this; }
            @Override public Editor putInt(String k, int v) { pending.put(k, v); return this; }
            @Override public Editor putLong(String k, long v) { pending.put(k, v); return this; }
            @Override public Editor putFloat(String k, float v) { pending.put(k, v); return this; }
            @Override public Editor putBoolean(String k, boolean v) { pending.put(k, v); return this; }
            @Override public Editor remove(String k) { pending.put(k, Collections.emptyMap()); return this; }
            @Override public Editor clear() { clear = true; return this; }
            @Override public boolean commit() {
                if (clear) map.clear();
                for (Map.Entry<String, Object> e : pending.entrySet()) {
                    if (e.getValue() == Collections.emptyMap()) map.remove(e.getKey());
                    else map.put(e.getKey(), e.getValue());
                }
                return true;
            }
            @Override public void apply() { commit(); }
        }
    }
}
