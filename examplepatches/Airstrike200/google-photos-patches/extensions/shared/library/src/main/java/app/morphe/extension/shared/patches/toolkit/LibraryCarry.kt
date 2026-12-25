package app.morphe.extension.shared.patches.toolkit

import android.content.Context
import app.morphe.extension.shared.Logger
import app.morphe.extension.shared.patches.toolkit.StorageScanner.MediaItem
import java.lang.reflect.Constructor
import java.lang.reflect.Method
import java.util.concurrent.Future
import java.util.concurrent.TimeUnit

/**
 * Gives a re-uploaded copy what its original had: the favourite, the archive and its own albums,
 * through Photos' own tasks. Whether it worked is read back from Photos' database by the caller, so
 * each task only reports why it failed.
 */
internal object LibraryCarry {
    private const val FUTURE_TIMEOUT_SECONDS = 15L
    private const val UNDO_TAG = "UndoableActionManager-Act"
    private const val ARCHIVE_ORIGIN = 2
    private const val UNDO_ACTION_PARAMETERS = 5
    private const val ACTION_GROUP = 3
    private const val FAVORITE_REASON = 3

    // AddMediaToAlbumTask's builder: b is the album key, d the media keys.
    private const val ALBUM_KEY_FIELD = "b"
    private const val KEYS_FIELD = "d"
    private const val ADD_TASK = "AddMediaToAlbumTask"

    /** Asks Photos to apply [missing] to the copy with dedup key [copyKey]; true if it took it. */
    fun apply(context: Context, accountId: Int, copyKey: String, missing: LibraryState): Boolean {
        val copy = copyItem(copyKey)
        val media =
            if (missing.favourite || missing.archived) load(context, accountId, copy) else null
        val serverKey =
            if (missing.albums.isEmpty()) {
                null
            } else {
                RemoteKeys.resolve(context, accountId, listOf(copy))[copy]
            }
        val failures =
            listOfNotNull(
                media?.takeIf { missing.favourite }?.let { favorite(context, accountId, it) },
                media?.takeIf { missing.archived }?.let { archive(context, accountId, it) },
                "Photos could not load the copy"
                    .takeIf {
                        media == null && (missing.favourite || missing.archived)
                    },
                "the copy has no server key yet"
                    .takeIf { missing.albums.isNotEmpty() && serverKey == null },
            ) +
                missing.albums.mapNotNull { album ->
                    serverKey?.let { addToAlbum(context, accountId, album, it) }
                }
        if (failures.isNotEmpty()) {
            Logger.printInfo {
                "Carrying ${LibraryStates.describe(missing)} to $copyKey: ${failures.joinToString("; ")}"
            }
        }
        return failures.isEmpty()
    }

    private fun copyItem(copyKey: String): MediaItem =
        MediaItem(
            copyKey,
            null,
            null,
            0L,
            0L,
            0L,
            null,
            0L,
            0,
            0,
            0L,
            false,
            false,
            false,
            null,
            0.0,
            0.0,
            null,
        )

    private fun load(context: Context, accountId: Int, copy: MediaItem): List<Any>? =
        when (val load = MediaLoader.loadForTrash(context, accountId, listOf(copy))) {
            is TrashLoad.Unloaded -> null
            is TrashLoad.Some -> load.media.takeIf { it.isNotEmpty() }
        }

    private fun favorite(context: Context, accountId: Int, media: List<Any>): String? =
        attempt("FavoritesTask") {
            val ctor = Class.forName(ToolkitMappings.FAVORITES_TASK).constructors[0]
            val reasonType = ctor.parameterTypes[FAVORITE_REASON]
            val reason =
                runCatching { reasonType.getField("a").get(null) }.getOrNull()
                    ?: reasonType.enumConstants?.firstOrNull()
            run(context, ctor.newInstance(accountId, media, true, reason))
        }

    private fun archive(context: Context, accountId: Int, media: List<Any>): String? =
        first(
            { undoableArchive(context, accountId, media) },
            { archiveTask(context, accountId, media) },
            { archiveService(context, accountId, media) },
        )

    private fun addToAlbum(
        context: Context,
        accountId: Int,
        album: AlbumKey,
        key: String,
    ): String? =
        attempt(ADD_TASK) {
            val builder = albumBuilder(accountId) ?: error("album builder not found")
            setField(builder, ALBUM_KEY_FIELD, album.key)
            setField(builder, KEYS_FIELD, listOf(key))
            run(context, buildTask(builder))
        }

    // Null when an attempt succeeds, else every attempt's reason.
    private fun first(vararg attempts: () -> String?): String? {
        val reasons = ArrayList<String>(attempts.size)
        for (attempt in attempts) {
            reasons += attempt() ?: return null
        }
        return reasons.joinToString("; ")
    }

    // The body's failure, or one naming what threw.
    private fun attempt(what: String, body: () -> String?): String? =
        runCatching(body).getOrElse {
            val cause = it.cause ?: it
            "$what: ${cause.message ?: cause}"
        }

    private fun run(context: Context, task: Any): String? {
        val result =
            PhotosTasks.runSync(context, task)
                ?: return "${task.javaClass.simpleName} returned no result"
        val status = PhotosTasks.statusCode(result)
        return if (status == PhotosTasks.STATUS_OK) {
            null
        } else {
            "${task.javaClass.simpleName} status ${status ?: UNREADABLE}"
        }
    }

    private fun group(type: Class<*>, media: List<Any>): Any =
        type.getConstructor(Collection::class.java).newInstance(media)

    // MediaUndoActionTask(tag, action, false, true) around the archive undo action.
    private fun undoableArchive(context: Context, accountId: Int, media: List<Any>): String? =
        attempt("MediaUndoActionTask") {
            val taskCtor = Class.forName(ToolkitMappings.UNDO_TASK).constructors[0]
            val actionCtor =
                archiveActionConstructor(taskCtor.parameterTypes[1])
                    ?: error("archive undo action not found")
            val group = group(actionCtor.parameterTypes[ACTION_GROUP], media)
            val action = actionCtor.newInstance(accountId, true, ARCHIVE_ORIGIN, group, UNDO_TAG)
            run(context, taskCtor.newInstance(UNDO_TAG, action, false, true))
        }

    // (account, archive, origin, group, tag)
    private fun archiveActionConstructor(actionType: Class<*>): Constructor<*>? =
        ToolkitBindings.candidates(
                ToolkitBindings.getArchiveUndoActionClass(),
                ToolkitMappings.ARCHIVE_UNDO_ACTION_CLASSES,
            )
            .asSequence()
            .mapNotNull(ReflectionCache::findClassOrNull)
            .filter(actionType::isAssignableFrom)
            .flatMap { it.constructors.asSequence() }
            .firstOrNull { c ->
                val p = c.parameterTypes
                p.size == UNDO_ACTION_PARAMETERS &&
                    p[0] == INT &&
                    p[1] == java.lang.Boolean.TYPE &&
                    p[2] == INT &&
                    p[UNDO_ACTION_PARAMETERS - 1] == String::class.java
            }

    private fun archiveTask(context: Context, accountId: Int, media: List<Any>): String? =
        attempt("ArchiveTask") {
            val task =
                Class.forName(ToolkitMappings.ARCHIVE_TASK)
                    .getConstructor(INT, Set::class.java, INT)
                    .newInstance(accountId, LinkedHashSet(media), ARCHIVE_ORIGIN)
            run(context, task)
        }

    // Photos' archive service: a(account, media, archive, origin), which returns a Future.
    private fun archiveService(context: Context, accountId: Int, media: List<Any>): String? =
        attempt("archive service") {
            val (method, service) =
                archiveServiceCall(context) ?: error("archive service not found")
            val result = method.invoke(service, accountId, media, true, ARCHIVE_ORIGIN)
            if (result is Future<*>) {
                result.get(FUTURE_TIMEOUT_SECONDS, TimeUnit.SECONDS)
            }
            "archive service returned nothing".takeIf { result == null }
        }

    private fun archiveServiceCall(context: Context): Pair<Method, Any>? {
        val names = ToolkitBindings.candidates(ToolkitBindings.getArchiveServiceMethod(), "a")
        return ToolkitBindings.candidates(
                ToolkitBindings.getArchiveServiceClass(),
                ToolkitMappings.ARCHIVE_SERVICE_CLASSES,
            )
            .asSequence()
            .mapNotNull(ReflectionCache::findClassOrNull)
            .flatMap { owner -> names.asSequence().map { owner to it } }
            .firstNotNullOfOrNull { (owner, name) ->
                ReflectionCache.getMethodOrNull(
                        owner,
                        name,
                        INT,
                        List::class.java,
                        java.lang.Boolean.TYPE,
                        INT,
                    )
                    ?.let { method -> serviceOf(context, owner)?.let { method to it } }
            }
    }

    private fun serviceOf(context: Context, type: Class<*>): Any? =
        PhotosTasks.service(context, type)
            ?: runCatching { type.getConstructor(Context::class.java).newInstance(context) }
                .getOrNull()

    // The patch-bound builder, else the one AddMediaToAlbumTask takes, else past builds' names.
    private fun albumBuilder(accountId: Int): Any? {
        val type =
            ToolkitBindings.getAddMediaToAlbumBuilderClass()
                .takeIf { it.isNotEmpty() }
                ?.let(ReflectionCache::findClassOrNull)
                ?: ReflectionCache.findClassOrNull(ToolkitMappings.ADD_TO_ALBUM_TASK)
                    ?.declaredConstructors
                    ?.firstOrNull {
                        it.parameterCount == 1 && it.parameterTypes[0] != Any::class.java
                    }
                    ?.parameterTypes
                    ?.get(0)
                ?: ReflectionCache.firstClass(ToolkitMappings.ADD_MEDIA_TO_ALBUM_BUILDER_CLASSES)
                ?: return null
        val ctor =
            type.declaredConstructors.firstOrNull {
                it.parameterCount == 1 && it.parameterTypes[0] == INT
            } ?: type.declaredConstructors.firstOrNull() ?: return null
        ctor.isAccessible = true
        return ctor.newInstance(accountId)
    }

    private fun buildTask(builder: Any): Any {
        val type = builder.javaClass
        val build =
            type.declaredMethods.firstOrNull {
                it.parameterCount == 0 && it.returnType.name.contains(ADD_TASK)
            } ?: type.getMethod("a")
        build.isAccessible = true
        return checkNotNull(build.invoke(builder)) { "album builder built nothing" }
    }

    private fun setField(target: Any, name: String, value: Any) {
        val type = target.javaClass
        val field = runCatching { type.getField(name) }.getOrElse { type.getDeclaredField(name) }
        field.isAccessible = true
        field.set(target, value)
    }
}
