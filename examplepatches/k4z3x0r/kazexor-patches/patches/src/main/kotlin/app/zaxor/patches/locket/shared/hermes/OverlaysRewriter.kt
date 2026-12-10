/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/locket/shared/hermes/OverlaysRewriter.kt
// Kotlin / Morphe Patcher (JVM 11, Android API 26) / Unlock all camera caption overlays & bypass time/date locks

package app.zaxor.patches.locket.shared.hermes

import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID_LONG
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_GET_BY_ID_SHORT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_CONST_TRUE
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT
import app.zaxor.patches.locket.shared.hermes.HbcOpcodes.OP_LOAD_FROM_ENVIRONMENT_L

/**
 * Unlocks all supported local caption overlays (Music, Weather, Location, Review, Streak, Time,
 * Standard) and removes date/clock-window restrictions on remote decorative overlays (`Good morning`,
 * `Goodnight`, `Party Time!`, `OOTD`, `Miss you`, seasonal items) inside `useOverlays -> isItemEnabled`.
 */
internal object OverlaysRewriter {

    fun applyUnlockAllCaptionOverlays(
        doc: HbcDocument,
        stringIds: Map<String, Int>,
        mutation: HermesMutation.UnlockAllCaptionOverlays,
    ): RelocationResult {
        val orig = RNFBConfigGuardRewriter.findUniqueTarget(
            doc = doc,
            stringIds = stringIds,
            functionName = "isItemEnabled",
            requiredStrings = listOf("parseAndroidOverlayItemsEnabled", "dailyStartHour", "local"),
        )
        val origCode = doc.copySlice(orig.codeOffset, orig.codeSize)
        val sourceId = stringIds.getValue("source")
        val localId = stringIds.getValue("local")
        val captionId = stringIds.getValue("caption")
        val typeId = stringIds.getValue("type")
        val hasId = stringIds.getValue("has")

        // Dynamically locate the closure env slot holding `supportedLocalTypes` (Set<LocalCaptionType>):
        // `LoadFromEnvironment rX, rEnv, slot` immediately followed by `GetById* ..., "has"`.
        val supportedTypesSlot = findSupportedLocalTypesEnvSlot(origCode, hasId)

        return RNFBConfigGuardRewriter.guardFunctionBody(
            doc = doc,
            stringIds = stringIds,
            orig = orig,
            configKey = mutation.configKey,
            siteLabel = mutation.label,
        ) { asm ->
            val lblLocal = asm.createLabel("localOverlay")

            asm.loadParam(0, 1) // r0 = item
            asm.getById(1, 0, sourceId) // r1 = item.source
            asm.loadConstString(2, localId) // r2 = "local"
            asm.jStrictEqual(1, 2, lblLocal)

            // Remote decorative overlay: unlock unconditionally regardless of startAt/dailyStartHour.
            asm.loadConstOp(OP_LOAD_CONST_TRUE, 0)
            asm.ret(0)

            // Local overlay: verify client supports item.caption.type via closure's supportedLocalTypes Set.
            asm.bind(lblLocal)
            asm.getEnvironment(1, 0)
            asm.loadFromEnv(2, 1, supportedTypesSlot) // r2 = supportedLocalTypes
            asm.getById(1, 2, hasId) // r1 = supportedLocalTypes.has
            asm.getById(0, 0, captionId) // r0 = item.caption
            asm.getById(0, 0, typeId) // r0 = item.caption.type
            asm.call2(dst = 0, callee = 1, thisArg = 2, arg0 = 0)
            asm.ret(0)
        }
    }

    private fun findSupportedLocalTypesEnvSlot(code: ByteArray, hasId: Int): Int {
        var foundSlot = -1
        var pos = 0
        while (pos < code.size) {
            val op = code[pos]
            val step = HbcOpcodes.stepInstruction(code, pos, code.size)
            val slot = when (op) {
                OP_LOAD_FROM_ENVIRONMENT -> code[pos + 3].toInt() and 0xff
                OP_LOAD_FROM_ENVIRONMENT_L -> HbcOpcodes.readU16Le(code, pos + 3)
                else -> -1
            }
            if (slot >= 0) {
                val nextPos = pos + step
                if (nextPos < code.size) {
                    val nextOp = code[nextPos]
                    val isGetById = nextOp == OP_GET_BY_ID_SHORT ||
                        nextOp == OP_GET_BY_ID ||
                        nextOp == OP_GET_BY_ID_LONG
                    if (isGetById && HbcDecoder.extractStringId(code, nextPos, code.size) == hasId) {
                        require(foundSlot < 0) {
                            "Ambiguous supportedLocalTypes.has environment slot in isItemEnabled."
                        }
                        foundSlot = slot
                    }
                }
            }
            pos += step
        }
        require(foundSlot >= 0) {
            "Could not locate supportedLocalTypes.has environment slot in isItemEnabled."
        }
        return foundSlot
    }
}
