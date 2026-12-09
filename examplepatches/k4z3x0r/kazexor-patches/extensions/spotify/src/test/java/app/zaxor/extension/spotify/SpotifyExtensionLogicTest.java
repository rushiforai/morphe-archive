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
        app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.clearForTests();
        app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.resetExposure();
        app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.resetForTests();
        SpotifyLogger.clear();
    }

    @Test
    public void featureRegistry_has68UniqueBilingualFeaturesAndNoKeyCollisions() {
        SpotifyPatchFeature[] all = SpotifyPatchFeature.values();
        assertEquals(68, all.length);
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
        root.bool(13, true); // real Spotify is_playing=true, field 14 (is_paused) omitted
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
        assertFalse("Field 13 is_playing=true must NOT set paused=true", st.paused);
        assertTrue(st.repeatingTrack);
        assertEquals(45_000L, st.positionMs);
        assertEquals(240_000L, st.durationMs);
        assertEquals("rev-7", st.queueRevision);

        // Verify field 14 explicitly sets paused=true
        root.bool(14, true);
        SpotifyEsperanto.PlayerState pausedSt = SpotifyEsperanto.parseState(root.toByteArray());
        assertTrue("Field 14 is_paused=true must set paused=true", pausedSt.paused);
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

    @Test
    public void waveF_pillPersistenceCarRootGateAndSafeModeBiometricImmunity() {
        // Floating pill X/Y persistence clamps and round-trips through backup JSON
        SpotifySettings.setPillXPct(88);
        SpotifySettings.setPillYPct(35);
        assertEquals(88, SpotifySettings.getPillXPct());
        assertEquals(35, SpotifySettings.getPillYPct());
        String exported = SpotifySettings.exportJson();
        SpotifySettings.setPillXPct(10);
        SpotifySettings.setPillYPct(10);
        assertTrue(SpotifySettings.importJson(exported) > 0);
        assertEquals(88, SpotifySettings.getPillXPct());
        assertEquals(35, SpotifySettings.getPillYPct());

        // Android Auto root gate respects runtime toggle
        SpotifySettings.markApplied("android_auto_support");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.ANDROID_AUTO_SUPPORT, true);
        assertTrue(SpotifyRuntime.filterCarMediaBrowserRootAllowed(false));
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.ANDROID_AUTO_SUPPORT, false);
        assertFalse(SpotifyRuntime.filterCarMediaBrowserRootAllowed(false));
        assertTrue(SpotifyRuntime.filterCarMediaBrowserRootAllowed(true));

        // Biometric App Lock remains immune to Safe Mode
        SpotifySettings.markApplied("biometric_app_lock");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK, true);
        SpotifySettings.setSafeModeActive(true);
        assertTrue("Biometric App Lock must stay enforced in Safe Mode",
                SpotifySettings.isSecurityFeatureActive("biometric_app_lock"));
        SpotifySettings.setSafeModeActive(false);

        // Wave G: App Lock grace timeout evaluation, unconditional backup exclusion & wall-clock rollback clamp
        assertTrue(SpotifyAppLock.shouldRequireUnlock(false, 0L, 1000L, 60));
        assertFalse(SpotifyAppLock.shouldRequireUnlock(true, 10_000L, 35_000L, 60));
        assertTrue(SpotifyAppLock.shouldRequireUnlock(true, 10_000L, 70_000L, 60));
        assertTrue(SpotifyAppLock.shouldRequireUnlock(true, 10_000L, 10_001L, 0));
        SpotifySettings.setAppLockGraceSec(120);
        assertEquals(120, SpotifySettings.getAppLockGraceSec());
        String exportedSec = SpotifySettings.exportJson();
        assertFalse("Grace timeout must NEVER export in JSON backup", exportedSec.contains(SpotifySettings.KEY_APP_LOCK_GRACE_SEC));
        assertFalse("App Lock toggle must NEVER export in JSON backup", exportedSec.contains(SpotifyPatchFeature.BIOMETRIC_APP_LOCK.prefKey));
        assertFalse("Master Pause must NEVER export in JSON backup", exportedSec.contains(SpotifySettings.KEY_PAUSED));
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.BIOMETRIC_APP_LOCK, false);
        SpotifySettings.setMasterPaused(false);
        assertEquals("Unconditional exclusion must reject sp_biometric_lock and sp_master_paused even when lock is OFF",
                0, SpotifySettings.importJson("{\"schema\":\"zaxor-spotify-settings-v1\",\"settings\":{\"sp_biometric_lock\":true,\"sp_master_paused\":true}}"));
        assertFalse(SpotifySettings.isMasterPaused());
        SpotifySettings.putString(SpotifySettings.KEY_APP_LOCK_LOCKOUT_UNTIL, String.valueOf(1_000_000L + 99_999_999L));
        assertTrue("Extreme wall-clock rollback must be clamped to MAX_LOCKOUT_MS",
                SpotifyAppLock.remainingLockoutMs(1_000_000L) <= 15 * 60_000L);
        SpotifyAppLock.resetFailedAttempts();
        // Verify JVM zero-elapsedRealtime does NOT freeze lockout after wall-clock expiry
        long nowWall = 2_000_000L;
        for (int i = 0; i < 5; i++) {
            SpotifyAppLock.recordFailedAttempt(nowWall);
        }
        assertEquals("Lockout must decay cleanly once wall clock advances past cooldown",
                0L, SpotifyAppLock.remainingLockoutMs(nowWall + 60_000L));
        SpotifyAppLock.resetFailedAttempts();
    }

    // ---- Wave 3 R8-Immune Section Protobuf, Reactive Flow Proxy & Font Studio Tests ----

    static final class PodcastHeroCarousel {}
    static final class WatchFeed {}
    static final class VideoCarousel {}
    static final class VideoPromo {}
    static final class ConcertCampaign {}
    static final class LiveEvent {}
    static final class ImageBrandAd {}
    static final class VideoBrandAd {}
    static final class SponsoredCarousel {}
    static final class NativePromoAd {}
    static final class DeepNode {
        final Object child;
        DeepNode(Object c) { this.child = c; }
    }
    static final class GenericCarousel {
        final java.util.List<Object> items;
        GenericCarousel(Object... items) { this.items = java.util.Arrays.asList(items); }
    }
    static final class FakeSectionInfo {
        final String sectionId_;
        FakeSectionInfo(String id) { this.sectionId_ = id; }
    }
    static final class FakeR8Section {
        final Object featureType_;
        final Object sectionInfo_;
        FakeR8Section(Object ft, Object si) { this.featureType_ = ft; this.sectionInfo_ = si; }
        @Override public String toString() { return "# com.spotify.casita.v1.resolved.Section@deadbeef"; }
    }

    interface FakeFlowCollector {
        Object emit(Object value, Object cont);
    }
    interface FakeFlow {
        Object collect(FakeFlowCollector collector, Object cont);
    }
    interface ExtraMarkerInterface {}
    abstract static class AbstractFakeFlow implements FakeFlow {}
    static final class InheritedOnlyFlow extends AbstractFakeFlow {
        @Override public Object collect(FakeFlowCollector collector, Object cont) {
            collector.emit(Boolean.TRUE, cont);
            return "INHERITED";
        }
    }
    static final class InheritedPlusMarkerFlow extends AbstractFakeFlow implements ExtraMarkerInterface {
        @Override public Object collect(FakeFlowCollector collector, Object cont) {
            collector.emit(Boolean.TRUE, cont);
            return "MARKER";
        }
    }
    interface ObfCont {}
    interface ObfCollector {
        Object b(Object value, ObfCont cont);
    }
    interface ObfFlow {
        Object a(ObfCollector collector, ObfCont cont);
    }

    @Test
    public void wave3_r8ImmuneHomeSectionFilter_and_strictAdGuard() {
        SpotifySettings.markApplied("hide_podcasts_filter");
        SpotifySettings.markApplied("hide_video_shelves");
        SpotifySettings.markApplied("hide_concerts_promos");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_PODCASTS_FILTER, true);
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_VIDEO_SHELVES, true);
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CONCERTS_PROMOS, true);

        // Even when R8 makes toString() completely opaque, concrete featureType_ classes filter accurately!
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new PodcastHeroCarousel(), new FakeSectionInfo("s1"))));
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new WatchFeed(), new FakeSectionInfo("s2"))));
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new VideoCarousel(), new FakeSectionInfo("s3"))));
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new VideoPromo(), new FakeSectionInfo("s4"))));
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new ConcertCampaign(), new FakeSectionInfo("s5"))));
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new LiveEvent(), new FakeSectionInfo("s6"))));

        // Pure podcast carousel is hidden, while mixed music+podcast shelf (even nested 5+ levels deep!) is preserved!
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(
                new GenericCarousel("spotify:show:1", "spotify:episode:2"), new FakeSectionInfo("top_shows"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(
                new GenericCarousel("spotify:track:1", "spotify:show:2"), new FakeSectionInfo("jump_back_in"))));
        Object deepTrackLeaf = new DeepNode(new DeepNode(new DeepNode(new DeepNode(new DeepNode("spotify:track:deep5")))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(
                new GenericCarousel("spotify:show:1", deepTrackLeaf), new FakeSectionInfo("podcast_and_music_mix"))));

        // Strict ad guard: BrandAd, Sponsored*, *Ad, sponsored strings & spotify:ad: URIs are NEVER hidden!
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new ImageBrandAd(), new FakeSectionInfo("podcast_promo"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new VideoBrandAd(), new FakeSectionInfo("watch_feed"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new SponsoredCarousel(), new FakeSectionInfo("podcast_promo"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new NativePromoAd(), new FakeSectionInfo("podcast_promo"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(
                new GenericCarousel("spotify:show:1", "spotify:ad:999"), new FakeSectionInfo("top_shows"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(
                new GenericCarousel("spotify:show:1"), new FakeSectionInfo("sponsored_podcasts"))));
    }

    @Test
    public void wave3_reactiveCreateButtonFlowProxy_liveGatesSuperclassesR8NullAndExceptions() {
        SpotifySettings.markApplied("hide_create_button");
        final java.util.List<Object> received = new java.util.ArrayList<>();
        FakeFlow realFlow = (collector, cont) -> {
            collector.emit(Boolean.TRUE, cont);
            collector.emit(null, cont);
            collector.emit("keep_me", cont);
            return "DONE";
        };
        FakeFlow wrapped = (FakeFlow) SpotifyRuntime.wrapCreateButtonFlow(realFlow);
        assertNotNull(wrapped);

        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CREATE_BUTTON, true);
        assertEquals("DONE", wrapped.collect((v, c) -> { received.add(v); return null; }, new Object()));
        assertEquals(java.util.Arrays.asList(Boolean.FALSE, null, "keep_me"), received);

        received.clear();
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CREATE_BUTTON, false);
        wrapped.collect((v, c) -> { received.add(v); return null; }, new Object());
        assertEquals(java.util.Arrays.asList(Boolean.TRUE, null, "keep_me"), received);

        // Inherited superclass interface (0 direct interfaces) + inherited interface alongside extra direct interface
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CREATE_BUTTON, true);
        FakeFlow inheritedWrapped = (FakeFlow) SpotifyRuntime.wrapCreateButtonFlow(new InheritedOnlyFlow());
        received.clear();
        assertEquals("INHERITED", inheritedWrapped.collect((v, c) -> { received.add(v); return null; }, new Object()));
        assertEquals(java.util.Collections.singletonList(Boolean.FALSE), received);

        Object markerWrappedObj = SpotifyRuntime.wrapCreateButtonFlow(new InheritedPlusMarkerFlow());
        assertTrue(markerWrappedObj instanceof FakeFlow);
        assertTrue(markerWrappedObj instanceof ExtraMarkerInterface);
        received.clear();
        assertEquals("MARKER", ((FakeFlow) markerWrappedObj).collect((v, c) -> { received.add(v); return null; }, new Object()));
        assertEquals(java.util.Collections.singletonList(Boolean.FALSE), received);

        // R8-obfuscated method names (a / b instead of collect / emit) matched structurally
        ObfFlow obfFlow = (c, cont) -> {
            c.b(Boolean.TRUE, cont);
            return "OBF_OK";
        };
        ObfFlow obfWrapped = (ObfFlow) SpotifyRuntime.wrapCreateButtonFlow(obfFlow);
        received.clear();
        assertEquals("OBF_OK", obfWrapped.a((v, cont) -> { received.add(v); return null; }, new ObfCont() {}));
        assertEquals(java.util.Collections.singletonList(Boolean.FALSE), received);

        // InvocationTargetException unwrapping preserves exact underlying exception type
        try {
            wrapped.collect((v, c) -> { throw new IllegalStateException("expected_boom"); }, new Object());
            fail("Expected IllegalStateException to be unwrapped cleanly");
        } catch (IllegalStateException ex) {
            assertEquals("expected_boom", ex.getMessage());
        }
    }

    @Test
    public void wave3_fontManagerIconTracking_handlesResNameFileAndStickyMultiFont() {
        SpotifyFontManager.clearThreadIconFontFlag();
        assertFalse(SpotifyFontManager.isThreadLoadingIconFont());

        // Non-icon font keeps flag false
        SpotifyFontManager.onFontName("fonts/SpotifyMix-Regular.otf");
        assertFalse(SpotifyFontManager.isThreadLoadingIconFont());

        // Icon font via name sets flag true, and subsequent non-icon fallback in same FontFamily keeps it sticky!
        SpotifyFontManager.onFontName("fonts/spoticon.ttf");
        assertTrue(SpotifyFontManager.isThreadLoadingIconFont());
        SpotifyFontManager.onFontName("fonts/SpotifyMix-Bold.otf");
        SpotifyFontManager.onFontFile(new java.io.File("/data/local/tmp/SpotifyMix-Medium.otf"));
        assertTrue(SpotifyFontManager.isThreadLoadingIconFont());

        // Clear resets cleanly
        SpotifyFontManager.clearThreadIconFontFlag();
        assertFalse(SpotifyFontManager.isThreadLoadingIconFont());

        // Icon font via File path sets flag true
        SpotifyFontManager.onFontFile(new java.io.File("/res/font/encore_icons_24.ttf"));
        assertTrue(SpotifyFontManager.isThreadLoadingIconFont());
        SpotifyFontManager.clearThreadIconFontFlag();

        // Null Resources never crashes; icon @font resource entry name sets flag true
        SpotifyFontManager.onFontResourceId(null, 0x7f090001);
        assertFalse(SpotifyFontManager.isThreadLoadingIconFont());
        android.content.res.Resources fakeRes = new android.content.res.Resources(null, null, null) {
            @Override public String getResourceEntryName(int resid) {
                return resid == 1 ? "spoticon" : "spotify_mix_regular";
            }
        };
        SpotifyFontManager.onFontResourceId(fakeRes, 2);
        assertFalse(SpotifyFontManager.isThreadLoadingIconFont());
        SpotifyFontManager.onFontResourceId(fakeRes, 1);
        assertTrue(SpotifyFontManager.isThreadLoadingIconFont());
        SpotifyFontManager.onFontResourceId(fakeRes, 2);
        assertTrue(SpotifyFontManager.isThreadLoadingIconFont());
        SpotifyFontManager.clearThreadIconFontFlag();
    }

    @Test
    public void wave3_sleepTimerSwitchGate_respectsFeatureToggle() throws Exception {
        SpotifySettings.markApplied("sleep_timer_studio");
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.SLEEP_TIMER_STUDIO, false);
        android.content.Context failIfReached = new android.content.ContextWrapper(null) {
            @Override public android.content.Context getApplicationContext() {
                throw new AssertionError("sleep_timer_studio gate failed to short-circuit!");
            }
        };
        SpotifySleepTimer.start(failIfReached, 15);
        SpotifySleepTimer.startEndOfTrack(failIfReached);
        SpotifySleepTimer.extend(failIfReached, 5);
        assertFalse(SpotifySleepTimer.isRunning());

        // Verify onPlayerState also respects the sleep_timer_studio toggle even if endOfTrackArmed was armed
        java.lang.reflect.Field armedField = SpotifySleepTimer.class.getDeclaredField("endOfTrackArmed");
        java.lang.reflect.Field uidField = SpotifySleepTimer.class.getDeclaredField("armedTrackUid");
        java.lang.reflect.Method onState = SpotifySleepTimer.class.getDeclaredMethod("onPlayerState", SpotifyEsperanto.PlayerState.class);
        armedField.setAccessible(true);
        uidField.setAccessible(true);
        onState.setAccessible(true);
        try {
            armedField.setBoolean(null, true);
            uidField.set(null, "track_1");
            SpotifyEsperanto.PlayerState nextTrack = new SpotifyEsperanto.PlayerState();
            nextTrack.trackUid = "track_2";
            onState.invoke(null, nextTrack);
            // Because feature is disabled, onPlayerState cleanly disarms via cancelIfDisabled() without pausing playback
            assertFalse(SpotifySleepTimer.isEndOfTrackArmed());
            assertNull(uidField.get(null));
        } finally {
            armedField.setBoolean(null, false);
            uidField.set(null, null);
        }
    }

    // ---- Wave 4 RemoteConfig Bridges, Per-Device EQ, Bookmarks, Cover Art HD & Ear Health Guard Tests ----

    static final class MerchCarousel {}
    static final class ClipsCarousel {}

    @Test
    public void wave4_remoteConfigGatesAndClipsMerchSectionFilter() {
        SpotifySettings.markApplied("enable_lyrics_translation");
        SpotifySettings.markApplied("enable_vocal_removal");
        SpotifySettings.markApplied("queue_playlist_power_tools");
        SpotifySettings.markApplied("hide_campfire_nudges");
        SpotifySettings.markApplied("hide_npv_comments_polls");
        SpotifySettings.markApplied("hide_clips_merch_minichat");

        assertTrue(SpotifyRuntime.shouldEnableLyricsTranslation(false));
        assertTrue(SpotifyRuntime.shouldEnableQueuePowerTools(false));
        // Opt-in patches default OFF until enabled by user
        assertFalse(SpotifyRuntime.shouldEnableVocalRemoval(false));
        assertTrue(SpotifyRuntime.shouldShowCampfireOrNudge(true));
        assertTrue(SpotifyRuntime.shouldShowNpvCommentsOrPolls(true));
        assertTrue(SpotifyRuntime.shouldShowClipsMerchOrMiniChat(true));

        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.ENABLE_VOCAL_REMOVAL, true);
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CAMPFIRE_NUDGES, true);
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_NPV_COMMENTS_POLLS, true);
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.HIDE_CLIPS_MERCH_MINICHAT, true);

        assertTrue(SpotifyRuntime.shouldEnableVocalRemoval(false));
        assertFalse(SpotifyRuntime.shouldShowCampfireOrNudge(true));
        assertFalse(SpotifyRuntime.shouldShowNpvCommentsOrPolls(true));
        assertFalse(SpotifyRuntime.shouldShowClipsMerchOrMiniChat(true));

        // Clips/Merch Home section filter hides MerchCarousel & ClipsCarousel while sparing Sponsored* & *Ad
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new MerchCarousel(), new FakeSectionInfo("m1"))));
        assertTrue(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new ClipsCarousel(), new FakeSectionInfo("c1"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new SponsoredCarousel(), new FakeSectionInfo("merch"))));
        assertFalse(SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new ImageBrandAd(), new FakeSectionInfo("clips"))));
        assertFalse("MerchCarousel with sponsored marker in sectionInfo_ must never be hidden",
                SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new MerchCarousel(), new FakeSectionInfo("sponsored_merch"))));
        assertFalse("ClipsCarousel with spotify:ad: URI in sectionInfo_ must never be hidden",
                SpotifyPlayerTheme.shouldHideHomeSection(new FakeR8Section(new ClipsCarousel(), new FakeSectionInfo("spotify:ad:777"))));
    }

    @Test
    public void wave4_perDeviceAudioProfiles_classifyRoutesAndRoundTripJson() {
        assertEquals("wired", SpotifyAudioStudio.classifyOutputDeviceType(android.media.AudioDeviceInfo.TYPE_WIRED_HEADPHONES));
        assertEquals("bluetooth", SpotifyAudioStudio.classifyOutputDeviceType(android.media.AudioDeviceInfo.TYPE_BLUETOOTH_A2DP));
        assertEquals("usb_dac", SpotifyAudioStudio.classifyOutputDeviceType(android.media.AudioDeviceInfo.TYPE_USB_HEADSET));
        assertEquals("car_hdmi", SpotifyAudioStudio.classifyOutputDeviceType(android.media.AudioDeviceInfo.TYPE_HDMI));
        assertEquals("speaker", SpotifyAudioStudio.classifyOutputDeviceType(android.media.AudioDeviceInfo.TYPE_BUILTIN_SPEAKER));

        // Saving per-device profiles must never contaminate global fallback keys
        SpotifySettings.setEqPreset(0);
        SpotifySettings.saveDeviceAudioProfile("bluetooth", 2, 700, 500);
        SpotifySettings.saveDeviceAudioProfile("wired", 1, 200, 100);
        SpotifySettings.saveDeviceAudioProfile("speaker", 3, 0, 900);
        assertEquals("Global EQ preset must remain isolated from per-device writes", 0, SpotifySettings.getEqPreset());
        assertEquals("Unconfigured usb_dac slot must inherit global fallback, not bluetooth", 0, SpotifySettings.getDeviceEqPreset("usb_dac"));

        assertEquals(2, SpotifySettings.getDeviceEqPreset("bluetooth"));
        assertEquals(700, SpotifySettings.getDeviceBassStrength("bluetooth"));
        assertEquals(500, SpotifySettings.getDeviceLoudnessMb("bluetooth"));
        assertEquals(1, SpotifySettings.getDeviceEqPreset("wired"));
        assertEquals(3, SpotifySettings.getDeviceEqPreset("speaker"));

        String exported = SpotifySettings.exportJson();
        SpotifySettings.clearForTests();
        int imported = SpotifySettings.importJson(exported);
        assertTrue("Expected Wave 4 keys imported", imported > 20);
        assertEquals(2, SpotifySettings.getDeviceEqPreset("bluetooth"));
        assertEquals(700, SpotifySettings.getDeviceBassStrength("bluetooth"));
        assertEquals(1, SpotifySettings.getDeviceEqPreset("wired"));

        // Hostile / out-of-range / overflow / fractional Wave 4 JSON import hardening
        String hostileWave4 = "{\"schema\":\"zaxor-spotify-settings-v1\",\"settings\":{"
                + "\"sp_dev_eq_evil\":5,"
                + "\"sp_long_track_min\":999,"
                + "\"sp_ear_health_limit_min\":1,"
                + "\"sp_dev_loud_bluetooth\":99999,"
                + "\"sp_dev_bass_wired\":2147483648,"
                + "\"sp_dev_eq_speaker\":3.7}}";
        int applied = SpotifySettings.importJson(hostileWave4);
        assertEquals("Exactly 4 valid clamped integer keys should apply (evil slot & fractional double rejected)", 4, applied);
        assertEquals(60, SpotifySettings.getLongTrackThresholdMinutes());
        assertEquals(15, SpotifySettings.getEarHealthLimitMinutes());
        assertEquals(1500, SpotifySettings.getDeviceLoudnessMb("bluetooth"));
        assertEquals("Long > Integer.MAX_VALUE must saturate to max (1000), not wrap negative", 1000, SpotifySettings.getDeviceBassStrength("wired"));
        assertEquals("Fractional double must be rejected leaving speaker preset intact", 3, SpotifySettings.getDeviceEqPreset("speaker"));
    }

    @Test
    public void wave4_trackBookmarks_seekClampAndCoverArtMetadataParsing() throws Exception {
        // ensureLoaded(null) must NEVER latch loaded = true (prevents wiping disk bookmarks later)
        app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.ensureLoaded(null);
        assertFalse("ensureLoaded(null) must not latch loaded flag",
                app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isLoadedForTests());

        // Strict URI validator rejects malformed, oversized, and control-char URIs
        assertTrue(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isValidSpotifyUri("spotify:track:4cOdK2wGLETKBW3PvgPWqT"));
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isValidSpotifyUri(null));
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isValidSpotifyUri("https://evil.example/track"));
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isValidSpotifyUri("spotify:track:bad\nnewline"));
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isValidSpotifyUri("spotify:track:bad space"));
        char[] longUriChars = new char[260];
        Arrays.fill(longUriChars, 'a');
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.isValidSpotifyUri("spotify:track:" + new String(longUriChars)));

        // Seek clamping stays within [0, duration - 500ms]
        assertEquals(0L, app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.computeClampedSeekTarget(5_000L, 600_000L, -30_000L));
        assertEquals(35_000L, app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.computeClampedSeekTarget(5_000L, 600_000L, 30_000L));
        assertEquals(599_500L, app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.computeClampedSeekTarget(590_000L, 600_000L, 30_000L));
        assertEquals("1:05:09", app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.formatTime(3_909_000L));

        // Verify SpotifyEsperanto parses image_xlarge_url cleanly from ContextPlayerState protobuf
        SpotifyWire.Writer metaEntry = new SpotifyWire.Writer();
        metaEntry.string(1, "image_xlarge_url");
        metaEntry.string(2, "spotify:image:ab67616d0000b2731234567890abcdef");
        SpotifyWire.Writer ctxTrack = new SpotifyWire.Writer();
        ctxTrack.string(1, "spotify:track:4cOdK2wGLETKBW3PvgPWqT");
        ctxTrack.string(2, "uid_cov_1");
        ctxTrack.message(3, metaEntry);
        SpotifyWire.Writer provided = new SpotifyWire.Writer();
        provided.message(1, ctxTrack);
        SpotifyWire.Writer root = new SpotifyWire.Writer();
        root.message(7, provided);
        root.varint(10, 45_000L);
        root.varint(11, 900_000L);
        SpotifyEsperanto.PlayerState parsed = SpotifyEsperanto.parseState(root.toByteArray());
        assertEquals("spotify:image:ab67616d0000b2731234567890abcdef", parsed.coverArtUrl);

        // Verify long-track bookmark saves on >=10m tracks, auto-resume deduplicates by trackUid, and clears near completion
        SpotifySettings.markApplied("long_track_resume_seek");
        java.lang.reflect.Method onState = app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.class
                .getDeclaredMethod("onPlayerState", SpotifyEsperanto.PlayerState.class);
        onState.setAccessible(true);
        parsed.paused = true;
        onState.invoke(null, parsed);
        app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.Bookmark bm =
                app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.getBookmark(null, parsed.trackUri);
        assertNotNull(bm);
        assertEquals(45_000L, bm.positionMs);

        // Re-opening bookmarked track near start (<15s) records lastAutoResumedUid and preserves saved position
        parsed.trackUid = "uid_resume_once";
        parsed.positionMs = 2_000L;
        onState.invoke(null, parsed);
        java.lang.reflect.Field resumedUidField = app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.class
                .getDeclaredField("lastAutoResumedUid");
        resumedUidField.setAccessible(true);
        assertEquals("uid_resume_once", resumedUidField.get(null));
        assertEquals(45_000L, app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.getBookmark(null, parsed.trackUri).positionMs);

        // Completing the track clears the bookmark automatically
        parsed.positionMs = 895_000L;
        onState.invoke(null, parsed);
        assertNull(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.getBookmark(null, parsed.trackUri));

        // Bounded 60-entry LRU eviction
        app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.clearForTests();
        for (int i = 0; i < 65; i++) {
            assertTrue(app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.putBookmarkForTests(
                    String.format("spotify:track:lru_%02d", i), "Track " + i, "Artist", 30_000L, 900_000L));
        }
        assertEquals(60, app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.listBookmarks(null).size());
        assertNull("Oldest entry lru_00 must be evicted",
                app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.getBookmark(null, "spotify:track:lru_00"));
        assertNull("Oldest entry lru_04 must be evicted",
                app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.getBookmark(null, "spotify:track:lru_04"));
        assertNotNull("Newest entry lru_64 must be retained",
                app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.getBookmark(null, "spotify:track:lru_64"));

        // seekToPosition refuses to seek when active playback is an advertisement
        SpotifyEsperanto.PlayerState adState = new SpotifyEsperanto.PlayerState();
        adState.advertisement = true;
        adState.trackUri = "spotify:ad:999";
        java.lang.reflect.Field lastStateField = SpotifyPlayerBridge.class.getDeclaredField("lastState");
        lastStateField.setAccessible(true);
        Object prevState = lastStateField.get(null);
        try {
            lastStateField.set(null, adState);
            assertFalse("seekToPosition must never seek during an advertisement",
                    app.zaxor.extension.spotify.playback.SpotifyTrackBookmarks.seekToPosition(30_000L));
        } finally {
            lastStateField.set(null, prevState);
        }
    }

    @Test
    public void wave4_coverArtStudio_strictCdnAllowlistAndMagicBytes() {
        assertEquals("https://i.scdn.co/image/ab67616d0000b2731234567890abcdef",
                app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.resolveCoverArtUrl("spotify:image:ab67616d0000b2731234567890abcdef"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co/image/ab67616d0000b273"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://mosaic.scdn.co/640/abc"));

        // Reject non-HTTPS, evil hosts, userinfo, non-443 port, fragments, empty path, trailing colon, non-ASCII, path-injection
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("http://i.scdn.co/image/abc"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://evil.example.com/image/abc"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co.evil.com/image/abc"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://user@i.scdn.co/image/abc"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co:8443/image/abc"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co/image/abc#frag"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co/"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co:/image/abc"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co/image/caf\u00e9"));
        assertFalse(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.isAllowedCoverArtUrl("https://i.scdn.co\\evil.com/image/a"));
        assertNull(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.resolveCoverArtUrl("spotify:image:../../etc/passwd"));

        // Filename & extension sanitization blocks traversal and unknown extensions
        String safeBadExt = app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.sanitizeFilename("../My / Track!", "../../sh");
        assertTrue(safeBadExt.startsWith("SpotifyX0R_"));
        assertTrue(safeBadExt.endsWith(".jpg"));
        assertFalse(safeBadExt.contains(".."));
        assertFalse(safeBadExt.contains("/"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.sanitizeFilename("Album", "png").endsWith(".png"));
        assertTrue(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.sanitizeFilename("Album", "webp").endsWith(".webp"));

        // Magic-byte header validation
        byte[] jpeg = new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0, 0, 0, 0, 0, 0, 0};
        byte[] png = new byte[]{(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0, 0, 0};
        byte[] webp = new byte[]{'R', 'I', 'F', 'F', 0, 0, 0, 0, 'W', 'E', 'B', 'P'};
        byte[] html = "<html><body>x</body></html>".getBytes();
        assertEquals("image/jpeg", app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.detectImageMimeType(jpeg));
        assertEquals("image/png", app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.detectImageMimeType(png));
        assertEquals("image/webp", app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.detectImageMimeType(webp));
        assertNull(app.zaxor.extension.spotify.ui.SpotifyCoverArtStudio.detectImageMimeType(html));
    }

    @Test
    public void wave4_earHealthGuard_tracksHighVolResetsOnQuietBreakAndRespectsToggle() {
        SpotifySettings.markApplied("ear_health_guard");
        SpotifySettings.setEarHealthLimitMinutes(15);

        // Disabled by default -> never accumulates or fires
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, true, 0.90f, 1_000L));
        assertEquals(0, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getContinuousHighVolMinutes());

        // Enable feature: speaker output (personalOutput=false) never accumulates, and rising-edge switch adds 0 min
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.EAR_HEALTH_GUARD, true);
        long t = 10_000L;
        app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, false, 0.95f, t);
        app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, false, 0.95f, t + 600_000L);
        assertEquals(0, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getContinuousHighVolMinutes());

        // Rising edge from speaker -> loud headphone must NOT credit 2 min of speaker time
        t += 720_000L;
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        assertEquals(0, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getContinuousHighVolMinutes());

        // Accumulate 14 minutes of loud playback, then take a 2-hour pause break with ZERO intermediate ticks
        for (int m = 1; m <= 14; m++) {
            t += 60_000L;
            assertFalse(app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        }
        assertEquals(14, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getContinuousHighVolMinutes());
        t += 5_000L;
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(false, true, 0.85f, t));
        // Resume 2 hours later -> exposure MUST reset to 0 and NOT fire immediately!
        t += 2 * 3_600_000L;
        assertFalse("2-hour pause break must reset exposure instead of firing immediately",
                app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, true, 0.85f, t));
        assertEquals(0, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getContinuousHighVolMinutes());

        // Now accumulate full 15 minutes of continuous >=80% personal headphone playback (in 1-minute steps)
        boolean fired = false;
        for (int m = 1; m <= 15; m++) {
            t += 60_000L;
            if (app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, true, 0.85f, t)) {
                fired = true;
            }
        }
        assertTrue("Expected Ear Health Guard alert at 15 min threshold", fired);
        assertEquals(1, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getSessionWarnings());

        // Cooldown prevents spamming within 10 minutes
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(true, true, 0.90f, t + 60_000L));

        // 5-minute quiet break resets exposure timer cleanly to 0
        t += 60_000L;
        app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(false, true, 0.50f, t);
        app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.recordExposureTick(false, true, 0.50f, t + 6 * 60_000L);
        assertEquals(0, app.zaxor.extension.spotify.playback.SpotifyEarHealthGuard.getContinuousHighVolMinutes());
    }

    @Test
    public void waveJSkipPartsQueueTimePlayNextAndPomodoroWork() throws Exception {
        // 1) Skip Song Parts: rejects <1s ranges, matches inside [start, end - 500ms], respects slack
        String track = "spotify:track:4cOdK2wGLETKBW3PvgPWqT";
        assertFalse(app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.addSkipRange(null, track, 1000L, 1500L));
        assertTrue(app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.addSkipRange(null, track, 5_000L, 25_000L));
        assertEquals(25_000L, app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.findSkipTargetMs(null, track, 10_000L, 180_000L));
        assertEquals(-1L, app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.findSkipTargetMs(null, track, 24_700L, 180_000L));
        assertEquals(-1L, app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.findSkipTargetMs(null, track, 30_000L, 180_000L));

        // 2) Queue Time Calculator: parses field-21 next_tracks & stops cleanly at spotify:delimiter
        SpotifyWire.Writer q1Meta = new SpotifyWire.Writer();
        q1Meta.string(1, "duration");
        q1Meta.string(2, "180000");
        SpotifyWire.Writer q1Track = new SpotifyWire.Writer();
        q1Track.string(1, "spotify:track:1111111111111111111111");
        q1Track.message(3, q1Meta);
        SpotifyWire.Writer q1Prov = new SpotifyWire.Writer();
        q1Prov.message(1, q1Track);

        SpotifyWire.Writer delimTrack = new SpotifyWire.Writer();
        delimTrack.string(1, "spotify:delimiter");
        SpotifyWire.Writer delimProv = new SpotifyWire.Writer();
        delimProv.message(1, delimTrack);

        SpotifyWire.Writer afterDelimTrack = new SpotifyWire.Writer();
        afterDelimTrack.string(1, "spotify:track:2222222222222222222222");
        SpotifyWire.Writer afterDelimProv = new SpotifyWire.Writer();
        afterDelimProv.message(1, afterDelimTrack);

        SpotifyWire.Writer optPos = new SpotifyWire.Writer();
        optPos.varint(1, 60_000L);
        SpotifyWire.Writer optDur = new SpotifyWire.Writer();
        optDur.varint(1, 200_000L);

        SpotifyWire.Writer curTrack = new SpotifyWire.Writer();
        curTrack.string(1, track);
        SpotifyWire.Writer curProv = new SpotifyWire.Writer();
        curProv.message(1, curTrack);

        SpotifyWire.Writer root = new SpotifyWire.Writer();
        root.message(7, curProv);
        root.message(11, optPos);
        root.message(12, optDur);
        root.bool(14, true); // paused
        root.message(21, q1Prov);
        root.message(21, delimProv);
        root.message(21, afterDelimProv);

        SpotifyEsperanto.PlayerState st = SpotifyEsperanto.parseState(root.toByteArray());
        assertEquals(60_000L, st.positionMs);
        assertEquals(200_000L, st.durationMs);
        assertTrue(st.paused);
        assertEquals(3, st.next.size());

        app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.QueueTimeSummary sum =
                app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.computeQueueRemaining(st, st.parsedAtMonoMs);
        assertEquals(140_000L + 180_000L, sum.remainingMs);
        assertEquals(1, sum.trackCount);
        assertTrue(sum.reachedDelimiter);

        // 3) Play Next honors server player restrictions strictly
        SpotifySettings.markApplied("play_next_queue");
        st.noPlayNext.add("premium_required");
        assertEquals("restricted_by_player",
                app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.playNextUris(
                        java.util.Collections.singletonList(track), st, null));

        // 4) Focus Pomodoro cycles FOCUS -> BREAK -> FOCUS and increments streak
        SpotifySettings.markApplied("focus_pomodoro_timer");
        app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.startPomodoroAt(25, 5, 1_000L, false);
        assertEquals(app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.PomodoroPhase.BREAK,
                app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.evaluatePomodoroTickAt(1_000L + 25 * 60_000L));
        assertEquals(1, app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.getPomodoroCompletedCount());
        assertEquals(app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.PomodoroPhase.FOCUS,
                app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.evaluatePomodoroTickAt(1_000L + 30 * 60_000L));

        // Disabling toggle mid-session stops timer and does not increment streak
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.FOCUS_POMODORO_TIMER, false);
        assertNull(app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.evaluatePomodoroTickAt(1_000L + 55 * 60_000L));
        assertEquals(app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.PomodoroPhase.IDLE,
                app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.getPomodoroPhase());
        assertEquals(1, app.zaxor.extension.spotify.playback.SpotifyWaveJEngines.getPomodoroCompletedCount());
        SpotifySettings.setFeatureEnabled(SpotifyPatchFeature.FOCUS_POMODORO_TIMER, true);
    }

    @Test
    public void waveMClientDiagnosticsIsReadOnlyAndRedactsRawUrlsAndMessages() {
        assertEquals("http response=200; host=api; service=home",
                SpotifyClientDiagnostics.describeHttpResponse(200, "https://api.spotify.com/home/feed?token=secret123"));
        assertEquals("http response=401; host=clienttoken; service=v1",
                SpotifyClientDiagnostics.describeHttpResponse(401, "https://clienttoken.spotify.com/v1/clienttoken"));
        assertEquals("http response=500; host=other; service=other",
                SpotifyClientDiagnostics.describeHttpResponse(500, "https://private.internal.tld/secret-path?key=abc"));
        String fail = SpotifyClientDiagnostics.describeHomeFailure(new IllegalStateException("SECRET_TOKEN_XYZ"));
        assertTrue(fail.contains("java.lang.IllegalStateException"));
        assertFalse("Must never leak exception message text", fail.contains("SECRET_TOKEN_XYZ"));
    }
}
