package tw.pamogug.manager.report

import android.content.Intent
import android.provider.Settings
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import java.io.Serializable
import kotlinx.coroutines.delay
import tw.pamogug.manager.R
import tw.pamogug.manager.map.Locating
import tw.pamogug.manager.map.PositionPicker
import tw.pamogug.manager.map.Whereabouts
import tw.pamogug.manager.map.locating
import tw.pamogug.manager.map.rememberWhereabouts
import tw.pamogug.manager.map.way
import tw.pamogug.manager.points.MapPoint
import tw.pamogug.manager.ui.Entry
import tw.pamogug.manager.ui.MainButton
import tw.pamogug.manager.ui.Note
import tw.pamogug.manager.ui.ROW
import tw.pamogug.manager.ui.bottomInset
import tw.pamogug.manager.ui.open

private const val PATIENCE_MS = 20_000L

/** Where the pole is. [accuracy] in metres and [atPole] only if it is where the phone was. */
data class Place(val lat: Double, val lng: Double, val accuracy: Int? = null, val atPole: Boolean = false) : Serializable

/**
 * What is said on the map, which has all the room that the few words below it leave: the [place] of the pole, or with
 * [draws] the [way] that traffic goes. Nothing counts until it is confirmed, and [optional] the way can be left out.
 * [begins]: there was no form before it.
 */
@Composable
fun MapStep(
    draws: Boolean, place: Place, way: Int?, both: Boolean, point: MapPoint?, optional: Boolean, begins: Boolean,
    onPlace: (Place) -> Unit, onWay: (way: Int?, both: Boolean) -> Unit,
) {
    val (where, ask) = rememberWhereabouts()
    var now by rememberSaveable(place) { mutableStateOf(place) }
    var drawn by rememberSaveable(way) { mutableStateOf(way) }
    var twice by rememberSaveable(both) { mutableStateOf(both) }
    var jump by remember { mutableStateOf<Fix?>(null) }

    val map = @Composable { modifier: Modifier ->
        PositionPicker(place.lat, place.lng, point, where.fix, jump, modifier, ways(drawn, twice), if (draws) { to -> drawn = to } else null) { lat, lng, byHand ->
            if (!draws) now = if (byHand) Place(lat, lng) else now.copy(lat = lat, lng = lng)
            if (byHand) jump = null
        }
    }
    val panel = @Composable {
        AnimatedContent(draws, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) using SizeTransform { _, _ -> snap() } }, label = "panel") { drawing ->
            Column(Modifier.fillMaxWidth().padding(start = 16.dp, top = 12.dp, end = 16.dp, bottom = 12.dp + bottomInset()), Arrangement.spacedBy(4.dp)) {
                if (begins) Note(stringResource(R.string.report_park))
                if (drawing) {
                    val to = drawn
                    Note(if (to == null) stringResource(R.string.report_to_how) else stringResource(R.string.report_to_again, if (twice) stringResource(R.string.point_both) else way(to)))
                    Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.CenterVertically) {
                        // Always there, so that the map does not change its size under the finger.
                        Row(
                            Modifier.weight(1f).heightIn(min = 56.dp).toggleable(twice, to != null, Role.Checkbox) { twice = it },
                            Arrangement.spacedBy(12.dp), Alignment.CenterVertically,
                        ) {
                            Checkbox(twice, null, enabled = to != null)
                            Text(stringResource(R.string.report_both), color = if (to != null) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = .38f))
                        }
                        TextButton({ drawn = null; twice = false }, enabled = to != null) { Text(stringResource(R.string.report_to_clear)) }
                    }
                    MainButton(null, stringResource(if (to == null && optional) R.string.report_to_skip else R.string.report_to_right), to != null || optional) { onWay(drawn, twice) }
                } else {
                    Note(stringResource(R.string.report_where_how))
                    Here(where, ask, now.atPole) { fix ->
                        jump = fix
                        now = Place(fix.lat, fix.lng, fix.accuracy, true)
                    }
                    MainButton(null, stringResource(R.string.report_place_right)) { onPlace(now) }
                }
            }
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        // With the phone on its side, they stand beside each other.
        if (maxWidth > maxHeight) Row {
            map(Modifier.weight(1f).fillMaxHeight())
            Box(Modifier.width(320.dp).fillMaxHeight().verticalScroll(rememberScrollState()), Alignment.BottomCenter) { panel() }
        } else Column(horizontalAlignment = Alignment.CenterHorizontally) {
            map(Modifier.weight(1f).fillMaxWidth())
            Box(Modifier.widthIn(max = 560.dp).heightIn(max = this@BoxWithConstraints.maxHeight * .6f).verticalScroll(rememberScrollState())) { panel() }
        }
    }
}

/** Which ways a point watches that watches [way], or [both] this one and the opposite. */
fun ways(way: Int?, both: Boolean) = way?.let { if (both) listOf(it, (it + 180) % 360) else listOf(it) }.orEmpty()

/** Puts the pin where the phone is, or says why that cannot be done and what helps. */
@Composable
private fun Here(where: Whereabouts, ask: () -> Unit, used: Boolean, use: (Fix) -> Unit) {
    val context = LocalContext.current
    val fix = where.fix
    var tries by remember { mutableIntStateOf(0) }
    var lost by remember { mutableStateOf(false) }
    LaunchedEffect(tries, where.allowed, where.on, fix == null) {
        lost = false
        delay(PATIENCE_MS)
        lost = true
    }
    val state = locating(where.allowed, where.on, fix, lost)
    val note = when (state) {
        Locating.DENIED -> stringResource(R.string.report_here_denied)
        Locating.OFF -> stringResource(R.string.map_location_off)
        Locating.SEARCHING -> stringResource(R.string.map_locating)
        Locating.LOST -> stringResource(R.string.report_here_lost)
        Locating.POOR -> stringResource(R.string.report_here_poor, fix!!.accuracy)
        Locating.FOUND -> stringResource(R.string.report_here_off_by, fix!!.accuracy)
    }
    val press = Modifier.clip(ROW).clickable(state != Locating.SEARCHING, role = Role.Button) {
        when (state) {
            Locating.DENIED -> ask()
            Locating.OFF -> context.open(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            Locating.LOST -> {
                tries++
                where.start()
            }
            else -> fix?.let(use)
        }
    }
    Entry(R.drawable.ic_locate, stringResource(R.string.report_here), note, press.padding(vertical = 6.dp)) {
        if (state == Locating.SEARCHING) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
        // The pin is there now.
        else if (used) Icon(painterResource(R.drawable.ic_ok), null, Modifier.size(20.dp), tint = MaterialTheme.colorScheme.primary)
    }
}
