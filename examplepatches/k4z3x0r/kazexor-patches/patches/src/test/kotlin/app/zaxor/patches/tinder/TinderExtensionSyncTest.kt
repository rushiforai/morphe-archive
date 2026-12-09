// patches/src/test/kotlin/app/zaxor/patches/tinder/TinderExtensionSyncTest.kt
// Kotlin / kotlin.test + JUnit 5 (JVM 11) / Contract sync, version-resilience & non-root policy tests for Tinder X0R

package app.zaxor.patches.tinder

import app.zaxor.patches.tinder.ads.disableConsentPromptPatch
import app.zaxor.patches.tinder.ads.disableDynamicPaywallPatch
import app.zaxor.patches.tinder.ads.disableLikesYouUpsellPatch
import app.zaxor.patches.tinder.ads.disablePaywallFlowPatch
import app.zaxor.patches.tinder.ads.disableRewardedVideoSheetsPatch
import app.zaxor.patches.tinder.ads.removeOfferPillPatch
import app.zaxor.patches.tinder.ads.removePlanBannersPatch
import app.zaxor.patches.tinder.ads.removeSponsoredMessagesPatch
import app.zaxor.patches.tinder.ads.removeSwipeAdsPatch
import app.zaxor.patches.tinder.ads.removeUpsellDialogsPatch
import app.zaxor.patches.tinder.privacy.biometricAppLockPatch
import app.zaxor.patches.tinder.privacy.blockScreenshotDetectionPatch
import app.zaxor.patches.tinder.privacy.blockTrackersPatch
import app.zaxor.patches.tinder.privacy.doubleBackExitPatch
import app.zaxor.patches.tinder.privacy.ghostTypingIndicatorPatch
import app.zaxor.patches.tinder.privacy.privacyRecentsShieldPatch
import app.zaxor.patches.tinder.privacy.sanitizeSharingLinksPatch
import app.zaxor.patches.tinder.settings.tinderSettingsMenuPatch
import app.zaxor.patches.tinder.shared.TinderConstants
import app.zaxor.patches.tinder.shared.TinderFeatureId
import app.zaxor.patches.tinder.swipe.blockUserButtonPatch
import app.zaxor.patches.tinder.swipe.confirmSuperLikePatch
import app.zaxor.patches.tinder.swipe.dailySwipeGuardPatch
import app.zaxor.patches.tinder.swipe.distanceFirstPatch
import app.zaxor.patches.tinder.swipe.grayscaleMindfulModePatch
import app.zaxor.patches.tinder.swipe.icebreakerTemplatesPatch
import app.zaxor.patches.tinder.swipe.matchNotesVaultPatch
import app.zaxor.patches.tinder.swipe.outdoorCardBrightnessPatch
import app.zaxor.patches.tinder.swipe.passUnmatchConfirmGuardPatch
import app.zaxor.patches.tinder.swipe.profileBioCopyShortcutPatch
import app.zaxor.patches.tinder.swipe.swipeSessionBreakTimerPatch
import app.zaxor.patches.tinder.swipe.swipeStatsPatch
import app.zaxor.patches.tinder.swipe.tinderAccidentalSuperlikeGuardPatch
import app.zaxor.patches.tinder.swipe.tinderCustomFontScalePatch
import app.zaxor.patches.tinder.swipe.tinderHighContrastBioTextPatch
import app.zaxor.patches.tinder.swipe.tinderOfflineSafetyChecklistPatch
import app.zaxor.patches.tinder.swipe.tinderPerAppProxyRouterPatch
import app.zaxor.patches.tinder.swipe.tinderPreUploadExifStripPatch
import app.zaxor.patches.tinder.swipe.tinderSessionSwipeBudgetPatch
import app.zaxor.patches.tinder.swipe.tinderStorageCacheCleanerPatch
import app.zaxor.patches.tinder.swipe.unlimitedRewindPatch
import app.zaxor.patches.tinder.swipe.versionWatermarkPatch
import app.zaxor.patches.tinder.system.amoledThemePatch
import app.zaxor.patches.tinder.system.crashHandlerLogsPatch
import app.zaxor.patches.tinder.system.customTinderAppNamePatch
import app.zaxor.patches.tinder.system.disableHapticsPatch
import app.zaxor.patches.tinder.system.fixWebViewPreconnectPatch
import app.zaxor.patches.tinder.system.floatingSettingsPillPatch
import app.zaxor.patches.tinder.system.headphoneAutopausePatch
import app.zaxor.patches.tinder.system.highRefreshRatePatch
import app.zaxor.patches.tinder.system.keepScreenOnPatch
import app.zaxor.patches.tinder.system.loginCompatibilityHelperPatch
import app.zaxor.patches.tinder.system.orientationLockPatch
import app.zaxor.patches.tinder.system.screenComfortDimmerPatch
import app.zaxor.patches.tinder.system.spoofSignaturePatch
import app.zaxor.patches.tinder.system.thermalBatteryGovernorPatch
import app.zaxor.patches.tinder.system.tinderChangePackageNamePatch
import app.zaxor.patches.tinder.system.tinderDisablePlayAutoUpdatesPatch
import app.zaxor.patches.tinder.system.tinderGmsCoreSupportPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class TinderExtensionSyncTest {

    private val allPatches = listOf(
        // Settings (1)
        tinderSettingsMenuPatch,
        // Swipe & Discovery (9)
        unlimitedRewindPatch,
        distanceFirstPatch,
        blockUserButtonPatch,
        swipeStatsPatch,
        confirmSuperLikePatch,
        versionWatermarkPatch,
        dailySwipeGuardPatch,
        matchNotesVaultPatch,
        icebreakerTemplatesPatch,
        passUnmatchConfirmGuardPatch,
        swipeSessionBreakTimerPatch,
        profileBioCopyShortcutPatch,
        // Ads & Upsells (10)
        removeSwipeAdsPatch,
        removeSponsoredMessagesPatch,
        removeOfferPillPatch,
        removePlanBannersPatch,
        removeUpsellDialogsPatch,
        disableLikesYouUpsellPatch,
        disableRewardedVideoSheetsPatch,
        disablePaywallFlowPatch,
        disableDynamicPaywallPatch,
        disableConsentPromptPatch,
        // Privacy & Stealth (7)
        blockScreenshotDetectionPatch,
        ghostTypingIndicatorPatch,
        blockTrackersPatch,
        sanitizeSharingLinksPatch,
        biometricAppLockPatch,
        privacyRecentsShieldPatch,
        doubleBackExitPatch,
        tinderPerAppProxyRouterPatch,
        // Interface & System (21)
        fixWebViewPreconnectPatch,
        spoofSignaturePatch,
        tinderGmsCoreSupportPatch,
        loginCompatibilityHelperPatch,
        headphoneAutopausePatch,
        thermalBatteryGovernorPatch,
        floatingSettingsPillPatch,
        amoledThemePatch,
        screenComfortDimmerPatch,
        highRefreshRatePatch,
        disableHapticsPatch,
        keepScreenOnPatch,
        orientationLockPatch,
        crashHandlerLogsPatch,
        customTinderAppNamePatch,
        tinderChangePackageNamePatch,
        tinderDisablePlayAutoUpdatesPatch,
        grayscaleMindfulModePatch,
        outdoorCardBrightnessPatch,
        tinderCustomFontScalePatch,
        tinderStorageCacheCleanerPatch,
        // Wave V Original Non-Root Innovations (5)
        tinderAccidentalSuperlikeGuardPatch,
        tinderSessionSwipeBudgetPatch,
        tinderHighContrastBioTextPatch,
        tinderPreUploadExifStripPatch,
        tinderOfflineSafetyChecklistPatch,
    )

    private val optInPatches = setOf(
        confirmSuperLikePatch,
        dailySwipeGuardPatch,
        passUnmatchConfirmGuardPatch,
        swipeSessionBreakTimerPatch,
        disablePaywallFlowPatch,
        disableDynamicPaywallPatch,
        disableConsentPromptPatch,
        biometricAppLockPatch,
        privacyRecentsShieldPatch,
        tinderPerAppProxyRouterPatch,
        disableHapticsPatch,
        keepScreenOnPatch,
        orientationLockPatch,
        customTinderAppNamePatch,
        tinderChangePackageNamePatch,
        tinderDisablePlayAutoUpdatesPatch,
        tinderGmsCoreSupportPatch,
        grayscaleMindfulModePatch,
        outdoorCardBrightnessPatch,
        tinderCustomFontScalePatch,
        tinderAccidentalSuperlikeGuardPatch,
        tinderSessionSwipeBudgetPatch,
        tinderHighContrastBioTextPatch,
    )

    private fun locateRepoRoot(): File? {
        var cur: File? = File(System.getProperty("user.dir")).absoluteFile
        repeat(6) {
            if (cur != null && File(cur, "settings.gradle.kts").isFile && File(cur, "extensions/tinder").isDirectory) {
                return cur
            }
            cur = cur?.parentFile
        }
        return null
    }

    @Test
    fun `every Tinder patch has valid metadata, category, defaults, and verified official signature`() {
        val allowedCategories = setOf(
            TinderConstants.CATEGORY_SETTINGS,
            TinderConstants.CATEGORY_SWIPE,
            TinderConstants.CATEGORY_ADS,
            TinderConstants.CATEGORY_PRIVACY,
            TinderConstants.CATEGORY_SYSTEM,
        )
        assertEquals(57, allPatches.size, "Expected 57 Tinder patches (1 base + 56 features).")
        assertEquals(57, allPatches.mapNotNull { it.name }.toSet().size, "All Tinder patch names must be unique.")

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
            assertNotNull(compat, "Patch ${patch.name} must declare Tinder compatibility.")
            assertEquals(TinderConstants.PACKAGE_NAME, compat.packageName)
            assertTrue(
                compat.signatures?.contains(TinderConstants.TINDER_SIGNATURE_SHA256) == true,
                "Patch ${patch.name} must include verified official O=Tinder SHA-256 signature.",
            )
        }
    }

    @Test
    fun `Kotlin TinderFeatureId stays 1-to-1 with Java TinderPatchFeature`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val patchesRoot = File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/tinder")
        val extRoot = File(repoRoot, "extensions/tinder/src/main/java/app/zaxor/extension/tinder")

        val featureJava = File(extRoot, "TinderPatchFeature.java").readText()
        val enumEntryRegex = Regex(
            """[A-Z0-9_]+\(\s*"([^"]+)",\s*"([^"]+)",\s*(true|false),\s*Section\.""",
            RegexOption.DOT_MATCHES_ALL,
        )
        val javaFeatureIds = enumEntryRegex.findAll(featureJava).map { it.groupValues[1] }.toSet()
        assertEquals(56, javaFeatureIds.size, "Expected 56 enum entries in TinderPatchFeature.java.")

        val kotlinFeatureIds = setOf(
            TinderFeatureId.UNLIMITED_REWIND,
            TinderFeatureId.DISTANCE_FIRST,
            TinderFeatureId.BLOCK_USER_BUTTON,
            TinderFeatureId.SWIPE_STATS,
            TinderFeatureId.CONFIRM_SUPER_LIKE,
            TinderFeatureId.VERSION_WATERMARK,
            TinderFeatureId.DAILY_SWIPE_GUARD,
            TinderFeatureId.MATCH_NOTES_VAULT,
            TinderFeatureId.ICEBREAKER_TEMPLATES,
            TinderFeatureId.PASS_UNMATCH_CONFIRM_GUARD,
            TinderFeatureId.SWIPE_SESSION_BREAK_TIMER,
            TinderFeatureId.PROFILE_BIO_COPY_SHORTCUT,
            TinderFeatureId.REMOVE_SWIPE_ADS,
            TinderFeatureId.REMOVE_SPONSORED_MESSAGES,
            TinderFeatureId.REMOVE_OFFER_PILL,
            TinderFeatureId.REMOVE_PLAN_BANNERS,
            TinderFeatureId.REMOVE_UPSELL_DIALOGS,
            TinderFeatureId.DISABLE_LIKES_YOU_UPSELL,
            TinderFeatureId.DISABLE_REWARDED_VIDEO_SHEETS,
            TinderFeatureId.DISABLE_PAYWALL_FLOW,
            TinderFeatureId.DISABLE_DYNAMIC_PAYWALL,
            TinderFeatureId.DISABLE_CONSENT_PROMPT,
            TinderFeatureId.BLOCK_SCREENSHOT_DETECTION,
            TinderFeatureId.GHOST_TYPING_INDICATOR,
            TinderFeatureId.BLOCK_TRACKERS,
            TinderFeatureId.SANITIZE_SHARING_LINKS,
            TinderFeatureId.BIOMETRIC_APP_LOCK,
            TinderFeatureId.PRIVACY_RECENTS_SHIELD,
            TinderFeatureId.DOUBLE_BACK_EXIT,
            TinderFeatureId.PER_APP_PROXY_ROUTER,
            TinderFeatureId.FIX_WEBVIEW_PRECONNECT,
            TinderFeatureId.SPOOF_SIGNATURE,
            TinderFeatureId.GMSCORE_SUPPORT,
            TinderFeatureId.LOGIN_COMPATIBILITY_HELPER,
            TinderFeatureId.HEADPHONE_AUTOPAUSE,
            TinderFeatureId.THERMAL_BATTERY_GOVERNOR,
            TinderFeatureId.FLOATING_SETTINGS_PILL,
            TinderFeatureId.AMOLED_THEME,
            TinderFeatureId.SCREEN_COMFORT_DIMMER,
            TinderFeatureId.HIGH_REFRESH_RATE,
            TinderFeatureId.DISABLE_HAPTICS,
            TinderFeatureId.KEEP_SCREEN_ON,
            TinderFeatureId.ORIENTATION_LOCK,
            TinderFeatureId.CRASH_HANDLER_LOGS,
            TinderFeatureId.CUSTOM_APP_NAME,
            TinderFeatureId.CHANGE_PACKAGE_NAME,
            TinderFeatureId.DISABLE_PLAY_AUTO_UPDATES,
            TinderFeatureId.GRAYSCALE_MINDFUL_MODE,
            TinderFeatureId.OUTDOOR_CARD_BRIGHTNESS,
            TinderFeatureId.CUSTOM_UI_FONT_SCALE,
            TinderFeatureId.STORAGE_CACHE_CLEANER,
            TinderFeatureId.TINDER_ACCIDENTAL_SUPERLIKE_GUARD,
            TinderFeatureId.TINDER_SESSION_SWIPE_BUDGET,
            TinderFeatureId.TINDER_HIGH_CONTRAST_BIO_TEXT,
            TinderFeatureId.TINDER_PRE_UPLOAD_EXIF_STRIP,
            TinderFeatureId.TINDER_OFFLINE_SAFETY_CHECKLIST,
        )
        assertEquals(javaFeatureIds, kotlinFeatureIds, "Kotlin TinderFeatureId must match Java TinderPatchFeature 1:1.")

        val combinedKotlin = patchesRoot.walkTopDown()
            .filter { it.isFile && it.extension == "kt" && !it.path.contains("${File.separator}shared${File.separator}") }
            .joinToString("\n") { it.readText() }
        val markRegex = Regex("""markTinderFeatureApplied\(TinderFeatureId\.([A-Z0-9_]+)\)""")
        val markedConsts = markRegex.findAll(combinedKotlin).map { it.groupValues[1] }.toSet()
        assertEquals(56, markedConsts.size, "All 56 feature patches must call markTinderFeatureApplied(...).")
    }

    @Test
    fun `Tinder suite is strictly non-root, zero org-lsposed, and zero hardcoded R8 defpackage descriptors`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val scanDirs = listOf(
            File(repoRoot, "patches/src/main/kotlin/app/zaxor/patches/tinder"),
            File(repoRoot, "extensions/tinder/src/main/java/app/zaxor/extension/tinder"),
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
        )
        // Forbid hardcoded defpackage R8 descriptors like "Lkh30;" or "Lpyl;" or "Lbk60;"
        val r8DescriptorRe = Regex("""["']L[a-z][a-z0-9]{1,4};["']""")
        // Forbid hardcoded Android compiled resource hex IDs (0x7f......)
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
                assertEquals(
                    null,
                    r8Hit?.value,
                    "Hardcoded obfuscated R8 descriptor ${r8Hit?.value} found in ${f.name}",
                )
                val hexHit = hexResIdRe.find(text)
                assertEquals(
                    null,
                    hexHit?.value,
                    "Hardcoded Android hex resource ID ${hexHit?.value} found in ${f.name}",
                )
            }
        }
    }
}
