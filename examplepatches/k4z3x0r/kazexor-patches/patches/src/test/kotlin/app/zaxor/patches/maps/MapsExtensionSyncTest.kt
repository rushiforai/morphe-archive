/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/test/kotlin/app/zaxor/patches/maps/MapsExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / 100% Clean-Room contract, bridge & zero-upstream guard for Maps X0R

package app.zaxor.patches.maps

import app.zaxor.patches.maps.shared.MapsConstants
import app.zaxor.patches.maps.shared.MapsMicroGRouteTable
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class MapsExtensionSyncTest {

    @Test
    fun `Maps X0R is 100 percent clean-room, non-root, and free of upstream packages or hardcoded obfuscation`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/maps/src/main/java")
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")

        val forbiddenTokens = listOf(
            "su -c",
            "/system/bin/su",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "libmagisk",
            "XposedBridge",
            "org.ungoogled",
            "nl.johninnl",
            "app.danielthemaniel",
            "app.waze.elevenlabs",
            "patches.maps.gearslip",
        )

        val javaFiles = extRoot.walkTopDown().filter { it.isFile && it.extension == "java" }.toList()
        val ktFiles = patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }.toList()
        assertTrue(javaFiles.size >= 40, "Expected >= 40 clean-room Maps Java files, found ${javaFiles.size}")
        assertTrue(ktFiles.size >= 5, "Expected >= 5 clean-room Maps Kotlin files, found ${ktFiles.size}")

        for (file in javaFiles + ktFiles) {
            val content = file.readText()
            for (token in forbiddenTokens) {
                assertFalse(
                    content.contains(token),
                    "Forbidden root/upstream token '$token' found in ${file.name}",
                )
            }
        }
        assertFalse(File(repoRoot, "extensions/maps-car").exists(), "Legacy upstream extensions/maps-car must remain deleted")
    }

    @Test
    fun `every clean-room bridge and markMapsPatched marker exists in Maps Java extension`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val extRoot = File(repoRoot, "extensions/maps/src/main/java/app/zaxor/extension/maps")

        val expectedBridges = mapOf(
            "MapsX0RRuntime.java" to listOf(
                "onApplicationCreate(Application",
                "applyDefault(Context",
                "interceptPerformHapticFeedback(View",
                "interceptPerformHapticFeedback2(View",
                "interceptEnterPip(Activity",
                "interceptEnterPipParams(Activity",
                "interceptIntentPutExtraString(Intent",
                "interceptIntentPutExtraCharSequence(Intent",
                "interceptLastKnownLocation(LocationManager",
                "interceptRequestLocationUpdates(",
                "interceptRequestLocationUpdatesLooper(",
                "interceptRemoveUpdates(LocationManager",
                "interceptIsProviderEnabled(LocationManager",
                "interceptInstallerPackageName(PackageManager",
                "interceptInstallSourceInfo(PackageManager",
                "interceptNewIntent(Activity",
                "shouldConsumeBackPress(Activity",
            ),
            "MapsX0RSettingsActivity.java" to listOf(
                "AuroraHubChrome.buildHeroDashboard",
                "AuroraLanguagePickerDialog.show",
                "AuroraSupportCenterDialog.registerDiagnosticsProvider",
                "AuroraI18n.applyLayoutDirection",
                "MapsLiveHud.resolveBestKnownLocation",
                "showMapThemeModeDialog",
                "showVirtualLocationDialog",
                "showAudioChannelDialog",
            ),
            "MapsLiveUpdateControl.java" to listOf("interceptNotify(", "interceptNotifyTag(", "sanitizeNotification("),
            "MapsMapUiTweaks.java" to listOf("applyToActivity(", "effectiveFontScale(", "effectiveDensityDpi("),
            "MapsAudioRouting.java" to listOf("setAudioStreamType(", "setAudioAttributes("),
            "MapsAndroid18CompatGuard.java" to listOf(
                "applySafeEdgeToEdgeCutout(",
                "safePendingIntentFlags(",
                "safeRegisterReceiver(",
                "androidRuntimeSummary()",
            ),
            "MapsElevationAndSlopeHud.java" to listOf(
                "onSample(",
                "isSteepGrade()",
                "hudSegment(",
                "showDialog(",
            ),
            "MapsFuelRangeGuardian.java" to listOf(
                "estimate(",
                "formatSummary(",
                "showDialog(",
            ),
            "MapsTripSplitAndChecklist.java" to listOf(
                "computeSplit(",
                "formatReceipt(",
                "showDialog(",
            ),
            "MapsAppLock.java" to listOf("AuroraBackGuard.registerPredictiveBack", "BiometricPrompt"),
            "MapsCompassRadar.java" to listOf("cardinalLabel(float", "bearingDegrees(double", "distanceMeters(double"),
            "MapsGpxImporter.java" to listOf("parseWaypoints(String", "showImportDialog("),
            "MapsLocalPlacesVault.java" to listOf("normalizeVietnamese(String", "searchPlaces(", "importAnyFormat(", "exportToKml("),
            "MapsSpeedCameraRadar.java" to listOf("parseCameraDataset(String", "evaluateCameras(", "evaluateSpeedingChime(", "computeBearingDegrees("),
            "MapsOledPowerSaverActivity.java" to listOf("launch(Context", "formatSpeedLine("),
            "MapsFloatingMediaStrip.java" to listOf("parseMediaIntent(", "hudSegment("),
            "MapsRegionAndProxy.java" to listOf("applyRegionOverride()", "syncJavaProxySelector()", "isValidProxyEndpoint("),
            "MapsWindshieldHudProjector.java" to listOf("smoothSpeedKmh(", "computeSpeedReadoutColor(", "syncOverlay(", "toggle("),
            "MapsCornerAndGForceTelemetryEngine.java" to listOf("computeTotalG(", "computeLeanAngleDeg(", "stepSprintTimer(", "isImpactSpike(", "showDialog("),
            "MapsRouteStopOptimizerAndCorridorEngine.java" to listOf("optimizeRoute(", "buildGoogleMapsMultiStopUrls(", "exportOptimizedGpx(", "showDialog("),
            "MapsGnssSatelliteAndTunnelDeadReckoningEngine.java" to listOf("projectPolar(", "evaluateIntegrity(", "projectDeadReckoning(", "showDialog("),
            "MapsGeoFenceAndDestinationWakeAlarmEngine.java" to listOf("evaluateAlarms(", "generateWakeSirenPcm(", "showDialog("),
            "MapsViewDeclutterAndZoomEngine.java" to listOf("onActivityResume(", "runDeclutterPass(", "performSyntheticPinch(", "exportDebugSnapshot("),
            "MapsThemeAndShapeEngine.java" to listOf(
                "apply(",
                "normalizeThemeMode(",
                "MODE_MIN_POWER_SAVING",
                "interceptGetColor(",
                "interceptGetColorTheme(",
                "interceptContextGetColor(",
                "interceptGetColorStateList(",
                "interceptGetColorStateListTheme(",
                "interceptContextGetColorStateList(",
                "interceptTypedArrayGetColor(",
                "interceptTypedArrayGetColorStateList(",
                "interceptDialogShow(",
                "remapComposeSurfacePureBlack(",
                "remapComposeSurfaceContainer(",
                "remapComposeSurfaceContainerHigh(",
                "resolveComposeDarkSurfaceColor(",
                "classifyMaterial3ColorToken(",
            ),
            "MapsCommunityAlertsAndOfflineEngine.java" to listOf(
                "parseAlertsJson(",
                "fetchLiveWazeAlertsAsync(",
                "computeAvoidanceDetour(",
                "refreshOfflineCacheTimestamps(",
                "runOfflineGuardNow(",
                "extendOfflineManifestExpiry(",
                "overrideMaxOfflineAreaKm2(",
                "resolveMaxOfflineAreaKm2(",
                "overrideResizableOfflinePicker(",
                "resolveResizableOfflinePicker(",
            ),
            "MapsCarHostAndEvBridge.java" to listOf("initialize(", "formatExternalAlert(", "readEvOrDeviceBatterySummary(", "readCarVehiclePropertyEvSummary(", "isAnyCarHostAllowed("),
            "MapsX0RCarAppService.java" to listOf("onBind("),
            "MapsDeepPrivacyAndLocationEngine.java" to listOf("isBlockedTelemetryUrl(", "resolveLocationProvider(", "normalizeProviderMode(", "isProviderAllowed("),
            "MapsFloatingMediaStrip.java" to listOf("dismissCurrentTrack(", "isDismissed("),
            "MapsApiIdentityBridge.java" to listOf(
                "initialize(Context",
                "normalizeHeaderValue(String",
                "interceptSetRequestProperty(URLConnection",
                "interceptAddRequestProperty(URLConnection",
                "getApiPackageName(Context",
                "interceptDigestBytes(MessageDigest",
                "interceptDigestFinal(MessageDigest",
                "interceptUpdateBytes(MessageDigest",
                "interceptUpdateSlice(MessageDigest",
                "interceptReset(MessageDigest",
                "interceptBindService(Context",
                "interceptBindServiceExecutor(Context",
                "routeLocationServiceIntent(Context",
                "maybeRequestMicroGLocationFromForeground(Activity",
            ),
            "MapsNavLayoutPolishAndPoiEngine.java" to listOf("onActivityResume(", "shouldHideAssistantButton(", "formatReviewCountBadge(", "matchLabelSuggestions("),
            "MapsVehicleAvatarAndFreeformEngine.java" to listOf("onActivityResume(", "smoothHeadingDeg(", "computeTunnelRhythmAlpha(", "launchFreeformWindow("),
            "MapsUniversalMediaAndAccountEngine.java" to listOf("onActivityResume(", "isSupportedMediaPackage(", "shouldHideAccountSheetItem(", "showAccountSwitcherDialog(", "showMapDataVaultDialog("),
            "MapsOnlineCameraFeedAndVoiceEngine.java" to listOf("buildOverpassQuery(", "parseOverpassJson(", "parseBlitzerJson(", "speakAsync(", "showElevenLabsConfigDialog("),
            "MapsExternalDisplayAndAutoProEngine.java" to listOf("parseTurnInstruction(", "broadcastC5TbtUpdate(", "resolveAndroidAutoTravelMode(", "showAndroidAutoProDialog("),
            "MapsBydAutomotiveEngine.java" to listOf("shouldAcceptBydLocationFix(", "formatNavCardEvBadge(", "probeEvTelemetry(", "showBydStudioDialog("),
            "MapsRegionAndChromeUltraEngine.java" to listOf("interceptSimCountryIso(", "interceptNetworkCountryIso(", "interceptSimOperator(", "onActivityResume("),
            "MapsJoystickAndEphemeralEngine.java" to listOf("stepCoordinate(", "onActivityResume(", "onActivityDestroyed("),
            "MapsSectionControlAndWeatherEngine.java" to listOf("computeAverageSpeedKmh(", "computeSolarPosition(", "isSunGlareWarning(", "parseOpenMeteoBadge("),
            "MapsGloveLockAndHardwareEngine.java" to listOf("evaluateStationaryDim(", "handleVolumeKey(", "setRainTouchLock("),
            "MapsObdAndVehicleLedgerEngine.java" to listOf("decodeObdRpm(", "decodeObdCoolantC(", "decodeObdFuelPct(", "showVehicleLedgerDialog("),
            "MapsSurveyRulerAndFieldToolkitEngine.java" to listOf("formatDms(", "formatUtmAndVn2000(", "computePolygonAreaSqMeters(", "encodeConvoyCode(", "decodeConvoyCode("),
        )
        for ((rel, sigs) in expectedBridges) {
            val f = File(extRoot, rel)
            assertTrue(f.isFile, "Missing clean-room Maps extension file: $rel")
            val text = f.readText()
            for (s in sigs) {
                assertTrue(text.contains(s), "Missing '$s' in $rel")
            }
        }

        // Verify every markMapsPatched("...") argument matches a declared *Patched() method in ZaxorMapsPrefs.java.
        val prefsText = File(extRoot, "ZaxorMapsPrefs.java").readText()
        val declaredMarkers = Regex("""public\s+static\s+boolean\s+([A-Za-z0-9_]+Patched)\s*\(\s*\)""")
            .findAll(prefsText)
            .map { it.groupValues[1] }
            .toSet()

        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")
        val blockRe = Regex("""markMapsPatched\s*\(([^)]+)\)""", RegexOption.DOT_MATCHES_ALL)
        val strRe = Regex(""""([^"]+)"""")
        val missingMarkers = mutableListOf<String>()
        val usedMarkers = mutableSetOf<String>()
        var checkedMarkers = 0
        for (kt in patchesRoot.walkTopDown().filter { it.isFile && it.extension == "kt" }) {
            for (blk in blockRe.findAll(kt.readText())) {
                for (m in strRe.findAll(blk.groupValues[1])) {
                    val marker = m.groupValues[1]
                    checkedMarkers++
                    usedMarkers += marker
                    if (marker !in declaredMarkers) {
                        missingMarkers.add("${kt.name} -> $marker")
                    }
                }
            }
        }
        assertTrue(checkedMarkers >= 50, "Expected >= 50 markMapsPatched markers across Maps suites, found $checkedMarkers")
        assertTrue(missingMarkers.isEmpty(), "Undeclared ZaxorMapsPrefs markers: $missingMarkers")
        val deadMarkers = declaredMarkers - usedMarkers
        assertTrue(deadMarkers.isEmpty(), "Dead unreferenced *Patched() markers left in ZaxorMapsPrefs.java: $deadMarkers")
    }

    @Test
    fun `Maps X0R exports exactly 49 clean-room modular Studio and Feature patches`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val mapsDir = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps")
        val namedRe = Regex("""val\s+[a-zA-Z0-9_]+\s*=\s*patch\s*\(\s*name\s*=\s*"([^"]+)"""", RegexOption.DOT_MATCHES_ALL)
        val names = mapsDir.walkTopDown()
            .filter { it.isFile && it.extension == "kt" }
            .flatMap { namedRe.findAll(it.readText()).map { m -> m.groupValues[1].trim() } }
            .toList()
        assertEquals(49, names.size, "Expected 49 clean-room Google Maps Studio & Feature patches, found ${names.size}: $names")
    }

    @Test
    fun `Maps MicroG-RE route table covers accounts, location, auth, phenotype and protects AIDL descriptors`() {
        val revanced = MapsMicroGRouteTable(MapsMicroGRouteTable.DEFAULT_VENDOR_NAMESPACE)
        assertEquals("app.revanced", revanced.mapDexString("com.google"))
        assertEquals("app.revanced.android.gms", revanced.mapDexString("com.google.android.gms"))
        assertEquals("app.revanced.android.gms.auth.accounts", revanced.mapDexString("com.google.android.gms.auth.accounts"))
        assertEquals(
            "app.revanced.android.location.internal.GoogleLocationManagerService.START",
            revanced.mapDexString("com.google.android.location.internal.GoogleLocationManagerService.START"),
        )
        assertEquals(
            "app.revanced.android.gms.phenotype.service.START",
            revanced.mapDexString("com.google.android.gms.phenotype.service.START"),
        )
        assertEquals(
            "app.revanced.android.gms.auth.api.identity.service.signin.START",
            revanced.mapDexString("com.google.android.gms.auth.api.identity.service.signin.START"),
        )
        assertEquals(
            "content://app.revanced.android.gms.phenotype/com.google.android.apps.maps",
            revanced.mapDexString("content://com.google.android.gms.phenotype/com.google.android.apps.maps"),
        )
        assertEquals(
            "content://app.revanced.android.gsf.gservices/prefix",
            revanced.mapDexString("content://com.google.android.gsf.gservices/prefix"),
        )
        // Must NEVER rewrite AIDL interface descriptors or phenotype.UPDATE broadcast
        assertNull(revanced.mapDexString("com.google.android.gms.location.internal.IGoogleLocationManagerService"))
        assertNull(revanced.mapDexString("com.google.android.gms.phenotype.internal.IPhenotypeService"))
        assertNull(revanced.mapDexString("com.google.android.gms.phenotype.UPDATE"))

        // Morphe GmsCore variant
        val morphe = MapsMicroGRouteTable(MapsMicroGRouteTable.MORPHE_VENDOR_NAMESPACE)
        assertEquals("app.morphe", morphe.mapDexString("com.google"))
        assertEquals("app.morphe.android.gms", morphe.mapDexString("com.google.android.gms"))

        // Verify official Google Maps legacy SHA-1 & manifest spoof metadata wiring
        assertEquals("38918a453d07199354f8b19af05ec6562ced5788", MapsConstants.GOOGLE_MAPS_LEGACY_SHA1)
        val repoRoot = checkNotNull(locateRepoRoot())
        val sysKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/system/MapsSystemAndCoexistPatches.kt").readText()
        assertTrue(sysKt.contains("SPOOFED_PACKAGE_NAME"))
        assertTrue(sysKt.contains("SPOOFED_PACKAGE_SIGNATURE"))
        assertTrue(sysKt.contains("PHENOTYPE_UPDATE_BROADCAST"))
        assertTrue(sysKt.contains("ensurePhenotypeSystemFlagRelaxed"))

        // Verify Play Protect / UncertifiedDeviceActivity 3-layer guard & #84/#85 bridges
        val kernelKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/shared/MapsPatchKernel.kt").readText()
        assertTrue(kernelKt.contains("ensureDeviceCertificationGuardInstalled"))
        assertTrue(kernelKt.contains("ensureGmsLocationServiceRouterInstalled"))
        assertTrue(kernelKt.contains("ensureMapsMaterial3ThemeBridged"))
        assertTrue(kernelKt.contains("ensureMapsOfflineLimitsUnlocked"))
        assertTrue(kernelKt.contains("/UncertifiedDeviceActivity;"))
        assertTrue(kernelKt.contains("DO_NOT_ENFORCE"))
        assertTrue(kernelKt.contains("guardedStartActivity"))
        assertTrue(kernelKt.contains("guardedFinish"))

        // Issue #118: Maps 26.49.00 officially ships a minAPI29 variant — never regress Android 10–11 support
        val latestTarget = MapsConstants.COMPATIBILITY_MAPS.targets.first { it.version == MapsConstants.MAPS_LATEST_VERSION }
        assertTrue(
            (latestTarget.minSdk ?: 0) <= 29,
            "Latest Google Maps target must allow Android 10–11 (minSdk <= 29), found ${latestTarget.minSdk}",
        )
        val hubKt = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/maps/settings/MapsSettingsHubPatch.kt").readText()
        assertTrue(
            hubKt.contains("ensureGoogleCertificatesDynamiteCrashGuarded()"),
            "Base Maps hub patch must guard GoogleCertificates Dynamite crashes for both Clone and non-Clone installs (#118).",
        )
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "extensions/maps").isDirectory) {
                return dir
            }
            dir = dir.parentFile
        }
        return null
    }
}
