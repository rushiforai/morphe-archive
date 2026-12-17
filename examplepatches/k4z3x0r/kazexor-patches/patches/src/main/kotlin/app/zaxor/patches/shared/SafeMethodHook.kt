/*
 * KazeXor Patches — Copyright (C) 2026 k4z3x0r (https://github.com/k4z3x0r/kazexor-patches)
 * SPDX-License-Identifier: GPL-3.0-or-later
 *
 * Subject to GPL-3.0 Section 7(b) & 7(c) additional terms in NOTICE:
 * Any redistribution, fork, or derivative work MUST preserve this notice
 * and visibly credit https://github.com/k4z3x0r/kazexor-patches.
 */
// patches/src/main/kotlin/app/zaxor/patches/shared/SafeMethodHook.kt
// Kotlin / Morphe Patcher 2.7 / ART VerifyError-proof & SuperNotCalledException-proof bytecode injection helpers

package app.zaxor.patches.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Total Dalvik parameter register slots occupied by [this] method (including implicit `p0 = this`
 * for non-static methods and 2 slots for `J`/`D` wide parameters).
 */
internal fun Method.parameterRegisterSlotCount(): Int {
    var count = if (AccessFlags.STATIC.isSet(accessFlags)) 0 else 1
    for (t in parameterTypes) {
        val s = t.toString()
        count += if (s == "J" || s == "D") 2 else 1
    }
    return count
}

/**
 * Number of pure non-parameter local scratch registers (`v0 .. v(locals - 1)`) allocated in [this] method.
 * When this returns `0`, `v0` aliases `p0` (or does not exist on 0-arg static methods), so writing
 * `move-result v0` or `const-string v0` would corrupt `p0` and trigger an ART `VerifyError`.
 */
internal fun Method.availableLocalScratchRegisters(): Int {
    val impl = implementation ?: return 0
    return (impl.registerCount - parameterRegisterSlotCount()).coerceAtLeast(0)
}

/**
 * Returns `true` if parameter slot [paramSlot] (`0` = `p0`) is never overwritten in instructions `[0, limitIndex)`.
 */
internal fun MutableMethod.isParamIntactBefore(paramSlot: Int, limitIndex: Int): Boolean {
    val impl = implementation ?: return false
    val paramRegs = parameterRegisterSlotCount()
    if (paramSlot < 0 || paramSlot >= paramRegs) return false
    val targetReg = impl.registerCount - paramRegs + paramSlot
    val insns = impl.instructions.toList()
    val end = limitIndex.coerceIn(0, insns.size)
    for (i in 0 until end) {
        val ins = insns[i]
        if (ins is OneRegisterInstruction) {
            if (ins.opcode.setsRegister() && ins.registerA == targetReg) return false
            if (ins.opcode.setsWideRegister() && (ins.registerA == targetReg || ins.registerA + 1 == targetReg)) {
                return false
            }
        }
    }
    return true
}

/**
 * Finds a pure local scratch register `0 <= r <= maxReg` (`r < firstParamReg`) that is completely
 * unwritten across instructions `[0, limitIndex)`, or `-1` if no untouched local register exists.
 */
internal fun MutableMethod.findUntouchedLocalRegisterBefore(limitIndex: Int, maxReg: Int = 15): Int {
    val impl = implementation ?: return -1
    val locals = availableLocalScratchRegisters()
    if (locals <= 0) return -1
    val candidateCap = minOf(locals - 1, maxReg)
    if (candidateCap < 0) return -1
    val insns = impl.instructions.toList()
    val end = limitIndex.coerceIn(0, insns.size)
    val touched = BooleanArray(candidateCap + 1)
    for (i in 0 until end) {
        val ins = insns[i]
        if (ins is OneRegisterInstruction) {
            val r = ins.registerA
            if (ins.opcode.setsRegister() && r in 0..candidateCap) {
                touched[r] = true
            } else if (ins.opcode.setsWideRegister()) {
                if (r in 0..candidateCap) touched[r] = true
                if ((r + 1) in 0..candidateCap) touched[r + 1] = true
            }
        }
    }
    for (r in 0..candidateCap) {
        if (!touched[r]) return r
    }
    return -1
}

/**
 * Safely marks a feature ID applied inside `Application.onCreate()` / `attachBaseContext()` at
 * method entry (index `0`, before `onApplicationCreate` or right at entry where `v0` is guaranteed
 * uninitialized across all control-flow & exception paths) when `availableLocalScratchRegisters() >= 1`.
 */
internal fun MutableMethod.injectSafeFeatureMarkerAtEntry(
    hooksClass: String,
    markMethodName: String,
    featureId: String,
): Boolean {
    val impl = implementation ?: return false
    if (availableLocalScratchRegisters() < 1) return false
    val markerToken = "\"$featureId\""
    if (impl.instructions.any { it.toString().contains(markerToken) }) return true
    addInstructions(
        0,
        """
            const-string v0, "$featureId"
            invoke-static {v0}, $hooksClass->$markMethodName(Ljava/lang/String;)V
        """.trimIndent(),
    )
    return true
}

/**
 * Safely injects an early-return boolean guard at index `0` of a `V` (void) method ONLY when the
 * method has at least `1` non-parameter local register (`v0` does not alias `p0`).
 */
internal fun MutableMethod.injectSafeVoidGuardAtEntry(
    hooksClass: String,
    guardMethodName: String,
    labelName: String,
): Boolean {
    val impl = implementation ?: return false
    if (returnType != "V" || availableLocalScratchRegisters() < 1) return false
    if (impl.instructions.any { it.toString().contains("$hooksClass->$guardMethodName(") }) return true
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $hooksClass->$guardMethodName()Z
            move-result v0
            if-eqz v0, :$labelName
            return-void
            :$labelName
            nop
        """.trimIndent(),
    )
    return true
}

/**
 * Safely injects an early-return boolean override at index `0` of a `Z` (boolean) method ONLY when
 * the method has at least `1` non-parameter local register (`v0` does not alias `p0`).
 */
internal fun MutableMethod.injectSafeBooleanOverrideAtEntry(
    hooksClass: String,
    guardMethodName: String,
    overrideReturn: Boolean,
    labelName: String,
): Boolean {
    val impl = implementation ?: return false
    if (returnType != "Z" || availableLocalScratchRegisters() < 1) return false
    if (impl.instructions.any { it.toString().contains("$hooksClass->$guardMethodName(") }) return true
    val literal = if (overrideReturn) "0x1" else "0x0"
    addInstructionsWithLabels(
        0,
        """
            invoke-static {}, $hooksClass->$guardMethodName()Z
            move-result v0
            if-eqz v0, :$labelName
            const/4 v0, $literal
            return v0
            :$labelName
            nop
        """.trimIndent(),
    )
    return true
}

/**
 * Safely injects an `Activity.onCreate(Bundle)` interceptor IMMEDIATELY AFTER `super.onCreate(Bundle)`
 * (`invoke-super ...->onCreate(Landroid/os/Bundle;)V`) so Android's `Activity.mCalled` contract is
 * satisfied (`0%` risk of `android.util.SuperNotCalledException`) and verifies an untouched local
 * scratch register exists at `superIdx + 1` (`0%` risk of ART `VerifyError`).
 *
 * If `onCreate(Bundle)` has `0` untouched local registers at `superIdx + 1` and [fallbackVoidMethodName]
 * is provided, injects a 0-scratch-register `invoke-static/range {p0 .. p0}` call instead.
 */
internal fun MutableMethod.injectSafePostSuperOnCreateInterceptor(
    hooksClass: String,
    interceptorMethodName: String,
    labelName: String,
    fallbackVoidMethodName: String? = null,
): Boolean {
    val impl = implementation ?: return false
    val insns = impl.instructions.toList()
    if (insns.any { it.toString().contains("$hooksClass->$interceptorMethodName(") }) return true

    val superIdx = insns.indexOfFirst { ins ->
        (ins.opcode == Opcode.INVOKE_SUPER || ins.opcode == Opcode.INVOKE_SUPER_RANGE) &&
            ((ins as? ReferenceInstruction)?.reference as? MethodReference)?.let { ref ->
                ref.name == "onCreate" &&
                    ref.returnType == "V" &&
                    ref.parameterTypes.size == 1 &&
                    ref.parameterTypes[0].toString() == "Landroid/os/Bundle;"
            } == true
    }
    if (superIdx < 0) return false
    val injectIdx = superIdx + 1
    if (!isParamIntactBefore(0, injectIdx)) return false

    val scratchReg = findUntouchedLocalRegisterBefore(injectIdx, maxReg = 15)
    if (scratchReg >= 0) {
        addInstructionsWithLabels(
            injectIdx,
            """
                invoke-static/range {p0 .. p0}, $hooksClass->$interceptorMethodName(Landroid/app/Activity;)Z
                move-result v$scratchReg
                if-eqz v$scratchReg, :$labelName
                return-void
                :$labelName
                nop
            """.trimIndent(),
        )
        return true
    }

    if (fallbackVoidMethodName != null) {
        addInstructions(
            injectIdx,
            "invoke-static/range {p0 .. p0}, $hooksClass->$fallbackVoidMethodName(Landroid/app/Activity;)V",
        )
        return true
    }
    return false
}

/**
 * Safely registers [featureId] before `onApplicationCreate` executes:
 * 1. Prefers injecting at index `0` of [appClass]`->onCreate()` (or `attachBaseContext`) when at
 *    least `1` non-parameter local scratch register exists (`v0` never aliases `p0`).
 * 2. Falls back to injecting at index `0` of [hooksClass]`-><clinit>()` inside the merged KazeXor
 *    extension DEX when the host `Application.onCreate()` has `0` local scratch registers.
 */
internal fun injectSafeFeatureMarker(
    appClass: String,
    hooksClass: String,
    markMethodName: String,
    featureId: String,
): Boolean {
    val appCls = mutableClassDefByOrNull(appClass)
    val appEntry = appCls?.methods?.firstOrNull {
        it.name == "onCreate" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: appCls?.methods?.firstOrNull {
        it.name == "attachBaseContext" && it.returnType == "V" && it.implementation != null
    }
    if (appEntry != null && appEntry.injectSafeFeatureMarkerAtEntry(hooksClass, markMethodName, featureId)) {
        return true
    }
    val hooksCls = mutableClassDefByOrNull(hooksClass) ?: return false
    val clinit = hooksCls.methods.firstOrNull {
        it.name == "<clinit>" && it.parameterTypes.isEmpty() && it.returnType == "V" && it.implementation != null
    } ?: return false
    return clinit.injectSafeFeatureMarkerAtEntry(hooksClass, markMethodName, featureId)
}
