// SPDX-FileCopyrightText: 2026 Reseam contributors <https://reseam.app>
// SPDX-License-Identifier: AGPL-3.0-or-later

@file:JvmName("Chat")

package app.bliola.extension.discord.chat

import android.text.format.DateFormat as AndroidDateFormat
import android.text.format.DateUtils
import app.bliola.extension.discord.phoenix.viewIdSet
import app.bliola.extension.discord.settings.Switch
import app.reseam.discord.phoenix.WireValue
import app.reseam.discord.phoenix.snowflakeTime
import app.reseam.discord.phoenix.ui.View
import app.reseam.discord.phoenix.ui.Views
import app.reseam.discord.phoenix.ui.accessibilityLabel
import app.reseam.discord.phoenix.ui.field
import app.reseam.discord.phoenix.ui.selectable
import app.reseam.discord.phoenix.ui.text
import app.reseam.discord.phoenix.ui.view
import app.reseam.discord.phoenix.ui.with
import app.reseam.discord.phoenix.wire
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.atomic.AtomicLong

private const val REVEAL_SPOILERS = "reveal_spoilers"

// A Delete row opens its confirmation at once, so one that opens later was asked for by something else.
private const val CONFIRMATION_DELAY_NS = 3_000_000_000L

internal val MESSAGE_LIST = view { kind("list"); contains(MESSAGE_ROW) }
private val DELETE = view { accessibilityId("message.actions.delete") }
private val MASKED_LINK_WARNING = view { matching(ALERT); contains(view { accessibilityId("masked-link-url") }) }
private val SEARCH_RESULT_HEADER = view { precedes(view { accessibilityId("message-row-chat-item") }) }
// Part tests its owner last, so it comes first here too, before sibling walks that would run for every text in the app.
private val SEARCH_RESULT_TIME = SearchResult.part(view { matching(TEXT); within(SearchResult.match); follows(view { child(TEXT) }); within(SEARCH_RESULT_HEADER) })
private val BIO = view { matching(TEXT); has(View::selectable, false); within(view { accessibilityId("profile-tab-pages") }) }
private val STATUS = view { matching(TEXT); on("textTruncated"); within(view { accessibilityId("profile-scroll") }) }

// A message row's swipe to reply or edit is its pan worklet.
fun disableMessageSwipes(switch: Switch) = switch.gated {
    Views.edit(MESSAGE_ROW) { set("panWorklet", WireValue.Null) }
}

// A jump Phoenix animates through the message list is asked again without the animation.
fun instantChatJumps(switch: Switch) = switch.gated {
    Views.editScroll(MESSAGE_LIST) { _, request ->
        request.takeIf { it.field("animated") == wire(true) }?.with("animated", wire(false))
    }
}

// Performs Discord's own Reveal spoilers, which a screen reader gets as an action of each row with spoilers.
fun revealSpoilers(switch: Switch) = switch.gated {
    val revealed = viewIdSet()
    Views.edit(view { offers(REVEAL_SPOILERS) }) {
        if (revealed.add(id)) Views.perform(this, REVEAL_SPOILERS)
    }
}

fun preciseTimestamps(switch: Switch) = switch.gated {
    Views.edit(MessageTimestamp) { message ->
        text = text?.let { withSeconds(it, Clocks.at(Date(snowflakeTime(message)))) }
    }
}

fun fullSearchDates(switch: Switch) = switch.gated {
    Views.edit(SEARCH_RESULT_TIME) { message ->
        val time = Date(snowflakeTime(message))
        text = SearchDates.shown(time)
        accessibilityLabel = SearchDates.spoken(time)
    }
}

// Discord's Leaving Discord warning, answered with its primary button.
fun skipMaskedLinkWarnings(switch: Switch) = switch.gated {
    acceptAlerts(MASKED_LINK_WARNING)
}

fun deleteWithoutConfirmation(switch: Switch) = deleteWithoutConfirmation(switch, System::nanoTime)

/** Accepts the confirmation that a press on Delete opens. [now] is a clock in nanoseconds. */
internal fun deleteWithoutConfirmation(switch: Switch, now: () -> Long) = switch.gated {
    val pressedAt = AtomicLong()
    Views.on(DELETE, "press") { _, _ ->
        pressedAt.set(now())
        true
    }
    // The confirmation's preview shows its message's timestamp a batch after the alert itself.
    acceptAlerts(CONFIRMATION, ready = MessageTimestamp.match) {
        val at = pressedAt.getAndSet(0L)
        at != 0L && now() - at < CONFIRMATION_DELAY_NS
    }
}

// Discord draws a profile's bio and custom status as text that can't be selected.
fun copyProfileText(switch: Switch) = switch.gated {
    Views.edit(BIO) { selectable = true }
    Views.edit(STATUS) { selectable = true }
}

/**
 * [shown] with the last of [clocks] it shows swapped for the same clock with seconds. Each clock pairs the time as
 * it shows without and with seconds. A clock that touches a digit, or a separator before a digit, is part of a date,
 * such as 1.05 in 1.05.2026 or 11.05.2026.
 */
internal fun withSeconds(shown: String, clocks: List<Pair<String, String>>): String {
    val spaced = shown.spaced()
    for ((short, precise) in clocks) {
        val target = short.spaced()
        var at = spaced.lastIndexOf(target)
        while (at >= 0) {
            val end = at + target.length
            val before = spaced.getOrNull(at - 1)
            val after = spaced.getOrNull(end)
            val joined = before?.isDigit() == true || after?.isDigit() == true ||
                (after == '.' || after == ':') && spaced.getOrNull(end + 1)?.isDigit() == true
            if (!joined) return shown.replaceRange(at, end, precise)
            at = if (at == 0) -1 else spaced.lastIndexOf(target, at - 1)
        }
    }
    return shown
}

// Android and Discord may put a narrow or no-break space before AM and PM.
private fun String.spaced() = replace('\u202F', ' ').replace('\u00A0', ' ')

// The phone language's 12- and 24-hour clocks, each beside the same clock with seconds. Views edit one at a time.
private object Clocks {
    private val formats = Formats { locale -> listOf("hm" to "hms", "Hm" to "Hms").map { (short, precise) -> pattern(locale, short) to pattern(locale, precise) } }

    fun at(time: Date) = formats.current().map { (short, precise) -> short.format(time) to precise.format(time) }
}

// A search result's time as Discord dates its chat, 12/06/2026 1:05 PM in English, or only the clock for today.
private object SearchDates {
    private class Dates(val day: DateFormat, val clock: DateFormat, val spoken: DateFormat)

    private val formats = Formats { locale ->
        Dates(
            pattern(locale, "MMddyyyy"),
            DateFormat.getTimeInstance(DateFormat.SHORT, locale),
            DateFormat.getDateTimeInstance(DateFormat.LONG, DateFormat.SHORT, locale)
        )
    }

    fun shown(time: Date) = formats.current().run { if (DateUtils.isToday(time.time)) clock.format(time) else "${day.format(time)} ${clock.format(time)}" }

    fun spoken(time: Date): String = formats.current().spoken.format(time)
}

private fun pattern(locale: Locale, skeleton: String) = SimpleDateFormat(AndroidDateFormat.getBestDateTimePattern(locale, skeleton), locale)

/** Formatters built for the phone's language and time zone, built again when either changes. */
private class Formats<T>(private val build: (Locale) -> T) {
    private var key: Pair<Locale, TimeZone>? = null
    private var built: T? = null

    @Synchronized
    fun current(): T {
        val now = Locale.getDefault() to TimeZone.getDefault()
        if (now != key) {
            key = now
            built = build(now.first)
        }
        @Suppress("UNCHECKED_CAST")
        return built as T
    }
}
