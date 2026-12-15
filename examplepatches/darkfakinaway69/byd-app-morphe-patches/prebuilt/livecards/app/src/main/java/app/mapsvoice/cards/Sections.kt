package app.mapsvoice.cards

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/**
 * A column of sections of which none is ever seen cut off: scrolling stops where a section starts, and one that
 * doesn't fit whole below the others is hidden until it is scrolled to. [flexible], if any, is a section that can take
 * up to [FLEX] more than its least height: it fills what the sections that fit leave free.
 */
@Composable
internal fun Sections(ids: List<String>, flexible: String?, modifier: Modifier, section: @Composable (String) -> Unit) =
    BoxWithConstraints(modifier) {
        val scroll = rememberScrollState()
        val places = remember { Places() }
        val view = constraints.maxHeight
        val snap = remember(scroll, places) { Stops(scroll, places) }
        Layout(
            content = {
                for (id in ids) key(id) {
                    val cut by remember(id, view) { derivedStateOf { places.cut(id, scroll.value, view) } }
                    val seen by animateFloatAsState(if (cut && !scroll.isScrollInProgress) 0f else 1f, label = "seen")
                    Box(Modifier.graphicsLayer { alpha = seen }, propagateMinConstraints = true) { section(id) }
                }
            },
            modifier = Modifier.fillMaxWidth().verticalScroll(scroll, flingBehavior = rememberSnapFlingBehavior(snap)),
        ) { measurables, constraints ->
            val width = constraints.maxWidth
            val gap = GAP.roundToPx()
            val flex = ids.indexOf(flexible)
            val least = if (flex < 0) 0 else measurables[flex].minIntrinsicHeight(width)
            val placed = measurables.mapIndexed { i, m ->
                if (i == flex) null else m.measure(Constraints(minWidth = width, maxWidth = width))
            }
            // What the sections that fit from the top on leave free.
            var free = view
            var flexFits = false
            for (i in ids.indices) {
                val height = placed[i]?.height ?: least
                if (height == 0) continue
                val needed = height + if (free == view) 0 else gap
                if (needed > free) break
                free -= needed
                if (i == flex) flexFits = true
            }
            var flexHeight = least + if (flexFits) free.coerceAtMost(FLEX.roundToPx()) else 0
            // A little less, if the end of the list then fits from this section on: it would be left half empty.
            val after = placed.drop(flex + 1).sumOf { p -> p?.height?.takeIf { it > 0 }?.plus(gap) ?: 0 }
            if (view - after in maxOf(least, flexHeight - GIVE.roundToPx())..<flexHeight) flexHeight = view - after
            val all = placed.mapIndexed { i, p -> p ?: measurables[i].measure(Constraints.fixed(width, flexHeight)) }

            val found = LinkedHashMap<String, IntRange>()   // a section with nothing to show has no height and no place
            var y = 0
            for ((i, p) in all.withIndex()) if (p.height > 0) {
                found[ids[i]] = y until y + p.height
                y += p.height + gap
            }
            places.set(found, view)
            layout(width, maxOf(view, places.last + view)) {
                for ((i, p) in all.withIndex()) found[ids[i]]?.let { p.place(0, it.first) }
            }
        }
        LaunchedEffect(places.stops) {   // the sections changed: not left between two stops
            if (!scroll.isScrollInProgress) scroll.animateScrollTo(places.nearest(scroll.value.toFloat()))
        }
        if (places.last > 0) ScrollMark(scroll, view, Modifier.align(Alignment.CenterEnd))
    }

/** Where each section is, and where scrolling may stop. */
private class Places {
    private var sections by mutableStateOf<Map<String, IntRange>>(emptyMap())
    var stops by mutableStateOf(listOf(0))
        private set
    val last get() = stops.last()

    fun set(found: Map<String, IntRange>, view: Int) {
        if (found != sections) sections = found
        val end = (found.values.lastOrNull()?.last ?: -1) + 1
        val all = sortedSetOf(0)
        for (range in found.values) {
            all += range.first
            if (range.count() > view) all += range.last + 1 - view   // taller than the card: its end too
            if (end - range.first <= view) break   // the rest fits from here on
        }
        val list = all.toList()
        if (list != stops) stops = list
    }

    fun nearest(at: Float) = stops.minBy { abs(it - at) }

    /** Not wholly in view, though it could be. */
    fun cut(id: String, scroll: Int, view: Int): Boolean {
        val range = sections[id] ?: return false
        return range.count() <= view && (range.first < scroll || range.last + 1 > scroll + view)
    }
}

/** Scrolling ends at a stop: the nearest to where the finger's speed would carry it, at least one further. */
private class Stops(private val scroll: ScrollState, private val places: Places) : SnapLayoutInfoProvider {
    override fun calculateApproachOffset(velocity: Float, decayOffset: Float) = 0f

    override fun calculateSnapOffset(velocity: Float): Float {
        val at = scroll.value.toFloat()
        val carried = places.nearest(at + velocity * 0.15f)
        val target = when {
            abs(velocity) < 400f -> places.nearest(at)
            velocity > 0 -> maxOf(carried, places.stops.firstOrNull { it > at } ?: places.last)
            else -> minOf(carried, places.stops.lastOrNull { it < at } ?: 0)
        }
        return target - at
    }
}

/** How far it is scrolled, beside the sections: there is more to see. */
@Composable
private fun ScrollMark(scroll: ScrollState, view: Int, modifier: Modifier) {
    val color = MaterialTheme.colorScheme.outlineVariant
    Box(
        modifier.offset(x = 9.dp).width(4.dp).fillMaxHeight().drawBehind {
            val height = size.height * view / (view + scroll.maxValue)
            val top = if (scroll.maxValue == 0) 0f else (size.height - height) * scroll.value / scroll.maxValue
            drawRoundRect(color, Offset(0f, top), Size(size.width, height), CornerRadius(size.width / 2))
        },
    )
}

private val GAP = 8.dp
private val FLEX: Dp = 100.dp
private val GIVE = 24.dp
