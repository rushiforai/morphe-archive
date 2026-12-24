package app.morphe.extension.shared.patches.toolkit

import java.io.File

/**
 * Keeps a file's modified time across a rewrite.
 *
 * Photos dates a file with no embedded date by its modified time, and every rewrite that replaces
 * or edits the file resets that time to now. Anything that rewrites a media file the user will
 * re-upload has to go through here, or the file comes out dated with the moment it was rewritten.
 */
internal object MtimeGuard {
    /** Runs [block], then puts back the modified time [file] had before it, if it still exists. */
    @JvmStatic
    fun <T> preserving(file: File, block: () -> T): T {
        val before = file.lastModified()
        try {
            return block()
        } finally {
            restore(file, before)
        }
    }

    /** Sets [file]'s modified time to [millis], unless that is unset or the file is gone. */
    @JvmStatic
    fun restore(file: File, millis: Long) {
        if (millis > 0L && file.exists()) {
            file.setLastModified(millis)
        }
    }
}
