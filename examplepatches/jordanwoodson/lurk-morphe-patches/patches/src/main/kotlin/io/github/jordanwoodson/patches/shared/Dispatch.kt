package io.github.jordanwoodson.patches.shared

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.AccessFlags
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod
import com.android.tools.smali.dexlib2.immutable.ImmutableMethodParameter

/** The input an activity hands to its views, by the method it does so in. */
internal enum class Dispatch(val method: String, val event: String) {
    TOUCH("dispatchTouchEvent", "Landroid/view/MotionEvent;"),
    KEY("dispatchKeyEvent", "Landroid/view/KeyEvent;"),
}

/**
 * Gives this activity a [dispatch] method that asks [extensionClass]'s `dispatch(Activity, event)` first and
 * otherwise does what its superclass does. The extension answers true for input it took. With [target] it is asked
 * `dispatch(Activity, event, Class)` with that class, so it never names an app class itself.
 *
 * Fails when the activity already has the method: the app's own code would be lost. [app] names the app in the error.
 */
internal fun MutableClass.askBefore(dispatch: Dispatch, extensionClass: String, app: String, target: String? = null) {
    val event = dispatch.event
    if (methods.any { it.name == dispatch.method }) {
        throw PatchException("$app: ${type.simpleName()} has its own ${dispatch.method} now; hook it instead")
    }
    val parent = superclass ?: throw PatchException("$app: ${type.simpleName()} has no superclass")
    // Three registers: v0, then this (v1) and the event (v2).
    val ask = if (target == null) {
        invokeStatic("$extensionClass->dispatch(Landroid/app/Activity;$event)Z", 1, 2)
    } else {
        "const-class v0, $target\n" +
            invokeStatic("$extensionClass->dispatch(Landroid/app/Activity;${event}Ljava/lang/Class;)Z", 1, 2, 0)
    }
    methods.add(
        ImmutableMethod(
            type, dispatch.method, listOf(ImmutableMethodParameter(event, null, null)), "Z",
            AccessFlags.PUBLIC.value, null, null, MutableMethodImplementation(3),
        ).toMutable().apply {
            addInstructions(0, """
                $ask
                move-result v0
                if-eqz v0, :dispatch
                return v0
                :dispatch
                invoke-super { v1, v2 }, $parent->${dispatch.method}($event)Z
                move-result v0
                return v0
            """)
        },
    )
}

private fun String.simpleName() = substringAfterLast('/').removeSuffix(";")
