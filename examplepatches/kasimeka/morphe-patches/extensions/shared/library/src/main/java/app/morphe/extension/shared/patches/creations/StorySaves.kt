package app.morphe.extension.shared.patches.creations

import android.content.Context
import android.os.SystemClock
import app.morphe.extension.shared.Logger

/**
 * Story and memory collage saves: exported to Pictures/Google Photos instead of the cloud, so the
 * Pixel backup exemption covers them. Highlight videos are left to Photos' own export pipeline.
 */
internal class StorySaves(private val exporter: CreationExporter) {
    /** Returns false to let Photos save to the cloud as usual. */
    fun onSaveRequested(mixin: Any, mediaList: Any): Boolean {
        val appContext = CreationContext.adopt(mixin)
        val requested = (mediaList as? Collection<*>)?.takeIf { it.isNotEmpty() } ?: return false
        val items = requested.filterNotNull()
        return when {
            items.all(CreationRegistry::isCreationSaved) -> {
                Logger.printInfo { "Creation is already saved locally; suppressing duplicate" }
                StoryMixin.notifySaveSucceeded(mixin, mediaList, SystemClock.elapsedRealtime())
                StoryMixin.notifyStoryUi(mixin)
                true
            }
            appContext == null -> {
                false
            }
            else -> {
                start(StorySave(appContext, mixin, mediaList, items, savingKeys(items)))
                true
            }
        }
    }

    private fun start(save: StorySave) {
        // Saving keys keep isCreationSaved false, so the toolbar shows Saving meanwhile.
        CreationRegistry.markSaving(save.savingKeys)
        StoryMixin.notifySaveStarted(save.mixin, save.mediaList)
        StoryMixin.notifyStoryUi(save.mixin)
        Logger.printInfo {
            "Exporting ${save.items.size} creation item(s) to Pictures/Google Photos"
        }
        CreationContext.worker.execute {
            val saved = save.items.count { exporter.save(save.appContext, it) }
            CreationContext.main.post { finish(save, saved) }
        }
    }

    private fun finish(save: StorySave, saved: Int) {
        CreationRegistry.finishSaving(save.savingKeys)
        if (saved > 0) {
            save.items.forEach { media ->
                val time = MediaItemProbe.creationTime(media)
                val export =
                    SavedExport(
                        MediaItemProbe.itemKey(media),
                        null,
                        CreationNaming.fileName(time, CreationKind.COLLAGE),
                    )
                CreationRegistry.recordExport(save.appContext, export)
            }
            StoryMixin.notifySaveSucceeded(save.mixin, save.mediaList, save.startedAtMs)
            StoryMixin.notifyStoryUi(save.mixin)
            CreationContext.toast(save.appContext, CreationContext.SAVED_TOAST)
        } else {
            Logger.printInfo { "Failed to resolve a local stream for the creation" }
            CreationContext.toast(save.appContext, CreationContext.FAILED_TOAST)
        }
    }

    private fun savingKeys(items: List<Any>): Set<String> =
        items
            .flatMap { media ->
                val time = MediaItemProbe.creationTime(media)
                listOf(
                    MediaItemProbe.itemKey(media),
                    RegistryKeys.file(CreationNaming.fileName(time, CreationKind.COLLAGE)),
                )
            }
            .toSet()

    private data class StorySave(
        val appContext: Context,
        val mixin: Any,
        val mediaList: Any,
        val items: List<Any>,
        val savingKeys: Set<String>,
        val startedAtMs: Long = SystemClock.elapsedRealtime(),
    )
}
