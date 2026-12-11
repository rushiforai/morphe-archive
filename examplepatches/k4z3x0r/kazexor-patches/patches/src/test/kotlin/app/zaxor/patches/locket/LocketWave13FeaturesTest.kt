// patches/src/test/kotlin/app/zaxor/patches/locket/LocketWave13FeaturesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Wave 13 patch contract, manifest & Hermes live-music tests

package app.zaxor.patches.locket

import app.zaxor.patches.locket.camera.boomerangSlideshowPatch
import app.zaxor.patches.locket.camera.musicCaptionSpooferPatch
import app.zaxor.patches.locket.camera.opticalLensFxPatch
import app.zaxor.patches.locket.camera.proColorToneStudioPatch
import app.zaxor.patches.locket.camera.stickerOverlayEditorPatch
import app.zaxor.patches.locket.camera.textStatusStudioPatch
import app.zaxor.patches.locket.camera.videoBgmVoiceFxPatch
import app.zaxor.patches.locket.misc.scheduledLocketQueuePatch
import app.zaxor.patches.locket.privacy.momentSearchAndVaultPatch
import app.zaxor.patches.locket.shared.Constants
import app.zaxor.patches.locket.widget.widgetProAndEncryptedBackupPatch
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class LocketWave13FeaturesTest {

    @Test
    fun `all 10 Wave 13 and unified Now-Playing patches default ON with valid Locket compatibility including 1_247_3`() {
        val w13 = listOf(
            proColorToneStudioPatch,
            textStatusStudioPatch,
            opticalLensFxPatch,
            stickerOverlayEditorPatch,
            boomerangSlideshowPatch,
            videoBgmVoiceFxPatch,
            musicCaptionSpooferPatch,
            scheduledLocketQueuePatch,
            momentSearchAndVaultPatch,
            widgetProAndEncryptedBackupPatch,
        )
        assertEquals(10, w13.size)
        for (p in w13) {
            assertTrue(p.default, "Wave 13 patch ${p.name} must default ON")
            val compat = p.compatibility?.singleOrNull()
            assertEquals("com.locket.Locket", compat?.packageName)
            val versions = compat?.targets?.mapNotNull { it.version }.orEmpty().toSet()
            assertEquals(setOf("1.247.3"), versions, "Expected single latest stable 1.247.3 target on ${p.name}")
        }
    }

    @Test
    fun `RemoteConfigExplorerPatch uses replaceAndShiftPreservingLabels to protect branch labels`() {
        val root = locateRepoRoot()
        val rcPatch = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket/misc/RemoteConfigExplorerPatch.kt").readText()
        assertTrue(
            rcPatch.contains("replaceAndShiftPreservingLabels("),
            "RemoteConfigExplorerPatch must preserve incoming branch labels on getAllValuesForApp return-object",
        )
        assertTrue(
            rcPatch.contains("invoke-static/range"),
            "RemoteConfigExplorerPatch must use invoke-static/range for high-register safety",
        )
    }

    @Test
    fun `Locket upload MIME hook supports builder registers above the invoke 35c limit`() {
        val root = locateRepoRoot()
        val source = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket/shared/Media3HookHelper.kt").readText()
        val hook = source.substringAfter("private fun hookVideoTransformerH264Output")
            .substringBefore("private fun hookMedia3DefaultEncoderFactory")
        assertTrue(hook.contains("invoke-static/range"), "The MIME hook must accept high builder register indexes")
        assertTrue(hook.contains("forceH264OutputMimeType"), "The builder must be configured before build()")
        assertTrue(source.contains("MEDIA3_TRANSFORMER_PACKAGE_PREFIX"), "Builder discovery must tolerate R8-renamed classes")
        assertTrue(source.contains("VIDEO_MIME_VALIDATION_MESSAGE"), "R8-renamed setters must be distinguished by video MIME validation")
        assertTrue(!source.contains("MEDIA3_TRANSFORMER_BUILDER_TYPE"), "The hook must not require the unminified Builder descriptor")
    }

    @Test
    fun `Wave5 CommandChannel and Wave11 SpoofMusicCaption wire live music sync`() {
        val root = locateRepoRoot()
        val w5 = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave5Stage1Rewriter.kt").readText()
        val w11 = File(root, "patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave11HermesRewriter.kt").readText()
        assertTrue(w5.contains("cmdCheckSongTitle"), "CommandChannel must dispatch live song_title updates")
        assertTrue(w11.contains("emitLoadFunctionsModule"), "SpoofMusicCaption must bridge live RNFBFunctionsModule music resolution")
    }

    private fun locateRepoRoot(): File {
        var dir = File(System.getProperty("user.dir")).canonicalFile
        repeat(6) {
            if (File(dir, "patches/src/main/kotlin/app/zaxor/patches/locket").isDirectory) {
                return dir
            }
            dir = dir.parentFile ?: return dir
        }
        error("Unable to locate repo root from ${System.getProperty("user.dir")}")
    }
}
