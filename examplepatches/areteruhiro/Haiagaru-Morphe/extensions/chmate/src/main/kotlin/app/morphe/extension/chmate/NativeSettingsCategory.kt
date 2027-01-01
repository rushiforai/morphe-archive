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
    private val categoryHeader = loader.loadClass("androidx.preference.PreferenceCategory")
        .getConstructor(Context::class.java, AttributeSet::class.java)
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
    private val flatIndex = android.os.Build.VERSION.SDK_INT <= 27
    private val categories = if (rootPage) settingsGroups(host) else emptyList()
    private val categoryHeadings by lazy(LazyThreadSafetyMode.NONE) {
        categories.associateWith { category ->
            SettingsSection.add(LinearLayout(host), category.title(english),
                if (english) category.enSummary else category.summary, false)
        }
    }
    private val categoryBodies = mutableMapOf<SettingsGroup, LinearLayout>()
    private fun settingsForm(source: String) = Haiagaru.settingsCategory(host, source).also { form ->
        prepareSettingsBindings(form)
        OptionalRuntimeAssets.bindSettingsRefresh(form) { scheduleRefresh() }
    }

    private fun categoryBody(category: SettingsGroup) =
        categoryBodies.getOrPut(category) { settingsForm(category.source) }
    private val destinationsByControl = mutableMapOf<View, SettingsGroup>()
    private val categoryIntentSetter by lazy(LazyThreadSafetyMode.NONE) {
        preference.getMethod(when (version) { 191 -> "HQ_"; 226 -> "a"; else -> "d" }, Intent::class.java)
    }
    private val categoryDetails = categories.associateWith { category ->
        // This control only provides an action and identity. ChMate renders the actual row.
        View(host).apply {
            destinationsByControl[this] = category
            setOnClickListener { host.startActivity(NativeSettingsPage.categoryIntent(host, category.source, "")) }
        }
    }
    private val model by lazy(LazyThreadSafetyMode.NONE) {
        if (rootPage) null else settingsForm(source)
    }
    private var detailDestinations = emptyMap<View, String>()
    private var query = host.intent.getStringExtra(NativeSettingsPage.CATEGORY_QUERY).orEmpty().take(160)
    private var inlineSearch: EditText? = null
    private var optionAttachList: ViewGroup? = null
    private var optionAttachListener: Any? = null
    private var optionGlobalLayoutListener: ViewTreeObserver.OnGlobalLayoutListener? = null
    private val searchWatcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            val next = s?.toString().orEmpty().take(160)
            if (query == next) return
            query = next
            surface?.removeCallbacks(loadSearchCategory)
            searchMatches.clear()
            searchOrder = emptyList()
            scheduleRefresh(if (next.isBlank()) 0L else 110L)
        }
        override fun afterTextChanged(s: Editable?) = Unit
    }
    private val copyPath = Button(host).apply {
        text = if (english) "Copy settings hierarchy" else "階層をコピー"
        setOnClickListener {
            val body = model
            val hierarchy = if (body != null) SettingsCopy.hierarchy(NativeSettingsPage.title(source, english), body)
            else categories.joinToString("\n") { category ->
                SettingsCopy.hierarchy(category.title(english), categoryBody(category))
            }
            SettingsCopy.copy(host, "Haiagaru設定\n$hierarchy")
        }
    }
    private val homeSearchActions by lazy(LazyThreadSafetyMode.NONE) {
        if (rootPage) settingsHomeSearchActions(host, english) {
            SettingsImportActivity.chooseFile(host)
        } else emptyList()
    }


    private val mounted = mutableListOf<Row>()
    private val rows = mutableMapOf<View, Row>()
    private var rootActions = emptyList<Any>()
    private var rootActionsVisible = true
    private var nextOrder = 10
    private var surface: View? = null
    private var blink: View? = null
    private var pendingHighlight: View? = null
    private val preferences = settingsScreenPreferences(host)
    private val searchTexts = object : LinkedHashMap<String, SettingsSearchTerms.SearchText>(64, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, SettingsSearchTerms.SearchText>?): Boolean =
            size > 2048
    }
    private var customizedKeys: Set<String>? = null
    private var settingsChanged = false
    private var searchOrder = emptyList<SettingsGroup>()
    // Retain only matches during the incremental category load. A normal
    // refresh rebuilds them from the live form after values or the query change.
    private val searchMatches = mutableMapOf<SettingsGroup, List<RankedSetting>>()
    private data class RankedSetting(val item: BoundSetting, val rank: Int)
    private val loadingNotice by lazy(LazyThreadSafetyMode.NONE) { View(host).apply { isEnabled = false } }
    private val searchNotice by lazy(LazyThreadSafetyMode.NONE) { View(host).apply { isEnabled = false } }
    private val categoryNames by lazy(LazyThreadSafetyMode.NONE) {
        categories.associate { it.source to it.title(english) }
    }
    private val loadSearchCategory = Runnable {
        if (surface == null || host.isFinishing || query.isBlank()) return@Runnable
        val started = android.os.SystemClock.uptimeMillis()
        for (category in searchOrder) {
            if (category in categoryBodies) continue
            categoryBody(category)
            if (android.os.SystemClock.uptimeMillis() - started >= 8) break
        }
        // Category creation can register additional setting defaults.
        customizedKeys = null
        refresh(reuseSearchMatches = true)
    }
    private val update = Runnable {
        // Some numeric/button settings persist outside the primary Haiagaru
        // preferences file. Recompute preset-difference markers after every
        // scheduled refresh so those controls update their * immediately.
        customizedKeys = null
        refresh()
    }
    private fun scheduleRefresh(delay: Long = 32L) {
        surface?.let {
            it.removeCallbacks(update)
            it.postDelayed(update, delay)
        }
    }

    private fun scheduleSettingRefresh(delay: Long = 32L) {
        // Native Preference rows can commit their value before the form's
        // SharedPreferences listener runs (notably on the 242 host). Drop the
        // preset-difference snapshot on the row callback as well, so the * is
        // recalculated in the same refresh that updates the displayed value.
        customizedKeys = null
        scheduleRefresh(delay)
    }

    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        settingsChanged = true
        customizedKeys = null
        searchMatches.clear()
        scheduleRefresh()
    }
    private val themedContext = context
    private var insetView: View? = null
    private var originalPadding: IntArray? = null

    private class Row(val view: View, val label: String, val native: Any, val toggle: Boolean,
        var key: String?, val state: StockSettings242.Toggle?) {
        var initialized = false
        var renderedTitle: String? = null
        var renderedDescription: String? = null
        var renderedEnabled = true
        var renderedChecked: Boolean? = null
        var order: Int = -1
        var parent: Any? = null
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
        if (rootPage) refresh()
    }

    fun attach(view: View) {
        surface = view
        if (stock242 == null) {
            installOptionLongPress(view)
            enableFullPreferenceTitles(view)
            if (optionAttachList == null) {
                optionGlobalLayoutListener = ViewTreeObserver.OnGlobalLayoutListener {
                    if (surface === view) bindVisibleOptionLongPress(view)
                }.also(view.viewTreeObserver::addOnGlobalLayoutListener)
            }
        }
        bindSearchField(view)
        applyLegacyActionBarInset(view)
        preferences.forEach { it.registerOnSharedPreferenceChangeListener(listener) }
        Haiagaru.onSettingsResume(host)
        if (!rootPage || query.isNotBlank()) view.postOnAnimation {
            // Allow ChMate to present the destination before inflating its settings.
            view.post {
                if (surface !== view || host.isFinishing) return@post
                refresh()
                if (highlight.isNotEmpty()) reveal(view)
            }
        }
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
        view.removeCallbacks(update)
        view.removeCallbacks(loadSearchCategory)
        searchMatches.clear()
        preferences.forEach { it.unregisterOnSharedPreferenceChangeListener(listener) }
        NativeSettingsSearchBar.remove(host, view)
        if (insetView === view) {
            originalPadding?.let { view.setPadding(it[0], it[1], it[2], it[3]) }
            originalPadding = null
            insetView = null
        }
        if (settingsChanged) {
            settingsChanged = false
            NativeSettingsPage.scheduleHomeRefresh()
        }
    }

    /** Let long option names wrap instead of being clipped to one line. */
    private fun updatePreferenceTitles(node: View) {
        fun updateTitles(node: View) {
            if (node.id == android.R.id.title && node is TextView &&
                (node.maxLines == 1 || node.ellipsize != null)) {
                node.setSingleLine(false)
                node.maxLines = Int.MAX_VALUE
                node.ellipsize = null
                node.requestLayout()
            }
            if (node is ViewGroup) for (index in 0 until node.childCount) updateTitles(node.getChildAt(index))
        }
        updateTitles(node)
    }

    private fun enableFullPreferenceTitles(view: View) {
        val list = NativeSettingsNavigation.recycler(view) ?: return
        // The child-attach callback handles rows as they are recycled. Preparing
        // only the visible rows here avoids a recursive tree walk on every list
        // layout, which otherwise repeats while settings are scrolled or animated.
        for (index in 0 until list.childCount) {
            val child = list.getChildAt(index)
            updatePreferenceTitles(child)
            bindOptionLongPress(child, view)
        }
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
                        root.post {
                            if (surface === root) {
                                updatePreferenceTitles(child)
                                bindOptionLongPress(child, root)
                            }
                        }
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
                val label = node.text?.toString()?.withoutChangedSettingMarker()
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
        (target.view.getTag(SettingsSection.SEARCH_OPEN_TAG) as? Runnable)?.let {
            it.run()
            return
        }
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
        val title = itemView.findViewById<TextView>(android.R.id.title)?.text?.toString()?.withoutChangedSettingMarker() ?: return
        val list = optionAttachList ?: NativeSettingsNavigation.recycler(root)
        if (mounted.none { it.label == title && it.view !is SettingsSection }) return
        itemView.setOnLongClickListener {
            val currentTitle = itemView.findViewById<TextView>(android.R.id.title)?.text?.toString()?.withoutChangedSettingMarker()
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

    fun usesLegacyBackKey(): Boolean = version == 226

    private fun bindSearchField(view: View) {
        val hint = if (rootPage) {
            if (english) "Search settings" else "設定を検索"
        } else if (english) "Search settings in this category" else "この画面の設定を検索"
        val field = NativeSettingsSearchBar.mount(host, fragment, view, hint) ?: return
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
        val native = when {
            isToggle -> toggle.newInstance(themedContext, null)
            control is SettingsSection -> categoryHeader.newInstance(themedContext, null)
            else -> plain.newInstance(themedContext)
        }
        nextOrder++
        val key = stock242?.key(native, nextOrder)
        val state = if (control is CompoundButton && isToggle && key != null)
            checkNotNull(stock242).toggle(key, control) {
                scheduleSettingRefresh()
            } else null
        val category = destinationsByControl[control]
        if (category != null) {
            categoryIntentSetter.invoke(native, NativeSettingsPage.categoryIntent(host, category.source, ""))
        }
        if (isToggle && state == null) change.invoke(native, callback(changeType) { args ->
            val desired = args[1] as Boolean
            val button = control as CompoundButton
            if (button.isEnabled && button.isChecked != desired) button.performClick()
            // Let the native row commit its state first, then update dependent rows.
            scheduleSettingRefresh()
            button.isChecked == desired
        }) else if (!isToggle && control !is SettingsSection) click.invoke(native, callback(clickType) {
            if (item.available() && control.isEnabled) {
                android.os.Handler(android.os.Looper.getMainLooper()).post {
                    if (!host.isFinishing && !host.isDestroyed) activate(item)
                }
            }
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

    private fun refresh() = refresh(reuseSearchMatches = false)

    private fun refresh(reuseSearchMatches: Boolean) {
        if (!reuseSearchMatches) searchMatches.clear()
        val indexOnly = rootPage && !flatIndex && query.isBlank()
        val terms = query.takeIf { it.isNotBlank() }?.let { SettingsSearchTerms.Query(it) }
        if (rootPage && !flatIndex && terms != null && categoryBodies.size < categories.size) {
            if (searchOrder.isEmpty()) searchOrder = categories.prioritizedForSearch(terms, english, searchTexts)
            surface?.let {
                it.removeCallbacks(loadSearchCategory)
                it.postOnAnimation(loadSearchCategory)
            }
        }
        var changed = false
        fun flatten(items: List<BoundSetting>): List<BoundSetting> = buildList {
            fun appendRows(rows: List<BoundSetting>) {
                for (row in rows) {
                    add(row)
                    row.children?.let(::appendRows)
                }
            }
            appendRows(items)
        }
        val copy = BoundSetting(copyPath, copyPath.text.toString())
        val body = model
        val displayed = when {
            rootPage && !flatIndex && terms != null -> {
                val ranked = List(5) { mutableListOf<BoundSetting>() }
                val destinations = mutableMapOf<View, String>()
                fun addIfMatched(item: BoundSetting) {
                    if (item.available()) item.searchRank(terms, searchTexts)?.let { ranked[it].add(item) }
                }
                for (category in categories) {
                    categoryBodies[category]?.let { form ->
                        val matches = searchMatches.getOrPut(category) {
                            // Index collapsed subsections too. Search should find a setting
                            // even when its parent section has not been expanded yet.
                            searchableSettingsRows(form).mapNotNull { item ->
                                item.searchRank(terms, searchTexts)?.let { RankedSetting(item, it) }
                            }
                        }
                        for ((item, rank) in matches) {
                            destinations[item.control] = category.source
                            ranked[rank].add(item)
                        }
                    }
                    addIfMatched(detailRow(category))
                }
                addIfMatched(copy)
                homeSearchActions.forEach(::addIfMatched)
                detailDestinations = destinations
                ranked.flatten()
            }
            else -> {
                val visibleItems = when {
                    body != null -> (if (terms != null) searchableSettingsRows(body)
                        else flatten(settingsRows(body))) + copy
                    indexOnly -> {
                        detailDestinations = emptyMap()
                        categories.map { category ->
                            BoundSetting(categoryDetails.getValue(category), category.title(english),
                                description = if (english) category.enSummary else category.summary)
                        } + copy
                    }
                    else -> {
                        val destinations = mutableMapOf<View, String>()
                        val items = categories.flatMap { category ->
                            val options = if (terms != null) searchableSettingsRows(categoryBody(category))
                                else flatten(settingsRows(categoryBody(category)))
                            val details = detailRow(category)
                            if (query.isBlank()) {
                                val heading = BoundSetting(categoryHeadings.getValue(category), category.title(english),
                                    description = if (english) category.enSummary else category.summary)
                                listOf(heading) + options + details
                            } else {
                                for (row in options) destinations[row.control] = category.source
                                options + details
                            }
                        }
                        detailDestinations = destinations
                        items + copy + if (query.isBlank()) emptyList() else homeSearchActions
                    }
                }
                if (terms == null) visibleItems else {
                    val ranked = List(5) { mutableListOf<BoundSetting>() }
                    for (item in visibleItems) {
                        item.searchRank(terms, searchTexts)?.let { ranked[it].add(item) }
                    }
                    ranked.flatten()
                }
            }
        }
        val customized = if (indexOnly) emptySet() else
            customizedKeys ?: SettingsProfiles.customizedKeys(host).also { customizedKeys = it }
        val showActions = query.isBlank()
        if (rootActionsVisible != showActions) {
            rootActionsVisible = showActions
            rootActions.forEach { if (showActions) add.invoke(screen, it) else remove.invoke(screen, it) }
            changed = true
        }
        val results = if (terms != null && displayed.isEmpty()) {
            val loading = rootPage && !flatIndex && categoryBodies.size < categories.size
            val message = when {
                loading -> if (english) "Searching…" else "検索中…"
                !rootPage -> if (english) "No matches here. Go back to search all settings."
                    else "このカテゴリに該当する設定はありません。戻ると全カテゴリを検索できます。"
                else -> if (english) "No settings found. Try a shorter word."
                    else "見つかりませんでした。短い言葉で探してみてください。"
            }
            listOf(BoundSetting(if (loading) loadingNotice else searchNotice, message))
        } else displayed
        val visible = results.mapIndexed { index, item ->
                var row = row(item)
                val view = row.view
                val value = when (view) {
                    is Spinner -> view.selectedItem?.toString().orEmpty()
                    is EditText -> if ((view.inputType and android.text.InputType.TYPE_MASK_VARIATION) in passwordTypes) "" else view.text.toString()
                    is SeekBar -> view.progress.toString()
                    is SettingsSection -> if (!view.available.asBoolean) view.unavailableMessage else ""
                    else -> ""
                }
                val button = if (row.toggle) view as CompoundButton else null
                val isChecked = button?.isChecked
                val custom = SettingsProfiles.hasChangedSetting(view, customized)
                val renderedTitle = if (custom) "${item.label} *" else item.label
                val categoryName = if (terms != null && rootPage)
                    detailDestinations[view]?.let { categoryNames[it] } else null
                val context = categoryName.orEmpty()
                val description = listOf(context, value, item.description)
                    .filter { it.isNotBlank() }.joinToString("\n\n").ifEmpty { null }
                // The 242 Compose host snapshots a Preference's title when it
                // creates the LazyColumn item. Mutating the same object and
                // bumping the list revision leaves the visible row stale. Use
                // a fresh Preference identity when the changed marker flips;
                // the normal mounted-list diff below swaps it into the screen.
                if (stock242 != null && row.initialized && row.renderedTitle != renderedTitle) {
                    rows.remove(view)
                    row = row(item)
                }
                // Apply the order to the replacement too, before it is mounted.
                val desiredOrder = index + 10
                if (row.order != desiredOrder) {
                    order.invoke(row.native, desiredOrder)
                    row.order = desiredOrder
                    changed = true
                }
                if (!row.initialized || row.renderedTitle != renderedTitle) {
                    title.invoke(row.native, renderedTitle)
                    row.renderedTitle = renderedTitle
                    changed = true
                }
                if (!row.initialized || row.renderedDescription != description) {
                    summary.invoke(row.native, description)
                    row.renderedDescription = description
                    changed = true
                }
                if (!row.initialized || row.renderedEnabled != item.enabled) {
                    enabled.invoke(row.native, item.enabled)
                    row.renderedEnabled = item.enabled
                    changed = true
                }
                if (isChecked != null && (!row.initialized || row.renderedChecked != isChecked)) {
                    checked.invoke(row.native, isChecked)
                    row.state?.sync()
                    row.renderedChecked = isChecked
                    changed = true
                }
                row.initialized = true
                row
        }
        // ChMate 242 renders a category only if it has children. Mount the
        // flattened section's options inside the native category on every host.
        var currentGroup = screen
        val parents = visible.associateWith { row ->
            if (row.view is SettingsSection) {
                currentGroup = row.native
                screen
            } else currentGroup
        }
        if (mounted != visible || visible.any { it.parent !== parents[it] }) {
            for (row in mounted.asReversed()) {
                if (row.parent == null || row.parent === parents[row]) continue
                remove.invoke(row.parent, row.native)
                row.parent = null
            }
            for (row in visible) {
                val parent = parents.getValue(row)
                if (row.parent === parent) continue
                add.invoke(parent, row.native)
                row.parent = parent
            }
            changed = true
            mounted.clear()
            mounted.addAll(visible)
        }
        if (changed) stock242?.invalidate()
        // RecyclerView can replace children after an adapter update without
        // changing its own bounds, so its layout-change callback is not enough
        // to install long-press handlers on newly bound search-result rows.
        if (stock242 == null) surface?.let { root -> root.post {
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

    private fun detailRow(category: SettingsGroup) = BoundSetting(categoryDetails.getValue(category),
        if (english) "${category.title(true)} details" else "${category.title(false)}の詳細設定")

    private fun activate(item: BoundSetting) {
        when (val control = item.control) {
            is SettingsSection -> return
            is Spinner -> android.app.AlertDialog.Builder(host).setTitle(item.label)
                .setSingleChoiceItems(Array(control.count) { control.getItemAtPosition(it).toString() },
                    control.selectedItemPosition) { dialog, choice ->
                    control.setSelection(choice)
                    control.onItemSelectedListener?.onItemSelected(control, null, choice, control.getItemIdAtPosition(choice))
                    dialog.dismiss()
                    scheduleSettingRefresh()
                }.setNegativeButton(android.R.string.cancel, null).show()
            is EditText, is SeekBar, is ImageView -> HaiagaruDialog.Builder(host).setTitle(item.label)
                .setView(SettingsTabUi.composeView(host) {
                    HaiagaruUi.Theme {
                        val form = androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(item) }
                        BoundSettingRow(form.value) { form.value = item.refreshed() }
                    }
                }).setPositiveButton(android.R.string.ok, null).setOnDismissListener { scheduleSettingRefresh() }.show()
            in destinationsByControl -> { control.performClick() }
            is TextView -> {
                if (control.performClick()) { scheduleSettingRefresh(); return }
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
        scheduleSettingRefresh()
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
        revealLegacy(view, mounted[position], 0)
    }

    private fun revealLegacy(view: View, target: Row, attempt: Int) {
        if (surface !== view || host.isFinishing) return
        val position = mounted.indexOf(target)
        if (position < 0) return
        val list = NativeSettingsNavigation.recycler(view)
        val title = findTitle(view, target.label)
        if (title != null && title.isShown && title.getGlobalVisibleRect(android.graphics.Rect())) {
            var row: View = title
            var parent = title.parent
            var depth = 0
            while (parent is ViewGroup && depth++ < 10) {
                row = parent
                if (parent === list || parent.isClickable || parent.isLongClickable) break
                parent = parent.parent
            }
            if (row === list) row = title
            flashRow(row, null, position, -1, target.label)
            return
        }
        // Native preference adapters can publish new rows after refresh() returns.
        // Retry only for a requested highlight and only while its screen is attached.
        if (attempt >= 5) return
        if (list != null) NativeSettingsNavigation.scroll(list, position)
        view.postDelayed({ revealLegacy(view, target, attempt + 1) }, 100)
    }

    private fun findTitle(root: View, label: String): TextView? {
        if (root is TextView && root.id == android.R.id.title && root.text?.toString()?.withoutChangedSettingMarker() == label) return root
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
