package app.zaxor.aurora;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.List;
import java.util.Set;

import static org.junit.Assert.*;

/**
 * Exhaustive unit test suite for the shared Aurora X0R futuristic UI engine:
 * verifies WCAG 2.1 AA contrast across all 14 themes (112 surface/OS combinations) + extreme
 * custom colors, all 5 adaptive visual performance profiles, 0.25x AGSL shader scale,
 * JSON export/import clamping, Favorites/Recents persistence invariants, and spring physics.
 */
public class AuroraDesignSystemTest {
    private static final AuroraTokens.BrandSpec TEST_BRAND = new AuroraTokens.BrandSpec(
        "Test X0R", "Futuristic Suite", "1.52.0", "26.12.01",
        0xFF38BDF8, 0xFFA855F7, 0xFF34D399,
        "https://github.com/K4Z3X0R/kazexor-patches",
        new String[] { "Aurora X0R Next-Gen UI Engine" });

    @Before
    public void setUp() {
        AuroraConfig.clearForTests();
        AuroraI18n.clearForTests();
        AuroraGraphics.resetGpuBlurProbeForTests();
    }

    @After
    public void tearDown() {
        AuroraConfig.clearForTests();
        AuroraI18n.clearForTests();
        AuroraGraphics.resetGpuBlurProbeForTests();
    }

    @Test
    public void allFourteenThemesAcrossAllFourSurfaceModesMeetWcagAaContrast() {
        assertEquals(14, AuroraConfig.THEME_COUNT);
        assertEquals(0.25f, AuroraGraphics.AGSL_SCALE, 1e-6f);
        int[] brandAccents = { 0xFF38BDF8, 0xFFE50914, 0xFF0084FF, 0xFF1ED760, 0xFFFFB800, 0xFF81B64C };
        for (int preset = 0; preset < AuroraConfig.THEME_COUNT; preset++) {
            assertFalse("EN name empty for " + preset, AuroraConfig.themePresetName(preset, false).isEmpty());
            assertFalse("VI name empty for " + preset, AuroraConfig.themePresetName(preset, true).isEmpty());
            for (int surface = AuroraConfig.SURFACE_AUTO; surface <= AuroraConfig.SURFACE_AMOLED; surface++) {
                for (boolean osDark : new boolean[] { true, false }) {
                    AuroraConfig cfg = new AuroraConfig();
                    cfg.themePreset = preset;
                    cfg.surfaceMode = surface;
                    AuroraTokens.BrandSpec brand = new AuroraTokens.BrandSpec(
                        "App", "Suite", "1.52.0", "1.0",
                        brandAccents[preset % brandAccents.length], 0xFFA855F7, 0xFF34D399,
                        "https://github.com/K4Z3X0R/kazexor-patches", null);
                    AuroraTokens.AuroraPalette p = AuroraTokens.resolvePure(osDark, 0xFF60A5FA, 0xFFC084FC, cfg, brand);

                    String tag = "preset=" + preset + " surface=" + surface + " osDark=" + osDark;
                    assertTrue(tag + " primary contrast", AuroraTokens.contrastRatio(p.textPrimary, p.cardBase) >= 4.5);
                    assertTrue(tag + " secondary contrast", AuroraTokens.contrastRatio(p.textSecondary, p.cardBase) >= 4.5);
                    assertTrue(tag + " accentInk contrast", AuroraTokens.contrastRatio(p.accentInk, p.cardBase) >= 4.5);
                    assertTrue(tag + " heroTextPrimary contrast", AuroraTokens.contrastRatio(p.heroTextPrimary, p.heroStart) >= 4.5);
                    assertTrue(tag + " heroTextSecondary contrast", AuroraTokens.contrastRatio(p.heroTextSecondary, p.heroStart) >= 4.5);
                    assertTrue(tag + " onAccent contrast", AuroraTokens.contrastRatio(p.onAccent, p.accent) >= 4.5);
                    int dangerInk = AuroraTokens.pickOnAccent(p.danger);
                    assertTrue(tag + " danger button contrast", AuroraTokens.contrastRatio(dangerInk, p.danger) >= 4.5);
                }
            }
        }
    }

    @Test
    public void cycleSurfaceModePreservesPresetAndSnapshotCustomPreservesValues() {
        AuroraConfig cfg = new AuroraConfig();
        cfg.themePreset = AuroraConfig.THEME_CYBER_NEON;
        cfg.surfaceMode = AuroraConfig.SURFACE_AUTO;
        cfg.perfMode = AuroraConfig.PERF_ULTRA;
        cfg.save(null);

        AuroraConfig c1 = AuroraConfig.cycleSurfaceMode(null);
        assertEquals(AuroraConfig.SURFACE_DARK, c1.surfaceMode);
        assertEquals(AuroraConfig.THEME_CYBER_NEON, c1.themePreset);

        AuroraConfig c2 = AuroraConfig.cycleSurfaceMode(null);
        assertEquals(AuroraConfig.SURFACE_AMOLED, c2.surfaceMode);
        assertEquals(AuroraConfig.THEME_CYBER_NEON, c2.themePreset);

        AuroraConfig c3 = AuroraConfig.cycleSurfaceMode(null);
        assertEquals(AuroraConfig.SURFACE_LIGHT, c3.surfaceMode);
        assertEquals(AuroraConfig.THEME_CYBER_NEON, c3.themePreset);

        AuroraConfig c4 = AuroraConfig.cycleSurfaceMode(null);
        assertEquals(AuroraConfig.SURFACE_AUTO, c4.surfaceMode);
        assertEquals(AuroraConfig.THEME_CYBER_NEON, c4.themePreset);

        c4.snapshotEffectiveToCustom();
        assertEquals(AuroraConfig.PERF_CUSTOM, c4.perfMode);
        assertEquals(18, c4.blurDp);
        assertEquals(85, c4.glowPct);
    }

    @Test
    public void extremeCustomColorsStillGuaranteeReadableWcagInk() {
        int[] hostileBgs = { 0xFFFFFFFF, 0xFF000000, 0xFFFFFF00, 0xFFFF00FF, 0xFF00FFAA, 0xFF777777 };
        for (int bg : hostileBgs) {
            AuroraConfig cfg = new AuroraConfig();
            cfg.customBg = bg;
            cfg.customSurface = bg;
            cfg.customAccent = bg;
            AuroraTokens.AuroraPalette p = AuroraTokens.resolvePure(true, 0, 0, cfg, TEST_BRAND);
            assertTrue("Hostile bg " + AuroraConfig.formatHexRgb(bg) + " failed primary WCAG AA",
                AuroraTokens.contrastRatio(p.textPrimary, p.cardBase) >= 4.5);
            assertTrue("Hostile bg " + AuroraConfig.formatHexRgb(bg) + " failed onAccent WCAG AA",
                AuroraTokens.contrastRatio(p.onAccent, p.accent) >= 4.5);
        }
    }

    @Test
    public void surfaceModesAndAmoledTrueBlackWorkCleanly() {
        AuroraConfig cfg = new AuroraConfig();
        cfg.surfaceMode = AuroraConfig.SURFACE_AMOLED;
        AuroraTokens.AuroraPalette amoled = AuroraTokens.resolvePure(false, 0, 0, cfg, TEST_BRAND);
        assertTrue(amoled.dark);
        assertTrue(amoled.amoled);
        assertEquals(0xFF000000, amoled.bgTop);
        assertEquals(0xFF000000, amoled.bgMid);
        assertEquals(0xFF000000, amoled.bgBottom);

        cfg.surfaceMode = AuroraConfig.SURFACE_LIGHT;
        AuroraTokens.AuroraPalette light = AuroraTokens.resolvePure(true, 0, 0, cfg, TEST_BRAND);
        assertFalse(light.dark);
        assertFalse(light.amoled);
    }

    @Test
    public void allFivePerformanceModesComputeExpectedBudgets() {
        AuroraConfig cfg = new AuroraConfig();

        cfg.perfMode = AuroraConfig.PERF_ULTRA;
        assertTrue(cfg.isAgslShaderEligible());
        assertTrue(cfg.effectiveAmbientEnabled());
        assertEquals(18, cfg.effectiveBlurDp());
        assertEquals(85, cfg.effectiveGlowPct());

        cfg.perfMode = AuroraConfig.PERF_BALANCED;
        assertFalse(cfg.isAgslShaderEligible());
        assertTrue(cfg.effectiveAmbientEnabled());
        assertEquals(10, cfg.effectiveBlurDp());

        cfg.perfMode = AuroraConfig.PERF_PERFORMANCE;
        assertFalse(cfg.isAgslShaderEligible());
        assertFalse(cfg.effectiveAmbientEnabled());
        assertEquals(0, cfg.effectiveBlurDp());
        assertEquals(150, cfg.effectiveMotionSpeedPct());

        cfg.perfMode = AuroraConfig.PERF_MINIMAL;
        assertFalse(cfg.effectiveAmbientEnabled());
        assertEquals(0, cfg.effectiveGlassPct());
        assertEquals(0, cfg.effectiveGlowPct());
        assertEquals(0, cfg.effectiveMotionSpeedPct());
        assertEquals(AuroraConfig.MOTION_OFF, cfg.effectiveMotionIntensity());

        cfg.perfMode = AuroraConfig.PERF_CUSTOM;
        cfg.blurDp = 22;
        cfg.glowPct = 90;
        cfg.glassPct = 80;
        cfg.ambientEffects = true;
        assertEquals(22, cfg.effectiveBlurDp());
        assertEquals(90, cfg.effectiveGlowPct());
        assertTrue(cfg.isAgslShaderEligible());
    }

    @Test
    public void jsonExportImportRoundTripAndHostileClamping() {
        AuroraConfig cfg = new AuroraConfig();
        cfg.perfMode = AuroraConfig.PERF_CUSTOM;
        cfg.themePreset = AuroraConfig.THEME_CYBER_NEON;
        cfg.surfaceMode = AuroraConfig.SURFACE_AMOLED;
        cfg.materialYou = true;
        cfg.customAccent = 0xFF00F0FF;
        cfg.customSecondary = 0xFFFF2A85;
        cfg.transparencyPct = 24;
        cfg.glassPct = 88;
        cfg.blurDp = 16;
        cfg.glowPct = 75;
        cfg.shadowPct = 60;
        cfg.cornerRadiusDp = 24;
        cfg.density = AuroraConfig.DENSITY_SPACIOUS;
        cfg.iconStyle = AuroraConfig.ICON_HOLOGRAPHIC;
        cfg.motionSpeedPct = 150;
        cfg.motionIntensity = AuroraConfig.MOTION_EXPRESSIVE;
        cfg.ambientEffects = true;
        cfg.haptics = false;
        cfg.highRefreshRate = true;
        cfg.save(null);

        String json = AuroraConfig.exportJson(null);
        assertTrue(json.contains("\"format\":\"zaxor-aurora-ui\""));

        AuroraConfig.clearForTests();
        assertTrue(AuroraConfig.importJson(null, json));
        AuroraConfig loaded = AuroraConfig.load(null);
        assertEquals(AuroraConfig.PERF_CUSTOM, loaded.perfMode);
        assertEquals(AuroraConfig.THEME_CYBER_NEON, loaded.themePreset);
        assertEquals(AuroraConfig.SURFACE_AMOLED, loaded.surfaceMode);
        assertTrue(loaded.materialYou);
        assertEquals(0xFF00F0FF, loaded.customAccent);
        assertEquals(0xFFFF2A85, loaded.customSecondary);
        assertEquals(24, loaded.transparencyPct);
        assertEquals(88, loaded.glassPct);
        assertEquals(16, loaded.blurDp);
        assertEquals(24, loaded.cornerRadiusDp);
        assertEquals(AuroraConfig.ICON_HOLOGRAPHIC, loaded.iconStyle);
        assertFalse(loaded.haptics);

        // Reject invalid / wrong format / missing or wrong schema / oversized payloads.
        assertFalse(AuroraConfig.importJson(null, null));
        assertFalse(AuroraConfig.importJson(null, "{}"));
        assertFalse(AuroraConfig.importJson(null, "{\"format\":\"evil\"}"));
        assertFalse(AuroraConfig.importJson(null, "{\"format\":\"zaxor-aurora-ui\"}"));
        assertFalse(AuroraConfig.importJson(null, "{\"format\":\"zaxor-aurora-ui\",\"schema\":\"bad\"}"));
        assertFalse(AuroraConfig.importJson(null, "{\"format\":\"zaxor-aurora-ui\",\"schema\":99}"));

        // Out-of-range hostile numeric values clamp safely & alpha is normalized.
        assertTrue(AuroraConfig.importJson(null,
            "{\"format\":\"zaxor-aurora-ui\",\"schema\":1,\"aurora_blur_dp\":999,\"aurora_corner_radius_dp\":-50,\"aurora_theme_preset\":999,\"aurora_custom_accent\":12345}"));
        AuroraConfig clamped = AuroraConfig.load(null);
        assertEquals(24, clamped.blurDp);
        assertEquals(8, clamped.cornerRadiusDp);
        assertEquals(AuroraConfig.THEME_COUNT - 1, clamped.themePreset);
        assertEquals(0xFF003039, clamped.customAccent);
    }

    @Test
    public void favoritesAndRecentsValidateIdsAndRespectBounds() {
        assertFalse(AuroraConfig.isValidFeatureId(null));
        assertFalse(AuroraConfig.isValidFeatureId(""));
        assertFalse(AuroraConfig.isValidFeatureId("../evil"));
        assertFalse(AuroraConfig.isValidFeatureId("bad,comma"));
        assertTrue(AuroraConfig.isValidFeatureId("keep_recalled_messages"));
        assertTrue(AuroraConfig.isValidFeatureId("zalo.wave11-reminders"));

        assertTrue(AuroraConfig.toggleFavorite(null, "feat_a"));
        assertTrue(AuroraConfig.isFavorite(null, "feat_a"));
        assertFalse(AuroraConfig.toggleFavorite(null, "feat_a"));
        assertFalse(AuroraConfig.isFavorite(null, "feat_a"));

        for (int i = 0; i < 25; i++) {
            AuroraConfig.recordRecent(null, "recent_" + i);
        }
        List<String> recents = AuroraConfig.getRecents(null);
        assertEquals(AuroraConfig.MAX_RECENTS, recents.size());
        assertEquals("recent_24", recents.get(0));

        // Re-recording an older item promotes it to top without duplicates.
        AuroraConfig.recordRecent(null, "recent_15");
        recents = AuroraConfig.getRecents(null);
        assertEquals("recent_15", recents.get(0));
        assertEquals(AuroraConfig.MAX_RECENTS, recents.size());

        // Hex color helper check (strictly rejects signed +/- values).
        assertEquals(0xFF00F0FF, AuroraConfig.parseHexColorOrZero("#00F0FF"));
        assertEquals(0xFF1ED760, AuroraConfig.parseHexColorOrZero("1ed760"));
        assertEquals(0, AuroraConfig.parseHexColorOrZero("-00001"));
        assertEquals(0, AuroraConfig.parseHexColorOrZero("+00001"));
        assertEquals(0, AuroraConfig.parseHexColorOrZero("not-hex"));
        assertEquals("#00F0FF", AuroraConfig.formatHexRgb(0xFF00F0FF));
    }

    @Test
    public void springInterpolatorAndDurationScalingBehaveSmoothly() {
        AuroraMotion.SpringInterpolator spring = new AuroraMotion.SpringInterpolator(480f, 0.66f);
        assertEquals(0f, spring.getInterpolation(0f), 1e-5f);
        assertEquals(1f, spring.getInterpolation(1f), 1e-5f);
        for (int i = 1; i < 20; i++) {
            float v = spring.getInterpolation(i / 20f);
            assertFalse(Float.isNaN(v));
            assertFalse(Float.isInfinite(v));
            assertTrue("Spring value out of sane bounds: " + v, v >= -0.1f && v <= 1.25f);
        }

        AuroraConfig minCfg = new AuroraConfig();
        minCfg.perfMode = AuroraConfig.PERF_MINIMAL;
        AuroraTokens.AuroraPalette minP = AuroraTokens.resolvePure(true, 0, 0, minCfg, TEST_BRAND);
        assertEquals(0L, AuroraMotion.durationMs(null, minP, 240L));

        AuroraConfig perfCfg = new AuroraConfig();
        perfCfg.perfMode = AuroraConfig.PERF_PERFORMANCE;
        AuroraTokens.AuroraPalette perfP = AuroraTokens.resolvePure(true, 0, 0, perfCfg, TEST_BRAND);
        assertTrue(AuroraMotion.durationMs(null, perfP, 240L) < 200L);
    }

    @Test
    public void android7To18WindowChromeCutoutAndNavBarCompatibility() {
        // Android 7.0-7.1 (API 24-25) lacks light nav bar icons: force dark nav bar on light themes.
        assertEquals(0xFF0A0D16, AuroraMotion.resolveCompatNavBarColor(0xFFF5F8FC, false, 24));
        assertEquals(0xFF0A0D16, AuroraMotion.resolveCompatNavBarColor(0xFFF5F8FC, false, 25));
        // Dark themes on API 24-25 keep the palette's dark bottom bar.
        assertEquals(0xFF060812, AuroraMotion.resolveCompatNavBarColor(0xFF060812, true, 24));
        // Android 8.0+ (API 26-38) supports light navigation bar tinting.
        assertEquals(0xFFF5F8FC, AuroraMotion.resolveCompatNavBarColor(0xFFF5F8FC, false, 26));
        assertEquals(0xFFF5F8FC, AuroraMotion.resolveCompatNavBarColor(0xFFF5F8FC, false, 35));
        assertEquals(0xFFF5F8FC, AuroraMotion.resolveCompatNavBarColor(0xFFF5F8FC, false, 38));

        // Display cutout modes: DEFAULT on API 24-27, SHORT_EDGES on API 28-29, ALWAYS on API 30-38
        // (prevents Android 15-18 targetSdk>=35 IllegalArgumentException on SHORT_EDGES).
        assertEquals(0, AuroraMotion.resolveCutoutMode(24));
        assertEquals(0, AuroraMotion.resolveCutoutMode(27));
        assertEquals(1, AuroraMotion.resolveCutoutMode(28));
        assertEquals(1, AuroraMotion.resolveCutoutMode(29));
        assertEquals(3, AuroraMotion.resolveCutoutMode(30));
        assertEquals(3, AuroraMotion.resolveCutoutMode(35));
        assertEquals(3, AuroraMotion.resolveCutoutMode(37));
        assertEquals(3, AuroraMotion.resolveCutoutMode(38));
    }

    @Test
    public void android7To18AdaptivePerfDefaultAndReleaseLabels() {
        // Legacy Android 7.x and low-RAM devices default to PERF_PERFORMANCE.
        assertEquals(AuroraConfig.PERF_PERFORMANCE, AuroraConfig.defaultPerfModeForDevice(24, false));
        assertEquals(AuroraConfig.PERF_PERFORMANCE, AuroraConfig.defaultPerfModeForDevice(25, false));
        assertEquals(AuroraConfig.PERF_PERFORMANCE, AuroraConfig.defaultPerfModeForDevice(35, true));
        // Modern non-low-RAM devices default to PERF_BALANCED.
        assertEquals(AuroraConfig.PERF_BALANCED, AuroraConfig.defaultPerfModeForDevice(26, false));
        assertEquals(AuroraConfig.PERF_BALANCED, AuroraConfig.defaultPerfModeForDevice(35, false));
        assertEquals(AuroraConfig.PERF_BALANCED, AuroraConfig.defaultPerfModeForDevice(38, false));

        // Release labels across the entire Android 7.0 (API 24) -> Android 18 (API 38) span.
        assertEquals("Android 7.0", AuroraConfig.androidReleaseLabel(24));
        assertEquals("Android 7.1", AuroraConfig.androidReleaseLabel(25));
        assertEquals("Android 8.0", AuroraConfig.androidReleaseLabel(26));
        assertEquals("Android 12L", AuroraConfig.androidReleaseLabel(32));
        assertEquals("Android 15", AuroraConfig.androidReleaseLabel(35));
        assertEquals("Android 16", AuroraConfig.androidReleaseLabel(36));
        assertEquals("Android 17", AuroraConfig.androidReleaseLabel(37));
        assertEquals("Android 18", AuroraConfig.androidReleaseLabel(38));
    }

    @Test
    public void trilingualAuroraI18nTurkishModeSearchFoldingAndDictionary() {
        // 4-way deterministic cycle: auto -> vi -> tr -> en -> auto.
        assertEquals(AuroraI18n.LANG_VI, AuroraI18n.cycleMode(AuroraI18n.LANG_AUTO));
        assertEquals(AuroraI18n.LANG_TR, AuroraI18n.cycleMode(AuroraI18n.LANG_VI));
        assertEquals(AuroraI18n.LANG_EN, AuroraI18n.cycleMode(AuroraI18n.LANG_TR));
        assertEquals(AuroraI18n.LANG_AUTO, AuroraI18n.cycleMode(AuroraI18n.LANG_EN));

        // Normalization & Turkish Locale.ROOT resilience.
        assertEquals(AuroraI18n.LANG_TR, AuroraI18n.normalizeMode(" TR "));
        assertEquals(AuroraI18n.LANG_VI, AuroraI18n.normalizeMode("vi"));
        assertEquals(AuroraI18n.LANG_EN, AuroraI18n.normalizeMode("EN"));
        assertEquals(AuroraI18n.LANG_AUTO, AuroraI18n.normalizeMode("unknown"));

        // Chip & display labels.
        assertEquals("TR", AuroraI18n.chipLabel(AuroraI18n.LANG_TR));
        assertEquals("Türkçe", AuroraI18n.displayLabel(AuroraI18n.LANG_TR));

        // Active language sync bridges legacy boolean vi callers cleanly.
        AuroraI18n.syncActiveLanguageMode(AuroraI18n.LANG_TR);
        assertEquals(AuroraI18n.LANG_TR, AuroraI18n.resolveForAurora(false));
        assertEquals(AuroraI18n.LANG_VI, AuroraI18n.resolveForAurora(true));
        assertEquals("ULTRA • Maksimum", AuroraConfig.perfModeLabel(AuroraConfig.PERF_ULTRA, false));
        assertEquals("AMOLED Saf Siyah", AuroraConfig.themePresetName(AuroraConfig.THEME_AMOLED_OBSIDIAN, false));

        // All 14 themes & 5 perf modes have non-empty Turkish names.
        for (int i = 0; i < AuroraConfig.THEME_COUNT; i++) {
            assertFalse("TR theme name empty for " + i, AuroraConfig.themePresetName(i, AuroraI18n.LANG_TR).isEmpty());
        }
        for (int m = AuroraConfig.PERF_ULTRA; m <= AuroraConfig.PERF_CUSTOM; m++) {
            assertFalse("TR perf label empty for " + m, AuroraConfig.perfModeLabel(m, AuroraI18n.LANG_TR).isEmpty());
        }

        // Vietnamese + Turkish diacritic-insensitive search folding.
        assertEquals("istanbul", AuroraI18n.foldForSearch("İstanbul"));
        assertEquals("isik", AuroraI18n.foldForSearch("Işık"));
        assertEquals("guncelleme", AuroraI18n.foldForSearch("Güncelleme"));
        assertEquals("sifre", AuroraI18n.foldForSearch("Şifre"));
        assertEquals("cok guzel", AuroraI18n.foldForSearch("Çok Güzel"));
        assertEquals("dang bat", AuroraI18n.foldForSearch("Đang bật"));

        // Exact + prefix Turkish dictionary translations preserve URLs and format tokens.
        assertEquals("Gizlilik ve Güvenlik", AuroraI18n.selectEnViOrTr(AuroraI18n.LANG_TR, "Privacy & Security", "Quyền riêng tư"));
        assertEquals("Gizlilik ve Güvenlik", AuroraI18n.translateEnToTr("Privacy & Security"));
        assertTrue(AuroraI18n.translateEnToTr("Hide sponsored posts").contains("Gizle"));
        assertEquals("https://github.com/K4Z3X0R/kazexor-patches",
            AuroraI18n.translateEnToTr("https://github.com/K4Z3X0R/kazexor-patches"));

        // Edge cases: never throw StringIndexOutOfBoundsException or mangle non-numeric Wait phrases.
        assertEquals("Restored settings", AuroraTrDictionary.translate("Restored settings"));
        assertEquals("12 ayar geri yüklendi", AuroraTrDictionary.translate("Restored 12 settings"));
        assertEquals("Wait for updates", AuroraTrDictionary.translate("Wait for updates"));
        assertEquals("30 sn bekleyin", AuroraTrDictionary.translate("Wait 30s"));
        assertEquals("Eşleşen ayar bulunamadı.", AuroraTrDictionary.translate("No matching settings found."));

        // Pure-JVM GPU blur probe safely returns false without throwing.
        assertFalse(AuroraGraphics.isGpuBlurOperational());
    }

    @Test
    public void globalTwoHundredPlusDistinctLanguagesRtlSearchAndScriptSafeDetection() {
        AuroraGlobalStrings.LocaleInfo[] locales = AuroraI18n.supportedLocales();
        assertEquals(locales.length, AuroraGlobalStrings.LOCALE_COUNT);
        assertTrue("Expected >= 200 genuinely distinct living languages, got " + AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT,
            AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT >= 200);
        assertTrue("Expected >= 20 regional/script variants, got " + AuroraGlobalStrings.REGIONAL_VARIANT_COUNT,
            AuroraGlobalStrings.REGIONAL_VARIANT_COUNT >= 20);
        assertEquals(AuroraGlobalStrings.LOCALE_COUNT,
            AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT + AuroraGlobalStrings.REGIONAL_VARIANT_COUNT);
        assertTrue("Expected >= 200 keys per locale, got " + AuroraGlobalStrings.KEY_COUNT,
            AuroraGlobalStrings.KEY_COUNT >= 204);

        // Verify 100% key population, distinct-language honesty, and safe format interpolation across ALL offline locales.
        java.util.HashSet<String> distinctSet = new java.util.HashSet<>();
        int rtlCount = 0;
        int regCount = 0;
        for (AuroraGlobalStrings.LocaleInfo info : locales) {
            assertNotNull(info.code);
            assertFalse(info.nativeName.isEmpty());
            assertFalse(info.distinctLanguage.isEmpty());
            distinctSet.add(info.distinctLanguage);
            if (info.regionalVariant) regCount++;
            assertEquals(info.rtl, AuroraI18n.isRtl(info.code));
            if (info.rtl) rtlCount++;
            for (int k = 0; k < AuroraGlobalStrings.KEY_COUNT; k++) {
                String v = AuroraI18n.s(info.code, k);
                assertNotNull("Null key " + k + " in " + info.code, v);
                assertFalse("Empty key " + k + " in " + info.code, v.trim().isEmpty());
            }
            // Formatted parameterized keys never throw and interpolate arguments.
            String ratio = AuroraI18n.sf(info.code, AuroraGlobalStrings.K_FEATURES_ACTIVE_RATIO, 12, 48);
            assertTrue(info.code + " ratio missing 12: " + ratio, ratio.contains("12"));
            assertTrue(info.code + " ratio missing 48: " + ratio, ratio.contains("48"));
            String browse = AuroraI18n.sf(info.code, AuroraGlobalStrings.K_LANG_BROWSE_ALL_DESC,
                AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT, AuroraGlobalStrings.REGIONAL_VARIANT_COUNT);
            assertTrue(info.code + " browse missing distinct count: " + browse,
                browse.contains(String.valueOf(AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT)));
            String mail = AuroraI18n.sf(info.code, AuroraGlobalStrings.K_SUPPORT_EMAIL_DEV_DESC,
                AuroraSupportConfig.DEVELOPER_EMAIL);
            assertTrue(info.code + " email missing: " + mail, mail.contains(AuroraSupportConfig.DEVELOPER_EMAIL));
            String oss = AuroraI18n.sf(info.code, AuroraGlobalStrings.K_ABOUT_OSS_BODY,
                AuroraSupportConfig.GITHUB_REPO_URL);
            assertTrue(info.code + " repo missing in OSS body: " + oss, oss.contains(AuroraSupportConfig.GITHUB_REPO_URL));
            assertFalse(info.code + " unformatted placeholder in OSS body: " + oss, oss.contains("%1$s"));
        }
        assertEquals(AuroraGlobalStrings.DISTINCT_LANGUAGE_COUNT, distinctSet.size());
        assertEquals(AuroraGlobalStrings.REGIONAL_VARIANT_COUNT, regCount);
        assertEquals(AuroraGlobalStrings.RTL_LOCALE_COUNT, rtlCount);
        assertTrue("Expected >= 15 verified RTL locales, got " + rtlCount, rtlCount >= 15);
        assertTrue(AuroraI18n.isRtl("ar"));
        assertTrue(AuroraI18n.isRtl("ar-EG"));
        assertTrue(AuroraI18n.isRtl("ckb"));
        assertTrue(AuroraI18n.isRtl("fa"));
        assertTrue(AuroraI18n.isRtl("he"));
        assertTrue(AuroraI18n.isRtl("ps"));
        assertTrue(AuroraI18n.isRtl("sd"));
        assertTrue(AuroraI18n.isRtl("ug"));
        assertTrue(AuroraI18n.isRtl("ur"));
        assertTrue(AuroraI18n.isRtl("yi"));
        assertTrue(AuroraI18n.isRtl("dv"));
        assertTrue(AuroraI18n.isRtl("bal"));
        assertTrue(AuroraI18n.isRtl("pa-Arab"));
        assertTrue(AuroraI18n.isRtl("ms-Arab"));
        assertTrue(AuroraI18n.isRtl("bm-Nkoo"));
        assertFalse(AuroraI18n.isRtl("en"));
        assertFalse(AuroraI18n.isRtl("vi"));
        assertFalse(AuroraI18n.isRtl("ja"));
        assertFalse(AuroraI18n.isRtl("zh-CN"));

        // Regional, script, and legacy ISO alias canonicalization.
        assertEquals("en-GB", AuroraI18n.normalizeMode("en_GB"));
        assertEquals("en-AU", AuroraI18n.normalizeMode("en-au"));
        assertEquals("pt-BR", AuroraI18n.normalizeMode("pt_BR"));
        assertEquals("pt-PT", AuroraI18n.normalizeMode("pt-pt"));
        assertEquals("zh-CN", AuroraI18n.normalizeMode("zh-Hans"));
        assertEquals("zh-TW", AuroraI18n.normalizeMode("zh-Hant"));
        assertEquals("zh-HK", AuroraI18n.normalizeMode("zh-HK"));
        assertEquals("sr-Latn", AuroraI18n.normalizeMode("sr-Latn"));
        assertEquals("es-MX", AuroraI18n.normalizeMode("es-MX"));
        assertEquals("fr-CA", AuroraI18n.normalizeMode("fr-CA"));
        assertEquals("de-CH", AuroraI18n.normalizeMode("de-CH"));
        assertEquals("he", AuroraI18n.normalizeMode("iw"));
        assertEquals("id", AuroraI18n.normalizeMode("in"));
        assertEquals("fil", AuroraI18n.normalizeMode("tl"));
        assertEquals("nb", AuroraI18n.normalizeMode("no"));

        // Genuine regional differentiation check (en-GB vs en, de-CH vs de, sr-Latn vs sr).
        assertNotEquals(AuroraI18n.s("en", AuroraGlobalStrings.K_SUPPORT_TITLE),
            AuroraI18n.s("en-GB", AuroraGlobalStrings.K_SUPPORT_TITLE));
        assertFalse("Swiss German de-CH must use ss instead of ß",
            AuroraI18n.s("de-CH", AuroraGlobalStrings.K_CLOSE).contains("ß"));
        assertNotEquals(AuroraI18n.s("sr", AuroraGlobalStrings.K_CLOSE),
            AuroraI18n.s("sr-Latn", AuroraGlobalStrings.K_CLOSE));

        // Script-safe multi-locale system detection (§15.7).
        assertEquals("vi", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("vi-VN")));
        assertEquals("en", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("en-US")));
        assertEquals("en-GB", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("en-GB")));
        assertEquals("en-AU", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("en-AU")));
        assertEquals("zh-CN", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("zh-Hans-CN")));
        assertEquals("zh-TW", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("zh-Hant-TW")));
        assertEquals("zh-HK", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("zh-Hant-HK")));
        assertEquals("pt-BR", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("pt-BR")));
        assertEquals("pt-PT", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("pt-PT")));
        assertEquals("es-MX", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("es-MX")));
        assertEquals("es", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("es-ES")));
        assertEquals("fr-CA", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("fr-CA")));
        assertEquals("fr", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("fr-FR")));
        assertEquals("sr-Latn", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("sr-Latn-RS")));
        assertEquals("sr", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("sr-Cyrl-RS")));
        assertEquals("vi", AuroraI18n.resolveFromLocaleList(
            java.util.Locale.forLanguageTag("qaa-ZZ"), java.util.Locale.forLanguageTag("vi-VN")));
        assertEquals("en", AuroraI18n.resolveFromLocaleList(java.util.Locale.forLanguageTag("qaa-ZZ")));

        // Instant Offline Language Search Engine verification (§15.6).
        assertEquals("vi", AuroraLocaleSearchEngine.search("Tiếng Việt").get(0).code);
        assertEquals("vi", AuroraLocaleSearchEngine.search("tieng viet").get(0).code);
        assertEquals("vi", AuroraLocaleSearchEngine.search("Viet Nam").get(0).code);
        assertEquals("vi", AuroraLocaleSearchEngine.search("vi-VN").get(0).code);
        assertEquals("en", AuroraLocaleSearchEngine.search("Tiếng Anh").get(0).code);
        assertEquals("en-GB", AuroraLocaleSearchEngine.search("en-GB").get(0).code);
        assertEquals("ja", AuroraLocaleSearchEngine.search("日本語").get(0).code);
        assertEquals("ko", AuroraLocaleSearchEngine.search("한국어").get(0).code);
        assertEquals("ar", AuroraLocaleSearchEngine.search("العربية").get(0).code);
        assertEquals("pt-BR", AuroraLocaleSearchEngine.search("Brasil").get(0).code);
        assertEquals("zh-CN", AuroraLocaleSearchEngine.search("zh-Hans").get(0).code);
        assertEquals("zh-TW", AuroraLocaleSearchEngine.search("繁體中文").get(0).code);
        // Multi-language country query returns multiple languages for India (Hindi, Bengali, Tamil, etc.)!
        java.util.List<AuroraGlobalStrings.LocaleInfo> indiaHits = AuroraLocaleSearchEngine.search("India");
        assertTrue("Expected >= 10 supported languages for country search 'India', got " + indiaHits.size(),
            indiaHits.size() >= 10);
        // Conservative typographical fuzzy match finds Vietnamese from "Vietnames" and Japanese from "Japanes".
        assertFalse(AuroraLocaleSearchEngine.search("Vietnames").isEmpty());
        assertEquals("vi", AuroraLocaleSearchEngine.search("Vietnames").get(0).code);
        assertTrue(AuroraLocaleSearchEngine.search("zzzzqqqxxx123").isEmpty());

        // Multi-script search folding (German, Polish, Nordic, Arabic).
        assertEquals("strasse", AuroraI18n.foldForSearch("Straße"));
        assertEquals("lodz", AuroraI18n.foldForSearch("Łódź"));
        assertEquals("soren", AuroraI18n.foldForSearch("Søren"));
        assertEquals(AuroraI18n.foldForSearch("العربية"), AuroraI18n.foldForSearch("الْعَرَبِيَّة"));

        // Persisted language mode helper works cleanly in JVM mode (1-tap VI <-> EN isolation).
        assertFalse(AuroraConfig.hasLanguageModeStored(null));
        AuroraConfig.setLanguageMode(null, "vi");
        assertTrue(AuroraConfig.hasLanguageModeStored(null));
        assertEquals("vi", AuroraConfig.getLanguageMode(null));
        AuroraConfig.setLanguageMode(null, "en");
        assertEquals("en", AuroraConfig.getLanguageMode(null));
        AuroraConfig.setLanguageMode(null, "ar");
        assertEquals("ar", AuroraConfig.getLanguageMode(null));
    }

    @Test
    public void auroraV35FiveAppearanceModesFrameStatsErrorRingAndZipExport() throws Exception {
        // Recommended defaults: FOLLOW SYSTEM + BALANCED.
        AuroraConfig def = new AuroraConfig();
        assertEquals(AuroraConfig.THEME_SYSTEM_AURORA, def.themePreset);
        assertEquals(AuroraConfig.SURFACE_AUTO, def.surfaceMode);
        assertEquals(AuroraConfig.PERF_BALANCED, def.perfMode);
        assertTrue(def.isFollowSystem());
        assertEquals(AuroraConfig.APPEARANCE_FOLLOW_SYSTEM, def.resolveAppearanceMode());

        // 5-Mode Appearance switching.
        def.applyAppearanceMode(AuroraConfig.APPEARANCE_AURORA_FROST);
        assertEquals(AuroraConfig.APPEARANCE_AURORA_FROST, def.resolveAppearanceMode());
        assertFalse(AuroraTokens.resolvePure(true, 0, 0, def, TEST_BRAND).dark);

        def.applyAppearanceMode(AuroraConfig.APPEARANCE_MIDNIGHT_AURORA);
        assertEquals(AuroraConfig.APPEARANCE_MIDNIGHT_AURORA, def.resolveAppearanceMode());
        assertTrue(AuroraTokens.resolvePure(false, 0, 0, def, TEST_BRAND).dark);

        def.applyAppearanceMode(AuroraConfig.APPEARANCE_OBSIDIAN_AMOLED);
        assertEquals(AuroraConfig.APPEARANCE_OBSIDIAN_AMOLED, def.resolveAppearanceMode());
        assertTrue(AuroraTokens.resolvePure(false, 0, 0, def, TEST_BRAND).amoled);

        def.applyAppearanceMode(AuroraConfig.APPEARANCE_PERSONAL_CUSTOM);
        assertEquals(AuroraConfig.APPEARANCE_PERSONAL_CUSTOM, def.resolveAppearanceMode());

        def.applyAppearanceMode(AuroraConfig.APPEARANCE_FOLLOW_SYSTEM);
        assertTrue(def.isFollowSystem());
        assertFalse(AuroraTokens.resolvePure(false, 0, 0, def, TEST_BRAND).dark);
        assertTrue(AuroraTokens.resolvePure(true, 0, 0, def, TEST_BRAND).dark);

        // Safe Recovery Mode persistence.
        assertFalse(AuroraConfig.isSafeRecoveryMode(null));
        AuroraConfig.setSafeRecoveryMode(null, true);
        assertTrue(AuroraConfig.isSafeRecoveryMode(null));
        AuroraConfig.setSafeRecoveryMode(null, false);
        assertFalse(AuroraConfig.isSafeRecoveryMode(null));

        // Deterministic Choreographer frame-timing aggregator.
        long[] deltas = new long[] { 8_333_333L, 8_333_333L, 8_500_000L, 18_000_000L, 8_300_000L };
        AuroraMotion.FrameTimingSample stats = AuroraMotion.computeFrameTimingStats(deltas, 120f);
        assertEquals(5, stats.sampleCount);
        assertEquals(1, stats.jankFrames);
        assertTrue(stats.avgFps > 50f && stats.avgFps <= 126f);
        assertTrue(stats.p95FrameMs >= 17.9f);

        // Bounded 20-entry redacted Error History ring + JSON & ZIP diagnostic export.
        AuroraDiagnosticReport.clearRecordedErrorForTests();
        for (int i = 0; i < 25; i++) {
            AuroraDiagnosticReport.recordErrorMessage("hook_" + i,
                "Failed with Authorization: Bearer secret_tok_" + i + " at step " + i);
        }
        List<AuroraDiagnosticReport.ErrorEntry> history = AuroraDiagnosticReport.getErrorHistory(null);
        assertEquals(AuroraDiagnosticReport.MAX_ERROR_HISTORY, history.size());
        assertEquals("hook_24", history.get(0).tag);
        assertFalse(history.get(0).excerpt.contains("secret_tok_24"));

        AuroraDiagnosticReport.SupportContext sCtx = new AuroraDiagnosticReport.SupportContext(
            "Google Photos", "com.google.android.apps.photos", "8.4.0", "1.67.0",
            22, 44, "block_telemetry_trackers", "Android 15", 35,
            "Xiaomi 22081212G", "arm64-v8a", "en", "", "2026-12-08T18:00:00Z");
        AuroraDiagnosticReport.ReportDraft d = new AuroraDiagnosticReport.ReportDraft();
        d.summary = "Export preview check";
        d.includeCrashExcerpt = true;
        String json = AuroraDiagnosticReport.buildJsonReport(sCtx, d, history);
        assertTrue(json.contains("\"format\": \"kazexor-diagnostic-v3.5\""));
        assertTrue(json.contains("com.google.android.apps.photos"));
        assertFalse(json.contains("secret_tok_24"));

        java.io.File tmpZip = java.io.File.createTempFile("aurora_diag_test_", ".zip");
        try {
            java.io.File written = AuroraDiagnosticReport.writeDiagnosticZipFile(
                tmpZip, AuroraDiagnosticReport.buildMarkdownBody(sCtx, d), json, "history ok");
            assertNotNull(written);
            assertTrue(written.length() > 80);
            try (java.util.zip.ZipFile zf = new java.util.zip.ZipFile(written)) {
                assertNotNull(zf.getEntry("report.txt"));
                assertNotNull(zf.getEntry("report.json"));
                assertNotNull(zf.getEntry("error_history.txt"));
            }
        } finally {
            //noinspection ResultOfMethodCallIgnored
            tmpZip.delete();
        }
        AuroraDiagnosticReport.clearAllSavedDiagnostics(null);
        assertTrue(AuroraDiagnosticReport.getErrorHistory(null).isEmpty());
    }

    @Test
    public void supportCenterRedactorAndDiagnosticReportPrivacyInvariants() {
        // Verified official channels & truthful unconfigured Telegram status.
        assertEquals("https://github.com/k4z3x0r/kazexor-patches", AuroraSupportConfig.GITHUB_REPO_URL);
        assertEquals("https://github.com/k4z3x0r/kazexor-patches/issues", AuroraSupportConfig.GITHUB_ISSUES_URL);
        assertEquals("nguyenngocanhtuwork@gmail.com", AuroraSupportConfig.DEVELOPER_EMAIL);
        assertEquals("https://t.me/NguyenNgocAnhTu", AuroraSupportConfig.TELEGRAM_SUPPORT_URL);
        assertTrue(AuroraSupportConfig.hasTelegramSupport());
        assertEquals("https://www.facebook.com/NguyenNgocAnhTu.VN", AuroraSupportConfig.FACEBOOK_URL);
        assertEquals("https://www.instagram.com/k4z3x0r", AuroraSupportConfig.INSTAGRAM_URL);
        assertEquals("https://www.tiktok.com/@k4z3or", AuroraSupportConfig.TIKTOK_URL);

        // Construct synthetic test secrets via concatenation (never literal credentials).
        String fakeJwt = "eyJhbGciOiJIUzI1NiJ9" + ".eyJzdWIiOiIxMjM0NTY3ODkwIn0" + ".SflKxwRJSMeKKF2QT4fwpMeJf36POk6yJV_adQssw5c";
        String fakeMeta = "EAA" + "GNO4a7B2IBABZ1234567890ABCDEFGHIJKLMN";
        String fakeGh = "ghp" + "_" + "0123456789abcdefghijklmnopqrstuvwxyz";
        String fakeAws = "AKIA" + "0123456789ABCDEF";
        String fakeGoogle = "AIza" + "SyDummyTestKey0123456789abcdefghijk";
        String fakeSk = "sk-" + "proj-0123456789abcdefghijklmnopqrstuvwxyz";
        String fakeTg = "123456789" + ":AAHfakeBotToken0123456789abcdefghijklm";

        String noisyCrash =
            "Authorization: Bearer secret_bearer_token_987654321\n"
            + "Cookie: sessionid=supersecretcookie123; csrftoken=xyz999\n"
            + "JWT=" + fakeJwt + "\n"
            + "Meta=" + fakeMeta + " GH=" + fakeGh + " AWS=" + fakeAws + "\n"
            + "Google=" + fakeGoogle + " OpenAI=" + fakeSk + " Bot=" + fakeTg + "\n"
            + "URL=https://api.example.com/v1?access_token=tok_live_9999&user=ok\n"
            + "JSON={\"password\":\"mySecretPass!\",\"session_id\":\"sess_12345\"}\n"
            + "Email=victim.user@private-mail.org Phone=+84 912 345 6789 IMEI=356938035643809\n"
            + "UUID=550e8400-e29b-41d4-a716-446655440000 Host=https://192.168.1.42:8443/api\n"
            + "Path=/data/user/0/com.instagram.android/files/token.dat\n"
            + "AppVersion=457.0.0.55.73 Bundle=v1.66.0";

        String clean = AuroraRedactor.redact(noisyCrash);
        assertFalse(clean.contains("secret_bearer_token_987654321"));
        assertFalse(clean.contains("supersecretcookie123"));
        assertFalse(clean.contains(fakeJwt));
        assertFalse(clean.contains(fakeMeta));
        assertFalse(clean.contains(fakeGh));
        assertFalse(clean.contains(fakeAws));
        assertFalse(clean.contains(fakeGoogle));
        assertFalse(clean.contains(fakeSk));
        assertFalse(clean.contains(fakeTg));
        assertFalse(clean.contains("tok_live_9999"));
        assertFalse(clean.contains("mySecretPass!"));
        assertFalse(clean.contains("victim.user@private-mail.org"));
        assertFalse(clean.contains("912 345 6789"));
        assertFalse(clean.contains("356938035643809"));
        assertFalse(clean.contains("550e8400-e29b-41d4-a716-446655440000"));
        assertFalse(clean.contains("192.168.1.42"));
        assertFalse(clean.contains("/data/user/0/"));
        // Preserves authentic non-sensitive version metadata!
        assertTrue(clean.contains("457.0.0.55.73"));
        assertTrue(clean.contains("v1.66.0"));

        // Diagnostic report builder respects opt-in toggles & URL length fallback.
        AuroraDiagnosticReport.SupportContext ctx = new AuroraDiagnosticReport.SupportContext(
            "Instagram X0R", "com.instagram.android.x0r", "457.0.0.55.73", "1.66.0",
            42, 108, "hide_ads,download_media", "Android 15", 35,
            "Xiaomi 22081212G", "arm64-v8a", "ar", noisyCrash, "2026-12-08T14:00:00Z");

        AuroraDiagnosticReport.ReportDraft draft = new AuroraDiagnosticReport.ReportDraft();
        draft.categoryLabel = "App crash";
        draft.summary = "Startup crash with user@example.com";
        draft.stepsOrDetails = "Open app on Arabic locale";
        draft.includeDeviceMeta = true;
        draft.includePatchMeta = true;
        draft.includeCrashExcerpt = false;

        String title = AuroraDiagnosticReport.buildIssueTitle(ctx, draft);
        assertTrue(title.startsWith("[Bug][Instagram X0R]"));
        assertFalse(title.contains("user@example.com"));

        String emailSubject = AuroraDiagnosticReport.buildEmailSubject(ctx, draft);
        assertTrue(emailSubject.startsWith("[Patch Bug Report] Instagram X0R"));

        draft.isTranslationIssue = true;
        assertTrue(AuroraDiagnosticReport.buildEmailSubject(ctx, draft).startsWith("[Translation Issue]"));
        draft.isTranslationIssue = false;
        draft.isFeatureRequest = true;
        assertTrue(AuroraDiagnosticReport.buildEmailSubject(ctx, draft).startsWith("[Feature Request]"));
        draft.isFeatureRequest = false;

        String bodyNoCrash = AuroraDiagnosticReport.buildMarkdownBody(ctx, draft);
        assertTrue(bodyNoCrash.contains("com.instagram.android.x0r"));
        assertTrue(bodyNoCrash.contains("42 / 108"));
        assertTrue(bodyNoCrash.contains("(RTL)"));
        assertFalse(bodyNoCrash.contains("Redacted Last Error Excerpt"));

        draft.includeCrashExcerpt = true;
        String bodyWithCrash = AuroraDiagnosticReport.buildMarkdownBody(ctx, draft);
        assertTrue(bodyWithCrash.contains("Redacted Last Error Excerpt"));
        assertFalse(bodyWithCrash.contains("supersecretcookie123"));

        // Normal URL stays inline; huge body triggers safe clipboard fallback.
        AuroraDiagnosticReport.GitHubLaunchSpec shortSpec =
            AuroraDiagnosticReport.buildGitHubIssueUrl(title, "Short body", false);
        assertFalse(shortSpec.bodyCopiedFallback);
        assertTrue(shortSpec.url.startsWith(AuroraSupportConfig.GITHUB_NEW_ISSUE_URL));
        assertTrue(shortSpec.url.contains("body=Short%20body"));

        StringBuilder huge = new StringBuilder();
        for (int i = 0; i < 600; i++) huge.append("line ").append(i).append(" diagnostic payload\n");
        AuroraDiagnosticReport.GitHubLaunchSpec longSpec =
            AuroraDiagnosticReport.buildGitHubIssueUrl(title, huge.toString(), false);
        assertTrue(longSpec.bodyCopiedFallback);
        assertTrue(longSpec.url.length() <= AuroraSupportConfig.MAX_GITHUB_URL_LENGTH);
        assertFalse(longSpec.url.contains("&body="));
    }

    @Test
    public void redactorHardeningReDosHeaderKeysPhonesPemAndDiagnosticFormatting() {
        // 1. ReDoS linear-time guard: warm up classload, then verify adversarial email prefixes run in < 200 ms.
        AuroraRedactor.redact("warmup user@example.com");
        StringBuilder hostile = new StringBuilder(12020);
        for (int i = 0; i < 6000; i++) hostile.append("a.");
        hostile.append("@not-a-valid-tld");
        long t0 = System.nanoTime();
        String out = AuroraRedactor.redact(hostile.toString());
        long elapsedMs = (System.nanoTime() - t0) / 1_000_000L;
        assertTrue("ReDoS regression in AuroraRedactor (" + elapsedMs + " ms)", elapsedMs < 200L);
        assertFalse(out.isEmpty());

        // 2. Prefixed log headers, Meta cookies, E.164 unseparated phones, camelCase & escaped JSON secrets,
        //    URL userinfo credentials, PEM private keys, Discord O-prefix token, and desktop paths.
        String fakePem = "-----" + "BEGIN RSA PRIVATE KEY" + "-----\nMIIEpAIBAAKCAQEAtest\n-----"
            + "END RSA PRIVATE KEY" + "-----";
        String fakeDiscordO = "O" + "TMxMjM0NTY3ODkwMTIzNDU2Nzg.GbCdEf.0123456789abcdefghijklmnopqrs";
        String tricky =
            "12-08 16:00 OkHttp: Cookie: c_user=1000999888777; xs=secret_xs_token_xyz\n"
            + "  Authorization: Bearer prefixed_bearer_secret_999\n"
            + "Proxy=https://alice:hunter2pass@proxy.internal:8080/v1\n"
            + "JSON={\"accessToken\":\"camel_secret_888\",\"apiKey\":\"escaped\\\"secret\\\"val\"}\n"
            + "Phone=+84912345678 Discord=" + fakeDiscordO + "\n"
            + fakePem + "\n"
            + "WinPath=C:\\Users\\alice\\AppData\\Local\\secret.txt MacPath=/Users/bob/notes.txt "
            + "Uuid=550e8400-e29b-41d4-a716-446655440000";

        String redactedAll = AuroraRedactor.redact(tricky);
        assertFalse(redactedAll.contains("1000999888777"));
        assertFalse(redactedAll.contains("secret_xs_token_xyz"));
        assertFalse(redactedAll.contains("prefixed_bearer_secret_999"));
        assertFalse(redactedAll.contains("alice:hunter2pass"));
        assertFalse(redactedAll.contains("camel_secret_888"));
        assertFalse(redactedAll.contains("escaped\\\"secret\\\"val"));
        assertFalse(redactedAll.contains("+84912345678"));
        assertFalse(redactedAll.contains(fakeDiscordO));
        assertFalse(redactedAll.contains("MIIEpAIBAAKCAQEAtest"));
        assertFalse(redactedAll.contains("C:\\Users\\alice"));
        assertFalse(redactedAll.contains("/Users/bob"));

        // redactSecrets() (applied to edited preview before submit) must also strip UUID & desktop paths.
        String redactedSecrets = AuroraRedactor.redactSecrets(tricky);
        assertFalse(redactedSecrets.contains("550e8400-e29b-41d4-a716-446655440000"));
        assertFalse(redactedSecrets.contains("C:\\Users\\alice"));
        assertFalse(redactedSecrets.contains("/Users/bob"));
        assertFalse(redactedSecrets.contains("secret_xs_token_xyz"));
        assertFalse(redactedSecrets.contains("alice:hunter2pass"));

        // 3. Single-line subject/title flattening & no double-v ("vv1.66.0").
        AuroraDiagnosticReport.SupportContext vCtx = new AuroraDiagnosticReport.SupportContext(
            "Instagram X0R", "com.instagram.x0r", "v457.0.0", "v1.66.0",
            10, 20, "", "Android 15", 35, "Xiaomi", "arm64-v8a", "en", "", "");
        AuroraDiagnosticReport.ReportDraft nlDraft = new AuroraDiagnosticReport.ReportDraft();
        nlDraft.categoryLabel = "Bug\r\nHeader";
        nlDraft.summary = "Line1\nLine2\r\nLine3";
        String flatTitle = AuroraDiagnosticReport.buildIssueTitle(vCtx, nlDraft);
        String flatSubject = AuroraDiagnosticReport.buildEmailSubject(vCtx, nlDraft);
        String flatBody = AuroraDiagnosticReport.buildMarkdownBody(vCtx, nlDraft);
        assertFalse(flatTitle.contains("\n"));
        assertFalse(flatTitle.contains("\r"));
        assertFalse(flatSubject.contains("\n"));
        assertFalse(flatSubject.contains("\r"));
        assertFalse(flatBody.contains("vv1.66.0"));
        assertTrue(flatBody.contains("v1.66.0"));

        // 4. WCAG AA 4.5:1 floor on textMuted across all 14 themes & surface modes.
        for (int preset = 0; preset < AuroraConfig.THEME_COUNT; preset++) {
            for (int mode = AuroraConfig.SURFACE_DARK; mode <= AuroraConfig.SURFACE_AMOLED; mode++) {
                AuroraConfig c = new AuroraConfig();
                c.themePreset = preset;
                c.surfaceMode = mode;
                AuroraTokens.AuroraPalette pal = AuroraTokens.resolvePure(
                    mode != AuroraConfig.SURFACE_LIGHT, 0, 0, c, TEST_BRAND);
                double cr = AuroraTokens.contrastRatio(pal.textMuted, pal.cardBase);
                assertTrue("textMuted WCAG contrast < 4.5 for preset=" + preset + " mode=" + mode + " (" + cr + ")",
                    cr >= 4.49);
            }
        }
    }

    @Test
    public void universalLocaleRegistryRtlBidiAndLanguagePackOverride() {
        assertTrue(AuroraLocaleRegistry.TOTAL_DISCOVERED_LOCALES >= 600);
        java.util.List<AuroraLocaleRegistry.GlobalLocaleEntry> all = AuroraLocaleRegistry.allLocales();
        assertEquals(AuroraLocaleRegistry.TOTAL_DISCOVERED_LOCALES, all.size());

        // RTL script & language detection across global scripts
        assertTrue(AuroraLocaleRegistry.isRtlLocale("ar"));
        assertTrue(AuroraLocaleRegistry.isRtlLocale("fa"));
        assertTrue(AuroraLocaleRegistry.isRtlLocale("he"));
        assertTrue(AuroraLocaleRegistry.isRtlLocale("ur"));
        assertTrue(AuroraLocaleRegistry.isRtlLocale("ckb-Arab"));
        assertTrue(AuroraLocaleRegistry.isRtlLocale("ff-Adlm"));
        assertFalse(AuroraLocaleRegistry.isRtlLocale("vi"));
        assertFalse(AuroraLocaleRegistry.isRtlLocale("ja"));

        // Bidi isolation for mixed-direction strings
        assertEquals("\u2068v1.66.0\u2069", AuroraI18n.bidiIsolate("v1.66.0", true));
        assertEquals("v1.66.0", AuroraI18n.bidiIsolate("v1.66.0", false));

        // Locale-aware formatting & NFC normalization
        assertFalse(AuroraI18n.formatNumber("en", 12345).isEmpty());
        assertFalse(AuroraI18n.formatPercent("vi", 0.95).isEmpty());
        assertEquals(0, AuroraI18n.compareLocaleAware("en", "Aurora", "aurora"));
        assertEquals("\u00e9", AuroraI18n.normalizeNfc("e\u0301"));

        // Data-only language pack in-memory override & cleanup
        try {
            java.util.HashMap<String, String> pack = new java.util.HashMap<>();
            pack.put("close", "CustomClosePack");
            AuroraLanguagePackManager.registerInMemoryPack("eu", pack);
            assertEquals("CustomClosePack", AuroraGlobalStrings.get("eu", AuroraGlobalStrings.K_CLOSE));
        } finally {
            AuroraLanguagePackManager.clearInMemoryPacks();
        }
    }

    @Test
    public void favoriteAndRecentLanguagesAvoidApi26StringJoinAndDiagnosticsDismissalWatermarkWorks() {
        AuroraConfig.clearForTests();
        assertTrue(AuroraConfig.toggleFavoriteLanguage(null, "vi"));
        assertTrue(AuroraConfig.toggleFavoriteLanguage(null, "ja"));
        assertTrue(AuroraConfig.isFavoriteLanguage(null, "vi"));
        assertTrue(AuroraConfig.isFavoriteLanguage(null, "ja"));
        assertFalse(AuroraConfig.toggleFavoriteLanguage(null, "vi"));
        assertFalse(AuroraConfig.isFavoriteLanguage(null, "vi"));

        AuroraConfig.recordRecentLanguage(null, "ar");
        AuroraConfig.recordRecentLanguage(null, "vi");
        java.util.List<String> recents = AuroraConfig.getRecentLanguages(null);
        assertEquals(2, recents.size());
        assertEquals("vi", recents.get(0));
        assertEquals("ar", recents.get(1));

        // Frame timing returns non-null idempotent cancel handle on pure JVM
        Runnable cancel = AuroraMotion.measureFrameTiming((android.content.Context) null, 8, null);
        assertNotNull(cancel);
        cancel.run();
        cancel.run();

        // Clearing diagnostics advances dismissed-exit watermark cleanly
        AuroraDiagnosticReport.clearRecordedErrorForTests();
        assertEquals(0L, AuroraDiagnosticReport.getDismissedExitTimestampMs(null));
        AuroraDiagnosticReport.clearAllSavedDiagnostics(null);
        assertTrue(AuroraDiagnosticReport.getDismissedExitTimestampMs(null) > 0L);
    }

    @Test
    public void adaptivePerformanceGovernorThrottlesWithoutMutatingSavedConfigAndThemeShareCodesRoundTrip() {
        AuroraPerformanceGovernor.clearForTests();
        AuroraMotion.clearFrameTimingForTests();

        AuroraConfig ultra = new AuroraConfig();
        ultra.perfMode = AuroraConfig.PERF_ULTRA;
        ultra.blurDp = 18;
        ultra.glowPct = 85;
        ultra.ambientEffects = true;

        AuroraMotion.FrameTimingSample smooth = new AuroraMotion.FrameTimingSample(12, 118f, 9.2f, 0);
        AuroraPerformanceGovernor.Decision normal = AuroraPerformanceGovernor.evaluate(
            ultra, false, AuroraPerformanceGovernor.THERMAL_NONE, smooth, 120f);
        assertEquals(AuroraPerformanceGovernor.TIER_NONE, normal.tier);
        assertSame(ultra, normal.effectiveConfig);

        AuroraPerformanceGovernor.Decision conserve = AuroraPerformanceGovernor.evaluate(
            ultra, true, AuroraPerformanceGovernor.THERMAL_NONE, smooth, 120f);
        assertEquals(AuroraPerformanceGovernor.TIER_CONSERVE, conserve.tier);
        assertFalse(conserve.effectiveConfig.isAgslShaderEligible());
        assertTrue(conserve.effectiveConfig.effectiveBlurDp() <= 8);
        assertFalse(conserve.effectiveConfig.effectiveAmbientEnabled());
        assertEquals(AuroraConfig.PERF_ULTRA, ultra.perfMode);
        assertTrue(ultra.ambientEffects);

        AuroraMotion.FrameTimingSample janky = new AuroraMotion.FrameTimingSample(10, 42f, 34.0f, 5);
        AuroraPerformanceGovernor.Decision guard = AuroraPerformanceGovernor.evaluate(
            ultra, false, AuroraPerformanceGovernor.THERMAL_NONE, janky, 120f);
        assertEquals(AuroraPerformanceGovernor.TIER_THERMAL_GUARD, guard.tier);
        assertEquals(0, guard.effectiveConfig.effectiveBlurDp());
        assertFalse(guard.effectiveConfig.effectiveAmbientEnabled());
        assertEquals(AuroraConfig.PERF_ULTRA, ultra.perfMode);

        AuroraPerformanceGovernor.Decision hot = AuroraPerformanceGovernor.evaluate(
            ultra, false, AuroraPerformanceGovernor.THERMAL_SEVERE, smooth, 60f);
        assertEquals(AuroraPerformanceGovernor.TIER_THERMAL_GUARD, hot.tier);
        assertEquals("THERMAL_GUARD", AuroraPerformanceGovernor.tierLabel(hot.tier));
        assertEquals("SEVERE", AuroraPerformanceGovernor.thermalLabel(hot.thermalStatus));

        // Compact CRC32-verified cross-app X0R1 theme share code round-trip + tamper rejection.
        AuroraConfig custom = new AuroraConfig();
        custom.perfMode = AuroraConfig.PERF_CUSTOM;
        custom.themePreset = AuroraConfig.THEME_CYBER_NEON;
        custom.surfaceMode = AuroraConfig.SURFACE_AMOLED;
        custom.materialYou = true;
        custom.customAccent = 0xFF00F0FF;
        custom.customSecondary = 0xFFFF2A85;
        custom.customBg = 0xFF000000;
        custom.customSurface = 0xFF101828;
        custom.transparencyPct = 22;
        custom.glassPct = 84;
        custom.blurDp = 16;
        custom.glowPct = 72;
        custom.shadowPct = 58;
        custom.cornerRadiusDp = 24;
        custom.density = AuroraConfig.DENSITY_SPACIOUS;
        custom.iconStyle = AuroraConfig.ICON_HOLOGRAPHIC;
        custom.motionSpeedPct = 150;
        custom.motionIntensity = AuroraConfig.MOTION_SUBTLE;
        custom.ambientEffects = true;
        custom.haptics = false;
        custom.highRefreshRate = true;
        custom.bannerStyle = AuroraConfig.BANNER_STYLE_COMPACT;
        custom.bannerGlow = false;

        String code = custom.toShareCode();
        assertTrue("Expected X0R1- prefix: " + code, code.startsWith(AuroraConfig.SHARE_CODE_PREFIX));
        assertTrue("Expected compact share code <= 60 chars, got " + code.length(), code.length() <= 60);

        AuroraConfig.clearForTests();
        assertTrue(AuroraConfig.importJson(null, code));
        AuroraConfig decoded = AuroraConfig.load(null);
        assertEquals(custom.perfMode, decoded.perfMode);
        assertEquals(custom.themePreset, decoded.themePreset);
        assertEquals(custom.surfaceMode, decoded.surfaceMode);
        assertEquals(custom.materialYou, decoded.materialYou);
        assertEquals(custom.customAccent, decoded.customAccent);
        assertEquals(custom.customSecondary, decoded.customSecondary);
        assertEquals(custom.customBg, decoded.customBg);
        assertEquals(custom.customSurface, decoded.customSurface);
        assertEquals(custom.transparencyPct, decoded.transparencyPct);
        assertEquals(custom.glassPct, decoded.glassPct);
        assertEquals(custom.blurDp, decoded.blurDp);
        assertEquals(custom.glowPct, decoded.glowPct);
        assertEquals(custom.shadowPct, decoded.shadowPct);
        assertEquals(custom.cornerRadiusDp, decoded.cornerRadiusDp);
        assertEquals(custom.density, decoded.density);
        assertEquals(custom.iconStyle, decoded.iconStyle);
        assertEquals(custom.motionSpeedPct, decoded.motionSpeedPct);
        assertEquals(custom.motionIntensity, decoded.motionIntensity);
        assertEquals(custom.ambientEffects, decoded.ambientEffects);
        assertEquals(custom.haptics, decoded.haptics);
        assertEquals(custom.highRefreshRate, decoded.highRefreshRate);
        assertEquals(custom.bannerStyle, decoded.bannerStyle);
        assertEquals(custom.bannerGlow, decoded.bannerGlow);

        char flipped = code.charAt(10) == 'A' ? 'B' : 'A';
        String tampered = code.substring(0, 10) + flipped + code.substring(11);
        assertNull(AuroraConfig.decodeShareCodeOrNull(tampered));
        assertFalse(AuroraConfig.importJson(null, tampered));
    }

    @Test
    public void unifiedAutoDetectLanguageBadgeAndSupportFeedbackGuideContracts() {
        java.util.Locale prev = java.util.Locale.getDefault();
        try {
            // Auto mode detects Vietnamese device cleanly (compact ISO code prevents half-width pill truncation)
            java.util.Locale.setDefault(new java.util.Locale("vi", "VN"));
            String viAutoBadge = AuroraI18n.formatUnifiedLanguageBadge(AuroraI18n.LANG_AUTO);
            assertTrue("Expected Vietnamese auto badge, got: " + viAutoBadge,
                viAutoBadge.contains("T\u1ef1 \u0111\u1ed9ng") && viAutoBadge.contains("VI"));

            // Auto mode detects foreign/international devices cleanly
            java.util.Locale.setDefault(java.util.Locale.US);
            String enAutoBadge = AuroraI18n.formatUnifiedLanguageBadge(AuroraI18n.LANG_AUTO);
            assertTrue("Expected English auto badge, got: " + enAutoBadge,
                enAutoBadge.startsWith("Auto") && enAutoBadge.contains("EN"));

            java.util.Locale.setDefault(java.util.Locale.JAPAN);
            String jaAutoBadge = AuroraI18n.formatUnifiedLanguageBadge(AuroraI18n.LANG_AUTO);
            assertTrue("Expected Japanese auto badge, got: " + jaAutoBadge,
                jaAutoBadge.startsWith("Auto") && jaAutoBadge.contains("JA"));

            // Explicit overrides show native name + BCP-47 code
            assertEquals("Ti\u1ebfng Vi\u1ec7t \u2022 VI", AuroraI18n.formatUnifiedLanguageBadge("vi"));
            assertEquals("\u65e5\u672c\u8a9e \u2022 JA", AuroraI18n.formatUnifiedLanguageBadge("ja"));

            // Unified subtitle hints are concise, non-truncating & localized
            assertTrue(AuroraI18n.formatUnifiedLanguageHint("vi").contains("\u0110\u1ed5i"));
            assertTrue(AuroraI18n.formatUnifiedLanguageHint("en").contains("Switch"));
            assertTrue(AuroraI18n.formatUnifiedLanguageHint("de").contains("Sprachen"));
            assertTrue(AuroraI18n.formatUnifiedLanguageHint("tr").contains("De\u011fi\u015ftir"));
            assertTrue(AuroraI18n.formatUnifiedLanguageHint("ja").contains("+"));
            assertEquals("Support & Logs", AuroraI18n.formatCompactSupportTitle("en"));
            assertEquals("Hilfe & Logs", AuroraI18n.formatCompactSupportTitle("de"));
            assertEquals("\u30b5\u30dd\u30fc\u30c8\u3068\u30ed\u30b0", AuroraI18n.formatCompactSupportTitle("ja"));

            // Hero version compaction prevents 120Hz truncation & perf badge removes bilingual duplication
            assertEquals("8.3.0", AuroraHubChrome.compactHostVersion("8.3.0.1035852144"));
            assertEquals("9.95.0", AuroraHubChrome.compactHostVersion("9.95.0 build 3 74836"));
            assertEquals("C\u00e2n b\u1eb1ng", AuroraHubChrome.compactPerfBadge("BALANCED \u2022 C\u00e2n b\u1eb1ng"));
        } finally {
            java.util.Locale.setDefault(prev);
        }

        // Localized troubleshooting checklists (VI, TR, EN)
        String viChecks = AuroraDiagnosticReport.buildTroubleshootingChecklist("vi");
        String trChecks = AuroraDiagnosticReport.buildTroubleshootingChecklist("tr");
        String enChecks = AuroraDiagnosticReport.buildTroubleshootingChecklist("en");
        assertTrue(viChecks.length() > 40);
        assertTrue(trChecks.length() > 40);
        assertTrue(enChecks.length() > 40);
        assertFalse(viChecks.equals(enChecks));
        assertFalse(trChecks.equals(enChecks));

        // Clear 3-step GitHub + Telegram log export guide (zero fabricated t.me URLs)
        String viGuide = AuroraDiagnosticReport.buildFeedbackGuideText("vi", "com.google.android.apps.photos");
        String enGuide = AuroraDiagnosticReport.buildFeedbackGuideText("en", "com.netflix.mediaclient");
        assertTrue(viGuide.contains("GitHub") && viGuide.contains("Telegram") && viGuide.contains("KazeXorDiagnostics"));
        assertTrue(viGuide.contains("com.google.android.apps.photos"));
        assertTrue(enGuide.contains("GitHub") && enGuide.contains("Telegram") && enGuide.contains("com.netflix.mediaclient"));
        assertFalse("Guide must never fabricate t.me URLs", viGuide.toLowerCase(java.util.Locale.ROOT).contains("t.me/"));
        assertFalse("Guide must never fabricate t.me URLs", enGuide.toLowerCase(java.util.Locale.ROOT).contains("t.me/"));

        // Export location hint formatting
        java.io.File sample = new java.io.File("kazexor-diagnostic-sample.zip");
        String hint = AuroraDiagnosticReport.formatExportLocationHint(null, sample);
        assertTrue(hint.contains("kazexor-diagnostic-sample.zip"));

        // Per-app SupportDiagnosticsProvider registration and removal
        AuroraSupportCenterDialog.registerDiagnosticsProvider("UnitTestApp",
            new AuroraSupportCenterDialog.SupportDiagnosticsProvider() {
                @Override public String getNonSensitiveFlagsSummary() { return "paused=false, active=10/19"; }
                @Override public String getLastErrorExcerpt() { return "sample redacted error"; }
            });
        AuroraSupportCenterDialog.registerDiagnosticsProvider("UnitTestApp", null);
    }

    @Test
    public void auroraV5MultilingualOnOffBehaviorLabelsAndFallbacks() {
        String[] langs = { "vi", "en", "tr", "de", "fr", "es", "ja", "ko", "zh-CN", "zh-TW", "ar", "ru", "id", "th" };
        for (String lang : langs) {
            String on = AuroraI18n.labelWhenOn(lang);
            String off = AuroraI18n.labelWhenOff(lang);
            String stOn = AuroraI18n.labelStateOn(lang);
            String stOff = AuroraI18n.labelStateOff(lang);
            String rst = AuroraI18n.labelRestartPill(lang);
            String live = AuroraI18n.labelInstantPill(lang);
            String inUse = AuroraI18n.labelInUsePill(lang);
            String sel = AuroraI18n.labelSelectedCount(lang, 3, 5);
            String fb = AuroraI18n.defaultWhenOffFallback(lang, "Photos");

            assertNotNull(on); assertFalse("Empty whenOn for " + lang, on.trim().isEmpty());
            assertNotNull(off); assertFalse("Empty whenOff for " + lang, off.trim().isEmpty());
            assertNotEquals("whenOn and whenOff must differ for " + lang, on, off);
            assertNotEquals("stateOn and stateOff must differ for " + lang, stOn, stOff);
            assertFalse(rst.trim().isEmpty());
            assertFalse(live.trim().isEmpty());
            assertFalse(inUse.trim().isEmpty());
            assertTrue("Selected counter missing fraction for " + lang + ": " + sel, sel.contains("3 / 5"));
            assertTrue("Fallback must reference app name for " + lang, fb.contains("Photos"));
        }
        // Verify distinct localized scripts (non-English fallback leak check)
        assertEquals("Khi B\u1eacT", AuroraI18n.labelWhenOn("vi"));
        assertEquals("Khi T\u1eaeT", AuroraI18n.labelWhenOff("vi"));
        assertEquals("Wenn EIN", AuroraI18n.labelWhenOn("de"));
        assertEquals("Wenn AUS", AuroraI18n.labelWhenOff("de"));
        assertEquals("\u30aa\u30f3\u6642", AuroraI18n.labelWhenOn("ja"));
        assertEquals("\u0639\u0646\u062f \u0627\u0644\u062a\u0634\u063a\u064a\u0644", AuroraI18n.labelWhenOn("ar"));
    }
}
