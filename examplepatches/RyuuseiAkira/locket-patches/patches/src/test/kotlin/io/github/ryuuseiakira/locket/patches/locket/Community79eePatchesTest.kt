// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/Community79eePatchesTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Verification tests for 5 patches adapted from toidicakhia/morphe-app-patches@79ee42de

package io.github.ryuuseiakira.locket.patches.locket

import app.morphe.patcher.patch.Option
import io.github.ryuuseiakira.locket.patches.locket.camera.keepHolidayCaptionsPatch
import io.github.ryuuseiakira.locket.patches.locket.camera.musicCaptionPatch
import io.github.ryuuseiakira.locket.patches.locket.gold.goldColorPatch
import io.github.ryuuseiakira.locket.patches.locket.privacy.antiUnsendPatch
import io.github.ryuuseiakira.locket.patches.locket.ui.customFontPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class Community79eePatchesTest {

    @Test
    fun `all 5 community-derived patches declare expected metadata, defaults, and null-tolerant optional validators`() {
        assertEquals("Anti-unsend & keep deleted Lockets", antiUnsendPatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, antiUnsendPatch.category)
        assertTrue(antiUnsendPatch.default)
        assertEquals(true, antiUnsendPatch.options["keepDeletedLockets"]?.default)
        assertEquals(true, antiUnsendPatch.options["showDeletedLocketBadge"]?.default)

        assertEquals("Keep holiday captions", keepHolidayCaptionsPatch.name)
        assertEquals(Constants.CATEGORY_CAPTIONS, keepHolidayCaptionsPatch.category)
        assertTrue(keepHolidayCaptionsPatch.default)

        assertEquals("Music caption", musicCaptionPatch.name)
        assertEquals(Constants.CATEGORY_CAPTIONS, musicCaptionPatch.category)
        assertTrue(musicCaptionPatch.default)

        assertEquals("Gold colour", goldColorPatch.name)
        assertEquals(Constants.CATEGORY_APPEARANCE, goldColorPatch.category)
        assertFalse(goldColorPatch.default)

        assertEquals("Custom font", customFontPatch.name)
        assertEquals(Constants.CATEGORY_APPEARANCE, customFontPatch.category)
        assertTrue(customFontPatch.default)

        for (patch in listOf(goldColorPatch, customFontPatch)) {
            for ((key, rawOpt) in patch.options) {
                @Suppress("UNCHECKED_CAST")
                val opt = rawOpt as Option<Any?>
                val prev = opt.value
                try {
                    opt.value = null
                    assertEquals(null, opt.value, "${patch.name}.$key must accept null.")
                } finally {
                    opt.value = prev
                }
            }
        }
    }

    @Test
    fun `CustomFontPatch uses structural non-obfuscated fingerprint and icon-safe LocketFonts override`() {
        val repoRoot = checkNotNull(locateRepoRoot())
        val customFontKt = File(
            repoRoot,
            "patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CustomFontPatch.kt",
        ).readText()
        assertFalse(customFontKt.contains("LS8/a"), "CustomFontPatch must not hardcode obfuscated R8 class LS8/a.")
        assertTrue(
            customFontKt.contains("createFromAsset") && customFontKt.contains("fonts/"),
            "CustomFontPatch must anchor structurally on fonts/ + Typeface.createFromAsset.",
        )
        assertTrue(
            customFontKt.contains("override(Ljava/lang/String;I)Landroid/graphics/Typeface;"),
            "CustomFontPatch must forward both familyName and style to LocketFonts.override so icon fonts stay protected.",
        )
    }

    @Test
    fun `KeepDeletedLockets, KeepHolidayCaptions, MusicCaption, and GoldColor validate solo and compose bidirectionally on real bundle`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()

        // 1. KeepDeletedLockets patches deleteMoment self-delete passthrough, both History reducer mutators
        //    (setDeletedMoments & addDeletedMoments), and HistoryCell top-left Deleted badge pill.
        val kdl = HermesPatcher.patch(rawBundle, HermesMutation.KeepDeletedLockets())
        assertValidSha1Footer(kdl.bytes)
        assertEquals(4, kdl.appliedSites.size, "KeepDeletedLockets must patch 4 sites (selfDelete + 2 mutators + HistoryCellBadge).")
        validatePatchedFunctions(kdl.bytes, kdl.appliedSites.map { it.functionIndex })

        // 2. MusicCaption wraps androidMusicCaptionSendEnabled cleanly.
        val music = HermesPatcher.patch(
            rawBundle,
            HermesMutation.GuardWithRNFBConfig(
                functionName = "androidMusicCaptionSendEnabled",
                configKey = "android_music_caption_send_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_TRUE,
                requiredStrings = listOf("android_music_caption_send_enabled"),
            ),
        )
        assertValidSha1Footer(music.bytes)
        assertEquals(1, music.appliedSites.size)
        validatePatchedFunctions(music.bytes, music.appliedSites.map { it.functionIndex })

        // 3. KeepHolidayCaptions composes bidirectionally with UnlockAllCaptionOverlays on isItemEnabled!
        val fwd = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.UnlockAllCaptionOverlays(),
                HermesMutation.KeepHolidayCaptions(),
            ),
        )
        val rev = HermesPatcher.patch(
            rawBundle,
            listOf(
                HermesMutation.KeepHolidayCaptions(),
                HermesMutation.UnlockAllCaptionOverlays(),
            ),
        )
        assertValidSha1Footer(fwd.bytes)
        assertValidSha1Footer(rev.bytes)
        assertEquals(2, fwd.appliedSites.size)
        assertEquals(2, rev.appliedSites.size)
        validatePatchedFunctions(fwd.bytes, fwd.appliedSites.map { it.functionIndex })
        validatePatchedFunctions(rev.bytes, rev.appliedSites.map { it.functionIndex })

        // 4. ReplaceGoldAccentColor patches object-value buffer cleanly for non-stock hex and no-ops on stock #FFD871.
        val noopGold = HermesPatcher.patch(rawBundle, HermesMutation.ReplaceGoldAccentColor("#FFD871"))
        assertEquals(0, noopGold.appliedSites.size, "Stock #FFD871 should be a no-op.")

        val pinkGold = HermesPatcher.patch(rawBundle, HermesMutation.ReplaceGoldAccentColor("#FF2D65"))
        assertValidSha1Footer(pinkGold.bytes)
        assertEquals(1, pinkGold.appliedSites.size)
        val doc = HbcDocument.parse(pinkGold.bytes)
        val pinkId = doc.resolveStringIds(setOf("#FF2D65")).getValue("#FF2D65")
        val off = pinkGold.appliedSites.single().patchOffset
        assertEquals(pinkId, doc.u16Le(off), "Gold identity colour ID must be updated to #FF2D65.")
        assertEquals(pinkId, doc.u16Le(off + 6), "Gold accent colour ID must be updated to #FF2D65.")

        assertFailsWith<IllegalArgumentException> {
            HermesPatcher.patch(rawBundle, HermesMutation.ReplaceGoldAccentColor("#123456"))
        }
    }

    private fun validatePatchedFunctions(bundleBytes: ByteArray, fnIndices: List<Int>) {
        val doc = HbcDocument.parse(bundleBytes)
        for (fnIdx in fnIndices.distinct().filter { it >= 0 }) {
            val meta = doc.readFunctionMeta(fnIdx)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(
                doc = doc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = exc,
            )
        }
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
