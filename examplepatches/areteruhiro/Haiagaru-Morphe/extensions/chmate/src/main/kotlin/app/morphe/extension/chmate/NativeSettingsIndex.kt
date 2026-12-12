package app.morphe.extension.chmate

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.text.Editable
import android.text.TextWatcher
import java.util.Locale

/** Filters the stock settings index in place; each category owns its own option search field. */
internal class NativeSettingsIndex(
    private val host: Activity,
    fragment: Any,
    private val screen: Any,
    version: Int,
) {
    private val loader = host.classLoader
    private val preference = loader.loadClass("androidx.preference.Preference")
    private val group = loader.loadClass("androidx.preference.PreferenceGroup")
    private val find = group.getMethod(when (version) { 191 -> "a"; 226 -> "b"; else -> "e" }, CharSequence::class.java)
    private val add = group.getMethod(if (version == 242) "c" else "e", preference)
    private val remove = group.getMethod(if (version == 242) "a" else "c", preference)
    private val setOrder = preference.getMethod(when (version) { 191 -> "i"; 226 -> "h"; else -> "c" }, Int::class.javaPrimitiveType)
    private val groups = settingsGroups()
    private val areas = mapOf(
        SettingsArea.THREADS to "THREADS",
        SettingsArea.TOOLS to "TOOLS",
        SettingsArea.APP to "APP",
    ).mapValues { (_, key) -> checkNotNull(find.invoke(screen, "haiagaru.settings.$key")) }
    private val quick = checkNotNull(find.invoke(screen, "haiagaru.settings.quick"))
    private val more = checkNotNull(find.invoke(screen, "haiagaru.settings.more"))
    private val version = checkNotNull(find.invoke(screen, "haiagaru.settings.version"))
    private val updates = checkNotNull(find.invoke(screen, "haiagaru.settings.updates"))
    private val originalAreaChildren = areas.keys.associateWith { area ->
        groups.filter { it.area == area }.map { entry ->
            checkNotNull(find.invoke(screen, "haiagaru.settings.${entry.source}"))
        }
    }
    private val stock242 = if (version == 242) StockSettings242(host, fragment, screen) else null
    private var field: EditText? = null
    private var list: ViewGroup? = null
    private var root: View? = null
    private val english = SettingsLanguage.text(
        host.getSharedPreferences(WacchoiSearchOptions.PREFS, 0).getString("settingsLanguage", "ja"),
        Locale.getDefault(), "ja", "en") == "en"
    private val quickTerms = "その他 プリセット 設定を共有 設定を読み込む サポート板 よくある質問 設定画面の表示方式 " +
        "Other preset share settings load settings support board frequently asked questions"
    private val updateTerms = "更新履歴 バージョン Haiagaru Patch update history version"
    private val moreTerms = "設定の詳細表示 説明付きの設定一覧 階層コピー 詳細検索 Detailed settings descriptions hierarchy copy"
    private var query = ""
    private var closed = false

    private val watcher = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            query = s?.toString().orEmpty().take(160)
            host.window.decorView.post { if (!closed) applyFilter() }
        }
        override fun afterTextChanged(s: Editable?) = Unit
    }

    fun attach(view: View) {
        closed = false
        root = view
        list = NativeSettingsNavigation.recycler(view)
        bindField()
        list?.addOnLayoutChangeListener(layoutListener)
        applyFilter()
    }

    fun detach() {
        closed = true
        list?.removeOnLayoutChangeListener(layoutListener)
        field?.removeTextChangedListener(watcher)
        field = null
        list = null
        root = null
        query = ""
        applyFilter()
        NativeSettingsSearchBar.remove(host)
    }

    private val layoutListener = View.OnLayoutChangeListener { _, _, _, _, _, _, _, _, _ -> bindField() }

    private fun bindField() {
        if (closed) return
        val current = NativeSettingsSearchBar.mount(host, root ?: return, if (english)
            "Search settings categories" else "設定カテゴリを検索") ?: return
        if (field === current) return
        field?.removeTextChangedListener(watcher)
        field = current
        current.hint = if (english) "Search settings categories" else "設定カテゴリを検索"
        current.contentDescription = if (english) "Search settings categories" else "設定カテゴリを検索"
        current.addTextChangedListener(watcher)
    }

    private fun matches(value: String, query: String) = SettingsSections.matches(value, query)

    private fun applyFilter() {
        if (closed && host.isFinishing) return
        val q = query.trim()
        val matchedGroups = groups.filter { entry ->
            matches("${entry.source} ${entry.title(english)} ${entry.summary} ${entry.en} ${entry.enSummary}", q)
        }
        val included = mutableListOf<Pair<Int, Any>>()
        if (q.isBlank() || matches(updateTerms, q)) {
            included += 1 to version
            included += 2 to updates
        }
        for ((area, node) in areas) {
            val areaName = if (english) area.en else area.ja
            val areaMatches = q.isNotBlank() && matches("$areaName ${area.ja} ${area.en}", q)
            val candidates = if (areaMatches) groups.filter { it.area == area }
                else matchedGroups.filter { it.area == area }
            val wanted = candidates.map { it.source }.toSet()
            replaceChildren(area, node, wanted, areaMatches || q.isBlank())
            if (q.isBlank() || candidates.isNotEmpty()) {
                val order = when (area) { SettingsArea.THREADS -> 20; SettingsArea.TOOLS -> 30; SettingsArea.APP -> 40 }
                included += order to node
            }
        }
        if (q.isBlank() || matches(quickTerms, q)) included += 90 to quick
        if (q.isBlank() || matches(moreTerms, q)) included += 100 to more

        val topNodes = listOf(version, updates, quick, more) + areas.values
        topNodes.forEach { remove.invoke(screen, it) }
        included.sortedBy { it.first }.forEach { (order, node) ->
            setOrder.invoke(node, order)
            add.invoke(screen, node)
        }
        stock242?.invalidate()
    }

    private fun replaceChildren(area: SettingsArea, node: Any, wanted: Set<String>, all: Boolean) {
        val original = originalAreaChildren[area].orEmpty()
        original.forEach { remove.invoke(node, it) }
        val areaGroups = groups.filter { it.area == area }
        val retained = if (all) original else original.filterIndexed { index, _ ->
            val entry = areaGroups.getOrNull(index)
            entry != null && entry.source in wanted
        }
        retained.forEachIndexed { index, item ->
            setOrder.invoke(item, (index + 1) * 10)
            add.invoke(node, item)
        }
    }
}
