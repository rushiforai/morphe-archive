// Neutralizes a DexGuard-style anti-tamper "reaction" system that deliberately crashes the app
// with a NullPointerException on a re-signed/modified build.
//
// Context (see analysis/yono-sbi/notes/target-hunt.md "Target Hunt 6" for the full search trail):
// the crash trace (`NullPointerException: null receiver` at `java.lang.reflect.Method.invoke`,
// inside `FlutterEngineGroup.$$a`, called by a reflection-triggered `invoke.run`) could not be
// fixed by chasing the bottom-most stack frame - no top-level class literally named `invoke` was
// ever locatable in static smali, and the whole trigger chain is reflection-only. Reading the one
// real, findable frame (`FlutterEngineGroup.$$a`) showed it is not genuine Flutter code at all: an
// injected decoy method with fake `.line` annotations, self-modulo obfuscation that zeroes its own
// receiver register, and a reflective `Method.invoke` on a resolved method that is therefore always
// called with a null receiver - a guaranteed, deterministic NPE every time this decoy fires, by
// design, regardless of which upstream decoy `Runnable` triggers it (patch 5's signature spoof
// defeats the original divide-by-zero decoy family but not this separate reaction).
//
// A whole-dex grep for this method's exact signature (`$$a(Landroid/content/Context;JJ)V`) found
// the identical decoy injected into 28 unrelated classes across all 4 dex shards (real app code,
// okhttp, Firebase, GMS, Chromium, and classes named like genuine R8/D8 lambda-desugaring
// synthetics) - no genuine, unrelated library code coincidentally repeats one exact method
// signature 28 times, so the signature itself is the fingerprint. This patch folds every method
// matching that exact name+descriptor to an immediate `return-void`, using the same whole-dex
// `classDefForEach` scan as patch 5 (`DisableSignatureTamperCheckPatch.kt`), since (like that
// reaction) the decoy's own call sites are reflection-only and not statically traceable - the only
// viable chokepoint is the decoy body itself, at every one of its 28 injected copies.
package app.sbi.patches.rasp

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.findMutableMethodOf
import app.sbi.patches.shared.Constants.COMPATIBILITY_SBI

private const val DECOY_METHOD_NAME = "\$\$a"
private val DECOY_PARAMETER_TYPES = listOf("Landroid/content/Context;", "J", "J")
private const val DECOY_RETURN_TYPE = "V"

private fun isDecoyMethod(method: com.android.tools.smali.dexlib2.iface.Method) =
    method.name == DECOY_METHOD_NAME &&
        method.returnType == DECOY_RETURN_TYPE &&
        method.parameterTypes.map { it.toString() } == DECOY_PARAMETER_TYPES

@Suppress("unused")
val disableAntiTamperReactionPatch = patch(
    name = "Disable anti-tamper reaction crash",
    description = "Neutralizes a DexGuard-style anti-tamper \"reaction\" system injected into " +
            "28 unrelated classes across this app's dex shards, which deliberately crashes the " +
            "app with a NullPointerException (via a reflective call made with a null receiver) " +
            "when triggered by a signature/tamper mismatch. This is a separate crash-trigger " +
            "mechanism from the signature check itself (see the signature-spoof patch) and fires " +
            "even after that check is defeated. This patch folds the decoy method's body to a " +
            "no-op; it does not touch login, payment, or any server-side validation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_SBI)

    execute {
        classDefForEach { classDef ->
            classDef.methods.forEach { method ->
                if (!isDecoyMethod(method)) return@forEach
                if (method.implementation == null) return@forEach

                val mutableClass = mutableClassDefBy(classDef)
                val mutableMethod = mutableClass.findMutableMethodOf(method)

                // Prepend an unconditional return-void rather than removing the original
                // instructions: dexlib2's builder has no public API to clear a method's try/catch
                // table, and removeInstruction() merges each removed instruction's labels into the
                // next one, collapsing this decoy's try-block start/end labels onto the same
                // location. That produces a zero-length exception table entry
                // (`bad exception entry: startAddr=0 endAddr=0`) that ART's verifier rejects at
                // class-load time - a VerifyError crash worse than the one being patched.
                // Leaving the original (now unreachable) body in place keeps its try-block labels
                // structurally valid while still making the method a no-op.
                mutableMethod.addInstruction(0, "return-void")
            }
        }
    }
}
