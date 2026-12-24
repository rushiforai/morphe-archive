package app.morphe.extension.shared.patches.creations

import android.os.Environment
import java.io.File

/** Pictures/Google Photos, where Photos keeps its own exports and backs them up from. */
internal object PhotosFolder {
    const val RELATIVE_PATH = "Pictures/Google Photos"

    fun dir(): File =
        File(
            Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES),
            "Google Photos",
        )

    fun file(name: String): File = File(dir(), name)
}
