@file:Suppress("DEPRECATION")

package app.fbglass.patches.shared

import app.morphe.patcher.patch.BytecodePatchContext
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod

/** The classes from [type] up through its superclasses. */
private fun BytecodePatchContext.superclassChain(type: String): Sequence<String> = sequence {
    val seen = mutableSetOf<String>()
    var at: String? = type
    var depth = 0
    while (at != null && depth++ < 20 && seen.add(at)) {
        yield(at)
        at = classDefByOrNull(at)?.superclass
    }
}

/**
 * The [name] method that [type] runs, declared in [type] or in the nearest superclass that has it.
 * Android lifecycle methods keep their names, whatever the obfuscator does to the classes.
 * Null when no class of the hierarchy declares it: the patch is then skipped instead of failing.
 */
internal fun BytecodePatchContext.declaredInHierarchy(
    type: String,
    name: String,
    vararg parameters: String,
): MutableMethod? = superclassChain(type)
    .mapNotNull { mutableClassDefByOrNull(it) }
    .firstNotNullOfOrNull { classDef ->
        classDef.methods.singleOrNull { method ->
            method.name == name && method.returnType == "V" && method.implementation != null &&
                method.parameterTypes.map { it.toString() } == parameters.toList()
        }
    }
