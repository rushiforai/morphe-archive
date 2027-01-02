package tw.pamogug.manager.report

import android.graphics.BitmapFactory
import android.util.Patterns
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.net.URL
import java.time.LocalDate
import java.time.ZoneId
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import tw.pamogug.manager.BuildConfig
import tw.pamogug.manager.R
import tw.pamogug.manager.health.Status
import tw.pamogug.manager.map.ITEMS
import tw.pamogug.manager.map.PointFacts
import tw.pamogug.manager.map.PointName
import tw.pamogug.manager.map.away
import tw.pamogug.manager.map.metres
import tw.pamogug.manager.map.way
import tw.pamogug.manager.ui.Arrives
import tw.pamogug.manager.ui.Block
import tw.pamogug.manager.ui.Fades
import tw.pamogug.manager.ui.Grid
import tw.pamogug.manager.ui.Link
import tw.pamogug.manager.ui.MainButton
import tw.pamogug.manager.ui.Note
import tw.pamogug.manager.ui.Page
import tw.pamogug.manager.ui.Stack
import tw.pamogug.manager.ui.color

private const val MAX_NOTE = 200
private const val MAX_CONTACT = 120
/** The two sorts of enforcement, and what each of them can watch. */
private val SORTS = listOf(
    Triple("speed", R.string.point_speed, listOf("speed", "average")),
    Triple("enforcement", R.string.point_enforcement, ITEMS.keys.toList() - setOf("speed", "average")),
)
private val SPEEDS = 30..110 step 10

/** The form for the report that was begun. [done] leaves it. */
@Composable
fun ReportScreen(desk: ReportDesk, done: () -> Unit) {
    val start = desk.start
    if (start == null) {
        // Android had ended the app in between.
        LaunchedEffect(Unit) { done() }
        return
    }
    val scope = rememberCoroutineScope()
    val point = start.point
    val first = Place(start.lat, start.lng)
    var id by rememberSaveable { mutableStateOf(UUID.randomUUID().toString()) }
    var type by rememberSaveable { mutableStateOf(if (point == null) ReportType.MISSING else null) }
    var place by rememberSaveable { mutableStateOf(first) }
    var placed by rememberSaveable { mutableStateOf(start.placed) }
    var sorts by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var items by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var way by rememberSaveable { mutableStateOf<Int?>(null) }
    var both by rememberSaveable { mutableStateOf(false) }
    var limit by rememberSaveable { mutableStateOf<Int?>(null) }
    var limitSlow by rememberSaveable { mutableStateOf<Int?>(null) }
    var lane by rememberSaveable { mutableStateOf<String?>(null) }
    var moreLimits by rememberSaveable { mutableStateOf(false) }
    var note by rememberSaveable { mutableStateOf("") }
    var contact by rememberSaveable { mutableStateOf("") }
    // One that is missing is placed and given its way first. After that the map is only for changing them.
    var reached by rememberSaveable { mutableStateOf(point != null) }
    var sent by rememberSaveable { mutableStateOf(false) }
    var problem by rememberSaveable { mutableStateOf<Int?>(null) }
    var busy by remember { mutableStateOf(false) }
    // The report that waits for the check.
    var waits by remember { mutableStateOf<Report?>(null) }
    val scroll = rememberScrollState()
    val resolver = LocalContext.current.contentResolver
    val links = LocalUriHandler.current
    val pick = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(MOST_PHOTOS)) { chosen ->
        if (chosen.isNotEmpty()) scope.launch {
            val room = MOST_PHOTOS - desk.photos.size
            val made = withContext(Dispatchers.IO) { chosen.take(room).map { smaller(resolver, it) } }
            desk.photos += made.filterNotNull()
            problem = if (null in made) R.string.report_photo_bad else if (chosen.size > room) R.string.report_photo_many else null
        }
    }

    fun ask(question: () -> Answer, then: () -> Unit) {
        busy = true
        problem = null
        scope.launch {
            val answer = withContext(Dispatchers.IO) { question() }
            busy = false
            if (answer == Answer.Done) then() else problem = answer.text()
        }
    }

    if (sent) return Page { Arrives {
        Column(Modifier.fillMaxWidth().padding(vertical = 32.dp), Arrangement.spacedBy(8.dp), Alignment.CenterHorizontally) {
            Tick()
            Text(stringResource(R.string.report_thanks), Modifier.padding(top = 8.dp).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
            Note(stringResource(R.string.report_thanks_why))
        }
        MainButton(null, stringResource(R.string.report_done), !busy, done)
        TextButton({
            ask({ desk.takeBack(id) }) {
                sent = false
                desk.photos.clear()
                id = UUID.randomUUID().toString()
            }
        }, Modifier.fillMaxWidth().heightIn(min = 48.dp), !busy) { Text(stringResource(R.string.report_take_back)) }
        Problem(problem)
    } }

    val to = ways(way, both)
    fun send() {
        val chosen = type ?: return
        val all = chosen == ReportType.MISSING
        val slow = limitSlow
        problem = when {
            (all || chosen == ReportType.KIND) && sorts.isEmpty() -> R.string.report_needs_items
            (all || chosen == ReportType.KIND) && SORTS.any { (sort, _, below) -> sort in sorts && below.none { it in items } } -> R.string.report_needs_below
            chosen == ReportType.POSITION && !placed -> R.string.report_needs_place
            chosen == ReportType.DIRECTION && to.isEmpty() -> R.string.report_needs_to
            chosen == ReportType.LIMIT && limit == null -> R.string.report_needs_limit
            slow != null && slow > (limit ?: 0) -> R.string.report_wrong_limit
            contact.isNotBlank() && !Patterns.EMAIL_ADDRESS.matcher(contact.trim()).matches() -> R.string.report_wrong_contact
            else -> null
        }
        if (problem != null) return
        busy = true
        val where = place.takeIf { chosen.placed }
        waits = Report(
            id, point?.id, chosen, where?.lat, where?.lng, where?.accuracy, where?.atPole == true,
            to, limit, slow, lane, items, LocalDate.now(ZoneId.of("Asia/Taipei")).toString(), note.trim(), start.data, BuildConfig.VERSION_NAME,
        )
    }

    BackHandler(desk.step != Step.FORM && (reached || desk.step == Step.WAY && !start.placed)) { desk.step = if (reached) Step.FORM else Step.PLACE }
    AnimatedContent(desk.step != Step.FORM, transitionSpec = { fadeIn(tween(200)) togetherWith fadeOut(tween(120)) }, label = "step") { mapped ->
        if (mapped) return@AnimatedContent MapStep(
            desk.step == Step.WAY, place, way, both, point, point == null, !reached && (desk.step == Step.PLACE || start.placed),
            onPlace = {
                place = it
                placed = true
                problem = null
                desk.step = if (reached) Step.FORM else Step.WAY
            },
        ) { newWay, newBoth ->
            way = newWay
            both = newBoth
            problem = null
            reached = true
            desk.step = Step.FORM
        }
        Column(Modifier.fillMaxSize().imePadding()) {
            Box(Modifier.weight(1f).fillMaxWidth().verticalScroll(scroll), Alignment.TopCenter) { Box(Modifier.widthIn(max = 560.dp).fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp)) { Stack(20.dp) {
                if (point != null) Stack {
                    Note(stringResource(R.string.report_park))
                    Block {
                        PointName(point)
                        PointFacts(point)
                    }
                }
                if (point != null) Question(R.string.report_what) {
                    Grid(2, ReportType.entries - ReportType.MISSING) { each, modifier ->
                        Choice(type == each, stringResource(each.title), modifier) {
                            if (type != each) {
                                place = first
                                placed = false
                            }
                            type = each
                            problem = null
                        }
                    }
                }
                val all = type == ReportType.MISSING
                Fades(all || type == ReportType.POSITION || type == ReportType.DIRECTION) { Block(8) {
                    // What it was for last, which it still shows while it goes away.
                    val use = remember { mutableStateOf(type) }
                    if (type == ReportType.POSITION || type == ReportType.DIRECTION) use.value = type
                    if (use.value != ReportType.DIRECTION) Link(R.drawable.ic_place, stringResource(R.string.report_place), place.told(placed, first.takeIf { point != null })) { if (!busy) desk.step = Step.PLACE }
                    if (use.value != ReportType.POSITION) Link(
                        R.drawable.ic_direction, stringResource(R.string.fact_to),
                        way?.let { if (both) stringResource(R.string.point_both) else way(it) } ?: stringResource(if (all) R.string.report_to_optional else R.string.report_to_none),
                    ) { if (!busy) desk.step = Step.WAY }
                } }
                Fades(all || type == ReportType.KIND) { Stack(20.dp) {
                    Question(R.string.report_items, R.string.report_items_how) {
                        Grid(2, SORTS) { (sort, name, below), modifier ->
                            Choice(sort in sorts, stringResource(name), modifier, many = true) {
                                if (sort in sorts) {
                                    sorts = sorts - sort
                                    items = items - below.toSet()
                                } else {
                                    sorts = sorts + sort
                                    // Most speed cameras are of the plain sort.
                                    if (sort == "speed") items = items + "speed"
                                }
                                problem = null
                            }
                        }
                    }
                    for ((sort, name, below) in SORTS) Fades(sort in sorts) {
                        Question(name) {
                            Grid(2, below) { item, modifier ->
                                Choice(item in items, stringResource(if (item == "speed") R.string.report_speed_plain else ITEMS.getValue(item)), modifier, many = true) {
                                    items = if (item in items) items - item else items + item
                                    problem = null
                                }
                            }
                        }
                    }
                } }
                Fades(all || type == ReportType.LIMIT) { Stack {
                    Question(R.string.report_speed, R.string.report_skip.takeIf { all }) { Speeds(limit) { limit = it; problem = null } }
                    Fades(!moreLimits, from = true) {
                        TextButton({ moreLimits = true }, Modifier.heightIn(min = 48.dp)) {
                            Icon(painterResource(R.drawable.ic_add), null, Modifier.padding(end = 8.dp).size(18.dp))
                            Text(stringResource(R.string.report_speed_more))
                        }
                    }
                    Fades(moreLimits) { Stack(20.dp) {
                        Question(R.string.report_lane) {
                            Grid(3, listOf(null to R.string.report_lane_all, "fast" to R.string.point_lane_fast, "slow" to R.string.point_lane_slow)) { (key, name), modifier ->
                                Choice(lane == key, stringResource(name), modifier, plain = true) {
                                    lane = key
                                    if (key != null) limitSlow = null
                                }
                            }
                        }
                        Question(R.string.report_speed_slow) {
                            Speeds(limitSlow) {
                                limitSlow = it
                                lane = null
                                problem = null
                            }
                        }
                    } }
                } }
                Fades(type != null) { Stack(20.dp) {
                    Question(R.string.report_more) {
                        OutlinedTextField(note, { note = it.take(MAX_NOTE) }, Modifier.fillMaxWidth(), label = { Text(stringResource(R.string.report_note)) }, shape = TILE, minLines = 3, maxLines = 6)
                        Photos(desk.photos, { if (!busy) desk.photos.remove(it) }) { if (!busy) pick.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                        Stack(4.dp) {
                            OutlinedTextField(
                                contact, { contact = it.take(MAX_CONTACT); if (problem == R.string.report_wrong_contact) problem = null }, Modifier.fillMaxWidth(),
                                label = { Text(stringResource(R.string.report_contact)) },
                                isError = problem == R.string.report_wrong_contact, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), shape = TILE,
                            )
                            Note(stringResource(R.string.report_contact_why))
                        }
                    }
                    TextButton({ links.openUri(URL(URL(desk.address), "privacy").toString()) }, Modifier.heightIn(min = 48.dp), contentPadding = PaddingValues(0.dp)) { Text(stringResource(R.string.report_privacy)) }
                } }
            } } }
            // Always within reach, and what is wrong is said where the button was pressed.
            Surface(color = MaterialTheme.colorScheme.surfaceContainer) { Box(Modifier.fillMaxWidth().navigationBarsPadding(), Alignment.Center) {
                Column(Modifier.widthIn(max = 560.dp).padding(horizontal = 16.dp, vertical = 10.dp)) { Stack(8.dp) {
                    Problem(problem)
                    waits?.let { report -> HumanCheck(desk.address) { token ->
                        waits = null
                        busy = false
                        if (token == null) problem = R.string.report_robot
                        else ask({ desk.send(report, token, contact.trim(), desk.photos.toList()) }) { sent = true }
                    } }
                    MainButton(null, stringResource(if (busy) R.string.report_sending else R.string.report_send), !busy && type != null, ::send)
                } }
            } }
        }
    }
}

/** What the form says of it. [was]: where the data has the point. */
@Composable
private fun Place.told(placed: Boolean, was: Place?): String = when {
    !placed -> stringResource(R.string.report_place_none)
    accuracy != null -> stringResource(R.string.report_here) + " · " + stringResource(R.string.report_here_off_by, accuracy)
    was != null -> stringResource(R.string.report_place_away, away(metres(was.lat, was.lng, lat, lng)))
    else -> stringResource(R.string.report_place_set)
}

private fun Answer.text() = when ((this as? Answer.Refused)?.why) {
    null -> R.string.report_lost
    "often" -> R.string.report_often
    "full" -> R.string.report_full
    "report" -> R.string.report_too_late
    "robot" -> R.string.report_robot
    "check" -> R.string.report_check
    "contact" -> R.string.report_wrong_contact
    "photos" -> R.string.report_photos_full
    "photo", "size" -> R.string.report_photo_bad
    else -> R.string.report_refused
}

@Composable
private fun Problem(@StringRes text: Int?) {
    if (text != null) key(text) { Arrives { Text(stringResource(text), Modifier.semantics { liveRegion = LiveRegionMode.Polite }, color = MaterialTheme.colorScheme.error) } }
}

@Composable
private fun Question(@StringRes title: Int, @StringRes how: Int? = null, answers: @Composable () -> Unit) = Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Column {
        Text(stringResource(title), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        if (how != null) Note(stringResource(how))
    }
    answers()
}

private val TILE = RoundedCornerShape(12.dp)

/** One answer. [many] of them can be true. A [plain] one is too short to need more than its colour. */
@Composable
private fun Choice(on: Boolean, name: String, modifier: Modifier = Modifier, many: Boolean = false, plain: Boolean = false, press: () -> Unit) {
    val colours = MaterialTheme.colorScheme
    val ground by animateColorAsState(if (on) colours.primaryContainer else colours.surface, tween(200), label = "ground")
    val ink by animateColorAsState(if (on) colours.onPrimaryContainer else colours.onSurface, tween(200), label = "ink")
    val edge by animateColorAsState(if (on) colours.primary else colours.outlineVariant, tween(200), label = "edge")
    val chosen = if (many) Modifier.toggleable(on, role = Role.Checkbox) { press() } else Modifier.selectable(on, role = Role.RadioButton, onClick = press)
    Surface(modifier.clip(TILE).then(chosen), TILE, ground, ink, border = BorderStroke(if (on) 2.dp else 1.dp, edge)) {
        Row(Modifier.heightIn(min = 48.dp).padding(horizontal = if (plain) 4.dp else 12.dp, vertical = 6.dp), if (plain) Arrangement.Center else Arrangement.spacedBy(4.dp), Alignment.CenterVertically) {
            Text(name, if (plain) Modifier else Modifier.weight(1f), textAlign = if (plain) TextAlign.Center else TextAlign.Start, style = if (plain) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.labelLarge)
            // Its room is kept, so that the name stays where it is.
            if (!plain) Box(Modifier.size(20.dp)) { if (on) Icon(painterResource(R.drawable.ic_ok), null, tint = colours.primary) }
        }
    }
}

/** Always the same speeds at the same places. Pressing the chosen one takes it back. */
@Composable
private fun Speeds(now: Int?, choose: (Int?) -> Unit) = Grid(3, SPEEDS.toList()) { each, modifier ->
    Choice(now == each, "$each", modifier, plain = true) { choose(if (now == each) null else each) }
}

/** A tick. */
@Composable
private fun Tick() {
    val ground = Status.OK.color()
    val ink = MaterialTheme.colorScheme.surface
    Canvas(Modifier.size(88.dp)) {
        drawCircle(ground, size.minDimension / 2)
        val line = Path().apply {
            moveTo(size.width * .29f, size.height * .52f)
            lineTo(size.width * .44f, size.height * .67f)
            lineTo(size.width * .73f, size.height * .36f)
        }
        drawPath(line, ink, style = Stroke(8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

/** The photos that go along, in a frame like those of the text fields around it, and the way to add more. */
@Composable
private fun Photos(photos: List<ByteArray>, remove: (ByteArray) -> Unit, add: () -> Unit) = Surface(
    // The name of a text field stands a little above its frame. This has its own inside.
    Modifier.fillMaxWidth().padding(top = 8.dp), TILE, MaterialTheme.colorScheme.surface, border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
) {
    Column(Modifier.padding(12.dp), Arrangement.spacedBy(8.dp)) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
            Text(stringResource(R.string.report_photos), color = MaterialTheme.colorScheme.onSurfaceVariant)
            Note(stringResource(R.string.report_photo_count, photos.size, MOST_PHOTOS))
        }
        if (photos.isEmpty()) AddPhoto(Modifier.fillMaxWidth().height(72.dp), add)
        // Null is the place for the next one.
        else Grid(MOST_PHOTOS, (photos + null).take(MOST_PHOTOS)) { photo, modifier ->
            if (photo == null) AddPhoto(modifier.aspectRatio(1f), add) else key(photo) { Photo(photo, photos.indexOf(photo) + 1, modifier.aspectRatio(1f)) { remove(photo) } }
        }
    }
}

@Composable
private fun AddPhoto(modifier: Modifier, add: () -> Unit) = Surface(add, modifier.semantics { role = Role.Button }, shape = SMALL, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
    Column(Modifier.padding(4.dp), Arrangement.spacedBy(4.dp, Alignment.CenterVertically), Alignment.CenterHorizontally) {
        Icon(painterResource(R.drawable.ic_add), null, Modifier.size(20.dp))
        Text(stringResource(R.string.report_photo_add), textAlign = TextAlign.Center, style = MaterialTheme.typography.labelLarge)
    }
}

/** Within the frame around the photos. */
private val SMALL = RoundedCornerShape(8.dp)

/** One of the photos, small, and the way to leave it out. */
@Composable
private fun Photo(jpeg: ByteArray, number: Int, modifier: Modifier, remove: () -> Unit) {
    val picture = remember(jpeg) { BitmapFactory.decodeByteArray(jpeg, 0, jpeg.size, BitmapFactory.Options().apply { inSampleSize = 4 })?.asImageBitmap() }
    Box(modifier) {
        if (picture != null) Image(picture, null, Modifier.fillMaxSize().clip(SMALL), contentScale = ContentScale.Crop)
        // Easier to hit than it looks.
        Box(Modifier.align(Alignment.TopEnd).size(48.dp).clip(CircleShape).clickable(role = Role.Button, onClick = remove).padding(10.dp).background(MaterialTheme.colorScheme.surface.copy(alpha = .85f), CircleShape), Alignment.Center) {
            Icon(painterResource(R.drawable.ic_close), stringResource(R.string.report_photo_remove, number), Modifier.size(18.dp))
        }
    }
}
