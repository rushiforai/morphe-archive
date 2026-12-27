package app.morphe.extension.chmate

import android.app.Activity
import android.view.KeyEvent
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
        longPress: ((MotionEvent) -> Boolean)? = null, handleDetailBack: Boolean = false,
        searchTouch: ((MotionEvent) -> Boolean)? = null): () -> Unit {
        val window = host.window
        val original = window.callback ?: return {}
        val gestures = HaiagaruSettingsGestures(host, surface, back, top, bottom)
        gestures.setCloseAction(back)
        var editingSearch = false
        val callback = Proxy.newProxyInstance(Window.Callback::class.java.classLoader,
            arrayOf(Window.Callback::class.java)) { _, method, args ->
            if (handleDetailBack && method.name == "dispatchKeyEvent") {
                val event = args?.firstOrNull() as? KeyEvent
                if (event?.keyCode == KeyEvent.KEYCODE_BACK) {
                    if (event.action == KeyEvent.ACTION_UP && !event.isCanceled) back()
                    return@newProxyInstance true
                }
            }
            if (method.name == "dispatchTouchEvent") {
                val event = args?.firstOrNull() as? MotionEvent
                if (event != null) {
                    // 242 lays the preference surface behind the title bar. A drag
                    // inside its EditText must not become a ChMate Back gesture.
                    if (event.actionMasked == MotionEvent.ACTION_DOWN)
                        editingSearch = NativeSettingsSearchBar.contains(host, event) || searchTouch?.invoke(event) == true
                    if (editingSearch) return@newProxyInstance original.dispatchTouchEvent(event)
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
                return@newProxyInstance original.dispatchTouchEvent(event)
            }
            try { method.invoke(original, *args.orEmpty()) }
            catch (error: InvocationTargetException) { throw error.targetException }
        } as Window.Callback
        window.callback = callback
        if (handleDetailBack) {
            // 226 uses a framework Toolbar in this dedicated detail window.
            val toolbarId = host.resources.getIdentifier("action_bar", "id", "android")
            if (toolbarId != 0) {
                val toolbar = window.decorView.findViewById<View>(toolbarId)
                try {
                    toolbar?.javaClass?.getMethod("setNavigationOnClickListener", View.OnClickListener::class.java)
                        ?.invoke(toolbar, View.OnClickListener { back() })
                } catch (_: ReflectiveOperationException) {
                    // Older platform toolbars may not expose the framework listener API.
                }
            }
        }
        return {
            gestures.close()
            if (window.callback === callback) window.callback = original
        }
    }

    // A row bind can request the same list dozens of times in a single layout.
    // Cache only the class capability, never the Activity or its View hierarchy.
    private val scrollMethods = java.util.concurrent.ConcurrentHashMap<Class<*>, String>()
    private fun scrollMethod(type: Class<*>): String? = scrollMethods.getOrPut(type) {
        try {
            type.getMethod("scrollToPosition", Int::class.javaPrimitiveType)
            "scrollToPosition"
        } catch (_: NoSuchMethodException) {
            // ChMate 191 renames RecyclerView.scrollToPosition(int) to c(int).
            if (legacyScrollMethod(type) != null) "c" else ""
        }
    }.takeIf { it.isNotEmpty() }

    private fun legacyScrollMethod(type: Class<*>): java.lang.reflect.Method? {
        val owner = generateSequence(type) { it.superclass }
            .firstOrNull { it.name == "androidx.recyclerview.widget.RecyclerView" } ?: return null
        return try {
            owner.getDeclaredMethod("c", Int::class.javaPrimitiveType).apply { isAccessible = true }
        } catch (_: ReflectiveOperationException) { null }
    }

    fun recycler(view: View): ViewGroup? {
        if (view !is ViewGroup) return null
        if (scrollMethod(view.javaClass) != null) return view
        for (i in 0 until view.childCount) recycler(view.getChildAt(i))?.let { return it }
        return null
    }

    fun scroll(list: ViewGroup, position: Int) {
        val method = scrollMethod(list.javaClass) ?: return
        val scroll = if (method == "c") legacyScrollMethod(list.javaClass)
            else list.javaClass.getMethod(method, Int::class.javaPrimitiveType)
        scroll?.invoke(list, position)
    }

    fun edge(surface: View, bottom: Boolean) {
        val list = recycler(surface)
        if (list != null) {
            val getAdapter = try { list.javaClass.getMethod("getAdapter") }
                catch (_: NoSuchMethodException) { return }
            val adapter = getAdapter.invoke(list) ?: return
            val count = adapter.javaClass.getMethod("getItemCount").invoke(adapter) as Int
            if (count > 0) scroll(list, if (bottom) count - 1 else 0)
            return
        }
    }
}
