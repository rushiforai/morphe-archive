package app.mapsvoice.patches.maps

import app.morphe.patcher.patch.classDefForEach
import app.morphe.patcher.patch.mutableClassDefBy
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.ClassDef
import com.android.tools.smali.dexlib2.iface.Method
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.Instruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.RegisterRangeInstruction
import com.android.tools.smali.dexlib2.iface.reference.FieldReference
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

// Shared helpers of the Google Maps Automotive patches (MicroG-RE support, Android 10 support).

internal const val MAPS_PACKAGE = "com.google.android.apps.maps"

/** The patched app's package, named the way Morphe names its YouTube Music (com.google -> app.morphe). */
internal const val PATCHED_MAPS_PACKAGE = "app.morphe.android.apps.maps"

/** Class of the main extension with the runtime side of the Maps patches. */
internal const val MAPS_SUPPORT = "Lapp/mapsvoice/extension/maps/MapsSupport;"

/** Code of any patch bundle's extension, which the Maps patches leave alone. */
internal fun isExtensionCode(type: String) =
    type.startsWith("Lapp/mapsvoice/") || type.startsWith("Lapp/morphe/extension/")

/** Framework classes (and the Android 10 stand-ins for them), not app code. */
internal fun isFramework(type: String) = type.startsWith("Landroid/") || type.startsWith("Ljava/") ||
    type.startsWith("Ljavax/") || type.startsWith("Ldalvik/")

/** Maps' own code: everything but framework classes and extensions. */
internal fun isMapsCode(type: String) = !isFramework(type) && !isExtensionCode(type)

internal fun Instruction.methodRef(): MethodReference? = (this as? ReferenceInstruction)?.reference as? MethodReference
internal fun Instruction.fieldRef(): FieldReference? = (this as? ReferenceInstruction)?.reference as? FieldReference
internal fun Instruction.stringRef(): String? = ((this as? ReferenceInstruction)?.reference as? StringReference)?.string

internal fun MethodReference.key() =
    "$definingClass->$name(${parameterTypes.joinToString("")})$returnType"

internal fun Instruction.registerList(): List<Int> = when (this) {
    is FiveRegisterInstruction -> listOf(registerC, registerD, registerE, registerF, registerG).take(registerCount)
    is RegisterRangeInstruction -> (startRegister until startRegister + registerCount).toList()
    else -> emptyList()
}

/** The mutable copy of [method] of [classDef]. */
internal fun mutable(classDef: ClassDef, method: Method): MutableMethod =
    mutableClassDefBy(classDef.type).methods.first {
        it.name == method.name && it.returnType == method.returnType &&
            it.parameterTypes.map(CharSequence::toString) == method.parameterTypes.map(CharSequence::toString)
    }

/** Maps' methods (outside extensions) with an instruction matching [predicate]. */
internal fun mapsMethodsWhere(predicate: (Instruction) -> Boolean): List<Pair<ClassDef, Method>> {
    val found = mutableListOf<Pair<ClassDef, Method>>()
    classDefForEach { classDef ->
        if (!isMapsCode(classDef.type)) return@classDefForEach
        classDef.methods.forEach { method ->
            if (method.implementation?.instructions?.any(predicate) == true) found += classDef to method
        }
    }
    return found
}
