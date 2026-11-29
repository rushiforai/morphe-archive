package io.github.sabopura.violatv.hooks

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction11x
import com.android.tools.smali.dexlib2.builder.instruction.BuilderInstruction21c
import com.android.tools.smali.dexlib2.immutable.reference.ImmutableStringReference

internal const val APPLIED_CLASS = "Lio/github/sabopura/violatv/core/Applied;"

/** Replaces the body of the extension's `Applied.json()` with `return json;`. */
internal fun BytecodePatchContext.writeApplied(json: String) {
    val method = mutableClassDefBy(APPLIED_CLASS).methods.singleOrNull { it.name == "json" && it.parameterTypes.isEmpty() }
        ?: throw PatchException("$APPLIED_CLASS has no json()")
    val implementation = method.implementation ?: throw PatchException("$APPLIED_CLASS->json() has no body")
    if (implementation.registerCount < 1) throw PatchException("$APPLIED_CLASS->json() has no register for the result")
    while (implementation.instructions.isNotEmpty()) implementation.removeInstruction(0)
    implementation.addInstruction(BuilderInstruction21c(Opcode.CONST_STRING, 0, ImmutableStringReference(json)))
    implementation.addInstruction(BuilderInstruction11x(Opcode.RETURN_OBJECT, 0))
}
