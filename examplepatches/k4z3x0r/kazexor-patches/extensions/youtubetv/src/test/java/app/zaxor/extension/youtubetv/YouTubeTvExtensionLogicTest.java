// extensions/youtubetv/src/test/java/app/zaxor/extension/youtubetv/YouTubeTvExtensionLogicTest.java
package app.zaxor.extension.youtubetv;

import android.content.SharedPreferences;
import android.view.KeyEvent;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.io.FileOutputStream;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public final class YouTubeTvExtensionLogicTest {

    private static final class InMemoryPrefs implements SharedPreferences {
        private final Map<String, Object> data = new HashMap<>();
        @Override public Map<String, ?> getAll() { return new HashMap<>(data); }
        @Override public String getString(String k, String d) { return data.containsKey(k) ? (String) data.get(k) : d; }
        @Override @SuppressWarnings("unchecked") public Set<String> getStringSet(String k, Set<String> d) { return data.containsKey(k) ? (Set<String>) data.get(k) : d; }
        @Override public int getInt(String k, int d) { return data.containsKey(k) ? (Integer) data.get(k) : d; }
        @Override public long getLong(String k, long d) { return data.containsKey(k) ? (Long) data.get(k) : d; }
        @Override public float getFloat(String k, float d) { return data.containsKey(k) ? (Float) data.get(k) : d; }
        @Override public boolean getBoolean(String k, boolean d) { return data.containsKey(k) ? (Boolean) data.get(k) : d; }
        @Override public boolean contains(String k) { return data.containsKey(k); }
        @Override public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
        @Override public Editor edit() {
            return new Editor() {
                private final Map<String, Object> staged = new HashMap<>();
                @Override public Editor putString(String k, String v) { staged.put(k, v); return this; }
                @Override public Editor putStringSet(String k, Set<String> v) { staged.put(k, v); return this; }
                @Override public Editor putInt(String k, int v) { staged.put(k, v); return this; }
                @Override public Editor putLong(String k, long v) { staged.put(k, v); return this; }
                @Override public Editor putFloat(String k, float v) { staged.put(k, v); return this; }
                @Override public Editor putBoolean(String k, boolean v) { staged.put(k, v); return this; }
                @Override public Editor remove(String k) { data.remove(k); return this; }
                @Override public Editor clear() { data.clear(); return this; }
                @Override public boolean commit() { data.putAll(staged); return true; }
                @Override public void apply() { commit(); }
            };
        }
    }

    @Rule public TemporaryFolder tmp = new TemporaryFolder();

    @Before public void setUp() {
        YouTubeTvCore.clearForTests();
        YouTubeTvWaveVHelpers.clearForTests();
        YouTubeTvCore.initForTests(new InMemoryPrefs());
        YouTubeTvWaveVHelpers.initForTests(new InMemoryPrefs());
    }
    @After public void tearDown() { YouTubeTvWaveVHelpers.clearForTests(); YouTubeTvCore.clearForTests(); }

    @Test
    public void featuresAndVolumeKeysAndJsConfig() {
        assertEquals(17, YouTubeTvCore.Feature.values().length);
        YouTubeTvCore.markApplied(YouTubeTvCore.Feature.FIX_VOLUME_KEYS.featureId);
        assertTrue(YouTubeTvCore.shouldInterceptVolumeKey(0x18));
        assertTrue(YouTubeTvCore.shouldInterceptVolumeKey(0x19));
        assertTrue(YouTubeTvCore.shouldInterceptVolumeKey(0xa4));
        assertFalse(YouTubeTvCore.shouldInterceptVolumeKey(0x04));

        YouTubeTvCore.markApplied(YouTubeTvCore.Feature.AD_BLOCK_SCRIPTS.featureId);
        String js = YouTubeTvCore.buildInjectedScript();
        assertTrue(js.contains("ad:true"));
        assertTrue(js.contains("adPlacements"));

        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.AD_BLOCK_SCRIPTS, false);
        String exported = YouTubeTvCore.exportJson();
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.AD_BLOCK_SCRIPTS, true);
        assertTrue(YouTubeTvCore.importJson(exported));
        assertFalse(YouTubeTvCore.isToggledOn(YouTubeTvCore.Feature.AD_BLOCK_SCRIPTS));
    }

    @Test
    public void waveVFeaturesToggleOnAndOffCleanly() throws Exception {
        for (YouTubeTvCore.Feature f : YouTubeTvCore.Feature.values()) {
            YouTubeTvCore.markApplied(f.featureId);
        }

        // 1. OLED burn-in pixel shift ON / OFF
        int[] shift = YouTubeTvWaveVHelpers.computePixelShiftPx(2L);
        assertEquals(2, shift[0]);
        assertEquals(2, shift[1]);
        assertTrue(YouTubeTvCore.buildInjectedScript().contains("oled:true"));
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.OLED_BURNIN_PIXEL_SHIFT, false);
        assertEquals(0, YouTubeTvWaveVHelpers.computePixelShiftPx(2L)[0]);

        // 2. Night audio dynamic compressor ON / OFF
        assertTrue(YouTubeTvWaveVHelpers.computeNightAudioGain(1.0f) < 0.85f);
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.NIGHT_AUDIO_DYNAMIC_COMPRESS, false);
        assertEquals(1.0f, YouTubeTvWaveVHelpers.computeNightAudioGain(1.0f), 0.001f);

        // 3. D-pad fast seek multiplier ON / OFF
        assertEquals(10, YouTubeTvWaveVHelpers.computeFastSeekSeconds(KeyEvent.KEYCODE_DPAD_RIGHT, 1_000L));
        assertEquals(20, YouTubeTvWaveVHelpers.computeFastSeekSeconds(KeyEvent.KEYCODE_DPAD_RIGHT, 1_300L));
        assertEquals(30, YouTubeTvWaveVHelpers.computeFastSeekSeconds(KeyEvent.KEYCODE_DPAD_RIGHT, 1_600L));
        assertEquals(60, YouTubeTvWaveVHelpers.computeFastSeekSeconds(KeyEvent.KEYCODE_DPAD_RIGHT, 1_900L));
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER, false);
        assertEquals(10, YouTubeTvWaveVHelpers.computeFastSeekSeconds(KeyEvent.KEYCODE_DPAD_RIGHT, 2_100L));

        // 4. High contrast TV captions ON / OFF
        assertTrue(YouTubeTvWaveVHelpers.getHighContrastCaptionCss().contains("rgba(0,0,0,0.88)"));
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.HIGH_CONTRAST_TV_CAPTIONS, false);
        assertEquals("", YouTubeTvWaveVHelpers.getHighContrastCaptionCss());

        // 5. Sleep timer TV fade-out ON / OFF
        YouTubeTvWaveVHelpers.armSleepTimerMinutes(10, 100_000L);
        assertEquals(1.0f, YouTubeTvWaveVHelpers.computeSleepFadeMultiplier(200_000L), 0.01f);
        assertEquals(0.5f, YouTubeTvWaveVHelpers.computeSleepFadeMultiplier(670_000L), 0.02f);
        assertTrue(YouTubeTvWaveVHelpers.isSleepTimerExpired(700_000L));
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.SLEEP_TIMER_TV_FADEOUT, false);
        assertEquals(1.0f, YouTubeTvWaveVHelpers.computeSleepFadeMultiplier(700_000L), 0.01f);
        assertFalse(YouTubeTvWaveVHelpers.isSleepTimerExpired(700_000L));

        // 6. Startup memory trim guard ON / OFF
        assertTrue(YouTubeTvWaveVHelpers.shouldTrimOnStartup(200_000_000L, 256_000_000L));
        File dir = tmp.newFolder("tv_cache");
        File f1 = new File(dir, "old.bin");
        File f2 = new File(dir, "new.bin");
        try (FileOutputStream fos = new FileOutputStream(f1)) { fos.write(new byte[4096]); }
        assertTrue(f1.setLastModified(1_000_000L));
        try (FileOutputStream fos = new FileOutputStream(f2)) { fos.write(new byte[4096]); }
        assertTrue(f2.setLastModified(2_000_000L));
        assertEquals(4096L, YouTubeTvWaveVHelpers.enforceStartupCacheCapBytes(dir, 5000L));
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.STARTUP_MEMORY_TRIM_GUARD, false);
        assertFalse(YouTubeTvWaveVHelpers.shouldTrimOnStartup(100_000_000L, 256_000_000L));
        assertEquals(0L, YouTubeTvWaveVHelpers.enforceStartupCacheCapBytes(dir, 100L));
    }

    @Test
    public void reversibleDomCleanupFastSeekAndBackgroundTrimWork() throws Exception {
        for (YouTubeTvCore.Feature f : YouTubeTvCore.Feature.values()) {
            YouTubeTvCore.markApplied(f.featureId);
        }

        // Fast seek key handler & native onRemoteKey expose fastSeekSeconds in JS
        YouTubeTvWaveVHelpers.onRemoteKey(KeyEvent.KEYCODE_DPAD_RIGHT);
        YouTubeTvWaveVHelpers.onRemoteKey(KeyEvent.KEYCODE_DPAD_RIGHT);
        assertEquals(20, YouTubeTvWaveVHelpers.getLastFastSeekSeconds());
        String jsOn = YouTubeTvCore.buildInjectedScript();
        assertTrue(jsOn.contains("fastSeek:true"));
        assertTrue(jsOn.contains("fastSeekSeconds:20"));
        assertTrue(jsOn.contains("v.currentTime="));
        assertTrue(jsOn.contains("zaxor-hc-cap"));
        assertTrue(jsOn.contains("document.body.style.transform='translate("));
        // Wave V snippet must precede one-time __zaxorTvInstalled guard so re-injection updates DOM
        assertTrue(jsOn.indexOf("window.__zaxorTvV=") < jsOn.indexOf("if(window.__zaxorTvInstalled)return;"));

        // Toggling features OFF emits explicit reversible DOM cleanup
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.HIGH_CONTRAST_TV_CAPTIONS, false);
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.OLED_BURNIN_PIXEL_SHIFT, false);
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.NIGHT_AUDIO_DYNAMIC_COMPRESS, false);
        YouTubeTvCore.setEnabled(YouTubeTvCore.Feature.DPAD_FAST_SEEK_MULTIPLIER, false);
        String jsOff = YouTubeTvWaveVHelpers.buildWaveVJsSnippet();
        assertTrue(jsOff.contains("getElementById('zaxor-hc-cap');if(st)st.remove()"));
        assertTrue(jsOff.contains("document.body.style.transform=''"));
        assertTrue(jsOff.contains("document.body.style.transformOrigin=''"));
        assertTrue(jsOff.contains("removeEventListener('keydown',window.__zaxorFastSeekKeyHandler"));
        assertTrue(jsOff.contains("clearInterval(window.__zaxorOledTimer)"));
        assertTrue(jsOff.contains("clearInterval(window.__zaxorNightAudioTimer)"));
        assertEquals(10, YouTubeTvWaveVHelpers.getLastFastSeekSeconds());

        // Sleep timer arm -> remaining -> tick expiry -> cancel & HUD cleanup
        YouTubeTvWaveVHelpers.armSleepTimerMinutes(10, 500_000L);
        assertTrue(YouTubeTvWaveVHelpers.isSleepTimerArmed());
        assertEquals(600L, YouTubeTvWaveVHelpers.getSleepRemainingSeconds(500_000L));
        assertFalse(YouTubeTvWaveVHelpers.onSleepTimerTick(800_000L));
        assertTrue(YouTubeTvWaveVHelpers.onSleepTimerTick(1_100_000L));
        assertFalse(YouTubeTvWaveVHelpers.isSleepTimerArmed());
        assertTrue(YouTubeTvWaveVHelpers.buildWaveVJsSnippet().contains("getElementById('zaxor-sleep-hud');if(sh)sh.remove()"));

        // Background cache trim runs asynchronously and frees stale files
        File bgDir = tmp.newFolder("tv_bg_cache");
        File stale = new File(bgDir, "stale.bin");
        File fresh = new File(bgDir, "fresh.bin");
        try (FileOutputStream fos = new FileOutputStream(stale)) { fos.write(new byte[4096]); }
        assertTrue(stale.setLastModified(1_000_000L));
        try (FileOutputStream fos = new FileOutputStream(fresh)) { fos.write(new byte[4096]); }
        assertTrue(fresh.setLastModified(2_000_000L));
        assertTrue(YouTubeTvWaveVHelpers.scheduleBackgroundCacheTrim(bgDir, 5000L));
        long deadline = System.currentTimeMillis() + 3_000L;
        while ((stale.exists() || YouTubeTvWaveVHelpers.isCacheTrimRunning()) && System.currentTimeMillis() < deadline) {
            Thread.sleep(15L);
        }
        assertFalse(stale.exists());
        assertTrue(fresh.exists());
    }
}
