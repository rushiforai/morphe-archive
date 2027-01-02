/*
 * Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 */
// patches/src/test/kotlin/app/zaxor/patches/photos/PhotosExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync for curated 19-patch / 43-feature Photos X0R suite

package app.zaxor.patches.photos

import app.zaxor.patches.photos.feed.photosCustomizeBottomNavPatch
import app.zaxor.patches.photos.feed.photosHideAiToolsPatch
import app.zaxor.patches.photos.feed.photosHideMemoriesCarouselPatch
import app.zaxor.patches.photos.feed.photosHideStoragePromosPatch
import app.zaxor.patches.photos.feed.photosImmichWebdavNasBridgePatch
import app.zaxor.patches.photos.feed.photosLocalFaceClusteringFiltersPatch
import app.zaxor.patches.photos.feed.photosProVideoBoostRelightingPatch
import app.zaxor.patches.photos.feed.photosProactiveAiModelPrefetchPatch
import app.zaxor.patches.photos.feed.photosRawRetentionLockedFolderGuardPatch
import app.zaxor.patches.photos.feed.photosRemoveTelemetryPatch
import app.zaxor.patches.photos.feed.photosRestoreCreationsArchivePatch
import app.zaxor.patches.photos.media.photosDcimBackupControlPatch
import app.zaxor.patches.photos.media.photosIndependentMediaScannerPatch
import app.zaxor.patches.photos.media.photosLift200MbCapPatch
import app.zaxor.patches.photos.media.photosTimelineFolderFilterPatch
import app.zaxor.patches.photos.media.photosVideoUploadCapAndFilterPatch
import app.zaxor.patches.photos.privacy.photosBiometricAppLockPatch
import app.zaxor.patches.photos.privacy.photosCleanSharePrivacyPatch
import app.zaxor.patches.photos.privacy.photosRecentsPrivacyShieldPatch
import app.zaxor.patches.photos.privacy.photosSafeDeleteCloudGuardPatch
import app.zaxor.patches.photos.settings.photosPhenotypeLabPatch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.settings.photosStorageHygieneCleanerPatch
import app.zaxor.patches.photos.shared.PhotosConstants
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.shared.PhotosPatchKernel
import app.zaxor.patches.photos.system.photosChangePackageNamePatch
import app.zaxor.patches.photos.system.photosCustomAppNameAndIconsPatch
import app.zaxor.patches.photos.system.photosDeviceProfileSpoofPatch
import app.zaxor.patches.photos.system.photosDisablePlayAutoUpdatesPatch
import app.zaxor.patches.photos.system.photosGmsCoreSupportPatch
import app.zaxor.patches.photos.system.photosStabilityFixesPatch
import app.zaxor.patches.photos.viewer.photosAmoledDarkThemePatch
import app.zaxor.patches.photos.viewer.photosHideConfirmCastButtonPatch
import app.zaxor.patches.photos.viewer.photosHighRefreshKeepAwakePatch
import app.zaxor.patches.photos.viewer.photosLiveExifHudPatch
import app.zaxor.patches.photos.viewer.photosVideoPlaybackControlsPatch
import app.zaxor.patches.photos.viewer.photosViewerBrightnessNightDimmerPatch
import app.zaxor.patches.photos.viewer.photosViewerSwipeGesturesPatch
import java.io.File
import java.io.StringReader
import javax.xml.parsers.DocumentBuilderFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.xml.sax.InputSource

class PhotosExtensionSyncTest {

    private val allPatches = listOf(
        // Settings & Hygiene (3)
        photosSettingsMenuPatch,
        photosStorageHygieneCleanerPatch,
        photosPhenotypeLabPatch,
        // Clean, AI, Promos & Navigation (6)
        photosHideAiToolsPatch,
        photosHideStoragePromosPatch,
        photosHideMemoriesCarouselPatch,
        photosCustomizeBottomNavPatch,
        photosRemoveTelemetryPatch,
        photosRestoreCreationsArchivePatch,
        // Camera & Local Media (6)
        photosDcimBackupControlPatch,
        photosIndependentMediaScannerPatch,
        photosLift200MbCapPatch,
        photosVideoUploadCapAndFilterPatch,
        photosTimelineFolderFilterPatch,
        photosLocalFaceClusteringFiltersPatch,
        // Viewer & Display (8)
        photosAmoledDarkThemePatch,
        photosHighRefreshKeepAwakePatch,
        photosViewerBrightnessNightDimmerPatch,
        photosHideConfirmCastButtonPatch,
        photosViewerSwipeGesturesPatch,
        photosLiveExifHudPatch,
        photosVideoPlaybackControlsPatch,
        photosProVideoBoostRelightingPatch,
        // Privacy & Security (5)
        photosCleanSharePrivacyPatch,
        photosBiometricAppLockPatch,
        photosRecentsPrivacyShieldPatch,
        photosSafeDeleteCloudGuardPatch,
        photosRawRetentionLockedFolderGuardPatch,
        // MicroG & System (7)
        photosDeviceProfileSpoofPatch,
        photosGmsCoreSupportPatch,
        photosStabilityFixesPatch,
        photosProactiveAiModelPrefetchPatch,
        photosImmichWebdavNasBridgePatch,
        photosChangePackageNamePatch,
        photosCustomAppNameAndIconsPatch,
        photosDisablePlayAutoUpdatesPatch,
    )

    private val optInPatches = setOf(
        photosChangePackageNamePatch,
        photosCustomAppNameAndIconsPatch,
        photosDisablePlayAutoUpdatesPatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/photos").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Photos patch has valid metadata, category, defaults, and verified Google signature`() {
        val allowedCategories = setOf(
            PhotosConstants.CATEGORY_SETTINGS,
            PhotosConstants.CATEGORY_CLEAN_AI,
            PhotosConstants.CATEGORY_MEDIA_DCIM,
            PhotosConstants.CATEGORY_VIEWER,
            PhotosConstants.CATEGORY_PRIVACY,
            PhotosConstants.CATEGORY_SYSTEM,
        )
        assertEquals(36, allPatches.size, "Expected 36 consolidated Google Photos Studio & Feature patches (33 default ON + 3 opt-in OFF).")
        assertEquals(36, allPatches.mapNotNull { it.name }.toSet().size, "All Photos patch names must be unique.")

        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
            assertFalse(patch.name!!.contains("X0R", ignoreCase = true), "Patch name must not contain X0R prefix: ${patch.name}")
            assertFalse(patch.description.isNullOrBlank(), "Patch ${patch.name} missing description.")
            assertTrue(
                patch.category in allowedCategories,
                "Patch ${patch.name} has unexpected category: ${patch.category}",
            )
            if (patch in optInPatches) {
                assertFalse(patch.default, "Opt-in patch ${patch.name} must default to OFF.")
            } else {
                assertTrue(patch.default, "Core patch ${patch.name} must default to ON.")
            }
            val compat = patch.compatibility?.singleOrNull()
            assertNotNull(compat, "Patch ${patch.name} must declare Google Photos compatibility.")
            assertEquals(PhotosConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(PhotosConstants.GOOGLE_PHOTOS_CERT_SHA256_V3) == true,
                "Patch ${patch.name} must include verified official Google Photos V3 SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Zoom Enhance flag is never forced because the editor closes itself on other phones`() {
        val patchesRoot = File(checkNotNull(locateRepoRoot()), "patches/src/main/kotlin/app/zaxor/patches/photos")
        val forced = patchesRoot.walkTopDown().filter { it.extension == "kt" }
            .filter { "\"debug.photos.kepler" in it.readText() }.map { it.name }.toList()
        assertEquals(emptyList(), forced)
    }

    @Test
    fun `Kotlin PhotosFeatureId stays 1-to-1 with Java PhotosPatchFeature across all 44 features`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/photos")
        val extRoot = File(repoRoot, "extensions/photos/src/main/java/app/zaxor/extension/photos")

        val featureJava = File(extRoot, "PhotosPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(61, javaFeatureIds.size, "Expected 61 enum entries in PhotosPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            // Clean, AI, Promos & Navigation (7)
            PhotosFeatureId.HIDE_AI_TOOLS,
            PhotosFeatureId.HIDE_STORAGE_PROMOS,
            PhotosFeatureId.HIDE_MEMORIES_NAGS,
            PhotosFeatureId.HIDE_MEMORIES_CAROUSEL,
            PhotosFeatureId.HIDE_PRINT_SHOP_OFFERS,
            PhotosFeatureId.CUSTOMIZE_BOTTOM_NAV,
            PhotosFeatureId.REMOVE_TELEMETRY,
            // Camera, DCIM & Local Media (9)
            PhotosFeatureId.ONLY_REAL_CAMERA_DCIM,
            PhotosFeatureId.ENABLE_DCIM_BACKUP_CONTROL,
            PhotosFeatureId.FIX_DCIM_CLASSIFICATION,
            PhotosFeatureId.INDEPENDENT_MEDIA_SCANNER,
            PhotosFeatureId.LIFT_200MB_MEDIA_CAP,
            PhotosFeatureId.SMART_VIDEO_BACKUP_CAP,
            PhotosFeatureId.SMART_POWER_NETWORK_BACKUP,
            PhotosFeatureId.TIMELINE_FOLDER_FILTER,
            PhotosFeatureId.STORAGE_HYGIENE_CLEANER,
            // Viewer, Display, Gestures & Video (12)
            PhotosFeatureId.AMOLED_DARK_THEME,
            PhotosFeatureId.HIGH_REFRESH_RATE,
            PhotosFeatureId.KEEP_SCREEN_ON_VIEWER,
            PhotosFeatureId.VIEWER_MAX_BRIGHTNESS,
            PhotosFeatureId.OLED_NIGHT_DIMMER,
            PhotosFeatureId.DISABLE_ULTRA_HDR_BOOST,
            PhotosFeatureId.HIDE_CONFIRM_CAST_BUTTON,
            PhotosFeatureId.DOUBLE_BACK_EXIT,
            PhotosFeatureId.VIEWER_SWIPE_GESTURES,
            PhotosFeatureId.LIVE_EXIF_HUD,
            PhotosFeatureId.VIDEO_PLAYBACK_CONTROLS,
            PhotosFeatureId.DISABLE_GRID_VIDEO_AUTOPLAY,
            // Privacy, Security & Clean Share (7)
            PhotosFeatureId.AUTO_SCRUB_EXIF_ON_SHARE,
            PhotosFeatureId.EXIF_PRIVACY_SCRUBBER,
            PhotosFeatureId.SANITIZE_SHARED_LINKS,
            PhotosFeatureId.BIOMETRIC_APP_LOCK,
            PhotosFeatureId.PRIVACY_RECENTS_SHIELD,
            PhotosFeatureId.SAFE_DELETE_CLOUD_GUARD,
            PhotosFeatureId.SKIP_TRASH_CONFIRMATION,
            PhotosFeatureId.CACHE_DIAGNOSTICS_CLEANER,
            // MicroG & System (8)
            PhotosFeatureId.FLOATING_SETTINGS_PILL,
            PhotosFeatureId.CRASH_HANDLER_LOGS,
            PhotosFeatureId.DEVICE_PROFILE_SPOOF,
            PhotosFeatureId.GMSCORE_SUPPORT,
            PhotosFeatureId.FIX_SELECTED_ACCOUNT,
            PhotosFeatureId.FIX_SET_WALLPAPER_CRASH,
            PhotosFeatureId.FIX_PERMISSION_OVERLAP_CRASH,
            PhotosFeatureId.FIX_BACKUP_NOTIFICATION_CRASH,
            PhotosFeatureId.CHANGE_PACKAGE_NAME,
            PhotosFeatureId.CUSTOM_APP_NAME,
            PhotosFeatureId.DISABLE_PLAY_AUTO_UPDATES,
            PhotosFeatureId.PHENOTYPE_FLAG_LAB,
            PhotosFeatureId.RESTORE_MADE_FOR_YOU_CREATIONS,
            PhotosFeatureId.PROACTIVE_AI_MODEL_PREFETCH,
            PhotosFeatureId.FLOATING_DOCK_STORY_TYPOGRAPHY,
            PhotosFeatureId.EXTERNAL_USB_OTG_BRIDGE,
            PhotosFeatureId.PRO_VIDEO_BOOST_RELIGHTING,
            PhotosFeatureId.LOCAL_FACE_CLUSTERING_FILTERS,
            PhotosFeatureId.RAW_RETENTION_LOCKED_FOLDER_GUARD,
            PhotosFeatureId.SMART_BACKUP_GRACE_WINDOW,
            PhotosFeatureId.PRIORITY_BACKUP_JOB,
            PhotosFeatureId.QUICK_SHARE_PROFILES,
            PhotosFeatureId.FILENAME_EXIF_DATE_GPS_RESTORER,
            PhotosFeatureId.IMMICH_WEBDAV_NAS_BRIDGE,
            PhotosFeatureId.SMART_SCREENSHOT_AUTO_EXPIRY,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin PhotosFeatureId must match Java PhotosPatchFeature 1:1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markPhotosFeatureApplied\(PhotosFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(61, markedConsts.size, "All 61 feature IDs must be marked via markPhotosFeatureApplied(...).")
    }

    @Test
    fun `PhotosPatchKernel protects Media3 ExoPlayer CameraX WorkManager and enforces flagship patch defaults`() {
        assertTrue(PhotosPatchKernel.isAmoledEligibleSurfaceColor("gm3_sys_color_dark_surface_container", "#ff1e1f20", false))
        assertTrue(PhotosPatchKernel.isAmoledEligibleSurfaceColor("photos_daynight_white", "#ff121212", true))
        assertFalse(PhotosPatchKernel.isAmoledEligibleSurfaceColor("photos_daynight_white", "#ffffffff", false))
        assertFalse(PhotosPatchKernel.isAmoledEligibleSurfaceColor("gm3_sys_color_dark_on_surface", "#ffe3e3e3", false))
        assertFalse(PhotosPatchKernel.isAmoledEligibleSurfaceColor("gm3_sys_color_dark_primary", "#ffa8c7fa", false))

        assertEquals(
            "app.morphe.android.gms",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms"),
        )
        assertEquals(
            "content://app.morphe.android.gms.phenotype/photos",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("content://com.google.android.gms.phenotype/photos"),
        )
        assertEquals(
            "app.morphe.android.gms.phenotype.service.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.service.START"),
        )
        assertEquals(
            "app.morphe.android.mdd.service.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.mdd.service.START"),
        )
        assertEquals(
            "app.morphe.android.gms.auth.service.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.auth.service.START"),
        )
        assertEquals(
            "app.morphe.android.gms.accounts.ACCOUNT_SERVICE",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.accounts.ACCOUNT_SERVICE"),
        )
        assertEquals(
            "app.morphe.android.gms.auth.account.authapi.START",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.auth.account.authapi.START"),
        )
        assertEquals(
            "app.morphe.android.gsf",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gsf"),
        )
        assertEquals(
            "content://app.morphe.android.gms.common.appdoctor/fixes",
            PhotosPatchKernel.MicroGRouteTable.mapDexString("content://com.google.android.gms.common.appdoctor/fixes"),
        )
        val legacy = PhotosPatchKernel.MicroGRouteTable(PhotosPatchKernel.MicroGRouteTable.LEGACY_VENDOR_NAMESPACE)
        assertEquals("app.revanced.android.gms", legacy.mapDexString("com.google.android.gms"))
        val morpheTable = PhotosPatchKernel.MicroGRouteTable(PhotosPatchKernel.MicroGRouteTable.MORPHE_VENDOR_NAMESPACE)
        assertEquals("app.morphe", morpheTable.mapDexString("com.google"))
        assertEquals("app.morphe.android.gms", morpheTable.mapDexString("com.google.android.gms"))
        assertEquals("app.morphe.android.gms.auth.accounts", morpheTable.mapDexString("com.google.android.gms.auth.accounts"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.auth.GetToken"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.internal.IPhenotypeService"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.UPDATE"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("com.google.android.gms.phenotype.registration.binarypb:"))
        assertEquals(null, PhotosPatchKernel.MicroGRouteTable.mapDexString("https://photos.google.com"))

        // Non-root Photos default: GmsCore / MicroG-RE support must default ON & Clone must depend on it (#120)
        assertTrue(photosGmsCoreSupportPatch.default, "GmsCore / MicroG-RE support must default ON for non-root Photos sign-in (#120).")
        assertEquals("morphe_gms", photosGmsCoreSupportPatch.options["microgVariant"].default)
        assertTrue(
            photosChangePackageNamePatch.dependencies.contains(photosGmsCoreSupportPatch),
            "Install beside stock Photos (Clone) must depend on GmsCore / MicroG-RE support (#120).",
        )

        // Internal KazeXor namespaces excluded from both PackageManager & Build hooks
        assertTrue(PhotosPatchKernel.isInternalKazeXorClass("Lapp/zaxor/extension/photos/PhotosHooks;"))
        assertTrue(PhotosPatchKernel.isInternalKazeXorClass("Lapp/zaxor/aurora/AuroraDiagnosticReport;"))
        assertFalse(PhotosPatchKernel.isInternalKazeXorClass("Lcom/google/android/apps/photos/home/HomeActivity;"))

        // Media3, ExoPlayer2, CameraX & WorkManager MUST be excluded from Build spoofing
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Landroidx/media3/exoplayer/mediacodec/MediaCodecUtil;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Lcom/google/android/exoplayer2/util/Util;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Landroidx/camera/camera2/internal/compat/quirk/DeviceQuirks;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Landroidx/work/impl/WorkManagerImpl;"))
        assertTrue(PhotosPatchKernel.isBuildSpoofExcludedClass("Lapp/zaxor/aurora/AuroraDiagnosticReport;"))
        assertFalse(PhotosPatchKernel.isBuildSpoofExcludedClass("Lcom/google/android/apps/photos/backup/Eligibility;"))
        assertFalse(PhotosPatchKernel.isBuildSpoofExcludedClass("Laab;"))

        // Flagship patch options & safe defaults
        assertEquals("Spoof Pixel device profile", photosDeviceProfileSpoofPatch.name)
        assertTrue(photosDeviceProfileSpoofPatch.default)
        assertEquals("auto", photosDeviceProfileSpoofPatch.options["deviceProfile"].default)
        assertTrue(photosDeviceProfileSpoofPatch.options["deviceProfile"].values?.values?.contains("hybrid_4k_ai") == true)
        assertTrue(photosDeviceProfileSpoofPatch.options["deviceProfile"].values?.values?.contains("pixel_10_pro_xl") == true)

        assertEquals("Smart 4K upload cap, grace window & power guard", photosVideoUploadCapAndFilterPatch.name)
        assertTrue(photosVideoUploadCapAndFilterPatch.default)
        assertEquals("-1", photosVideoUploadCapAndFilterPatch.options["videoBackupCapMb"].default)

        assertEquals("Custom app name & launcher icons", photosCustomAppNameAndIconsPatch.name)
        assertFalse(photosCustomAppNameAndIconsPatch.default)
        assertEquals("stock", photosCustomAppNameAndIconsPatch.options["iconPreset"].default)

        assertEquals("Clean share, EXIF scrub, link sanitizer & profiles", photosCleanSharePrivacyPatch.name)
        assertTrue(photosCleanSharePrivacyPatch.default)

        assertEquals("Customize bottom nav, floating dock & Story fonts", photosCustomizeBottomNavPatch.name)
        assertTrue(photosCustomizeBottomNavPatch.default)
        assertEquals(true, photosCustomizeBottomNavPatch.options["hideAskTab"].default)

        assertEquals("Video speed, loop, autoplay & grid preview guard", photosVideoPlaybackControlsPatch.name)
        assertTrue(photosVideoPlaybackControlsPatch.default)
        assertEquals("100", photosVideoPlaybackControlsPatch.options["defaultVideoSpeedX100"].default)
    }

    @Test
    fun `PhotosPatchKernel manifest privacy strips telemetry while keeping backup and upload intact`() {
        val sampleManifest = """
            <manifest xmlns:android="http://schemas.android.com/apk/res/android" package="com.google.android.apps.photos">
                <uses-permission android:name="android.permission.INTERNET"/>
                <uses-permission android:name="com.google.android.gms.permission.AD_ID"/>
                <application>
                    <meta-data android:name="com.google.android.gms.phenotype.registration.xml:com.google.android.gms.clearcut_client" android:value="1"/>
                    <meta-data android:name="com.google.android.gms.phenotype.registration.xml:com.google.android.apps.photos" android:value="1"/>
                    <meta-data android:name="android.net.http.EnableTelemetry" android:value="true"/>
                    <receiver android:name="com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"/>
                    <service android:name="com.google.android.apps.photos.backup.core.BackupService"/>
                </application>
            </manifest>
        """.trimIndent()
        val doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(InputSource(StringReader(sampleManifest)))
        val rule = PhotosPatchKernel.ManifestPrivacyRule(
            stripPermissions = setOf("com.google.android.gms.permission.AD_ID"),
            stripReceivers = setOf("com.google.android.libraries.performance.primes.transmitter.LifeboatReceiver"),
            stripPhenotypePackages = setOf("com.google.android.gms.clearcut_client"),
            setMetaDataValues = mapOf("android.net.http.EnableTelemetry" to "false"),
            upsertAppMetaData = mapOf("firebase_analytics_collection_deactivated" to "true"),
        )
        val report = PhotosPatchKernel.applyManifestPrivacy(doc, rule)
        assertEquals(1, report.removedMeta)
        assertEquals(1, report.removedReceivers)
        assertEquals(1, report.removedPermissions)
        assertEquals(1, doc.getElementsByTagName("service").length, "BackupService must remain intact.")
        assertEquals(1, doc.getElementsByTagName("uses-permission").length, "INTERNET permission must remain intact.")
    }

    @Test
    fun `Photos suite is strictly non-root, zero R8 hardcoding, and free of removed bloat and dead options`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/photos"),
            File(repoRoot, "extensions/photos/src/main/java/app/zaxor/extension/photos"),
        )
        val forbiddenTokens = listOf(
            "org.lsposed",
            "HiddenApiBypass",
            "Runtime.getRuntime().exec",
            "ProcessBuilder(\"su\"",
            "de.robv.android.xposed",
            "spoofBuildField",
            "photosSpoofFeaturesPatch",
            "MobileDataDownload",
            "OMX.Exynos.",
            "PhotosToolkit",
            "PhotosNotesVault",
            "PhotosSessionGuard",
            "PhotosProxyRouter",
            "PhotosPhenotypeManager",
            "DISABLE_HAPTICS",
            "photosDisableHapticsPatch",
            "getBrandingStyle",
            "KEY_BRANDING_STYLE",
        )
        val r8DescriptorRe = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        val hexResIdRe = Regex("""0x7f[0-9a-fA-F]{6}""")

        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbiddenTokens) {
                    assertFalse(
                        text.contains(tok),
                        "Forbidden non-root/policy/bloat token '$tok' found in ${f.name}",
                    )
                }
                val r8Hit = r8DescriptorRe.find(text)
                assertEquals(null, r8Hit?.value, "Hardcoded obfuscated R8 descriptor ${r8Hit?.value} found in ${f.name}")
                val hexHit = hexResIdRe.find(text)
                assertEquals(null, hexHit?.value, "Hardcoded Android hex resource ID ${hexHit?.value} found in ${f.name}")
            }
        }
    }
}
