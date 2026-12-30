package app.template.patches.samsungkeyboard.features

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import app.template.patches.shared.addInstructionsChecked
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

internal fun Method.parameterNames() = parameterTypes.map(CharSequence::toString)
internal fun Method.descriptor() = "$name(${parameterNames().joinToString("")})$returnType"

internal fun BytecodePatchContext.mutableOf(method: Method): MutableMethod =
    mutableClassDefBy(method.definingClass).methods.single { it.descriptor() == method.descriptor() }

/**
 * Gives a method of our extension its real body. Java cannot name the keyboard's obfuscated classes, so the extension
 * leaves a static stub ([descriptor], for example `copied(Ljava/lang/Object;)J`) and the patch writes the few
 * instructions that use them. [smali] uses p registers for the parameters, has [locals] free ones and no branches.
 */
internal fun BytecodePatchContext.finishStub(type: String, descriptor: String, locals: Int, smali: String) {
    val owner = mutableClassDefBy(type)
    val stub = owner.methods.singleOrNull { it.descriptor() == descriptor && AccessFlags.STATIC.isSet(it.accessFlags) }
        ?: throw PatchException("$type has no static $descriptor to finish")
    val words = stub.parameterNames().sumOf { if (it == "J" || it == "D") 2L else 1L }.toInt()
    val finished = ImmutableMethod(
        type, stub.name, stub.parameterNames().map { ImmutableMethodParameter(it, null, null) }, stub.returnType, stub.accessFlags,
        null, null, MutableMethodImplementation(locals + words),
    ).toMutable()
    finished.addInstructionsChecked(0, smali)
    owner.methods.remove(stub)
    owner.methods.add(finished)
}

/** Fails unless the class and everything our extension uses of it is public: it sits in another package. */
internal fun ClassDef.requirePublic(what: String, methods: List<String> = emptyList(), fields: List<String> = emptyList()) {
    if (!AccessFlags.PUBLIC.isSet(accessFlags)) throw PatchException("$what: $type is not public")
    for (name in methods) {
        val method = this.methods.singleOrNull { it.descriptor() == name } ?: throw PatchException("$what: $type has no $name")
        if (!AccessFlags.PUBLIC.isSet(method.accessFlags)) throw PatchException("$what: $type->$name is not public")
    }
    for (name in fields) {
        val field = this.fields.singleOrNull { it.name == name } ?: throw PatchException("$what: $type has no field $name")
        if (!AccessFlags.PUBLIC.isSet(field.accessFlags)) throw PatchException("$what: $type->$name is not public")
    }
}
