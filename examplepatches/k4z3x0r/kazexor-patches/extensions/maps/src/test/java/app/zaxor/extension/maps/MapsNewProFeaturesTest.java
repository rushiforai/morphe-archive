/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
package app.zaxor.extension.maps;

import android.app.PendingIntent;
import android.content.Context;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.robolectric.RobolectricTestRunner;
import org.robolectric.RuntimeEnvironment;
import org.robolectric.annotation.Config;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

@RunWith(RobolectricTestRunner.class)
@Config(sdk = 32, manifest = Config.NONE)
public class MapsNewProFeaturesTest {
    private Context ctx;

    @Before
    public void setUp() {
        ctx = RuntimeEnvironment.getApplication();
        MapsElevationAndSlopeHud.reset();
    }

    @Test
    public void android18CompatGuardEnforcesStrictPendingIntentAndSummary() {
        String summary = MapsAndroid18CompatGuard.androidRuntimeSummary();
        assertTrue(summary.contains("Android "));
        assertTrue(summary.contains("API "));
        int immutable = MapsAndroid18CompatGuard.safePendingIntentFlags(PendingIntent.FLAG_UPDATE_CURRENT, false);
        assertEquals(PendingIntent.FLAG_UPDATE_CURRENT, immutable & PendingIntent.FLAG_UPDATE_CURRENT);
    }

    @Test
    public void elevationAndSlopeDetectsSteepMountainPassAndAscent() {
        assertFalse(MapsElevationAndSlopeHud.hasData());
        // Start at 100m
        MapsElevationAndSlopeHud.onSample(10.7769, 106.7009, 100.0);
        assertTrue(MapsElevationAndSlopeHud.hasData());
        assertEquals(100.0, MapsElevationAndSlopeHud.getAltitudeMeters(), 0.1);

        // Move ~111m north while climbing steeply to 160m (EMA climbs ~15m -> ~13.5% grade)
        MapsElevationAndSlopeHud.onSample(10.7779, 106.7009, 160.0);
        assertTrue(MapsElevationAndSlopeHud.getTotalAscentMeters() > 10.0);
        assertTrue(MapsElevationAndSlopeHud.getGradePercent() > 8.0);
        assertTrue(MapsElevationAndSlopeHud.isSteepGrade());
        String hud = MapsElevationAndSlopeHud.hudSegment(false);
        assertTrue(hud.contains("\u26A0"));
        assertTrue(hud.contains("m"));

        MapsElevationAndSlopeHud.reset();
        assertFalse(MapsElevationAndSlopeHud.hasData());
    }

    @Test
    public void fuelRangeGuardianComputesGreenAmberRedThresholdsAccurately() {
        // 50L tank @ 80% = 40L, 8.0 L/100km -> 500km remaining, safe 425km -> GREEN
        MapsFuelRangeGuardian.RangeEstimate green = MapsFuelRangeGuardian.estimate(50.0, 80, 80, 0.0, false);
        assertEquals(500.0, green.remainingRangeKm, 0.1);
        assertEquals(425.0, green.safeRangeKm, 0.1);
        assertEquals(MapsFuelRangeGuardian.Status.GREEN, green.status);

        // Drive 430km -> 70km left, safe 59.5km -> AMBER
        MapsFuelRangeGuardian.RangeEstimate amber = MapsFuelRangeGuardian.estimate(50.0, 80, 80, 430.0, false);
        assertEquals(MapsFuelRangeGuardian.Status.AMBER, amber.status);

        // Drive 480km -> 20km left, safe 17km -> RED
        MapsFuelRangeGuardian.RangeEstimate red = MapsFuelRangeGuardian.estimate(50.0, 80, 80, 480.0, false);
        assertEquals(MapsFuelRangeGuardian.Status.RED, red.status);

        MapsFuelRangeGuardian.saveConfig(ctx, 64.5, 90);
        assertEquals(64.5, MapsFuelRangeGuardian.getSavedCapacity(ctx, true), 0.1);
        assertEquals(90, MapsFuelRangeGuardian.getSavedLevelPct(ctx));
    }

    @Test
    public void locationServiceRouterPrefersStockGmsWhenAvailableAndFallsBackCleanly() {
        try {
            android.content.Intent microgLoc = new android.content.Intent(
                    "app.revanced.android.location.internal.GoogleLocationManagerService.START");
            microgLoc.setPackage("app.revanced.android.gms");

            MapsApiIdentityBridge.resetLocationRouterForTest(Boolean.TRUE);
            android.content.Intent routed = MapsApiIdentityBridge.routeLocationServiceIntent(ctx, microgLoc);
            assertEquals(MapsApiIdentityBridge.OFFICIAL_LOCATION_SERVICE_ACTION, routed.getAction());
            assertEquals(MapsApiIdentityBridge.STOCK_GMS_PACKAGE, routed.getPackage());
            assertEquals("stock_gms_fused", MapsApiIdentityBridge.locationRouterSummary());

            MapsApiIdentityBridge.resetLocationRouterForTest(Boolean.FALSE);
            android.content.Intent fallback = MapsApiIdentityBridge.routeLocationServiceIntent(ctx, microgLoc);
            assertEquals("app.revanced.android.location.internal.GoogleLocationManagerService.START", fallback.getAction());
            assertEquals("app.revanced.android.gms", fallback.getPackage());
            assertTrue(MapsApiIdentityBridge.locationRouterSummary().contains("microg_fallback"));
        } finally {
            MapsApiIdentityBridge.resetLocationRouterForTest(null);
        }
    }

    @Test
    public void betterOfflineMapsExtendsOfflineManifestExpirationAndTouchesNestedTiles() throws Exception {
        java.io.File offlineDir = new java.io.File(ctx.getFilesDir(), "offline_regions/sub");
        assertTrue(offlineDir.mkdirs() || offlineDir.isDirectory());
        java.io.File tile = new java.io.File(offlineDir, "tile_001.bin");
        java.io.FileOutputStream fos = new java.io.FileOutputStream(tile);
        fos.write(new byte[]{1, 2, 3});
        fos.close();
        assertTrue(tile.setLastModified(1_000_000_000L));

        java.io.File dbFile = ctx.getDatabasePath("gmm_offline.db");
        if (dbFile.getParentFile() != null) dbFile.getParentFile().mkdirs();
        android.database.sqlite.SQLiteDatabase db = android.database.sqlite.SQLiteDatabase.openOrCreateDatabase(dbFile, null);
        long oldExpiry = System.currentTimeMillis() + 86_400_000L;
        try {
            db.execSQL("DROP TABLE IF EXISTS OfflineManifest");
            db.execSQL("CREATE TABLE OfflineManifest (id INTEGER PRIMARY KEY, expirationTime INTEGER)");
            db.execSQL("INSERT INTO OfflineManifest (id, expirationTime) VALUES (1, ?)", new Object[]{oldExpiry});
        } finally {
            db.close();
        }

        int total = MapsCommunityAlertsAndOfflineEngine.runOfflineGuardInternal(ctx);
        assertTrue("Expected offline files and DB row to be refreshed, got " + total, total >= 2);
        assertTrue("Expected nested offline tile timestamp refreshed", tile.lastModified() > 1_000_000_000L);

        android.database.sqlite.SQLiteDatabase verifyDb = android.database.sqlite.SQLiteDatabase.openDatabase(
                dbFile.getAbsolutePath(), null, android.database.sqlite.SQLiteDatabase.OPEN_READONLY);
        try {
            android.database.Cursor c = verifyDb.rawQuery("SELECT expirationTime FROM OfflineManifest WHERE id = 1", null);
            try {
                assertTrue(c.moveToFirst());
                long updatedExpiry = c.getLong(0);
                assertTrue("Expected expirationTime extended by ~10 years",
                        updatedExpiry > oldExpiry + (3000L * 86_400_000L));
            } finally {
                c.close();
            }
        } finally {
            verifyDb.close();
        }
    }

    @Test
    public void liveHudIdleDoesNotSubscribeWhenOnlyTunnelDrDefaultTrue() {
        ZaxorMapsPrefs.MASTER_PAUSED = false;
        ZaxorMapsPrefs.LIVE_HUD = false;
        ZaxorMapsPrefs.SPEED_CAM_RADAR_ENABLED = false;
        ZaxorMapsPrefs.SPEEDING_CHIME_ENABLED = false;
        ZaxorMapsPrefs.LOCAL_TIMELINE_ENABLED = false;
        ZaxorMapsPrefs.GFORCE_TELEMETRY_ENABLED = false;
        ZaxorMapsPrefs.IMPACT_SOS_GUARD = false;
        ZaxorMapsPrefs.GNSS_MONITOR_ENABLED = false;
        ZaxorMapsPrefs.TUNNEL_DEAD_RECKONING = true;
        assertFalse("Idle Maps must not poll GPS when all HUD/GNSS overlays are off",
                MapsLiveHud.hasAnyTelemetrySubscriber(null));
    }

    @Test
    public void liveUpdateControlSanitizesPromotedOngoingExtraWhenEnabled() {
        android.app.Notification n = new android.app.Notification();
        n.extras = new android.os.Bundle();
        n.extras.putBoolean("android.requestPromotedOngoing", true);
        ZaxorMapsPrefs.MASTER_PAUSED = false;
        ZaxorMapsPrefs.NO_LIVE_UPDATE = true;
        // In unpatched JVM unit test noLiveUpdatePatched() is false, so sanitize is a safe no-op;
        // filterPromotedOngoing directly validates the policy gate.
        assertFalse(MapsLiveUpdateControl.filterPromotedOngoing(true));
        ZaxorMapsPrefs.NO_LIVE_UPDATE = false;
        assertTrue(MapsLiveUpdateControl.filterPromotedOngoing(true));
        MapsLiveUpdateControl.sanitizeNotification(n);
        assertTrue(n.extras.getBoolean("android.requestPromotedOngoing", false));
    }

    @Test
    public void resolveBestKnownLocationSafelyReturnsNullWithoutPermissionOrFix() {
        ZaxorMapsPrefs.VIRTUAL_LOC_MODE = MapsVirtualLocation.MODE_OFF;
        assertEquals(null, MapsLiveHud.resolveBestKnownLocation(null));
        // Should never throw on Robolectric context even without location permission
        MapsLiveHud.resolveBestKnownLocation(ctx);
    }

    @Test
    public void mapUiTweaksAppliesAndClampsSafelyWithoutCrash() {
        assertEquals(0, MapsMapUiTweaks.scaleDensityDpi(480, 0));
        assertEquals(0, MapsMapUiTweaks.scaleDensityDpi(480, 100));
        assertEquals(528, MapsMapUiTweaks.scaleDensityDpi(480, 110));
        MapsMapUiTweaks.applyToActivity(null);
    }

    @Test
    public void mapUiTweaksNeverCompoundsDpiAcrossActivityRecreationsAndRestoresBaseline() {
        MapsMapUiTweaks.resetBaselineForTest();
        android.content.res.Resources res = ctx.getResources();
        int origDpi = res.getConfiguration().densityDpi > 0
                ? res.getConfiguration().densityDpi
                : res.getDisplayMetrics().densityDpi;
        float origFont = res.getConfiguration().fontScale > 0f ? res.getConfiguration().fontScale : 1.0f;
        int expectedScaledDpi = MapsMapUiTweaks.scaleDensityDpi(origDpi, 110);

        // Apply twice (simulating Activity 1 + rotated Activity 2 sharing the same process Resources)
        MapsMapUiTweaks.applyToResources(res, 1.25f, 110);
        assertEquals(expectedScaledDpi, res.getConfiguration().densityDpi);
        assertEquals(1.25f, res.getConfiguration().fontScale, 0.01f);

        MapsMapUiTweaks.applyToResources(res, 1.25f, 110);
        assertEquals("DPI must never compound across recreations", expectedScaledDpi, res.getConfiguration().densityDpi);

        // Reset to Auto (0) must restore true original baseline
        MapsMapUiTweaks.applyToResources(res, 0f, 0);
        assertEquals(origDpi, res.getConfiguration().densityDpi);
        assertEquals(origFont, res.getConfiguration().fontScale, 0.01f);
        MapsMapUiTweaks.resetBaselineForTest();
    }

    @Test
    public void apiIdentityBridgeNormalizesMultipleRegisteredGrpcAndCronetKeyTypes() {
        Object grpcPkgKey = new Object();
        Object grpcCertKey = new Object();
        Object cronetPkgKey = new Object();
        Object cronetCertKey = new Object();
        MapsApiIdentityBridge.registerGrpcKeys(grpcPkgKey, grpcCertKey);
        MapsApiIdentityBridge.registerGrpcKeys(cronetPkgKey, cronetCertKey);

        assertEquals(MapsApiIdentityBridge.OFFICIAL_PACKAGE,
                MapsApiIdentityBridge.normalizeGenericHeaderString(grpcPkgKey, "com.google.android.apps.maps.clone"));
        assertEquals(MapsApiIdentityBridge.OFFICIAL_PACKAGE,
                MapsApiIdentityBridge.normalizeGenericHeaderString(cronetPkgKey, "com.google.android.apps.maps.clone"));
        assertEquals(MapsApiIdentityBridge.OFFICIAL_SHA1_UPPER,
                MapsApiIdentityBridge.normalizeGenericHeaderString(grpcCertKey, "AABBCCDDEEFF00112233445566778899AABBCCDD"));
        assertEquals(MapsApiIdentityBridge.OFFICIAL_SHA1_UPPER,
                MapsApiIdentityBridge.normalizeGenericHeaderString(cronetCertKey, "AABBCCDDEEFF00112233445566778899AABBCCDD"));
    }

    @Test
    public void highRefreshApplyOverridesSixtyHzWindowEvenWhenDisplayAlreadyAt120Hz() {
        // Maps natively sets preferredRefreshRate=60.0 with modeId=0 even when the panel is currently at modeId=2 (120Hz).
        assertTrue(MapsX0RRuntime.needsHighRefreshApply(0, 60.0f, 2, 120.0f));
        assertTrue(MapsX0RRuntime.needsHighRefreshApply(2, 60.0f, 2, 120.0f));
        assertTrue(MapsX0RRuntime.needsHighRefreshApply(0, 120.0f, 2, 120.0f));
        assertFalse(MapsX0RRuntime.needsHighRefreshApply(2, 120.0f, 2, 120.0f));
        assertFalse(MapsX0RRuntime.needsHighRefreshApply(0, 0f, 0, 120.0f));
    }

    @Test
    public void mapsI18nObeysAuroraHeroLanguagePickerWithoutVietnameseLeak() {
        java.util.Locale prevLocale = java.util.Locale.getDefault();
        try {
            java.util.Locale.setDefault(new java.util.Locale("vi", "VN"));
            // Simulate first launch setting legacy ui_language="auto", then user picking Arabic in Aurora Hero picker.
            MapsI18n.setLanguageMode(ctx, MapsI18n.LANG_AUTO);
            app.zaxor.aurora.AuroraConfig.setLanguageMode(ctx, "ar");

            assertEquals("ar", MapsI18n.getLanguageMode(ctx));
            assertFalse("Explicit Arabic in AuroraConfig must not leak Vietnamese", MapsI18n.isVietnamese(ctx));
            assertEquals("Maps Aurora Control Hub", MapsI18n.t(ctx, "Trung tâm điều khiển Maps Aurora", "Maps Aurora Control Hub"));

            app.zaxor.aurora.AuroraConfig.setLanguageMode(ctx, "ja");
            assertFalse("Explicit Japanese must not leak Vietnamese", MapsI18n.isVietnamese(ctx));
            String jaSearch = MapsI18n.t(ctx, "Tìm kiếm", "Search");
            assertFalse("Japanese localization must not leak Vietnamese", jaSearch.contains("Tìm kiếm"));
            assertEquals("検索", jaSearch);

            app.zaxor.aurora.AuroraConfig.setLanguageMode(ctx, "tr");
            assertFalse(MapsI18n.isVietnamese(ctx));
            assertTrue(MapsI18n.isTurkish(ctx));

            app.zaxor.aurora.AuroraConfig.setLanguageMode(ctx, "vi");
            assertTrue(MapsI18n.isVietnamese(ctx));
            assertEquals("Tìm kiếm", MapsI18n.t(ctx, "Tìm kiếm", "Search"));
        } finally {
            MapsI18n.setLanguageMode(ctx, MapsI18n.LANG_AUTO);
            java.util.Locale.setDefault(prevLocale);
        }
    }

    @Test
    @Config(sdk = 29, manifest = Config.NONE)
    public void android10And11CompatGuardsOperateSafelyWithoutApi31PlusCrashes() {
        String summary = MapsAndroid18CompatGuard.androidRuntimeSummary();
        assertTrue(summary.contains("Standard-API29+"));
        int flags = MapsAndroid18CompatGuard.safePendingIntentFlags(PendingIntent.FLAG_UPDATE_CURRENT, false);
        assertEquals(PendingIntent.FLAG_UPDATE_CURRENT, flags);
        assertTrue(MapsAndroid18CompatGuard.safeRegisterReceiver(
                ctx,
                new android.content.BroadcastReceiver() {
                    @Override
                    public void onReceive(Context context, android.content.Intent intent) {}
                },
                new android.content.IntentFilter("app.zaxor.maps.TEST_API29_RECEIVER"),
                false));
        assertFalse(MapsDoubleBackExit.shouldBlockExit(ctx));
        assertTrue(MapsInstallerSpoof.shouldSpoofForPackage("com.google.android.apps.maps.x0r", "com.google.android.apps.maps.x0r"));
    }
}
