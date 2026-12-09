// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/ui/CopyTextPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Long-press copy captions patch metadata & real-bundle HBC verification

package io.github.ryuuseiakira.locket.patches.locket.ui

import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import org.junit.jupiter.api.Assumptions
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CopyTextPatchTest {

    @Test
    fun `patch declares metadata and defaults enabled`() {
        assertEquals("Long-press copy captions", copyTextPatch.name)
        assertEquals(Constants.CATEGORY_CAPTIONS, copyTextPatch.category)
        assertTrue(copyTextPatch.default)
    }

    @Test
    fun `CopyText rewrites all 4 sites safely and commutes in FWD and REV orders alongside caption mutations`() {
        val bundles = discoverLocalBundles()
        Assumptions.assumeTrue(bundles.isNotEmpty(), "No local Locket HBC bundles found; skipping real-bundle test.")

        val copyMutation = HermesMutation.CopyText()
        val expectedSuffixes = setOf(
            ":OverlayItem",
            ":Caption",
            ":DynamicAnimatedText",
            ":getBodyText",
        )

        for (bundleFile in bundles) {
            val rawBundle = bundleFile.readBytes()
            val bundleLabel = bundleFile.name
            val origDoc = HbcDocument.parse(rawBundle)

            fun validateAllSites(
                bytes: ByteArray,
                siteFunctionIndices: List<Int>,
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

            // 1. SOLO CopyText: 4 sites valid; OverlayItem & DynamicAnimatedText preserve exact stock frameSize.
            val solo = HermesPatcher.patch(rawBundle, copyMutation)
            val soloCopySites = solo.appliedSites.filter { it.label.startsWith("CopyText") }
            assertEquals(4, soloCopySites.size, "$bundleLabel SOLO: expected 4 CopyText sites.")
            for (suffix in expectedSuffixes) {
                assertTrue(
                    soloCopySites.any { it.label.endsWith(suffix) },
                    "$bundleLabel SOLO: missing CopyText site ending with $suffix.",
                )
            }
            val soloDoc = validateAllSites(solo.bytes, solo.appliedSites.map { it.functionIndex })

            val overlayItemFn = soloCopySites.single { it.label.endsWith(":OverlayItem") }.functionIndex
            val dynTextFn = soloCopySites.single { it.label.endsWith(":DynamicAnimatedText") }.functionIndex
            val origOverlayFrameSize = origDoc.readFunctionMeta(overlayItemFn).frameSize
            val origDynTextFrameSize = origDoc.readFunctionMeta(dynTextFn).frameSize
            assertEquals(
                origOverlayFrameSize,
                soloDoc.readFunctionMeta(overlayItemFn).frameSize,
                "$bundleLabel SOLO: OverlayItem fn#$overlayItemFn must preserve stock frameSize for Construct safety.",
            )
            assertEquals(
                origDynTextFrameSize,
                soloDoc.readFunctionMeta(dynTextFn).frameSize,
                "$bundleLabel SOLO: DynamicAnimatedText fn#$dynTextFn must preserve stock frameSize for CallBuiltin safety.",
            )

            // 2. FWD and REV composition alongside UnlockUnlimitedCaptions, UnlockAllCaptionOverlays, and InjectCaptionsPickerShortcuts.
            val forwardBatch = listOf(
                copyMutation,
                HermesMutation.UnlockUnlimitedCaptions(),
                HermesMutation.UnlockAllCaptionOverlays(),
                HermesMutation.InjectCaptionsPickerShortcuts,
            )
            val reverseBatch = forwardBatch.reversed()

            val fwd = HermesPatcher.patch(rawBundle, forwardBatch)
            val fwdCopySites = fwd.appliedSites.filter { it.label.startsWith("CopyText") }
            assertEquals(4, fwdCopySites.size, "$bundleLabel FWD: expected 4 CopyText sites.")
            for (suffix in expectedSuffixes) {
                assertTrue(
                    fwdCopySites.any { it.label.endsWith(suffix) },
                    "$bundleLabel FWD: missing CopyText site ending with $suffix.",
                )
            }
            val fwdDoc = validateAllSites(fwd.bytes, fwd.appliedSites.map { it.functionIndex })
            assertEquals(
                origOverlayFrameSize,
                fwdDoc.readFunctionMeta(overlayItemFn).frameSize,
                "$bundleLabel FWD: OverlayItem fn#$overlayItemFn frameSize must remain unchanged.",
            )
            assertEquals(
                origDynTextFrameSize,
                fwdDoc.readFunctionMeta(dynTextFn).frameSize,
                "$bundleLabel FWD: DynamicAnimatedText fn#$dynTextFn frameSize must remain unchanged.",
            )

            val rev = HermesPatcher.patch(rawBundle, reverseBatch)
            val revCopySites = rev.appliedSites.filter { it.label.startsWith("CopyText") }
            assertEquals(4, revCopySites.size, "$bundleLabel REV: expected 4 CopyText sites.")
            for (suffix in expectedSuffixes) {
                assertTrue(
                    revCopySites.any { it.label.endsWith(suffix) },
                    "$bundleLabel REV: missing CopyText site ending with $suffix.",
                )
            }
            val revDoc = validateAllSites(rev.bytes, rev.appliedSites.map { it.functionIndex })
            assertEquals(
                origOverlayFrameSize,
                revDoc.readFunctionMeta(overlayItemFn).frameSize,
                "$bundleLabel REV: OverlayItem fn#$overlayItemFn frameSize must remain unchanged.",
            )
            assertEquals(
                origDynTextFrameSize,
                revDoc.readFunctionMeta(dynTextFn).frameSize,
                "$bundleLabel REV: DynamicAnimatedText fn#$dynTextFn frameSize must remain unchanged.",
            )

            assertEquals(
                fwdCopySites.map { it.functionIndex }.toSet(),
                revCopySites.map { it.functionIndex }.toSet(),
                "$bundleLabel: FWD and REV orders must patch the exact same 4 CopyText functions.",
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
