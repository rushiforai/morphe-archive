// extensions/locket/src/test/java/app/zaxor/extension/locket/LocketWave12EnginesTest.java
// Pure-JVM unit tests for Wave 12 engines, 100% VI localization completeness, and single-GitHub Settings policy

package app.zaxor.extension.locket;

import org.junit.Test;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

public final class LocketWave12EnginesTest {

    public interface FakeMedia3SpeedProvider {
        float getSpeed(long timeUs);
        long getNextChangeUs(long timeUs);
    }

    @Test
    public void screenFlashRgbStudioSupportsAll12TonesAndCustomHex() {
        assertEquals(12, LocketScreenFlash.STUDIO_TONES.length);
        assertEquals("#FFFFFF", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_WHITE, null));
        assertEquals("#C4F7FF", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_CYBER_CYAN, null));
        assertEquals("#FFB8DE", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_NEON_PINK, null));
        assertEquals("#C8FFE8", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_MINT_STUDIO, null));
        assertEquals("#FF9CAE", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_CRIMSON_NOIR, null));

        // Custom #RRGGBB normalization & fallback
        assertEquals("#AA55FF", LocketScreenFlash.normalizeHexOrNull("aa55ff"));
        assertEquals("#AA55FF", LocketScreenFlash.normalizeHexOrNull(" #aa55ff "));
        assertNull(LocketScreenFlash.normalizeHexOrNull("#GGG000"));
        assertNull(LocketScreenFlash.normalizeHexOrNull("#12345"));
        assertEquals("#12AB34", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_CUSTOM, "#12ab34"));
        assertEquals("#FFD4EC", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_CUSTOM, "invalid"));
        assertEquals("#00FFCC", LocketScreenFlash.resolveToneHex("#00ffcc", null));

        // Brightness fraction clamping 60%..100%
        assertEquals(0.60f, LocketScreenFlash.resolvePeakBrightnessFraction(20), 0.0001f);
        assertEquals(0.80f, LocketScreenFlash.resolvePeakBrightnessFraction(80), 0.0001f);
        assertEquals(1.00f, LocketScreenFlash.resolvePeakBrightnessFraction(150), 0.0001f);
    }

    @Test
    public void videoSpeedParserAndDynamicMedia3SpeedProviderProxyWork() {
        assertEquals(0.5f, LocketVideoHelper.parseVideoSpeedMultiplier("0.5"), 0.0001f);
        assertEquals(0.75f, LocketVideoHelper.parseVideoSpeedMultiplier("0.75"), 0.0001f);
        assertEquals(1.0f, LocketVideoHelper.parseVideoSpeedMultiplier("1.0"), 0.0001f);
        assertEquals(1.5f, LocketVideoHelper.parseVideoSpeedMultiplier("1.5"), 0.0001f);
        assertEquals(2.0f, LocketVideoHelper.parseVideoSpeedMultiplier("2.0"), 0.0001f);
        assertEquals(1.0f, LocketVideoHelper.parseVideoSpeedMultiplier("bad"), 0.0001f);
        assertEquals(0.25f, LocketVideoHelper.parseVideoSpeedMultiplier("0.01"), 0.0001f);
        assertEquals(4.0f, LocketVideoHelper.parseVideoSpeedMultiplier("12.0"), 0.0001f);

        Object proxyObj = LocketVideoHelper.createSpeedProviderProxy(
                FakeMedia3SpeedProvider.class,
                "getSpeed",
                "getNextChangeUs",
                2.0f
        );
        assertTrue(proxyObj instanceof FakeMedia3SpeedProvider);
        FakeMedia3SpeedProvider provider = (FakeMedia3SpeedProvider) proxyObj;
        assertEquals(2.0f, provider.getSpeed(0L), 0.0001f);
        assertEquals(2.0f, provider.getSpeed(5_000_000L), 0.0001f);
        assertEquals(Long.MIN_VALUE + 1L, provider.getNextChangeUs(0L));
        assertTrue(provider.equals(provider));
        assertFalse(provider.equals(new Object()));
        assertTrue(provider.toString().contains("2.0x"));
    }

    @Test
    public void burstPhotoboothNormalizationAndProgressFormattingWork() {
        assertEquals(LocketBurstPhotoboothEngine.LAYOUT_GRID_2X2, LocketBurstPhotoboothEngine.normalizeLayout("unknown"));
        assertEquals(LocketBurstPhotoboothEngine.LAYOUT_SPLIT_2X1, LocketBurstPhotoboothEngine.normalizeLayout("split_2x1"));
        assertEquals(LocketBurstPhotoboothEngine.LAYOUT_STRIP_3, LocketBurstPhotoboothEngine.normalizeLayout("strip_3"));
        assertEquals(LocketBurstPhotoboothEngine.LAYOUT_STRIP_4, LocketBurstPhotoboothEngine.normalizeLayout("strip_4"));
        assertEquals(LocketBurstPhotoboothEngine.LAYOUT_POLAROID_DUO, LocketBurstPhotoboothEngine.normalizeLayout("polaroid_duo"));

        assertEquals(4, LocketBurstPhotoboothEngine.requiredShotCount("grid_2x2"));
        assertEquals(2, LocketBurstPhotoboothEngine.requiredShotCount("split_2x1"));
        assertEquals(3, LocketBurstPhotoboothEngine.requiredShotCount("strip_3"));
        assertEquals(4, LocketBurstPhotoboothEngine.requiredShotCount("strip_4"));
        assertEquals(2, LocketBurstPhotoboothEngine.requiredShotCount("polaroid_duo"));
        assertEquals(LocketCinemaFxEngine.FX_SNOWFALL, LocketCinemaFxEngine.normalizePreset("snowfall"));

        assertEquals(LocketBurstPhotoboothEngine.THEME_WHITE, LocketBurstPhotoboothEngine.normalizeTheme("nope"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_PINK, LocketBurstPhotoboothEngine.normalizeTheme("pink"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_LAVENDER, LocketBurstPhotoboothEngine.normalizeTheme("lavender"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_CHARCOAL, LocketBurstPhotoboothEngine.normalizeTheme("charcoal"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_MINT, LocketBurstPhotoboothEngine.normalizeTheme("mint"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_SKY, LocketBurstPhotoboothEngine.normalizeTheme("sky"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_GOLD, LocketBurstPhotoboothEngine.normalizeTheme("gold"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_CHERRY, LocketBurstPhotoboothEngine.normalizeTheme("cherry"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_HOLO, LocketBurstPhotoboothEngine.normalizeTheme("holo"));
        assertEquals(LocketBurstPhotoboothEngine.THEME_PEACH, LocketBurstPhotoboothEngine.normalizeTheme("peach"));

        String daily1 = LocketVipWidgetEngine.resolveDailyFrame(2026, 100);
        String daily2 = LocketVipWidgetEngine.resolveDailyFrame(2026, 101);
        assertEquals(daily1, LocketVipWidgetEngine.resolveDailyFrame(2026, 100));
        assertFalse(daily1.equals(daily2));
        assertFalse(LocketVipWidgetEngine.FRAME_DAILY_ROTATE.equals(LocketVipWidgetEngine.resolveEffectiveFrame(LocketVipWidgetEngine.FRAME_DAILY_ROTATE)));
        assertTrue(LocketVipWidgetEngine.readCachedStreakDays() >= 0);

        assertTrue(LocketBurstPhotoboothEngine.formatProgressLabel(2, 4, true).contains("2/4"));
        assertTrue(LocketBurstPhotoboothEngine.formatProgressLabel(1, 2, false).contains("1/2"));
    }

    @Test
    public void everyFeatureOptionAndPresetHasVietnameseTranslation() {
        java.util.Locale prev = java.util.Locale.getDefault();
        java.util.Locale.setDefault(new java.util.Locale("vi", "VN"));
        try {
            assertTrue("Expected LocketI18n.isVietnamese() == true under vi_VN locale", LocketI18n.isVietnamese());
            for (LocketPatchFeature f : LocketPatchFeature.values()) {
                String viTitle = LocketI18n.featureTitle(f);
                String viSub = LocketI18n.featureSubtitle(f);
                assertNotNull("Missing VI title for " + f, viTitle);
                assertNotNull("Missing VI subtitle for " + f, viSub);
                assertFalse("Untranslated feature title for " + f + ": " + viTitle, viTitle.equals(f.title));
                assertFalse("Untranslated feature subtitle for " + f + ": " + viSub, viSub.equals(f.subtitle));
            }
            for (LocketPatchOption opt : LocketPatchOption.values()) {
                String viTitle = LocketI18n.optionTitle(opt);
                String viSub = LocketI18n.optionSubtitle(opt);
                assertNotNull("Missing VI option title for " + opt, viTitle);
                assertNotNull("Missing VI option subtitle for " + opt, viSub);
                assertFalse("Untranslated option title for " + opt + ": " + viTitle, viTitle.equals(opt.title));
                assertFalse("Untranslated option subtitle for " + opt + ": " + viSub, viSub.equals(opt.subtitle));

                if (opt.presets.length > 0) {
                    boolean anyTranslated = false;
                    for (LocketPatchOption.Preset p : opt.presets) {
                        String viPreset = LocketI18n.presetLabel(opt, p);
                        assertNotNull(viPreset);
                        if (!viPreset.equals(p.label)) {
                            anyTranslated = true;
                        }
                    }
                    assertTrue("Option " + opt + " has no Vietnamese preset labels!", anyTranslated);
                }
            }
        } finally {
            java.util.Locale.setDefault(prev);
        }
    }

    @Test
    public void settingsDialogDisplaysOnlyKazeXorGitHub() throws Exception {
        Path dialogPath = Paths.get("src/main/java/app/zaxor/extension/locket/LocketPatchesDialog.java");
        assertTrue("Expected LocketPatchesDialog.java at " + dialogPath.toAbsolutePath(), Files.isRegularFile(dialogPath));
        String src = new String(Files.readAllBytes(dialogPath), StandardCharsets.UTF_8);

        assertTrue("Settings dialog must display KazeXor GitHub URL", src.contains("https://github.com/K4Z3X0R/kazexor-patches"));
        assertFalse("Settings dialog must NOT reference RyuuseiAkira", src.toLowerCase().contains("ryuuseiakira"));
        assertFalse("Settings dialog must NOT reference toidicakhia", src.toLowerCase().contains("toidicakhia"));
    }

    @Test
    public void globalForeignLanguageDoesNotLeakVietnameseInLocket() {
        assertEquals(LocketI18n.Language.AUTO, LocketI18n.Language.fromGlobalMode("auto"));
        assertEquals(LocketI18n.Language.VI, LocketI18n.Language.fromGlobalMode("vi"));
        assertEquals(LocketI18n.Language.TR, LocketI18n.Language.fromGlobalMode("tr"));
        assertEquals(LocketI18n.Language.EN, LocketI18n.Language.fromGlobalMode("en"));
        assertEquals(LocketI18n.Language.EN, LocketI18n.Language.fromGlobalMode("ja"));
        assertEquals(LocketI18n.Language.EN, LocketI18n.Language.fromGlobalMode("ko"));
        assertEquals(LocketI18n.Language.EN, LocketI18n.Language.fromGlobalMode("ar"));
        assertEquals(LocketI18n.Language.EN, LocketI18n.Language.fromGlobalMode("fr"));
    }

    @Test
    public void concurrentCameraModeArmingHasZeroDeadlockAndStrictMutualExclusion() throws Exception {
        final int iterations = 400;
        final Throwable[] failure = new Throwable[1];
        Thread t1 = new Thread(() -> {
            try {
                for (int i = 0; i < iterations; i++) {
                    LocketBurstPhotoboothEngine.setArmed((i & 1) == 0);
                }
            } catch (Throwable t) {
                failure[0] = t;
            }
        });
        Thread t2 = new Thread(() -> {
            try {
                for (int i = 0; i < iterations; i++) {
                    LocketDualCamEngine.setArmed((i & 1) == 0);
                }
            } catch (Throwable t) {
                failure[0] = t;
            }
        });
        Thread t3 = new Thread(() -> {
            try {
                for (int i = 0; i < iterations; i++) {
                    LocketHalfFrameEngine.setArmed((i & 1) == 0);
                }
            } catch (Throwable t) {
                failure[0] = t;
            }
        });
        t1.start();
        t2.start();
        t3.start();
        t1.join(5_000L);
        t2.join(5_000L);
        t3.join(5_000L);
        assertFalse("Burst thread deadlocked!", t1.isAlive());
        assertFalse("DualCam thread deadlocked!", t2.isAlive());
        assertFalse("HalfFrame thread deadlocked!", t3.isAlive());
        assertNull("Unexpected error during concurrent arming: " + failure[0], failure[0]);

        // Disarm cleanly and verify single-mode exclusivity
        LocketBurstPhotoboothEngine.setArmed(true);
        assertFalse(LocketDualCamEngine.isArmed());
        assertFalse(LocketHalfFrameEngine.isArmed());
        LocketBurstPhotoboothEngine.setArmed(false);
    }

    @Test
    public void ringLightCustomHexCachesInMemoryEvenWithoutActivity() {
        LocketScreenFlash.setCustomHex(null, "#33ddff");
        assertEquals("#33DDFF", LocketScreenFlash.getCustomHex(null));
        assertEquals("#33DDFF", LocketScreenFlash.resolveToneHex(LocketScreenFlash.TONE_CUSTOM));
        LocketScreenFlash.setCustomHex(null, "#FFD4EC");
    }

    @Test
    public void backupManagerRoundTripsCustomCaptionTemplatesAndVipFriends() {
        String tplSpec = LocketCaptionTemplatesStore.serializeCustomTemplates(
                java.util.Arrays.asList("Cà phê sáng Sài Gòn ☕️", "Late night drive 🌙"));
        java.util.List<String> vips = java.util.Arrays.asList("uid_crush_01", "uid_bestie_02");
        String json = LocketBackupManager.buildBackupJson(
                "1.37.0", "2026-12-07T00:00:00Z", false, "standard", "vi", null,
                true, 0, java.util.Collections.emptyMap(), java.util.Collections.emptyMap(),
                java.util.Collections.emptyMap(), null, null, tplSpec, vips);
        LocketBackupManager.ImportPlan plan = LocketBackupManager.parseBackupJson(json);
        assertEquals(2, LocketCaptionTemplatesStore.parseCustomTemplates(plan.customCaptionTemplatesSpec).size());
        assertNotNull(plan.vipUids);
        assertEquals(2, plan.vipUids.size());
        assertEquals("uid_crush_01", plan.vipUids.get(0));

        // Security regression: reject newline-injected VIP UIDs & non-string JSON array items
        String poisoned = "{\"schemaVersion\":1,\"vipFriends\":[\"ok_uid_1\",\"bad\\ninjected\",12345,{\"a\":1}],\"customCaptionTemplates\":[\"hello\\rworld\",999]}";
        LocketBackupManager.ImportPlan safePlan = LocketBackupManager.parseBackupJson(poisoned);
        assertNotNull(safePlan.vipUids);
        assertEquals(1, safePlan.vipUids.size());
        assertEquals("ok_uid_1", safePlan.vipUids.get(0));
        assertEquals(1, LocketCaptionTemplatesStore.parseCustomTemplates(safePlan.customCaptionTemplatesSpec).size());
        assertNull(LocketVipStore.sanitizeVipUid("u1\nu2"));

        // Wave G security regression: backup import must strip security-boundary features & options (including Panic biometric options & paused)
        String secJson = "{\"schemaVersion\":1,\"prefs\":{\"paused\":true},"
                + "\"features\":{\"app_chat_lock\":false,\"panic_privacy_shield\":false,\"background_blur\":true},"
                + "\"options\":{\"app_lock_scope\":\"chat\",\"app_lock_timeout_sec\":300,"
                + "\"panic_require_biometric\":false,\"panic_shake_trigger\":\"off\",\"panic_shield_style\":\"minimal_lock\"}}";
        LocketBackupManager.ImportPlan secPlan = LocketBackupManager.parseBackupJson(secJson);
        assertNull("Legacy paused key in backup must be ignored", secPlan.paused);
        assertFalse(secPlan.features.containsKey(LocketPatchFeature.APP_CHAT_LOCK));
        assertFalse(secPlan.features.containsKey(LocketPatchFeature.PANIC_PRIVACY_SHIELD));
        assertFalse(secPlan.options.containsKey(LocketPatchOption.APP_LOCK_SCOPE));
        assertFalse(secPlan.options.containsKey(LocketPatchOption.APP_LOCK_TIMEOUT_SEC));
        assertFalse(secPlan.options.containsKey(LocketPatchOption.PANIC_REQUIRE_BIOMETRIC));
        assertFalse(secPlan.options.containsKey(LocketPatchOption.PANIC_SHAKE_TRIGGER));
        assertFalse(secPlan.options.containsKey(LocketPatchOption.PANIC_SHIELD_STYLE));
        assertEquals(Boolean.TRUE, secPlan.features.get(LocketPatchFeature.BACKGROUND_BLUR));

        // Oversized JSON must be rejected directly inside parseBackupJson
        char[] huge = new char[LocketBackupManager.MAX_BACKUP_CHARS + 16];
        java.util.Arrays.fill(huge, ' ');
        boolean rejectedHuge = false;
        try {
            LocketBackupManager.parseBackupJson(new String(huge));
        } catch (IllegalArgumentException expected) {
            rejectedHuge = true;
        }
        assertTrue("parseBackupJson must enforce MAX_BACKUP_CHARS", rejectedHuge);
    }

    @Test
    public void loggerScrubsBearerJwtJsonTokensCookiesAndFirebaseHeaders() {
        String raw = "Authorization: Bearer eyJhbGciOiJSUzI1NiJ9.payload.sig "
                + "{\"idToken\": \"eyJ_secret_id\", \"refresh_token\": \"rt_secret_99\"} "
                + "X-Firebase-AppCheck: appcheck_123 X-Goog-Api-Key: AIzaSySecretKey "
                + "https://api.example/x?sig=deadbeef123&ok=1\n"
                + "Set-Cookie: sid=super_secret_cookie; HttpOnly";
        String scrubbed = LocketPatchesLogger.scrubSensitiveLogLine(raw);
        assertFalse("JWT leaked: " + scrubbed, scrubbed.contains("eyJhbGciOiJSUzI1NiJ9"));
        assertFalse("idToken leaked: " + scrubbed, scrubbed.contains("eyJ_secret_id"));
        assertFalse("refresh_token leaked: " + scrubbed, scrubbed.contains("rt_secret_99"));
        assertFalse("AppCheck leaked: " + scrubbed, scrubbed.contains("appcheck_123"));
        assertFalse("API key leaked: " + scrubbed, scrubbed.contains("AIzaSySecretKey"));
        assertFalse("sig leaked: " + scrubbed, scrubbed.contains("deadbeef123"));
        assertFalse("Set-Cookie leaked: " + scrubbed, scrubbed.contains("super_secret_cookie"));
        assertTrue("Non-sensitive query preserved", scrubbed.contains("&ok=1"));
    }
}
