package app.bigyank.patches.shealth

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.findMutableMethodOf
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import com.android.tools.smali.dexlib2.iface.reference.TypeReference

/**
 * Shared scan and stub helpers for the shealth patches.
 *
 * Stubs are written with the patcher's `returnEarly`, which inserts the return
 * at index 0 of the method: the original body stays as dead code and every try
 * block keeps covering its original range, so there is no stale try/catch
 * handling to do (the v1.0.4 VerifyError class of bug is impossible here).
 */

/** What a content-scanned stub returns. */
internal enum class StubReturn { ZERO, NULL, VOID }

// ── Fingerprint stubs ────────────────────────────────────────────────────────

/**
 * Return the zero of the method's own type: `false` for `Z`, `0` for `I`
 * (`checkWarrantyBit` and friends are int-valued). `returnEarly` type-checks,
 * so a boolean cannot stand in for an int.
 */
internal fun Fingerprint.returnZero() = method.returnZero()

/** For methods returning an object (or a String code) — always return null. */
internal fun Fingerprint.returnNull() = method.returnEarly(null)

/**
 * Stub when the fingerprint resolves. The *lookup* may miss (per-version
 * layouts) and that is tolerated; a stub failure on a resolved method is not —
 * it would silently skip a gate.
 */
internal fun Fingerprint.returnZeroIfPresent() {
    methodOrNull?.returnZero()
}

internal fun Fingerprint.returnNullIfPresent() {
    methodOrNull?.returnEarly(null)
}

private fun MutableMethod.returnZero() {
    when (returnType) {
        "Z" -> returnEarly(false)
        "I" -> returnEarly(0)
        else -> throw PatchException("$definingClass->$name returns $returnType; only Z and I can be zeroed")
    }
}

// ── Content-scan stubs ───────────────────────────────────────────────────────

/**
 * Scan every class passing [classGate] with [match] (class-level gate, cheap —
 * runs before any body is touched) and stub each method for which [match]
 * returns a [StubReturn]. Classes without hits are never made mutable.
 */
internal fun stubMatches(
    classGate: (ClassDef) -> Boolean,
    match: (ClassDef, Method) -> StubReturn?,
) {
    classDefForEach { classDef ->
        if (!classGate(classDef)) return@classDefForEach
        val stubs = classDef.methods.mapNotNull { method -> match(classDef, method)?.let { method to it } }
        if (stubs.isEmpty()) return@classDefForEach

        val mutableClass = mutableClassDefBy(classDef)
        stubs.forEach { (method, value) ->
            val mutableMethod = mutableClass.findMutableMethodOf(method)
            when (value) {
                StubReturn.ZERO -> mutableMethod.returnZero()
                StubReturn.NULL -> mutableMethod.returnEarly(null)
                StubReturn.VOID -> mutableMethod.returnEarly()
            }
        }
    }
}

// ── Instruction inspection (shared by the scan heuristics) ───────────────────

internal fun Method.stringConstants(): Set<String> {
    val impl = implementation ?: return emptySet()
    return impl.instructions.mapNotNull { instruction ->
        when (instruction.opcode) {
            Opcode.CONST_STRING, Opcode.CONST_STRING_JUMBO ->
                (instruction as ReferenceInstruction).reference as? StringReference
            else -> null
        }?.string
    }.toSet()
}

internal fun Method.referencesType(typeSuffix: String): Boolean {
    val impl = implementation ?: return false
    return impl.instructions.any { instruction ->
        if (instruction.opcode != Opcode.CONST_CLASS) return@any false
        val ref = (instruction as ReferenceInstruction).reference as? TypeReference ?: return@any false
        ref.type.contains(typeSuffix)
    }
}

internal fun Method.referencesMethod(definingClassSuffix: String, name: String): Boolean {
    val impl = implementation ?: return false
    return impl.instructions.any { instruction ->
        val opcode = instruction.opcode
        if (opcode != Opcode.INVOKE_STATIC &&
            opcode != Opcode.INVOKE_VIRTUAL &&
            opcode != Opcode.INVOKE_DIRECT &&
            opcode != Opcode.INVOKE_INTERFACE
        ) {
            return@any false
        }
        val ref = (instruction as ReferenceInstruction).reference as? MethodReference ?: return@any false
        ref.name == name && ref.definingClass.contains(definingClassSuffix)
    }
}

internal fun Method.usesOpcode(opcode: Opcode): Boolean {
    val impl = implementation ?: return false
    return impl.instructions.any { it.opcode == opcode }
}
