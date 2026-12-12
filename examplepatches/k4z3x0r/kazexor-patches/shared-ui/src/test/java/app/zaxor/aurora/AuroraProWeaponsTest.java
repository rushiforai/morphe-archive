/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.aurora;

import org.junit.Before;
import org.junit.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/** Unit tests for shared-ui v5.0 Pro-Grade weapons: Safe Mode, Hook Health &amp; Portable .kxprof Backup. */
public final class AuroraProWeaponsTest {

    @Before
    public void reset() {
        AuroraSafeMode.resetForTests();
        AuroraHookHealth.resetForTests();
        AuroraProfileBackup.resetForTests();
        AuroraPresetProfiles.resetForTests();
        AuroraCrashFlightRecorder.resetForTests();
    }

    @Test
    public void safeModePersistsInMemoryAndNotifiesRegisteredHandlers() {
        final boolean[] observed = { false };
        AuroraSafeMode.registerAppHandler("TestApp", (ctx, enabled) -> observed[0] = enabled);
        assertFalse(AuroraSafeMode.isActive());

        AuroraSafeMode.setEnabled(null, true);
        assertTrue(AuroraSafeMode.isActive());
        assertTrue(observed[0]);

        AuroraSafeMode.setEnabled(null, false);
        assertFalse(AuroraSafeMode.isActive());
        assertFalse(observed[0]);
    }

    @Test
    public void hookHealthTracksHitsCrashGuardAndRedactsPii() {
        assertEquals(100, AuroraHookHealth.computeHealthScore(false));
        AuroraHookHealth.recordHookHit("Privacy");
        AuroraHookHealth.recordHookHit("Privacy");
        AuroraHookHealth.recordHookHit("Media");
        assertEquals(3, AuroraHookHealth.totalHookHits());

        String fakeTok = "ghp_" + "1234567890abcdefghij1234567890abcdef";
        AuroraHookHealth.recordCrashGuarded("ChatHook",
            new IllegalStateException("user=alice@example.com token=" + fakeTok));
        assertEquals(1, AuroraHookHealth.guardedCrashCount());
        assertEquals(90, AuroraHookHealth.computeHealthScore(false));

        String report = AuroraHookHealth.buildRedactedReport("Zalo X0R", 15, 20, false, false);
        assertTrue(report.contains("90/100"));
        assertTrue(report.contains("Privacy=2"));
        assertFalse("Email must be redacted", report.contains("alice@example.com"));
        assertFalse("Token must be redacted", report.contains(fakeTok));
    }

    @Test
    public void profileBackupRoundTripsNonSensitivePrefsAndStripsSecretsAndDetectsTamper() {
        AuroraConfig cfg = new AuroraConfig();
        cfg.perfMode = AuroraConfig.PERF_ULTRA;
        cfg.themePreset = AuroraConfig.THEME_CYBER_NEON;
        cfg.surfaceMode = AuroraConfig.SURFACE_AMOLED;

        Map<String, Object> prefs = new LinkedHashMap<>();
        prefs.put("ghost_mode_enabled", Boolean.TRUE);
        prefs.put("refresh_rate_hz", 120);
        prefs.put("custom_label", "Zalo X0R");
        // Sensitive keys that MUST be stripped automatically:
        prefs.put("local_kxv_pin_hash", "deadbeef");
        prefs.put("local_kxv_pin_salt", "cafebabe");
        prefs.put("decoy_pin_hash", "12345678");
        prefs.put("auth_session_token", "super_secret_token");

        String exported = AuroraProfileBackup.exportProfile("Zalo X0R", cfg, prefs);
        assertTrue(exported.startsWith(AuroraProfileBackup.MAGIC_PREFIX));
        assertFalse(exported.contains("deadbeef"));
        assertFalse(exported.contains("super_secret_token"));

        Map<String, Object> outAurora = new LinkedHashMap<>();
        Map<String, Object> outApp = new LinkedHashMap<>();
        AuroraProfileBackup.ImportResult ok = AuroraProfileBackup.parseProfile(exported, outAurora, outApp);
        assertTrue(ok.ok);
        assertEquals("Zalo X0R", ok.appTag);
        assertEquals(Boolean.TRUE, outApp.get("ghost_mode_enabled"));
        assertEquals(120, outApp.get("refresh_rate_hz"));
        assertEquals("Zalo X0R", outApp.get("custom_label"));
        assertFalse(outApp.containsKey("local_kxv_pin_hash"));
        assertFalse(outApp.containsKey("auth_session_token"));

        // Flip 1 character in payload -> CRC-32 must reject
        String tampered = exported.substring(0, exported.length() - 2)
            + (exported.charAt(exported.length() - 2) == 'A' ? 'B' : 'A')
            + exported.charAt(exported.length() - 1);
        AuroraProfileBackup.ImportResult bad = AuroraProfileBackup.parseProfile(tampered, outAurora, outApp);
        assertFalse(bad.ok);
        assertTrue(bad.error.contains("CRC-32"));
    }

    @Test
    public void presetProfilesApplyVisualAndAppHandlerAndUndoCleanly() {
        final String[] lastScenario = { "" };
        AuroraPresetProfiles.registerAppHandler("Zalo X0R", (ctx, presetId) -> {
            lastScenario[0] = presetId;
            return 4;
        });

        AuroraConfig cfg = new AuroraConfig();
        AuroraPresetProfiles.applyAuroraVisualPreset(cfg, AuroraPresetProfiles.PRESET_OLED_SMOOTH);
        assertEquals(AuroraConfig.SURFACE_AMOLED, cfg.surfaceMode);
        assertEquals(AuroraConfig.PERF_ULTRA, cfg.perfMode);
        assertTrue(cfg.highRefreshRate);

        AuroraPresetProfiles.applyAuroraVisualPreset(cfg, AuroraPresetProfiles.PRESET_BATTERY_SAVER);
        assertEquals(AuroraConfig.PERF_MINIMAL, cfg.perfMode);
        assertFalse(cfg.highRefreshRate);

        AuroraPresetProfiles.ApplyResult res = AuroraPresetProfiles.applyPreset(
            null, "Zalo X0R", AuroraPresetProfiles.PRESET_STEALTH);
        assertTrue(res.ok);
        assertEquals(4, res.appTogglesUpdated);
        assertTrue(res.snapshotSaved);
        assertEquals(AuroraPresetProfiles.PRESET_STEALTH, lastScenario[0]);
        assertTrue(AuroraPresetProfiles.hasUndoSnapshot(null, "Zalo X0R"));

        AuroraProfileBackup.ImportResult undone = AuroraPresetProfiles.undoLastPreset(null, "Zalo X0R");
        assertTrue(undone.ok);
        assertFalse(AuroraPresetProfiles.hasUndoSnapshot(null, "Zalo X0R"));
    }

    @Test
    public void crashFlightRecorderDetectsRapidLoopAndIsolatesSuspect() {
        final String[] disabledId = { "" };
        AuroraCrashFlightRecorder.registerIsolator("Netflix X0R", (ctx, featureId) -> {
            disabledId[0] = featureId;
            return true;
        });

        AuroraCrashFlightRecorder.recordFeatureToggle("Netflix X0R", "oled_cinema", "OLED Cinema", true);
        AuroraCrashFlightRecorder.recordFeatureToggle("Netflix X0R", "quote_lab", "Quote Study Lab", true);

        boolean firstLoop = AuroraCrashFlightRecorder.recordFaultEvent(
            null, "Netflix X0R", "PlayerHook", new IllegalStateException("first fault"), 10_000L);
        assertFalse(firstLoop);
        assertFalse(AuroraCrashFlightRecorder.hasSuspectedCulprit(null));

        boolean secondLoop = AuroraCrashFlightRecorder.recordFaultEvent(
            null, "Netflix X0R", "PlayerHook", new IllegalStateException("second fault"), 15_000L);
        assertTrue(secondLoop);
        assertTrue(AuroraCrashFlightRecorder.hasSuspectedCulprit(null));
        assertEquals("quote_lab", AuroraCrashFlightRecorder.getSuspectedFeatureId(null));

        String appendix = AuroraCrashFlightRecorder.buildFlightRecorderAppendix(false);
        assertTrue(appendix.contains("quote_lab"));

        assertTrue(AuroraCrashFlightRecorder.isolateSuspectedFeature(null, "Netflix X0R"));
        assertEquals("quote_lab", disabledId[0]);
        assertFalse(AuroraCrashFlightRecorder.hasSuspectedCulprit(null));
    }

    @Test
    public void updateRadarValidatesHostComparesSemVerAndParsesBundleJson() {
        assertTrue(AuroraUpdateRadar.isAllowedUpdateUrl(AuroraUpdateRadar.OFFICIAL_BUNDLE_MANIFEST_URL));
        assertFalse(AuroraUpdateRadar.isAllowedUpdateUrl("http://raw.githubusercontent.com/x/y"));
        assertFalse(AuroraUpdateRadar.isAllowedUpdateUrl("https://evil.example.com/patches-bundle.json"));

        assertTrue(AuroraUpdateRadar.compareSemVer("1.102.0", "1.101.1") > 0);
        assertTrue(AuroraUpdateRadar.compareSemVer("v1.102.0", "1.102.0-dev.1") > 0);
        assertEquals(0, AuroraUpdateRadar.compareSemVer("v1.101.1", "1.101.1"));
        assertTrue(AuroraUpdateRadar.compareSemVer("1.100.9", "1.101.0") < 0);

        String sample = "{\n"
            + "  \"created_at\": \"2026-12-11T00:47:42\",\n"
            + "  \"description\": \"Line1\\nLine2\",\n"
            + "  \"download_url\": \"https://github.com/k4z3x0r/kazexor-patches/releases/download/v1.102.0/patches-1.102.0.mpp\",\n"
            + "  \"version\": \"1.102.0\"\n"
            + "}";
        AuroraUpdateRadar.BundleReleaseInfo parsed = AuroraUpdateRadar.parseBundleJson(sample);
        assertTrue(parsed.ok);
        assertEquals("1.102.0", parsed.version);
        assertEquals("Line1\nLine2", parsed.description);
        assertTrue(parsed.downloadUrl.endsWith("patches-1.102.0.mpp"));
    }

    @Test
    public void redactorStripsGoogleSpatulaAndFirebaseAppCheckHeaders() {
        String raw = "X-Goog-Spatula: Cg0I12345secretSpatulaValue\nX-Firebase-AppCheck: eyJhbGciOiJFUzI1NiJ9.payload.sig";
        String scrubbed = AuroraRedactor.redact(raw);
        assertFalse(scrubbed.contains("secretSpatulaValue"));
        assertFalse(scrubbed.contains("payload.sig"));
        assertTrue(scrubbed.contains(AuroraRedactor.REDACTED));
    }
}
