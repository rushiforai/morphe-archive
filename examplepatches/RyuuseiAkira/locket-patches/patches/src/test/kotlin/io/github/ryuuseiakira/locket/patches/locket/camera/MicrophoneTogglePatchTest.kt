// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/MicrophoneTogglePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for MicrophoneTogglePatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MicrophoneTogglePatchTest {

    @Test
    fun `patch metadata, category, default, compatibility, and dependencies are configured properly`() {
        assertEquals("Microphone toggle", microphoneTogglePatch.name)
        assertTrue(microphoneTogglePatch.default)
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, microphoneTogglePatch.category)

        val compat = microphoneTogglePatch.compatibility?.single()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in microphoneTogglePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in microphoneTogglePatch.dependencies)

        assertEquals(setOf("showMicQuickToggle"), microphoneTogglePatch.options.keys)
        assertEquals(true, microphoneTogglePatch.options["showMicQuickToggle"]?.default)
    }

    @Test
    fun `Kotlin feature ID stays in parity with Java LocketPatchFeature registry`() {
        val repoRoot = checkNotNull(locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()

        assertEquals("microphone_audio", PatchFeatureId.MICROPHONE_AUDIO)
        assertEquals("mic_quick_toggle", PatchOptionId.MIC_QUICK_TOGGLE)
        assertTrue(featureJava.contains("MICROPHONE_AUDIO("))
        assertTrue(featureJava.contains("\"microphone_audio\""))
        assertTrue(featureJava.contains("\"lp_microphone_audio\""))
        assertTrue(featureJava.contains("\"Microphone toggle\""))

        assertTrue(optionJava.contains("MIC_QUICK_TOGGLE("))
        assertTrue(optionJava.contains("\"mic_quick_toggle\""))
        assertTrue(optionJava.contains("\"lp_opt_mic_quick_toggle\""))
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
