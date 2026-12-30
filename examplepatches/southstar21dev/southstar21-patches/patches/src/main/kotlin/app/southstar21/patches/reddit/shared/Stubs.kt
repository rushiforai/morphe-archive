package app.southstar21.patches.reddit.shared

import app.morphe.patcher.extensions.InstructionExtensions.addInstructionsWithLabels
import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/**
 * Gives the extension's static method [name] of [extensionClass] the body [smali], in place of the
 * default it returns otherwise. It gets [locals] registers of its own next to its parameters: the
 * compiled stub has none to spare.
 */
context(patchContext: BytecodePatchContext)
internal fun fillStub(extensionClass: String, name: String, locals: Int, smali: String) {
    val owner = patchContext.mutableClassDefBy(extensionClass)
    val stub = owner.methods.singleOrNull { it.name == name }
        ?: throw PatchException("The extension has no single method $name in $extensionClass")
    if (!stub.isStatic) throw PatchException("$extensionClass->$name isn't static")
    val types = stub.parameters1
    val words = types.sumOf { type -> if (type == "J" || type == "D") 2L else 1L }.toInt()
    owner.methods.remove(stub)
    owner.methods.add(
        ImmutableMethod(
            stub.definingClass,
            stub.name,
            types.map { ImmutableMethodParameter(it, null, null) },
            stub.returnType,
            stub.accessFlags,
            null,
            null,
            MutableMethodImplementation(locals + words),
        ).toMutable().apply { addInstructionsWithLabels(0, smali) },
    )
}
