// From Piracola/Pixiv-Patched v1.9.4 (https://github.com/Piracola/Pixiv-Patched), GPL-3.0.
// Modified for SledgeSune patches since 2026-12-25.
package app.sledgesune.extension.pixiv.aiflag

import android.content.Context
import android.util.LruCache

/** Tells whether one of Pixiv's works, or a work from pixiv.net, is AI-generated. */
object AiDetectionHelper {

    @Volatile
    private var appContext: Context? = null

    /** Parsed works by class and id: a list binds the same work again on every scroll. */
    private val works = LruCache<Pair<Class<*>, Any>, WorkInfo>(512)

    fun getContext(): Context? {
        appContext?.let { return it }
        return try {
            (Class.forName("android.app.ActivityThread").getMethod("currentApplication").invoke(null) as? Context)
                ?.also { appContext = it }
        } catch (_: Throwable) {
            null
        }
    }

    fun infoOf(work: Any?): WorkInfo? {
        if (work == null) return null
        return try {
            val id = work.javaClass.getMethod("getId").apply { isAccessible = true }.invoke(work) ?: return null
            val key = Pair<Class<*>, Any>(work.javaClass, id)
            works.get(key) ?: WorkInfo.parse(work.toString())?.also { works.put(key, it) }
        } catch (_: Throwable) {
            null
        }
    }

    /** For works that come from pixiv.net instead of the app (the Discovery page). */
    @JvmStatic
    fun isFlagged(context: Context, work: WorkInfo): Boolean = try {
        AiFilterConfig.check(context, work) != null
    } catch (_: Throwable) {
        false
    }
}
