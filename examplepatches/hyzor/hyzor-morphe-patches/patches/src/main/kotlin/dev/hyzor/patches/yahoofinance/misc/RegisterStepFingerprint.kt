/*
 * Ported from semicoloncolonel/mobile-enhancement-patches
 * (https://github.com/semicoloncolonel/mobile-enhancement-patches), GPL-3.0.
 */

package dev.hyzor.patches.yahoofinance.misc

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import dev.hyzor.patches.yahoofinance.shared.Constants.ARBITER
import dev.hyzor.patches.yahoofinance.shared.Constants.STEP

/**
 * The arbiter's `register` method: it takes a prompt step and puts it into the arbiter's map.
 * R8 renames the method (m in 26.23.0, o in 26.24.0), so the anchor is the parameter type plus
 * the `Map.put` call.
 */
internal object RegisterStepFingerprint : Fingerprint(
    definingClass = ARBITER,
    parameters = listOf(STEP),
    returnType = "V",
    custom = { method, _ ->
        method.implementation?.instructions?.any {
            it.opcode == Opcode.INVOKE_INTERFACE &&
                ((it as ReferenceInstruction).reference as MethodReference).let { reference ->
                    reference.definingClass == "Ljava/util/Map;" && reference.name == "put"
                }
        } == true
    },
)
