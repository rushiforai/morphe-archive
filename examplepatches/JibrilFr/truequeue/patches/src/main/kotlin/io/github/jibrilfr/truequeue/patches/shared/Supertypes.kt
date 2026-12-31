package io.github.jibrilfr.truequeue.patches.shared

import app.morphe.patcher.patch.classDefByOrNull

/** The type with its superclasses and interfaces, as far as the app defines them. */
internal fun supertypes(type: String): Set<String> {
    val found = mutableSetOf<String>()
    fun visit(candidate: String) {
        if (!found.add(candidate)) return
        // The classes of Android are not in the app.
        val classDef = classDefByOrNull(candidate) ?: return
        classDef.interfaces.forEach(::visit)
        classDef.superclass?.let(::visit)
    }
    visit(type)
    return found
}
