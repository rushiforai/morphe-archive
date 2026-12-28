package app.morphe.extension.chmate

import android.app.Activity
import android.content.SharedPreferences
import android.widget.CompoundButton
import java.lang.ref.WeakReference
import java.util.WeakHashMap
import java.util.concurrent.atomic.AtomicInteger

/** Adapts the 242 stock Compose renderer to Haiagaru's existing preference writers. */
internal class StockSettings242(host: Activity, fragment: Any, screen: Any) {
    private val loader = host.classLoader
    private val preferenceKey = loader.loadClass("androidx.preference.Preference").getDeclaredField("u")
        .apply { isAccessible = true }
    private val flow = loader.loadClass("o.zzcpf")
    private val getFlow = flow.getMethod("d")
    private val setFlow = flow.getMethod("b", Any::class.java)
    private val viewModel = fragment.javaClass.getDeclaredField("h").apply { isAccessible = true }
        .get(fragment).let { loader.loadClass("o.zzbvt").getMethod("getValue").invoke(it)!! }
    private val revision = NativeFields.find(viewModel.javaClass, "c").get(viewModel)
    private val selection = NativeFields.find(viewModel.javaClass, "d").get(viewModel)
    private val selectionType = loader.loadClass("jp.syoboi.a2chMate.ui.setting.SettingPageViewModel$" + "ComponentActivity")
        .getDeclaredConstructor(String::class.java, Int::class.javaPrimitiveType).apply { isAccessible = true }
    private val prefix = "haiagaru.native.${sequence.incrementAndGet()}."
    private var listState: WeakReference<Any>? = null

    init { screens[screen] = WeakReference(this) }

    fun key(preference: Any, order: Int): String = (prefix + order).also { preferenceKey.set(preference, it) }
    fun invalidate() = setFlow.invoke(revision, (getFlow.invoke(revision) as Int) + 1)
    fun highlight(key: String) {
        setFlow.invoke(selection, selectionType.newInstance(key, (getFlow.invoke(revision) as Int) + 1))
    }

    fun scroll(position: Int) {
        val state = listState?.get() ?: return
        state.javaClass.getMethod("d", Int::class.javaPrimitiveType, Int::class.javaPrimitiveType)
            .invoke(state, position, 0)
    }

    /** The stock list prefixes each option's preference key with "item:". */
    fun optionAt(y: Float): String? {
        val state = listState?.get() ?: return null
        try {
            val value = NativeFields.find(state.javaClass, "m").get(state)
            val layout = loader.loadClass("o.ada").getMethod("c").invoke(value) ?: return null
            val items = layout.javaClass.getMethod("g").invoke(layout) as? List<*> ?: return null
            // Item offsets are relative to the lazy list viewport, below its app bar.
            val contentY = y - (layout.javaClass.getMethod("a").invoke(layout) as Int)
            for (item in items.filterNotNull()) {
                val offset = item.javaClass.getMethod("c").invoke(item) as Int
                val height = item.javaClass.getMethod("a").invoke(item) as Int
                if (contentY < offset || contentY >= offset + height) continue
                val key = item.javaClass.getMethod("b").invoke(item) as? String ?: return null
                return key.takeIf { it.startsWith("item:" + prefix) }?.removePrefix("item:")
            }
        } catch (error: ReflectiveOperationException) {
            android.util.Log.w("Haiagaru", "Could not locate the pressed settings row", error)
        }
        return null
    }

    fun toggle(key: String, widget: CompoundButton, changed: () -> Unit): Toggle {
        toggles.entries.removeAll { it.value.get() == null }
        return Toggle(key, widget, changed).also { toggles[key] = WeakReference(it) }
    }

    internal class Toggle(private val key: String, private val widget: CompoundButton, private val changed: () -> Unit) {
        @Volatile private var value = widget.isChecked
        private val listeners = java.util.concurrent.CopyOnWriteArraySet<SharedPreferences.OnSharedPreferenceChangeListener>()
        private var view: SharedPreferences? = null

        fun sync() {
            if (value == widget.isChecked) return
            value = widget.isChecked
            view?.let { prefs -> listeners.forEach { it.onSharedPreferenceChanged(prefs, key) } }
        }

        fun preferences(original: SharedPreferences): SharedPreferences = view ?: object : SharedPreferences by original {
            override fun contains(other: String?) = other == key
            override fun getBoolean(other: String?, default: Boolean) = if (other == key) value else default
            override fun registerOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
                listeners.add(listener)
            }
            override fun unregisterOnSharedPreferenceChangeListener(listener: SharedPreferences.OnSharedPreferenceChangeListener) {
                listeners.remove(listener)
            }
            override fun edit(): SharedPreferences.Editor = object : SharedPreferences.Editor by original.edit() {
                private var pending: Boolean? = null
                override fun putBoolean(other: String?, desired: Boolean): SharedPreferences.Editor {
                    if (other == key) pending = desired
                    return this
                }
                override fun apply() { commit() }
                override fun commit(): Boolean {
                    val desired = pending ?: return false
                    if (widget.isEnabled && widget.isChecked != desired) widget.performClick()
                    changed()
                    sync()
                    return widget.isChecked == desired
                }
            }
        }.also { view = it }
    }

    companion object {
        private val sequence = AtomicInteger()
        private val screens = WeakHashMap<Any, WeakReference<StockSettings242>>()
        private val models = WeakHashMap<Any, WeakReference<StockSettings242>>()
        private val toggles = mutableMapOf<String, WeakReference<Toggle>>()

        fun checkbox(original: SharedPreferences, key: String): SharedPreferences =
            if (!key.startsWith("haiagaru.native.")) original
            else toggles[key]?.get()?.preferences(original) ?: original

        fun model(screen: Any, rendered: Any) {
            if (screens.isEmpty()) return
            screens[screen]?.let { models[rendered] = it }
        }

        fun list(model: Any, state: Any) {
            if (models.isEmpty()) return
            models[model]?.get()?.listState = WeakReference(state)
        }
    }
}
