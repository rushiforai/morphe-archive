// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CoverScreenLayoutPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit & multi-bundle HBC commutation tests for CoverScreenLayoutPatch

package io.github.ryuuseiakira.locket.patches.locket.ui

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import org.junit.jupiter.api.Assumptions
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class CoverScreenLayoutPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, category, dependencies, and string option validators are configured properly`() {
        assertEquals("Cover screen & Z Flip layout", coverScreenLayoutPatch.name)
        assertFalse(coverScreenLayoutPatch.description.isNullOrBlank())
        assertEquals(Constants.CATEGORY_APPEARANCE, coverScreenLayoutPatch.category)
        assertTrue(coverScreenLayoutPatch.default)

        val compat = coverScreenLayoutPatch.compatibility?.singleOrNull()
        assertEquals("com.locket.Locket", compat?.packageName)
        assertTrue(compat?.targets?.any { it.version == "1.247.3" } == true)
        assertTrue(compat?.targets?.any { it.version == "1.247.1" } == true)

        assertTrue(spoofSignaturePatch in coverScreenLayoutPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in coverScreenLayoutPatch.dependencies)

        val expectedSpecs = mapOf(
            "coverScreenMode" to ("auto" to setOf("auto", "always", "off")),
            "coverScreenLayout" to ("split" to setOf("split", "vertical")),
            "coverScreenNavBar" to ("hidden" to setOf("hidden", "compact", "stock")),
        )
        assertEquals(expectedSpecs.keys + "coverScreenSwipeDownHeader", coverScreenLayoutPatch.options.keys)

        val swipeOpt = checkNotNull(coverScreenLayoutPatch.options["coverScreenSwipeDownHeader"]) as Option<Boolean?>
        assertFalse(swipeOpt.required, "Option coverScreenSwipeDownHeader must be optional.")
        assertEquals(true, swipeOpt.default, "Option coverScreenSwipeDownHeader must default to true.")
        assertTrue(swipeOpt.validator(swipeOpt, null))
        assertTrue(swipeOpt.validator(swipeOpt, true))
        assertTrue(swipeOpt.validator(swipeOpt, false))
        val prevSwipe = swipeOpt.value
        try {
            swipeOpt.value = null
            assertEquals(null, swipeOpt.value)
        } finally {
            swipeOpt.value = prevSwipe
        }

        for ((key, spec) in expectedSpecs) {
            val (expectedDefault, validValues) = spec
            val opt = checkNotNull(coverScreenLayoutPatch.options[key]) as Option<String?>
            assertFalse(opt.required, "Option $key must be optional (required = false).")
            assertEquals(expectedDefault, opt.default, "Option $key default mismatch.")
            assertEquals(validValues, opt.values?.values?.toSet(), "Option $key preset values mismatch.")

            assertTrue(opt.validator(opt, null), "Option $key validator must accept null.")
            for (valid in validValues) {
                assertTrue(opt.validator(opt, valid), "Option $key validator must accept '$valid'.")
            }
            for (invalid in listOf("", "invalid", "auto_hide", "AUTO", "SPLIT")) {
                assertFalse(opt.validator(opt, invalid), "Option $key validator must reject '$invalid'.")
            }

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
    fun `shared DEX feature and option constants match locked contract`() {
        assertEquals("cover_screen_layout", PatchFeatureId.COVER_SCREEN_LAYOUT)
        assertEquals("cover_screen_mode", PatchOptionId.COVER_SCREEN_MODE)
        assertEquals("cover_screen_layout", PatchOptionId.COVER_SCREEN_LAYOUT)
        assertEquals("cover_screen_nav_bar", PatchOptionId.COVER_SCREEN_NAV_BAR)
        assertEquals("cover_screen_swipe_down_header", PatchOptionId.COVER_SCREEN_SWIPE_DOWN_HEADER)
    }

    @Test
    fun `CoverScreenLayout applies across real bundles with Home untouched and commutes in FWD and REV orders`() {
        val bundles = discoverLocalBundles()
        Assumptions.assumeTrue(bundles.isNotEmpty(), "No local Locket HBC bundles found; skipping real-bundle test.")

        val coverMutation = HermesMutation.CoverScreenLayout(
            configKey = "screenLayout",
            modeValueKey = "displayMode",
            layoutValueKey = "containerLayout",
            navBarValueKey = "barStyle",
        )

        for (bundleFile in bundles) {
            val rawBundle = bundleFile.readBytes()
            val bundleLabel = bundleFile.name

            val origDoc = HbcDocument.parse(rawBundle)
            val origHomeSid = assertNotNull(
                origDoc.resolveStringIds(setOf("Home"))["Home"],
                "$bundleLabel: expected 'Home' string in real bundle.",
            )
            origDoc.indexWantedFunctions(setOf(origHomeSid))
            val origHomeFns = origDoc.functionsNamed(origHomeSid)
            assertTrue(origHomeFns.isNotEmpty(), "$bundleLabel: expected at least one Home function.")
            val origHomeSnapshots = origHomeFns.associate { meta ->
                meta.index to Pair(meta.frameSize, origDoc.copySlice(meta.codeOffset, meta.codeSize))
            }
            val mainHomeMeta = assertNotNull(
                origHomeFns.maxByOrNull { it.frameSize },
                "$bundleLabel: expected main Home function.",
            )
            assertEquals(
                125,
                mainHomeMeta.frameSize,
                "$bundleLabel: expected stock main Home fn#${mainHomeMeta.index} frameSize == 125.",
            )

            fun validatePatchedBundle(
                bytes: ByteArray,
                siteFunctionIndices: List<Int>,
                contextLabel: String,
            ): HbcDocument {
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
                return doc
            }

            // 1. Solo CoverScreenLayout verification: 44 sites valid and Home 100% untouched (0 bytes changed, frameSize == 125).
            val solo = HermesPatcher.patch(rawBundle, coverMutation)
            assertEquals(44, solo.appliedSites.size, "$bundleLabel: CoverScreenLayout must patch all 44 target sites.")
            val soloDoc = validatePatchedBundle(
                solo.bytes,
                solo.appliedSites.map { it.functionIndex },
                "$bundleLabel Solo CoverScreenLayout",
            )
            val soloSiteIndices = solo.appliedSites.map { it.functionIndex }.toSet()
            for ((homeFnIdx, origSnapshot) in origHomeSnapshots) {
                assertFalse(
                    homeFnIdx in soloSiteIndices,
                    "$bundleLabel: CoverScreenLayout must not target Home fn#$homeFnIdx.",
                )
                val patchedMeta = soloDoc.readFunctionMeta(homeFnIdx)
                val patchedCode = soloDoc.copySlice(patchedMeta.codeOffset, patchedMeta.codeSize)
                assertEquals(
                    origSnapshot.first,
                    patchedMeta.frameSize,
                    "$bundleLabel: Home fn#$homeFnIdx frameSize changed after solo CoverScreenLayout.",
                )
                assertContentEquals(
                    origSnapshot.second,
                    patchedCode,
                    "$bundleLabel: Home fn#$homeFnIdx bytecode must be 100% untouched (0 bytes changed).",
                )
            }
            assertEquals(
                125,
                soloDoc.readFunctionMeta(mainHomeMeta.index).frameSize,
                "$bundleLabel: main Home fn#${mainHomeMeta.index} frameSize must remain 125.",
            )

            // 2. FWD and REV composition alongside MomentDrafts, ViewfinderDrawerStageSync, CommandChannel,
            //    AlwaysOnTorch, and EnableCameraRollVideoUpload.
            val forwardBatch = listOf(
                coverMutation,
                HermesMutation.MomentDrafts(
                    configKey = "createDraft",
                    returnToCameraValueKey = "finishDraft",
                ),
                HermesMutation.ViewfinderDrawerStageSync,
                HermesMutation.CommandChannel,
                HermesMutation.AlwaysOnTorch(),
                HermesMutation.EnableCameraRollVideoUpload(),
            )
            val reverseBatch = forwardBatch.reversed()

            val fwd = HermesPatcher.patch(rawBundle, forwardBatch)
            val fwdCoverSites = fwd.appliedSites.filter { it.label.startsWith("CoverScreenLayout") }
            assertEquals(44, fwdCoverSites.size, "$bundleLabel FWD: must apply all 44 CoverScreenLayout sites.")
            val fwdDoc = validatePatchedBundle(
                fwd.bytes,
                fwd.appliedSites.map { it.functionIndex },
                "$bundleLabel FWD",
            )
            assertTrue(
                fwdDoc.readFunctionMeta(mainHomeMeta.index).frameSize <= 127,
                "$bundleLabel FWD: main Home frameSize exceeded 127.",
            )

            val rev = HermesPatcher.patch(rawBundle, reverseBatch)
            val revCoverSites = rev.appliedSites.filter { it.label.startsWith("CoverScreenLayout") }
            assertEquals(44, revCoverSites.size, "$bundleLabel REV: must apply all 44 CoverScreenLayout sites.")
            val revDoc = validatePatchedBundle(
                rev.bytes,
                rev.appliedSites.map { it.functionIndex },
                "$bundleLabel REV",
            )
            assertTrue(
                revDoc.readFunctionMeta(mainHomeMeta.index).frameSize <= 127,
                "$bundleLabel REV: main Home frameSize exceeded 127.",
            )

            assertEquals(
                fwdCoverSites.map { it.functionIndex }.toSet(),
                revCoverSites.map { it.functionIndex }.toSet(),
                "$bundleLabel: FWD and REV orders must patch the exact same 44 CoverScreenLayout functions.",
            )
        }
    }

    private fun discoverLocalBundles(): List<File> {
        val candidates = ArrayList<File>()
        System.getenv("LOCKET_BUNDLE_PATH")?.takeIf { it.isNotBlank() }?.let { candidates.add(File(it)) }

        val roots = buildList {
            var dir: File? = File(System.getProperty("user.dir")).canonicalFile
            repeat(4) {
                if (dir != null) {
                    add(dir!!)
                    dir = dir?.parentFile
                }
            }
        }
        val relativeNames = listOf(
            "orig_bundle_12471.hbc",
            "orig_bundle_clean.hbc",
            "sandbox/tmp/bundle_12472.hbc",
            "sandbox/tmp/orig_bundle_12471.hbc",
            "sandbox/tmp/orig_bundle_clean.hbc",
        )
        for (root in roots) {
            for (rel in relativeNames) {
                candidates.add(File(root, rel))
            }
        }

        val seen = LinkedHashSet<String>()
        return candidates.filter { file ->
            file.isFile && seen.add(file.canonicalPath)
        }
    }
}
