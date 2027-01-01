package app.morphe.extension.chmate

import android.app.Activity
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.view.MotionEvent
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.ui.platform.ComposeView
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class HaiagaruSettingsActivity : HaiagaruComposeActivity() {
    private val screen by lazy { SettingsScreenController(this, intent, false) }
    private val preferences by lazy { settingsScreenPreferences(this) }
    private var settingsChanged = false
    private val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
        settingsChanged = true
        screen.refresh()
    }
    private var gestures: HaiagaruSettingsGestures? = null
    private var editingSearch = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        preferences.forEach { it.registerOnSharedPreferenceChangeListener(listener) }
        // Keep a native recovery control available while Compose initializes.
        val host = android.widget.FrameLayout(this)
        val content = ComposeView(this).apply {
            layoutParams = android.widget.FrameLayout.LayoutParams(-1, -1)
        }
        val recovery = android.widget.LinearLayout(this).apply {
            orientation = android.widget.LinearLayout.VERTICAL
            gravity = android.view.Gravity.CENTER
            setBackgroundColor(HaiagaruUi.toolTabHeaderColors(this@HaiagaruSettingsActivity)[0])
        }
        recovery.addView(android.widget.TextView(this).apply { text = "設定を読み込み中…" })
        recovery.addView(android.widget.Button(this).apply {
            text = "ChMate UIで設定を開く"
            setOnClickListener {
                SettingsAppearance.useChMate(this@HaiagaruSettingsActivity)
                startActivity(NativeToolTabs.settingsIntent(this@HaiagaruSettingsActivity))
                finish()
            }
        })
        host.addView(content)
        host.addView(recovery, android.widget.FrameLayout.LayoutParams(-1, -1))
        content.setContent {
            HaiagaruUi.Theme { screen.Content() }
            SideEffect {
                content.post {
                    if (content.width > 0 && content.height > 0 && content.hasComposition)
                        host.removeView(recovery)
                }
            }
        }
        setContentView(host)
        gestures = HaiagaruSettingsGestures(this, window.decorView,
            { onBackPressedDispatcher.onBackPressed() }, { screen.top() }, { screen.bottom() }).also { it.setCloseAction { finish() } }
        if (savedInstanceState == null) window.decorView.post {
            SettingsBackupIntroduction.offer(this) {
                SettingsSupport.offer(this) { MinimalSetup.offer(this) }
            }
        }
    }

    @Deprecated("Activity result compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: android.content.Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == SettingsProfiles.OPEN && resultCode == RESULT_OK && data?.data != null)
            startActivity(android.content.Intent(this, SettingsImportActivity::class.java).setData(data.data)
                .addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION))
    }

    override fun onResume() {
        super.onResume()
        Haiagaru.onSettingsResume(this)
        val light = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK !=
            android.content.res.Configuration.UI_MODE_NIGHT_YES
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            val mask = android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                android.view.WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(if (light) mask else 0, mask)
        } else {
            @Suppress("DEPRECATION")
            var flags = window.decorView.systemUiVisibility
            if (android.os.Build.VERSION.SDK_INT >= 23) flags = if (light)
                flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
                else flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
            if (android.os.Build.VERSION.SDK_INT >= 26) flags = if (light)
                flags or android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR
                else flags and android.view.View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR.inv()
            @Suppress("DEPRECATION")
            window.decorView.systemUiVisibility = flags
        }
    }
    override fun onDestroy() {
        gestures?.close()
        preferences.forEach { it.unregisterOnSharedPreferenceChangeListener(listener) }
        if (!isChangingConfigurations && settingsChanged) NativeSettingsPage.scheduleHomeRefresh()
        super.onDestroy()
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        // Compose consumes the pointer only after Activity.dispatchTouchEvent.
        // Reserve a search-field touch through its entire drag/selection sequence.
        if (event.actionMasked == MotionEvent.ACTION_DOWN) editingSearch = screen.searchContains(event)
        if (editingSearch) return super.dispatchTouchEvent(event)
        val router = gestures
        if (router != null) {
            val intercepted = router.isIntercepted
            if (router.dispatch(event)) {
                if (!intercepted && router.isIntercepted) MotionEvent.obtain(event).also {
                    it.action = MotionEvent.ACTION_CANCEL; super.dispatchTouchEvent(it); it.recycle()
                }
                return true
            }
        }
        return super.dispatchTouchEvent(event)
    }

}

internal class SettingsScreenController(
    private val activity: Activity,
    private val intent: Intent,
    private val embedded: Boolean,
) {
    private var searchBounds: Rect? = null
    fun searchContains(event: MotionEvent): Boolean =
        searchBounds?.contains(Offset(event.x, event.y)) == true

    private var revision by mutableIntStateOf(0)
    @Volatile private var preferencesChanged = false
    fun hasPreferenceChanges(): Boolean = preferencesChanged
    var top: () -> Unit = {}
        private set
    var bottom: () -> Unit = {}
        private set
    var backAction: () -> Unit = {}
        private set
    fun refresh() { revision++ }

    @OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
    @Composable
    fun Content() {
        var focusLabel by rememberSaveable { mutableStateOf(intent.getStringExtra("haiagaru.settings.highlight").orEmpty()) }
        var selectedSource by rememberSaveable { mutableStateOf(intent.getStringExtra("haiagaru.settings.category")) }
        var query by rememberSaveable { mutableStateOf(intent.getStringExtra("haiagaru.settings.search").orEmpty().take(160)) }
        var categoryQuery by rememberSaveable { mutableStateOf("") }
        if (embedded) {
            DisposableEffect(activity) {
                val prefs = settingsScreenPreferences(activity)
                val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
                    preferencesChanged = true
                    refresh()
                }
                prefs.forEach { it.registerOnSharedPreferenceChangeListener(listener) }
                onDispose { prefs.forEach { it.unregisterOnSharedPreferenceChangeListener(listener) } }
            }
        }
        val english = SettingsLanguage.text(activity.getSharedPreferences(WacchoiSearchOptions.PREFS, 0)
            .getString("settingsLanguage", "ja"), java.util.Locale.getDefault(), "ja", "en") == "en"
        val groups = remember { settingsGroups(activity) }
        val selected = groups.indexOfFirst { selectedSource == it.source }
        val searchQuery = if (selected >= 0) categoryQuery else query
        // Lazy content can be measured after Back has changed the mutable index.
        // Capture the category object for this composition instead of indexing later.
        val currentCategory = groups.getOrNull(selected)
        var readyCategory by remember { mutableStateOf<String?>(null) }
        LaunchedEffect(currentCategory) {
            readyCategory = null
            if (currentCategory != null) {
                // Draw the destination chrome before building its backing Views.
                withFrameNanos { }
                withFrameNanos { }
                readyCategory = currentCategory.source
            }
        }
        val bodies = remember(selected) { mutableMapOf<String, android.widget.LinearLayout>() }
        fun body(key: String) = bodies.getOrPut(key) {
            Haiagaru.settingsCategory(activity, key).also { form ->
                prepareSettingsBindings(form)
                OptionalRuntimeAssets.bindSettingsRefresh(form) { refresh() }
            }
        }
        var matches by remember { mutableStateOf<List<Pair<SettingsGroup, BoundSetting>>>(emptyList()) }
        var searching by remember { mutableStateOf(false) }
        var indexedQuery by remember { mutableStateOf("") }
        var indexedScope by remember { mutableIntStateOf(-2) }
        // Home, search and category content have different item sets. Sharing a
        // state (and resetting it on navigation) discarded the home position.
        val homeList = rememberLazyListState()
        val searchList = rememberLazyListState()
        val categoryList = rememberLazyListState()
        val categorySearchList = rememberLazyListState()
        val list = if (selected >= 0) { if (categoryQuery.isBlank()) categoryList else categorySearchList }
            else if (query.isBlank()) homeList else searchList
        val scope = rememberCoroutineScope()
        val invalidation = revision
        // The backing Views are detached from Compose. Resnapshot their visibility
        // when settings change so the lazy list receives a new set of rows.
        val categoryRows = remember(currentCategory, readyCategory, searchQuery.isBlank(), invalidation) {
            if (searchQuery.isBlank() && currentCategory != null && readyCategory == currentCategory.source)
                settingsRows(body(currentCategory.source))
            else emptyList()
        }
        // New category bodies can declare defaults. Recheck them once indexing finishes,
        // not for every partial result. Preference changes still invalidate immediately.
        val customized = remember(invalidation, categoryRows, matches.isNotEmpty(), searching) {
            if (categoryRows.isNotEmpty() || matches.isNotEmpty()) SettingsProfiles.customizedKeys(activity)
            else emptySet()
        }
        fun containsLabel(row: BoundSetting): Boolean = row.label == focusLabel ||
            row.children.orEmpty().any { containsLabel(it) }
        LaunchedEffect(selected, categoryRows, focusLabel) {
            if (focusLabel.isBlank() || selected < 0 || categoryRows.isEmpty()) return@LaunchedEffect
            val index = categoryRows.indexOfFirst { containsLabel(it) }
            if (index >= 0) categoryList.scrollToItem(index)
        }
        // Snapshot native toggle values on every preference refresh, even while the
        // asynchronous search index is being rebuilt. Keep the same controls/listeners.
        val visibleMatches = remember(matches, indexedScope, selected, indexedQuery, searchQuery, invalidation) {
            if (indexedScope == selected && indexedQuery == searchQuery) matches.filter { (_, option) ->
                option.control.visibility == android.view.View.VISIBLE
            }.map { (group, option) -> group to option.refreshed() } else emptyList()
        }
        val homeSearchActions = if (searchQuery.isBlank()) emptyList() else
            remember(activity, english, embedded) {
                settingsHomeSearchActions(activity, english) {
                    if (embedded) SettingsImportActivity.chooseFile(activity) else SettingsProfiles.open(activity)
                }
            }
        val homeMatches = remember(selected, searchQuery, homeSearchActions, invalidation) {
            if (selected < 0 && searchQuery.isNotBlank()) homeSearchActions
                .mapNotNull { action -> action.searchRank(searchQuery)?.let { it to action } }
                .sortedBy { it.first }.map { it.second } else emptyList()
        }
        val update: () -> Unit = { revision++ }
        val appearanceTitle = if (english) "Settings interface" else "設定画面の表示方式"
        val appearanceResult = !embedded && selected < 0 && searchQuery.isNotBlank() &&
            SettingsSections.matches("$appearanceTitle 表示方式 ChMate UI Haiagaru UI（初期） Settings interface", searchQuery)
        val chooseAppearance = {
            SettingsAppearance.choose(activity) {
                if (!SettingsAppearance.usesHaiagaru(activity)) {
                    activity.startActivity(NativeToolTabs.settingsIntent(activity))
                    activity.finish()
                }
            }
        }
        var copying by remember { mutableStateOf(false) }
        val copyAction: @Composable () -> Unit = {
            TextButton(enabled = !copying, onClick = {
                val chosen = currentCategory?.let { listOf(it) } ?: groups
                copying = true
                scope.launch {
                    try {
                        val text = StringBuilder("Haiagaru設定")
                        for (group in chosen) {
                            text.append("\n").append(SettingsCopy.hierarchy(group.title(english), body(group.source)))
                            withFrameNanos { }
                        }
                        SettingsCopy.copy(activity, text.toString())
                    } finally { copying = false }
                }
            }) { Text(if (copying) "コピー中…" else "階層をコピー") }
        }
        val back = {
            if (selected >= 0 && categoryQuery.isNotEmpty()) categoryQuery = ""
            else if (selected >= 0 && embedded) activity.finish()
            else if (selected >= 0) selectedSource = null
            else if (query.isNotEmpty()) query = "" else activity.finish()
        }
        if (!embedded) BackHandler { back() }
        SideEffect {
            backAction = back
            top = { scope.launch { list.animateScrollToItem(0) }; Unit }
            bottom = { scope.launch { list.animateScrollToItem((list.layoutInfo.totalItemsCount - 1).coerceAtLeast(0)) }; Unit }
        }
        LaunchedEffect(selected) {
            if (selected >= 0) {
                if (focusLabel.isBlank()) {
                    categoryList.scrollToItem(0); categorySearchList.scrollToItem(0)
                }
                revision++
            }
        }
        LaunchedEffect(searchQuery, selected, invalidation) {
            if (searchQuery.isBlank()) { matches = emptyList(); searching = false; return@LaunchedEffect }
            val newSearch = searchQuery != indexedQuery || selected != indexedScope
            if (newSearch) { searching = true; delay(110) }
            val terms = SettingsSearchTerms.Query(searchQuery)
            val searchTexts = mutableMapOf<String, SettingsSearchTerms.SearchText>()
            val results = List(5) { mutableListOf<Pair<SettingsGroup, BoundSetting>>() }
            val searchGroups = currentCategory?.let { listOf(it) } ?: groups.prioritizedForSearch(terms, english, searchTexts)
            indexedQuery = searchQuery
            indexedScope = selected
            if (newSearch) matches = emptyList()
            val groupOrder = groups.withIndex().associate { it.value to it.index }
            var published = false
            var frameStart = android.os.SystemClock.uptimeMillis()
            for ((index, group) in searchGroups.withIndex()) {
                // Search the entire category tree, including settings under
                // collapsed subsection headers.
                searchableSettingsRows(body(group.source)).forEach {
                    it.searchRank(terms, searchTexts)?.let { rank -> results[rank].add(group to it) }
                }
                if (index == searchGroups.lastIndex) break
                val firstHit = newSearch && !published && results.any { it.isNotEmpty() }
                if (firstHit) {
                    matches = results.flatten()
                    published = true
                }
                if (firstHit || android.os.SystemClock.uptimeMillis() - frameStart >= 6L) {
                    withFrameNanos { }
                    frameStart = android.os.SystemClock.uptimeMillis()
                }
            }
            matches = results.flatMap { ranked -> ranked.sortedBy { groupOrder.getValue(it.first) } }
            searching = false
        }
        Scaffold(topBar = {
            if (selected < 0) TopAppBar(expandedHeight = 64.dp, title = {
                Column {
                    Text("Haiagaru", maxLines = 1)
                    Text("Patch ${BuildConfig.HAIAGARU_VERSION}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            },
                actions = { copyAction() },
                navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, if (english) "Back" else "戻る") } })
            else TopAppBar(expandedHeight = 64.dp, title = {
                Column {
                    Text(currentCategory?.title(english).orEmpty(),
                        maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Patch ${BuildConfig.HAIAGARU_VERSION}", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                }
            },
                actions = { copyAction() },
                navigationIcon = { IconButton(onClick = back) { Icon(Icons.AutoMirrored.Filled.ArrowBack, if (english) "Back" else "戻る") } })
        }) { insets ->
            Column(Modifier.fillMaxSize().padding(insets).imePadding()) {
                // Pin the search field above the scrolling settings list so it
                // remains available after browsing deeper into any category.
                Box(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)) {
                    SettingsSearchField(searchQuery, {
                    if (selected >= 0) categoryQuery = it.take(160) else query = it.take(160)
                }, if (selected >= 0) (if (english) "Search this category" else "このカテゴリ内を検索")
                    else if (english) "Find a setting" else "設定を検索",
                    onPositioned = { searchBounds = it }) }
                LazyColumn(state = list, modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 4.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (selected < 0 && query.isBlank()) {
                        item("updates") {
                            SettingsFrame {
                                SettingsHomeAction(if (english) "Haiagaru update history" else "Haiagaru更新履歴") {
                                    UpdateHistory.show(activity)
                                }
                            }
                        }
                        if (!embedded) haiagaruHomeSections.forEach { section ->
                            item("area:${section.sources.first()}") {
                                Column {
                                    Text(if (english) section.en else section.ja, style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(start = 8.dp, bottom = 6.dp))
                                    SettingsFrame(padded = false) {
                                        section.sources.mapNotNull { source -> groups.firstOrNull { it.source == source } }.forEachIndexed { index, group ->
                                            if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 12.dp))
                                            ListItem(headlineContent = { Text(group.title(english), style = MaterialTheme.typography.titleMedium,
                                                color = HaiagaruUi.settingsCategoryColor) },
                                                supportingContent = { Text(if (english) group.enSummary else group.summary,
                                                    style = MaterialTheme.typography.bodySmall) },
                                                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                                                colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
                                                modifier = Modifier.fillMaxWidth().clickable {
                                                    focusLabel = ""
                                                    categoryQuery = ""
                                                    selectedSource = group.source
                                                })
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            SettingsFrame {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    SettingsHomeAction(if (english) "Share settings" else "設定を共有", Modifier.weight(1f)) { SettingsProfiles.shareChoices(activity) }
                                    SettingsHomeAction(if (english) "Load settings" else "設定を読み込む", Modifier.weight(1f)) { if (embedded) SettingsImportActivity.chooseFile(activity) else SettingsProfiles.open(activity) }
                                }
                                Spacer(Modifier.height(6.dp))
                                SettingsHomeAction("プリセットを選び直す（現在：${SettingsProfiles.currentPresetLabel(activity)}）") { MinimalSetup.choose(activity) }
                                if (!embedded) SettingsHomeAction(appearanceTitle, onClick = chooseAppearance)

                            }
                        }
                        item { Text(if (english) "Share display and behavior settings as a link or a .haiagaru file. Authentication, history, NG rules and native toolbar settings are excluded."
                            else "設定リンクまたは.haiagaru形式で表示・動作設定を共有します。認証情報、履歴、NG登録、標準ツールバー設定は含めません。",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = .75f),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)) }
                        item {
                            SettingsFrame(onClick = { SettingsSupport.showGuide(activity) }) {
                                Text(if (english) "Support board" else "サポート板", style = MaterialTheme.typography.titleMedium)
                                Text("ChMate用Morpheパッチ「Haiagaru」", style = MaterialTheme.typography.bodyMedium)
                                Text(SettingsSupport.URL, color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        item("faq") {
                            SettingsFrame(onClick = { activity.startActivity(SettingsSupport.faqIntent(activity)) }) {
                                Text(if (english) "Frequently asked questions" else "よくある質問",
                                    style = MaterialTheme.typography.titleMedium)
                            }
                        }
                } else if (searchQuery.isNotBlank()) {
                        val matchCount = visibleMatches.size + homeMatches.size + if (appearanceResult) 1 else 0
                        item { Text(if (searching || indexedScope != selected) (if (english) "Searching…" else "検索中…") else if (matchCount == 0 && selected >= 0)
                            (if (english) "No matches here. Go back to search all settings."
                            else "このカテゴリに該当する設定はありません。戻ると全カテゴリを検索できます。")
                            else if (matchCount == 0)
                            (if (english) "No settings found. Try a shorter word." else "見つかりませんでした。短い言葉で探してみてください。")
                            else if (english) "$matchCount settings" else "${matchCount}件の設定") }
                        if (appearanceResult) item("settings-appearance") {
                            SettingsFrame { SettingsHomeAction(appearanceTitle, onClick = chooseAppearance) }
                        }
                        items(homeMatches, key = { "home-action:${it.label}" }) { action ->
                            SettingsFrame(padded = false) { BoundSettingRow(action, update) }
                        }
                        if (visibleMatches.isNotEmpty()) item {
                            Text(if (english) "Change settings here. Changes are saved automatically."
                                else "スイッチはその場で切り替えられます。ボタンをタップすると対応する画面が開きます。設定項目の長押しで元の場所を確認できます。",
                                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        items(visibleMatches, key = { (group, option) -> "${group.source}:${System.identityHashCode(option.control)}" }) { match ->
                            val (group, option) = match
                            val focusManager = LocalFocusManager.current
                            val openSetting = {
                                focusManager.clearFocus()
                                val destination = option.control.getTag(SettingsSection.SEARCH_OPEN_TAG) as? Runnable
                                if (destination != null) destination.run()
                                else {
                                    focusLabel = option.label
                                    selectedSource = group.source
                                    categoryQuery = ""
                                }
                            }
                            Box(Modifier.combinedClickable(onClick = {}, onLongClick = openSetting)) {
                                SettingsFrame(padded = false) {
                                    Text(listOf(group.title(english), option.searchTrail).filter { it.isNotBlank() }.joinToString(" > "), style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(start = 12.dp, top = 10.dp))
                                    TextButton(onClick = openSetting, modifier = Modifier.padding(start = 4.dp)) {
                                        Text(if (english) "Go to setting" else "設定項目へ移動")
                                    }
                                    // Search-result long press navigates to and highlights the
                                    // setting. Text selection would otherwise consume the gesture.
                                    CompositionLocalProvider(LocalSettingCopyPath provides emptyList(),
                                        LocalCustomizedSettings provides customized) {
                                        BoundSettingRow(option, update, openSetting)
                                    }
                                }
                            }
                        }
                } else if (currentCategory != null) {
                    val group = currentCategory
                    items(categoryRows, key = { option ->
                        if (option.control is SettingsSection) "${group.source}:section:${option.label}"
                        else "${group.source}:control:${System.identityHashCode(option.control)}"
                    }) { option ->
                        SettingsFrame(padded = false) {
                            SettingCopyScope(listOf("Haiagaru設定", group.title(english))) {
                                CompositionLocalProvider(LocalSettingHighlight provides focusLabel,
                                    LocalCustomizedSettings provides customized) {
                                    BoundSettingRow(option, update)
                                }
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
            }
        }
    }
}

internal fun sectionTitle(source: String, english: Boolean) = (when (source) {
    "DISPLAY" -> "画面と操作" to "Display and controls"
    "SOCIAL" -> "リンクカード・Xのプレビュー" to "Link cards and X previews"
    "POSTING" -> "入力と送信" to "Editor and sending"
    "UPLOAD" -> "画像・動画の投稿" to "Media uploads"
    "CHECKER" -> "IDチェッカー" to "ID checker"
    "ARCHIVE" -> "過去ログと保存レス" to "Old threads and saved posts"
    "GENERAL" -> "基本設定" to "Basics"
    "THEME" -> "テーマ" to "Themes"
    else -> "通信・外部板" to "Network and external boards"
}).let { if (english) it.second else it.first }

private data class SettingsHomeSection(val ja: String, val en: String, val sources: List<String>)

private val haiagaruHomeSections = listOf(
    SettingsHomeSection("スレ・HOMEの操作", "Thread and HOME controls",
        listOf("DISPLAY", "TABLET")),
    SettingsHomeSection("書き込み・アップロード", "Posting and uploads",
        listOf("POSTING", "UPLOAD")),
    SettingsHomeSection("画像・動画・リンク", "Media and links",
        listOf("MEDIA", "SOCIAL")),
    SettingsHomeSection("NG・通知", "Blocking and notifications",
        listOf("NG", "NOTIFICATIONS")),
    SettingsHomeSection("検索・履歴", "Search and history",
        listOf("ARCHIVE", "CHECKER", "HISTORY")),
    SettingsHomeSection("外部板・通信", "External boards and network",
        listOf("EXTERNAL", "ADVANCED")),
    SettingsHomeSection("アプリの設定・バックアップ", "App settings and backup",
        listOf("THEME", "LANGUAGE", "GENERAL", "BACKUP", "EXPERT")),
)

internal enum class SettingsArea(val ja: String, val en: String) {
    THREADS("閲覧・書き込み", "Reading and posting"),
    TOOLS("検索・管理", "Search and management"),
    APP("アプリ・通信", "App and network"),
}

internal data class SettingsGroup(val ja: String, val en: String, val summary: String,
    val enSummary: String, val area: SettingsArea, val source: String) {
    fun title(english: Boolean) = if (english) en else ja
}

internal fun List<SettingsGroup>.prioritizedForSearch(
    query: SettingsSearchTerms.Query,
    english: Boolean,
    cache: MutableMap<String, SettingsSearchTerms.SearchText>,
): List<SettingsGroup> = map { group ->
    val description = if (english) group.enSummary else group.summary
    group to query.match("${group.title(english)} $description", cache)
}.sortedByDescending { it.second }.map { it.first }

internal fun settingsGroups(context: android.content.Context? = Haiagaru.applicationContextForExtension()): List<SettingsGroup> =
    if (context == null || LegacyAutoReload.supported(context)) settingsGroupList
    else settingsGroupList.map {
        if (it.source == "DISPLAY") it.copy(summary = "表示、ツールバー、フィルター",
            enSummary = "Display, toolbar and filters") else it
    }

private val settingsGroupList = listOf(
    SettingsGroup("スレッド・HOME", "Threads and HOME", "表示、ツールバー、フィルター、自動リロード", "Display, toolbar, filters and auto-reload", SettingsArea.THREADS, "DISPLAY"),
    SettingsGroup("リンクカード・X", "Link cards and X", "WebサイトとX投稿のプレビュー", "Website and X post previews", SettingsArea.THREADS, "SOCIAL"),
    SettingsGroup("画像・動画を見る", "View images and video", "ビューア、サムネイル、キャッシュ", "Viewers, thumbnails and cache", SettingsArea.THREADS, "MEDIA"),
    SettingsGroup("書き込む", "Posting", "入力、文字数、送信", "Editor, character limits and sending", SettingsArea.THREADS, "POSTING"),
    SettingsGroup("画像・ファイルを投稿する", "Upload images and files", "アップロード先、投稿したファイル", "Upload services and upload history", SettingsArea.THREADS, "UPLOAD"),
    SettingsGroup("NG・ミュート", "NG and muting", "見たくない投稿、ID、名前、語句", "Hide posts, IDs, names and words", SettingsArea.TOOLS, "NG"),
    SettingsGroup("過去ログ・保存レス", "Old threads and saved posts", "過去ログ検索、アーカイブ、保存したレス", "Archive searches, archives and saved posts", SettingsArea.TOOLS, "ARCHIVE"),
    SettingsGroup("ID・ワッチョイ検索", "ID and Wacchoi search", "必死チェッカー、ワッチョイ検索", "ID checker and Wacchoi search", SettingsArea.TOOLS, "CHECKER"),
    SettingsGroup("履歴・コピーした文章", "History and copied text", "閲覧・書き込み・検索の履歴", "Browsing, posting and search history", SettingsArea.TOOLS, "HISTORY"),
    SettingsGroup("バックアップ・機種変更", "Backup and transfer", "バックアップ、復元、MEGA同期", "Backups, restore and MEGA sync", SettingsArea.TOOLS, "BACKUP"),
    SettingsGroup("基本設定", "App basics", "広告、設定リンク、保存容量", "Ads, setting links and storage", SettingsArea.APP, "GENERAL"),
    SettingsGroup("言語", "Language", "設定画面の表示言語", "Settings display language", SettingsArea.APP, "LANGUAGE"),
    SettingsGroup("タブレット", "Tablet", "画面の切り替え、タブとグループ化", "Layout switching, tabs and groups", SettingsArea.APP, "TABLET"),
    SettingsGroup("通知", "Notifications", "新着通知、スレの監視、通知音", "New replies, watched threads and sounds", SettingsArea.APP, "NOTIFICATIONS"),
    SettingsGroup("外部板", "External boards", "外部板一覧、サイト別の利用・認証設定", "Board list, site options and sign-in", SettingsArea.APP, "EXTERNAL"),
    SettingsGroup("通信", "Network", "接続、Cookie、取得間隔", "Connections, cookies and refresh intervals", SettingsArea.APP, "ADVANCED"),
    SettingsGroup("テーマ", "Themes", "昼・夜テーマとAMOLEDブラック", "Day, night and AMOLED black themes", SettingsArea.APP, "THEME"),
    SettingsGroup("エキスパート設定", "Expert settings", "実験的な機能と詳しい動作設定", "Experimental features and advanced behavior", SettingsArea.APP, "EXPERT"),
)

/** The settings home, category rows and search results share the same outer frame. */
@Composable
private fun SettingsFrame(onClick: (() -> Unit)? = null, padded: Boolean = true,
    content: @Composable ColumnScope.() -> Unit) {
    val colors = MaterialTheme.colorScheme
    val dark = colors.surface.luminance() < colors.onSurface.luminance()
    val outline = if (dark) colors.onSurface.copy(alpha = .42f).compositeOver(colors.surface)
        else colors.outlineVariant.copy(alpha = .3f)
    Surface(modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(12.dp), color = colors.surface,
        border = BorderStroke(if (dark) 1.dp else 0.5.dp, outline),
        shadowElevation = 0.dp) {
        Column(if (padded) Modifier.padding(horizontal = 12.dp, vertical = 10.dp) else Modifier, content = content)
    }
}

@Composable
private fun SettingsHomeAction(title: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    OutlinedButton(onClick = onClick, modifier = modifier.fillMaxWidth().heightIn(min = 48.dp),
        shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
        Text(title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, modifier = Modifier.size(18.dp))
    }
}

internal fun settingsScreenPreferences(activity: Activity): List<SharedPreferences> =
    listOf(WacchoiSearchOptions.PREFS, "haiagaru_response_actions", ToolbarIcons.PREFS)
        .map { activity.getSharedPreferences(it, 0) } +
        android.preference.PreferenceManager.getDefaultSharedPreferences(activity)
