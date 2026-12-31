package io.github.kvmy666.gboardplus.extension.vault

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.clipimg.ClipImageFeature
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Clipboard capture for the static extension.
 *
 * One `OnPrimaryClipChangedListener` is attached per process, and every insert runs on a
 * private single-thread executor so a clipboard read or a SQLite write never lands on
 * Gboard's main thread. A clip whose description carries an image MIME and has a URI
 * contributes its explicit text caption (if any) through the text path and, when
 * `clip_images_enabled` is on and the self-clip guard is not armed, hands the URI to
 * [ClipImageFeature] on the image worker. `coerceToText`'s URI is never stored as text.
 *
 * Nothing here logs clipboard or editor text. Failures are logged once by type only.
 */
object ClipboardCapture {
    private val executor: ExecutorService = Executors.newSingleThreadExecutor()

    /** Guards the one-listener-per-process contract across repeated attach attempts. */
    private val registered = AtomicBoolean(false)

    /** Kept so the listener is not collected; also retargeted if a new vault is supplied. */
    @Volatile
    private var listener: ClipboardManager.OnPrimaryClipChangedListener? = null

    @Volatile
    private var targetDb: ClipboardDatabase? = null

    @JvmStatic
    fun ensureRegistered(context: Context, db: ClipboardDatabase) {
        targetDb = db
        if (!registered.compareAndSet(false, true)) return
        try {
            val appContext = context.applicationContext ?: context
            val manager = appContext.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                ?: run {
                    registered.set(false)
                    return
                }
            val callback = ClipboardManager.OnPrimaryClipChangedListener {
                onPrimaryClipChanged(manager, appContext)
            }
            listener = callback
            manager.addPrimaryClipChangedListener(callback)
            GbpLog.once("capture:registered", "clipboard listener registered")
        } catch (t: Throwable) {
            // Allow a later call to retry; never throw into Gboard.
            registered.set(false)
            GbpLog.once("capture:register", "clipboard register failed ${t.javaClass.simpleName}")
        }
    }

    private fun onPrimaryClipChanged(manager: ClipboardManager, context: Context) {
        try {
            val clip: ClipData? = manager.primaryClip
            val description: ClipDescription? = clip?.description
            val item: ClipData.Item? =
                if (clip != null && clip.itemCount > 0) clip.getItemAt(0) else null

            val hasImageMime = hasImageMime(description)
            val imageUri = item?.uri?.takeIf { hasImageMime }

            if (imageUri != null) {
                // A mixed clip (text + image) saves BOTH. Using item.text rather than
                // coerceToText matters here: coerceToText on an image item yields the URI
                // string, which would put a "content://..." row in the text vault.
                val itemText = item.text?.toString()
                if (!itemText.isNullOrEmpty()) submitInsert(itemText)

                val appContext = context.applicationContext ?: context
                if (GbpPrefs.bool(appContext, "clip_images_enabled") &&
                    !ClipImageFeature.selfClipGuardActive()
                ) {
                    // The URI grant dies when the source app releases the clip, so this is
                    // queued immediately — never on the host's main thread.
                    ClipImageFeature.submitImage(
                        Runnable { ClipImageFeature.ingestClipboard(appContext, imageUri) }
                    )
                }
                return
            }

            val text = ClipboardTextPolicy.textToStore(
                hasImageMime,
                item?.text?.toString(),
                coerceToText(item, context)
            )
            if (text.isNullOrEmpty()) return
            submitInsert(text)
        } catch (t: Throwable) {
            GbpLog.once("capture:event", "clip event failed ${t.javaClass.simpleName}")
        }
    }

    private fun submitInsert(text: String) {
        executor.submit {
            try {
                targetDb?.insert(text)
            } catch (t: Throwable) {
                GbpLog.once("capture:insert", "clip insert failed ${t.javaClass.simpleName}")
            }
        }
    }

    private fun hasImageMime(description: ClipDescription?): Boolean = try {
        description != null &&
            (0 until description.mimeTypeCount).any { i ->
                description.getMimeType(i)?.startsWith("image/") == true
            }
    } catch (t: Throwable) {
        GbpLog.once("capture:mime", "clip mime read failed ${t.javaClass.simpleName}")
        false
    }

    private fun coerceToText(item: ClipData.Item?, context: Context): String? = try {
        item?.coerceToText(context)?.toString()
    } catch (t: Throwable) {
        GbpLog.once("capture:coerce", "clip coerce failed ${t.javaClass.simpleName}")
        null
    }
}
