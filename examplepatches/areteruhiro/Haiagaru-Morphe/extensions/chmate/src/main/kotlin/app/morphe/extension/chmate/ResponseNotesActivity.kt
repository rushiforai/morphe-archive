package app.morphe.extension.chmate

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.webkit.WebView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.activity.compose.setContent
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import kotlinx.coroutines.*

class ResponseNotesActivity : HaiagaruComposeActivity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        val controller = ResponseNotesScreen(this, intent) { finish() }
        setContent { HaiagaruUi.Theme { controller.Notes() } }
    }
}

internal class ResponseNotesScreen(
    private val activity: android.app.Activity,
    private val intent: Intent,
    private val embedded: Boolean = false,
    private val close: () -> Unit
) {
    private val store = ResponseNotesStore.get(activity.applicationContext)
    private fun blank() = ResponseNotesStore.Note("", "", "", "", "", 0, 0)
    private val preferences = SettingsProfiles.prefs(activity)
    private var showImages by mutableStateOf(preferences.getBoolean("notesShowImages", true))
    private var showVideos by mutableStateOf(preferences.getBoolean("notesShowVideos", true))
    private var showGifs by mutableStateOf(preferences.getBoolean("notesShowGifs", true))
    private var internalLinks by mutableStateOf(preferences.getBoolean("notesOpenLinksInChMate", true))
    private var showCards by mutableStateOf(preferences.getBoolean("notesShowLinkCards", true))

    private fun openLink(address: String) {
        val url = PreviewUrls.normalize(address) ?: return
        try {
            val web = Intent(Intent.ACTION_VIEW, Uri.parse(url)).addCategory(Intent.CATEGORY_BROWSABLE)
            val intent = when {
                !internalLinks -> web
                BoardUrlPicker.threadUrl(url) -> BoardUrlPicker.destination(activity, url, true)
                else -> {
                    if (android.preference.PreferenceManager.getDefaultSharedPreferences(activity)
                            .getBoolean("enableCustomTabs", true)
                        && XPostPreviewTouch.openCustomTab(activity, url)) return
                    web.setClassName(activity, "jp.syoboi.a2chMate.activity.WebViewActivity")
                }
            }
            activity.startActivity(intent)
        } catch (unavailable: android.content.ActivityNotFoundException) {
            android.widget.Toast.makeText(activity, "リンクを開けませんでした", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    @OptIn(ExperimentalFoundationApi::class)
    @Composable
    private fun NoteLinks(body: String, source: String = "", previews: Boolean = true) {
        val urls = remember(body, source) {
            PreviewUrls.extract(body + "\n" + source, 24, true).distinct()
        }
        val media = remember(body, source, previews) { if (previews) ThreadMediaUrls.collect(body + "\n" + source, null).take(8) else emptyList() }
        val canFetchImages = MobileMediaPolicy.allowed(MobileMediaPolicy.IMAGE)
        var actionUrl by remember { mutableStateOf<String?>(null) }
        urls.forEach { url ->
            Text(url, color = if (androidx.compose.foundation.isSystemInDarkTheme()) androidx.compose.ui.graphics.Color(0xff90caf9) else androidx.compose.ui.graphics.Color(0xff1565c0),
                style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth().combinedClickable(
                    onClick = { openLink(url) }, onLongClick = { actionUrl = url }
                ).padding(vertical = 4.dp))
        }
        if (previews && showCards) {
            val cards = remember(body, source) { SiteCards.noteUrls(body + "\n" + source) }
            cards.forEach { url ->
                val card by produceState<SiteCardMetadata.Data?>(null, url) {
                    value = withContext(Dispatchers.IO) { SiteCards.noteCard(url) }
                }
                card?.let { data ->
                    OutlinedCard(Modifier.fillMaxWidth().clickable { openLink(url) }) {
                        Column(Modifier.padding(12.dp)) {
                            Text(data.title, style = MaterialTheme.typography.titleSmall)
                            if (data.description.isNotBlank()) Text(data.description,
                                maxLines = 2, overflow = TextOverflow.Ellipsis,
                                style = MaterialTheme.typography.bodySmall)
                            Text(Uri.parse(url).host.orEmpty(), color = MaterialTheme.colorScheme.primary,
                                style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
        val html = remember(media, showImages, showVideos, showGifs, canFetchImages, previews) {
            if (!previews) return@remember ""
            val content = media.joinToString("") { raw ->
                val safe = android.text.Html.escapeHtml(raw).replace("'", "&#39;")
                when {
                    DirectVideoUrls.supported(raw) -> if (showVideos)
                        "<video controls playsinline preload='none' src='$safe'></video>" else ""
                    GifAutoFetchPolicy.supported(raw) -> if (showGifs && canFetchImages)
                        "<img src='$safe' alt='GIF'>" else ""
                    showImages && canFetchImages -> "<img src='$safe' alt='画像'>"
                    else -> ""
                }
            }
            if (content.isEmpty()) "" else
                "<!doctype html><meta name='viewport' content='width=device-width,initial-scale=1'>" +
                "<style>body{margin:0;display:flex;gap:8px;overflow-x:auto}img,video{max-width:100%;height:152px;object-fit:contain;flex:0 0 auto}</style>" +
                content
        }
        if (html.isNotEmpty()) AndroidView(
            modifier = Modifier.fillMaxWidth().height(160.dp),
            factory = { context -> WebView(context).apply {
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                settings.mediaPlaybackRequiresUserGesture = true
                webViewClient = object : android.webkit.WebViewClient() {
                    override fun shouldOverrideUrlLoading(view: WebView, request: android.webkit.WebResourceRequest): Boolean = true
                }
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
            } },
            onRelease = { it.destroy() },
            update = { view ->
                if (view.tag != html) {
                    view.tag = html
                    view.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
                }
            }
        )
        actionUrl?.let { url ->
            AlertDialog(onDismissRequest = { actionUrl = null }, title = { Text("リンク") },
                text = { Text(url, maxLines = 3, overflow = TextOverflow.Ellipsis) },
                confirmButton = { TextButton(onClick = { actionUrl = null; openLink(url) }) { Text("リンクを開く") } },
                dismissButton = { TextButton(onClick = { actionUrl = null }) { Text("閉じる") } })
        }
    }

    @Composable
    private fun LinkSettings(close: () -> Unit) {
        val options = listOf(
            Triple("画像を表示", "notesShowImages", showImages),
            Triple("動画を表示", "notesShowVideos", showVideos),
            Triple("GIFを表示", "notesShowGifs", showGifs),
            Triple("リンクカードを表示", "notesShowLinkCards", showCards),
            Triple("リンクをChMate内で開く", "notesOpenLinksInChMate", internalLinks)
        )
        AlertDialog(onDismissRequest = close, title = { Text("メモのリンク表示") },
            text = {
                Column {
                    options.forEach { (label, key, value) ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(label, Modifier.weight(1f))
                            Switch(value, onCheckedChange = { on ->
                                preferences.edit().putBoolean(key, on).apply()
                                when (key) {
                                    "notesShowImages" -> showImages = on
                                    "notesShowVideos" -> showVideos = on
                                    "notesShowGifs" -> showGifs = on
                                    "notesOpenLinksInChMate" -> internalLinks = on
                                    "notesShowLinkCards" -> showCards = on
                                }
                            })
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = close) { Text("閉じる") } })
    }
    private fun openSource(address: String) {
        if (address.isBlank()) return
        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(address)).setClass(activity, OpenUrlActivity::class.java))
    }
    @OptIn(ExperimentalMaterial3Api::class)
    @Composable fun Notes() {
        val scope = rememberCoroutineScope()
        val memoFocus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        var query by rememberSaveable { mutableStateOf("") }
        var editId by rememberSaveable { mutableStateOf<String?>(null) }
        var editing by rememberSaveable { mutableStateOf(false) }
        var sourceUrl by rememberSaveable { mutableStateOf(intent.getStringExtra("sourceUrl").orEmpty()) }
        var title by rememberSaveable { mutableStateOf("") }
        var text by rememberSaveable { mutableStateOf("") }
        var originalTitle by rememberSaveable { mutableStateOf("") }
        var originalText by rememberSaveable { mutableStateOf("") }
        var source by rememberSaveable { mutableStateOf("") }
        var number by rememberSaveable { mutableIntStateOf(0) }
        var url by rememberSaveable { mutableStateOf("") }
        var loaded by rememberSaveable { mutableStateOf(false) }
        var rows by remember { mutableStateOf<List<ResponseNotesStore.Note>>(emptyList()) }
        var revision by remember { mutableIntStateOf(0) }
        var busy by remember { mutableStateOf(false) }
        var error by remember { mutableStateOf<String?>(null) }
        var discard by remember { mutableStateOf(false) }
        var deleting by remember { mutableStateOf(false) }
        var linkSettings by remember { mutableStateOf(false) }
        var sourceExpanded by rememberSaveable { mutableStateOf(false) }
        var isNew by rememberSaveable { mutableStateOf(false) }
        val dirty = title != originalTitle || text != originalText
        fun select(note: ResponseNotesStore.Note) {
            isNew = note.id.isEmpty(); editId = note.id.ifEmpty { java.util.UUID.randomUUID().toString() }; title = note.title; text = note.text; originalTitle = note.title; originalText = note.text
            url = note.url; source = note.source; number = note.number; sourceExpanded = false
            editing = isNew
        }
        fun list() { editId = null; editing = false; sourceUrl = ""; revision++ }
        fun leaveEditor() { if (isNew) list() else { title = originalTitle; text = originalText; editing = false } }
        fun back() {
            if (busy) return
            when {
                editing && dirty -> discard = true
                editing -> leaveEditor()
                editId != null -> list()
                else -> close()
            }
        }
        fun save(close: Boolean = true) {
            if (busy || text.isBlank()) return
            busy = true
            val note = ResponseNotesStore.Note(editId.orEmpty(), url, title, text, source, number, 0)
            scope.launch {
                try { val id = withContext(Dispatchers.IO) { store.save(note) }; editId = id; isNew = false; originalText = text; originalTitle = title
                    if (close) editing = false
                } catch (e: Exception) { error = "保存できませんでした。空き容量を確認してください。" }
                finally { busy = false; discard = false }
            }
        }
        // ChMate's embedded tablet tabs use native Back; the standalone screen owns a dispatcher.
        if (LocalOnBackPressedDispatcherOwner.current != null) BackHandler { back() }
        LaunchedEffect(editId) { if (editId != null && isNew) { memoFocus.requestFocus(); keyboard?.show() } }
        LaunchedEffect(Unit) {
            if (!loaded) { loaded = true
                if (sourceUrl.isNotEmpty()) try {
                    val existing = withContext(Dispatchers.IO) { store.response(sourceUrl) }
                    select(existing ?: ResponseNotesStore.Note("", sourceUrl, intent.getStringExtra("sourceTitle").orEmpty().take(160), "",
                        intent.getStringExtra("sourceText").orEmpty().take(4000), intent.getIntExtra("sourceNumber", 0), 0))
                } catch (e: Exception) { error = "メモを読み込めませんでした。" }
            }
        }
        LaunchedEffect(query, revision, editId) {
            if (editId == null) { delay(150); try { rows = withContext(Dispatchers.IO) { store.search(query) } }
                catch (e: Exception) { error = "メモを読み込めませんでした。" } }
        }
        Scaffold(topBar = { TopAppBar(title = { Text(if (editId == null) "メモ" else if (!editing) "メモの表示" else if (isNew) "メモを作成" else "メモを編集") },
            navigationIcon = { IconButton(onClick = { back() }) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "戻る") } },
            actions = { if (editId == null) {
                TextButton(onClick = { linkSettings = true }) { Text("表示設定") }
                TextButton(onClick = { select(blank()) }) { Text("作成") }
            }
            else if (!editing) {
                TextButton(onClick = { linkSettings = true }) { Text("表示設定") }
                TextButton(onClick = { editing = true }) { Text("編集") }
            } else {
                TextButton(enabled = !busy && text.isNotBlank(), onClick = { save() }) { Text(if (busy) "保存中…" else "保存") } } }) },
            ) { padding ->
            if (editId == null) Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
                OutlinedTextField(query, { query = it.take(160) }, modifier = Modifier.fillMaxWidth(), label = { Text("メモ・タイトル・元のレスを検索") }, singleLine = true,
                    trailingIcon = { if (query.isNotEmpty()) TextButton(onClick = { query = "" }) { Text("消去") } })
                Text("${rows.size}件${if (rows.size == 500) "（最新500件まで）" else ""}", style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(vertical = 8.dp))
                LazyColumn(contentPadding = PaddingValues(bottom = 96.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (rows.isEmpty()) item { Text(if (query.isBlank()) "気になったレスを長押しして「メモ」。\nここから自由なメモも作れます。" else "一致するメモがありません。", modifier = Modifier.padding(vertical = 24.dp)) }
                    items(rows, key = { it.id }) { note -> Card(Modifier.fillMaxWidth().clickable { select(note) }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(note.title.ifBlank { note.text.lineSequence().firstOrNull().orEmpty() }, style = MaterialTheme.typography.titleMedium, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text(note.text, maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))

                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text((if (note.number > 0) ">>${note.number} ・ " else "") + android.text.format.DateFormat.format("MM/dd HH:mm", note.updated), style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(top = 8.dp))

                            }

                        }
                    } }
                }
            } else Column(Modifier.fillMaxSize().padding(padding).then(if (embedded) Modifier else Modifier.imePadding()).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!editing) {
                    if (title.isNotBlank()) Text(title, style = MaterialTheme.typography.headlineSmall)
                    Text(text, style = MaterialTheme.typography.bodyLarge)
                    NoteLinks(text, source)
                    if (url.isNotBlank()) {
                        TextButton(onClick = { openSource(url) }) { Text("元スレを開く") }
                        if (source.isNotBlank()) Text(source, style = MaterialTheme.typography.bodySmall)
                    }
                } else {
                    OutlinedTextField(title, { title = it.take(160) }, enabled = !busy, modifier = Modifier.fillMaxWidth(), label = { Text("タイトル（任意）") }, singleLine = true)
                    if (url.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { sourceExpanded = !sourceExpanded }) { Text(if (sourceExpanded) "元のレスを閉じる" else "元のレス >>$number") }
                            TextButton(onClick = { openSource(url) }) { Text("元スレを開いて編集・返信") }
                        }
                        if (sourceExpanded) Text(source, maxLines = 6, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedTextField(text, { text = it.take(30000) }, enabled = !busy, modifier = Modifier.fillMaxWidth().heightIn(min = 180.dp, max = 360.dp).focusRequester(memoFocus), label = { Text("メモ") },
                        placeholder = { Text("気になったことを書き留める") })
                    NoteLinks(text, listOf(url, source).joinToString("\n"), previews = false)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${text.length}/30000", style = MaterialTheme.typography.labelSmall)
                        if (!isNew) TextButton(enabled = !busy, onClick = { deleting = true }) { Text("削除", color = MaterialTheme.colorScheme.error) }
                    }
                }
            }
        }
        if (linkSettings) LinkSettings { linkSettings = false }
        if (discard) AlertDialog(onDismissRequest = { discard = false }, title = { Text("変更を保存しますか？") }, text = { Text("保存するとメモの表示画面に戻ります。") },
            confirmButton = { TextButton(enabled = text.isNotBlank() && !busy, onClick = { save() }) { Text("保存") } },
            dismissButton = { Row { TextButton(onClick = { discard = false }) { Text("編集を続ける") }; TextButton(onClick = { discard = false; leaveEditor() }) { Text("破棄") } } })
        if (deleting) AlertDialog(onDismissRequest = { deleting = false }, title = { Text("このメモを削除しますか？") }, text = { Text("元のレスやスレは削除されません。") },
            confirmButton = { TextButton(onClick = { deleting = false; busy = true; val id = editId.orEmpty(); scope.launch { try { withContext(Dispatchers.IO) { store.remove(id) }; list() } catch (e: Exception) { error = "削除できませんでした。" } finally { busy = false } } }) { Text("削除") } },
            dismissButton = { TextButton(onClick = { deleting = false }) { Text("キャンセル") } })
        error?.let { message -> AlertDialog(onDismissRequest = { error = null }, title = { Text("メモ") }, text = { Text(message) }, confirmButton = { TextButton(onClick = { error = null }) { Text("閉じる") } }) }
    }
}
