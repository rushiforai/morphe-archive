package app.morphe.extension.chmate

import kotlin.math.roundToInt
import android.text.InputType
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.*
import androidx.compose.foundation.background
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.drawable.toBitmap

/** Adapts the existing preference bindings to Compose controls, without mounting legacy Views.
 * Original listeners remain the single writer, preserving validation and restart behavior. */
internal data class BoundSetting(
    val control: View,
    val label: String,
    val available: () -> Boolean = { true },
    val enabled: Boolean = control.isEnabled && available(),
    val checked: Boolean? = (control as? CompoundButton)?.isChecked,
    val progress: Int? = (control as? SeekBar)?.progress,
    val text: String? = (control as? EditText)?.text?.toString(),
    val error: String? = (control as? EditText)?.error?.toString(),
    val description: String = "",
    val previewColor: Int? = control.getTag(PosterHighlight.COLOR_PREVIEW_TAG) as? Int,
    val children: List<BoundSetting>? = null,
    val searchTrail: String = "",
    val currentChoice: String? = (control as? Spinner)?.selectedItem?.toString()
        ?: ((control.tag as? java.util.function.Supplier<*>)?.get() as? String),
) {
    // Native Views are not Compose state. Include their current values in row equality so
    // Compose cannot skip a row whose saved value or dependent enabled state has changed.
    fun refreshed(): BoundSetting {
        (control as? LiveSettings.Toggle)?.syncSavedValue()
        return BoundSetting(control, label, available = available, description = description,
            children = children?.map { it.refreshed() }, searchTrail = searchTrail)
    }
    val searchableLabel: String get() =
        listOf(label, (control.getTag(SettingsSection.KEYWORDS_TAG) as? String).orEmpty())
            .filter { it.isNotBlank() }.joinToString(" ")
}

/** Shared option search rules for both settings interfaces. */
internal fun BoundSetting.searchRank(query: String): Int? {
    if (control !is CompoundButton && control !is Button && control !is EditText &&
        control !is Spinner && control !is SeekBar && !control.hasOnClickListeners()) return null
    return when {
        SettingsSections.matches(label, query) -> 0
        SettingsSections.matches(searchableLabel, query) -> 1
        description.isNotBlank() && SettingsSections.matches("$label $description", query) -> 2
        else -> null
    }
}

internal fun BoundSetting.searchRank(
    query: SettingsSearchTerms.Query,
    cache: MutableMap<String, SettingsSearchTerms.SearchText>,
): Int? {
    if (control !is CompoundButton && control !is Button && control !is EditText &&
        control !is Spinner && control !is SeekBar && !control.hasOnClickListeners()) return null
    val title = query.match(label, cache)
    if (title == 2) return 0
    val keywords = query.match(searchableLabel, cache)
    if (keywords == 2) return 1
    if (description.isNotBlank() && query.match("$label $description", cache) == 2) return 2
    return null
}

/** Root actions live outside the category forms but use the same search and click behavior. */
internal fun settingsHomeSearchActions(
    host: android.app.Activity,
    english: Boolean,
    loadSettings: () -> Unit,
): List<BoundSetting> {
    fun action(ja: String, en: String, jaHelp: String, enHelp: String, run: () -> Unit): BoundSetting {
        val button = Button(host).apply {
            text = if (english) en else ja
            setOnClickListener { run() }
        }
        return BoundSetting(button, button.text.toString(), description = if (english) enHelp else jaHelp)
    }
    val nativeReload = if (LegacyAutoReload.supported(host)) emptyList() else {
        val path = if (english) "ChMate → Settings → Auto reload" else "ChMate → 設定 → 自動リロード"
        listOf(action("自動リロード（ChMate本体）", "Auto reload (ChMate)", path, path) {
            HaiagaruDialog.Builder(host)
                .setTitle(if (english) "Auto reload" else "自動リロード")
                .setMessage(if (english) "Return to ChMate settings and select Auto reload." else
                    "このバージョンではChMate本体で変更できます。Haiagaru設定を閉じて「設定」から「自動リロード」を選んでください。")
                .setPositiveButton(android.R.string.ok, null).show()
        })
    }
    return nativeReload + listOf(
        action("Haiagaru更新履歴", "Haiagaru update history", "バージョンごとの変更点・追加機能", "Changes by version") {
            UpdateHistory.show(host)
        },
        action("プリセットを選び直す", "Choose a preset", "初期設定・おすすめ・広告削除のみ", "Defaults, recommended or ads-only setup") {
            MinimalSetup.choose(host)
        },
        action("設定を共有", "Share settings", "設定リンク・設定ファイルを作成", "Create a settings link or file") {
            SettingsProfiles.shareChoices(host)
        },
        action("設定を読み込む", "Load settings", "設定リンク・.haiagaruファイルから復元", "Restore from a link or file", loadSettings),
        action("サポート板", "Support board", "Haiagaruのサポートスレッド", "Open the Haiagaru support thread") {
            SettingsSupport.showGuide(host)
        },
        action("よくある質問", "Frequently asked questions", "GitHubのFAQを開く", "Open the FAQ in the app") {
            host.startActivity(SettingsSupport.faqIntent(host))
        },
    )
}

/** Paragraphs belong below the field, never inside its floating label. */
internal fun labeledSetting(control: View, text: String): BoundSetting {
    val detailed = text.contains('\n') || text.length > 100
    return BoundSetting(control, if (detailed) text.lineSequence().first().take(80) else text,
        description = if (detailed) text else "")
}

internal fun prepareSettingsBindings(root: ViewGroup) {
    for (index in 0 until root.childCount) {
        val view = root.getChildAt(index)
        if (view is LiveSettings.Choice) {
            // Deliver the initial selection normally sent by an attached Spinner.
            // LiveSettings suppresses saves for unchanged selections.
            view.onItemSelectedListener?.onItemSelected(view, null, view.selectedItemPosition, view.selectedItemId)
        } else if (view is ViewGroup) prepareSettingsBindings(view)
    }
}

internal fun settingsRows(root: ViewGroup): List<BoundSetting> = settingsRows(root, false)

internal fun settingsRows(
    root: ViewGroup,
    includeHidden: Boolean,
    includeCatalogOnly: Boolean = false,
): List<BoundSetting> {
    val result = mutableListOf<BoundSetting>()
    fun collect(parent: ViewGroup, available: () -> Boolean = { true }, trail: String = "") {
        var index = 0
        while (index < parent.childCount) {
            val view = parent.getChildAt(index++)
            (view as? LiveSettings.Toggle)?.syncSavedValue()
            val settingKey = SettingsProfiles.changedSettingKey(view)
            if (settingKey != null) when (view) {
                is CompoundButton -> SettingsProfiles.observeRowValue(settingKey, view.isChecked)
                is EditText -> SettingsProfiles.observeRowValue(settingKey, view.text?.toString()?.trim())
                is SeekBar -> SettingsProfiles.observeRowValue(settingKey, view.progress)
            }
            if (!includeHidden && view.visibility != View.VISIBLE) continue
            if (!includeCatalogOnly && view.getTag(SettingsSection.CATALOG_ONLY_TAG) == true) continue
            if (view is SettingsSection) {
                result.add(sectionSetting(view, includeHidden, includeCatalogOnly).inheriting(available, trail))
                continue
            }
            val next = parent.getChildAt(index)
            if (view is TextView && view !is Button && view !is EditText &&
                !view.hasOnClickListeners() && (next is EditText || next is Spinner || next is SeekBar)) {
                index++
                if (includeHidden || next.visibility == View.VISIBLE) {
                    val text = view.text.toString()
                    // Floating labels cannot display paragraphs, route syntax or examples.
                    // Keep the complete help text in the row, separate from its short label.
                    val row = if (next is SeekBar) BoundSetting(next, next.contentDescription?.toString().orEmpty())
                        else labeledSetting(next, text)
                    result.add(row.copy(available = available, enabled = row.enabled && available(), searchTrail = trail))
                }
            } else if (view is ViewGroup && view !is Spinner) collect(view, available, trail)
            else if (view is TextView || view is Spinner || view is ImageView || view is SeekBar) {
                val label = if (view is EditText) view.hint?.toString() ?: view.contentDescription?.toString().orEmpty()
                    else if (view is TextView) view.text.toString() else view.contentDescription?.toString().orEmpty()
                result.add(BoundSetting(view, label, available = available, searchTrail = trail))
            }
        }
    }
    collect(root)
    val grouped = mutableListOf<BoundSetting>()
    for (row in result) {
        val help = row.control is TextView && row.control !is Button && row.control !is EditText &&
            !row.control.hasOnClickListeners() && !row.control.isLongClickable && row.previewColor == null && row.control.text !is android.text.Spanned
        if (help && grouped.isNotEmpty() && grouped.last().children == null) {
            val previous = grouped.removeAt(grouped.lastIndex)
            grouped.add(previous.copy(description = listOf(previous.description, row.label).filter { it.isNotBlank() }.joinToString("\n\n")))
        } else grouped.add(row)
    }
    return grouped
}

private fun BoundSetting.inheriting(parent: () -> Boolean, trail: String): BoundSetting {
    val own = available
    val combined = { parent() && own() }
    return copy(available = combined, enabled = control.isEnabled && combined(),
        children = children?.map { it.inheriting(parent, trail) }, searchTrail = listOf(trail, searchTrail).filter { it.isNotBlank() }.joinToString(" > "))
}

internal fun sectionSetting(
    section: SettingsSection,
    includeHidden: Boolean = false,
    includeCatalogOnly: Boolean = false,
): BoundSetting =
    BoundSetting(section, section.title, description = section.summary,
        children = settingsRows(section, includeHidden, includeCatalogOnly)
            .map { it.inheriting({ section.available.asBoolean }, section.title) })

/** Flatten settings so section children render below their headings and stay searchable. */
internal fun flattenedSettingsRows(
    root: ViewGroup,
    includeHidden: Boolean = false,
    includeCatalogOnly: Boolean = false,
): List<BoundSetting> {
    fun flatten(rows: List<BoundSetting>): List<BoundSetting> = rows.flatMap { row ->
        row.children?.let { flatten(it) } ?: listOf(row)
    }
    return flatten(settingsRows(root, includeHidden, includeCatalogOnly))
}

/** Search nested destination forms without opening dialogs or starting their activities. */
internal fun searchableSettingsRows(root: ViewGroup): List<BoundSetting> = buildList {
    fun collect(rows: List<BoundSetting>, parent: SettingsSection.SearchForm?, trail: String) {
        for (row in rows) {
            row.children?.let {
                collect(it, parent, listOf(trail, row.label).filter(String::isNotBlank).joinToString(" > "))
                continue
            }
            if (parent == null) add(row)
            else if (row.control is Button || row.control is EditText || row.control is Spinner ||
                row.control is SeekBar || row.control.hasOnClickListeners()) {
                val open = Runnable {
                    if (row.control.getTag(SettingsSection.SEARCH_FORM_TAG) != null) row.control.performClick()
                    else parent.open.accept(row.label)
                }
                val proxy = Button(root.context).apply {
                    text = row.label
                    setOnClickListener { open.run() }
                    setTag(SettingsSection.SEARCH_OPEN_TAG, open)
                    setTag(SettingsSection.KEYWORDS_TAG, row.control.getTag(SettingsSection.KEYWORDS_TAG))
                }
                add(BoundSetting(proxy, row.label, description = row.description, searchTrail = trail))
            }
            val nested = row.control.getTag(SettingsSection.SEARCH_FORM_TAG) as? SettingsSection.SearchForm ?: continue
            if (!row.control.isEnabled) continue
            val nestedTrail = listOf(trail, row.label).filter(String::isNotBlank).joinToString(" > ")
            val form = try {
                nested.model()
            } catch (unavailable: RuntimeException) {
                android.util.Log.w("Haiagaru", "Could not index nested settings: ${row.label}", unavailable)
                continue
            }
            collect(settingsRows(form, includeHidden = true), nested, nestedTrail)
        }
    }
    collect(settingsRows(root, includeHidden = true), null, "")
}

@Composable
private fun SelectableSettingLabel(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    if (LocalSettingCopyPath.current.isEmpty()) Box(modifier) { content() }
    else androidx.compose.foundation.text.selection.SelectionContainer(modifier) { content() }
}

@Composable
internal fun SettingSwitchRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    enabled: Boolean = true,
    onLongClick: (() -> Unit)? = null,
    label: @Composable () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp)
            .combinedClickable(enabled = enabled, role = Role.Switch,
                onClick = { onCheckedChange(!checked) }, onLongClick = onLongClick)
            .semantics { toggleableState = if (checked) ToggleableState.On else ToggleableState.Off }
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(Modifier.weight(1f)) { label() }
        val dark = MaterialTheme.colorScheme.surface.luminance() < .5f
        Switch(
            checked = checked, onCheckedChange = null, enabled = enabled,
            colors = SwitchDefaults.colors(
                checkedTrackColor = if (dark) HaiagaruUi.settingsCategoryColor else Color(0xFF4A8FC6),
                checkedThumbColor = Color(0xFF102E48),
            ),
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun BoundSettingRow(item: BoundSetting, changed: () -> Unit) = BoundSettingRow(item, changed, null)

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
internal fun BoundSettingRow(item: BoundSetting, changed: () -> Unit, onLongClick: (() -> Unit)?) {
    val highlight = LocalSettingHighlight.current
    val customized = LocalCustomizedSettings.current
    val settingKey = SettingsProfiles.changedSettingKey(item.control)
    val custom = settingKey != null && settingKey in customized
    val displayLabel = if (custom && item.control !is SettingsSection) "${item.label} *" else item.label
    val bringIntoView = remember { BringIntoViewRequester() }
    var blue by remember(item.control, highlight) { mutableStateOf(false) }
    LaunchedEffect(item.control, highlight) {
        if (highlight.isNotBlank() && item.label == highlight) {
            withFrameNanos { }
            withFrameNanos { }
            bringIntoView.bringIntoView()
            repeat(6) { blue = !blue; kotlinx.coroutines.delay(350) }
            blue = false
        }
    }
    Column(Modifier.fillMaxWidth().bringIntoViewRequester(bringIntoView)
        .background(if (blue) Color(0x55448AFF) else Color.Transparent)) {
        BoundSettingContent(item, changed, displayLabel, onLongClick)
    }
}

internal val LocalSettingHighlight = staticCompositionLocalOf { "" }
internal val LocalCustomizedSettings = staticCompositionLocalOf<Set<String>> { emptySet() }
internal fun String.withoutChangedSettingMarker() = removeSuffix(" *")

@Composable
private fun BoundSettingContent(item: BoundSetting, changed: () -> Unit, displayLabel: String, onLongClick: (() -> Unit)? = null) {
    val view = item.control
    val nativeLongClick = {
        if (view.isAttachedToWindow && view.parent != null) {
            view.performLongClick()
            changed()
        }
    }
    when (view) {
        is SettingsSection -> {
            Column(Modifier.fillMaxWidth()) {
                ListItem(headlineContent = { SelectableSettingLabel { Text(displayLabel, style = MaterialTheme.typography.titleMedium, fontSize = 17.sp,
                    color = MaterialTheme.colorScheme.onSurface) } },
                    supportingContent = { if (item.description.isNotBlank()) Text(item.description) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    modifier = Modifier.fillMaxWidth())
                if (!view.available.asBoolean && view.unavailableMessage.isNotBlank()) Text(view.unavailableMessage,
                    Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Column(Modifier.padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    item.children.orEmpty().forEachIndexed { index, child ->
                        if (index > 0) HorizontalDivider(Modifier.padding(horizontal = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant)
                        key(child.label, index) { BoundSettingRow(child.refreshed(), changed) }
                    }
                }
            }
        }
        is android.widget.RadioButton -> {
            Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).selectable(selected = item.checked == true, enabled = item.enabled, role = Role.RadioButton) {
                view.performClick()
                changed()
            }.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = item.checked == true, onClick = null, enabled = item.enabled)
                SelectableSettingLabel(Modifier.weight(1f).padding(start = 12.dp)) { Text(displayLabel, style = MaterialTheme.typography.bodyLarge) }
            }
        }
        is CompoundButton -> {
            var checked by remember(view, item.checked) { mutableStateOf(view.isChecked) }
            SettingSwitchRow(checked, onCheckedChange = {
                if (view.isChecked != it) view.performClick()
                checked = view.isChecked
                changed()
            }, enabled = item.enabled, onLongClick = onLongClick) {
                SelectableSettingLabel {
                    Text(displayLabel, style = MaterialTheme.typography.bodyLarge,
                        color = if (item.enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        is SeekBar -> BoundSeekBar(view, displayLabel, changed)
        is EditText -> BoundTextField(view, displayLabel, enabled = item.enabled, changed = changed,
            native = item.text.orEmpty(), error = item.error)
        is ImageView -> view.drawable?.let { drawable ->
            val bitmap = remember(drawable) { drawable.toBitmap(width = 96, height = 96).asImageBitmap() }
            Image(bitmap, view.contentDescription?.toString(), modifier = Modifier.size(56.dp).padding(8.dp)
                .combinedClickable(enabled = view.isEnabled && (view.hasOnClickListeners() || view.isLongClickable),
                    onClick = { view.performClick(); changed() }, onLongClick = onLongClick ?: nativeLongClick),
                colorFilter = if (view.tag == false) androidx.compose.ui.graphics.ColorFilter.tint(MaterialTheme.colorScheme.onSurface) else null)
        }
        is Spinner -> {
            var choosing by remember(view) { mutableStateOf(false) }
            ListItem(headlineContent = { SelectableSettingLabel { Text(displayLabel) } },
                supportingContent = { Text(item.currentChoice.orEmpty()) },
                trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable(enabled = item.enabled) { choosing = true })
            if (choosing) AlertDialog(onDismissRequest = { choosing = false },
                title = { Text(displayLabel) }, text = {
                    androidx.compose.foundation.lazy.LazyColumn {
                        items(view.count) { index ->
                            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).selectable(selected = view.selectedItemPosition == index, role = Role.RadioButton) {
                                view.setSelection(index)
                                // Offscreen Spinners have no layout pass to deliver selection callbacks.
                                view.onItemSelectedListener?.onItemSelected(view, null, index, view.getItemIdAtPosition(index))
                                choosing = false; changed()
                            }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                RadioButton(selected = view.selectedItemPosition == index, onClick = null)
                                Text(view.getItemAtPosition(index).toString(), Modifier.weight(1f).padding(start = 12.dp))
                            }
                        }
                    }
                }, confirmButton = { TextButton(onClick = { choosing = false }) { Text("閉じる") } })
        }
        is Button -> ListItem(headlineContent = { SelectableSettingLabel { Text(displayLabel) } },
            supportingContent = item.currentChoice?.let { value -> { Text(value) } },
            trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null) },
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            modifier = Modifier.fillMaxWidth().combinedClickable(enabled = item.enabled,
                onClick = { view.performClick(); changed() }, onLongClick = onLongClick ?: if (LocalSettingCopyPath.current.isEmpty()) nativeLongClick else null))
        is TextView -> {
            if (item.previewColor != null) Text(view.text.toString(),
                style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.fillMaxWidth().background(Color(item.previewColor), MaterialTheme.shapes.small).padding(12.dp))
            else if (view.hasOnClickListeners() || view.isLongClickable) SelectableSettingLabel { Text(view.text.toString(),
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    .combinedClickable(enabled = view.isEnabled, onClick = { view.performClick(); changed() },
                        onLongClick = onLongClick ?: if (LocalSettingCopyPath.current.isEmpty()) nativeLongClick else null).padding(12.dp)) }
            else if (view.text.isNotBlank()) androidx.compose.foundation.text.selection.SelectionContainer {
                val content = androidx.compose.ui.text.buildAnnotatedString {
                    append(view.text.toString())
                    val spanned = view.text as? android.text.Spanned
                    spanned?.getSpans(0, spanned.length, android.text.style.URLSpan::class.java)?.forEach { link ->
                        addLink(androidx.compose.ui.text.LinkAnnotation.Url(link.url), spanned.getSpanStart(link), spanned.getSpanEnd(link))
                    }
                }
                Text(content, style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(12.dp))
            }
        }
    }
    if (item.description.isNotBlank() && view !is SettingsSection) {
        HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = MaterialTheme.colorScheme.outlineVariant)
        androidx.compose.foundation.text.selection.SelectionContainer {
            Text(item.description, style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp))
        }
    }
}

@Composable
internal fun BoundTextField(view: EditText, title: String, enabled: Boolean = view.isEnabled, changed: () -> Unit = {},
    native: String = view.text.toString(), error: String? = view.error?.toString()) {
    // TextFieldValue preserves cursor/selection/composition while the native binding validates text.
    var value by remember(view) { mutableStateOf(androidx.compose.ui.text.input.TextFieldValue(native)) }
    val current = view.text.toString()
    if (value.text != current) value = androidx.compose.ui.text.input.TextFieldValue(current)
    val numeric = view.inputType and InputType.TYPE_MASK_CLASS == InputType.TYPE_CLASS_NUMBER
    val decimal = numeric && view.inputType and InputType.TYPE_NUMBER_FLAG_DECIMAL != 0
    val secret = view.inputType and InputType.TYPE_MASK_VARIATION == InputType.TYPE_TEXT_VARIATION_PASSWORD
    val search = view.imeOptions and EditorInfo.IME_MASK_ACTION == EditorInfo.IME_ACTION_SEARCH
    val submitSearch = {
        view.onEditorAction(EditorInfo.IME_ACTION_SEARCH)
        changed()
    }
    val keyboard = KeyboardOptions(
        keyboardType = when {
            decimal -> KeyboardType.Decimal
            numeric -> KeyboardType.Number
            else -> KeyboardType.Text
        },
        imeAction = if (search) ImeAction.Search else ImeAction.Default,
    )
    val actions = if (search) KeyboardActions(onSearch = { submitSearch() }) else KeyboardActions.Default
    val enter = if (!search || !enabled) Modifier else Modifier.onPreviewKeyEvent { event ->
        if ((event.key != Key.Enter && event.key != Key.NumPadEnter) || value.composition != null) {
            false
        } else {
            if (event.type == KeyEventType.KeyDown && event.nativeKeyEvent.repeatCount == 0) submitSearch()
            true
        }
    }
    val archiveLayout = LocalArchiveControlLayout.current
    if (archiveLayout < 100) {
        androidx.compose.foundation.text.BasicTextField(value = value, onValueChange = {
            value = it
            if (it.text != view.text.toString()) view.setText(it.text)
            changed()
        }, enabled = enabled, singleLine = view.maxLines == 1,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
            keyboardOptions = keyboard, keyboardActions = actions,
            visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
            modifier = enter.fillMaxWidth().padding(vertical = 2.dp),
            decorationBox = { input ->
                Surface(shape = MaterialTheme.shapes.small,
                    border = androidx.compose.foundation.BorderStroke(1.dp,
                        if (error != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outline),
                    color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Column(Modifier.fillMaxWidth().heightIn(min = (48f + (archiveLayout - 50) * .16f).dp)
                        .padding(horizontal = 12.dp, vertical = (4f + (archiveLayout - 50) * .16f).dp),
                        verticalArrangement = Arrangement.Center) {
                        Text(title.ifBlank { "入力" }, style = MaterialTheme.typography.labelSmall, maxLines = 1,
                            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        input()
                    }
                }
            })
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
        return
    }
    OutlinedTextField(value = value, onValueChange = {
        value = it
        if (it.text != view.text.toString()) view.setText(it.text)
        changed()
    }, label = { SelectableSettingLabel { Text(title.ifBlank { "入力" }, maxLines = 1,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis) } },
        modifier = enter.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
        enabled = enabled, singleLine = view.maxLines == 1,
        minLines = if (view.maxLines == 1) 1 else view.minLines.coerceIn(1, 12),
        keyboardOptions = keyboard, keyboardActions = actions,
        visualTransformation = if (secret) PasswordVisualTransformation() else VisualTransformation.None,
        isError = error != null,
        supportingText = if (error != null) ({ Text(error) }) else null,
        shape = androidx.compose.foundation.shape.RoundedCornerShape(16.dp))
}


@Composable
internal fun BoundSeekBar(view: SeekBar, label: String, changed: () -> Unit) {
    var progress by remember(view) { mutableIntStateOf(view.progress) }
    Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp)) {
        SelectableSettingLabel { Text(label, style = MaterialTheme.typography.bodyLarge) }
        if (view is LiveSettings.Range) Text(view.valueText(), style = MaterialTheme.typography.bodyMedium)
        Slider(value = progress.toFloat().coerceIn(0f, view.max.coerceAtLeast(1).toFloat()),
            onValueChange = { value ->
                if (view is LiveSettings.Range) view.userProgress(value.roundToInt())
                else view.progress = value.roundToInt()
                progress = view.progress
                changed()
            },
            onValueChangeFinished = {
                if (view is LiveSettings.Range) view.finishUserChange()
                changed()
            },
            steps = (view.max - 1).coerceAtLeast(0),
            valueRange = 0f..view.max.coerceAtLeast(1).toFloat(),
            enabled = view.isEnabled)
    }
}
