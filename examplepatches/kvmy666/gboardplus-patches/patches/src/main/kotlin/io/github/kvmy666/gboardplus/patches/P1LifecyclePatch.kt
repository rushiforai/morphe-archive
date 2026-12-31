package io.github.kvmy666.gboardplus.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.Patch
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.addInstructionsAtControlFlowLabel
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.VariableRegisterInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import io.github.kvmy666.gboardplus.patches.shared.Constants
import io.github.kvmy666.gboardplus.patches.shared.GboardTarget
import io.github.kvmy666.gboardplus.patches.shared.P1AfterKind
import io.github.kvmy666.gboardplus.patches.shared.P1Insertions
import io.github.kvmy666.gboardplus.patches.shared.P1PlanRow
import io.github.kvmy666.gboardplus.patches.shared.P1TargetKind
import io.github.kvmy666.gboardplus.patches.shared.P1Targets
import io.github.kvmy666.gboardplus.patches.shared.P1_PLAN

/**
 * P1 lifecycle insertions.
 *
 * The Xposed after-hooks of the module ran when the framework method returned through Gboard's
 * `invoke-super`, so each after call is inserted immediately after that super (measured on
 * Gboard 18.6.7). `onFinishInputView` has no super call in Gboard, so its after call is
 * inserted before every `return-void` — the deliberate fix for the module hook that never fired.
 *
 * Parameter registers are not stable after entry: Gboard reuses `p0` as scratch before some
 * returns. Each method therefore gets two calls: an entry call at instruction 0 that stores the
 * parameter registers, and a no-register after call at the post-super / pre-return point.
 *
 * Every insertion is verified by re-reading the method: exactly one entry call at instruction 0,
 * the expected number of after calls, and every after call is `invoke-static {}` with zero
 * registers. A mismatch fails the patch closed instead of shipping a half-attached hook.
 */
val p1LifecyclePatch: Patch = patch(
    name = null,
    description = "Inserts the Gboard+ extension entry and after calls around the IME lifecycle " +
        "supers (and the onFinishInputView returns) and the application onCreate super.",
    default = true,
) {
    compatibleWith(Constants.COMPATIBILITY_GBOARD)
    dependsOn(p0ExtensionPatch, p0SignatureBypassPatch)

    execute {
        val ime = mutableClassDefBy(P1Targets.resolveImeClass())
        val application = P1Targets.resolveApplicationOnCreate()

        for (plan in P1_PLAN) {
            when (plan.target) {
                P1TargetKind.IME -> installLifecycleHook(
                    clazz = ime,
                    method = requireMethod(
                        ime,
                        plan.methodName,
                        plan.parameterTypes,
                        plan.returnType,
                    ),
                    plan = plan,
                    superSignature = plan.expectedSuper,
                )
                P1TargetKind.APPLICATION -> installLifecycleHook(
                    clazz = application.classDef,
                    method = application.method,
                    plan = plan,
                    superSignature = application.superSignature,
                )
            }
        }
    }
}

private fun installLifecycleHook(
    clazz: MutableClass,
    method: MutableMethod,
    plan: P1PlanRow,
    superSignature: String?,
) {
    val label = "${clazz.type}->${method.name}"
    if (callSites(method, plan.entryCall).isNotEmpty() ||
        callSites(method, plan.afterCall).isNotEmpty()
    ) {
        throw PatchException(
            "$label already contains a ${plan.entryCall} or ${plan.afterCall} insertion"
        )
    }

    // Entry first: the parameter registers still hold their argument values at instruction 0.
    method.addInstructions(0, P1Insertions.entry(plan.entryCall, plan.entryRegisters))

    when (plan.afterKind) {
        P1AfterKind.SUPER -> {
            val expectedSuper = superSignature
                ?: throw PatchException("$label has a SUPER after kind but no resolved super")
            val superIndex = P1Targets.superCallIndex(method, expectedSuper)
            val insertAt = P1Targets.afterResultIndex(method, superIndex)
            method.addInstructions(insertAt, P1Insertions.after(plan.afterCall))
        }
        P1AfterKind.RETURNS -> {
            val returns = P1Targets.returnVoidIndices(method)
            if (returns.isEmpty()) {
                throw PatchException("$label has no return-void to insert before")
            }
            // Descending: inserting before a later return leaves the earlier indices valid.
            for (index in returns.sortedDescending()) {
                // AtControlFlowLabel keeps the branch label on the new call, so a branch to the
                // return still runs the hook; plain addInstructions would place it after the label.
                method.addInstructionsAtControlFlowLabel(index, P1Insertions.after(plan.afterCall))
            }
        }
    }

    verifyInsertions(clazz, method, plan)
}

private fun verifyInsertions(clazz: MutableClass, method: MutableMethod, plan: P1PlanRow) {
    val label = "${clazz.type}->${method.name}"
    val instructions = method.implementation?.instructions?.toList() ?: emptyList()

    val entrySites = callSites(instructions, plan.entryCall)
    if (entrySites.size != 1) {
        throw PatchException(
            "$label entry ${plan.entryCall} count ${entrySites.size}, expected exactly 1"
        )
    }
    val entry = entrySites.single()
    if (entry.index != 0) {
        throw PatchException(
            "$label entry ${plan.entryCall} is at instruction ${entry.index}, expected 0"
        )
    }
    val entryInstruction = entry.instruction as? VariableRegisterInstruction
    if (entryInstruction == null ||
        entryInstruction.opcode != Opcode.INVOKE_STATIC_RANGE ||
        entryInstruction.registerCount < 1
    ) {
        throw PatchException(
            "$label entry ${plan.entryCall} is not an invoke-static/range over a parameter register"
        )
    }

    val expectedAfter = when (plan.afterKind) {
        P1AfterKind.SUPER -> 1
        P1AfterKind.RETURNS -> P1Targets.returnVoidIndices(instructions).size
    }
    val afterSites = callSites(instructions, plan.afterCall)
    if (afterSites.size != expectedAfter) {
        throw PatchException(
            "$label after ${plan.afterCall} count ${afterSites.size}, expected exactly $expectedAfter"
        )
    }
    for (site in afterSites) {
        if (site.index <= entry.index) {
            throw PatchException(
                "$label after ${plan.afterCall} at instruction ${site.index} is not after the " +
                    "entry at instruction ${entry.index}"
            )
        }
        val instruction = site.instruction as? VariableRegisterInstruction
        if (instruction == null ||
            instruction.opcode != Opcode.INVOKE_STATIC ||
            instruction.registerCount != 0
        ) {
            throw PatchException(
                "$label after ${plan.afterCall} at instruction ${site.index} is not " +
                    "`invoke-static {}` (opcode ${site.instruction.opcode}, " +
                    "registers ${instruction?.registerCount})"
            )
        }
    }
}

private fun requireMethod(
    clazz: MutableClass,
    name: String,
    parameterTypes: List<String>,
    returnType: String,
): MutableMethod = clazz.methods.firstOrNull { method ->
    method.name == name &&
        method.parameterTypes.map { it.toString() } == parameterTypes &&
        method.returnType == returnType
} ?: throw PatchException(
    "${clazz.type} declares no $name(${parameterTypes.joinToString("")})$returnType"
)

private data class CallSite(val index: Int, val instruction: Instruction)

private fun callSites(method: Method, signature: String): List<CallSite> =
    callSites(method.implementation?.instructions ?: emptyList(), signature)

private fun callSites(instructions: Iterable<Instruction>, signature: String): List<CallSite> =
    instructions.mapIndexedNotNull { index, instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference
        if (reference is MethodReference &&
            GboardTarget.methodSignature(reference) == signature
        ) {
            CallSite(index, instruction)
        } else {
            null
        }
    }
