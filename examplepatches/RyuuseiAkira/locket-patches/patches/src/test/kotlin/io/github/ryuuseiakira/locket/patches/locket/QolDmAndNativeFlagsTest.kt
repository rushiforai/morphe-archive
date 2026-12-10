// patches/src/test/kotlin/io/github/ryuuseiakira/locket/patches/locket/QolDmAndNativeFlagsTest.kt
// Kotlin / kotlin.test + JUnit 5 / Unit & real-bundle HBC v96 tests for Clean DM Copy & native 1.247.3 QoL flags

package io.github.ryuuseiakira.locket.patches.locket

import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures
import io.github.ryuuseiakira.locket.patches.shared.HbcTestFixtures.assertValidSha1Footer
import io.github.ryuuseiakira.locket.patches.shared.hermes.BatchPatchResult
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
import kotlin.test.assertTrue

class QolDmAndNativeFlagsTest {

    @Test
    fun `CleanDmCopy strips Anti-Unsend badge in Conversation t24 without touching t25 or Home`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)

        val solo = HermesPatcher.patch(
            rawBundle,
            HermesMutation.CleanDmCopy(
                antiUnsendConfigKey = "deletedMessageUids",
                badgeTextKey = "deletedAt",
            ),
        )
        validateResult(rawBundle, solo)
        assertEquals(1, solo.appliedSites.size, "CleanDmCopy must patch exactly 1 site (Conversation t24).")

        val patchedDoc = HbcDocument.parse(solo.bytes)
        val t24Idx = solo.appliedSites.single().functionIndex
        val t24Meta = patchedDoc.readFunctionMeta(t24Idx)
        val t24Code = patchedDoc.copySlice(t24Meta.codeOffset, t24Meta.codeSize)
        val sids = patchedDoc.resolveStringIds(
            setOf("deletedMessageUids", "deletedAt", "startsWith", "slice", "length", "setStringAsync", "ToastAndroid"),
        )
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                t24Code,
                listOf(
                    sids.getValue("deletedMessageUids"),
                    sids.getValue("deletedAt"),
                    sids.getValue("startsWith"),
                    sids.getValue("slice"),
                    sids.getValue("length"),
                    sids.getValue("setStringAsync"),
                    sids.getValue("ToastAndroid"),
                ),
            ),
            "Patched Conversation t24 must retain stock copy/toast flow and add guarded badge-strip check.",
        )

        // Review Focus #5: t25 (long-press menu / reactions / unsend / report) must be untouched by CleanDmCopy.
        val t25Id = origDoc.resolveStringIds(setOf("t25")).getValue("t25")
        origDoc.indexWantedFunctions(setOf(t25Id))
        for (origT25 in origDoc.functionsNamed(t25Id)) {
            val afterT25 = patchedDoc.readFunctionMeta(origT25.index)
            assertContentEquals(
                origDoc.copySlice(origT25.codeOffset, origT25.codeSize),
                patchedDoc.copySlice(afterT25.codeOffset, afterT25.codeSize),
                "CleanDmCopy must leave t25 fn#${origT25.index} completely unmodified.",
            )
        }
        assertHomeUnmodified(origDoc, patchedDoc, "CleanDmCopy")
    }

    @Test
    fun `CopyText patches ReplyMomentMessage legacy caption alongside existing 4 sites and commutes FWD and REV with AntiUnsend and CleanDmCopy`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)

        val copyOnly = HermesPatcher.patch(rawBundle, HermesMutation.CopyText("getBodyText"))
        validateResult(rawBundle, copyOnly)
        assertEquals(
            5,
            copyOnly.appliedSites.size,
            "CopyText must patch 5 sites: OverlayItem, Caption, DynamicAnimatedText, getBodyText, and ReplyMomentMessage.",
        )
        assertTrue(
            copyOnly.appliedSites.any { it.label.contains("ReplyMomentMessage") },
            "CopyText must include ReplyMomentMessage legacy caption copy site.",
        )

        val replySite = copyOnly.appliedSites.first { it.label.contains("ReplyMomentMessage") }
        val patchedDoc = HbcDocument.parse(copyOnly.bytes)
        val replyMeta = patchedDoc.readFunctionMeta(replySite.functionIndex)
        val replyCode = patchedDoc.copySlice(replyMeta.codeOffset, replyMeta.codeSize)
        val sids = patchedDoc.resolveStringIds(setOf("replyMomentLegacyCaption", "onLongPress", "VolumeKeyModule", "copy"))
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                replyCode,
                listOf(
                    sids.getValue("replyMomentLegacyCaption"),
                    sids.getValue("onLongPress"),
                    sids.getValue("VolumeKeyModule"),
                    sids.getValue("copy"),
                ),
            ),
            "Patched ReplyMomentMessage must attach VolumeKeyModule copy onLongPress handler.",
        )
        assertHomeUnmodified(origDoc, patchedDoc, "CopyText")

        // Verify FWD/REV commutation of AntiUnsend + CleanDmCopy + CopyText + UnlockUnsendAndDelete.
        val combo = listOf(
            HermesMutation.AntiUnsend("deletedMessageUids", showBadge = true),
            HermesMutation.CleanDmCopy("deletedMessageUids", "deletedAt"),
            HermesMutation.CopyText("getBodyText"),
            HermesMutation.UnlockUnsendAndDelete("android_unsend_message_enabled"),
        )
        val fwd = HermesPatcher.patch(rawBundle, combo)
        val rev = HermesPatcher.patch(rawBundle, combo.reversed())
        validateResult(rawBundle, fwd)
        validateResult(rawBundle, rev)
        assertEquals(fwd.appliedSites.size, rev.appliedSites.size)
        assertEquals(
            fwd.appliedSites.map { it.functionIndex }.toSet(),
            rev.appliedSites.map { it.functionIndex }.toSet(),
        )
    }

    @Test
    fun `HideSettingsInviteBanner forces hideInviteFriends inside BannerGroup and commutes with HideUiClutter mutations`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)

        val solo = HermesPatcher.patch(
            rawBundle,
            HermesMutation.HideSettingsInviteBanner(configKey = "android_subscribe_gold_button_enabled"),
        )
        validateResult(rawBundle, solo)
        assertEquals(1, solo.appliedSites.size, "HideSettingsInviteBanner must patch exactly 1 site (BannerGroup).")

        val patchedDoc = HbcDocument.parse(solo.bytes)
        val bgMeta = patchedDoc.readFunctionMeta(solo.appliedSites.single().functionIndex)
        val bgCode = patchedDoc.copySlice(bgMeta.codeOffset, bgMeta.codeSize)
        val sids = patchedDoc.resolveStringIds(
            setOf("android_subscribe_gold_button_enabled", "hideInviteFriends", "getVisibleBannerKeys", "RNFBConfigModule"),
        )
        val hideInviteId = sids.getValue("hideInviteFriends")
        assertTrue(
            HbcDecoder.containsAllStringRefs(
                bgCode,
                listOf(
                    sids.getValue("android_subscribe_gold_button_enabled"),
                    hideInviteId,
                    sids.getValue("getVisibleBannerKeys"),
                    sids.getValue("RNFBConfigModule"),
                ),
            ),
            "Patched BannerGroup must check RNFBConfigModule['android_subscribe_gold_button_enabled'] before setting hideInviteFriends.",
        )

        // Verify trampoline hooks AFTER PutNewOwnById(..., 'hideInviteFriends') and mutates obj['hideInviteFriends']
        // via PutByVal (leaving the original value register completely untouched).
        var foundPostPutJump = false
        var foundPutByValHideInvite = false
        var p = 0
        while (p < bgCode.size) {
            val put = HbcDecoder.decodePutNewOwnById(bgCode, p, bgCode.size)
            if (put != null && put.stringId == hideInviteId) {
                val nextPc = p + put.len
                if (nextPc < bgCode.size && bgCode[nextPc] == HbcOpcodes.OP_JMP_LONG) {
                    foundPostPutJump = true
                }
            }
            val loadedSid = when (bgCode[p]) {
                HbcOpcodes.OP_LOAD_CONST_STRING -> HbcOpcodes.readU16Le(bgCode, p + 2)
                HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX -> HbcOpcodes.readI32Le(bgCode, p + 2)
                else -> -1
            }
            if (loadedSid == hideInviteId) {
                foundPutByValHideInvite = true
            }
            p += HbcOpcodes.stepInstruction(bgCode, p, bgCode.size)
        }
        assertTrue(foundPostPutJump, "BannerGroup must jump to trampoline AFTER PutNewOwnById('hideInviteFriends').")
        assertTrue(foundPutByValHideInvite, "BannerGroup trampoline must write obj['hideInviteFriends'] via PutByVal without clobbering valReg.")
        assertHomeUnmodified(origDoc, patchedDoc, "HideSettingsInviteBanner")

        val clutterBatch = listOf(
            HermesMutation.GuardWithRNFBConfig(
                functionName = "rewardedReferralsConfig",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_NULL,
                requiredStrings = listOf("rewarded_referrals_popup_config"),
            ),
            HermesMutation.GuardWithRNFBConfig(
                functionName = "linkReferralsEnabled",
                configKey = "android_subscribe_gold_button_enabled",
                stubReturnOpcode = HbcOpcodes.OP_LOAD_CONST_FALSE,
                requiredStrings = listOf("rewardedReferralsConfig", "gold"),
            ),
            HermesMutation.HideSettingsInviteBanner(configKey = "android_subscribe_gold_button_enabled"),
        )
        val fwd = HermesPatcher.patch(rawBundle, clutterBatch)
        val rev = HermesPatcher.patch(rawBundle, clutterBatch.reversed())
        validateResult(rawBundle, fwd)
        validateResult(rawBundle, rev)
        assertEquals(fwd.appliedSites.size, rev.appliedSites.size)
    }

    @Test
    fun `StreakNudgeSilencer hardens getStreakConfig against server rollback while preserving frameSize and hideStreakCountersUi`() {
        val rawBundle = HbcTestFixtures.requireRealBundle()
        val origDoc = HbcDocument.parse(rawBundle)
        val streakNameId = origDoc.resolveStringIds(setOf("getStreakConfig")).getValue("getStreakConfig")
        origDoc.indexWantedFunctions(setOf(streakNameId))
        val origStreakMeta = origDoc.functionsNamed(streakNameId).single()

        val result = HermesPatcher.patch(
            rawBundle,
            HermesMutation.StreakNudgeSilencer(configKey = "streak_count", hideStreakCountersDefault = false),
        )
        validateResult(rawBundle, result)
        assertEquals(2, result.appliedSites.size)

        val patchedDoc = HbcDocument.parse(result.bytes)
        val patchedMeta = patchedDoc.readFunctionMeta(origStreakMeta.index)
        assertEquals(
            origStreakMeta.frameSize,
            patchedMeta.frameSize,
            "getStreakConfig contains a stack-top Construct in its Catch block so frameSize (${origStreakMeta.frameSize}) must stay unchanged.",
        )
        val code = patchedDoc.copySlice(patchedMeta.codeOffset, patchedMeta.codeSize)
        val sids = patchedDoc.resolveStringIds(
            setOf("widgetStreakVisibilitySettingEnabled", "calendarMinimumStreakVisualizationCount"),
        )
        val widgetKeyId = sids.getValue("widgetStreakVisibilitySettingEnabled")
        val calKeyId = sids.getValue("calendarMinimumStreakVisualizationCount")

        // Count LoadConstString occurrences of both keys: 1 in hideStreakCountersUi stub + 1 in post-parse server-rollback hardening.
        // Also verify the try-block hardening LoadConstString never writes into Catch-live registers r0 or r2.
        val catchTargetPc = HbcRelocator.readExceptionHandlers(patchedDoc, patchedMeta).single().third
        var widgetLoads = 0
        var calLoads = 0
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val sid = when (op) {
                HbcOpcodes.OP_LOAD_CONST_STRING -> HbcOpcodes.readU16Le(code, pos + 2)
                HbcOpcodes.OP_LOAD_CONST_STRING_LONG_INDEX -> HbcOpcodes.readI32Le(code, pos + 2)
                else -> -1
            }
            if (sid == widgetKeyId) {
                widgetLoads++
                if (pos < catchTargetPc) {
                    val dstReg = code[pos + 1].toInt() and 0xff
                    assertTrue(
                        dstReg !in setOf(0, 1, 2),
                        "getStreakConfig try-block hardening must not clobber Catch-live r0/r2 or return r1 (got r$dstReg at +$pos).",
                    )
                }
            }
            if (sid == calKeyId) {
                calLoads++
                if (pos < catchTargetPc) {
                    val dstReg = code[pos + 1].toInt() and 0xff
                    assertTrue(
                        dstReg !in setOf(0, 1, 2),
                        "getStreakConfig try-block hardening must not clobber Catch-live r0/r2 or return r1 (got r$dstReg at +$pos).",
                    )
                }
            }
            pos += HbcOpcodes.stepInstruction(code, pos, code.size)
        }
        assertTrue(
            widgetLoads >= 2 && calLoads >= 2,
            "Expected both hideStreakCountersUi suppression and server-rollback hardening LoadConstString writes " +
                "(widgetLoads=$widgetLoads, calLoads=$calLoads).",
        )
        assertHomeUnmodified(origDoc, patchedDoc, "StreakNudgeSilencer")

        // Verify StreakNudgeSilencer commutes FWD and REV with HideSettingsInviteBanner and CleanDmCopy.
        val combined = listOf(
            HermesMutation.StreakNudgeSilencer(configKey = "streak_count", hideStreakCountersDefault = false),
            HermesMutation.HideSettingsInviteBanner(configKey = "android_subscribe_gold_button_enabled"),
            HermesMutation.CleanDmCopy(antiUnsendConfigKey = "deletedMessageUids", badgeTextKey = "deletedAt"),
        )
        val fwd = HermesPatcher.patch(rawBundle, combined)
        val rev = HermesPatcher.patch(rawBundle, combined.reversed())
        validateResult(rawBundle, fwd)
        validateResult(rawBundle, rev)
        assertEquals(fwd.appliedSites.size, rev.appliedSites.size)
        assertEquals(
            fwd.appliedSites.map { it.functionIndex }.toSet(),
            rev.appliedSites.map { it.functionIndex }.toSet(),
        )
        assertEquals(
            origStreakMeta.frameSize,
            HbcDocument.parse(fwd.bytes).readFunctionMeta(origStreakMeta.index).frameSize,
            "FWD combined batch must preserve getStreakConfig stock frameSize.",
        )
        assertEquals(
            origStreakMeta.frameSize,
            HbcDocument.parse(rev.bytes).readFunctionMeta(origStreakMeta.index).frameSize,
            "REV combined batch must preserve getStreakConfig stock frameSize.",
        )
    }

    @Test
    fun `patch wirings include UnlockGroupsAndRollcall DEX rich notification hooks, CleanDmCopy, and HideSettingsInviteBanner`() {
        val patchesRoot = resolvePatchesMainRoot()

        val groupsSrc = File(patchesRoot, "locket/privacy/UnlockGroupsAndRollcallPatch.kt").readText()
        assertTrue(
            groupsSrc.contains("android_groups_rich_notifications_enabled"),
            "UnlockGroupsAndRollcallPatch must hook DEX android_groups_rich_notifications_enabled.",
        )
        assertTrue(
            groupsSrc.contains("android_rollcall_notifications_v2_enabled"),
            "UnlockGroupsAndRollcallPatch must hook DEX android_rollcall_notifications_v2_enabled.",
        )
        assertTrue(
            groupsSrc.contains("guardBooleanReturnEarly"),
            "UnlockGroupsAndRollcallPatch must guard DEX notification getters with guardBooleanReturnEarly.",
        )

        val antiUnsendSrc = File(patchesRoot, "locket/privacy/AntiUnsendPatch.kt").readText()
        assertTrue(
            antiUnsendSrc.contains("HermesMutation.CleanDmCopy"),
            "AntiUnsendPatch must wire HermesMutation.CleanDmCopy.",
        )

        val hideClutterSrc = File(patchesRoot, "locket/ui/HideUiClutterPatch.kt").readText()
        assertTrue(
            hideClutterSrc.contains("HermesMutation.HideSettingsInviteBanner"),
            "HideUiClutterPatch must wire HermesMutation.HideSettingsInviteBanner.",
        )
    }

    private fun resolvePatchesMainRoot(): File {
        val direct = File("src/main/kotlin/io/github/ryuuseiakira/locket/patches")
        if (direct.isDirectory) return direct
        val nested = File("patches/src/main/kotlin/io/github/ryuuseiakira/locket/patches")
        if (nested.isDirectory) return nested
        error("Could not locate patches/src/main/kotlin root from ${File(".").absolutePath}")
    }

    private fun validateResult(rawBundle: ByteArray, result: BatchPatchResult) {
        assertValidSha1Footer(result.bytes)
        val origDoc = HbcDocument.parse(rawBundle)
        val patchedDoc = HbcDocument.parse(result.bytes)
        assertEquals(origDoc.stringCount, patchedDoc.stringCount, "Mutations must add 0 new HBC strings.")
        for (fnIdx in result.appliedSites.map { it.functionIndex }.distinct()) {
            val meta = patchedDoc.readFunctionMeta(fnIdx)
            if (!meta.overflowed) {
                assertTrue(
                    meta.frameSize <= HbcDocument.MAX_SMALL_FRAME_SIZE,
                    "Small-header fn#$fnIdx exceeded MAX_SMALL_FRAME_SIZE: ${meta.frameSize}",
                )
            }
            val code = patchedDoc.copySlice(meta.codeOffset, meta.codeSize)
            val exc = HbcRelocator.readExceptionHandlers(patchedDoc, meta)
            HbcValidator.validateFunction(
                doc = patchedDoc,
                code = code,
                frameSize = meta.frameSize,
                highestReadCacheIndex = meta.highestReadCacheIndex,
                exceptionHandlers = exc,
            )
        }
    }

    private fun assertHomeUnmodified(origDoc: HbcDocument, patchedDoc: HbcDocument, label: String) {
        val homeId = origDoc.resolveStringIds(setOf("Home")).getValue("Home")
        origDoc.indexWantedFunctions(setOf(homeId))
        val homeFns = origDoc.functionsNamed(homeId)
        assertTrue(homeFns.isNotEmpty(), "Expected Home function(s) in bundle.")
        for (origHome in homeFns) {
            val afterHome = patchedDoc.readFunctionMeta(origHome.index)
            assertContentEquals(
                origDoc.copySlice(origHome.codeOffset, origHome.codeSize),
                patchedDoc.copySlice(afterHome.codeOffset, afterHome.codeSize),
                "$label must leave Home fn#${origHome.index} unmodified.",
            )
        }
    }
}
