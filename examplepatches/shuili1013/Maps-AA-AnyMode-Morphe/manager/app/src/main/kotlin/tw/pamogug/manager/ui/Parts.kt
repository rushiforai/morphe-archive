package tw.pamogug.manager.ui

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import android.widget.Toast
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.Hyphens
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import java.io.File
import tw.pamogug.manager.R
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.install.packageUri

/** Scrolls, and stays readable on a wide screen. */
@Composable
fun Page(content: @Composable ColumnScope.() -> Unit) = Box(Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()), Alignment.TopCenter) {
    Column(
        Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(horizontal = 16.dp).padding(top = 12.dp, bottom = 24.dp + bottomInset()),
        Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** Something that was not there before fades in. */
@Composable
fun Arrives(content: @Composable () -> Unit) = Fades(true, content = content)

/** Fades in and out, and its place is there or gone at once. What is there [from] the start does not fade in. */
@Composable
fun Fades(shown: Boolean, from: Boolean = false, content: @Composable () -> Unit) = AnimatedVisibility(
    remember { MutableTransitionState(from) }.apply { targetState = shown },
    enter = fadeIn(tween(200)), exit = fadeOut(tween(120)) + shrinkVertically(snap(), Alignment.Top, clip = false),
) { Stack(content = content) }

/** One below the other, without a gap for what is only fading out. */
@Composable
fun Stack(space: Dp = 12.dp, content: @Composable () -> Unit) = Layout(content) { parts, room ->
    val placed = parts.map { it.measure(room.copy(minWidth = 0, minHeight = 0)) }
    val gap = space.roundToPx()
    val tops = placed.runningFold(0) { top, part -> if (part.height > 0) top + part.height + gap else top }
    layout(placed.maxOfOrNull { it.width } ?: 0, (tops.last() - gap).coerceAtLeast(0)) { placed.forEachIndexed { i, part -> part.placeRelative(0, tops[i]) } }
}

/** In columns of the same width, and as high as the highest beside it. */
@Composable
fun <T> Grid(columns: Int, all: List<T>, space: Arrangement.HorizontalOrVertical = Arrangement.spacedBy(8.dp), cell: @Composable (T, Modifier) -> Unit) = Column(Modifier.fillMaxWidth(), space) {
    for (row in all.chunked(columns)) Row(Modifier.height(IntrinsicSize.Min), space) {
        for (each in row) cell(each, Modifier.weight(1f).fillMaxHeight())
        repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
    }
}

/** Room for the gesture bar at the end of what scrolls behind it. */
@Composable
fun bottomInset() = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()

private val CARD = RoundedCornerShape(20.dp)

@Composable
fun Block(padding: Int = 16, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) =
    Surface(Modifier.fillMaxWidth(), CARD, MaterialTheme.colorScheme.surfaceContainer) {
        val click = if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier
        Column(click.padding(padding.dp).animateContentSize(), Arrangement.spacedBy(12.dp), content = content)
    }

/** Names the rows that follow. */
@Composable
fun Divided(title: Int, info: (@Composable () -> Unit)? = null) = Row(
    Modifier.fillMaxWidth().padding(top = 12.dp).heightIn(min = 48.dp),
    verticalAlignment = Alignment.CenterVertically,
) {
    // Both sides are equally wide, so that the title is in the middle with the button beside it.
    HorizontalDivider(Modifier.weight(1f))
    Text(
        stringResource(title), Modifier.padding(horizontal = 12.dp).semantics { heading() },
        style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
        if (info != null) Box(Modifier.offset(x = (-12).dp)) { info() }
        HorizontalDivider(Modifier.weight(1f))
    }
}

@Composable
fun Note(text: String, modifier: Modifier = Modifier) =
    Text(text, modifier, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)

/** Icon, title and one short line. What can be done with it is up to [modifier] and [trailing]. */
@Composable
fun Entry(
    @DrawableRes icon: Int, title: String, note: String?, modifier: Modifier = Modifier, trailing: @Composable RowScope.() -> Unit = {},
) = Row(modifier.fillMaxWidth().heightIn(min = 56.dp), Arrangement.spacedBy(16.dp), Alignment.CenterVertically) {
    Icon(painterResource(icon), null, Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium.copy(hyphens = Hyphens.Auto))
        if (note != null) Note(note)
    }
    trailing()
}

/** An [Entry] that leads somewhere: [out] of this app, or deeper into it. */
@Composable
fun Link(@DrawableRes icon: Int, title: String, note: String?, out: Boolean = false, onClick: () -> Unit) = Entry(
    icon, title, note, Modifier.clip(ROW).clickable(role = Role.Button, onClick = onClick).padding(horizontal = 8.dp, vertical = 10.dp),
) {
    Icon(painterResource(if (out) R.drawable.ic_open else R.drawable.ic_next), null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
}

val ROW = RoundedCornerShape(16.dp)

/** Keeps a longer explanation out of the way. */
@Composable
fun Info(title: String, text: String) {
    var shown by rememberSaveable { mutableStateOf(false) }
    IconButton({ shown = true }) {
        Icon(painterResource(R.drawable.ic_info), stringResource(R.string.info_about, title), Modifier.size(20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (shown) AlertDialog(
        onDismissRequest = { shown = false },
        title = { Text(title) },
        text = { Text(text, Modifier.verticalScroll(rememberScrollState())) },
        confirmButton = { TextButton({ shown = false }) { Text(stringResource(R.string.close)) } },
    )
}

/** A result, told by icon as well as colour, with the full story behind [more]. */
@Composable
fun StatusLine(status: Status, text: String, more: String? = null, note: String? = null) =
    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterVertically) {
        StatusIcon(status)
        if (note == null) Text(text, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
        else Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Text(text, style = MaterialTheme.typography.titleMedium)
            Note(note)
        }
        if (more != null) Info(text, more)
    }

@Composable
fun StatusIcon(status: Status, spoken: String? = null) = Icon(
    painterResource(
        when (status) {
            Status.OK -> R.drawable.ic_ok
            Status.WARNING -> R.drawable.ic_warning
            Status.PROBLEM -> R.drawable.ic_problem
            Status.UNKNOWN -> R.drawable.ic_unknown
        },
    ),
    spoken, Modifier.size(24.dp), tint = status.color(),
)

@Composable
fun Status.color(): Color {
    val dark = isSystemInDarkTheme()
    return when (this) {
        Status.OK -> if (dark) Color(0xFF62D394) else Color(0xFF146C43)
        Status.WARNING -> if (dark) Color(0xFFFFB95C) else Color(0xFF855300)
        Status.PROBLEM -> MaterialTheme.colorScheme.error
        Status.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun MainButton(@DrawableRes icon: Int?, label: String, enabled: Boolean = true, onClick: () -> Unit) = Button(
    onClick, Modifier.fillMaxWidth().heightIn(min = 60.dp), enabled, CARD, contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
) {
    if (icon != null) {
        Icon(painterResource(icon), null, Modifier.size(22.dp))
        Spacer(Modifier.size(10.dp))
    }
    Text(label, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
}

@Composable
fun OtherButton(label: String, enabled: Boolean = true, onClick: () -> Unit) = FilledTonalButton(
    onClick, Modifier.fillMaxWidth().heightIn(min = 48.dp), enabled, RoundedCornerShape(14.dp), contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
) { Text(label, textAlign = TextAlign.Center) }

@Composable
fun OtherButton(label: Int, enabled: Boolean = true, onClick: () -> Unit) = OtherButton(stringResource(label), enabled, onClick)

class Action(@param:DrawableRes val icon: Int, val label: String, val enabled: Boolean = true, val onClick: () -> Unit)

/** Actions of equal rank, joined into one bar. */
@Composable
fun Actions(vararg actions: Action) {
    val shape = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
    // With very large text the names no longer fit side by side.
    if (LocalDensity.current.fontScale > 1.5f) Column(shape, Arrangement.spacedBy(2.dp)) {
        actions.forEach { action ->
            ActionButton(action, Modifier.fillMaxWidth()) {
                Row(it, Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally), Alignment.CenterVertically) { ActionLabel(action) }
            }
        }
    } else Row(shape.height(IntrinsicSize.Min), Arrangement.spacedBy(2.dp)) {
        actions.forEach { action ->
            ActionButton(action, Modifier.weight(1f).fillMaxHeight()) {
                Column(it, Arrangement.spacedBy(6.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) { ActionLabel(action) }
            }
        }
    }
}

@Composable
private fun ActionButton(action: Action, modifier: Modifier, content: @Composable (Modifier) -> Unit) =
    Surface(action.onClick, modifier, action.enabled, RoundedCornerShape(4.dp), MaterialTheme.colorScheme.surfaceContainerHigh) {
        content(Modifier.semantics(mergeDescendants = true) {}.padding(horizontal = 6.dp, vertical = 14.dp))
    }

@Composable
private fun ActionLabel(action: Action) {
    val tint = if (action.enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
    Icon(painterResource(action.icon), null, Modifier.size(22.dp), tint)
    Text(action.label, color = tint, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
}

@Composable
fun Confirm(title: Int, text: Int, confirm: Int, onDismiss: () -> Unit, dismiss: Int = R.string.cancel, onConfirm: () -> Unit) =
    Confirm(title, stringResource(text), confirm, onDismiss, dismiss, onConfirm)

@Composable
fun Confirm(title: Int, text: String, confirm: Int, onDismiss: () -> Unit, dismiss: Int = R.string.cancel, onConfirm: () -> Unit) = AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(title)) },
    text = { Text(text, Modifier.verticalScroll(rememberScrollState())) },
    confirmButton = { TextButton(onClick = { onDismiss(); onConfirm() }) { Text(stringResource(confirm)) } },
    dismissButton = { TextButton(onDismiss) { Text(stringResource(dismiss)) } },
)

@Composable
fun Progress(part: Float?, modifier: Modifier = Modifier.fillMaxWidth()) =
    if (part == null) LinearProgressIndicator(modifier) else LinearProgressIndicator({ part }, modifier, drawStopIndicator = {})

/** Opens another app's screen; phones differ in which of them exist. */
fun Context.open(vararg intents: Intent) {
    for (intent in intents) try {
        return startActivity(intent)
    } catch (e: ActivityNotFoundException) {
        continue
    } catch (e: SecurityException) {
        continue
    }
    toast(R.string.open_failed)
}

fun Context.toast(text: Int) = Toast.makeText(this, text, Toast.LENGTH_LONG).show()

fun Context.openPage(url: String) = open(Intent(Intent.ACTION_VIEW, url.toUri()))

fun Context.openAppInfo(packageName: String) = open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(packageName)))

/** MicroG has no launcher icon; its settings answer this request, under two names, between which Android would ask. */
fun Context.openMicrog(packageName: String) {
    val settings = Intent(Intent.ACTION_APPLICATION_PREFERENCES).setPackage(packageName)
    packageManager.queryIntentActivities(settings, PackageManager.MATCH_DEFAULT_ONLY).firstOrNull()?.activityInfo
        ?.let { settings.setClassName(it.packageName, it.name) }
    open(settings, Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, packageUri(packageName)))
}

/** Shares a copy, so that a new run cannot change what was sent. */
fun Context.shareLog(log: File) {
    if (!log.isFile || log.length() == 0L) return toast(R.string.log_empty)
    val copy = log.copyTo(File(cacheDir, "share/patch-log.txt"), overwrite = true)
    val uri = FileProvider.getUriForFile(this, "$packageName.files", copy)
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_STREAM, uri)
        .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    send.clipData = ClipData.newRawUri(null, uri)
    open(Intent.createChooser(send, null))
}
