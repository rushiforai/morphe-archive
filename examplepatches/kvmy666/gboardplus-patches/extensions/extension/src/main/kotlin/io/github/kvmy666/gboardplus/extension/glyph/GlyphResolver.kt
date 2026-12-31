package io.github.kvmy666.gboardplus.extension.glyph

import android.content.Context
import android.graphics.PorterDuff
import android.graphics.drawable.Drawable
import io.github.kvmy666.gboardplus.extension.GbpLog

/**
 * Resolves a Gboard+ Lucide drawable from Gboard's own resource table.
 *
 * The static build injects the artwork as `res/drawable/gbp_*` ([P2IconsPatch]), so lookup is by
 * name through [Context.getIdentifier] rather than a compile-time id. The resolved ids are cached
 * because the toolbar asks for the same handful on every rebuild.
 *
 * Lookup is best-effort: a missing or broken resource leaves the caller's emoji fallback in place
 * and logs the failure once per process, never the editor or clipboard text. The two
 * internal seams let the Robolectric test exercise icon mode without an injected resource table.
 */
object GlyphResolver {

    /** The prefix every injected resource carries, so it cannot collide with a Gboard name. */
    const val PREFIX = "gbp_"

    internal var lookupForTest: ((Context, String) -> Int)? = null
    internal var loadForTest: ((Context, Int) -> Drawable?)? = null

    private val ids = HashMap<String, Int>()

    /**
     * Returns the drawable for [name], tinted with [tint] using `SRC_IN`, or null when it does not
     * resolve. [name] is unprefixed (for example `ic_clipboard`); the `gbp_` prefix is added here.
     */
    @JvmStatic
    fun resolve(context: Context, name: String, tint: Int): Drawable? {
        return try {
            val id = idFor(context, name)
            if (id == 0) return null

            val drawable = load(context, id)?.mutate() ?: return null
            drawable.setTint(tint)
            drawable.setTintMode(PorterDuff.Mode.SRC_IN)
            drawable
        } catch (t: Throwable) {
            logFailure(name, t)
            null
        }
    }

    private fun idFor(context: Context, name: String): Int {
        lookupForTest?.let { return it(context, name) }

        synchronized(ids) {
            ids[name]?.let { return it }
        }

        val id = try {
            context.resources.getIdentifier(PREFIX + name, "drawable", context.packageName)
        } catch (t: Throwable) {
            logFailure(name, t)
            0
        }
        if (id != 0) {
            synchronized(ids) { ids[name] = id }
        }
        return id
    }

    private fun load(context: Context, id: Int): Drawable? {
        loadForTest?.let { return it(context, id) }
        return context.getDrawable(id)
    }

    /** One log line per resource name and failure class; never the caller's content. */
    private fun logFailure(name: String, t: Throwable) {
        GbpLog.once(
            "glyph:$name:${t.javaClass.name}",
            "glyph $name failed: ${t.javaClass.simpleName}: ${t.message}",
        )
    }
}
