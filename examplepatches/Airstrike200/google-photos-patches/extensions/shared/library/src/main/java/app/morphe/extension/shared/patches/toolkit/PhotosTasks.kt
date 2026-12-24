package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.PhotosTimelineFilter
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/** Runs Photos' background tasks, finds its services, and tells its UI that data changed. */
/** How a task status that could not be read shows in messages. */
internal const val UNREADABLE = "unreadable"

internal object PhotosTasks {
    const val STATUS_OK = 200
    private const val STATUS_FAILED = 500

    private const val SYNC_ACTION_QUEUE =
        "com.google.android.apps.photos.metasync.actionqueue.block.SyncActionQueueBlock\$SyncBackgroundTask"
    private const val SYNC_USER_MEDIA =
        "com.google.android.apps.photos.assistant.remote.provider.PerformSyncUserMediaBackgroundTask"
    private const val DELTA_SYNC =
        "com.google.android.apps.photos.metasync.fetcher.PerformDeltaSyncBackgroundTask"
    private const val UPDATE_FOLDER_STATUS_TASK =
        "com.google.android.apps.photos.folderstatus.mixin.UpdateFolderStatusTask"
    private const val ALBUM_ACTIVITY = "com.google.android.apps.photos.envelope.AlbumActivity"
    private const val FIRE_ALARM = "com.google.android.libraries.social.mediamonitor.FIRE_ALARM"

    private val PROVIDER_PATHS =
        listOf("media", "all_media", "remote_media", "archive", "trash", "collections")

    /**
     * Photos' TaskRunner: a static `(Context, Task)` that returns a result, and one that queues.
     */
    private data class TaskRunner(val sync: Method, val async: Method?)

    // Discovery retries until it succeeds; a found runner is kept for the process.
    @Volatile private var runner: TaskRunner? = null

    fun runSync(context: Context?, task: Any?): Any? {
        if (context == null || task == null) {
            return null
        }
        val sync = runner()?.sync ?: return null
        return runCatching { sync.invoke(null, context, task) }
            .onFailure { Logger.printInfo { "runTaskSync invoke error: $it cause=${it.cause}" } }
            .getOrNull()
    }

    fun runAsync(context: Context, task: Any) {
        val async = runner()?.async
        val queued = async != null && runCatching { async.invoke(null, context, task) }.isSuccess
        if (!queued) {
            Thread { runSync(context, task) }.start()
        }
    }

    /**
     * The task result's HTTP-like status: field `d`, else `e()` as 200 or 500; null when there is
     * no result or neither can be read.
     */
    fun statusCode(result: Any?): Int? = result?.let { r ->
        runCatching { r.javaClass.getField("d").getInt(r) }
            .recoverCatching {
                val ok = r.javaClass.getMethod("e").invoke(r) == true
                if (ok) STATUS_OK else STATUS_FAILED
            }
            .getOrNull()
    }

    fun service(context: Context?, serviceClass: Class<*>?): Any? {
        if (context == null || serviceClass == null) {
            return null
        }
        val methods =
            ToolkitBindings.candidates(
                ToolkitBindings.getServiceLocatorMethod(),
                ToolkitMappings.SERVICE_LOCATOR_METHOD,
            )
        val classes =
            ToolkitBindings.candidates(
                ToolkitBindings.getServiceLocatorClass(),
                ToolkitMappings.SERVICE_LOCATOR_CLASSES,
            )
        val located =
            classes
                .mapNotNull(ReflectionCache::findClassOrNull)
                .flatMap { owner -> methods.map { owner to it } }
                .firstNotNullOfOrNull { (owner, name) ->
                    ReflectionCache.getMethodOrNull(
                            owner,
                            name,
                            Context::class.java,
                            Class::class.java,
                        )
                        ?.let { runCatching { it.invoke(null, context, serviceClass) }.getOrNull() }
                }
        return located ?: StructuralSymbolResolver.resolveServiceLocator(context, serviceClass)
    }

    /** Flushes Photos' action queue to the server, then asks for a metadata sync. */
    fun triggerOnlineSync(context: Context?, accountId: Int) {
        if (context == null) {
            return
        }
        runCatching { runSync(context, newTask(SYNC_ACTION_QUEUE, accountId)) }
            .onSuccess { Logger.printInfo { "Ran SyncActionQueueBlock for account $accountId" } }
            .onFailure { Logger.printException({ "Could not run SyncActionQueueBlock" }, it) }
        val fetch =
            runCatching { newTask(SYNC_USER_MEDIA, accountId) }
                .recoverCatching { newTask(DELTA_SYNC, accountId) }
                .getOrNull()
        fetch?.let {
            runAsync(context, it)
            Logger.printInfo { "Scheduled ${it.javaClass.simpleName} for account $accountId" }
        }
    }

    /** Asks Photos' grids, archive and trash screens to reload. */
    fun notifyUiChanges(context: Context?, accountId: Int) {
        if (context == null) {
            return
        }
        runCatching {
                val monitor =
                    Class.forName("bbph").getConstructor(Context::class.java).newInstance(context)
                monitor.javaClass.getMethod("c", INT).invoke(monitor, accountId)
                monitor.javaClass.getMethod("d", INT).invoke(monitor, accountId)
            }
            .onFailure { Logger.printInfo { "Error in bbph UI notification: ${it.message}" } }
        runCatching {
                val mediaMonitor =
                    Class.forName("bybj").getConstructor(Context::class.java).newInstance(context)
                mediaMonitor.javaClass.getMethod("a").invoke(mediaMonitor)
            }
            .onFailure { Logger.printInfo { "Error in bybj MediaMonitor: ${it.message}" } }
        runCatching { context.sendBroadcast(Intent(FIRE_ALARM).setPackage(context.packageName)) }
        runCatching { notifyProviders(context) }
        runCatching { PhotosTimelineFilter.clearGridCache(context) }
    }

    private fun notifyProviders(context: Context) {
        val resolver = context.contentResolver
        resolver.notifyChange(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, null)
        resolver.notifyChange(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, null)
        val authorities =
            listOf(
                "${context.packageName}.contentprovider",
                "com.google.android.apps.photos.contentprovider",
                "GPhotos",
            )
        authorities.forEach { authority ->
            runCatching {
                PROVIDER_PATHS.forEach {
                    resolver.notifyChange(Uri.parse("content://$authority/$it"), null)
                }
            }
        }
    }

    private fun newTask(className: String, accountId: Int): Any =
        Class.forName(className).getConstructor(INT).newInstance(accountId)

    @Synchronized private fun runner(): TaskRunner? = runner ?: discover()?.also { runner = it }

    private fun discover(): TaskRunner? {
        val taskBase =
            runCatching { ReflectionCache.findClass(ACTION_WRAPPER).superclass }.getOrNull()
        val bind = { owner: Class<*>? -> owner?.let { bindRunner(it, taskBase) } }
        val named =
            ToolkitBindings.candidates(
                    ToolkitBindings.getTaskRunnerClass(),
                    ToolkitMappings.TASK_RUNNER_CLASSES,
                )
                .firstNotNullOfOrNull { name ->
                    bind(ReflectionCache.findClassOrNull(name))?.also {
                        Logger.printInfo { "Resolved TaskRunner via candidate: $name" }
                    }
                }
        // UpdateFolderStatusTask's static helpers take the runner first; AlbumActivity holds one.
        return named
            ?: ReflectionCache.findClassOrNull(UPDATE_FOLDER_STATUS_TASK)
                ?.declaredMethods
                ?.filter { Modifier.isStatic(it.modifiers) && it.parameterTypes.isNotEmpty() }
                ?.firstNotNullOfOrNull { bind(it.parameterTypes[0]) }
            ?: ReflectionCache.findClassOrNull(ALBUM_ACTIVITY)
                ?.declaredFields
                ?.firstNotNullOfOrNull { bind(it.type) }
    }

    private fun bindRunner(owner: Class<*>, taskBase: Class<*>?): TaskRunner? {
        val runners =
            owner.methods.filter { m ->
                val p = m.parameterTypes
                Modifier.isStatic(m.modifiers) &&
                    p.size == 2 &&
                    Context::class.java.isAssignableFrom(p[0]) &&
                    (taskBase == null ||
                        p[1].isAssignableFrom(taskBase) ||
                        taskBase.isAssignableFrom(p[1]))
            }
        val sync = runners.firstOrNull { it.returnType != Void.TYPE } ?: return null
        val async = runners.firstOrNull { it.returnType == Void.TYPE }
        return TaskRunner(
            sync.apply { isAccessible = true },
            async?.apply { isAccessible = true },
        )
    }
}
