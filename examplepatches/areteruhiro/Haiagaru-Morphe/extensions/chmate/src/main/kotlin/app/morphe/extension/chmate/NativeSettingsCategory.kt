package app.morphe.extension.chmate

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.CompoundButton
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Spinner
import android.widget.TextView
import java.lang.reflect.Proxy

/** Supplies Haiagaru settings to ChMate's own PreferenceScreen renderer. */
internal class NativeSettingsCategory(
    private val host: Activity,
    context: Context,
    private val screen: Any,
    private val version: Int,
    private val fragment: Any,
    private val source: String,
    private val highlight: String,
    private val english: Boolean,
    private val rootPage: Boolean = false,
) {
    private val loader = host.classLoader
    private val preference = loader.loadClass("androidx.preference.Preference")
    // Use the stock checkbox control in all three ChMate versions. The older
    // SwitchPreferenceCompat has a notably smaller touch target on the
    // Haiagaru category rows than ChMate's own checkbox preferences.
    private val switch = loader.loadClass("androidx.preference.CheckBoxPreference")
    private val group = loader.loadClass("androidx.preference.PreferenceGroup")
    private val plain = preference.getConstructor(Context::class.java)
    private val toggle = switch.getConstructor(Context::class.java, AttributeSet::class.java)
    private val title = preference.getMethod(if (version == 242) "b" else "e", CharSequence::class.java)
    private val summary = preference.getMethod(if (version == 191) "c" else "d", CharSequence::class.java)
    private val order = preference.getMethod(when (version) { 191 -> "i"; 226 -> "h"; else -> "c" }, Int::class.javaPrimitiveType)
    private val enabled = preference.getMethod(if (version == 226) "e" else "c", Boolean::class.javaPrimitiveType)
    private val checked = switch.getMethod(if (version == 242) "b" else "d", Boolean::class.javaPrimitiveType)
    private val clickType = loader.loadClass("androidx.preference.Preference$" +
        when (version) { 191 -> "setContentView"; 226 -> "ComponentActivity"; else -> "IconCompatParcelizer" })
    private val changeType = loader.loadClass("androidx.preference.Preference$" +
        if (version == 242) "ComponentActivity" else "read")
    private val click = preference.getMethod(when (version) { 191 -> "a"; 226 -> "c"; else -> "e" }, clickType)
    private val change = preference.getMethod(when (version) { 191 -> "c"; 226 -> "b"; else -> "a" }, changeType)
    private val add = group.getMethod(if (version == 242) "c" else "e", preference)
    private val remove = group.getMethod(if (version == 242) "a" else "c", preference)
    private val find = group.getMethod(when (version) { 191 -> "a"; 226 -> "b"; else -> "e" }, CharSequence::class.java)
    private val stock242 = if (version == 242) StockSettings242(host, fragment, screen) else null
    private val categories = if (rootPage) settingsGroups() else emptyList()
    private val categoryHeadings = categories.associateWith { category ->
        SettingsSection.add(LinearLayout(host), category.title(english), category.enSummary.takeIf { english } ?: category.summary, false)
    }
    private val categoryBodies = categories.associateWith { category ->
        Haiagaru.settingsCategory(host, category.source).also(::prepareSettingsBindings)
    }
    private val categoryDetails = categories.associateWith { category ->
        Button(host).apply {
            text = if (english) "${category.title(true)} details" else "${category.title(false)}の詳細設定"
            setOnClickListener { host.startActivity(NativeSettingsPage.categoryIntent(host, category.source, "")) }
        }
    }
    private val model = if (rootPage) null else Haiagaru.settingsCategory(host, source).also(::prepareSettingsBindings)
    private var detailDestinations = emptyMap<View, String>()
    private var query = host.intent.getStringExtra(NativeSettingsPage.CATEGORY_QUERY).orEmpty().take(160)
    private var inlineSearch: EditText? = null
    private var optionAttachList: ViewGroup? = null
    private var optionAttachListener: Any? = null
    private var optionGlobalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private val searchWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            query = s?.toString().orEmpty().take(160)
            surface?.let { it.removeCallbacks(update); it.post(update) }
        }
        override fun afterTextChanged(s: Editable?) = Unit
    }
    private val copyPath = Button(host).apply {
        text = if (english) "Copy settings hierarchy" else "階層をコピー"
        setOnClickListener {
            val hierarchy = if (model != null) SettingsCopy.hierarchy(NativeSettingsPage.title(source, english), model)
            else categoryBodies.entries.joinToString("\n") { (category, body) ->
                SettingsCopy.hierarchy(category.title(english), body)
            }
            SettingsCopy.copy(host, "Haiagaru設定\n$hierarchy")
        }
    }
    private val homeSearchActions = if (rootPage) settingsHomeSearchActions(host, english) {
        SettingsImportActivity.chooseFile(host)
    } else emptyList()


    private val mounted = mutableListOf<Row>()
    private val rows = mutableMapOf<View, Row>()
    private var rootActions = emptyList<Any>()
    private var rootActionsVisible = true
    private var nextOrder = 10
    private var surface: View? = null
    private var blink: View? = null
    private var pendingHighlight: View? = null
    private var titleLayoutListener: View.OnLayoutChangeListener? = null
    private val preferences = settingsScreenPreferences(host)
    private val update = Runnable { refresh() }
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        surface?.let { it.removeCallbacks(update); it.post(update) }
    }
    private val themedContext = context
    private var insetView: View? = null
    private var originalPadding: IntArray? = null

    private class Row(val view: View, val label: String, val native: Any, val toggle: Boolean,
        val key: String?, val state: StockSettings242.Toggle?) {
        var rendered: List<Any?>? = null
        var order: Int = -1
    }

    fun bind(pageTitle: String) {
        if (!rootPage) {
            listOf("version", "updates", "appearance", "quick").forEach { key ->
                find.invoke(screen, "haiagaru.settings.$key")?.let { remove.invoke(screen, it) }
            }
        } else {
            rootActions = listOf("version", "updates", "appearance", "quick").mapNotNull { key ->
                find.invoke(screen, "haiagaru.settings.$key")
            }
        }
        title.invoke(screen, pageTitle)
        host.title = pageTitle
        refresh()
    }

    fun attach(view: View) {
        surface = view
        installOptionLongPress(view)
        optionGlobalLayoutListener?.let { previous ->
            if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnGlobalLayoutListener(previous)
        }
        optionGlobalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
            if (surface === view) bindVisibleOptionLongPress(view)
        }.also(view.viewTreeObserver::addOnGlobalLayoutListener)
        view.post { if (surface === view) bindVisibleOptionLongPress(view) }
        enableFullPreferenceTitles(view)
        bindSearchField(view)
        applyLegacyActionBarInset(view)
        preferences.forEach { it.registerOnSharedPreferenceChangeListener(listener) }
        Haiagaru.onSettingsResume(host)
        if (highlight.isNotEmpty()) view.post { reveal(view) }
    }

    fun detach(view: View) {
        if (surface !== view) return
        surface = null
        blink = null
        pendingHighlight = null
        inlineSearch?.removeTextChangedListener(searchWatcher)
        inlineSearch = null
        optionAttachList?.let { list ->
            optionAttachListener?.let { callback ->
                try {
                    val listenerType = loader.loadClass("androidx.recyclerview.widget.RecyclerView\$OnChildAttachStateChangeListener")
                    list.javaClass.getMethod("removeOnChildAttachStateChangeListener", listenerType).invoke(list, callback)
                } catch (_: ReflectiveOperationException) { }
            }
        }
        optionAttachList = null
        optionAttachListener = null
        optionGlobalLayoutListener?.let { listener ->
            if (view.viewTreeObserver.isAlive) view.viewTreeObserver.removeOnGlobalLayoutListener(listener)
        }
        optionGlobalLayoutListener = null
        titleLayoutListener?.let { listener -> NativeSettingsNavigation.recycler(view)?.removeOnLayoutChangeListener(listener) }
        titleLayoutListener = null
        view.removeCallbacks(update)
        preferences.forEach { it.unregisterOnSharedPreferenceChangeListener(listener) }
        NativeSettingsSearchBar.remove(host)
        if (insetView === view) {
            originalPadding?.let { view.setPadding(it[0], it[1], it[2], it[3]) }
            originalPadding = null
            insetView = null
        }
        Haiagaru.settingsClosed()
    }

    /** Let long option names wrap instead of being clipped to one line. */
    private fun enableFullPreferenceTitles(view: View) {
        val list = NativeSettingsNavigation.recycler(view) ?: return
        fun updateTitles(node: View) {
            if (node.id == android.R.id.title && node is TextView &&
                (node.isSingleLine || node.maxLines == 1 || node.ellipsize != null)) {
                node.setSingleLine(false)
                node.maxLines = Int.MAX_VALUE
                node.ellipsize = null
                node.requestLayout()
            }
            if (node is ViewGroup) for (index in 0 until node.childCount) updateTitles(node.getChildAt(index))
        }
        val listener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ ->
            bindSearchField(view)
            for (index in 0 until list.childCount) {
                val child = list.getChildAt(index)
                updateTitles(child)
                bindOptionLongPress(child, view)
            }
        }
        titleLayoutListener = listener
        list.addOnLayoutChangeListener(listener)
        list.post { for (index in 0 until list.childCount) {
            val child = list.getChildAt(index)
            updateTitles(child)
            bindOptionLongPress(child, view)
        } }
    }

    /** Bind handlers when RecyclerView creates/reuses a preference row. */
    private fun installOptionLongPress(root: View) {
        val list = NativeSettingsNavigation.recycler(root) ?: return
        if (optionAttachList === list) return
        val listenerType = try {
            loader.loadClass("androidx.recyclerview.widget.RecyclerView\$OnChildAttachStateChangeListener")
        } catch (_: ClassNotFoundException) { return }
        val callback = Proxy.newProxyInstance(loader, arrayOf(listenerType)) { proxy, method, args ->
            when (method.name) {
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args?.firstOrNull()
                "toString" -> "HaiagaruSettingsLongPress"
                "onChildViewAttachedToWindow" -> {
                    (args?.firstOrNull() as? View)?.let { child ->
                        root.post { if (surface === root) bindOptionLongPress(child, root) }
                    }
                    null
                }
                else -> null
            }
        }
        try {
            list.javaClass.getMethod("addOnChildAttachStateChangeListener", listenerType).invoke(list, callback)
            optionAttachList = list
            optionAttachListener = callback
        } catch (error: ReflectiveOperationException) {
            android.util.Log.w("Haiagaru", "Could not observe native settings rows", error)
        }
    }

    private fun bindVisibleOptionLongPress(root: View) {
        fun visit(node: View) {
            if (node is TextView && node.id == android.R.id.title) {
                val label = node.text?.toString()?.removePrefix(CUSTOM_MARKER)
                if (label != null && mounted.any { it.label == label && it.view !is SettingsSection }) {
                    var row: View = node
                    var parent = node.parent
                    var depth = 0
                    while (parent is ViewGroup && depth++ < 10) {
                        if (parent.isClickable || parent.isLongClickable) { row = parent; break }
                        parent = parent.parent
                    }
                    bindOptionLongPress(row, root)
                }
            }
            if (node is ViewGroup) for (index in 0 until node.childCount) visit(node.getChildAt(index))
        }
        visit(root)
    }

    private var pressedOption: Row? = null
    private var pressedX = 0f
    private var pressedY = 0f

    fun touch(event: MotionEvent): Boolean {
        val stock = stock242 ?: return false
        val root = surface ?: return false
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                pressedOption = null
                val at = IntArray(2).also(root::getLocationOnScreen)
                val x = event.rawX - at[0]
                val y = event.rawY - at[1]
                if (x < 0 || x >= root.width || y < 0 || y >= root.height) return false
                val search = inlineSearch
                if (search != null) {
                    val searchAt = IntArray(2).also(search::getLocationOnScreen)
                    if (event.rawY >= searchAt[1] && event.rawY < searchAt[1] + search.height) return false
                }
                val key = stock.optionAt(y) ?: return false
                pressedOption = mounted.firstOrNull { it.key == key && it.view !is SettingsSection }
                pressedX = event.rawX
                pressedY = event.rawY
            }
            MotionEvent.ACTION_MOVE -> {
                val slop = ViewConfiguration.get(host).scaledTouchSlop
                if (kotlin.math.abs(event.rawX - pressedX) > slop || kotlin.math.abs(event.rawY - pressedY) > slop)
                    pressedOption = null
            }
            MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_POINTER_DOWN -> pressedOption = null
            MotionEvent.ACTION_UP -> {
                val target = pressedOption
                pressedOption = null
                if (target != null && target in mounted &&
                    event.eventTime - event.downTime >= ViewConfiguration.getLongPressTimeout()) {
                    root.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                    showOption(target, root)
                    return true
                }
            }
        }
        return false
    }

    private fun showOption(target: Row, root: View) {
        val category = detailDestinations[target.view]
        if (category != null) {
            host.startActivity(NativeSettingsPage.categoryIntent(host, category, target.label))
            return
        }
        pendingHighlight = target.view
        inlineSearch?.let { search ->
            if (search.text.isNotEmpty()) search.setText("")
            val input = host.getSystemService(Activity.INPUT_METHOD_SERVICE)
                as? android.view.inputmethod.InputMethodManager
            input?.hideSoftInputFromWindow(search.windowToken, 0)
            search.clearFocus()
        } ?: run { query = "" }
        root.post { if (surface === root) refresh() }
    }

    /** Long-press a filtered option to clear the query, locate it in the full
     * category, and flash the exact ChMate preference row blue. */
    private fun bindOptionLongPress(itemView: View, root: View) {
        val title = itemView.findViewById<TextView>(android.R.id.title)?.text?.toString()?.removePrefix(CUSTOM_MARKER) ?: return
        val list = NativeSettingsNavigation.recycler(root)
        if (mounted.none { it.label == title && it.view !is SettingsSection }) return
        itemView.setOnLongClickListener {
            val currentTitle = itemView.findViewById<TextView>(android.R.id.title)?.text?.toString()?.removePrefix(CUSTOM_MARKER)
            val currentPosition = try {
                list?.javaClass?.getMethod("getChildAdapterPosition", View::class.java)
                    ?.invoke(list, itemView) as? Int
            } catch (_: ReflectiveOperationException) { null } ?: -1
            val target = mounted.getOrNull(currentPosition)?.takeIf { it.label == currentTitle }
                ?: mounted.firstOrNull { it.label == currentTitle && it.view !is SettingsSection }
                ?: return@setOnLongClickListener false
            showOption(target, root)
            true
        }
    }

    /** The 226 legacy host draws its action bar over android.R.id.content. */
    private fun applyLegacyActionBarInset(view: View) {
        if (version != 226) return
        val resources = host.resources
        val id = resources.getIdentifier("action_bar_container", "id", host.packageName)
            .takeIf { it != 0 } ?: resources.getIdentifier("action_bar_container", "id", "android")
        if (id == 0) return
        val bar = host.findViewById<View>(id) ?: return
        val viewLocation = IntArray(2)
        val barLocation = IntArray(2)
        view.getLocationOnScreen(viewLocation)
        bar.getLocationOnScreen(barLocation)
        val top = (barLocation[1] + bar.height - viewLocation[1]).coerceAtLeast(0)
        if (top <= view.paddingTop) return
        if (insetView !== view) {
            insetView = view
            originalPadding = intArrayOf(view.paddingLeft, view.paddingTop, view.paddingRight, view.paddingBottom)
        }
        view.setPadding(view.paddingLeft, top, view.paddingRight, view.paddingBottom)
    }

    private fun bindSearchField(view: View) {
        val hint = if (rootPage) {
            if (english) "Search settings" else "設定を検索"
        } else if (english) "Search settings in this category" else "この画面の設定を検索"
        val field = NativeSettingsSearchBar.mount(host, view, hint) ?: return
        if (inlineSearch === field) return
        inlineSearch?.removeTextChangedListener(searchWatcher)
        inlineSearch = field
        field.hint = hint
        field.contentDescription = hint
        field.setText(query)
        field.addTextChangedListener(searchWatcher)
    }

    private fun row(item: BoundSetting): Row = rows.getOrPut(item.control) {
        val control = item.control
        val isToggle = control is CompoundButton && control !is android.widget.RadioButton
        val native = if (isToggle) toggle.newInstance(themedContext, null) else plain.newInstance(themedContext)
        order.invoke(native, nextOrder++)
        val key = stock242?.key(native, nextOrder)
        val state = if (control is CompoundButton && isToggle && key != null)
            checkNotNull(stock242).toggle(key, control) {
                surface?.let { it.removeCallbacks(update); refresh() }
            } else null
        if (isToggle && state == null) change.invoke(native, callback(changeType) { args ->
            val desired = args[1] as Boolean
            val button = control as CompoundButton
            if (button.isEnabled && button.isChecked != desired) button.performClick()
            // Let the native row commit its state first, then update dependent rows.
            surface?.post(update)
            button.isChecked == desired
        }) else if (!isToggle && control !is SettingsSection) click.invoke(native, callback(clickType) {
            if (item.available() && control.isEnabled) activate(item)
            true
        })
        Row(control, item.label, native, isToggle, key, state)
    }

    private fun callback(type: Class<*>, action: (Array<out Any?>) -> Boolean): Any =
        Proxy.newProxyInstance(loader, arrayOf(type)) { proxy, method, args ->
            when (method.name) {
                "hashCode" -> System.identityHashCode(proxy)
                "equals" -> proxy === args?.firstOrNull()
                "toString" -> type.simpleName
                else -> action(args.orEmpty())
            }
        }

    private fun refresh() {
        val customized = SettingsProfiles.customizedKeys(host)
        var changed = false
        fun flatten(items: List<BoundSetting>): List<BoundSetting> =
            items.flatMap { listOf(it) + flatten(it.children.orEmpty()) }
        val copy = BoundSetting(copyPath, copyPath.text.toString())
        val visibleItems = if (model != null) flatten(settingsRows(model)) + copy else {
            val destinations = mutableMapOf<View, String>()
            val items = categoryBodies.flatMap { (category, body) ->
                val options = settingsRows(body)
                val detailsButton = categoryDetails.getValue(category)
                val details = BoundSetting(detailsButton, detailsButton.text.toString())
                if (query.isBlank()) {
                    val heading = BoundSetting(categoryHeadings.getValue(category), category.title(english),
                        description = if (english) category.enSummary else category.summary)
                    listOf(heading) + flatten(options) + details
                } else {
                    val searchable = flatten(options)
                    for (row in searchable) destinations[row.control] = category.source
                    searchable + details
                }
            }
            detailDestinations = destinations
            items + copy + if (query.isBlank()) emptyList() else homeSearchActions
        }
        val displayed = if (query.isBlank()) visibleItems else
            visibleItems.filter { it.available() }.mapNotNull { item -> item.searchRank(query)?.let { it to item } }
                .sortedBy { it.first }.map { it.second }
        val showActions = query.isBlank()
        if (rootActionsVisible != showActions) {
            rootActionsVisible = showActions
            rootActions.forEach { if (showActions) add.invoke(screen, it) else remove.invoke(screen, it) }
            changed = true
        }
        val visible = displayed.mapIndexed { index, item ->
                val row = row(item)
                val view = row.view
                val desiredOrder = index + 10
                if (row.order != desiredOrder) {
                    order.invoke(row.native, desiredOrder)
                    row.order = desiredOrder
                    changed = true
                }
                val value = when (view) {
                    is Spinner -> view.selectedItem?.toString().orEmpty()
                    is EditText -> if ((view.inputType and android.text.InputType.TYPE_MASK_VARIATION) in passwordTypes) "" else view.text.toString()
                    is SeekBar -> view.progress.toString()
                    is SettingsSection -> if (!view.available.asBoolean) view.unavailableMessage else ""
                    else -> ""
                }
                val button = if (row.toggle) view as CompoundButton else null
                val isChecked = button?.isChecked
                val settingKey = view.getTag(SettingLinkEntry.KEY_TAG) as? String
                val custom = settingKey != null && settingKey in customized
                val status = if (custom) {
                    if (english) "🟠 Custom value" else "🟠 個別設定"
                } else ""
                val description = listOf(status, value, item.description)
                    .filter { it.isNotBlank() }.joinToString("\n\n").ifEmpty { null }
                val rendered = listOf(item.label, description, item.enabled, isChecked)
                if (rendered != row.rendered) {
                    row.rendered = rendered
                    changed = true
                    title.invoke(row.native, item.label)
                    summary.invoke(row.native, description)
                    enabled.invoke(row.native, item.enabled)
                }
                if (isChecked != null) {
                    checked.invoke(row.native, isChecked)
                    row.state?.sync()
                }
                row
        }
        val wanted = visible.toSet()
        mounted.filterNot { it in wanted }.forEach { remove.invoke(screen, it.native) }
        val present = mounted.toSet()
        visible.filterNot { it in present }.forEach { add.invoke(screen, it.native) }
        changed = changed || mounted != visible
        mounted.clear()
        mounted.addAll(visible)
        if (changed) stock242?.invalidate()
        // RecyclerView can replace children after an adapter update without
        // changing its own bounds, so its layout-change callback is not enough
        // to install long-press handlers on newly bound search-result rows.
        surface?.let { root -> root.post {
            if (surface !== root) return@post
            val list = NativeSettingsNavigation.recycler(root) ?: return@post
            for (index in 0 until list.childCount) bindOptionLongPress(list.getChildAt(index), root)
        } }
        val target = pendingHighlight
        if (target != null && query.isBlank() && mounted.any { it.view === target }) {
            pendingHighlight = null
            surface?.let { root -> root.post { reveal(root, target) } }
        }
    }

    private fun activate(item: BoundSetting) {
        when (val control = item.control) {
            is SettingsSection -> return
            is Spinner -> android.app.AlertDialog.Builder(host).setTitle(item.label)
                .setSingleChoiceItems(Array(control.count) { control.getItemAtPosition(it).toString() },
                    control.selectedItemPosition) { dialog, choice ->
                    control.setSelection(choice)
                    control.onItemSelectedListener?.onItemSelected(control, null, choice, control.getItemIdAtPosition(choice))
                    dialog.dismiss()
                    refresh()
                }.setNegativeButton(android.R.string.cancel, null).show()
            is EditText, is SeekBar, is ImageView -> HaiagaruDialog.Builder(host).setTitle(item.label)
                .setView(SettingsTabUi.composeView(host) {
                    HaiagaruUi.Theme {
                        val form = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(item) }
                        BoundSettingRow(form.value) { form.value = item.refreshed() }
                    }
                }).setPositiveButton(android.R.string.ok, null).setOnDismissListener { refresh() }.show()
            is TextView -> {
                if (control.performClick()) { refresh(); return }
                val text = control.text as? android.text.Spanned
                val urls = text?.getSpans(0, text.length, android.text.style.URLSpan::class.java).orEmpty()
                if (urls.size == 1) host.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(urls[0].url)))
                else if (urls.isNotEmpty()) android.app.AlertDialog.Builder(host).setItems(
                    Array(urls.size) { urls[it].url }) { _, index ->
                    host.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(urls[index].url)))
                }.show()
            }
            else -> control.performClick()
        }
        refresh()
    }

    fun scrollEdge(view: View, bottom: Boolean) {
        try {
            if (stock242 != null) stock242.scroll(if (bottom) mounted.lastIndex.coerceAtLeast(0) else 0)
            else NativeSettingsNavigation.edge(view, bottom)
        } catch (error: ReflectiveOperationException) {
            android.util.Log.w("Haiagaru", "Could not scroll the settings category", error)
        }
    }

    private fun reveal(view: View, target: View? = null) {
        val position = if (target == null) mounted.indexOfFirst { it.label == highlight }
            else mounted.indexOfFirst { it.view === target }
        if (position < 0) return
        val rowLabel = mounted[position].label
        val stock = stock242
        if (stock != null) {
            mounted[position].key?.let(stock::highlight)
            return
        }
        val list = NativeSettingsNavigation.recycler(view)
        if (list != null) NativeSettingsNavigation.scroll(list, position)
        view.postDelayed({
            if (surface !== view) return@postDelayed
            var flashed = false
            if (list != null) for (index in 0 until list.childCount) {
                val child = list.getChildAt(index)
                val title = child.findViewById<TextView>(android.R.id.title)
                val childPosition = try {
                    list.javaClass.getMethod("getChildAdapterPosition", View::class.java).invoke(list, child) as Int
                } catch (_: ReflectiveOperationException) { -1 }
                if (childPosition >= 0 && childPosition != position) continue
                if (childPosition < 0 && title?.text?.toString()?.removePrefix(CUSTOM_MARKER) != rowLabel) continue
                flashRow(child, list, position, childPosition, rowLabel)
                flashed = true
                break
            }
            if (!flashed) {
                val title = findTitle(view, rowLabel) ?: return@postDelayed
                title.requestRectangleOnScreen(android.graphics.Rect(0, 0, title.width, title.height), true)
                var row: View = title
                var parent = title.parent
                var depth = 0
                while (parent is ViewGroup && depth++ < 10) {
                    row = parent
                    if (parent.isClickable || parent.isLongClickable) break
                    parent = parent.parent
                }
                flashRow(row, null, position, -1, rowLabel)
            }
        }, 100)
    }

    private fun findTitle(root: View, label: String): TextView? {
        if (root is TextView && root.id == android.R.id.title && root.text?.toString()?.removePrefix(CUSTOM_MARKER) == label) return root
        if (root is ViewGroup) for (index in 0 until root.childCount)
            findTitle(root.getChildAt(index), label)?.let { return it }
        return null
    }

    private fun flashRow(row: View, list: ViewGroup?, position: Int, childPosition: Int, label: String) {
        blink = row
        val original = row.foreground
        val tint = ColorDrawable(Color.argb(75, 68, 138, 255))
        repeat(7) { phase ->
            row.postDelayed({
                val currentPosition = if (list != null && childPosition >= 0) try {
                    list.javaClass.getMethod("getChildAdapterPosition", View::class.java).invoke(list, row) as Int
                } catch (_: ReflectiveOperationException) { -1 } else childPosition
                val currentTitle = findTitle(row, label)
                val stillTarget = if (childPosition >= 0) currentPosition == position
                    else row.isAttachedToWindow && currentTitle != null
                if (blink === row && stillTarget)
                    row.foreground = if (phase % 2 == 0 && phase != 6) tint else original
                else if (row.foreground === tint) row.foreground = original
            }, phase * 300L)
        }
    }

    private companion object {
        val passwordTypes = setOf(android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD,
            android.text.InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD,
            android.text.InputType.TYPE_TEXT_VARIATION_WEB_PASSWORD)
    }
}
