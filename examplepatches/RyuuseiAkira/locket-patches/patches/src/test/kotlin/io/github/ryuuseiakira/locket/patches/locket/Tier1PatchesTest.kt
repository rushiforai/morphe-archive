// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/Tier1PatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for all 10 Wave B Tier 1 patches & Cache Manager wiring

package io.github.ryuuseiakira.locket.patches.locket

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.camera.ALLOWED_AUTO_SAVE_SENT_SCOPES
import io.github.ryuuseiakira.locket.patches.locket.camera.autoSaveSentMomentsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.fixWeatherLocationOverlaysPatch
import io.github.ryuuseiakira.locket.patches.locket.history.monthlyRewind247Patch
import io.github.ryuuseiakira.locket.patches.locket.misc.keepScreenAwakePatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.ALLOWED_NOTIF_PRIVACY_MODES
import io.github.ryuuseiakira.locket.patches.locket.privacy.ALLOWED_NOTIF_PRIVACY_TEXTS
import io.github.ryuuseiakira.locket.patches.locket.privacy.bypassRecaptchaGatesPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.notificationPrivacyShieldPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.recentsPrivacyShieldPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.usernameInFriendListsPatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.ALLOWED_HIGH_REFRESH_RATE_MODES
import io.github.ryuuseiakira.locket.patches.locket.ui.highRefreshRatePatch
import io.github.ryuuseiakira.locket.patches.locket.widget.cleanMinimalWidgetPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Tier1PatchesTest {

    @Test
    fun `all 10 Wave B Tier 1 patches declare expected names, categories, defaults, compatibility, and dependencies`() {
        val specs = listOf(
            Triple(fixWeatherLocationOverlaysPatch, "Fix Weather & Location overlays", Constants.CATEGORY_CAPTIONS),
            Triple(bypassRecaptchaGatesPatch, "Bypass remaining reCAPTCHA gates", Constants.CATEGORY_WIDGETS_SYSTEM),
            Triple(autoSaveSentMomentsPatch, "Auto-save sent moments", Constants.CATEGORY_CAMERA_MEDIA),
            Triple(notificationPrivacyShieldPatch, "Notification privacy shield", Constants.CATEGORY_FEED_PRIVACY),
            Triple(recentsPrivacyShieldPatch, "Hide Locket in Recents", Constants.CATEGORY_FEED_PRIVACY),
            Triple(cleanMinimalWidgetPatch, "Minimalist home-screen widget", Constants.CATEGORY_WIDGETS_SYSTEM),
            Triple(highRefreshRatePatch, "High refresh rate & fast gallery", Constants.CATEGORY_APPEARANCE),
            Triple(monthlyRewind247Patch, "Monthly Rewind 24/7", Constants.CATEGORY_FEED_PRIVACY),
            Triple(usernameInFriendListsPatch, "Show usernames in friend lists", Constants.CATEGORY_FEED_PRIVACY),
            Triple(keepScreenAwakePatch, "Keep screen awake", Constants.CATEGORY_WIDGETS_SYSTEM),
        )
        assertEquals(10, specs.size)

        for ((patch, expectedName, expectedCategory) in specs) {
            assertEquals(expectedName, patch.name)
            assertFalse(patch.description.isNullOrBlank(), "Patch $expectedName missing description.")
            assertTrue(patch.default, "Patch $expectedName must default to enabled at patch time.")
            assertEquals(expectedCategory, patch.category, "Patch $expectedName category mismatch.")

            val compat = patch.compatibility?.singleOrNull()
            assertEquals("com.locket.Locket", compat?.packageName, "Patch $expectedName package mismatch.")
            assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true, "Missing 1.247.3 target on $expectedName.")
            assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true, "Missing 1.247.1 target on $expectedName.")

            assertTrue(spoofSignaturePatch in patch.dependencies, "Patch $expectedName must depend on spoofSignaturePatch.")
            assertTrue(locketSettingsMenuPatch in patch.dependencies, "Patch $expectedName must depend on locketSettingsMenuPatch.")
        }
    }

    @Test
    fun `option-bearing Tier 1 patches declare exact keys, defaults, and allowed value sets`() {
        // Auto-save sent moments (1 option)
        val scopeOption = checkNotNull(autoSaveSentMomentsPatch.options["autoSaveScope"])
        assertEquals("all", scopeOption.default)
        assertEquals(setOf("all", "photos", "videos"), ALLOWED_AUTO_SAVE_SENT_SCOPES)
        assertEquals(setOf("all", "photos", "videos"), scopeOption.values?.values?.toSet())
        assertEquals(1, autoSaveSentMomentsPatch.options.size)

        // Notification privacy shield (2 options)
        val modeOption = checkNotNull(notificationPrivacyShieldPatch.options["privacyMode"])
        val textOption = checkNotNull(notificationPrivacyShieldPatch.options["placeholderText"])
        assertEquals("lockscreen", modeOption.default)
        assertEquals("generic", textOption.default)
        assertEquals(setOf("lockscreen", "always"), ALLOWED_NOTIF_PRIVACY_MODES)
        assertEquals(setOf("generic", "minimal", "dots"), ALLOWED_NOTIF_PRIVACY_TEXTS)
        assertEquals(setOf("lockscreen", "always"), modeOption.values?.values?.toSet())
        assertEquals(setOf("generic", "minimal", "dots"), textOption.values?.values?.toSet())
        assertEquals(2, notificationPrivacyShieldPatch.options.size)

        // Minimalist home-screen widget (4 boolean options)
        assertEquals(true, cleanMinimalWidgetPatch.options["hideCaptions"]?.default)
        assertEquals(false, cleanMinimalWidgetPatch.options["hideSenderAvatar"]?.default)
        assertEquals(true, cleanMinimalWidgetPatch.options["hideBadges"]?.default)
        assertEquals(false, cleanMinimalWidgetPatch.options["hideFrame"]?.default)
        assertEquals(4, cleanMinimalWidgetPatch.options.size)

        // High refresh rate & fast gallery (2 options)
        val refreshOption = checkNotNull(highRefreshRatePatch.options["refreshMode"])
        assertEquals("max", refreshOption.default)
        assertEquals(setOf("max", "120", "90", "system"), ALLOWED_HIGH_REFRESH_RATE_MODES)
        assertEquals(setOf("max", "120", "90", "system"), refreshOption.values?.values?.toSet())
        assertEquals(true, highRefreshRatePatch.options["flashListGallery"]?.default)
        assertEquals(2, highRefreshRatePatch.options.size)

        // Option-less Tier 1 patches (6 patches)
        assertTrue(fixWeatherLocationOverlaysPatch.options.isEmpty())
        assertTrue(bypassRecaptchaGatesPatch.options.isEmpty())
        assertTrue(recentsPrivacyShieldPatch.options.isEmpty())
        assertTrue(monthlyRewind247Patch.options.isEmpty())
        assertTrue(usernameInFriendListsPatch.options.isEmpty())
        assertTrue(keepScreenAwakePatch.options.isEmpty())
    }

    @Test
    fun `Tier 1 feature IDs, option IDs, and Cache Manager dialog wiring stay synced with Java extension`() {
        assertEquals("fix_weather_location_overlays", PatchFeatureId.FIX_WEATHER_LOCATION_OVERLAYS)
        assertEquals("bypass_recaptcha_gates", PatchFeatureId.BYPASS_RECAPTCHA_GATES)
        assertEquals("auto_save_sent_moments", PatchFeatureId.AUTO_SAVE_SENT_MOMENTS)
        assertEquals("notification_privacy_shield", PatchFeatureId.NOTIFICATION_PRIVACY_SHIELD)
        assertEquals("recents_privacy_shield", PatchFeatureId.RECENTS_PRIVACY_SHIELD)
        assertEquals("clean_minimal_widget", PatchFeatureId.CLEAN_MINIMAL_WIDGET)
        assertEquals("high_refresh_rate", PatchFeatureId.HIGH_REFRESH_RATE)
        assertEquals("monthly_rewind_247", PatchFeatureId.MONTHLY_REWIND_247)
        assertEquals("username_in_friend_lists", PatchFeatureId.USERNAME_IN_FRIEND_LISTS)
        assertEquals("keep_screen_awake", PatchFeatureId.KEEP_SCREEN_AWAKE)

        assertEquals("auto_save_sent_scope", PatchOptionId.AUTO_SAVE_SENT_SCOPE)
        assertEquals("notif_privacy_mode", PatchOptionId.NOTIF_PRIVACY_MODE)
        assertEquals("notif_privacy_text", PatchOptionId.NOTIF_PRIVACY_TEXT)
        assertEquals("widget_hide_captions", PatchOptionId.WIDGET_HIDE_CAPTIONS)
        assertEquals("widget_hide_sender_avatar", PatchOptionId.WIDGET_HIDE_SENDER_AVATAR)
        assertEquals("widget_hide_badges", PatchOptionId.WIDGET_HIDE_BADGES)
        assertEquals("widget_hide_frame", PatchOptionId.WIDGET_HIDE_FRAME)
        assertEquals("high_refresh_rate_mode", PatchOptionId.HIGH_REFRESH_RATE_MODE)
        assertEquals("flashlist_fast_gallery", PatchOptionId.FLASHLIST_FAST_GALLERY)

        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val dialogJava = File(extRoot, "LocketPatchesDialog.java").readText()
        assertTrue(
            dialogJava.contains("Manage cache & storage") && dialogJava.contains("LocketCacheDialog.show"),
            "LocketPatchesDialog must expose Manage cache & storage opening LocketCacheDialog.show.",
        )
        assertTrue(File(extRoot, "LocketCacheManager.java").isFile, "Expected LocketCacheManager.java to exist.")
        assertTrue(File(extRoot, "LocketCacheDialog.java").isFile, "Expected LocketCacheDialog.java to exist.")
    }

    private fun locateRepoRoot(): File? {
        var dir: File? = File(System.getProperty("user.dir")).canonicalFile
        repeat(4) {
            if (dir != null) {
                if (File(dir, "extensions/extension/src/main/java").isDirectory) {
                    return dir
                }
                val nested = File(dir, "locket-patches")
                if (File(nested, "extensions/extension/src/main/java").isDirectory) {
                    return nested
                }
            }
            dir = dir?.parentFile
        }
        return null
    }
}
