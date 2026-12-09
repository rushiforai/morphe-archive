// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/camera/MomentDraftsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & real-bundle commutation tests for MomentDraftsPatch

package io.github.ryuuseiakira.locket.patches.locket.camera

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.LOCKET_DRAFT_STORE_CLASS
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class MomentDraftsPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and null-tolerant options are configured properly`() {
        assertEquals("Moment drafts", momentDraftsPatch.name)
        assertFalse(momentDraftsPatch.description.isNullOrBlank())
        assertEquals(Constants.CATEGORY_CAMERA_MEDIA, momentDraftsPatch.category)
        assertTrue(momentDraftsPatch.default)

        val compat = momentDraftsPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in momentDraftsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in momentDraftsPatch.dependencies)

        val expectedKeys = setOf(
            "returnToCameraAfterSave",
            "autoDeleteDraftOnSend",
            "showDraftsQuickToggle",
        )
        assertEquals(expectedKeys, momentDraftsPatch.options.keys)

        for (key in expectedKeys) {
            val opt = checkNotNull(momentDraftsPatch.options[key]) as Option<Boolean?>
            assertFalse(opt.required, "Option $key must be optional (required = false).")
            assertEquals(true, opt.default, "Option $key must default to true.")
            assertTrue(opt.validator(opt, null), "Option $key validator must accept null.")
            assertTrue(opt.validator(opt, true), "Option $key validator must accept true.")
            assertTrue(opt.validator(opt, false), "Option $key validator must accept false.")

            val previous = opt.value
            try {
                opt.value = null
                assertEquals(null, opt.value, "Option $key must accept null reset.")
            } finally {
                opt.value = previous
            }
        }
    }

    @Test
    fun `shared DEX feature, option, and draft store constants match contract`() {
        assertEquals(
            "Lio/github/ryuuseiakira/locket/extension/LocketDraftStore;",
            LOCKET_DRAFT_STORE_CLASS,
        )
        assertEquals("moment_drafts", PatchFeatureId.MOMENT_DRAFTS)
        assertEquals("drafts_return_to_camera", PatchOptionId.DRAFTS_RETURN_TO_CAMERA)
        assertEquals("drafts_auto_delete_on_send", PatchOptionId.DRAFTS_AUTO_DELETE_ON_SEND)
        assertEquals("drafts_quick_toggle", PatchOptionId.DRAFTS_QUICK_TOGGLE)
    }

    @Test
    fun `MomentDrafts applies cleanly and commutes in FWD and REV orders on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()

        fun validatePatchedBundle(bytes: ByteArray, siteFunctionIndices: List<Int>, contextLabel: String): HbcDocument {
            assertValidSha1Footer(bytes)
            val doc = HbcDocument.parse(bytes)
            for (fnIdx in siteFunctionIndices.distinct()) {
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

            val homeSid = assertNotNull(
                doc.resolveStringIds(setOf("Home"))["Home"],
                "$contextLabel: expected 'Home' string in real bundle.",
            )
            doc.indexWantedFunctions(setOf(homeSid))
            val homeFns = doc.functionsNamed(homeSid)
            assertTrue(homeFns.isNotEmpty(), "$contextLabel: expected at least one Home function.")
            for (homeMeta in homeFns) {
                assertTrue(
                    homeMeta.frameSize <= 127,
                    "$contextLabel: Home fn#${homeMeta.index} frameSize=${homeMeta.frameSize} exceeded compact 127 limit.",
                )
            }
            return doc
        }

        // 1. Solo MomentDrafts verification (6 relocated sites, zero Home bloat).
        val momentDrafts = HermesMutation.MomentDrafts(
            configKey = "createDraft",
            returnToCameraValueKey = "finishDraft",
        )
        val solo = HermesPatcher.patch(rawBundle, momentDrafts)
        assertEquals(6, solo.appliedSites.size, "MomentDrafts must patch all 6 target functions.")
        validatePatchedBundle(solo.bytes, solo.appliedSites.map { it.functionIndex }, "Solo MomentDrafts")

        // 2. FWD and REV commutation alongside CoverScreenLayout, CommandChannel, ViewfinderDrawerStageSync, AlwaysOnTorch, and UnmirrorFrontCameraSelfie.
        val forwardBatch = listOf(
            momentDrafts,
            HermesMutation.CoverScreenLayout(),
            HermesMutation.CommandChannel,
            HermesMutation.ViewfinderDrawerStageSync,
            HermesMutation.AlwaysOnTorch(),
            HermesMutation.UnmirrorFrontCameraSelfie(),
        )
        val reverseBatch = forwardBatch.reversed()

        val fwd = HermesPatcher.patch(rawBundle, forwardBatch)
        val fwdDraftSites = fwd.appliedSites.filter { it.label.startsWith("MomentDrafts") }
        assertEquals(6, fwdDraftSites.size, "FWD batch must apply all 6 MomentDrafts sites.")
        validatePatchedBundle(fwd.bytes, fwd.appliedSites.map { it.functionIndex }, "FWD")

        val rev = HermesPatcher.patch(rawBundle, reverseBatch)
        val revDraftSites = rev.appliedSites.filter { it.label.startsWith("MomentDrafts") }
        assertEquals(6, revDraftSites.size, "REV batch must apply all 6 MomentDrafts sites.")
        validatePatchedBundle(rev.bytes, rev.appliedSites.map { it.functionIndex }, "REV")

        assertEquals(
            fwdDraftSites.map { it.functionIndex }.toSet(),
            revDraftSites.map { it.functionIndex }.toSet(),
            "FWD and REV orders must patch the exact same 6 MomentDrafts functions.",
        )
    }
}
