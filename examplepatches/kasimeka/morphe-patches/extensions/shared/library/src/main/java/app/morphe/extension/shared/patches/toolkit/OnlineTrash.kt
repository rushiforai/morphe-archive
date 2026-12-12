package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.lang.reflect.Method
import java.lang.reflect.Modifier

/**
 * Moves items to the server trash through Photos' own trash task, a chunk at a time. Only the items
 * Photos loaded are sent and counted; the rest of a chunk is reported missed, to be retried.
 */
internal object OnlineTrash {
    private const val CHUNK = 100
    private const val MOVE_TO_TRASH_WRAPPER =
        "com.google.android.apps.photos.trash.MoveToTrashActionWrapper"
    private const val REMOTE_ONLY = "b"
    private const val ACTION_PARAMETERS = 6
    private const val SOURCE_PARAMETER = 5

    // MoveToTrashActionWrapper(accountId, mediaGroup, mode, source).
    private const val GROUP_PARAMETER = 1
    private const val MODE_PARAMETER = 2
    private const val WRAPPER_SOURCE_PARAMETER = 3

    fun trash(context: Context?, accountId: Int, items: List<MediaItem>?): TrashReport {
        if (context == null || items.isNullOrEmpty()) {
            return TrashReport(emptyList())
        }
        Logger.printInfo { "executeOnlineTrashTask: starting for ${items.size} items" }
        val report =
            TrashReport(
                items.chunked(CHUNK).mapIndexed { index, chunk ->
                    chunk(context, accountId, chunk).also { outcome ->
                        Logger.printInfo { "Trash chunk ${index + 1}: ${outcome.summary()}" }
                    }
                }
            )
        Logger.printInfo { "executeOnlineTrashTask finished: ${report.summary()}" }
        return report
    }

    /** Whether Photos accepted a trash request. */
    private sealed interface Step {
        data object Accepted : Step

        data class Rejected(val reason: String) : Step
    }

    private fun chunk(context: Context, accountId: Int, chunk: List<MediaItem>): ChunkOutcome =
        when (val load = MediaLoader.loadForTrash(context, accountId, chunk)) {
            // Without Photos media objects nothing reaches the server, whatever a task reports.
            is TrashLoad.Unloaded ->
                ChunkOutcome.Failed(
                    chunk.size,
                    "Photos loaded none of ${chunk.size} items: ${load.reason}",
                )
            is TrashLoad.Some ->
                when (val step = trashLoaded(context, accountId, load)) {
                    Step.Accepted -> ChunkOutcome.Trashed(load.items, load.missed)
                    is Step.Rejected -> ChunkOutcome.Failed(chunk.size, step.reason)
                }
        }

    // Only what Photos loaded is sent: the wrapper task gets its media objects, the action
    // fallback only their keys.
    private fun trashLoaded(context: Context, accountId: Int, load: TrashLoad.Some): Step =
        when (val wrapped = wrapperTask(context, accountId, load.media)) {
            Step.Accepted -> wrapped
            is Step.Rejected ->
                when (val queued = actionTask(context, accountId, load)) {
                    Step.Accepted -> queued
                    is Step.Rejected -> Step.Rejected("${wrapped.reason}; ${queued.reason}")
                }
        }

    private fun wrapperTask(context: Context, accountId: Int, media: List<Any>): Step =
        runCatching {
                val ctor = Class.forName(MOVE_TO_TRASH_WRAPPER).constructors[0]
                val types = ctor.parameterTypes
                val groupType = types[GROUP_PARAMETER]
                val modeType = types[MODE_PARAMETER]
                val sourceType = types[WRAPPER_SOURCE_PARAMETER]
                val group = groupType.getConstructor(Collection::class.java).newInstance(media)
                val mode =
                    runCatching { modeType.getField(REMOTE_ONLY).get(null) }.getOrNull()
                        ?: modeType.enumConstants?.getOrNull(1)
                val source = TrashSource.resolve(context, sourceType)
                when {
                    mode == null -> Step.Rejected("trash mode not found")
                    source == null -> Step.Rejected("trash source not found")
                    else -> run(context, ctor.newInstance(accountId, group, mode, source))
                }
            }
            .getOrElse { Step.Rejected("MoveToTrashActionWrapper: $it") }

    private fun actionTask(context: Context, accountId: Int, load: TrashLoad.Some): Step {
        val method = trashAction() ?: return Step.Rejected("MoveToTrashAction not found")
        val source =
            TrashSource.resolve(context, method.parameterTypes[SOURCE_PARAMETER])
                ?: return Step.Rejected("trash source not found")
        val serverKeys = load.serverKeys.distinct()
        val dedupKeys = load.items.map { it.dedupKey.trim() }.filter { it.isNotEmpty() }.distinct()
        val localIds = serverKeys.ifEmpty { dedupKeys }.mapNotNull(LocalIds::fromKey)
        return runCatching {
                val action =
                    checkNotNull(
                        method.invoke(
                            null,
                            accountId,
                            localIds,
                            serverKeys,
                            dedupKeys,
                            localIds,
                            source,
                        )
                    ) {
                        "MoveToTrashAction returned null"
                    }
                val wrapper = wrap(accountId, action)
                // Photos calls c() on a new ActionWrapper before running it.
                runCatching { wrapper.javaClass.getMethod("c").invoke(wrapper) }
                when (val queued = run(context, wrapper)) {
                    Step.Accepted -> queued
                    is Step.Rejected -> callTrashActionDirectly(context, action, queued)
                }
            }
            .getOrElse { Step.Rejected("MoveToTrashAction: $it") }
    }

    private fun callTrashActionDirectly(
        context: Context,
        action: Any,
        queued: Step.Rejected,
    ): Step {
        // a(Context) is the action's local step, d(Context, int) its server call.
        runCatching { action.javaClass.getMethod("a", Context::class.java).invoke(action, context) }
        val result = runCatching {
            action.javaClass.getMethod("d", Context::class.java, INT).invoke(action, context, 0)
        }
        return if (result.getOrNull()?.toString()?.contains("SUCCESS") == true) {
            Step.Accepted
        } else {
            val why = result.exceptionOrNull()?.toString() ?: "result ${result.getOrNull()}"
            Step.Rejected("${queued.reason}; direct call: $why")
        }
    }

    private fun run(context: Context, task: Any): Step {
        val result =
            PhotosTasks.runSync(context, task)
                ?: return Step.Rejected("${task.javaClass.simpleName} returned no result")
        val status = PhotosTasks.statusCode(result)
        return if (status == PhotosTasks.STATUS_OK) {
            Step.Accepted
        } else {
            Step.Rejected("${task.javaClass.simpleName} status ${status ?: UNREADABLE}")
        }
    }

    private fun trashAction(): Method? {
        val names = ToolkitBindings.candidates(ToolkitBindings.getMoveToTrashActionMethod(), "r")
        return ToolkitBindings.candidates(
                ToolkitBindings.getMoveToTrashActionClass(),
                ToolkitMappings.MOVE_TO_TRASH_ACTION_CLASSES,
            )
            .asSequence()
            .mapNotNull(ReflectionCache::findClassOrNull)
            .flatMap { it.methods.asSequence() }
            .firstOrNull { m ->
                m.name in names &&
                    Modifier.isStatic(m.modifiers) &&
                    m.parameterCount == ACTION_PARAMETERS &&
                    m.parameterTypes[0] == INT &&
                    Collection::class.java.isAssignableFrom(m.parameterTypes[1])
            }
    }

    private fun wrap(accountId: Int, action: Any): Any {
        val wrapper = Class.forName(ACTION_WRAPPER)
        val bound =
            ToolkitBindings.getActionInterfaceClass()
                .takeIf { it.isNotEmpty() }
                ?.let(ReflectionCache::findClassOrNull)
                ?.takeIf { it.isInstance(action) }
        val ctor =
            bound?.let { wrapper.getConstructor(INT, it) }
                ?: wrapper.constructors.firstOrNull { c ->
                    c.parameterCount == 2 &&
                        c.parameterTypes[0] == INT &&
                        c.parameterTypes[1].isAssignableFrom(action.javaClass)
                }
                ?: throw NoSuchMethodException("ActionWrapper(int, ${action.javaClass.name})")
        return ctor.newInstance(accountId, action)
    }
}

/** The "where the trash request came from" token Photos' trash calls take. */
internal object TrashSource {
    fun resolve(context: Context, sourceType: Class<*>): Any? =
        bound(context, sourceType) ?: helper(context, sourceType) ?: defaultInstance(sourceType)

    // The helper RestoreActionTask calls, as bound by the patch.
    private fun bound(context: Context, sourceType: Class<*>): Any? {
        val owner = ToolkitBindings.getMoveToTrashSourceHelperClass()
        val name = ToolkitBindings.getMoveToTrashSourceHelperMethod()
        if (owner.isEmpty() || name.isEmpty()) {
            return null
        }
        return ReflectionCache.findClassOrNull(owner)
            ?.let { ReflectionCache.getMethodOrNull(it, name, Context::class.java) }
            ?.let { runCatching { it.invoke(null, context) }.getOrNull() }
            ?.takeIf(sourceType::isInstance)
    }

    private fun helper(context: Context, sourceType: Class<*>): Any? =
        ToolkitBindings.candidates(
                ToolkitBindings.getMoveToTrashSourceHelperClass(),
                ToolkitMappings.TRASH_SOURCE_HELPER_CLASSES,
            )
            .asSequence()
            .mapNotNull(ReflectionCache::findClassOrNull)
            .flatMap { it.methods.asSequence() }
            .filter { m ->
                Modifier.isStatic(m.modifiers) &&
                    m.parameterCount == 1 &&
                    Context::class.java.isAssignableFrom(m.parameterTypes[0]) &&
                    m.returnType == sourceType
            }
            .firstNotNullOfOrNull { runCatching { it.invoke(null, context) }.getOrNull() }

    // The source is a protobuf message; its static `a` is the default instance.
    private fun defaultInstance(sourceType: Class<*>): Any? =
        runCatching { sourceType.getField("a").get(null) }.getOrNull()
}

/** Photos' local id type, built from a media or collection key. */
internal object LocalIds {
    fun fromKey(key: String): Any? {
        val owners =
            sequenceOf(
                ToolkitBindings.getLocalIdClass()
                    .takeIf { it.isNotEmpty() }
                    ?.let(ReflectionCache::findClassOrNull)
            ) +
                sequenceOf(deleteSharedCollectionKeyType()) +
                ToolkitMappings.LOCAL_ID_CLASSES.asSequence().map(ReflectionCache::findClassOrNull)
        return owners.filterNotNull().firstNotNullOfOrNull { make(it, key) }
    }

    private fun make(owner: Class<*>, key: String): Any? =
        runCatching { owner.getMethod("a", String::class.java).invoke(null, key) }
            .recoverCatching { owner.getConstructor(String::class.java).newInstance(key) }
            .getOrNull()

    // DeleteSharedCollectionTask(int, key, ...) takes the local id type second.
    private fun deleteSharedCollectionKeyType(): Class<*>? =
        ReflectionCache.findClassOrNull(DELETE_SHARED_COLLECTION_TASK)
            ?.constructors
            ?.firstOrNull { it.parameterCount >= 2 && it.parameterTypes[0] == INT }
            ?.parameterTypes
            ?.get(1)
}

internal const val DELETE_SHARED_COLLECTION_TASK =
    "com.google.android.apps.photos.album.removealbum.DeleteSharedCollectionTask"
