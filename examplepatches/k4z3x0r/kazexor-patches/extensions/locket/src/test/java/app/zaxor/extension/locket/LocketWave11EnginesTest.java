// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave11EnginesTest.java
// Java / JUnit 4 (JVM) / Pure-JVM unit tests for all 8 Wave 11 engines, options, wire keys & 100% VI i18n

package app.zaxor.extension.locket;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class LocketWave11EnginesTest {

    @Test
    public void musicSpooferBuildsValidEscapedSchemaJson() {
        String json = LocketMusicSpoofer.buildMusicCaptionJson(
                "Chạy Ngay \"Đi\"",
                "Sơn Tùng M-TP",
                "https://i.scdn.co/image/test.jpg",
                "apple_music"
        );
        assertTrue(json.contains("\"song_title\":\"Chạy Ngay \\\"Đi\\\"\""));
        assertTrue(json.contains("\"artist\":\"Sơn Tùng M-TP\""));
        assertTrue(json.contains("\"icon_url\":\"https://i.scdn.co/image/test.jpg\""));
        assertTrue(json.contains("\"spotify_url\":\"https://music.apple.com\""));
        assertTrue(json.contains("\"apple_music_url\":\"https://music.apple.com\""));
        assertTrue(json.endsWith("}"));

        // Cleartext http:// and javascript: covers both fall back safely to HTTPS default cover
        String fallback = LocketMusicSpoofer.buildMusicCaptionJson("", "", "http://evil.example/cover.jpg", "unknown");
        assertTrue(fallback.contains(LocketMusicSpoofer.DEFAULT_TITLE));
        assertTrue(fallback.contains(LocketMusicSpoofer.DEFAULT_COVER));
        assertTrue(fallback.contains("\"spotify_url\""));
        assertEquals(8, LocketMusicSpoofer.PRESETS.length);
    }

    @Test
    public void zodiacSpooferResolvesAllTwelveSignsAndAuto() {
        assertEquals(0, LocketZodiacSpoofer.resolveMmddForSign("auto"));
        assertEquals(0, LocketZodiacSpoofer.resolveMmddForSign(null));
        assertEquals(0, LocketZodiacSpoofer.resolveMmddForSign("invalid"));
        assertEquals(325, LocketZodiacSpoofer.resolveMmddForSign("aries"));
        assertEquals(425, LocketZodiacSpoofer.resolveMmddForSign("taurus"));
        assertEquals(525, LocketZodiacSpoofer.resolveMmddForSign("gemini"));
        assertEquals(625, LocketZodiacSpoofer.resolveMmddForSign("cancer"));
        assertEquals(725, LocketZodiacSpoofer.resolveMmddForSign("leo"));
        assertEquals(825, LocketZodiacSpoofer.resolveMmddForSign("virgo"));
        assertEquals(925, LocketZodiacSpoofer.resolveMmddForSign("libra"));
        assertEquals(1025, LocketZodiacSpoofer.resolveMmddForSign("scorpio"));
        assertEquals(1125, LocketZodiacSpoofer.resolveMmddForSign("sagittarius"));
        assertEquals(1225, LocketZodiacSpoofer.resolveMmddForSign("capricorn"));
        assertEquals(125, LocketZodiacSpoofer.resolveMmddForSign("aquarius"));
        assertEquals(225, LocketZodiacSpoofer.resolveMmddForSign("pisces"));
    }

    @Test
    public void dynamicBadgeEngineFormatsBatteryAndLoveCounterAccurately() {
        assertEquals("🔋 84%", LocketDynamicBadgeEngine.formatBatteryBadge(84, false));
        assertEquals("⚡ 92%", LocketDynamicBadgeEngine.formatBatteryBadge(92, true));
        assertEquals("🪫 12%", LocketDynamicBadgeEngine.formatBatteryBadge(12, false));

        assertTrue(LocketDynamicBadgeEngine.isValidIsoDate("2025-01-01"));
        assertFalse(LocketDynamicBadgeEngine.isValidIsoDate("2025-13-40"));
        assertFalse(LocketDynamicBadgeEngine.isValidIsoDate("bad"));

        // Exact 10-day delta in UTC
        Calendar c = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
        c.set(2025, Calendar.JANUARY, 11, 12, 0, 0);
        long delta = LocketDynamicBadgeEngine.computeDaysDeltaFromIso("2025-01-01", c.getTimeInMillis());
        assertEquals(10L, delta);
        assertEquals("❤️ D+11 bên nhau", LocketDynamicBadgeEngine.formatLoveCounterBadge(10L, "bên nhau"));
        assertEquals("⏳ D-5 sắp tới", LocketDynamicBadgeEngine.formatLoveCounterBadge(-5L, "sắp tới"));
        assertEquals("❤️ D+1", LocketDynamicBadgeEngine.formatLoveCounterBadge(0L, ""));
    }

    @Test
    public void halfFrameEngineComputesSymmetricNonOverlappingRects() {
        float[][] sprocket = LocketHalfFrameEngine.computeHalfFrameRects(1080, LocketHalfFrameEngine.STYLE_KODAK_SPROCKET);
        assertEquals(2, sprocket.length);
        float[] left = sprocket[0];
        float[] right = sprocket[1];
        assertTrue(left[0] > 0f);
        assertTrue(left[2] < right[0]); // clear black divider gutter between left & right
        assertEquals(left[1], right[1], 0.01f); // aligned top
        assertEquals(left[3], right[3], 0.01f); // aligned bottom
        assertTrue(left[1] >= 100f); // leaves room for Kodak sprocket top band
        float leftW = left[2] - left[0];
        float rightW = right[2] - right[0];
        assertEquals(leftW, rightW, 1.0f);
    }

    @Test
    public void cinemaFxNormalizesPresetsAndClampsIntensity() {
        assertEquals(LocketCinemaFxEngine.FX_OFF, LocketCinemaFxEngine.normalizePreset(null));
        assertEquals(LocketCinemaFxEngine.FX_HALATION_800T, LocketCinemaFxEngine.normalizePreset("halation_800t"));
        assertEquals(LocketCinemaFxEngine.FX_LIGHT_LEAK_WARM, LocketCinemaFxEngine.normalizePreset("light_leak_warm"));
        assertEquals(LocketCinemaFxEngine.FX_RGB_PRISM, LocketCinemaFxEngine.normalizePreset("rgb_prism"));
        assertEquals(LocketCinemaFxEngine.FX_CINESTILL_PACK, LocketCinemaFxEngine.normalizePreset("cinestill_pack"));
        assertEquals(20, LocketCinemaFxEngine.clampIntensity(5));
        assertEquals(100, LocketCinemaFxEngine.clampIntensity(200));
    }

    @Test
    public void mechanicalShutterSynthesizesNonSilentBoundedPcmWaveforms() {
        assertEquals(0, LocketMechanicalShutter.synthesizePcm("off", 80).length);
        assertEquals(0, LocketMechanicalShutter.synthesizePcm("leica_m6", 0).length);

        short[] leica = LocketMechanicalShutter.synthesizePcm("leica_m6", 80);
        short[] nikon = LocketMechanicalShutter.synthesizePcm("nikon_f3", 80);
        short[] polaroid = LocketMechanicalShutter.synthesizePcm("polaroid_sx70", 80);

        assertTrue("Leica M6 ~115ms", leica.length > 4000 && leica.length < 6000);
        assertTrue("Nikon F3 ~190ms", nikon.length > 7500 && nikon.length < 9500);
        assertTrue("Polaroid SX-70 ~340ms", polaroid.length > 13000 && polaroid.length < 16500);

        for (short[] wave : Arrays.asList(leica, nikon, polaroid)) {
            int maxAbs = 0;
            for (short s : wave) {
                int abs = Math.abs((int) s);
                if (abs > maxAbs) maxAbs = abs;
            }
            assertTrue("Waveform must have audible transient peak", maxAbs > 5000);
        }
    }

    @Test
    public void friendRadarClassifiesGhostsActiveAndNightOwlsAccurately() {
        TimeZone utc = TimeZone.getTimeZone("UTC");
        Calendar nowCal = Calendar.getInstance(utc);
        nowCal.set(2026, Calendar.DECEMBER, 6, 15, 0, 0);
        long nowMs = nowCal.getTimeInMillis();
        long dayMs = 24L * 60L * 60L * 1000L;

        // 01:30 UTC yesterday -> Night Owl!
        Calendar nightCal = Calendar.getInstance(utc);
        nightCal.set(2026, Calendar.DECEMBER, 5, 1, 30, 0);
        long nightMs = nightCal.getTimeInMillis();

        List<LocketFriendMuteStore.FriendEntry> friends = Arrays.asList(
                new LocketFriendMuteStore.FriendEntry("u_self", "Me", "me", false, false),
                new LocketFriendMuteStore.FriendEntry("u_active", "Linh", "linh", false, false),
                new LocketFriendMuteStore.FriendEntry("u_silent", "Minh", "minh", false, false),
                new LocketFriendMuteStore.FriendEntry("u_zero", "Nam", "nam", false, false)
        );
        List<LocketBulkSaveManager.MomentItem> moments = Arrays.asList(
                new LocketBulkSaveManager.MomentItem("m0", "u_self", "", "http://img", nowMs - dayMs, "self"),
                new LocketBulkSaveManager.MomentItem("m1", "u_active", "", "http://img", nightMs, "late"),
                new LocketBulkSaveManager.MomentItem("m2", "u_active", "http://vid", "", nowMs - 2 * dayMs, "vid"),
                new LocketBulkSaveManager.MomentItem("m3", "u_silent", "", "http://img", nowMs - 45 * dayMs, "old")
        );

        LocketFriendRadarEngine.RadarReport r = LocketFriendRadarEngine.analyzeActivity(
                friends, moments, "u_self", nowMs, 30, utc
        );

        assertEquals(3, r.totalFriends);
        assertEquals(1, r.activeFriendsCount);
        assertEquals(2, r.ghostFriendsCount);
        assertEquals(1, r.nightOwlCount);
        assertEquals("u_active", r.activeFriends.get(0).uid);
        assertEquals("u_active", r.nightOwls.get(0).uid);
        // Zero-moment friend comes first in ghosts, then 45d silent friend
        assertEquals("u_zero", r.ghostFriends.get(0).uid);
        assertEquals("u_silent", r.ghostFriends.get(1).uid);
        assertEquals(45, r.ghostFriends.get(1).daysSinceLast);

        String text = LocketFriendRadarEngine.formatTextReport(r, true);
        assertTrue(text.contains("Linh"));
        assertTrue(text.contains("Nam"));
        assertTrue(text.contains("Minh"));
    }

    @Test
    public void panicShieldDoubleShakeLogicPreventsAccidentalSingleShakes() {
        float thresh = LocketPanicShield.resolveThresholdG("medium");
        assertTrue(thresh > 2.5f && thresh < 3.0f);

        // Single peak with priorPeakMs = 0 -> false
        assertFalse(LocketPanicShield.shouldTriggerDoubleShake(35f, 0f, 0f, 1000L, 0L, thresh, 900L));
        // Too close (< 180ms) -> same shake impulse, false
        assertFalse(LocketPanicShield.shouldTriggerDoubleShake(35f, 0f, 0f, 1100L, 1000L, thresh, 900L));
        // Valid second peak inside [180, 900]ms -> true!
        assertTrue(LocketPanicShield.shouldTriggerDoubleShake(35f, 0f, 0f, 1450L, 1000L, thresh, 900L));
        // Expired gap (> 900ms) -> false
        assertFalse(LocketPanicShield.shouldTriggerDoubleShake(35f, 0f, 0f, 2200L, 1000L, thresh, 900L));
        // Weak resting gravity (9.8 m/s^2 = 1G) -> false
        assertFalse(LocketPanicShield.shouldTriggerDoubleShake(0f, 9.81f, 0f, 1450L, 1000L, thresh, 900L));
    }

    @Test
    public void wave11RegistryAndVietnameseI18nHaveCompleteCoverageAndZeroCollisions() {
        assertTrue(LocketPatchFeature.values().length >= 122);
        assertTrue(LocketPatchOption.values().length >= 139);

        Set<String> runtimeKeys = new HashSet<>();
        for (LocketPatchFeature f : LocketPatchFeature.values()) {
            if (f.runtimeConfigKey != null) {
                assertTrue("Duplicate runtimeConfigKey: " + f.runtimeConfigKey,
                        runtimeKeys.add(f.runtimeConfigKey));
            }
        }
        Set<String> valueKeys = new HashSet<>();
        for (LocketPatchOption o : LocketPatchOption.values()) {
            if (o.valueKey != null) {
                assertTrue("Duplicate valueKey: " + o.valueKey, valueKeys.add(o.valueKey));
                assertFalse("valueKey collides with runtimeConfigKey: " + o.valueKey,
                        runtimeKeys.contains(o.valueKey));
            }
        }
        assertTrue(valueKeys.size() >= 32);

        // Verify 100% Vietnamese i18n coverage on all 10 Wave 11 features & 18 options
        Locale prev = Locale.getDefault();
        try {
            Locale.setDefault(new Locale("vi", "VN"));
            List<LocketPatchFeature> w11Features = Arrays.asList(
                    LocketPatchFeature.MUSIC_CAPTION_SPOOFER,
                    LocketPatchFeature.ZODIAC_SEASON_SPOOFER,
                    LocketPatchFeature.CELEBRITY_STAR_BADGE,
                    LocketPatchFeature.HISTORY_CACHE_AND_EVENTS,
                    LocketPatchFeature.LIVE_DYNAMIC_BADGES,
                    LocketPatchFeature.HALF_FRAME_DIPTYCH,
                    LocketPatchFeature.CINEMA_FILM_FX,
                    LocketPatchFeature.MECHANICAL_SHUTTER_SOUND,
                    LocketPatchFeature.GHOST_FRIENDS_RADAR,
                    LocketPatchFeature.PANIC_PRIVACY_SHIELD
            );
            for (LocketPatchFeature f : w11Features) {
                String viTitle = LocketI18n.featureTitle(f);
                String viSub = LocketI18n.featureSubtitle(f);
                assertNotNull(viTitle);
                assertFalse("Missing VI featureTitle for " + f.name(), viTitle.equals(f.title));
                assertFalse("Missing VI featureSubtitle for " + f.name(), viSub.equals(f.subtitle));
                for (LocketPatchOption o : LocketPatchOption.forFeature(f)) {
                    String oTitle = LocketI18n.optionTitle(o);
                    String oSub = LocketI18n.optionSubtitle(o);
                    assertFalse("Missing VI optionTitle for " + o.name(), oTitle.equals(o.title));
                    assertFalse("Missing VI optionSubtitle for " + o.name(), oSub.equals(o.subtitle));
                }
            }
        } finally {
            Locale.setDefault(prev);
        }
    }
}
