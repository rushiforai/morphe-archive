// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/history/HistoryFeedAndReactionsPatchTest.kt
// Kotlin / kotlin.test + JUnit (JVM 11) / Unit, synthetic & real-bundle tests for consolidated HistoryFeedAndReactionsPatch

package io.github.ryuuseiakira.locket.patches.locket.history

import app.morphe.patcher.patch.Option
import app.morphe.patches.all.misc.fix.spoofsignature.spoofSignaturePatch
import io.github.ryuuseiakira.locket.patches.locket.settings.locketSettingsMenuPatch
import io.github.ryuuseiakira.locket.patches.shared.Constants
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.buildBundle
import io.github.ryuuseiakira.locket.patches.shared.PatchFeatureId
import io.github.ryuuseiakira.locket.patches.shared.PatchOptionId
import io.github.ryuuseiakira.locket.patches.shared.SyntheticFunction
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDecoder
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcDocument
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcOpcodes
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcRelocator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HbcValidator
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesMutation
import io.github.ryuuseiakira.locket.patches.shared.hermes.HermesPatcher
import java.io.File
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HistoryFeedAndReactionsPatchTest {

    @Test
    @Suppress("UNCHECKED_CAST")
    fun `patch metadata, compatibility, category, options, and dependencies are configured properly`() {
        assertEquals("History feed, timestamps & reactions", historyFeedAndReactionsPatch.name)
        assertTrue(historyFeedAndReactionsPatch.default)
        assertEquals(Constants.CATEGORY_FEED_PRIVACY, historyFeedAndReactionsPatch.category)
        assertEquals(1, historyFeedAndReactionsPatch.compatibility?.size)
        assertEquals("com.locket.Locket", historyFeedAndReactionsPatch.compatibility?.single()?.packageName)
        assertTrue(spoofSignaturePatch in historyFeedAndReactionsPatch.dependencies)
        assertTrue(locketSettingsMenuPatch in historyFeedAndReactionsPatch.dependencies)
        assertTrue(historyFeedAndReactionsPatch.description?.contains("defaults OFF") == true)

        assertEquals(
            setOf("keepReactionAnimations", "use24Hour", "alwaysShowInChat", "alwaysOpenFromWidget", "defaultDoubleTapEmoji"),
            historyFeedAndReactionsPatch.options.keys,
        )
        val keepAnimOpt = checkNotNull(historyFeedAndReactionsPatch.options["keepReactionAnimations"]) as Option<Boolean?>
        assertFalse(keepAnimOpt.required)
        assertEquals(true, keepAnimOpt.default)
        assertTrue(keepAnimOpt.validator(keepAnimOpt, null))
        assertTrue(keepAnimOpt.validator(keepAnimOpt, true))
        assertTrue(keepAnimOpt.validator(keepAnimOpt, false))

        assertEquals(false, historyFeedAndReactionsPatch.options["use24Hour"]?.default)
        assertEquals(false, historyFeedAndReactionsPatch.options["alwaysShowInChat"]?.default)
        assertEquals(false, historyFeedAndReactionsPatch.options["alwaysOpenFromWidget"]?.default)

        val doubleTapEmojiOpt = checkNotNull(historyFeedAndReactionsPatch.options["defaultDoubleTapEmoji"]) as Option<String?>
        assertFalse(doubleTapEmojiOpt.required)
        assertEquals("❤️", doubleTapEmojiOpt.default)
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, null))
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "❤️"))
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "🔥"))
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "👨‍👩‍👧"))
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "❤️‍🔥"))
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "👍🏽"))
        assertTrue(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "1️⃣"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, ""))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "   "))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "abc"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "a"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "1"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "❤️🔥"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "❤️ 🔥"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "❤️|🔥"))
        assertFalse(doubleTapEmojiOpt.validator(doubleTapEmojiOpt, "a".repeat(17)))
    }

    @Test
    fun `KeepReactionAnimations injects reduceMotion never with 0-growth reuse and fallback growth while leaving componentDidUpdate untouched`() {
        val strings = listOf(
            "", "componentDidUpdate",
            "Easing", "in", "quad", "easing", "withDelay", "intensity", "onFinished",
            "reduceMotion", "never",
        )
        fun sid(s: String): Int = strings.indexOf(s).also { require(it >= 0) { "Missing $s" } }

        fun buildReactionBody(reusePath: Boolean): ByteArray {
            val prefix = byteArrayOf(
                HbcOpcodes.OP_LOAD_PARAM, 0, 1,
                HbcOpcodes.OP_NEW_OBJECT, 1,
                HbcOpcodes.OP_GET_BY_ID_SHORT, 2, 0, 1, sid("Easing").toByte(),
                HbcOpcodes.OP_GET_BY_ID_SHORT, 3, 2, 2, sid("in").toByte(),
                HbcOpcodes.OP_GET_BY_ID_SHORT, 5, 0, 3, sid("Easing").toByte(),
                HbcOpcodes.OP_GET_BY_ID_SHORT, 6, 5, 4, sid("quad").toByte(),
                HbcOpcodes.OP_CALL2, 4, 3, 2, 6,
                HbcOpcodes.OP_PUT_NEW_OWN_BY_ID_SHORT, 1, 4, sid("easing").toByte(),
            )
            val tail = if (reusePath) {
                byteArrayOf(
                    HbcOpcodes.OP_NEW_OBJECT, 4,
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
                    HbcOpcodes.OP_RET, 4,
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
    fun `FixHistoryReactionPayload, KeepReactionAnimations, ExactTimestamps, MonthlyRewind247, and CatchUp validate cleanly in SOLO, FWD, and REV on real bundle`() {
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
            HermesMutation.ExactTimestamps(
                configKey = "createdAtString",
                use24Hour = false,
                alwaysShowInChat = false,
                hour12ValueKey = "hour12",
                alwaysShowInChatValueKey = "showsTimestamp",
            ),
            HermesMutation.UnlockMonthlyRewind247(
                configKey = "widget_rewind_monthly_schedule",
            ),
            HermesMutation.UnlockCatchUpPreview(
                configKey = "android_catch_up_enabled",
            ),
        )
        for (ordered in listOf(batch, batch.reversed())) {
            val res = HermesPatcher.patch(rawBundle, ordered)
            assertValidSha1Footer(res.bytes)
            assertTrue(res.appliedSites.size >= 8, "Expected all consolidated History sites applied (got ${res.appliedSites.size}).")
            val doc = HbcDocument.parse(res.bytes)
            for (fnIdx in res.appliedSites.map { it.functionIndex }.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
            }
        }
    }

    @Test
    fun `DOUBLE_TAP_QUICK_REACT defaults OFF with LIVE mode and DOUBLE_TAP_REACT_EMOJI defaults to heart in Java registry`() {
        assertEquals("double_tap_quick_react", PatchFeatureId.DOUBLE_TAP_QUICK_REACT)
        assertEquals("double_tap_react_emoji", PatchOptionId.DOUBLE_TAP_REACT_EMOJI)

        val repoRoot = checkNotNull(HbcTestFixtures.locateRepoRoot()) {
            "Could not locate repository root from user.dir=${System.getProperty("user.dir")}"
        }
        val extRoot = File(repoRoot, "extensions/extension/src/main/java/io/github/ryuuseiakira/locket/extension")
        val featureJava = File(extRoot, "LocketPatchFeature.java").readText()
        val optionJava = File(extRoot, "LocketPatchOption.java").readText()
        val runtimeJava = File(extRoot, "LocketPatchesRuntime.java").readText()
        val settingsJava = File(extRoot, "LocketPatchesSettings.java").readText()

        assertTrue(
            Regex(
                """DOUBLE_TAP_QUICK_REACT\(\s*"double_tap_quick_react",\s*"[^"]+",\s*"lp_double_tap_quick_react",\s*"doubleTap",\s*false,\s*Section\.FEED_PRIVACY,\s*ToggleMode\.LIVE""",
                RegexOption.DOT_MATCHES_ALL,
            ).containsMatchIn(featureJava),
            "DOUBLE_TAP_QUICK_REACT must default OFF with runtimeConfigKey='doubleTap', Section.FEED_PRIVACY, and ToggleMode.LIVE.",
        )
        assertTrue(
            Regex(
                """DOUBLE_TAP_REACT_EMOJI\(\s*"double_tap_react_emoji",\s*LocketPatchFeature\.DOUBLE_TAP_QUICK_REACT,\s*"lp_opt_double_tap_react_emoji",\s*"reactionEmoji",\s*Type\.EMOJI_TEXT,\s*1,\s*1,\s*"❤️"""",
                RegexOption.DOT_MATCHES_ALL,
            ).containsMatchIn(optionJava),
            "DOUBLE_TAP_REACT_EMOJI must use Type.EMOJI_TEXT (1..1), valueKey='reactionEmoji', and default '❤️'.",
        )
        assertTrue(
            runtimeJava.contains("DOUBLE_TAP_QUICK_REACT") && runtimeJava.contains("pushLiveReactionEmoji"),
            "LocketPatchesRuntime must publish reactionEmoji even when DOUBLE_TAP_QUICK_REACT boots OFF and expose pushLiveReactionEmoji.",
        )
        assertTrue(
            settingsJava.contains("DOUBLE_TAP_REACT_EMOJI") && settingsJava.contains("pushLiveReactionEmoji"),
            "LocketPatchesSettings must push live emoji updates on toggle/option/sync changes.",
        )
    }

    @Test
    fun `DoubleTapQuickReact preserves ReactionSelectorWithEmojiPicker frameSize 44, 0B in Home, 0 new strings, and commutes in SOLO, FWD, and REV`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val stockDoc = HbcDocument.parse(rawBundle)
        val homeId = stockDoc.resolveStringIds(setOf("Home")).getValue("Home")
        stockDoc.indexWantedFunctions(setOf(homeId))
        val stockHomeFns = stockDoc.functionsNamed(homeId)
        assertTrue(stockHomeFns.isNotEmpty(), "Expected Home functions in real bundle.")

        // 1. SOLO DoubleTapQuickReact
        val dtMut = HermesMutation.DoubleTapQuickReact(
            configKey = "doubleTap",
            emojiKey = "reactionEmoji",
        )
        val solo = HermesPatcher.patch(rawBundle, dtMut)
        assertValidSha1Footer(solo.bytes)
        assertEquals(3, solo.appliedSites.size, "Expected 3 DoubleTapQuickReact sites (ReactionSelectorWithEmojiPicker + ActivityPill + ZoomRotateSnapView).")

        val soloDoc = HbcDocument.parse(solo.bytes)
        assertEquals(stockDoc.stringCount, soloDoc.stringCount, "DoubleTapQuickReact must add 0 new HBC strings.")

        val rxSite = solo.appliedSites.single { it.label.endsWith(":ReactionSelectorWithEmojiPicker") }
        val apSite = solo.appliedSites.single { it.label.endsWith(":ActivityPill") }
        val zoomSite = solo.appliedSites.single { it.label.endsWith(":ZoomRotateSnapView") }

        val stockRxMeta = stockDoc.readFunctionMeta(rxSite.functionIndex)
        val patchedRxMeta = soloDoc.readFunctionMeta(rxSite.functionIndex)
        assertEquals(44, stockRxMeta.frameSize, "Expected stock ReactionSelectorWithEmojiPicker frameSize == 44.")
        assertEquals(44, patchedRxMeta.frameSize, "ReactionSelectorWithEmojiPicker frameSize MUST stay 44 (stack-top Call at +965).")

        val patchedRxCode = soloDoc.copySlice(patchedRxMeta.codeOffset, patchedRxMeta.codeSize)
        val rxSids = soloDoc.resolveStringIds(setOf("reactToMoment"))
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedRxCode, rxSids.values.toList()),
            "ReactionSelectorWithEmojiPicker must expose t3 onto globalThis['reactToMoment'].",
        )

        val patchedApMeta = soloDoc.readFunctionMeta(apSite.functionIndex)
        assertTrue(
            patchedApMeta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
            "ActivityPill frameSize=${patchedApMeta.frameSize} must stay within small header limit.",
        )
        val patchedApCode = soloDoc.copySlice(patchedApMeta.codeOffset, patchedApMeta.codeSize)
        val apSids = soloDoc.resolveStringIds(setOf("targetMomentUid", "reactToMoment", "tap", "disabled"))
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedApCode, apSids.values.toList()),
            "ActivityPill must clear globalThis['reactToMoment'] and toggle globalThis.tap.disabled on own moments.",
        )

        val patchedZoomMeta = soloDoc.readFunctionMeta(zoomSite.functionIndex)
        assertTrue(
            patchedZoomMeta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
            "ZoomRotateSnapView frameSize=${patchedZoomMeta.frameSize} must stay within small header limit.",
        )
        val patchedZoomCode = soloDoc.copySlice(patchedZoomMeta.codeOffset, patchedZoomMeta.codeSize)
        val zoomSids = soloDoc.resolveStringIds(
            setOf("doubleTap", "reactionEmoji", "reactToMoment", "onTouchStart", "onTouchEnd", "clearTimeout", "touches", "mute", "disabled"),
        )
        assertTrue(
            HbcDecoder.containsAllStringRefs(patchedZoomCode, zoomSids.values.toList()),
            "ZoomRotateSnapView must wire passive onTouchStart/onTouchEnd, doubleTap/reactionEmoji config guards, own-moment disabled guard, multi-touch & mute guards, and clearTimeout.",
        )

        // Verify cold-path register contract fix: every `LoadConstString(_, 'doubleTap') -> GetByVal -> JmpTrueLong`
        // in ZoomRotateSnapView (both onTouchStart and onTouchEnd) lands on an active block that reloads globalThis
        // via OP_GET_GLOBAL_OBJECT before reading globalThis.tap!
        val doubleTapSid = zoomSids.getValue("doubleTap")
        var checkedDoubleTapChecks = 0
        var scanPc = 0
        while (scanPc < patchedZoomCode.size) {
            val len = HbcOpcodes.stepInstruction(patchedZoomCode, scanPc, patchedZoomCode.size)
            if (HbcDecoder.matchLoadConstString(patchedZoomCode, scanPc, doubleTapSid) != null) {
                val pGet = scanPc + len
                val getLen = HbcOpcodes.stepInstruction(patchedZoomCode, pGet, patchedZoomCode.size)
                val pJmp = pGet + getLen
                val jmp = HbcDecoder.decodeJump(patchedZoomCode, pJmp, patchedZoomCode.size)
                if (jmp != null && patchedZoomCode[pJmp] == HbcOpcodes.OP_JMP_TRUE_LONG) {
                    var targetPc = jmp.targetRelPc
                    var foundGetGlobal = false
                    var steps = 0
                    while (targetPc < patchedZoomCode.size && steps < 12) {
                        if (patchedZoomCode[targetPc] == HbcOpcodes.OP_GET_GLOBAL_OBJECT) {
                            foundGetGlobal = true
                            break
                        }
                        targetPc += HbcOpcodes.stepInstruction(patchedZoomCode, targetPc, patchedZoomCode.size)
                        steps++
                    }
                    assertTrue(
                        foundGetGlobal,
                        "doubleTap active branch at +${jmp.targetRelPc} must reload globalThis via GetGlobalObject after emitCachedConfigCheck.",
                    )
                    checkedDoubleTapChecks++
                }
            }
            scanPc += len
        }
        assertEquals(2, checkedDoubleTapChecks, "Expected 2 doubleTap config guards in ZoomRotateSnapView (onTouchStart + onTouchEnd).")

        // Verify 0 bytes modified in Home under SOLO DoubleTapQuickReact.
        for (origHome in stockHomeFns) {
            val afterHome = soloDoc.readFunctionMeta(origHome.index)
            assertContentEquals(
                stockDoc.copySlice(origHome.codeOffset, origHome.codeSize),
                soloDoc.copySlice(afterHome.codeOffset, afterHome.codeSize),
                "DoubleTapQuickReact must leave Home fn#${origHome.index} unmodified.",
            )
        }

        // Validate SOLO functions.
        for (fnIdx in solo.appliedSites.map { it.functionIndex }.distinct()) {
            val meta = soloDoc.readFunctionMeta(fnIdx)
            val code = soloDoc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(soloDoc, meta)
            HbcValidator.validateFunction(soloDoc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
        }

        // 2. Combined FWD & REV with VideoPlaybackControl, GhostMode, FixHistoryReactions, CoverScreenLayout, and CommandChannel.
        val combined = listOf(
            HermesMutation.CommandChannel,
            dtMut,
            HermesMutation.VideoPlaybackControl(),
            HermesMutation.FixHistoryReactionPayload(),
            HermesMutation.KeepReactionAnimations,
            HermesMutation.GhostMomentManualView(),
            HermesMutation.GhostReactWithoutViewing(),
            HermesMutation.CoverScreenLayout(),
        )
        for (ordered in listOf(combined, combined.reversed())) {
            val res = HermesPatcher.patch(rawBundle, ordered)
            assertValidSha1Footer(res.bytes)
            val doc = HbcDocument.parse(res.bytes)
            assertEquals(stockDoc.stringCount, doc.stringCount, "Combined batch must add 0 new HBC strings.")

            // ReactionSelectorWithEmojiPicker must still preserve exact frameSize == 44.
            val combinedRxSite = res.appliedSites.single { it.label.endsWith(":ReactionSelectorWithEmojiPicker") }
            assertEquals(44, doc.readFunctionMeta(combinedRxSite.functionIndex).frameSize)

            // VideoPlaybackControl onTouchEnd must coordinate with doubleTap via setTimeout/clearTimeout/timeoutId,
            // and onPressMute must record mute timestamp on globalThis.tap.
            val vpTouchEndSite = res.appliedSites.single { it.label.endsWith(":onTouchEnd") }
            val vpTouchEndMeta = doc.readFunctionMeta(vpTouchEndSite.functionIndex)
            val vpTouchEndCode = doc.copySlice(vpTouchEndMeta.codeOffset, vpTouchEndMeta.codeSize)
            val vpEndSids = doc.resolveStringIds(setOf("doubleTap", "tap", "timeoutId", "setTimeout", "clearTimeout", "bind"))
            assertTrue(
                HbcDecoder.containsAllStringRefs(vpTouchEndCode, vpEndSids.values.toList()),
                "VideoMoment onTouchEnd must coordinate with DoubleTapQuickReact via doubleTap flag and cancelable setTimeout.",
            )

            val vpMuteSite = res.appliedSites.single { it.label.endsWith(":onPressMute") }
            val vpMuteMeta = doc.readFunctionMeta(vpMuteSite.functionIndex)
            val vpMuteCode = doc.copySlice(vpMuteMeta.codeOffset, vpMuteMeta.codeSize)
            val vpMuteSids = doc.resolveStringIds(setOf("tap", "mute", "Date", "now"))
            assertTrue(
                HbcDecoder.containsAllStringRefs(vpMuteCode, vpMuteSids.values.toList()),
                "VideoMoment speaker onPressMute must stamp globalThis.tap.mute = Date.now().",
            )

            for (fnIdx in res.appliedSites.map { it.functionIndex }.distinct()) {
                val meta = doc.readFunctionMeta(fnIdx)
                val code = doc.copySlice(meta.codeOffset, meta.codeSize)
                val exc = HbcRelocator.readExceptionHandlers(doc, meta)
                HbcValidator.validateFunction(doc, code, meta.frameSize, meta.highestReadCacheIndex, exc)
            }
        }
    }

}
