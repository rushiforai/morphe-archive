package app.morphe.extension.chmate

import android.app.Activity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.Window
import java.lang.reflect.InvocationTargetException
import java.lang.reflect.Proxy

/** Keeps ChMate's window and its normal touch dispatch in charge of the settings page. */
internal object NativeSettingsNavigation {
    fun gestures(host: Activity, surface: View, back: () -> Unit,
        top: () -> Unit = { edge(surface, false) }, bottom: () -> Unit = { edge(surface, true) },
        longPress: ((MotionEvent) -> Boolean)? = null): () -> Unit {
        val window = host.window
        val original = window.callback ?: return {}
        val gestures = HaiagaruSettingsGestures(host, surface, back, top, bottom)
        gestures.setCloseAction(back)
        val callback = Proxy.newProxyInstance(Window.Callback::class.java.classLoader,
            arrayOf(Window.Callback::class.java)) { _, method, args ->
            if (method.name == "dispatchTouchEvent") {
                val event = args?.firstOrNull() as? MotionEvent
                if (event != null) {
                    val intercepted = gestures.isIntercepted
                    if (gestures.dispatch(event)) {
                        if (!intercepted && gestures.isIntercepted) {
                            val cancel = MotionEvent.obtain(event)
                            try {
                                cancel.action = MotionEvent.ACTION_CANCEL
                                original.dispatchTouchEvent(cancel)
                            } finally { cancel.recycle() }
                        }
                        return@newProxyInstance true
                    }
                    if (longPress?.invoke(event) == true) {
                        val cancel = MotionEvent.obtain(event)
                        try {
                            cancel.action = MotionEvent.ACTION_CANCEL
                            original.dispatchTouchEvent(cancel)
                        } finally { cancel.recycle() }
                        return@newProxyInstance true
                    }
                }
            }
            try { method.invoke(original, *args.orEmpty()) }
            catch (error: InvocationTargetException) { throw error.targetException }
        } as Window.Callback
        window.callback = callback
        return {
            gestures.close()
            if (window.callback === callback) window.callback = original
        }
    }

    fun recycler(view: View): ViewGroup? {
        if (view !is ViewGroup) return null
        if (view.javaClass.methods.any { it.name == "scrollToPosition" && it.parameterTypes.contentEquals(arrayOf(Int::class.javaPrimitiveType)) })
            return view
        for (i in 0 until view.childCount) recycler(view.getChildAt(i))?.let { return it }
        return null
    }

    fun scroll(list: ViewGroup, position: Int) {
        list.javaClass.getMethod("scrollToPosition", Int::class.javaPrimitiveType).invoke(list, position)
    }

    fun edge(surface: View, bottom: Boolean) {
        val list = recycler(surface)
        if (list != null) {
            val adapter = list.javaClass.getMethod("getAdapter").invoke(list) ?: return
            val count = adapter.javaClass.getMethod("getItemCount").invoke(adapter) as Int
            if (count > 0) scroll(list, if (bottom) count - 1 else 0)
            return
        }
    }
}
