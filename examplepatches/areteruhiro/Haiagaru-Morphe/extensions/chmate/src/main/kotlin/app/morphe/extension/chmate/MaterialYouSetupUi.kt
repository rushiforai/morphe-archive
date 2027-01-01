package app.morphe.extension.chmate

import android.app.Activity
import android.graphics.drawable.ColorDrawable
import android.view.ViewGroup
import androidx.activity.ComponentDialog
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

internal object MaterialYouSetupUi {
    private val steps = listOf("配色", "レスの表示形式", "レスのアイコン", "レスの詳細表示", "書き込みの形式")
    private val palettes = listOf(
        "現在のChMate配色" to "", "壁紙連動" to "wallpaper",
        "ライト" to "#FAF8FF,#24232A,#5258A5", "ダーク" to "#20212B,#F1F0F7,#A7A9FF",
        "グリーン" to "#18251E,#EAF6ED,#99D8A6"
    )
    private val styleDescriptions = listOf("ChMate標準のレス表示", "レスごとにパネルを表示",
        "余白を抑えたチャット表示", "自分のレスを右、ほかのレスを左に配置")
    private val iconDescriptions = listOf("アイコンを表示しません", "レス番号を色付きの丸に表示", "人物のシルエットを表示",
        "吹き出しのマークを表示", "星のマークを表示", "投稿者ごとに20色の人物アイコン、または取り込んだ画像を選びます")
    private val composerDescriptions = listOf("ChMateの標準入力画面", "ダイアログ形式で表示", "本文入力をコンパクトに表示")
    private val editorEntries = listOf(
        "共通配色" to "ChMateの配色を使う、壁紙から選ぶ、または色を調整します。",
        "レスの表示形式" to "カード、コンパクト表示、左右の吹き出しを選びます。",
        "レスのアイコン" to "番号バッジ、人物、吹き出し、星のマークを選びます。",
        "レスの詳細表示" to "余白、引用、リンク、投稿者情報の見せ方を調整します。",
        "書き込み画面" to "従来の入力画面、Material Youダイアログ、簡易入力を選びます。",
        "画面別の配色" to "HOME、スレ一覧、レス、設定、書き込み、ビューアを個別に色分けします。",
        "テーマの保存・読み込み・共有" to "全体、配色、レイアウトを保存し、端末間で共有します。"
    )

    @JvmStatic fun show(activity: Activity) {
        val dialog = createDialog(activity)
        val content = ComposeView(dialog.context).apply { setContent { HaiagaruUi.Theme { Setup(activity, dialog) } } }
        dialog.setContentView(content)
        dialog.setOnDismissListener { content.disposeComposition() }
        showDialog(activity, dialog)
    }

    @JvmStatic fun showEditor(activity: Activity) {
        val dialog = createDialog(activity)
        val content = ComposeView(dialog.context).apply { setContent { HaiagaruUi.Theme { Editor(activity, dialog) } } }
        dialog.setContentView(content)
        dialog.setOnDismissListener { content.disposeComposition() }
        showDialog(activity, dialog)
    }

    private fun createDialog(activity: Activity) = ComponentDialog(HaiagaruComposeActivity.dialogContext(activity))

    private fun showDialog(activity: Activity, dialog: ComponentDialog) {
        dialog.show()
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(android.graphics.Color.TRANSPARENT))
            val configuration = activity.resources.configuration
            val density = activity.resources.displayMetrics.density
            val width = minOf(configuration.screenWidthDp * .94f, if (configuration.screenWidthDp >= 720) 1000f else 520f)
            setLayout((width * density).toInt(), ViewGroup.LayoutParams.WRAP_CONTENT)
        }
    }

    @Composable private fun Setup(activity: Activity, dialog: ComponentDialog) {
        val prefs = remember { FeatureSwitches.prefs(activity) }
        var page by remember { mutableIntStateOf(0) }
        var palette by remember { mutableStateOf(prefs.getString(MaterialYouThemes.PALETTE, "").orEmpty()) }
        var style by remember { mutableIntStateOf(prefs.getInt(MaterialYouEditor.STYLE, 0)) }
        var icon by remember { mutableIntStateOf(prefs.getInt(MaterialYouEditor.ICON, MaterialYouEditor.ICON_AUTO)) }
        var details by remember { mutableIntStateOf(prefs.getInt(MaterialYouEditor.DETAILS, 0)) }
        var composer by remember { mutableIntStateOf(prefs.getInt(MaterialYouEditor.COMPOSER, 0)) }
        val colors = remember(palette) { MaterialYouThemes.colors(activity, palette).map { Color(it) } }
        val scheme = MaterialTheme.colorScheme
        val configuration = LocalConfiguration.current
        val density = LocalDensity.current.density
        val wide = configuration.screenWidthDp >= 720
        val width = minOf(configuration.screenWidthDp * .94f, if (wide) 1000f else 520f)
        SideEffect {
            val pixels = (width * density).toInt()
            dialog.window?.let { if (it.attributes.width != pixels) it.setLayout(pixels, ViewGroup.LayoutParams.WRAP_CONTENT) }
        }
        val preview: @Composable () -> Unit = { Preview(colors, style, details, icon, if (page == 4) composer else -1) }
        val choices: @Composable () -> Unit = {
            AnimatedContent(page, label = "theme setup step") { step ->
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    when (step) {
                        0 -> palettes.forEach { (label, value) -> Choice(label, null, palette == value, false) { palette = value } }
                        1 -> MaterialYouEditor.STYLES.forEachIndexed { index, label ->
                            Choice(label, styleDescriptions[index], style == index, false) { style = index }
                        }
                        2 -> MaterialYouEditor.REPLY_ICONS.forEachIndexed { index, label ->
                            Choice(label, iconDescriptions[index], icon == index, false) { icon = index }
                        }
                        3 -> MaterialYouEditor.DETAIL_NAMES.forEachIndexed { index, label ->
                            val flag = 1 shl index
                            Choice(label, null, details and flag != 0, true) { details = details xor flag }
                        }
                        4 -> MaterialYouEditor.COMPOSERS.forEachIndexed { index, label ->
                            Choice(label, composerDescriptions[index], composer == index, false) { composer = index }
                        }
                    }
                }
            }
        }
        Surface(shape = MaterialTheme.shapes.extraLarge, color = scheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, scheme.outlineVariant)) {
            Column(Modifier.fillMaxWidth().heightIn(max = (configuration.screenHeightDp * .88f).dp)
                .padding(if (wide) 24.dp else 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("テーマのクイックセットアップ", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text("${page + 1} / ${steps.size}", color = scheme.onSurfaceVariant, style = MaterialTheme.typography.labelLarge)
                }
                LinearProgressIndicator(progress = { (page + 1f) / steps.size }, modifier = Modifier.fillMaxWidth())
                if (wide) {
                    Row(Modifier.fillMaxWidth().weight(1f, fill = false), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(steps[page], style = MaterialTheme.typography.headlineSmall)
                            choices()
                        }
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { preview() }
                    }
                } else {
                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(steps[page], style = MaterialTheme.typography.headlineSmall)
                        preview()
                        choices()
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (page == 0) dialog.dismiss() else page-- }) { Text(if (page == 0) "取消" else "戻る") }
                    Spacer(Modifier.weight(1f))
                    if (page == 0) TextButton(onClick = { page++ }) { Text("スキップ") }
                    Button(onClick = {
                        if (page < steps.lastIndex) page++ else {
                            prefs.edit().putString(MaterialYouThemes.PALETTE, palette)
                                .putInt(MaterialYouEditor.STYLE, style).putInt(MaterialYouEditor.ICON, icon)
                                .putInt(MaterialYouEditor.DETAILS, details).putInt(MaterialYouEditor.COMPOSER, composer)
                                .putBoolean(MaterialYouEditor.SETUP, true).apply()
                            dialog.dismiss()
                        }
                    }) { Text(if (page == steps.lastIndex) "適用" else "次へ") }
                }
            }
        }
    }

    @Composable private fun Editor(activity: Activity, dialog: ComponentDialog) {
        val prefs = remember { FeatureSwitches.prefs(activity) }
        var selected by remember { mutableIntStateOf(0) }
        val palette = prefs.getString(MaterialYouThemes.PALETTE, "").orEmpty()
        val colors = remember(palette) { MaterialYouThemes.colors(activity, palette).map { Color(it) } }
        val style = prefs.getInt(MaterialYouEditor.STYLE, 0)
        val icon = prefs.getInt(MaterialYouEditor.ICON, MaterialYouEditor.ICON_AUTO)
        val details = prefs.getInt(MaterialYouEditor.DETAILS, 0)
        val composer = prefs.getInt(MaterialYouEditor.COMPOSER, 0)
        val scheme = MaterialTheme.colorScheme
        val configuration = LocalConfiguration.current
        val density = LocalDensity.current.density
        val wide = configuration.screenWidthDp >= 720
        val width = minOf(configuration.screenWidthDp * .94f, if (wide) 1000f else 520f)
        SideEffect { dialog.window?.let { val pixels = (width * density).toInt(); if (it.attributes.width != pixels) it.setLayout(pixels, ViewGroup.LayoutParams.WRAP_CONTENT) } }
        Surface(shape = MaterialTheme.shapes.extraLarge, color = scheme.surfaceContainerHigh,
            border = BorderStroke(1.dp, scheme.outlineVariant)) {
            Column(Modifier.fillMaxWidth().heightIn(max = (configuration.screenHeightDp * .88f).dp)
                .padding(if (wide) 24.dp else 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text("Material You・テーマ編集", style = MaterialTheme.typography.headlineSmall)
                if (wide) {
                    Row(Modifier.fillMaxWidth().weight(1f, fill = false), horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                        Column(Modifier.weight(.92f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            editorEntries.forEachIndexed { index, entry -> Choice(entry.first, null, selected == index, false) { selected = index } }
                        }
                        Column(Modifier.weight(1.08f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(editorEntries[selected].second, color = scheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge)
                            Preview(colors, style, details, icon, composer)
                            Button(onClick = { dialog.dismiss(); MaterialYouEditor.openSection(activity, selected) }) {
                                Text("${editorEntries[selected].first}を編集")
                            }
                        }
                    }
                } else {
                    Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        editorEntries.forEachIndexed { index, entry -> Choice(entry.first, null, selected == index, false) { selected = index } }
                        Text(editorEntries[selected].second, color = scheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
                        Preview(colors, style, details, icon, composer)
                    }
                }
                if (wide) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { dialog.dismiss(); show(activity) }) { Text("クイックセットアップ") }
                        Button(onClick = { dialog.dismiss(); MaterialYouEditor.openSection(activity, selected) }) { Text("項目を編集") }
                        TextButton(onClick = { dialog.dismiss() }) { Text("閉じる") }
                    }
                } else {
                    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            TextButton(onClick = { dialog.dismiss(); show(activity) }, modifier = Modifier.weight(1f)) {
                                Text("クイック設定", maxLines = 1, softWrap = false)
                            }
                            Button(onClick = { dialog.dismiss(); MaterialYouEditor.openSection(activity, selected) }, modifier = Modifier.weight(1f)) {
                                Text("項目を編集", maxLines = 1, softWrap = false)
                            }
                        }
                        TextButton(onClick = { dialog.dismiss() }, modifier = Modifier.align(Alignment.End)) {
                            Text("閉じる", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }
        }
    }

    @Composable private fun Choice(label: String, description: String?, selected: Boolean,
        toggle: Boolean, click: () -> Unit) {
        val scheme = MaterialTheme.colorScheme
        val action = if (toggle) Modifier.toggleable(selected, role = Role.Checkbox) { click() }
            else Modifier.selectable(selected, role = Role.RadioButton, onClick = click)
        Surface(shape = MaterialTheme.shapes.large,
            color = if (selected) scheme.secondaryContainer else scheme.surfaceContainer,
            contentColor = if (selected) scheme.onSecondaryContainer else scheme.onSurface,
            border = BorderStroke(1.dp, if (selected) scheme.primary else scheme.outlineVariant)) {
            Row(action.fillMaxWidth().heightIn(min = 46.dp).padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(label, style = MaterialTheme.typography.bodyLarge)
                    description?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                }
                if (toggle) Checkbox(selected, onCheckedChange = null) else RadioButton(selected, onClick = null)
            }
        }
    }

    @Composable private fun Preview(colors: List<Color>, style: Int, details: Int, icon: Int, composer: Int) {
        val bg = colors[0]
        val ink = colors[1]
        val accent = colors[2]
        Surface(color = bg, contentColor = ink, shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, lerp(bg, accent, .28f))) {
            Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Text("プレビュー", style = MaterialTheme.typography.labelMedium)
                Surface(Modifier.fillMaxWidth(if (style == 3) .86f else 1f),
                    color = lerp(bg, accent, if (style == 0) 0f else .12f), contentColor = ink,
                    shape = if (style == 3) MaterialTheme.shapes.large else MaterialTheme.shapes.small) {
                    Column(Modifier.padding(if (details and 1 == 0) 9.dp else 14.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (icon == MaterialYouEditor.ICON_AUTO) {
                                IconSample(2, Color(MaterialYouEditor.PERSON_COLORS[0]))
                                IconSample(2, Color(MaterialYouEditor.PERSON_COLORS[6]))
                                IconSample(2, Color(MaterialYouEditor.PERSON_COLORS[11]))
                            } else if (icon > 0) IconSample(icon, accent)
                            Text(if (style >= 2) "●  名無しさん   12:34" else "1  名無しさん   12:34",
                                fontWeight = if (details and 8 != 0) FontWeight.Bold else FontWeight.Normal,
                                style = MaterialTheme.typography.labelMedium)
                        }
                        Text("このスレのレスはこう見えます。", style = MaterialTheme.typography.bodyMedium)
                        Text("https://example.com", color = if (details and 4 == 0) ink else accent,
                            style = MaterialTheme.typography.bodySmall)
                    }
                }
                Surface(Modifier.align(if (style == 3) Alignment.End else Alignment.Start)
                    .fillMaxWidth(if (style == 3) .76f else 1f),
                    color = lerp(bg, accent, if (style == 3) .21f else .06f), contentColor = ink,
                    shape = if (style == 3) MaterialTheme.shapes.large else MaterialTheme.shapes.small) {
                    Text(">>1  返信の見本です", Modifier.padding(9.dp),
                        fontWeight = if (details and 2 == 0) FontWeight.Normal else FontWeight.Bold,
                        style = MaterialTheme.typography.bodyMedium)
                }
                if (composer >= 0) Surface(Modifier.fillMaxWidth(), color = lerp(bg, accent, .16f), contentColor = ink,
                    shape = if (composer == 2) MaterialTheme.shapes.extraLarge else MaterialTheme.shapes.medium) {
                    Text(if (composer == 2) "本文を入力                         送信" else "本文を入力                         書き込む",
                        Modifier.padding(9.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }

    @Composable private fun IconSample(style: Int, color: Color) {
        Canvas(Modifier.size(22.dp)) {
            val canvas = drawContext.canvas.nativeCanvas
            val save = canvas.save()
            canvas.scale(size.width / 24f, size.height / 24f)
            val paint = android.graphics.Paint(android.graphics.Paint.ANTI_ALIAS_FLAG).apply {
                this.color = color.toArgb()
                this.style = android.graphics.Paint.Style.FILL
            }
            when (style) {
                1 -> {
                    canvas.drawCircle(12f, 12f, 11f, paint)
                    paint.color = android.graphics.Color.WHITE
                    paint.textAlign = android.graphics.Paint.Align.CENTER
                    paint.typeface = android.graphics.Typeface.create(android.graphics.Typeface.DEFAULT, android.graphics.Typeface.BOLD)
                    paint.textSize = 10f
                    val metrics = paint.fontMetrics
                    canvas.drawText("12", 12f, 12f - (metrics.ascent + metrics.descent) / 2f, paint)
                }
                2 -> {
                    canvas.drawCircle(12f, 12f, 11f, paint)
                    paint.color = android.graphics.Color.WHITE
                    canvas.drawCircle(12f, 8f, 3.2f, paint)
                    canvas.drawRoundRect(6.4f, 12.5f, 17.6f, 19.5f, 5.5f, 5.5f, paint)
                }
                3 -> {
                    canvas.drawRoundRect(2f, 3f, 22f, 18f, 5f, 5f, paint)
                    val tail = android.graphics.Path().apply { moveTo(7f, 16f); lineTo(6f, 22f); lineTo(13f, 17f); close() }
                    canvas.drawPath(tail, paint)
                    paint.color = android.graphics.Color.WHITE
                    canvas.drawCircle(8f, 10.5f, 1.3f, paint); canvas.drawCircle(12f, 10.5f, 1.3f, paint); canvas.drawCircle(16f, 10.5f, 1.3f, paint)
                }
                4 -> {
                    val star = android.graphics.Path()
                    for (i in 0 until 10) {
                        val angle = -Math.PI / 2 + i * Math.PI / 5
                        val radius = if (i % 2 == 0) 11.0 else 4.7
                        val x = 12 + kotlin.math.cos(angle) * radius
                        val y = 12 + kotlin.math.sin(angle) * radius
                        if (i == 0) star.moveTo(x.toFloat(), y.toFloat()) else star.lineTo(x.toFloat(), y.toFloat())
                    }
                    star.close(); canvas.drawPath(star, paint)
                }
            }
            canvas.restoreToCount(save)
        }
    }
}
