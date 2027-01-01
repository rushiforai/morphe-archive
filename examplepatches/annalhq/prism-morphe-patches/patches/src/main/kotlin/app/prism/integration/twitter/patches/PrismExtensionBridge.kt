package app.prism.integration.twitter.patches

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodImplementation

internal fun bindPrismBridge(owner: String, name: String, parameters: List<String>, locals: Int, code: String) {
    val extension = mutableClassDefBy(owner)
    val stub = extension.methods.singleOrNull {
        it.name == name && it.parameterTypes.map(CharSequence::toString) == parameters &&
            AccessFlags.STATIC.isSet(it.accessFlags)
    } ?: throw PatchException("The Prism bundle is missing the $name extension bridge")
    val parameterRegisters = parameters.size + parameters.count { it == "J" || it == "D" }
    val replacement = MutableMethod(ImmutableMethod(
        stub.definingClass, stub.name, stub.parameters, stub.returnType, stub.accessFlags,
        stub.annotations, stub.hiddenApiRestrictions,
        ImmutableMethodImplementation(locals + parameterRegisters, emptyList(), emptyList(), emptyList()),
    ))
    replacement.addInstructions(0, code)
    extension.methods.remove(stub)
    extension.methods.add(replacement)
}
