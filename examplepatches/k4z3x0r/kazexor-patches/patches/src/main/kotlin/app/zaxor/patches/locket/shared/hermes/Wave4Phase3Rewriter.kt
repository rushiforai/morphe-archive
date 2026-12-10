/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave4Phase3Rewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Wave-4 Phase 3 Hermes rewriter (Streak & Nudge Silencer)

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.MAX_SMALL_FRAME_SIZE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.CALL2_OUTGOING_SLOTS
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_FALSE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE

/**
 * Hermes HBC v96 rewriter for Wave-4 Phase 3:
 * - [applyStreakNudgeSilencer]: unlocks Locket's built-in `NotificationPreferencesSheet` via
 *   `getAvailableNotificationSettings` (`fn#46749`) when `STREAK_NUDGE_SILENCER` is active, and
 *   suppresses streak counters via `getStreakConfig` (`fn#16960`) when `HIDE_STREAK_COUNTERS_UI`
 *   (`RNFBConfigModule["enableStreakRecord"]`) is enabled.
 */
internal object Wave4Phase3Rewriter {

    private const val HIDDEN_STREAK_THRESHOLD = 999_999

    // =========================================================================
    // STREAK & NUDGE SILENCER (UNLOCK NOTIFICATION PREFS SHEET + HIDE STREAK UI)
    // =========================================================================

    fun applyStreakNudgeSilencer(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.StreakNudgeSilencer,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(2)
        sites.addAll(patchAvailableNotificationSettings(doc, stringIds, mutation).sites)
        sites.addAll(patchGetStreakConfig(doc, stringIds, mutation).sites)
        return RelocationResult(sites)
    }

    /**
     * Unlocks Locket's built-in server-synced `NotificationPreferencesSheet` in Settings when
     * `STREAK_NUDGE_SILENCER` is active by returning all 5 Android notification toggles enabled
     * from `getAvailableNotificationSettings(uid)`.
     */
    private fun patchAvailableNotificationSettings(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.StreakNudgeSilencer,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getAvailableNotificationSettings",
            requiredStrings = listOf(
                "androidNotificationPreferences",
                "new_rollcall_posts",
                "live_activities",
                "rollcall_prompt",
            ),
        )
        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:notifPrefsSheet",
            minFrameSize = 6 + CALL2_OUTGOING_SLOTS,
        ) { asm, _ ->
            asm.newObject(3)
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 4)
            asm.loadConstOp(OP_LOAD_CONST_FALSE, 5)
            for (key in listOf("new_moments", "memory_moments", "rollcall_prompt", "new_rollcall_posts", "daily_reminder")) {
                asm.loadConstString(2, stringIds.getValue(key))
                asm.putByVal(3, 2, 4)
            }
            asm.loadConstString(2, stringIds.getValue("live_activities"))
            asm.putByVal(3, 2, 5)
            asm.ret(3)
        }
    }

    /**
     * Suppresses streak UI counters (`StatsFooter`, calendar streak flame, streak record fetch)
     * in `getStreakConfig()` when both `STREAK_NUDGE_SILENCER` and `HIDE_STREAK_COUNTERS_UI`
     * (`RNFBConfigModule["enableStreakRecord"]`) are enabled.
     */
    private fun patchGetStreakConfig(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.StreakNudgeSilencer,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "getStreakConfig",
            requiredStrings = listOf(
                "streak_config",
                "enabled",
                "enableStreakRecord",
                "minimumDisplayCount",
                "widgetStreakVisibilitySettingEnabled",
                "calendarMinimumStreakVisualizationCount",
            ),
        )
        val hideKeyId = stringIds.getValue(mutation.hideStreakCountersValueKey)
        return guardWithFallback(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = "${mutation.label}:streakConfig",
            minFrameSize = 6 + CALL2_OUTGOING_SLOTS,
        ) { asm, lblOrig ->
            RNFBConfigGuardRewriter.emitReadConfigValue(
                asm = asm,
                rConst = 1,
                rDst = 0,
                rTmp = 2,
                valueKeyId = hideKeyId,
            ) { dst ->
                asm.loadConstOp(if (mutation.hideStreakCountersDefault) OP_LOAD_CONST_TRUE else OP_LOAD_CONST_FALSE, dst)
            }
            asm.jmpFalse(0, lblOrig)

            asm.newObject(3)
            asm.loadConstOp(OP_LOAD_CONST_FALSE, 4)
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 5)

            asm.loadConstString(2, stringIds.getValue("enabled"))
            asm.putByVal(3, 2, 4)
            asm.loadConstString(2, stringIds.getValue("enableStreakRecord"))
            asm.putByVal(3, 2, 4)
            asm.loadConstString(2, stringIds.getValue("widgetStreakVisibilitySettingEnabled"))
            asm.putByVal(3, 2, 5)

            asm.loadConstInt(4, HIDDEN_STREAK_THRESHOLD)
            asm.loadConstString(2, stringIds.getValue("minimumDisplayCount"))
            asm.putByVal(3, 2, 4)
            asm.loadConstString(2, stringIds.getValue("calendarMinimumStreakVisualizationCount"))
            asm.putByVal(3, 2, 4)
            asm.ret(3)
        }
    }

    private fun guardWithFallback(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        orig: FunctionMeta,
        configKey: String,
        siteLabel: String,
        minFrameSize: Int,
        emitStub: (asm: HbcAssembler, lblOrig: HbcAssembler.Label) -> Unit,
    ): RelocationResult {
        require(!orig.overflowed) {
            "fn#${orig.index} ($siteLabel) unexpectedly uses overflowed header."
        }
        require((orig.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "fn#${orig.index} ($siteLabel) unexpectedly carries debug info."
        }
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val keyStrId = stringIds.getValue(configKey)
        val newFrameSize = maxOf(orig.frameSize, minFrameSize)
        require(newFrameSize <= MAX_SMALL_FRAME_SIZE) {
            "Guarded fn#${orig.index} ($siteLabel) frameSize ($newFrameSize) exceeds SmallFuncHeader max."
        }

        val baseCache = maxOf(orig.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(origCode)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = origCode.size + 320)
        val lblStub = asm.createLabel("stub")
        val lblOrig = asm.createLabel("orig")

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = 0,
            r1 = 1,
            r2 = 2,
            configKeyId = keyStrId,
            onTrue = lblStub,
            onFalse = lblOrig,
        )

        asm.bind(lblOrig)
        val prefixLen = asm.pc
        asm.emitRaw(origCode)

        asm.bind(lblStub)
        emitStub(asm, lblOrig)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = orig,
            newCode = asm.finish(),
            newFrameSize = newFrameSize,
            newHighestReadCacheIndex = maxOf(orig.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = siteLabel,
            exceptionHandlerDelta = prefixLen,
        )
    }
}
