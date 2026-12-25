package app.morphe.extension.shared.patches.toolkit

import java.io.File

/**
 * One file of a phone folder: its dedup key now, and the key it had before an older version stamped
 * it in place, if one did.
 */
internal data class FolderFile(val file: File, val key: String, val keyBeforeStamp: String?)

/** Which of a folder's files to free up, decided from their keys and the cloud's. */
internal data class FolderPlan(
    /** The file to copy for each cloud original, by the original's dedup key. */
    val sources: Map<String, File>,

    /** Keys whose upload an older version requested for a file it stamped in place. */
    val leftoverKeys: Set<String>,

    /** Files whose content already has a free upload next to a cloud original using storage. */
    val alreadyFree: List<File>,

    /** Files with no cloud original using storage. */
    val unmatched: List<File>,
) {
    companion object {
        /**
         * @param charged the keys of cloud originals that use storage.
         * @param free the keys of cloud items that use none.
         */
        fun of(files: List<FolderFile>, charged: Set<String>, free: Set<String>): FolderPlan {
            val sources = LinkedHashMap<String, File>()
            val leftovers = LinkedHashSet<String>()
            val alreadyFree = ArrayList<File>()
            val byKey = files.groupBy(FolderFile::key)
            val byOldKey = files.groupBy(FolderFile::keyBeforeStamp)
            for (key in charged) {
                val same = byKey[key].orEmpty()
                val stamped = byOldKey[key].orEmpty()
                val uploaded = stamped.filter { it.key in free }
                val source = same.firstOrNull() ?: stamped.firstOrNull()
                if (uploaded.isNotEmpty()) {
                    // Another copy would only be a duplicate.
                    alreadyFree.addAll(uploaded.map(FolderFile::file))
                } else if (source != null) {
                    sources[key] = source.file
                    leftovers.addAll(stamped.map(FolderFile::key))
                }
            }
            val unmatched =
                files.filter { it.key !in charged && it.keyBeforeStamp !in charged }
            return FolderPlan(sources, leftovers, alreadyFree, unmatched.map(FolderFile::file))
        }

        /** Hidden files are left out: Android keeps trashed ones here as `.trashed-…`. */
        fun isCandidate(name: String): Boolean = !name.startsWith(".")
    }
}
