/*
 * Copyright 2026 Morphe.
 * https://github.com/MorpheApp/morphe-patches
 *
 * See the included NOTICE file for GPLv3 §7(b) and §7(c) terms that apply to this code.
 */
package app.morphe.patches.airtel

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.Compatibility
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

private val airtelCompatibility = Compatibility(
    packageName = "com.myairtelapp",
    name = "Airtel",
)

private data class VoidShortCircuitTarget(
    val classType: String,
    val signatureLabel: String,
    val predicate: (MutableMethod) -> Boolean,
)

@Suppress("unused")
val preventEarlyTerminationPatch = patch(
    name = "Prevent early termination",
    description = "Neutralizes Talsec threat receivers, delayed exit runnables, and process termination calls.",
) {
    compatibleWith(airtelCompatibility)

    execute {
        val coroutineMethod = mutableClassDefBy("Ly1;").methods.firstOrNull {
            it.name == "invokeSuspend" && it.returnType == "Ljava/lang/Object;"
        } ?: throw PatchException("Could not find method: Ly1;->invokeSuspend(...)Ljava/lang/Object;")

        coroutineMethod.addInstructions(
            0,
            """
                sget-object v0, Lkotlin/Unit;->INSTANCE:Lkotlin/Unit;
                return-object v0
            """.trimIndent(),
        )

        val voidTargets = listOf(
            VoidShortCircuitTarget(
                classType = "LU0;",
                signatureLabel = "x()V",
                predicate = { it.name == "x" && it.returnType == "V" },
            ),
            VoidShortCircuitTarget(
                classType = "LU1;",
                signatureLabel = "run()V",
                predicate = { it.name == "run" && it.returnType == "V" },
            ),
            VoidShortCircuitTarget(
                classType = "Lu1/q;",
                signatureLabel = "onReceive(...)V",
                predicate = { it.name == "onReceive" && it.returnType == "V" },
            ),
            VoidShortCircuitTarget(
                classType = "Lcom/myairtelapp/r;",
                signatureLabel = "h(...)V",
                predicate = { it.name == "h" && it.returnType == "V" && it.parameters.size == 1 },
            ),
        )

        voidTargets.forEach { target ->
            val method = mutableClassDefBy(target.classType).methods.firstOrNull(target.predicate)
                ?: throw PatchException("Could not find method: ${target.classType}->${target.signatureLabel}")
            method.addInstructions(0, "return-void")
        }

        val exitRunnableMethod = mutableClassDefBy("LC9/l;").methods.firstOrNull { it.name == "run" }
            ?: throw PatchException("Could not find method: LC9/l;->run")
        val implementation = exitRunnableMethod.implementation
            ?: throw PatchException("Method LC9/l;->run has no implementation")

        var replacedCalls = 0
        implementation.instructions.toList().forEachIndexed { idx, insn ->
            if (insn.opcode == Opcode.INVOKE_STATIC) {
                val ref = (insn as ReferenceInstruction).reference as MethodReference
                if (ref.name == "exit" || ref.name == "killProcess") {
                    exitRunnableMethod.replaceInstruction(idx, "nop")
                    replacedCalls++
                }
            }
        }

        if (replacedCalls == 0) {
            throw PatchException("No exit or killProcess invocations found in LC9/l;->run")
        }
    }
}
