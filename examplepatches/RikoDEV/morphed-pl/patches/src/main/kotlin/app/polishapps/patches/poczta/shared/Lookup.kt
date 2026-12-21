package app.polishapps.patches.poczta.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.polishapps.patches.inpost.shared.methodsOf
import com.android.tools.smali.dexlib2.iface.Method

/**
 * WP Poczta keeps the class names of its own code, while R8 renames methods and fields. The patches
 * therefore name the class and describe the method by its shape.
 */
internal fun BytecodePatchContext.methodsIn(type: String, predicate: (Method) -> Boolean): List<MutableMethod> {
    val classDef = classDefByOrNull(type) ?: throw PatchException("$type not found")
    return methodsOf(classDef) { it.implementation != null && predicate(it) }
}

internal fun BytecodePatchContext.methodIn(
    type: String,
    description: String,
    predicate: (Method) -> Boolean,
): MutableMethod {
    val found = methodsIn(type, predicate)
    return found.singleOrNull()
        ?: throw PatchException("$type: expected one $description, found ${found.size}")
}
