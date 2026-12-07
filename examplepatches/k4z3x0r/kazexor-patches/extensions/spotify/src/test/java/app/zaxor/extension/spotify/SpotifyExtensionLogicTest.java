// extensions/spotify/src/test/java/app/zaxor/extension/spotify/SpotifyExtensionLogicTest.java
// Java / JUnit 4 / Comprehensive JVM unit tests for Spotify X0R extension logic

package app.zaxor.extension.spotify;

import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;

import app.zaxor.extension.spotify.playback.SpotifyAudioStudio;
import app.zaxor.extension.spotify.playback.SpotifyEsperanto;
import app.zaxor.extension.spotify.playback.SpotifyPlaybackExtras;
import app.zaxor.extension.spotify.playback.SpotifyPlayerBridge;
import app.zaxor.extension.spotify.playback.SpotifyShufflePlus;
import app.zaxor.extension.spotify.playback.SpotifySleepTimer;
import app.zaxor.extension.spotify.playback.SpotifyWire;
import app.zaxor.extension.spotify.ui.SpotifyAppLock;
import app.zaxor.extension.spotify.ui.SpotifyFontManager;
import app.zaxor.extension.spotify.ui.SpotifyMediaFilter;
import app.zaxor.extension.spotify.ui.SpotifyPlayerTheme;
import app.zaxor.extension.spotify.ui.SpotifyUrlCleaner;

import static org.junit.Assert.*;

public class SpotifyExtensionLogicTest {

    @Before
    public void reset() {
        SpotifySettings.clearForTests();
        SpotifyAppLock.resetStateForTests();
        SpotifyPlaybackExtras.clearAbLoop();
        SpotifyLogger.clear();
    }

    @Test
    public void featureRegistry_has43UniqueBilingualFeaturesAndNoKeyCollisions() {
        SpotifyPatchFeature[] all = SpotifyPatchFeature.values();
        assertEquals(43, all.length);
        Set<String> ids = new HashSet<>();
        Set<String> keys = new HashSet<>();
        Set<String> extraKeys = SpotifySettings.exportableExtraKeys();
        for (SpotifyPatchFeature f : all) {
            assertTrue("Duplicate id: " + f.id, ids.add(f.id));
            assertTrue("Duplicate prefKey: " + f.prefKey, keys.add(f.prefKey));
            assertFalse("Feature prefKey collides with extra setting key: " + f.prefKey, extraKeys.contains(f.prefKey));
            assertFalse(f.titleEn.trim().isEmpty());
            assertFalse(f.titleVi.trim().isEmpty());
            assertFalse(f.descEn.trim().isEmpty());
            assertFalse(f.descVi.trim().isEmpty());
            assertSame(f, SpotifyPatchFeature.byId(f.id));
        }
    }

    @Test
    public void settings_masterPause_safeMode_andJsonBackupRoundTrip() {
        SpotifySettings.markApplied("shuffle_plus");
        SpotifySettings.markApplied("sanitize_sharing_links");
        SpotifySettings.markApplied("orientation_car_mode");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.ORIENTATION_CAR_MODE, true);
        SpotifySettings.setOrientationMode(2);
        assertTrue("Orientation feature switch and mode int must not collide", SpotifySettings.isActive("orientation_car_mode"));
        assertEquals(2, SpotifySettings.getOrientationMode());
        SpotifySettings.setLanguage("vi");
        SpotifySettings.setEqPreset(3);
        SpotifySettings.setBassStrength(650);
        SpotifySettings.setLoudnessMb(800);
        SpotifySettings.setShuffleCooldownHours(48);
        SpotifySettings.setPlayerPaletteIndex(4);
        SpotifyAppLock.setPin("1234");
        String storedPin = SpotifySettings.getString(SpotifySettings.KEY_APP_LOCK_PIN, "");
        assertTrue("PIN must use salted PBKDF2 format", storedPin.startsWith("pbkdf2$100000$"));

        assertTrue(SpotifySettings.isActive("shuffle_plus"));
        SpotifySettings.setMasterPaused(true);
        assertFalse(SpotifySettings.isActive("shuffle_plus"));
        SpotifySettings.markApplied("biometric_app_lock");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK, true);
        assertTrue("Biometric App Lock must remain immune to Master Pause",
                SpotifySettings.isSecurityFeatureActive("biometric_app_lock"));
        SpotifySettings.setMasterPaused(false);
        SpotifySettings.setSafeModeActive(true);
        assertFalse(SpotifySettings.isActive("shuffle_plus"));
        SpotifySettings.setSafeModeActive(false);
        assertTrue(SpotifySettings.isActive("shuffle_plus"));

        String json = SpotifySettings.exportJson();
        assertTrue(json.contains("zaxor-spotify-settings-v1"));
        assertFalse("PIN must never be exported in JSON backup", json.contains("sp_app_lock_pin"));
        assertFalse("PIN hash must never leak in JSON backup", json.contains(storedPin));

        SpotifySettings.resetAll();
        assertEquals("auto", SpotifySettings.getLanguage());
        assertEquals(0, SpotifySettings.getEqPreset());
        assertTrue("resetAll must preserve configured App Lock PIN", SpotifyAppLock.hasPinConfigured());
        assertTrue("resetAll must keep PIN verifiable", SpotifyAppLock.verifyPin("1234"));
        SpotifyAppLock.setPin("");

        int restored = SpotifySettings.importJson(json);
        assertTrue("Expected >= 40 restored keys, got " + restored, restored >= 40);
        assertEquals("vi", SpotifySettings.getLanguage());
        assertEquals(3, SpotifySettings.getEqPreset());
        assertEquals(650, SpotifySettings.getBassStrength());
        assertEquals(800, SpotifySettings.getLoudnessMb());
        assertEquals(48, SpotifySettings.getShuffleCooldownHours());
        assertEquals(4, SpotifySettings.getPlayerPaletteIndex());
        assertTrue("Orientation feature toggle must round-trip cleanly", SpotifySettings.isActive("orientation_car_mode"));
        assertEquals("Orientation mode int must round-trip cleanly", 2, SpotifySettings.getOrientationMode());

        // Oversized JSON payload must be rejected before parsing
        char[] huge = new char[600_000];
        Arrays.fill(huge, ' ');
        assertEquals(-1, SpotifySettings.importJson(new String(huge)));

        // Corrupted / invalid JSON must fail cleanly without throwing
        assertEquals(-1, SpotifySettings.importJson("{not valid json"));
        assertEquals(-1, SpotifySettings.importJson("{\"schema\":\"wrong\"}"));

        // Type-confused & out-of-range JSON values must be rejected or clamped safely
        String hostile = "{\"schema\":\"zaxor-spotify-settings-v1\",\"settings\":{"
                + "\"sp_eq_preset\":\"bad_string\","
                + "\"sp_language\":12345,"
                + "\"sp_shake_action\":\"rm -rf /\","
                + "\"sp_bass_strength\":99999,"
                + "\"sp_app_lock_pin\":\"injected\","
                + "\"sp_shuffle_plus\":\"not_bool\"}}";
        int appliedHostile = SpotifySettings.importJson(hostile);
        assertEquals("Only clamped bass_strength should import from hostile payload", 1, appliedHostile);
        assertEquals(1000, SpotifySettings.getBassStrength());
        assertEquals("vi", SpotifySettings.getLanguage());
        assertEquals("next", SpotifySettings.getShakeAction());
        assertFalse(SpotifyAppLock.hasPinConfigured());
    }

    @Test
    public void i18n_diacriticFreeVietnameseSearch() {
        assertEquals("xao tron ngau nhien", SpotifyI18n.foldForSearch("Xáo trộn ngẫu nhiên"));
        assertEquals("dong ho hen gio tat nhac", SpotifyI18n.foldForSearch("Đồng hồ hẹn giờ tắt nhạc"));
        assertEquals("den tuyen amoled", SpotifyI18n.foldForSearch("Đen tuyền AMOLED"));
    }

    @Test
    public void urlCleaner_stripsTrackingParamsPreservingTimestampAndFragments() {
        String dirty = "https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=abc123&utm_source=copy-link&t=42#top";
        assertEquals("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?t=42#top",
                SpotifyUrlCleaner.sanitizeUrl(dirty));

        String shareMsg = "Check out this song https://open.spotify.com/track/123?si=deadbeef&fbclid=xyz now!";
        assertEquals("Check out this song https://open.spotify.com/track/123 now!",
                SpotifyUrlCleaner.sanitizeText(shareMsg));

        // Non-Spotify URLs stay untouched
        String other = "https://example.com/watch?si=keep&utm_source=keep";
        assertEquals(other, SpotifyUrlCleaner.sanitizeUrl(other));

        // Live toggle off restores original URL untouched
        SpotifySettings.markApplied("sanitize_sharing_links");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SANITIZE_SHARING_LINKS, false);
        assertEquals(dirty, SpotifyUrlCleaner.onShareUrl(dirty));
    }

    @Test
    public void esperanto_wireCodecAndPlayerStateParsing() throws Exception {
        SpotifyWire.Writer track = new SpotifyWire.Writer();
        track.string(1, "spotify:track:test123");
        track.string(2, "uid-99");
        SpotifyWire.Writer m1 = new SpotifyWire.Writer();
        m1.string(1, "title"); m1.string(2, "Midnight City");
        track.message(3, m1);
        SpotifyWire.Writer m2 = new SpotifyWire.Writer();
        m2.string(1, "artist_name"); m2.string(2, "M83");
        track.message(3, m2);
        SpotifyWire.Writer m3 = new SpotifyWire.Writer();
        m3.string(1, "artist_uri"); m3.string(2, "spotify:artist:m83");
        track.message(3, m3);
        SpotifyWire.Writer m4 = new SpotifyWire.Writer();
        m4.string(1, "is_explicit"); m4.string(2, "true");
        track.message(3, m4);
        SpotifyWire.Writer m5 = new SpotifyWire.Writer();
        m5.string(1, "media.type"); m5.string(2, "audio");
        track.message(3, m5);

        SpotifyWire.Writer provided = new SpotifyWire.Writer();
        provided.message(1, track);
        SpotifyWire.Writer opts = new SpotifyWire.Writer();
        opts.bool(3, true);
        SpotifyWire.Writer root = new SpotifyWire.Writer();
        root.string(2, "spotify:playlist:abc");
        root.message(7, provided);
        root.varint(10, 45_000L);
        root.varint(11, 240_000L);
        root.bool(13, false);
        root.message(18, opts);
        root.string(25, "rev-7");

        SpotifyEsperanto.PlayerState st = SpotifyEsperanto.parseState(root.toByteArray());
        assertEquals("spotify:playlist:abc", st.contextUri);
        assertEquals("spotify:track:test123", st.trackUri);
        assertEquals("uid-99", st.trackUid);
        assertEquals("Midnight City", st.trackTitle);
        assertEquals("M83", st.artistName);
        assertEquals(1, st.artistUris.size());
        assertEquals("spotify:artist:m83", st.artistUris.get(0));
        assertTrue(st.explicit);
        assertFalse(st.advertisement);
        assertTrue(st.repeatingTrack);
        assertEquals(45_000L, st.positionMs);
        assertEquals(240_000L, st.durationMs);
        assertEquals("rev-7", st.queueRevision);
    }

    @Test
    public void shufflePlus_fisherYatesAndRecentCooldownOrdering() {
        List<String> uris = new ArrayList<>(Arrays.asList("t1", "t2", "t3", "t4", "t5", "t6"));
        SpotifyShufflePlus.fisherYates(uris, new Random(42L));
        assertEquals(6, new HashSet<>(uris).size());

        long now = 10_000_000_000L;
        Map<String, Long> played = new HashMap<>();
        played.put("t2", now - 2 * 3_600_000L);   // played 2h ago (recent)
        played.put("t5", now - 48 * 3_600_000L);  // played 48h ago (stale)
        List<String> ordered = SpotifyShufflePlus.applyRecentCooldown(
                Arrays.asList("t1", "t2", "t3", "t4", "t5"), played, now, 24);
        assertEquals("t2", ordered.get(ordered.size() - 1));
        assertEquals(Arrays.asList("t1", "t3", "t4", "t5", "t2"), ordered);
    }

    @Test
    public void audioStudio_sleepTimer_abLoop_playerTheme_andMediaFilter() {
        short gain = SpotifyAudioStudio.computeBandGainMb(2, 0, 10, (short) -1200, (short) 1200);
        assertEquals(550, gain);
        assertEquals("30 phút", SpotifySleepTimer.formatMinutes(30, true));
        assertEquals("1h 30m", SpotifySleepTimer.formatMinutes(90, false));

        SpotifySettings.markApplied("ab_loop");
        SpotifyPlaybackExtras.setLoopPointA(10_000L);
        assertTrue(SpotifyPlaybackExtras.setLoopPointB(25_000L));
        assertFalse(SpotifyPlaybackExtras.shouldLoopSeek(20_000L));
        assertTrue(SpotifyPlaybackExtras.shouldLoopSeek(25_100L));
        SpotifyPlaybackExtras.clearAbLoop();
        assertFalse(SpotifyPlaybackExtras.isAbLoopActive());

        SpotifySettings.markApplied("dark_amoled_player");
        SpotifySettings.setPlayerPaletteIndex(0);
        assertEquals(0xFF000000, SpotifyPlayerTheme.transformPlayerColor(0xFF445566));
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.DARK_AMOLED_PLAYER, false);
        assertEquals(0xFF445566, SpotifyPlayerTheme.transformPlayerColor(0xFF445566));

        assertTrue(SpotifyMediaFilter.isVideoMime("video/avc"));
        assertFalse(SpotifyMediaFilter.isVideoMime("audio/mp4a-latm"));
    }

    @Test
    public void appLock_saltedPbkdf2BackoffLockProtectionAndCarAllowlist() {
        assertFalse("Empty PIN store must fail closed", SpotifyAppLock.verifyPin(""));
        String h1 = SpotifyAppLock.hashPin("2580");
        String h2 = SpotifyAppLock.hashPin("2580");
        assertNotNull(h1);
        assertNotNull(h2);
        assertNotEquals("Salted PBKDF2 hashes must differ per call", h1, h2);
        assertTrue(SpotifyAppLock.verifyAgainstStoredHash("2580", h1));
        assertTrue(SpotifyAppLock.verifyAgainstStoredHash("2580", h2));
        assertFalse(SpotifyAppLock.verifyAgainstStoredHash("0000", h1));

        // Lockout prevention: canAuthenticate requires a configured PIN when no device lock exists
        assertFalse("Without PIN or device auth, canAuthenticate must fail closed", SpotifyAppLock.canAuthenticate(null));
        SpotifyAppLock.setPin("2580");
        assertTrue("Configured backup PIN satisfies canAuthenticate", SpotifyAppLock.canAuthenticate(null));
        assertTrue(SpotifyAppLock.hasPinConfigured());
        assertTrue(SpotifyAppLock.verifyPin("2580"));
        assertFalse(SpotifyAppLock.verifyPin("0000"));

        // Exponential lockout after 5 failures
        assertEquals(0L, SpotifyAppLock.computeLockoutDurationMs(4));
        assertEquals(30_000L, SpotifyAppLock.computeLockoutDurationMs(5));
        assertEquals(60_000L, SpotifyAppLock.computeLockoutDurationMs(6));
        assertEquals(15 * 60_000L, SpotifyAppLock.computeLockoutDurationMs(20));

        // Active App Lock cannot be silently disabled via JSON import or resetAll
        SpotifySettings.markApplied("biometric_app_lock");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK, true);
        SpotifySettings.importJson("{\"schema\":\"zaxor-spotify-settings-v1\",\"settings\":{\"sp_biometric_lock\":false,\"sp_master_paused\":true}}");
        assertTrue("JSON import must not disable active App Lock", SpotifyAppLock.isLockEnabled());
        assertFalse("JSON import must not engage Master Pause over active App Lock", SpotifySettings.isMasterPaused());

        SpotifySettings.resetAll();
        assertTrue("resetAll must preserve active App Lock", SpotifyAppLock.isLockEnabled());
        assertTrue("resetAll must preserve PIN", SpotifyAppLock.hasPinConfigured());

        // Font magic validation
        assertTrue(SpotifyFontManager.isValidFontMagic(new byte[]{0x00, 0x01, 0x00, 0x00}));
        assertTrue(SpotifyFontManager.isValidFontMagic(new byte[]{'O', 'T', 'T', 'O'}));
        assertTrue(SpotifyFontManager.isValidFontMagic(new byte[]{'t', 't', 'c', 'f'}));
        assertFalse(SpotifyFontManager.isValidFontMagic(new byte[]{'P', 'K', 0x03, 0x04}));
        assertFalse(SpotifyFontManager.isValidFontMagic(new byte[]{0x7F, 'E', 'L', 'F'}));

        // Android Auto scoped car-host allowlist must be ACTIVE immediately upon markApplied (without manual toggle)
        SpotifySettings.markApplied("android_auto_support");
        assertTrue("Opted-in Android Auto support must default active once patched",
                SpotifyRuntime.isAndroidAutoSupportActive());
        assertTrue(SpotifyRuntime.isAllowedCarCaller("com.google.android.projection.gearhead"));
        assertTrue(SpotifyRuntime.isAllowedCarCaller("com.google.android.apps.auto.dhu"));
        assertFalse("Arbitrary third-party apps must NOT access Spotify MediaBrowser",
                SpotifyRuntime.isAllowedCarCaller("com.evil.spyware"));

        SpotifyAppLock.setPin("");
        assertFalse(SpotifyAppLock.hasPinConfigured());
    }

    /** Strict ProtobufArrayList stub enforcing mutableCopyWithCapacity(cap >= size) invariant. */
    public static final class StrictProtobufListStub<E> extends ArrayList<E> {
        public StrictProtobufListStub(List<E> items) {
            super(items);
        }

        public StrictProtobufListStub<E> mutableCopyWithCapacity(int capacity) {
            if (capacity < size()) {
                throw new IllegalArgumentException("capacity (" + capacity + ") < size (" + size() + ")");
            }
            return new StrictProtobufListStub<>(this);
        }
    }

    /** Uncopyable custom List subtype verifying fail-open never returns plain ArrayList (no ClassCastException). */
    public static final class UncopyableListStub<E> extends ArrayList<E> {
        public UncopyableListStub(List<E> items) {
            super(items);
        }
    }

    @Test
    public void playerTheme_filterHomeSections_strictProtobufListAndFailOpen() {
        SpotifySettings.markApplied("hide_podcasts_filter");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_PODCASTS_FILTER, true);

        StrictProtobufListStub<String> proto = new StrictProtobufListStub<>(
                Arrays.asList("music_shelf_1", "podcast_recommendations", "brand_ad_slot", "music_shelf_2"));
        List<?> filtered = SpotifyPlayerTheme.filterHomeSections(proto);
        assertTrue("Must preserve StrictProtobufListStub subtype", filtered instanceof StrictProtobufListStub);
        assertEquals(Arrays.asList("music_shelf_1", "brand_ad_slot", "music_shelf_2"), filtered);

        UncopyableListStub<String> uncopyable = new UncopyableListStub<>(
                Arrays.asList("music_shelf_1", "podcast_recommendations"));
        List<?> failOpen = SpotifyPlayerTheme.filterHomeSections(uncopyable);
        assertSame("Uncopyable List subinterface must fail open returning original instance", uncopyable, failOpen);
    }

    @Test
    public void esperanto_livePositionExtrapolation_and_packageInfoSpoofScoping() {
        SpotifyEsperanto.PlayerState st = new SpotifyEsperanto.PlayerState();
        st.positionMs = 10_000L;
        st.durationMs = 30_000L;
        st.parsedAtMonoMs = 1_000L;
        st.paused = false;
        assertEquals(15_000L, st.currentPositionMs(6_000L));
        assertEquals(30_000L, st.currentPositionMs(99_000L));
        st.paused = true;
        assertEquals(10_000L, st.currentPositionMs(6_000L));

        SpotifySettings.applyPatchDefault("sp_real_version_code=140846995");
        android.content.pm.PackageInfo own = new android.content.pm.PackageInfo();
        own.packageName = "com.spotify.music";
        own.versionCode = Integer.MAX_VALUE;
        assertEquals(140846995, SpotifyRuntime.getSpoofedVersionCode(own));
        android.content.pm.PackageInfo normal = new android.content.pm.PackageInfo();
        normal.packageName = "com.google.android.gms";
        normal.versionCode = 240012345;
        assertEquals(240012345, SpotifyRuntime.getSpoofedVersionCode(normal));
    }

    @Test
    public void wave2_canonicalCleanLink_and_nativeRemoteConfigGates() {
        assertEquals("https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT",
                SpotifyUrlCleaner.buildCanonicalSpotifyUrl("spotify:track:4cOdK2wGLETKBW3PvgPWqT"));
        assertEquals("https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M",
                SpotifyUrlCleaner.buildCanonicalSpotifyUrl("spotify:playlist:37i9dQZF1DXcBWIGoYBM5M"));
        assertEquals("https://open.spotify.com/playlist/37i9dQZF1DXcBWIGoYBM5M",
                SpotifyUrlCleaner.buildCanonicalSpotifyUrl("spotify:user:spotify:playlist:37i9dQZF1DXcBWIGoYBM5M"));
        assertNull(SpotifyUrlCleaner.buildCanonicalSpotifyUrl("spotify:local:foo"));
        assertNull(SpotifyUrlCleaner.buildCanonicalSpotifyUrl("spotify:track:abc?si=evil"));
        assertNull(SpotifyUrlCleaner.buildCanonicalSpotifyUrl("spotify:track:abc:extra"));

        // Icon/symbol font exclusion prevents glyph/tofu corruption in Custom Font Studio
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyFontManager.isIconOrSymbolFontName("fonts/spoticon.ttf"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyFontManager.isIconOrSymbolFontName("encore_icons_24"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyFontManager.isIconOrSymbolFontName("material_symbols_outlined"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyFontManager.isIconOrSymbolFontName("NotoColorEmoji"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyFontManager.isIconOrSymbolFontName("fonts/CircularSp-Bold.otf"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyFontManager.isIconOrSymbolFontName(null));

        // Master Pause keeps biometric_app_lock active and accurately reflected in badge count
        SpotifySettings.markApplied("biometric_app_lock");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK, true);
        SpotifySettings.setMasterPaused(true);
        assertEquals(1, SpotifySettings.getEnabledAppliedFeatureCount());
        SpotifySettings.setMasterPaused(false);

        SpotifySettings.markApplied("audio_only_mode");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.AUDIO_ONLY_MODE, true);
        assertFalse(SpotifyRuntime.shouldAllowCanvasVideo(true));

        SpotifySettings.markApplied("hide_create_button");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CREATE_BUTTON, true);
        assertFalse(SpotifyRuntime.shouldShowCreateButton(true));

        SpotifySettings.markApplied("lyrics_studio_comfort");
        assertTrue(SpotifyRuntime.shouldEnableLyricsTrackSwipe(false));

        SpotifySettings.markApplied("hide_concerts_promos");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CONCERTS_PROMOS, true);
        assertFalse(SpotifyRuntime.shouldShowConcertsPromos(true));
    }

    @Test
    public void wave2_shareIntentPutExtra_sanitizesOnlyExtraText() {
        SpotifySettings.markApplied("sanitize_sharing_links");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SANITIZE_SHARING_LINKS, true);
        final java.util.Map<String, Object> captured = new java.util.HashMap<>();
        android.content.Intent intent = new android.content.Intent() {
            @Override public android.content.Intent putExtra(String name, String value) {
                captured.put(name, value);
                return this;
            }
            @Override public android.content.Intent putExtra(String name, CharSequence value) {
                captured.put(name, value);
                return this;
            }
        };
        String dirty = "Listen now https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT?si=deadbeef&utm_source=copy";
        SpotifyUrlCleaner.putExtra(intent, android.content.Intent.EXTRA_TEXT, dirty);
        SpotifyUrlCleaner.putExtra(intent, android.content.Intent.EXTRA_SUBJECT, dirty);
        assertEquals("Listen now https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT",
                captured.get(android.content.Intent.EXTRA_TEXT));
        assertEquals(dirty, captured.get(android.content.Intent.EXTRA_SUBJECT));

        // CharSequence overload preserves non-String CharSequence when no tracking params were present
        StringBuilder cleanCs = new StringBuilder("No tracking https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT");
        SpotifyUrlCleaner.putExtra(intent, android.content.Intent.EXTRA_TEXT, (CharSequence) cleanCs);
        assertSame(cleanCs, captured.get(android.content.Intent.EXTRA_TEXT));

        // CharSequence overload cleans tracking params when present
        StringBuilder dirtyCs = new StringBuilder(dirty);
        SpotifyUrlCleaner.putExtra(intent, android.content.Intent.EXTRA_TEXT, (CharSequence) dirtyCs);
        assertEquals("Listen now https://open.spotify.com/track/4cOdK2wGLETKBW3PvgPWqT",
                captured.get(android.content.Intent.EXTRA_TEXT));
    }

    @Test
    public void pendingOpenSettings_survivesTrampolineWithinTtlAndConsumesOnce() {
        // Fresh state has no pending open request
        assertFalse(SpotifyRuntime.consumePendingOpenSettings(1_000L));

        // Marked in MainActivity.onCreate -> consumed by LoginActivity.onResume within 10s TTL
        SpotifyRuntime.markPendingOpenSettings(5_000L);
        assertTrue(SpotifyRuntime.consumePendingOpenSettings(9_500L));
        // Second consumption must return false (single-shot)
        assertFalse(SpotifyRuntime.consumePendingOpenSettings(9_600L));

        // Expired after 10s TTL must return false and clear state
        SpotifyRuntime.markPendingOpenSettings(20_000L);
        assertFalse(SpotifyRuntime.consumePendingOpenSettings(30_001L));
        assertFalse(SpotifyRuntime.consumePendingOpenSettings(25_000L));
    }
}
