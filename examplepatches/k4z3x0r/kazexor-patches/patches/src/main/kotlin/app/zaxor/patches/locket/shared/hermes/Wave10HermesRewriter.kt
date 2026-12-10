/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/Wave10HermesRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Dynamic HBC v96 rewriters for Wave 10 hidden native unlocks

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcDocument.Companion.FLAG_HAS_DEBUG_INFO
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_FALSE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_FALSE_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_JMP_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_STRICT_EQ

/**
 * Dynamic, zero-hardcoded-offset Hermes HBC v96 rewriters for Wave 10:
 * - [applyUnlockCameraDebugOverlay]: injects an RNFBConfig-guarded trampoline into Locket's
 *   `useCameraDebugOverlayEnabled()` hook so enabling `camera_debug_overlay_enabled` unlocks the
 *   hidden VisionCamera 5 `CameraDeviceDebugOverlay` without altering `{ enabled, telemetryEnabled, setEnabled }`.
 * - [applyUnlockGroupsAndRollcall]: guards Locket's 6 Groups & Rollcall Remote Config getters
 *   (`groupsFeatureMode`, `groupsUserLimit`, `androidRollcallEnabled`,
 *   `androidRollcallNotificationsV2Enabled`, `androidPrivacyChoicesSettingEnabled`,
 *   `androidUploadFailureNotificationEnabled`) behind `RNFBConfigModule`.
 */
internal object Wave10HermesRewriter {

    /**
     * Dynamically locates `useCameraDebugOverlayEnabled`'s `isBeta === true && mmkvEnabled === true`
     * boolean merge point and injects a compact RNFBConfig-guarded trampoline (redirecting the
     * short-circuit `JmpFalse` into the trampoline too) so `enabled` becomes `true` whenever the
     * user turns on the VisionCamera 5 debug overlay option in Settings.
     */
    fun applyUnlockCameraDebugOverlay(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockCameraDebugOverlay,
    ): RelocationResult {
        val targetRef = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "useCameraDebugOverlayEnabled",
            requiredStrings = listOf("CAMERA_DEBUG_OVERLAY_ENABLED_KEY", "expoConfig", "extra", "isBeta"),
        )
        val fn = doc.readFunctionMeta(targetRef.index)
        require(!fn.overflowed && (fn.flags and FLAG_HAS_DEBUG_INFO) == 0) {
            "useCameraDebugOverlayEnabled fn#${fn.index} uses unsupported header/debug flags."
        }

        val origCode = doc.copySlice(fn.codeOffset, fn.codeSize)
        val excHandlers = HbcRelocator.readExceptionHandlers(doc, fn)
        val isBetaId = stringIds.getValue("isBeta")
        val configKeyId = stringIds.getValue(mutation.configKey)

        // 1. Dynamically locate `GetById* rBeta, obj, "isBeta"`.
        var isBetaPc = -1
        var isBetaNextPc = -1
        var rBeta = -1
        var isBetaMatches = 0
        var pos = 0
        while (pos < origCode.size) {
            val step = HbcOpcodes.stepInstruction(origCode, pos, origCode.size)
            val get = HbcDecoder.decodeGetById(origCode, pos)
            if (get != null && get.stringId == isBetaId) {
                isBetaMatches++
                isBetaPc = pos
                isBetaNextPc = pos + step
                rBeta = get.dstReg
            }
            pos += step
        }
        require(isBetaMatches == 1 && isBetaPc >= 0 && rBeta >= 0) {
            "Expected 1 GetById('isBeta') in useCameraDebugOverlayEnabled fn#${fn.index}, found $isBetaMatches."
        }

        // 2. Scan forward up to 4 instructions for `StrictEq rEnabled, rBeta, rTrue` followed by `JmpFalse[Long] target, rEnabled`.
        var scanPos = isBetaNextPc
        var scanned = 0
        var strictEqPc = -1
        var rEnabled = -1
        while (scanPos < origCode.size && scanned < 4) {
            val step = HbcOpcodes.stepInstruction(origCode, scanPos, origCode.size)
            if (origCode[scanPos] == OP_STRICT_EQ && step == 4) {
                val dst = origCode[scanPos + 1].toInt() and 0xFF
                val lhs = origCode[scanPos + 2].toInt() and 0xFF
                val rhs = origCode[scanPos + 3].toInt() and 0xFF
                if (lhs == rBeta || rhs == rBeta) {
                    strictEqPc = scanPos
                    rEnabled = dst
                    break
                }
            }
            scanPos += step
            scanned++
        }
        require(strictEqPc >= 0 && rEnabled >= 0) {
            "Could not locate StrictEq(rBeta, true) after isBeta in useCameraDebugOverlayEnabled fn#${fn.index}."
        }

        val jmpFalsePc = strictEqPc + 4
        require(jmpFalsePc < origCode.size) {
            "Unexpected end of bytecode after StrictEq in useCameraDebugOverlayEnabled fn#${fn.index}."
        }
        val jmpOp = origCode[jmpFalsePc]
        val jmpMatch = HbcDecoder.decodeJump(origCode, jmpFalsePc, origCode.size)
        require(
            (jmpOp == OP_JMP_FALSE || jmpOp == OP_JMP_FALSE_LONG) && jmpMatch != null,
        ) {
            "Expected JmpFalse[Long] immediately after StrictEq in useCameraDebugOverlayEnabled fn#${fn.index}."
        }
        val jmpCondReg = if (jmpOp == OP_JMP_FALSE) {
            origCode[jmpFalsePc + 2].toInt() and 0xFF
        } else {
            origCode[jmpFalsePc + 5].toInt() and 0xFF
        }
        require(jmpCondReg == rEnabled) {
            "Expected JmpFalse condition register r$rEnabled, got r$jmpCondReg in useCameraDebugOverlayEnabled fn#${fn.index}."
        }

        val mergePc = jmpMatch.targetRelPc
        require(mergePc > jmpFalsePc && mergePc < origCode.size) {
            "Invalid merge PC +$mergePc in useCameraDebugOverlayEnabled fn#${fn.index}."
        }

        val (s0, s1, s2) = MomentSaveShareRewriter.findDeadLowRegisters(
            code = origCode,
            atPc = mergePc,
            frameSize = fn.frameSize,
            exclude = setOf(rEnabled),
            count = 3,
            exceptionHandlers = excHandlers,
        )

        // Redirect jumps targeting mergePc (specifically the isBeta JmpFalse) into the trampoline
        // so BOTH non-beta and beta paths honor RNFBConfigModule["camera_debug_overlay_enabled"].
        val jumpStub = byteArrayOf(OP_JMP_LONG, 0, 0, 0, 0)
        val insertion = HbcRelocator.insertAndAdjustJumpsWithMap(
            origCode = origCode,
            insertOff = mergePc,
            insertedBlock = jumpStub,
            label = "${mutation.label}:useCameraDebugOverlayEnabled",
            redirectTargetsAtInsertOff = true,
        )
        val body = insertion.code
        val stubOff = insertion.insertedAtPc
        val trampolineOff = body.size
        HbcOpcodes.writeU32Le(body, stubOff + 1, (trampolineOff - stubOff).toLong() and 0xFFFFFFFFL)
        val resumePc = insertion.origToNewPc.getValue(mergePc)

        val baseCache = maxOf(fn.highestReadCacheIndex, HbcDecoder.maxUsedReadCacheIndex(body)) + 1
        val asm = HbcAssembler(doc, initialReadCacheIndex = baseCache, initialCapacity = body.size + 180)
        asm.emitRaw(body)

        val lblForceTrue = asm.createLabel("camDbgForceTrue")
        val lblResume = asm.createLabel("camDbgResume")

        // Fast skip if already true (stock beta + MMKV enabled).
        asm.jmpTrue(rEnabled, lblResume)

        RNFBConfigGuardRewriter.emitCachedConfigCheck(
            asm = asm,
            doc = doc,
            stringIds = stringIds,
            r0 = s0,
            r1 = s1,
            r2 = s2,
            configKeyId = configKeyId,
            onTrue = lblForceTrue,
            onFalse = lblResume,
        )

        asm.bind(lblForceTrue)
        asm.loadConstOp(OP_LOAD_CONST_TRUE, rEnabled)

        asm.bind(lblResume)
        val backOff = asm.pc
        asm.emitByte(OP_JMP_LONG)
        asm.emitI32Le(resumePc - backOff)

        return HbcRelocator.relocateSmallFunction(
            doc = doc,
            orig = fn,
            newCode = asm.finish(),
            newFrameSize = fn.frameSize,
            newHighestReadCacheIndex = maxOf(fn.highestReadCacheIndex, asm.highestReadCacheIndex),
            siteLabel = "${mutation.label}:useCameraDebugOverlayEnabled",
            exceptionHandlerMap = insertion.origToNewPc,
        )
    }

    /**
     * Guards Locket's 6 Groups & Rollcall Remote Config feature-flag getters behind
     * `RNFBConfigModule[mutation.configKey]` (and reads the dynamic group member cap from
     * `RNFBConfigModule[mutation.groupsLimitValueKey]` with fallback [mutation.defaultGroupsUserLimit]).
     */
    fun applyUnlockGroupsAndRollcall(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockGroupsAndRollcall,
    ): RelocationResult {
        val sites = ArrayList<AppliedSite>(6)
        val enabledStrId = stringIds.getValue("enabled")

        // 1. groupsFeatureMode() -> "enabled" (unlocks both group chat sync AND group creation).
        val groupsModeOrig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "groupsFeatureMode",
            requiredStrings = listOf("groups_feature_mode", "enabled"),
        )
        sites.addAll(
            RNFBConfigGuardRewriter.guardFunctionBody(
                doc = doc,
                stringIds = stringIds,
                orig = groupsModeOrig,
                configKey = mutation.configKey,
                siteLabel = "${mutation.label}:groupsFeatureMode",
            ) { asm ->
                asm.loadConstString(0, enabledStrId)
                asm.ret(0)
            }.sites,
        )

        // 2. groupsUserLimit() -> configured cap (default 30, configurable 10..100).
        sites.addAll(
            RNFBConfigGuardRewriter.applyGuardIntWithRNFBConfig(
                doc = doc,
                stringIds = stringIds,
                mutation = HermesMutation.GuardIntWithRNFBConfig(
                    functionName = "groupsUserLimit",
                    configKey = mutation.configKey,
                    intValue = mutation.defaultGroupsUserLimit,
                    requiredStrings = listOf("groups_user_limit"),
                    valueKey = mutation.groupsLimitValueKey,
                ),
            ).sites,
        )

        // 3–6. Rollcall, Rollcall V2 notifications, Privacy Choices & Upload Failure Notification flags -> true.
        val boolTargets = listOf(
            "androidRollcallEnabled" to "android_rollcall_enabled",
            "androidRollcallNotificationsV2Enabled" to "android_rollcall_notifications_v2_enabled",
            "androidPrivacyChoicesSettingEnabled" to "android_privacy_choices_setting_enabled",
            "androidUploadFailureNotificationEnabled" to "android_upload_failure_notification_enabled",
        )
        for ((fnName, reqStr) in boolTargets) {
            sites.addAll(
                RNFBConfigGuardRewriter.applyGuardWithRNFBConfig(
                    doc = doc,
                    stringIds = stringIds,
                    mutation = HermesMutation.GuardWithRNFBConfig(
                        functionName = fnName,
                        configKey = mutation.configKey,
                        stubReturnOpcode = OP_LOAD_CONST_TRUE,
                        requiredStrings = listOf(reqStr),
                    ),
                ).sites,
            )
        }

        return RelocationResult(sites)
    }
}
