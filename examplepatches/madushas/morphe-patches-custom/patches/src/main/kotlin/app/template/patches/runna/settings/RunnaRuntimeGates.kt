package app.template.patches.runna.settings

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefByOrNull
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal const val RUNNA_HOOKS = "Lapp/template/extension/runna/RunnaHooks;"
internal const val RUNNA_STATUS = "Lapp/template/extension/runna/RunnaSettingsStatus;"

/** Dex register slots a parameter list occupies (wide J/D take two). */
internal fun registerSlots(parameterTypes: List<String>): Int =
    parameterTypes.sumOf { if (it == "J" || it == "D") 2 else 1 }

/**
 * The Promise parameter register of an instance-method bridge: p0 is the receiver,
 * so the last declared parameter sits at pN with N = parameter count. (Only valid
 * for parameter lists without wide J/D entries before the promise — true for every
 * bridge gated so far.)
 */
internal fun promiseRegister(parameterTypes: List<String>): String = "p${parameterTypes.size}"

/**
 * Wraps a bridge/SDK method with a runtime boolean gate, hushgram-style.
 *
 * The original body is RENAMED (never touched — its registers, types and try-blocks
 * stay byte-identical) and a fresh wrapper method takes the original name:
 *
 *   invoke-static {}, <hook>          // switch on?
 *   move-result v0
 *   if-eqz v0, :morphe_gate_orig      // no → original body runs unchanged
 *   <returnBlock>                     // yes → stub return
 *   :morphe_gate_orig
 *   invoke-.../range {p0 .. pN}, <class>-><name>$morphe(<params>)<return>
 *   move-result[-object|-wide] vX     // non-void only
 *   return[-object|-wide] vX
 *
 * Works for instance AND static methods, public AND private (the delegate uses the
 * opcode the original access flags demand). Why a wrapper instead of injecting at
 * index 0: SDK entry methods often have ZERO locals, so v0 IS the first parameter —
 * writing the gate's Boolean there makes ART reject the whole class at load
 * ("instance field access on object that has non-reference type Boolean"; the
 * dex2oat oracle caught exactly this). Growing the register count instead would
 * shift every parameter register the original body references by absolute number.
 * A fresh wrapper owns its frame, so the original body needs no changes at all.
 */
internal fun MutableClass.wrapWithGate(
    methodName: String,
    parameterTypes: List<String>,
    hook: String,
    returnBlock: String,
) {
    val orig = methods.singleOrNull {
        it.name == methodName && it.parameterTypes == parameterTypes
    } ?: throw PatchException(
        "$methodName(${parameterTypes.size} params) moved — re-audit the bridge.",
    )
    val renamed = "${methodName}\$morphe"
    if (methods.any { it.name == renamed }) return // idempotent on re-run
    orig.name = renamed

    val isStatic = AccessFlags.STATIC.isSet(orig.accessFlags)
    // Wrapper frame: parameter registers (receiver + params, wide J/D params take
    // TWO slots) plus 5 locals (v0 gate result, v1-v4 scratch for the return block).
    val paramRegs = (if (isStatic) 0 else 1) + registerSlots(parameterTypes)
    val total = paramRegs + 5
    val lastParam = "p${paramRegs - 1}"
    // The delegate must use the opcode the ORIGINAL access flags demand: private
    // methods are invoke-direct (the OTA enabled-check is private and called from
    // its own class's synthetic bridges), static is invoke-static.
    val delegateOpcode = when {
        isStatic -> "invoke-static/range"
        AccessFlags.PRIVATE.isSet(orig.accessFlags) -> "invoke-direct/range"
        else -> "invoke-virtual/range"
    }
    // After delegating, the wrapper must return the delegate's result: a bare
    // `return-object`/`return-wide` is invalid smali — move-result first (v0 is
    // dead by then: the gate's Boolean was consumed by the branch).
    val delegateTail = when (orig.returnType) {
        "V" -> "return-void"
        "J", "D" -> "move-result-wide v0\n        return-wide"
        "Z", "B", "C", "S", "I", "F" -> "move-result v0\n        return v0"
        else -> "move-result-object v0\n        return-object v0"
    }

    val wrapper = ImmutableMethod(
        orig.definingClass,
        methodName,
        orig.parameters,
        orig.returnType,
        orig.accessFlags,
        emptySet(),
        emptySet(),
        ImmutableMethodImplementation(total, emptyList(), emptyList(), emptyList()),
    ).toMutable()

    wrapper.addInstructions(
        0,
        """
        invoke-static {}, $hook
        move-result v0
        if-eqz v0, :morphe_gate_orig
        $returnBlock
        :morphe_gate_orig
        $delegateOpcode {p0 .. $lastParam}, ${orig.definingClass}->$renamed(${parameterTypes.joinToString("")})${orig.returnType}
        $delegateTail
        """.trimIndent(),
    )
    methods.add(wrapper)
}

/** Marks a Runna feature as installed for the native settings page. */
internal fun markRunnaStatus(key: String) {
    val status = mutableClassDefByOrNull(RUNNA_STATUS)
        ?: throw PatchException("Runna settings status class is missing — the extension payload did not merge")
    val clinit = status.methods.singleOrNull {
        it.name == "<clinit>" && it.parameterTypes.isEmpty() && it.returnType == "V"
    } ?: throw PatchException("Runna settings status <clinit> is missing")

    // Insert BEFORE the trailing return-void: appending after it leaves the stamp
    // unreachable (the switch then reports not-installed and greys out).
    val instructions = clinit.implementation!!.instructions
    val insertAt = instructions.indexOfLast { it.opcode == Opcode.RETURN_VOID }
    if (insertAt < 0) throw PatchException("Runna settings status <clinit> has no return — unexpected shape")
    clinit.addInstructions(
        insertAt,
        """
        const-string v0, "$key"
        invoke-static { v0 }, $RUNNA_STATUS->enable(Ljava/lang/String;)V
        """.trimIndent(),
    )
}
