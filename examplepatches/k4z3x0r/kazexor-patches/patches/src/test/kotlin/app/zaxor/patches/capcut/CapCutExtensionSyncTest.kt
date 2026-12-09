package app.zaxor.patches.capcut

import app.morphe.patcher.patch.Patch
import app.zaxor.patches.capcut.audio.*
import app.zaxor.patches.capcut.drafts.*
import app.zaxor.patches.capcut.editor.*
import app.zaxor.patches.capcut.privacy.*
import app.zaxor.patches.capcut.settings.capcutSettingsMenuPatch
import app.zaxor.patches.capcut.shared.CapCutConstants
import app.zaxor.patches.capcut.shared.CapCutFeatureId
import app.zaxor.patches.capcut.system.*
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class CapCutExtensionSyncTest {
    private val allPatches: List<Patch> = listOf(
        // Settings (1)
        capcutSettingsMenuPatch,
        // Timeline & Editing (20)
        capcutKeepScreenOnEditorPatch,
        capcutHighRefreshRatePatch,
        capcutEditorBackGuardPatch,
        capcutExportWakeLockChimePatch,
        capcutEditorOrientationLockPatch,
        capcutDisableHapticsPatch,
        capcutAmoledEditorCanvasPatch,
        capcutOledNightDimmerPatch,
        capcutOutdoorBrightnessBoostPatch,
        capcutFramingSafeZoneGridPatch,
        capcutDefaultStartupEditTabPatch,
        capcutCleanHomeBadgesPatch,
        capcutAspectRatioCinemaMattePatch,
        capcutWhiteBalanceRefPillPatch,
        capcutCinemaMatteGuidesPatch,
        capcutGoldenRatioOverlayPatch,
        capcutWorkspaceQuickPresetsPatch,
        capcutOfflineEditingBannerPatch,
        capcutMonochromeLumaCheckPatch,
        capcutCustomUiFontScalePatch,
        capcutTimelinePrecisionScrubPatch,
        capcutCompactMultitrackDensityPatch,
        capcutPreviewSpeedPresetsPatch,
        capcutPreviewAbLoopRegionPatch,
        capcutColorblindWaveformPalettePatch,
        capcutHighContrastTimelineA11yPatch,
        capcutKeyboardStylusShortcutsPatch,
        // Drafts & Storage (26)
        capcutProjectNotesVaultPatch,
        capcutDraftMetadataInspectorPatch,
        capcutSafeDraftBackupExportPatch,
        capcutGranularStorageCleanerPatch,
        capcutNoMediaCacheGuardPatch,
        capcutPreExportStorageGuardPatch,
        capcutExportThermalMonitorPatch,
        capcutEditSessionTimerPatch,
        capcutRemoveExtraLanguageAssetsPatch,
        capcutRemoveUnusedAdNativeLibPatch,
        capcutExportBatteryGuardPatch,
        capcutAutoTrimCacheOnBgPatch,
        capcutPinnedProjectsLedgerPatch,
        capcutDraftHealthVerifierPatch,
        capcutAutoSnapshotDraftsPatch,
        capcutProjectStorageBreakdownPatch,
        capcutPreExportChecklistPatch,
        capcutExportHistoryLogPatch,
        capcutLowBatteryExportWarningPatch,
        capcutRenderSessionLedgerPatch,
        capcutProjectFolderTagsPatch,
        capcutDuplicateClipDetectorPatch,
        capcutThumbnailCacheBudgetPatch,
        capcutLowMemRenderOomShieldPatch,
        capcutExportBitrateCalculatorPatch,
        capcutPreExportAutoCheckpointPatch,
        // Audio & Playback (6)
        capcutHeadphoneDisconnectAutoPausePatch,
        capcutEarHealthVolumeGuardPatch,
        capcutPreviewLoudnessMonitorPatch,
        capcutBluetoothA2dpLatencyBadgePatch,
        capcutBackgroundPreviewAutoPausePatch,
        capcutAudioPeakHeadroomMeterPatch,
        // Privacy & Network (11)
        capcutBlockTelemetryTrackersPatch,
        capcutAllowFunctionalHostsPatch,
        capcutUseAlternateApiEndpointsPatch,
        capcutVpnProxyCompatibilityPatch,
        capcutSuppressLoginNagsPatch,
        capcutHideStartupSplashAdsPatch,
        capcutSanitizeSharedLinksPatch,
        capcutBiometricAppLockPatch,
        capcutPrivacyRecentsShieldPatch,
        capcutStrictPrivacyClipboardPatch,
        capcutPerAppProxyRouterPatch,
        // System & Coexistence (8)
        capcutScopeCloneDeeplinksPatch,
        capcutSuppressForcedUpdatePopupsPatch,
        capcutFloatingSettingsPillPatch,
        capcutCrashHandlerLogsPatch,
        capcutDraftCrashRecoveryNoticePatch,
        capcutDisablePlayAutoUpdatesPatch,
        capcutCustomLauncherAppNamePatch,
        capcutChangePackageNamePatch,
    )

    private fun locateRepoRoot(): File {
        var dir: File? = File(System.getProperty("user.dir")).absoluteFile
        while (dir != null) {
            if (File(dir, "settings.gradle.kts").isFile && File(dir, "patches").isDirectory) return dir
            dir = dir.parentFile
        }
        error("Could not locate repo root")
    }

    @Test
    fun `capcut patch suite has 79 unique patches targeting official 20_5_0 and syncs 1-to-1 with Java extension`() {
        assertEquals(79, allPatches.size)
        val names = allPatches.mapNotNull { it.name }
        assertEquals(79, names.size, "Every CapCut patch must declare a non-null name")
        assertEquals(names.toSet().size, names.size, "Duplicate CapCut patch names detected")

        val versions = CapCutConstants.COMPATIBILITY_CAPCUT.targets.mapNotNull { it.version }
        assertTrue("20.5.0" in versions, "CapCut must target verified official 20.5.0")
        assertEquals("com.lemon.lvoverseas", CapCutConstants.PACKAGE_NAME)

        val root = locateRepoRoot()
        val javaEnum = File(root, "extensions/capcut/src/main/java/app/zaxor/extension/capcut/CapCutPatchFeature.java").readText()
        val enumIds = Regex(""""([a-z0-9_]+)",\s*Section\.""").findAll(javaEnum).map { it.groupValues[1] }.toSet()
        assertEquals(CapCutFeatureId.ALL.toSet(), enumIds, "CapCutFeatureId.ALL must match CapCutPatchFeature 1-to-1")

        // Regression guard: side-by-side clone must rename oldPkg: process suffixes, multi-entry targetProcesses, android:process, schemes, cct hosts, and pkg actions
        val coexistKt = File(root, "patches/src/main/kotlin/app/zaxor/patches/capcut/system/CapCutSystemAndCoexistPatches.kt").readText()
        assertTrue(coexistKt.contains("\$oldPkg:"), "CapCut clone must rename targetProcesses suffixes like com.lemon.lvoverseas:smp")
        assertTrue(coexistKt.contains("targetProcs.split(',')"), "CapCut clone must split comma-separated android:targetProcesses lists")
        assertTrue(coexistKt.contains("\"android:process\""), "CapCut clone must rename package-qualified android:process")
        assertTrue(coexistKt.contains("android:scheme"), "CapCut clone must rename package-owned URI schemes")
        assertTrue(coexistKt.contains("cct.\$oldPkg"), "CapCut clone must rename cct.<oldPkg> hosts")
    }

    @Test
    fun `capcut sources strictly exclude prohibited entitlement bypasses cracking and forbidden permissions`() {
        val root = locateRepoRoot()
        val dirs = listOf(
            File(root, "patches/src/main/kotlin/app/zaxor/patches/capcut"),
            File(root, "extensions/capcut/src/main"),
        )
        val forbidden = listOf(
            "HiddenApiBypass",
            "LSPosed",
            "XposedBridge",
            "Runtime.getRuntime().exec",
            "ProcessBuilder",
            "SYSTEM_ALERT_WINDOW",
            "MANAGE_EXTERNAL_STORAGE",
            "QUERY_ALL_PACKAGES",
            "WRITE_SETTINGS",
            "SubscribeImpl",
            "PayVipImpl",
            "UserVipInfo",
            "UserDetailInfo",
            "WatermarkBusinessFunction",
            "TemplateExportUltraHdUtils",
            "CutSamePurchaseViewModel",
            "BillingClientImpl",
            "RewardShowResult",
            "CrackingInterceptor",
            "com.pgl.ssdk",
            "LX/",
            // Permanent policy guard (Issues #23/#24/#25): never suppress security notices, spoof ByteDance cert, or spoof EffectManager WAF
            "image_lynx_global_unsafe_pkg_modal",
            "showApkError",
            "OFFICIAL_CERT_BASE64",
            "resolveEffectPlatform",
            "resolveEffectDeviceId",
            "restore_signing_certificate",
            "fix_effects_filters_loading",
        )
        for (dir in dirs) {
            for (f in dir.walkTopDown().filter {
                it.isFile &&
                    (it.extension == "kt" || it.extension == "java" || it.extension == "xml") &&
                    !it.invariantSeparatorsPath.contains("/capcut/pro/")
            }) {
                val txt = f.readText()
                for (tok in forbidden) {
                    assertFalse(txt.contains(tok), "Forbidden token '$tok' found in ${f.relativeTo(root)}")
                }
            }
        }
    }
}
