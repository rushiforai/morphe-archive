// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/AlwaysOnTorchPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for AlwaysOnTorchPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AlwaysOnTorchPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and options are configured properly`() {
        assertEquals("Always-on flash (hold icon)", alwaysOnTorchPatch.name)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, alwaysOnTorchPatch.category)
        assertTrue(alwaysOnTorchPatch.default)
        assertEquals("com.locket.Locket", alwaysOnTorchPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in alwaysOnTorchPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in alwaysOnTorchPatch.dependencies)

        assertEquals(setOf("holdDelayMs", "autoOffAfterCapture", "frontBrightnessBoost"), alwaysOnTorchPatch.options.keys)

        val holdDelayOption = alwaysOnTorchPatch.options["holdDelayMs"] as Option<Int>
        assertEquals(350, holdDelayOption.default)
        assertEquals(
            setOf(250, 350, 500, 750),
            holdDelayOption.values?.values?.toSet(),
        )
        assertTrue(holdDelayOption.validator(holdDelayOption, 200))
        assertTrue(holdDelayOption.validator(holdDelayOption, 350))
        assertTrue(holdDelayOption.validator(holdDelayOption, 1000))
        assertFalse(holdDelayOption.validator(holdDelayOption, 199))
        assertFalse(holdDelayOption.validator(holdDelayOption, 1001))

        val autoOffOption = alwaysOnTorchPatch.options["autoOffAfterCapture"] as Option<Boolean>
        assertEquals(false, autoOffOption.default)

        val frontBoostOption = alwaysOnTorchPatch.options["frontBrightnessBoost"] as Option<Boolean>
        assertEquals(true, frontBoostOption.default)
    }

    @Test
    fun `Kotlin shared IDs stay in parity with Java LocketPatchFeature and LocketPatchOption registry`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("always_on_torch", PatchFeatureId.ALWAYS_ON_TORCH)
        assertEquals("torch_hold_delay_ms", PatchOptionId.TORCH_HOLD_DELAY_MS)
        assertEquals("torch_auto_off_after_capture", PatchOptionId.TORCH_AUTO_OFF_AFTER_CAPTURE)
        assertEquals("torch_front_brightness_boost", PatchOptionId.TORCH_FRONT_BRIGHTNESS_BOOST)

        assertTrue(featureJava.contains("ALWAYS_ON_TORCH("))
        assertTrue(featureJava.contains("\"always_on_torch\""))
        assertTrue(featureJava.contains("\"lp_always_on_torch\""))
        assertTrue(featureJava.contains("\"torchMode\""))
        assertTrue(featureJava.contains("\"Always-on flash (hold icon)\""))

        assertTrue(optionJava.contains("TORCH_HOLD_DELAY_MS("))
        assertTrue(optionJava.contains("\"torch_hold_delay_ms\""))
        assertTrue(optionJava.contains("\"lp_opt_torch_hold_delay_ms\""))
        assertTrue(optionJava.contains("\"delayLongPress\""))

        assertTrue(optionJava.contains("TORCH_AUTO_OFF_AFTER_CAPTURE("))
        assertTrue(optionJava.contains("\"torch_auto_off_after_capture\""))
        assertTrue(optionJava.contains("\"lp_opt_torch_auto_off\""))
        assertTrue(optionJava.contains("\"enableTorch\""))

        assertTrue(optionJava.contains("TORCH_FRONT_BRIGHTNESS_BOOST("))
        assertTrue(optionJava.contains("\"torch_front_brightness_boost\""))
        assertTrue(optionJava.contains("\"lp_opt_torch_front_brightness_boost\""))
        assertTrue(optionJava.contains("\"useBrightness\""))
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
