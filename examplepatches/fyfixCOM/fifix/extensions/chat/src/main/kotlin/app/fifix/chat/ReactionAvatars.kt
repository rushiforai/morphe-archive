package app.fifix.chat

import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.LruCache
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextSwitcher
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.facebook.react.bridge.Promise
import org.json.JSONArray
import java.util.ArrayList
import java.util.WeakHashMap

/**
 * Avatars on reactions, after WhoReacted by palmdevs (Valenced community plugins, GPL-3.0).
 *
 * [bind] runs after Discord fills a message's reaction pills, and remembers which reaction each pill shows. JS keeps one
 * "next" request open: it is answered with the reactions on screen whose people aren't known yet, so nothing is asked
 * while nothing new is on screen and nothing off screen is ever fetched. JS answers with "put", and the pills are redrawn.
 *
 * Everything but [dispatch] runs on the main thread. Only Java/Android APIs, plus the few Discord types in the stubs.
 */
object ReactionAvatars {
    private const val PREFIX = "fifix-reactions-v1:"
    private const val STORED = 2000
    /** Messages with more different reactions than this are left alone: one request per reaction adds up. */
    private const val MOST_REACTIONS = 10
    private const val MOST_ASKED = 60
    private const val ASK_DELAY = 150L
    /** How soon the same reaction may be asked for again. */
    private const val AGAIN = 5000L

    private class Shown(@JvmField val key: String, @JvmField val message: String, @JvmField val emojiId: String,
        @JvmField val emojiName: String, @JvmField val burst: Int, @JvmField val count: Int)
    private class People(@JvmField val count: Int, @JvmField val urls: Array<String?>, @JvmField val at: Long)

    private val main = Handler(Looper.getMainLooper())
    private val stored = LruCache<String, People>(STORED)
    private val shown = WeakHashMap<LinearLayout, Shown>()
    private var on = false
    private var waiting: Promise? = null
    private var queued = false
    private var early = false

    private val answer = object : Runnable {
        override fun run() { queued = false; answerNow() }
    }
    private val later = object : Runnable {
        override fun run() { answerNow() }
    }
    // A pill can be filled before it's scrolled into view, so its message is looked at again once it is.
    private val attached = object : View.OnAttachStateChangeListener {
        override fun onViewAttachedToWindow(view: View) = ask()
        override fun onViewDetachedFromWindow(view: View) {}
    }

    @JvmStatic
    fun bind(view: View, reactions: List<*>, message: String?) {
        try {
            val box = view as ViewGroup
            box.removeOnAttachStateChangeListener(attached)
            box.addOnAttachStateChangeListener(attached)
            val id = if (reactions.size > MOST_REACTIONS) null else message
            var index = 0
            var i = 0
            // Like Discord's own pills: a reaction with both kinds is two of them, the Super Reaction first.
            while (i < reactions.size) {
                val reaction = reactions.get(i++) as vi.a
                val burst = reaction.j()
                val count = reaction.getCount()
                if (burst > 0) fill(box, index++, id, reaction, 1, burst)
                if (count > 0 || burst <= 0) fill(box, index++, id, reaction, 0, count)
            }
            // Pills Discord keeps hidden for the next message, and the add button.
            while (index < box.childCount) fill(box, index++, null, null, 0, 0)
            ask()
        } catch (_: Throwable) {
            // Discord's own reactions stay as they are.
        }
    }

    private fun fill(box: ViewGroup, index: Int, message: String?, reaction: vi.a?, burst: Int, count: Int) {
        val pill = box.getChildAt(index) as? LinearLayout ?: return
        val emoji = reaction?.h()
        val id = emoji?.d ?: ""
        val name = emoji?.a ?: ""
        if (message == null || count <= 0 || id.length == 0 && name.length == 0) shown.remove(pill)
        else shown.put(pill, Shown(message + ":" + (if (id.length > 0) id else name) + ":" + burst, message, id, name, burst, count))
        draw(pill)
    }

    @JvmStatic
    fun dispatch(request: String, data: String?, promise: Promise): Boolean {
        // substring and != compile to java.lang.String; startsWith would pull in kotlin.text.
        if (request.length < PREFIX.length || request.substring(0, PREFIX.length) != PREFIX) return false
        val action = request.substring(PREFIX.length)
        main.post(object : Runnable {
            override fun run() {
                try {
                    if (action == "next") next(promise)
                    else if (action == "put") { put(JSONArray(data)); promise.resolve("") }
                    else if (action == "off") { off(); promise.resolve("") }
                    else promise.reject("FIFIX_REACTIONS", "Unknown request")
                } catch (error: Throwable) {
                    promise.reject("FIFIX_REACTIONS", "Reaction avatars failed")
                }
            }
        })
        return true
    }

    private fun next(promise: Promise) {
        release()
        waiting = promise
        if (!on) { on = true; redraw(null) }
        answerNow()
    }

    private fun off() {
        on = false
        release()
        redraw(null)
    }

    /** One request at a time: an older one, from before Discord reloaded, is let go. */
    private fun release() {
        val old = waiting ?: return
        waiting = null
        try { old.resolve("[]") } catch (_: Throwable) { }
    }

    private fun ask() {
        if (waiting == null || queued) return
        queued = true
        main.postDelayed(answer, ASK_DELAY)
    }

    private fun answerNow() {
        val promise = waiting ?: return
        val wanted = JSONArray()
        early = false
        main.removeCallbacks(later)
        val entries = shown.entries.iterator()
        while (entries.hasNext() && wanted.length() < MOST_ASKED) {
            val entry = entries.next()
            val pill = entry.key
            val item = entry.value
            if (!pill.isAttachedToWindow || !pill.isShown || pill.windowVisibility != View.VISIBLE || !missing(item)) continue
            wanted.put(JSONArray().put(item.key).put(item.message).put(item.emojiId).put(item.emojiName).put(item.burst).put(item.count))
        }
        if (wanted.length() == 0) {
            if (early) main.postDelayed(later, AGAIN)
            return
        }
        waiting = null
        promise.resolve(wanted.toString())
    }

    /**
     * Not asked yet, someone took theirs back, or there's still room for whoever just reacted. Never twice within [AGAIN]:
     * the same message on screen in two places, with a count that's behind in one of them, would ask without end.
     */
    private fun missing(item: Shown): Boolean {
        val people = stored.get(item.key) ?: return true
        if (people.count == item.count || item.count > people.count && people.urls.size >= FaceStrip.MOST) return false
        if (SystemClock.uptimeMillis() - people.at >= AGAIN) return true
        early = true
        return false
    }

    private fun put(data: JSONArray) {
        val key = data.getString(0)
        val list = data.getJSONArray(2)
        val size = if (list.length() > FaceStrip.MOST) FaceStrip.MOST else list.length()
        val urls = arrayOfNulls<String>(size)
        var i = 0
        while (i < size) { urls[i] = list.getString(i); i++ }
        stored.put(key, People(data.getInt(1), urls, SystemClock.uptimeMillis()))
        redraw(key)
    }

    private fun redraw(key: String?) {
        val lists = ArrayList<View>()
        val entries = shown.entries.iterator()
        while (entries.hasNext()) {
            val entry = entries.next()
            if (key != null && entry.value.key != key) continue
            val pill = entry.key
            if (!draw(pill) || !pill.isAttachedToWindow) continue
            val list = chatList(pill)
            if (list != null && !lists.contains(list)) lists.add(list)
        }
        var i = 0
        while (i < lists.size) relayout(lists.get(i++))
    }

    /** Whether the pill changed. */
    private fun draw(pill: LinearLayout): Boolean {
        val item = shown.get(pill)
        val people = if (on && item != null) stored.get(item.key) else null
        var strip: FaceStrip? = null
        var texts: TextSwitcher? = null
        var i = 0
        while (i < pill.childCount) {
            val child = pill.getChildAt(i++)
            if (child is FaceStrip) strip = child else if (child is TextSwitcher) texts = child
        }
        if (item == null || people == null || people.urls.size == 0) {
            if (strip == null || strip.visibility == View.GONE) return false
            strip.visibility = View.GONE
            return true
        }
        if (strip == null) {
            strip = FaceStrip(pill.context)
            pill.addView(strip, strip.place())
        }
        strip.visibility = View.VISIBLE
        val number = texts?.currentView as? TextView
        strip.show(people.urls, item.count, number)
        return true
    }

    /** The chat itself: a message's extras are a list inside it, so the outermost one. */
    private fun chatList(pill: View): View? {
        var found: View? = null
        var parent = pill.parent
        while (parent is View) {
            if (parent is RecyclerView) found = parent
            parent = parent.parent
        }
        return found
    }

    // React Native swallows layout requests from native views. Discord measures and lays its chat out again itself after
    // its own changes, the same way.
    private fun relayout(list: View) {
        if (list.width <= 0 || list.height <= 0) return
        list.measure(View.MeasureSpec.makeMeasureSpec(list.width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(list.height, View.MeasureSpec.EXACTLY))
        list.layout(list.left, list.top, list.right, list.bottom)
    }
}
