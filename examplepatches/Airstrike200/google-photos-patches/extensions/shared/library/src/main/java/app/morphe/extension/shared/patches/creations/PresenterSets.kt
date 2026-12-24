package app.morphe.extension.shared.patches.creations

import java.lang.reflect.Field
import java.lang.reflect.Method

/** Applies a [SetEdit] to the pending, saved and other set fields of the MFY presenter (snn). */
internal class PresenterSets(private val bindings: CreationBindings) {
    fun applyEdit(presenter: Any, edit: SetEdit) {
        presenter.javaClass.declaredFields.forEach { field ->
            runCatching { applyToField(presenter, field, edit) }
        }
    }

    private fun applyToField(presenter: Any, field: Field, edit: SetEdit) {
        field.isAccessible = true
        val value = field.get(presenter) ?: return
        val role =
            MfyCardRules.roleOf(
                field.name,
                bindings.presenterPendingSetField,
                bindings.presenterSavedSetField,
            )
        if (role == SetRole.OTHER && !looksLikeSet(field.type)) {
            return
        }
        val set = Reflection.asMutableSet(value)
        val access = if (set != null) SetAccess.JAVA_SET else SetAccess.REFLECTIVE
        val action = MfyCardRules.setAction(role, edit, access)
        if (set != null) applyToSet(set, action) else applyReflectively(value, action)
    }

    private fun looksLikeSet(type: Class<*>): Boolean =
        Set::class.java.isAssignableFrom(type) || type.name.contains("KeySetView")

    private fun applyToSet(set: MutableSet<Any?>, action: SetAction) {
        when (action) {
            is SetAction.Add -> set.add(action.value)
            is SetAction.Remove -> set.remove(action.value)
            SetAction.Clear -> set.clear()
            SetAction.Keep -> Unit
        }
    }

    // Desugared ConcurrentHashMap.KeySetView is not a java.util.Set on older Android.
    private fun applyReflectively(target: Any, action: SetAction) {
        when (action) {
            is SetAction.Add -> lastMethod(target, "add")?.invoke(target, action.value)
            is SetAction.Remove -> lastMethod(target, "remove")?.invoke(target, action.value)
            SetAction.Clear -> runCatching { target.javaClass.getMethod("clear").invoke(target) }
            SetAction.Keep -> Unit
        }
    }

    private fun lastMethod(target: Any, name: String): Method? =
        target.javaClass.methods.lastOrNull { it.name == name && it.parameterTypes.size == 1 }
}
