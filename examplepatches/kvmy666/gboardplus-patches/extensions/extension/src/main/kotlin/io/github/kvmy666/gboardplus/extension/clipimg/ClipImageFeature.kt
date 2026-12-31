package io.github.kvmy666.gboardplus.extension.clipimg

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.content.pm.PackageManager
import android.inputmethodservice.InputMethodService
import android.net.Uri
import android.os.SystemClock
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputContentInfo
import io.github.kvmy666.gboardplus.extension.GbpLog
import io.github.kvmy666.gboardplus.extension.GbpPrefs
import io.github.kvmy666.gboardplus.extension.GbpRuntime
import io.github.kvmy666.gboardplus.extension.screenshot.ClipboardScreenshotWatcher
import io.github.kvmy666.gboardplus.extension.vault.ClipboardDatabase
import java.io.File
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Integration facade for the image vault, screenshot capture and host-provider paste-back.
 *
 * This is the only entry point other components call. It owns exactly one process-wide store and
 * one single-thread executor for image work, so an ingest never runs on Gboard's main thread
 * and never races a second worker. Every public method is guarded: a failure logs one
 * content-free line through [GbpLog] and leaves the host keyboard working.
 *
 * Behaviour is the module's (`GboardPlusHook.kt` :2946-2988, :3054-3149, :3158-3276,
 * :3298-3426) with the two changes the measured design requires: the manual
 * `content://<authority>/<name>/<relative>` URI instead of `androidx` FileProvider, and the
 * `commitContent` grant unwrap delegated to the vault wrapper.
 */
object ClipImageFeature {

    /** Self-clip guard window; identical to the module's 2.5 s. */
    private const val SELF_CLIP_GUARD_MS = 2_500L

    /** One worker for every image copy/encode/repair; never Gboard's main thread. */
    private val imageExecutor: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "gbp-clipimg").apply { isDaemon = true }
    }

    @Volatile private var store: ClipboardImageStore? = null

    @Volatile private var selfClipUntilMs = 0L

    @Volatile private var imgBudgetHint: String? = null

    @Volatile private var watcher: ClipboardScreenshotWatcher? = null

    @Volatile private var lastShotState: String? = null

    /** Cached so a provider XML is parsed once per process, not once per paste. */
    @Volatile private var hostProviderRoot: HostRoot? = null

    private val repairStarted = AtomicBoolean(false)

    private data class HostRoot(
        val authority: String,
        val name: String,
        /** The directory the parsed root actually serves. */
        val root: File,
        /** A writable subdirectory under [root] where copies are placed. */
        val dir: File
    )

    private data class ServedRoot(val name: String, val root: File, val dir: File)

    // ─────────────────────────────────────────────────────
    // Lifecycle
    // ─────────────────────────────────────────────────────

    /**
     * Open the vault and the store once, then run the one-time repair off the main thread.
     * Returns false only when the database could not be opened; the store opening is
     * best-effort and degrades to "no image feature" on its own.
     */
    @JvmStatic
    fun ensure(context: Context): Boolean {
        return try {
            val app = context.applicationContext ?: context
            storeFor(app)
            GbpRuntime.ensureVault(app) ?: return false
            repair(app)
            true
        } catch (t: Throwable) {
            GbpLog.once("clipimg:ensure", "image feature ensure failed ${t.javaClass.simpleName}")
            false
        }
    }

    /** Submit image work to the one worker. Public so the capture listener stays off-main. */
    @JvmStatic
    fun submitImage(task: Runnable) {
        try {
            imageExecutor.submit(task)
        } catch (t: Throwable) {
            GbpLog.once("clipimg:executor", "image task rejected ${t.javaClass.simpleName}")
        }
    }

    /** True while our own clipboard write must not be re-captured as a new image. */
    @JvmStatic
    fun selfClipGuardActive(): Boolean = try {
        SystemClock.elapsedRealtime() < selfClipUntilMs
    } catch (t: Throwable) {
        GbpLog.once("clipimg:guard", "self-clip guard read failed ${t.javaClass.simpleName}")
        false
    }

    // ─────────────────────────────────────────────────────
    // Ingest
    // ─────────────────────────────────────────────────────

    /**
     * Capture a clipboard image. Gated by `clip_images_enabled`; returns the new row id or
     * -1. The caller must already be off the main thread (see [submitImage]).
     */
    @JvmStatic
    fun ingestClipboard(context: Context, uri: Uri): Long {
        return try {
            val app = context.applicationContext ?: context
            if (!GbpPrefs.bool(app, "clip_images_enabled")) return -1L
            if (!ensure(app)) return -1L
            ingest(app, uri, ClipboardDatabase.SRC_CLIPBOARD, System.currentTimeMillis(), true)
        } catch (t: Throwable) {
            GbpLog.once("clipimg:clip:error", "clipboard image ingest failed ${t.javaClass.simpleName}")
            -1L
        }
    }

    /**
     * Capture a screenshot. Not gated by `clip_images_enabled` (the watcher owns
     * `shot_capture_enabled`); dedup by capture time is disabled because two screenshots of
     * a motionless screen are genuinely two events.
     */
    @JvmStatic
    fun ingestScreenshot(context: Context, uri: Uri, capturedAtMs: Long): Long {
        return try {
            val app = context.applicationContext ?: context
            if (!ensure(app)) return -1L
            ingest(app, uri, ClipboardDatabase.SRC_SCREENSHOT, capturedAtMs, false)
        } catch (t: Throwable) {
            GbpLog.once("clipimg:shot:error", "screenshot ingest failed ${t.javaClass.simpleName}")
            -1L
        }
    }

    private fun ingest(
        context: Context,
        uri: Uri,
        source: Int,
        timestampMs: Long,
        skipIfSameAsLast: Boolean
    ): Long {
        val store = storeFor(context)
        val db = GbpRuntime.ensureVault(context) ?: return -1L
        val isShot = source == ClipboardDatabase.SRC_SCREENSHOT
        val saved = store.saveFromUri(context, uri) ?: run {
            GbpLog.once("clipimg:ingest:unreadable", "image capture skipped (unreadable/oversize/undecodable)")
            if (isShot) shotLog("skipped: unreadable, oversize or undecodable")
            return -1L
        }
        val maxEntries = GbpPrefs.int(context, "clip_img_max_entries")
        val maxBytes = GbpPrefs.int(context, "clip_img_max_mb").toLong() * 1024L * 1024L
        return ingestSaved(
            context, db, store, saved, source, timestampMs, skipIfSameAsLast, maxEntries, maxBytes
        )
    }

    /**
     * The budget/eviction/refcount half of ingest, separated so the Robolectric test can feed
     * a synthetic [ClipboardImageStore.Saved] into a real database and temp store without a
     * bitmap decoder.
     */
    internal fun ingestSaved(
        context: Context,
        db: ClipboardDatabase,
        store: ClipboardImageStore,
        saved: ClipboardImageStore.Saved,
        source: Int,
        timestampMs: Long,
        skipIfSameAsLast: Boolean,
        maxEntries: Int,
        maxBytes: Long
    ): Long {
        val isShot = source == ClipboardDatabase.SRC_SCREENSHOT
        return try {
            val existing = db.imageEntriesOldestFirst().map {
                ClipboardImagePolicy.Candidate(it.id, it.imageHash, it.imgBytes, it.isPinned, it.timestamp)
            }
            val plan = ClipboardImagePolicy.planEviction(
                existing, saved.hash, saved.bytes, maxEntries, maxBytes
            )

            if (plan.blocked) {
                // Only pinned entries remain and the budget is still exceeded. Refuse the
                // save rather than evict a pin, and drop the bytes we just wrote if nothing
                // else references them.
                imgBudgetHint = "Vault full — unpin an image to save new ones"
                if (db.hashRefCount(saved.hash) == 0) store.deleteHash(saved.hash)
                GbpLog.once("clipimg:ingest:blocked", "image refused: budget met only by pinned entries")
                if (isShot) shotLog("skipped: budget met only by pinned entries")
                return -1L
            }

            for (id in plan.evict) {
                val released = db.delete(id)
                // Never unlink the bytes the incoming row is about to reference: a duplicate
                // image at the entry cap evicts its own old row, but the files must survive
                // for the row inserted below.
                if (released != null && released != saved.hash) store.deleteHash(released)
            }

            val rowId = db.insertImage(
                saved.hash, saved.thumbPath, saved.fullPath,
                saved.width, saved.height, saved.bytes, saved.animated,
                source, timestampMs, skipIfSameAsLast
            )
            if (rowId <= 0L && db.hashRefCount(saved.hash) == 0) {
                // Rejected as a duplicate of the most recent entry and nothing else points
                // at these bytes — don't leave them behind.
                store.deleteHash(saved.hash)
            }
            imgBudgetHint = null
            GbpLog.log(
                "clipimg: image saved ${saved.width}x${saved.height} ${saved.bytes}B " +
                    "evicted=${plan.evict.size} hash=${saved.hash.take(8)}"
            )
            if (isShot) {
                shotLog(
                    "saved as entry id=$rowId ${saved.width}x${saved.height} " +
                        "${saved.bytes}B evicted=${plan.evict.size} hash=${saved.hash.take(8)}"
                )
                if (rowId > 0L && GbpPrefs.bool(context, "shot_to_clipboard_enabled")) {
                    pushScreenshotToClipboard(context, store.fullFile(saved.hash))
                }
            }
            return rowId
        } catch (t: Throwable) {
            GbpLog.once("clipimg:ingest:error", "image capture failed ${t.javaClass.simpleName}")
            if (isShot) shotLog("ingest failed: ${t.javaClass.simpleName}")
            -1L
        }
    }

    /**
     * Optional second half: put the screenshot on the real system clipboard too.
     *
     * Overwriting the primary clip is destructive, so the clip that is about to be lost is
     * saved first. The self-clip guard is armed *before* the write, or our own listener
     * re-captures it.
     */
    private fun pushScreenshotToClipboard(context: Context, full: File) {
        try {
            if (!full.isFile) return
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: run {
                shotLog("clipboard copy skipped: no ClipboardManager")
                return
            }

            // 1. Rescue whatever is on the clipboard right now.
            try {
                val existing = cm.primaryClip?.getItemAt(0)?.text?.toString()
                if (!existing.isNullOrEmpty()) GbpRuntime.ensureVault(context)?.insert(existing)
            } catch (t: Throwable) {
                shotLog("clipboard copy aborted: could not preserve the current clip (${t.javaClass.simpleName})")
                return
            }

            // 2. Only then overwrite it.
            val exposed = exposeViaHostProvider(context, full) ?: run {
                shotLog("clipboard copy skipped: no host FileProvider root")
                return
            }
            // Arm the self-clip guard BEFORE the write, or our own listener re-captures it.
            selfClipUntilMs = SystemClock.elapsedRealtime() + SELF_CLIP_GUARD_MS
            cm.setPrimaryClip(ClipData.newUri(context.contentResolver, "screenshot", exposed.first))
            shotLog("copied to system clipboard")
        } catch (t: Throwable) {
            shotLog("clipboard copy failed: ${t.javaClass.simpleName}")
        }
    }

    // ─────────────────────────────────────────────────────
    // Paste-back (H22) — no androidx FileProvider
    // ─────────────────────────────────────────────────────

    /**
     * Hand a stored image to the host editor.
     *
     * Discovery is metadata-based; the URI is built manually because Gboard's FileProvider is
     * obfuscated and `androidx` is not present by name. Editors that reject the MIME type get
     * the clipboard fallback. Lane C's wrapper performs the grant unwrap around
     * `commitContent`; this method deliberately adds none of its own.
     */
    @JvmStatic
    fun paste(service: InputMethodService, entry: ClipboardDatabase.Entry): Boolean {
        try {
            val context = service.applicationContext ?: service
            val path = fullFilePath(entry) ?: return false
            val src = File(path)
            if (!src.isFile) return false

            val exposed = exposeViaHostProvider(context, src) ?: run {
                GbpLog.once("clipimg:paste:noprovider", "no host FileProvider root found for paste")
                return false
            }
            val (uri, _) = exposed
            val mime = "image/webp"

            if (ClipboardImagePolicy.acceptsMime(service.currentInputEditorInfo?.contentMimeTypes, mime)) {
                val info = InputContentInfo(uri, ClipDescription("image", arrayOf(mime)))
                val ic = service.currentInputConnection
                if (ic != null) {
                    try {
                        val flags = InputConnection.INPUT_CONTENT_GRANT_READ_URI_PERMISSION
                        if (ic.commitContent(info, flags, null)) {
                            GbpLog.once("clipimg:paste:commit", "image committed via commitContent")
                            return true
                        }
                    } catch (t: Throwable) {
                        GbpLog.once("clipimg:paste:commitfail", "commitContent failed ${t.javaClass.simpleName}")
                    }
                }
            }

            // Fallback: put it on the clipboard and tell the user to paste.
            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            if (cm != null) {
                // Arm the guard BEFORE the write, or the listener races us and re-captures.
                selfClipUntilMs = SystemClock.elapsedRealtime() + SELF_CLIP_GUARD_MS
                cm.setPrimaryClip(ClipData.newUri(context.contentResolver, "image", uri))
                GbpLog.once("clipimg:paste:clip", "image placed on clipboard (editor rejects $mime)")
                return true
            }
        } catch (t: Throwable) {
            GbpLog.once("clipimg:paste:error", "image paste failed ${t.javaClass.simpleName}")
        }
        return false
    }

    /**
     * Find a FileProvider in the host package and a directory it actually serves, copy [src]
     * there, and build a grantable `content://<authority>/<name>/<relative>` URI.
     *
     * Discovery stays metadata-based so it keeps working across Gboard versions; the
     * authority is never hardcoded. Returns `(uri, authority)` or null.
     */
    @JvmStatic
    fun exposeViaHostProvider(context: Context, src: File): Pair<Uri, String>? {
        return try {
            val host = hostProviderRoot ?: findHostProviderRoot(context)?.also { hostProviderRoot = it }
                ?: return null
            val dir = host.dir
            if (!dir.isDirectory && !dir.mkdirs()) return null
            val dest = File(dir, "ae_clip_${src.nameWithoutExtension}.webp")
            if (!dest.isFile || dest.length() != src.length()) {
                src.inputStream().use { i -> dest.outputStream().use { o -> i.copyTo(o) } }
            }
            val relative = dest.relativeTo(host.root).invariantSeparatorsPath
            if (relative.startsWith("..")) return null
            val uri = Uri.Builder()
                .scheme("content")
                .authority(host.authority)
                .encodedPath(ClipboardImagePolicy.encodedPath(host.name, relative))
                .build()
            uri to host.authority
        } catch (t: Throwable) {
            GbpLog.once("clipimg:expose:error", "host provider expose failed ${t.javaClass.simpleName}")
            null
        }
    }

    private fun findHostProviderRoot(context: Context): HostRoot? {
        try {
            val pm = context.packageManager
            val info = pm.getPackageInfo(
                context.packageName,
                PackageManager.GET_PROVIDERS or PackageManager.GET_META_DATA
            )
            for (p in info.providers ?: emptyArray()) {
                val authority = p.authority ?: continue
                val resId = p.metaData?.getInt("android.support.FILE_PROVIDER_PATHS", 0) ?: 0
                if (resId == 0) continue
                val served = firstServedRoot(context, resId) ?: continue
                GbpLog.once(
                    "clipimg:provider:${authority}",
                    "host FileProvider $authority name=${served.name}"
                )
                return HostRoot(authority, served.name, served.root, served.dir)
            }
        } catch (t: Throwable) {
            GbpLog.once("clipimg:provider:error", "host provider discovery failed ${t.javaClass.simpleName}")
        }
        return null
    }

    /** Parse a `file_paths` XML and return the first writable, named root. */
    private fun firstServedRoot(context: Context, resId: Int): ServedRoot? {
        try {
            val xml = context.resources.getXml(resId)
            var event = xml.eventType
            while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                if (event == org.xmlpull.v1.XmlPullParser.START_TAG) {
                    val name = xml.getAttributeValue(null, "name")
                    val path = xml.getAttributeValue(
                        "http://schemas.android.com/apk/res/android", "path"
                    ) ?: xml.getAttributeValue(null, "path")
                    val base: File? = when (xml.name) {
                        "files-path" -> context.filesDir
                        "cache-path" -> context.cacheDir
                        "external-files-path" -> context.getExternalFilesDir(null)
                        "external-cache-path" -> context.externalCacheDir
                        else -> null    // root-path/external-path are too broad to borrow
                    }
                    if (base != null && !name.isNullOrBlank()) {
                        val root = if (path.isNullOrBlank()) base else File(base, path)
                        val dir = File(root, "aeclip")
                        if (dir.isDirectory || dir.mkdirs()) {
                            return ServedRoot(name, root, dir)
                        }
                    }
                }
                event = xml.next()
            }
        } catch (t: Throwable) {
            GbpLog.once("clipimg:paths:parse", "file_paths parse failed ${t.javaClass.simpleName}")
        }
        return null
    }

    // ─────────────────────────────────────────────────────
    // Screenshot watcher
    // ─────────────────────────────────────────────────────

    /**
     * Bring the watcher in line with `shot_capture_enabled`. Idempotent: turning the feature
     * off tears every route down; turning it on starts the watcher once and catches up.
     * One reconcile line is logged per state change, on the `shot:` channel.
     */
    @JvmStatic
    @Synchronized
    fun reconcileScreenshots(context: Context) {
        try {
            val app = context.applicationContext ?: context
            val enabled = GbpPrefs.bool(app, "shot_capture_enabled")
            val db = if (enabled) GbpRuntime.ensureVault(app) else null
            val state = "enabled=$enabled db=${db != null} watcher=${watcher != null}"
            if (state != lastShotState) {
                lastShotState = state
                GbpLog.log("shot: watcher reconcile: $state")
            }
            if (!enabled) {
                watcher?.let {
                    try { it.stop() } catch (t: Throwable) {
                        shotLog("watcher stop failed ${t.javaClass.simpleName}")
                    }
                    watcher = null
                }
                return
            }
            // The vault has to exist first — the watermark lives in it.
            db ?: return

            var w = watcher
            if (w == null) {
                w = ClipboardScreenshotWatcher(app, shotSink(app))
                w.mirror = { msg -> try { GbpLog.log("shot: $msg") } catch (_: Throwable) {} }
                w.bindWatermark({ db.screenshotWatermark() }, { db.setScreenshotWatermark(it) })
                w.verbose = false
                if (!w.start()) return          // start() already logged why
                watcher = w
                w.catchUp()                     // anything taken while we were not running
            } else {
                w.verbose = false
            }
        } catch (t: Throwable) {
            GbpLog.once("clipimg:reconcile", "watcher reconcile failed ${t.javaClass.simpleName}")
        }
    }

    private fun shotSink(context: Context) = object : ClipboardScreenshotWatcher.Sink {
        override fun screenshotCaptureEnabled(): Boolean =
            GbpPrefs.bool(context, "shot_capture_enabled")

        override fun onScreenshot(uri: Uri, identity: String, capturedAtMs: Long) {
            // Onto the image worker, never the watcher's thread: WebP encoding is slow and
            // the watcher thread has to stay free to notice the next screenshot.
            submitImage(Runnable {
                if (!GbpPrefs.bool(context, "shot_capture_enabled")) return@Runnable
                ingestScreenshot(context, uri, capturedAtMs)
            })
        }
    }

    // ─────────────────────────────────────────────────────
    // Repair / delete / budget
    // ─────────────────────────────────────────────────────

    /**
     * Once per process: commit a delete whose countdown died with the previous process, then
     * run the cheap self-healing GC pass in both directions — orphan files with no row, and
     * rows whose file has vanished. Off the main thread.
     */
    @JvmStatic
    fun repair(context: Context) {
        try {
            val app = context.applicationContext ?: context
            if (!repairStarted.compareAndSet(false, true)) return
            submitImage(Runnable { repairNow(app) })
        } catch (t: Throwable) {
            GbpLog.once("clipimg:repair:submit", "image repair submit failed ${t.javaClass.simpleName}")
        }
    }

    private fun repairNow(context: Context) {
        try {
            val db = GbpRuntime.ensureVault(context) ?: return
            val store = storeFor(context)

            // A pending batch is COMMITTED, never resurrected: the user asked for the
            // delete and the undo affordance that could have taken it back is gone.
            val released = db.resolveStalePending()
            released.forEach { store.deleteHash(it) }

            val gc = store.gc(db.allReferencedHashes())

            var droppedRows = 0
            for (e in db.imageEntriesOldestFirst()) {
                val h = e.imageHash
                if (h == null || !store.hasBytes(h)) {
                    db.delete(e.id); droppedRows++
                }
            }
            if (released.isNotEmpty() || gc.orphanFilesDeleted > 0 ||
                gc.tempFilesDeleted > 0 || droppedRows > 0
            ) {
                GbpLog.log(
                    "clipimg: image store repaired: committed=${released.size} " +
                        "orphans=${gc.orphanFilesDeleted} temps=${gc.tempFilesDeleted} " +
                        "droppedRows=$droppedRows"
                )
            }
        } catch (t: Throwable) {
            GbpLog.once("clipimg:repair", "image store repair failed ${t.javaClass.simpleName}")
        }
    }

    /**
     * Commit a pending soft-delete (text or image) and unlink image bytes whose refcount
     * reached zero. Returns the number of tombstoned rows that were committed. Callers who
     * hold the vault should invoke this on their own executor.
     */
    @JvmStatic
    fun commitPendingDelete(context: Context): Int {
        return try {
            val app = context.applicationContext ?: context
            val db = GbpRuntime.ensureVault(app) ?: return 0
            val store = storeFor(app)
            val pending = db.countPending()
            val released = db.commitPendingDelete()
            released.forEach { hash ->
                if (db.hashRefCount(hash) == 0) store.deleteHash(hash)
            }
            pending
        } catch (t: Throwable) {
            GbpLog.once("clipimg:commit", "commit pending delete failed ${t.javaClass.simpleName}")
            0
        }
    }

    /** Unlink [hashes] whose refcount is zero. Used by the vault after row deletes. */
    @JvmStatic
    fun releaseHashes(context: Context, hashes: Collection<String>) {
        try {
            val app = context.applicationContext ?: context
            val db = GbpRuntime.ensureVault(app) ?: return
            val store = storeFor(app)
            for (hash in hashes) {
                try {
                    if (db.hashRefCount(hash) == 0) store.deleteHash(hash)
                } catch (t: Throwable) {
                    GbpLog.once("clipimg:release:one", "hash release failed ${t.javaClass.simpleName}")
                }
            }
        } catch (t: Throwable) {
            GbpLog.once("clipimg:release", "hash release failed ${t.javaClass.simpleName}")
        }
    }

    /** Why the last ingest refused a new image, or null when it fitted. */
    @JvmStatic
    fun budgetHint(): String? = imgBudgetHint

    /** An existing on-disk full image for [entry], or null when the row is stale. */
    @JvmStatic
    fun fullFilePath(entry: ClipboardDatabase.Entry): String? = try {
        entry.fullPath?.takeIf { File(it).isFile }
    } catch (t: Throwable) {
        GbpLog.once("clipimg:fullpath", "full path check failed ${t.javaClass.simpleName}")
        null
    }

    // ─────────────────────────────────────────────────────
    // Internals
    // ─────────────────────────────────────────────────────

    @Synchronized
    private fun storeFor(context: Context): ClipboardImageStore {
        store?.let { return it }
        return ClipboardImageStore(context).also { store = it }
    }

    private fun shotLog(msg: String) {
        try { GbpLog.log("shot: $msg") } catch (_: Throwable) {}
    }
}
