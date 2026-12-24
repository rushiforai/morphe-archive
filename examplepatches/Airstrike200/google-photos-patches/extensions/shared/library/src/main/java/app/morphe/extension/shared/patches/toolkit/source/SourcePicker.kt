package app.morphe.extension.shared.patches.toolkit.source

import android.app.Activity
import android.widget.Toast
import app.morphe.extension.shared.patches.toolkit.StorageScanner.AccountInfo
import app.morphe.extension.shared.ui.Dialogs
import java.util.concurrent.Executor

/**
 * The choice between everything, one album and one phone folder, with the album and folder lists.
 */
internal class SourcePicker(
    private val activity: Activity,
    private val io: Executor,
    private val account: AccountInfo,
    private val labels: SourceLabels,
) {
    private enum class Kind {
        EVERYTHING,
        ALBUM,
        FOLDER,
    }

    fun pick(title: String, current: Source, onPicked: (Source) -> Unit) {
        val kinds = Kind.values()
        val checked =
            when (current) {
                Source.Everything -> Kind.EVERYTHING
                is Source.Album -> Kind.ALBUM
                is Source.Folder -> Kind.FOLDER
            }
        Dialogs.builder(activity)
            .setTitle(title)
            .setSingleChoiceItems(kinds.map(::label).toTypedArray(), checked.ordinal) {
                dialog,
                which ->
                dialog.dismiss()
                when (kinds[which]) {
                    Kind.EVERYTHING -> onPicked(Source.Everything)
                    Kind.ALBUM -> pickAlbum(onPicked)
                    Kind.FOLDER -> pickFolder(onPicked)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun label(kind: Kind): String =
        when (kind) {
            Kind.EVERYTHING -> labels.everything
            Kind.ALBUM -> labels.album
            Kind.FOLDER -> labels.folder
        }

    private fun pickAlbum(onPicked: (Source) -> Unit) {
        loadThen({ Sources.albums(account) }, "No albums found") { albums ->
            list(labels.album, albums.map { counted(it.title, it.itemCount) }) {
                onPicked(Source.Album(albums[it]))
            }
        }
    }

    private fun pickFolder(onPicked: (Source) -> Unit) {
        loadThen({ Sources.folders(activity) }, "No photo folders found on this phone") { folders ->
            list(labels.folder, folders.map { counted(it.name, it.itemCount) }) {
                onPicked(Source.Folder(folders[it]))
            }
        }
    }

    private fun <T> loadThen(load: () -> List<T>, none: String, show: (List<T>) -> Unit) {
        io.execute {
            val found = load()
            activity.runOnUiThread {
                when {
                    activity.isFinishing || activity.isDestroyed -> Unit
                    found.isEmpty() -> Toast.makeText(activity, none, Toast.LENGTH_SHORT).show()
                    else -> show(found)
                }
            }
        }
    }

    private fun list(title: String, names: List<String>, onChosen: (Int) -> Unit) {
        Dialogs.builder(activity)
            .setTitle(title.removeSuffix("…"))
            .setItems(names.toTypedArray()) { _, which -> onChosen(which) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun counted(name: String, count: Int): String =
        if (count > 0) "$name ($count)" else name
}
