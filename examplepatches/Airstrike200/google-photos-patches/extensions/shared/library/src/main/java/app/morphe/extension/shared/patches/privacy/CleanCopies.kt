package app.morphe.extension.shared.patches.privacy

import java.io.File
import java.io.IOException
import java.io.InputStream
import java.security.MessageDigest
import java.util.concurrent.ConcurrentHashMap

/**
 * The clean copies made for shares, in [dir]. Apps open a photo more than once, so a copy is kept
 * for a while; the oldest go first once they take too much room.
 */
internal class CleanCopies(
    private val dir: File,
    private val maxBytes: Long = MAX_BYTES,
    private val now: () -> Long = System::currentTimeMillis,
) {
    private val locks = ConcurrentHashMap<String, Any>()

    /** The copy for [share] of [original], or null when the photo is shared as it is. */
    @Throws(IOException::class)
    fun copyOf(share: String, original: String, mime: String?, open: () -> InputStream): File? {
        val copy = File(dir, "$share-${hash(original)}")
        // Apps ask for the size and the contents at the same time; one of them makes the copy.
        return synchronized(locks.getOrPut(copy.name) { Any() }) {
            if (copy.isFile) copy else make(copy, mime, open)
        }
    }

    private fun make(copy: File, mime: String?, open: () -> InputStream): File? {
        val format = PhotoCleaner.formatOf(open().use(PhotoCleaner::headOf), mime)
        if (format == PhotoCleaner.Format.OTHER) return null
        if (!dir.isDirectory && !dir.mkdirs() && !dir.isDirectory) {
            throw IOException("No room for clean copies")
        }
        // Under another name until it is whole, so a half-cleaned file is never handed out.
        val draft = File(dir, copy.name + DRAFT)
        try {
            open().use { PhotoCleaner.clean(it, format, draft) }
            if (!draft.renameTo(copy)) throw IOException("Could not keep the clean copy")
        } finally {
            draft.delete()
        }
        prune(copy)
        return copy
    }

    // An app that has a copy open keeps reading it after it is deleted.
    private fun prune(newest: File) {
        val others = dir.listFiles().orEmpty().filter { it != newest && !it.name.endsWith(DRAFT) }
        var room = maxBytes - newest.length()
        others.sortedByDescending { it.lastModified() }.forEach {
            room -= it.length()
            if (room < 0L || it.lastModified() < now() - MAX_AGE_MS) it.delete()
        }
        dir.listFiles().orEmpty()
            .filter { it.name.endsWith(DRAFT) && it.lastModified() < now() - MAX_AGE_MS }
            .forEach { it.delete() }
    }

    private fun hash(text: String): String =
        MessageDigest.getInstance("SHA-256").digest(text.toByteArray()).joinToString("") {
            "%02x".format(it)
        }

    companion object {
        const val DIRECTORY = "clean_share"
        private const val DRAFT = ".part"
        private const val MAX_BYTES = 200L * 1024 * 1024
        private const val MAX_AGE_MS = 24L * 60 * 60 * 1000
    }
}
