package app.morphe.extension.shared.patches.creations

import android.os.Bundle
import android.os.Parcelable
import app.morphe.extension.shared.Logger
import java.lang.reflect.Method

/**
 * Drives the story SaveCreationMixin (akxr) through Photos' own save-started and save-succeeded
 * steps, so the story toolbar shows Saving and then Saved for a local export.
 */
internal object StoryMixin {
    private const val MEDIA_LIST_KEY = "com.google.android.apps.photos.core.media_list"
    private const val LAUNCH_TIME_KEY = "launch_realtime_millis"
    private const val SAVE_STATES = 3
    private const val SAVED_STATE_INDEX = 2
    private val ADVANCE_METHODS = setOf("s", "advance")

    // mixin.c(mediaList) tells listeners a save started; any void method taking the list works.
    fun notifySaveStarted(mixin: Any, mediaList: Any) {
        val methods = mixin.javaClass.declaredMethods
        val direct = methods.firstOrNull { it.name == "c" && it.parameterTypes.size == 1 }
        val started =
            direct != null && invoke(mixin, direct, mediaList) ||
                methods
                    .filter { method ->
                        method.returnType == Void.TYPE &&
                            method.parameterTypes.size == 1 &&
                            method.parameterTypes[0].isInstance(mediaList)
                    }
                    .any { method -> invoke(mixin, method, mediaList) }
        if (!started) {
            Logger.printDebug { "No save-started method on ${mixin.javaClass.name}" }
        }
    }

    fun notifySaveSucceeded(mixin: Any, mediaList: Any, startedAtMs: Long) {
        val bundle = Bundle()
        val media = (mediaList as? Iterable<*>)?.filterIsInstance<Parcelable>().orEmpty()
        bundle.putParcelableArrayList(MEDIA_LIST_KEY, ArrayList(media))
        bundle.putLong(LAUNCH_TIME_KEY, startedAtMs)
        val methods = mixin.javaClass.declaredMethods
        // The one-letter no-arg method logs the "memory_creation_saved" event.
        methods
            .firstOrNull {
                it.parameterTypes.isEmpty() && it.returnType == Void.TYPE && it.name.length == 1
            }
            ?.let { method -> invoke(mixin, method) }
        // mixin.d(Bundle) runs Photos' own save-success flow.
        methods
            .firstOrNull {
                it.returnType == Void.TYPE && it.parameterTypes.singleOrNull() == Bundle::class.java
            }
            ?.let { method -> invoke(mixin, method, bundle) }
        forceListenersSaved(mixin)
    }

    fun notifyStoryUi(mixin: Any) {
        runCatching {
                mixin.javaClass.declaredFields
                    .asSequence()
                    .mapNotNull { field ->
                        field.isAccessible = true
                        field.get(mixin)
                    }
                    .mapNotNull { wrapper -> accessor(wrapper)?.invoke(wrapper) }
                    .any(::advance)
            }
            .onFailure { Logger.printInfo { "Could not notify story UI: ${it.message}" } }
    }

    @Suppress("SpreadOperator") // reflective call arguments
    private fun invoke(target: Any, method: Method, vararg args: Any): Boolean =
        runCatching {
                method.isAccessible = true
                method.invoke(target, *args)
            }
            .onFailure { Logger.printInfo { "Failed invoking mixin.${method.name}: $it" } }
            .isSuccess

    private fun advance(target: Any): Boolean {
        val method =
            target.javaClass.declaredMethods.firstOrNull {
                it.parameterTypes.isEmpty() &&
                    it.returnType == Void.TYPE &&
                    it.name in ADVANCE_METHODS
            } ?: return false
        method.isAccessible = true
        method.invoke(target)
        return true
    }

    // Lazy/Provider wrappers expose their value as a() or get().
    private fun accessor(wrapper: Any): Method? =
        runCatching { wrapper.javaClass.getMethod("a") }
            .recoverCatching { wrapper.javaClass.getMethod("get") }
            .getOrNull()

    private fun unwrap(wrapper: Any): Any {
        val value =
            runCatching { wrapper.javaClass.getMethod("a").invoke(wrapper) }
                .recoverCatching { wrapper.javaClass.getMethod("get").invoke(wrapper) }
                .getOrNull()
        return value ?: wrapper
    }

    // For when Photos' success flow does not reach the listeners: aojc.h = true, aojc.g = SAVED.
    private fun forceListenersSaved(mixin: Any) {
        runCatching {
                mixin.javaClass.declaredFields.forEach { field ->
                    field.isAccessible = true
                    field.get(mixin)?.let { wrapper ->
                        listenersOf(unwrap(wrapper)).forEach(::markListener)
                    }
                }
            }
            .onFailure { Logger.printInfo { "Error in forceSetListenersSaved: $it" } }
    }

    private fun listenersOf(value: Any): List<Any> =
        if (value is Iterable<*>) value.filterNotNull() else listOf(value)

    private fun markListener(listener: Any) {
        runCatching {
            markSaved(listener)
            listener.javaClass.declaredFields.forEach { field ->
                field.isAccessible = true
                field.get(listener)?.takeIf { it !== listener }?.let(::markSaved)
            }
        }
    }

    // A save-state holder has a boolean "done" flag and a three-value state enum whose last value
    // is SAVED.
    private fun markSaved(candidate: Any) {
        val fields = candidate.javaClass.declaredFields
        val flag = fields.lastOrNull { it.type == Boolean::class.javaPrimitiveType }
        val stateField = fields.lastOrNull {
            it.type.isEnum && it.type.enumConstants?.size == SAVE_STATES
        }
        val saved = stateField?.type?.enumConstants?.get(SAVED_STATE_INDEX)
        if (flag == null || stateField == null || saved == null) {
            return
        }
        runCatching {
                flag.isAccessible = true
                flag.setBoolean(candidate, true)
                stateField.isAccessible = true
                stateField.set(candidate, saved)
                candidate.javaClass.declaredMethods
                    .firstOrNull {
                        it.returnType == Void.TYPE &&
                            it.parameterTypes.singleOrNull() == stateField.type
                    }
                    ?.let { method -> invoke(candidate, method, saved) }
            }
            .onFailure { Logger.printInfo { "Failed updating aojc instance directly: $it" } }
    }
}
