// patches/src/test/kotlin/app/zaxor/patches/photos/PhotosExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, version-resilience, non-root & zero-storage-spoofing policy test

package app.zaxor.patches.photos

import app.zaxor.patches.photos.feed.photosAutoDownloadAiModelsPatch
import app.zaxor.patches.photos.feed.photosHideAiToolsPatch
import app.zaxor.patches.photos.feed.photosHideMemoriesNagsPatch
import app.zaxor.patches.photos.feed.photosHidePrintShopOffersPatch
import app.zaxor.patches.photos.feed.photosHideStoragePromosPatch
import app.zaxor.patches.photos.feed.photosRemoveTelemetryPatch
import app.zaxor.patches.photos.feed.photosRestoreMadeForYouPatch
import app.zaxor.patches.photos.media.photosEnableDcimBackupControlPatch
import app.zaxor.patches.photos.media.photosFixDcimClassificationPatch
import app.zaxor.patches.photos.media.photosIndependentMediaScannerPatch
import app.zaxor.patches.photos.media.photosLift200MbMediaCapPatch
import app.zaxor.patches.photos.media.photosOnlyRealCameraDcimPatch
import app.zaxor.patches.photos.media.photosTimelineFolderFilterPatch
import app.zaxor.patches.photos.media.photosUploadPhotosOnlyPatch
import app.zaxor.patches.photos.privacy.photosBiometricAppLockPatch
import app.zaxor.patches.photos.privacy.photosCacheDiagnosticsCleanerPatch
import app.zaxor.patches.photos.privacy.photosDoubleBackExitPatch
import app.zaxor.patches.photos.privacy.photosExifPrivacyScrubberPatch
import app.zaxor.patches.photos.privacy.photosLocalPhotoNotesVaultPatch
import app.zaxor.patches.photos.privacy.photosNomediaFolderShieldPatch
import app.zaxor.patches.photos.privacy.photosPrivacyRecentsShieldPatch
import app.zaxor.patches.photos.privacy.photosSanitizeSharedLinksPatch
import app.zaxor.patches.photos.settings.photosSettingsMenuPatch
import app.zaxor.patches.photos.shared.PhotosConstants
import app.zaxor.patches.photos.shared.PhotosFeatureId
import app.zaxor.patches.photos.system.photosChangePackageNamePatch
import app.zaxor.patches.photos.system.photosCrashHandlerLogsPatch
import app.zaxor.patches.photos.system.photosCustomAppNamePatch
import app.zaxor.patches.photos.system.photosDisablePlayAutoUpdatesPatch
import app.zaxor.patches.photos.system.photosFixSelectedAccountPatch
import app.zaxor.patches.photos.system.photosFloatingSettingsPillPatch
import app.zaxor.patches.photos.system.photosGmsCoreSupportPatch
import app.zaxor.patches.photos.system.photosHeadphoneAutopausePatch
import app.zaxor.patches.photos.system.photosMeteredBackupReminderPatch
import app.zaxor.patches.photos.system.photosPhenotypeFlagManagerPatch
import app.zaxor.patches.photos.system.photosThermalBatteryGovernorPatch
import app.zaxor.patches.photos.system.photosToolkitPatch
import app.zaxor.patches.photos.viewer.photosAmoledDarkThemePatch
import app.zaxor.patches.photos.viewer.photosCustomUiFontScalePatch
import app.zaxor.patches.photos.viewer.photosDisableHapticsPatch
import app.zaxor.patches.photos.viewer.photosExifHudInspectorPatch
import app.zaxor.patches.photos.viewer.photosExynosVideoCompatPatch
import app.zaxor.patches.photos.viewer.photosFloatingTabBarPatch
import app.zaxor.patches.photos.viewer.photosHighRefreshRatePatch
import app.zaxor.patches.photos.viewer.photosJournalNotesVaultPatch
import app.zaxor.patches.photos.viewer.photosKeepScreenOnViewerPatch
import app.zaxor.patches.photos.viewer.photosMonochromeViewingPatch
import app.zaxor.patches.photos.viewer.photosOledNightDimmerPatch
import app.zaxor.patches.photos.viewer.photosPerAppProxyRouterPatch
import app.zaxor.patches.photos.viewer.photosStoryFontsCarouselPatch
import app.zaxor.patches.photos.viewer.photosVideoLoudnessNormalizerPatch
import app.zaxor.patches.photos.viewer.photosViewerDoubleBackGuardPatch
import app.zaxor.patches.photos.viewer.photosViewerMaxBrightnessPatch
import app.zaxor.patches.photos.viewer.photosViewerOrientationLockPatch
import app.zaxor.patches.photos.viewer.photosViewingSessionTimerPatch
import app.zaxor.patches.photos.viewer.photosViewerSessionTimerPatch
import app.zaxor.patches.photos.viewer.photosDuplicateHashScannerPatch
import app.zaxor.patches.photos.viewer.photosExifPrivacyPreviewPatch
import app.zaxor.patches.photos.viewer.photosOledViewerDimmerPatch
import app.zaxor.patches.photos.viewer.photosHighContrastDatesPatch
import app.zaxor.patches.photos.viewer.photosThumbnailMemGuardPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PhotosExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        photosSettingsMenuPatch,
        // Clean, AI & Promos (7)
        photosHideAiToolsPatch,
        photosHideStoragePromosPatch,
        photosHideMemoriesNagsPatch,
        photosHidePrintShopOffersPatch,
        photosRemoveTelemetryPatch,
        photosAutoDownloadAiModelsPatch,
        photosRestoreMadeForYouPatch,
        // Camera & Local Media (7)
        photosOnlyRealCameraDcimPatch,
        photosEnableDcimBackupControlPatch,
        photosFixDcimClassificationPatch,
        photosIndependentMediaScannerPatch,
        photosLift200MbMediaCapPatch,
        photosUploadPhotosOnlyPatch,
        photosTimelineFolderFilterPatch,
        // Viewer & Display (14)
        photosAmoledDarkThemePatch,
        photosViewerMaxBrightnessPatch,
        photosKeepScreenOnViewerPatch,
        photosHighRefreshRatePatch,
        photosOledNightDimmerPatch,
        photosDisableHapticsPatch,
        photosFloatingTabBarPatch,
        photosStoryFontsCarouselPatch,
        photosExynosVideoCompatPatch,
        photosViewerDoubleBackGuardPatch,
        photosMonochromeViewingPatch,
        photosViewerOrientationLockPatch,
        photosExifHudInspectorPatch,
        photosVideoLoudnessNormalizerPatch,
        photosCustomUiFontScalePatch,
        photosViewingSessionTimerPatch,
        photosViewerSessionTimerPatch,
        // Privacy & Security (9)
        photosBiometricAppLockPatch,
        photosPrivacyRecentsShieldPatch,
        photosExifPrivacyScrubberPatch,
        photosSanitizeSharedLinksPatch,
        photosDoubleBackExitPatch,
        photosCacheDiagnosticsCleanerPatch,
        photosLocalPhotoNotesVaultPatch,
        photosNomediaFolderShieldPatch,
        photosJournalNotesVaultPatch,
        // MicroG & System (14)
        photosFloatingSettingsPillPatch,
        photosFixSelectedAccountPatch,
        photosGmsCoreSupportPatch,
        photosChangePackageNamePatch,
        photosCustomAppNamePatch,
        photosDisablePlayAutoUpdatesPatch,
        photosCrashHandlerLogsPatch,
        photosToolkitPatch,
        photosPhenotypeFlagManagerPatch,
        photosHeadphoneAutopausePatch,
        photosMeteredBackupReminderPatch,
        photosThermalBatteryGovernorPatch,
        photosPerAppProxyRouterPatch,
        // Wave V Original Non-Root Innovations (5)
        photosDuplicateHashScannerPatch,
        photosExifPrivacyPreviewPatch,
        photosOledViewerDimmerPatch,
        photosHighContrastDatesPatch,
        photosThumbnailMemGuardPatch,
    )

    private val optInPatches = setOf(
        photosAutoDownloadAiModelsPatch,
        photosRestoreMadeForYouPatch,
        photosEnableDcimBackupControlPatch,
        photosFixDcimClassificationPatch,
        photosLift200MbMediaCapPatch,
        photosUploadPhotosOnlyPatch,
        photosTimelineFolderFilterPatch,
        photosDisableHapticsPatch,
        photosFloatingTabBarPatch,
        photosStoryFontsCarouselPatch,
        photosExynosVideoCompatPatch,
        photosViewerDoubleBackGuardPatch,
        photosViewerOrientationLockPatch,
        photosVideoLoudnessNormalizerPatch,
        photosViewingSessionTimerPatch,
        photosBiometricAppLockPatch,
        photosPrivacyRecentsShieldPatch,
        photosGmsCoreSupportPatch,
        photosChangePackageNamePatch,
        photosCustomAppNamePatch,
        photosDisablePlayAutoUpdatesPatch,
        photosPhenotypeFlagManagerPatch,
        photosMonochromeViewingPatch,
        photosCustomUiFontScalePatch,
        photosViewerSessionTimerPatch,
        photosPerAppProxyRouterPatch,
        photosOledViewerDimmerPatch,
        photosHighContrastDatesPatch,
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
        assertEquals(59, allPatches.size, "Expected 59 Google Photos patches (1 base + 58 features).")
        assertEquals(59, allPatches.mapNotNull { it.name }.toSet().size, "All Photos patch names must be unique.")

        for (patch in allPatches) {
            assertFalse(patch.name.isNullOrBlank(), "Patch name must not be blank.")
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
    fun `Kotlin PhotosFeatureId stays 1-to-1 with Java PhotosPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/photos")
        val extRoot = File(repoRoot, "extensions/photos/src/main/java/app/zaxor/extension/photos")

        val featureJava = File(extRoot, "PhotosPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(58, javaFeatureIds.size, "Expected 58 enum entries in PhotosPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            PhotosFeatureId.HIDE_AI_TOOLS,
            PhotosFeatureId.HIDE_STORAGE_PROMOS,
            PhotosFeatureId.HIDE_MEMORIES_NAGS,
            PhotosFeatureId.HIDE_PRINT_SHOP_OFFERS,
            PhotosFeatureId.REMOVE_TELEMETRY,
            PhotosFeatureId.AUTO_DOWNLOAD_AI_MODELS,
            PhotosFeatureId.RESTORE_MADE_FOR_YOU,
            PhotosFeatureId.ONLY_REAL_CAMERA_DCIM,
            PhotosFeatureId.ENABLE_DCIM_BACKUP_CONTROL,
            PhotosFeatureId.FIX_DCIM_CLASSIFICATION,
            PhotosFeatureId.INDEPENDENT_MEDIA_SCANNER,
            PhotosFeatureId.LIFT_200MB_MEDIA_CAP,
            PhotosFeatureId.UPLOAD_PHOTOS_ONLY,
            PhotosFeatureId.TIMELINE_FOLDER_FILTER,
            PhotosFeatureId.AMOLED_DARK_THEME,
            PhotosFeatureId.VIEWER_MAX_BRIGHTNESS,
            PhotosFeatureId.KEEP_SCREEN_ON_VIEWER,
            PhotosFeatureId.HIGH_REFRESH_RATE,
            PhotosFeatureId.OLED_NIGHT_DIMMER,
            PhotosFeatureId.DISABLE_HAPTICS,
            PhotosFeatureId.FLOATING_TAB_BAR,
            PhotosFeatureId.STORY_FONTS_MEMORY_CAROUSEL,
            PhotosFeatureId.EXYNOS_VIDEO_COMPAT,
            PhotosFeatureId.VIEWER_DOUBLE_BACK_GUARD,
            PhotosFeatureId.MONOCHROME_VIEWING_MODE,
            PhotosFeatureId.VIEWER_ORIENTATION_LOCK,
            PhotosFeatureId.EXIF_HUD_INSPECTOR,
            PhotosFeatureId.VIDEO_LOUDNESS_NORMALIZER,
            PhotosFeatureId.CUSTOM_UI_FONT_SCALE,
            PhotosFeatureId.VIEWING_SESSION_TIMER,
            PhotosFeatureId.VIEWER_SESSION_TIMER,
            PhotosFeatureId.BIOMETRIC_APP_LOCK,
            PhotosFeatureId.PRIVACY_RECENTS_SHIELD,
            PhotosFeatureId.EXIF_PRIVACY_SCRUBBER,
            PhotosFeatureId.SANITIZE_SHARED_LINKS,
            PhotosFeatureId.DOUBLE_BACK_EXIT,
            PhotosFeatureId.CACHE_DIAGNOSTICS_CLEANER,
            PhotosFeatureId.LOCAL_PHOTO_NOTES_VAULT,
            PhotosFeatureId.NOMEDIA_FOLDER_SHIELD,
            PhotosFeatureId.PHOTO_JOURNAL_VAULT,
            PhotosFeatureId.FLOATING_SETTINGS_PILL,
            PhotosFeatureId.FIX_SELECTED_ACCOUNT,
            PhotosFeatureId.GMSCORE_SUPPORT,
            PhotosFeatureId.CHANGE_PACKAGE_NAME,
            PhotosFeatureId.CUSTOM_APP_NAME,
            PhotosFeatureId.DISABLE_PLAY_AUTO_UPDATES,
            PhotosFeatureId.CRASH_HANDLER_LOGS,
            PhotosFeatureId.PHOTOS_TOOLKIT,
            PhotosFeatureId.PHENOTYPE_FLAG_MANAGER,
            PhotosFeatureId.HEADPHONE_AUTOPAUSE,
            PhotosFeatureId.METERED_BACKUP_REMINDER,
            PhotosFeatureId.THERMAL_BATTERY_GOVERNOR,
            PhotosFeatureId.PER_APP_PROXY_ROUTER,
            PhotosFeatureId.PHOTOS_DUPLICATE_HASH_SCANNER,
            PhotosFeatureId.PHOTOS_EXIF_PRIVACY_PREVIEW,
            PhotosFeatureId.PHOTOS_OLED_VIEWER_DIMMER,
            PhotosFeatureId.PHOTOS_HIGH_CONTRAST_DATES,
            PhotosFeatureId.PHOTOS_THUMBNAIL_MEM_GUARD,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin PhotosFeatureId must match Java PhotosPatchFeature 1:1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markPhotosFeatureApplied\(PhotosFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(58, markedConsts.size, "All 58 feature patches must call markPhotosFeatureApplied(...).")
    }

    @Test
    fun `Photos suite is strictly non-root and zero R8 hardcoding`() {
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
            "SYSTEM_ALERT_WINDOW",
            "WRITE_SETTINGS",
            "QUERY_ALL_PACKAGES",
            "MANAGE_EXTERNAL_STORAGE",
            "de.robv.android.xposed",
            "NEXUS_PRELOAD",
            "PIXEL_2016_PRELOAD",
            "PIXEL_2020_MIDYEAR_EXPERIENCE",
            "spoofBuildField",
            "photosSpoofFeaturesPatch",
        )
        val r8DescriptorRe = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        val hexResIdRe = Regex("""0x7f[0-9a-fA-F]{6}""")

        for (dir in scanDirs) {
            dir.walkTopDown().filter { it.isFile && (it.extension == "kt" || it.extension == "java") }.forEach { f ->
                val text = f.readText()
                for (tok in forbiddenTokens) {
                    assertFalse(
                        text.contains(tok),
                        "Forbidden non-root/policy token '$tok' found in ${f.name}",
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
