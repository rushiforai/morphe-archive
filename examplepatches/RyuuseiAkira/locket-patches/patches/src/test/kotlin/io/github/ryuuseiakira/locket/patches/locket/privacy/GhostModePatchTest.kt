// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/privacy/GhostModePatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit tests for unified GhostModePatch (Moments + Chat + React-without-viewing)

package io.github.ryuuseiakira.locket.patches.locket.privacy

import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import java.security.MessageDigest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class GhostModePatchTest {

    @Test
    fun `patch metadata, unified options, default enabled state, and dependencies are configured properly`() {
        assertEquals("Ghost mode", ghostModePatch.name)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, ghostModePatch.category)
        assertTrue(ghostModePatch.default)
        assertEquals(1, ghostModePatch.compatibility?.size)
        assertEquals("com.locket.Locket", ghostModePatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in ghostModePatch.dependencies)
        assertTrue(locketSettingsMenuPatch in ghostModePatch.dependencies)
        assertTrue(ghostModePatch.description?.contains("Toggle in Settings: Restart, default OFF") == true)
        assertTrue(ghostModePatch.description?.contains("mark-as-viewed") == true)
        assertTrue(ghostModePatch.description?.contains("mark-as-read") == true)

        assertEquals(setOf("ghostMoments", "ghostChat", "ghostReactUnseen"), ghostModePatch.options.keys)
        assertEquals(true, ghostModePatch.options["ghostMoments"]?.default)
        assertEquals(true, ghostModePatch.options["ghostChat"]?.default)
        assertEquals(true, ghostModePatch.options["ghostReactUnseen"]?.default)

        assertEquals("ghost_mode", PatchFeatureId.GHOST_MODE)
        assertEquals("ghost_moments", PatchOptionId.GHOST_MOMENTS)
        assertEquals("ghost_chat", PatchOptionId.GHOST_CHAT)
        assertEquals("ghost_react_unseen", PatchOptionId.GHOST_REACT_UNSEEN)
    }

    @Test
    fun `real bundle GhostMomentManualView rewrites all 5 Locket view sites and isolates shared dispatcher`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH") ?: return
        val bundleFile = File(bundlePath)
        if (!bundleFile.isFile) return

        val rawBundle = bundleFile.readBytes()
        val stockDoc = HbcDocument.parse(rawBundle)
        val result = HermesPatcher.patch(rawBundle, HermesMutation.GhostMomentManualView())

        assertEquals(6, result.appliedSites.size)
        val suffixes = result.appliedSites.map { it.label.substringAfterLast(':') }.toSet()
        assertEquals(
            setOf(
                "ghostActionDispatcher",
                "androidMarkMomentAsViewed",
                "historyProviderViewedSync",
                "historyCellMetadataProps",
                "historyCellMetadataDeps",
                "historyCellMetadataView",
            ),
            suffixes,
        )

        // Verify dispatcher function isolation did not disturb its siblings sharing the stock offset.
        val patchedDoc = HbcDocument.parse(result.bytes)
        val dispatcherIdx = result.appliedSites.first { it.label.endsWith(":ghostActionDispatcher") }.functionIndex
        val stockDispatcherOff = stockDoc.readFunctionMeta(dispatcherIdx).codeOffset
        assertNotEquals(stockDispatcherOff, patchedDoc.readFunctionMeta(dispatcherIdx).codeOffset)
        var intactSiblings = 0
        for (i in 0 until patchedDoc.functionCount) {
            if (i != dispatcherIdx && stockDoc.readFunctionMeta(i).codeOffset == stockDispatcherOff) {
                assertEquals(stockDispatcherOff, patchedDoc.readFunctionMeta(i).codeOffset)
                intactSiblings++
            }
        }
        assertTrue(intactSiblings > 0, "Expected stock siblings sharing dispatcher offset to remain intact")

        // Verify SHA-1 footer.
        val expectedSha1 = MessageDigest.getInstance("SHA-1").digest(result.bytes.copyOf(result.bytes.size - 20))
        assertTrue(expectedSha1.contentEquals(result.bytes.copyOfRange(result.bytes.size - 20, result.bytes.size)))
    }

    @Test
    fun `unified Ghost mode composes Moments, Chat, and GhostReactWithoutViewing in FWD and REV while leaving reaction senders and poll untouched`() {
        val bundlePath = System.getenv("LOCKET_BUNDLE_PATH")?.let(::File)?.takeIf(File::isFile) ?: return
        val rawBundle = bundlePath.readBytes()
        val stockDoc = HbcDocument.parse(rawBundle)

        // 1. Standalone GuardChatReadReceipts: 8 sites (shared dispatcher + 7 chat sites).
        val chatOnly = HermesPatcher.patch(rawBundle, HermesMutation.GuardChatReadReceipts())
        assertValidSha1Footer(chatOnly.bytes)
        assertEquals(8, chatOnly.appliedSites.size)
        assertEquals(
            setOf(
                "ghostActionDispatcher",
                "dmMarkAsRead",
                "groupMarkAsRead",
                "groupTrackReadAction",
                "chatHeaderRight",
                "dmConversationHeader",
                "dmBaseHeader",
                "existingGroupHeader",
            ),
            chatOnly.appliedSites.map { it.label.substringAfterLast(':') }.toSet(),
        )
        validateAllSites(chatOnly.bytes, chatOnly.appliedSites.map { it.functionIndex })

        // 2. Standalone GhostReactWithoutViewing: 3 sites (shared dispatcher + History t3 + Catch-Up t0).
        val reactOnly = HermesPatcher.patch(rawBundle, HermesMutation.GhostReactWithoutViewing())
        assertValidSha1Footer(reactOnly.bytes)
        assertEquals(3, reactOnly.appliedSites.size)
        assertEquals(
            setOf("ghostActionDispatcher", "historyReactMarkViewed", "catchUpReactMarkViewed"),
            reactOnly.appliedSites.map { it.label.substringAfterLast(':') }.toSet(),
        )
        validateAllSites(reactOnly.bytes, reactOnly.appliedSites.map { it.functionIndex })

        // 3. Full unified 3-way composition in BOTH FWD and REV orders (14 distinct sites, shared dispatcher installed once).
        val mMoments = HermesMutation.GhostMomentManualView("android_mark_moment_as_viewed")
        val mChat = HermesMutation.GuardChatReadReceipts("read_receipts")
        val mReact = HermesMutation.GhostReactWithoutViewing("android_mark_moment_as_viewed", "reactToMoment")

        val fwd = HermesPatcher.patch(rawBundle, listOf(mMoments, mChat, mReact))
        val rev = HermesPatcher.patch(rawBundle, listOf(mReact, mChat, mMoments))
        assertValidSha1Footer(fwd.bytes)
        assertValidSha1Footer(rev.bytes)
        assertEquals(15, fwd.appliedSites.size, "Expected 15 unified Ghost Mode sites in FWD (including H1 historyCellMetadataDeps).")
        assertEquals(15, rev.appliedSites.size, "Expected 15 unified Ghost Mode sites in REV (including H1 historyCellMetadataDeps).")
        assertEquals(1, fwd.appliedSites.count { it.label.endsWith(":ghostActionDispatcher") })
        assertEquals(1, rev.appliedSites.count { it.label.endsWith(":ghostActionDispatcher") })
        validateAllSites(fwd.bytes, fwd.appliedSites.map { it.functionIndex })
        validateAllSites(rev.bytes, rev.appliedSites.map { it.functionIndex })

        // Verify Catch-Up t0 frameSize is preserved (contains stack-top OP_CALL).
        val patchedDoc = HbcDocument.parse(fwd.bytes)
        val catchUpSite = fwd.appliedSites.single { it.label.endsWith(":catchUpReactMarkViewed") }
        val stockCatchUpMeta = stockDoc.readFunctionMeta(catchUpSite.functionIndex)
        val patchedCatchUpMeta = patchedDoc.readFunctionMeta(catchUpSite.functionIndex)
        assertEquals(
            stockCatchUpMeta.frameSize,
            patchedCatchUpMeta.frameSize,
            "Catch-Up reaction handler t0 must preserve exact frameSize (${stockCatchUpMeta.frameSize}) for stack-top OP_CALL.",
        )

        // L2: Universal dispatcher (fn#56567) declares paramCount == 3 (this, mode, payload).
        val dispSite = fwd.appliedSites.single { it.label.endsWith(":ghostActionDispatcher") }
        val dispMeta = patchedDoc.readFunctionMeta(dispSite.functionIndex)
        assertEquals(
            3,
            dispMeta.paramCount,
            "Universal ghostActionDispatcher must declare paramCount == 3 (L2).",
        )

        // M1: HistoryCellMetadataView registers global.markMomentAsViewed.set[momentUid] = setLocalViewedUid
        //     and ghostActionDispatcher Mode 3 falls back to M.set?.[momentUid] when payload.set is absent.
        val m1Strings = patchedDoc.resolveStringIds(setOf("markMomentAsViewed", "set", "poll_caption"))
        val markMomentStrId = m1Strings.getValue("markMomentAsViewed")
        val setStrId = m1Strings.getValue("set")
        val pollCaptionStrId = m1Strings.getValue("poll_caption")

        val cellViewSite = fwd.appliedSites.single { it.label.endsWith(":historyCellMetadataView") }
        val cellViewMeta = patchedDoc.readFunctionMeta(cellViewSite.functionIndex)
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedDoc, cellViewMeta, listOf(markMomentStrId, setStrId)),
            "historyCellMetadataView must register its setter on global.markMomentAsViewed.set[momentUid] (M1).",
        )
        val dispCode = patchedDoc.copySlice(dispMeta.codeOffset, dispMeta.codeSize)
        var dispLoadSetStrCount = 0
        run {
            var pc = 0
            while (pc < dispCode.size) {
                val op = dispCode[pc]
                val len = io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.stepInstruction(dispCode, pc, dispCode.size)
                val sid = when (op) {
                    io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING ->
                        io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.readU16Le(dispCode, pc + 2)
                    io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX ->
                        io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.readI32Le(dispCode, pc + 2)
                    else -> -1
                }
                if (sid == setStrId) dispLoadSetStrCount++
                pc += len
            }
        }
        assertTrue(
            dispLoadSetStrCount >= 1,
            "ghostActionDispatcher Mode 3 must load 'set' string key to fall back to M.set[momentUid] (M1).",
        )

        // M2: Catch-Up reaction handler (fn#50749) skips poll votes ('poll_caption') consistently with History.
        val catchUpCode = patchedDoc.copySlice(patchedCatchUpMeta.codeOffset, patchedCatchUpMeta.codeSize)
        var sawPollCaptionStr = false
        var sawStrictEqAfterPollCaption = false
        run {
            var pc = 0
            while (pc < catchUpCode.size) {
                val op = catchUpCode[pc]
                val len = io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.stepInstruction(catchUpCode, pc, catchUpCode.size)
                val sid = when (op) {
                    io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING ->
                        io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.readU16Le(catchUpCode, pc + 2)
                    io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX ->
                        io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.readI32Le(catchUpCode, pc + 2)
                    else -> -1
                }
                if (sid == pollCaptionStrId) {
                    sawPollCaptionStr = true
                } else if (sawPollCaptionStr && (op == 0xbc.toByte() || op == io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes.OP_JSTRICT_EQUAL_LONG)) {
                    sawStrictEqAfterPollCaption = true
                    break
                }
                pc += len
            }
        }
        assertTrue(
            sawPollCaptionStr && sawStrictEqAfterPollCaption,
            "Catch-Up reaction handler must compare param2 against 'poll_caption' via JStrictEqual to skip poll votes (M2).",
        )

        // 4. Verify untouched functions:
        //    - History reaction sender (fn#50216, ?anon_0_ with reactToMoment + owner_uid + intensity)
        //    - Catch-Up reaction sender (fn#50752, ?anon_0_ with reactToMoment + catch_up)
        //    - Poll vote sender (fn#51738, ?anon_0_ with voteInPoll / poll)
        //    - Own-moment markReactionAsViewed (fn#51717, with markReactionAsViewed)
        val keyStrings = stockDoc.resolveStringIds(
            setOf(
                "reactToMoment",
                "owner_uid",
                "intensity",
                "markReactionAsViewed",
                "addViewedMoment",
                "markMomentAsViewed",
                "vote",
                "poll_option_id",
            ),
        )
        val reactToMomentId = keyStrings.getValue("reactToMoment")
        val ownerUidId = keyStrings.getValue("owner_uid")
        val intensityId = keyStrings.getValue("intensity")
        val markReactionAsViewedId = keyStrings.getValue("markReactionAsViewed")
        val addViewedMomentId = keyStrings["addViewedMoment"]
        val markMomentAsViewedId = keyStrings["markMomentAsViewed"]

        val historyReactSenderFns = (0 until stockDoc.functionCount)
            .map(stockDoc::readFunctionMeta)
            .filter { fn ->
                HbcDecoder.containsAllStringRefs(stockDoc, fn, listOf(reactToMomentId, ownerUidId, intensityId))
            }
        assertTrue(historyReactSenderFns.isNotEmpty(), "Expected to find stock History reactToMoment sender.")

        val markReactionViewedFns = (0 until stockDoc.functionCount)
            .map(stockDoc::readFunctionMeta)
            .filter { fn -> HbcDecoder.containsAllStringRefs(stockDoc, fn, listOf(markReactionAsViewedId)) }
        assertTrue(markReactionViewedFns.isNotEmpty(), "Expected to find markReactionAsViewed functions.")

        val pollVoteFns = keyStrings["poll_option_id"]?.let { pollOptId ->
            (0 until stockDoc.functionCount)
                .map(stockDoc::readFunctionMeta)
                .filter { fn -> HbcDecoder.containsAllStringRefs(stockDoc, fn, listOf(pollOptId)) }
        }.orEmpty()

        val patchedFnIndices = fwd.appliedSites.map { it.functionIndex }.toSet()
        for (fn in historyReactSenderFns + markReactionViewedFns + pollVoteFns) {
            assertFalse(
                fn.index in patchedFnIndices,
                "Unified Ghost Mode must NOT modify reaction sender / poll / markReactionAsViewed fn#${fn.index}.",
            )
            val afterMeta = patchedDoc.readFunctionMeta(fn.index)
            assertEquals(fn.codeOffset, afterMeta.codeOffset, "fn#${fn.index} codeOffset must remain untouched.")
            assertEquals(fn.codeSize, afterMeta.codeSize, "fn#${fn.index} codeSize must remain untouched.")
            assertTrue(
                stockDoc.copySlice(fn.codeOffset, fn.codeSize)
                    .contentEquals(patchedDoc.copySlice(afterMeta.codeOffset, afterMeta.codeSize)),
                "fn#${fn.index} bytecode must remain byte-for-byte untouched.",
            )
        }

        // Verify structurally that stock reaction senders & poll voters never call addViewedMoment / markMomentAsViewed.
        for (fn in historyReactSenderFns + pollVoteFns) {
            if (addViewedMomentId != null) {
                assertFalse(
                    HbcDecoder.containsAllStringRefs(stockDoc, fn, listOf(addViewedMomentId)),
                    "Stock reaction/poll sender fn#${fn.index} should not reference addViewedMoment.",
                )
            }
            if (markMomentAsViewedId != null) {
                assertFalse(
                    HbcDecoder.containsAllStringRefs(stockDoc, fn, listOf(markMomentAsViewedId)),
                    "Stock reaction/poll sender fn#${fn.index} should not reference markMomentAsViewed.",
                )
            }
        }

        // 5. Verify unified Ghost Mode composes cleanly with FixHistoryReactionPayload in both orders.
        val withFixFwd = HermesPatcher.patch(
            rawBundle,
            listOf(mMoments, mChat, mReact, HermesMutation.FixHistoryReactionPayload()),
        )
        val withFixRev = HermesPatcher.patch(
            rawBundle,
            listOf(HermesMutation.FixHistoryReactionPayload(), mReact, mChat, mMoments),
        )
        assertValidSha1Footer(withFixFwd.bytes)
        assertValidSha1Footer(withFixRev.bytes)
        assertEquals(16, withFixFwd.appliedSites.size)
        assertEquals(16, withFixRev.appliedSites.size)
        validateAllSites(withFixFwd.bytes, withFixFwd.appliedSites.map { it.functionIndex })
        validateAllSites(withFixRev.bytes, withFixRev.appliedSites.map { it.functionIndex })
    }

    private fun validateAllSites(bundleBytes: ByteArray, fnIndices: List<Int>) {
        val doc = HbcDocument.parse(bundleBytes)
        for (fnIdx in fnIndices.distinct().filter { it >= 0 }) {
            val meta = doc.readFunctionMeta(fnIdx)
            val code = doc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(doc, meta)
            HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }
    }
}
