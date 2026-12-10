/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/shared/ReturnHookSafety.kt
// Shared D8/R8 parameter-register clobber verifier preventing Issue #22-class ART VerifyError bugs.

package app.zaxor.patches.shared

import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Verifies that parameter register [paramSlot] (e.g. `0` for `p0`, `1` for `p1`) is never
 * overwritten by any narrow or wide write instruction inside this method's body.
 *
 * When D8/R8 reuses a parameter register for a local temporary (e.g. turning `p0` from a reference
 * into an `int` before `RETURN_VOID`), injecting `invoke-static { p0 }` at a return site causes
 * ART `dex2oat` to reject the entire class with a hard `VerifyError`.
 */
internal fun MutableMethod.isParamIntact(paramSlot: Int): Boolean {
    val impl = implementation ?: return false
    var paramRegs = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (t in parameterTypes) {
        paramRegs += if (t == "J" || t == "D") 2 else 1
    }
    if (paramSlot < 0 || paramSlot >= paramRegs) return false
    val targetReg = impl.registerCount - paramRegs + paramSlot
    return impl.instructions.none { ins ->
        ins is OneRegisterInstruction && (
            (ins.opcode.setsRegister() && ins.registerA == targetReg) ||
                (ins.opcode.setsWideRegister() && ins.registerA + 1 == targetReg)
            )
    }
}
