package dev.jason.gboardpatches.patches.gboard.features.ioslayout

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.getInstruction
import app.morphe.patcher.patch.bytecodePatch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference
import dev.jason.gboardpatches.patches.shared.Constants.COMPATIBILITY_GBOARD

/**
 * `KeyboardDefManager.requestKeyboardDef()` keeps the parsed keyboard definitions in a cache that is
 * stored in the app data, so it survives updates. Its key is computed from the keyboard definition
 * ids only, and an updated patched Gboard keeps showing the old keys until its data is cleared. The
 * patch appends a suffix that is unique to each patching run to that key: the first time after an
 * update nothing is found under the new keys, the definitions are parsed and cached again, and after
 * that the cache works as usual.
 *
 * The register that receives the next `new-instance` right after the key is computed is free at that
 * point, so it holds the suffix.
 *
 * Ported from twelvehouse/gboard-ios-style-jp-en-morphe-patches (GPLv3); it is a dependency of the
 * layout patches, not a published entry of its own.
 */
private const val CACHE_LOG = "requestKeyboardDef(): getOrCreate from cache, info=%s"

/**
 * Anchored on the log line only. 18.6.3 computed the key with the cache's key function
 * (`apply(Object)Object`), which is what the original fingerprint filtered on; 18.8.1 inlines that
 * function and builds the key with a `StringBuilder`, so the filter matched nothing there. The key
 * register is derived from the instructions instead, see [cacheKeyIndex].
 */
internal object GboardKeyboardDefCacheKeyFingerprint : Fingerprint(
    strings = listOf(CACHE_LOG),
)

/**
 * Index of the `move-result-object` that leaves the cache key in a register.
 *
 * 18.6.3: `apply(Object)Object` -> `move-result-object`. 18.8.1: `StringBuilder.toString()` ->
 * `move-result-object` -> a `(String)String` normaliser -> `move-result-object`, and the normalised
 * value is the key the cache is asked for.
 */
private fun List<Instruction>.cacheKeyIndex(from: Int): Int {
    for (index in from until size) {
        val reference = (this[index] as? ReferenceInstruction)?.reference as? MethodReference
            ?: continue
        if (reference.definingClass == "Ljava/lang/StringBuilder;" && reference.name == "toString") {
            val normaliser = (getOrNull(index + 2) as? ReferenceInstruction)?.reference
            val normalises = normaliser is MethodReference &&
                normaliser.returnType == "Ljava/lang/String;" && normaliser.parameterTypes.size == 1
            return if (normalises) index + 3 else index + 1
        }
        if (reference.parameterTypes.size == 1 && reference.name == "apply" &&
            reference.returnType == "Ljava/lang/Object;"
        ) {
            return index + 1
        }
    }
    return -1
}

internal val gboardKeyboardDefCacheRefreshPatch = bytecodePatch(
    description = "Makes Gboard rebuild its cached keyboard definitions once after the patched app is updated.",
) {
    compatibleWith(COMPATIBILITY_GBOARD)

    execute {
        val method = GboardKeyboardDefCacheKeyFingerprint.method
        val instructions = method.implementation?.instructions?.toList()
            ?: error("requestKeyboardDef() has no implementation")

        // Start after the cache log so the StringBuilder that builds it is not mistaken for the key.
        val logIndex = instructions.indexOfFirst { instruction ->
            ((instruction as? ReferenceInstruction)?.reference as? StringReference)?.string == CACHE_LOG
        }
        check(logIndex >= 0) { "No cache log in requestKeyboardDef()" }

        val keyIndex = instructions.cacheKeyIndex(logIndex + 1)
        check(keyIndex > 0) { "No cache key computation after the cache log" }

        val moveResult = method.getInstruction(keyIndex)
        check(moveResult.opcode == Opcode.MOVE_RESULT_OBJECT) {
            "Unexpected instruction after the cache key"
        }
        val keyRegister = (moveResult as OneRegisterInstruction).registerA

        val next = method.getInstruction(keyIndex + 1)
        check(next.opcode == Opcode.NEW_INSTANCE) { "Unexpected instruction after the cache key" }
        val freeRegister = (next as OneRegisterInstruction).registerA
        check(freeRegister != keyRegister) { "No free register next to the cache key" }

        val suffix = "#gboard-ios-layout-${System.currentTimeMillis()}"
        method.addInstructions(
            keyIndex + 1,
            """
                check-cast v$keyRegister, Ljava/lang/String;
                const-string v$freeRegister, "$suffix"
                invoke-virtual {v$keyRegister, v$freeRegister}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
                move-result-object v$keyRegister
            """,
        )
    }
}
