// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/FixHistoryReactionsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit, synthetic & real-bundle tests for FixHistoryReactionsPatch + KeepReactionAnimations

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class FixHistoryReactionsPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, compatibility, category, options, and dependencies are configured properly`() {
        assertEquals("Fix reactions in History", fixHistoryReactionsPatch.name)
        assertTrue(fixHistoryReactionsPatch.default)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, fixHistoryReactionsPatch.category)
        assertEquals(1, fixHistoryReactionsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", fixHistoryReactionsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in fixHistoryReactionsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in fixHistoryReactionsPatch.dependencies)

        assertEquals(setOf("keepReactionAnimations"), fixHistoryReactionsPatch.options.keys)
        val keepAnimOpt = checkNotNull(fixHistoryReactionsPatch.options["keepReactionAnimations"]) as Option<Boolean?>
        assertFalse(keepAnimOpt.required)
        assertEquals(true, keepAnimOpt.default)
        assertTrue(keepAnimOpt.validator(keepAnimOpt, null))
        assertTrue(keepAnimOpt.validator(keepAnimOpt, true))
        assertTrue(keepAnimOpt.validator(keepAnimOpt, false))
    }

    @Test
    fun `KeepReactionAnimations injects reduceMotion never with 0-growth reuse and fallback growth while leaving componentDidUpdate untouched`() {
        val strings = listOf(
            "", "componentDidUpdate",
            "Easing", "in", "quad", "easing", "withDelay", "intensity", "onFinished",
            "reduceMotion", "never",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        // Helper building an AnimatedEmojiV2 reaction timing body matching Easing.in(Easing.quad) -> PutNewOwnById("easing").
        // When reusePath=true, the next instruction unconditionally overwrites rRes (OP_NEW_OBJECT r4) -> 0-growth reuse!
        // When reusePath=false, the next instruction reads rRes (OP_RET r4) -> triggers safe frameSize growth fallback!
        fun buildReactionBody(reusePath: Boolean): ByteArray {
            val prefix = byteArrayOf(
                HbcOpcodes.OP_LOAD_PARAM, 0, 1,
                HbcOpcodes.OP_NEW_OBJECT, 1,                                         // r1 = cfgObj
                HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 1, sid("Easing").toByte(),      // r2 = mod.Easing
                HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 2, sid("in").toByte(),          // r3 = r2.in
                HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 0, 3, sid("Easing").toByte(),      // r5 = mod.Easing
                HbcOpcodes.OP_GET_BY_ID_SHORT, 6, 5, 4, sid("quad").toByte(),        // r6 = r5.quad
                HbcOpcodes.OP_CALL2, 4, 3, 2, 6,                                     // r4 = r3.call(r2, r6)
                HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 1, 4, sid("easing").toByte(), // cfgObj.easing = r4
            )
            val tail = if (reusePath) {
                byteArrayOf(
                    HbcOpcodes.OP_NEW_OBJECT, 4,                                     // unconditionally overwrites r4!
                    HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 5, sid("withDelay").toByte(),
                    HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 0, 6, sid("intensity").toByte(),
                    HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 0, 7, sid("onFinished").toByte(),
                    HbcOpcodes.OP_RET, 1,
                )
            } else {
                byteArrayOf(
                    HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 5, sid("withDelay").toByte(),
                    HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 0, 6, sid("intensity").toByte(),
                    HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 0, 7, sid("onFinished").toByte(),
                    HbcOpcodes.OP_RET, 4,                                            // reads r4 -> cannot reuse r4!
                )
            }
            return prefix + tail
        }

        // 1. 0-growth reuse path + decoy componentDidUpdate function with identical strings (must stay untouched).
        val reuseCode = buildReactionBody(reusePath = true)
        val decoyCode = buildReactionBody(reusePath = true)
        val reuseBundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("never"),
            functions = listOf(
                SyntheticFunction(nameId = sid(""), code = reuseCode, paramCount = 2, frameSize = 16, readCacheCount = 7),
                SyntheticFunction(nameId = sid("componentDidUpdate"), code = decoyCode, paramCount = 2, frameSize = 16, readCacheCount = 7),
            ),
        )
        val origReuseDoc = HbcDocument.parse(reuseBundle)
        val origDecoyMeta = origReuseDoc.readFunctionMeta(1)
        val origDecoyBytes = origReuseDoc.copySlice(origDecoyMeta.codeOffset, origDecoyMeta.codeSize)

        val reuseResult = HermesPatcher.patch(reuseBundle, HermesMutation.KeepReactionAnimations)
        assertValidSha1Footer(reuseResult.bytes)
        assertEquals(1, reuseResult.appliedSites.size)
        assertEquals(0, reuseResult.appliedSites.single().functionIndex, "Must target anonymous reaction fn#0, not componentDidUpdate.")

        val reuseDoc = HbcDocument.parse(reuseResult.bytes)
        val patchedReuseMeta = reuseDoc.readFunctionMeta(0)
        assertEquals(16, patchedReuseMeta.frameSize, "0-growth reuse path must preserve exact frameSize=16.")
        val patchedReuseCode = reuseDoc.copySlice(patchedReuseMeta.codeOffset, patchedReuseMeta.codeSize)
        HbcValidator.validateFunction(reuseDoc, patchedReuseCode, patchedReuseMeta.frameSize, patchedReuseMeta.highestReadCacheIndex)
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedReuseCode, listOf(sid("never"), sid("reduceMotion"))),
            "Patched reaction timing fn must contain LoadConstString('never') and PutNewOwnById('reduceMotion').",
        )
        val afterDecoyMeta = reuseDoc.readFunctionMeta(1)
        assertEquals(origDecoyMeta.codeOffset, afterDecoyMeta.codeOffset, "componentDidUpdate must stay at original codeOffset.")
        assertContentEquals(origDecoyBytes, reuseDoc.copySlice(afterDecoyMeta.codeOffset, afterDecoyMeta.codeSize))

        // 2. Fallback frameSize-growth path when rRes is live after PutNewOwnById("easing").
        val growBundle = buildBundle(
            strings = strings,
            nonIdentifierStrings = setOf("never"),
            functions = listOf(
                SyntheticFunction(nameId = sid(""), code = buildReactionBody(reusePath = false), paramCount = 2, frameSize = 16, readCacheCount = 7),
            ),
        )
        val growResult = HermesPatcher.patch(growBundle, HermesMutation.KeepReactionAnimations)
        assertValidSha1Footer(growResult.bytes)
        assertEquals(1, growResult.appliedSites.size)
        val growDoc = HbcDocument.parse(growResult.bytes)
        val growMeta = growDoc.readFunctionMeta(0)
        assertTrue(growMeta.frameSize > 16, "Fallback path must expand frameSize when rRes is live (got ${growMeta.frameSize}).")
        val growCode = growDoc.copySlice(growMeta.codeOffset, growMeta.codeSize)
        HbcValidator.validateFunction(growDoc, growCode, growMeta.frameSize, growMeta.highestReadCacheIndex)
        assertTrue(HbcDecoder.containsAllStringRefs(growCode, listOf(sid("never"), sid("reduceMotion"))))
    }

    @Test
    fun `FixHistoryReactionPayload and KeepReactionAnimations validate cleanly in SOLO, FWD, and REV on real bundle`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val stockDoc = HbcDocument.parse(rawBundle)

        val solo = HermesPatcher.patch(rawBundle, HermesMutation.KeepReactionAnimations)
        assertValidSha1Footer(solo.bytes)
        assertEquals(1, solo.appliedSites.size)
        val animFnIdx = solo.appliedSites.single().functionIndex
        val stockAnimMeta = stockDoc.readFunctionMeta(animFnIdx)

        val soloDoc = HbcDocument.parse(solo.bytes)
        val patchedAnimMeta = soloDoc.readFunctionMeta(animFnIdx)
        assertEquals(
            stockAnimMeta.frameSize,
            patchedAnimMeta.frameSize,
            "KeepReactionAnimations should preserve exact stock frameSize via 0-growth rRes reuse on real bundle.",
        )
        val patchedAnimCode = soloDoc.copySlice(patchedAnimMeta.codeOffset, patchedAnimMeta.codeSize)
        val animExc = HbcRelocator.readExceptionHandlers(soloDoc, patchedAnimMeta)
        HbcValidator.validateFunction(soloDoc, patchedAnimCode, patchedAnimMeta.frameSize, patchedAnimMeta.highestReadCacheIndex, animExc)
        val ids = soloDoc.resolveStringIds(setOf("never", "reduceMotion"))
        assertTrue(HbcDecoder.containsAllStringRefs(patchedAnimCode, listOf(ids.getValue("never"), ids.getValue("reduceMotion"))))

        val batch = listOf(
            HermesMutation.FixHistoryReactionPayload(),
            HermesMutation.KeepReactionAnimations,
        )
        for (ordered in listOf(batch, batch.reversed())) {
            val res = HermesPatcher.patch(rawBundle, ordered)
            assertValidSha1Footer(res.bytes)
            assertEquals(2, res.appliedSites.size)
            val doc = HbcDocument.parse(res.bytes)
            for (fnIdx in res.appliedSites.map { it.functionIndex }.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
            }
        }
    }
}
